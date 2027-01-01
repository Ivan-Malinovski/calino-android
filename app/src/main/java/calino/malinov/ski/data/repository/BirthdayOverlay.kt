package calino.malinov.ski.data.repository

import calino.malinov.ski.data.model.Availability
import calino.malinov.ski.data.model.BirthdayCalendarId
import calino.malinov.ski.data.model.BirthdayDate
import calino.malinov.ski.data.model.BirthdaySettings
import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.data.model.Contact
import calino.malinov.ski.data.model.ContactBirthdayPrefix
import calino.malinov.ski.data.model.DeviceBirthday
import calino.malinov.ski.data.model.contactEventMarker
import calino.malinov.ski.data.model.occursOn
import calino.malinov.ski.data.model.syncUuid
import java.io.Closeable
import java.time.LocalDate
import java.time.MonthDay
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference

/** Match the account and collection URL used by both contact backends. */
internal fun CalDavAccountStore.enabledBirthdayBooks(): Set<Pair<String, String>> = buildSet {
    for (account in accounts()) {
        for (book in account.addressBooks) if (book.enabled) add(account.id to book.url)
    }
}

/** A toggle or discovery can change access without publishing any cached records. */
internal fun CalDavAccountStore.observeBirthdayBooks(changed: () -> Unit): Closeable {
    // UI toggles and background rediscovery can both notify this listener.
    val previous = AtomicReference(enabledBirthdayBooks())
    return observe {
        val current = enabledBirthdayBooks()
        if (previous.getAndSet(current) != current) changed()
    }
}

/** Published atomically with the visible occurrences, including the first empty read. */
data class BirthdayOccurrences(
    val settings: BirthdaySettings,
    // Calino is authoritative independently of the Android provider.
    val androidPending: Boolean,
    val androidEventIds: Set<String>,
    val calinoEventBooks: Map<String, Pair<String, String>>,
    val manual: List<ManualBirthday>,
)

/** A composition can still hold the previous publication during opt-out
 * or permission loss. Apply the current consent before drawing either surface. */
internal fun CalinoSnapshot.forBirthdayDisplay(
    settings: BirthdaySettings,
    contactsPermitted: Boolean,
    enabledBooks: Set<Pair<String, String>>? = null,
): CalinoSnapshot {
    val view = birthdays ?: return this
    val android = settings.android && contactsPermitted
    val allBooksEnabled = enabledBooks == null ||
        (enabledBooks.containsAll(view.calinoEventBooks.values) && view.manual.all { it.book in enabledBooks })
    if (settings.visible && (!view.settings.android || android) &&
        (!view.settings.calino || (settings.calino && allBooksEnabled))
    ) {
        return this
    }
    fun allowed(book: Pair<String, String>?) =
        settings.calino && book != null && (enabledBooks == null || book in enabledBooks)
    return copy(
        events = events.filter { event ->
            when {
                event.calendarId != BirthdayCalendarId -> true
                !settings.visible -> false
                event.id in view.androidEventIds -> android
                else -> allowed(view.calinoEventBooks[event.id])
            }
        },
        birthdays = view.copy(manual = view.manual.filter { settings.visible && allowed(it.book) }),
    )
}

/** A manual row took the display slot but has no alarm of its own. */
data class ManualBirthday(
    val date: LocalDate, val title: String, val events: List<CalEvent>, val book: Pair<String, String>,
)

/** An in-memory view over enabled books and the latest permission-checked device read. */
data class BirthdayOverlay(
    val settings: BirthdaySettings,
    val device: List<DeviceBirthday>,
    val year: Int,
    val label: String,
    val loading: Boolean = false,
    /** A book can be disabled or removed before the primary cache republishes. */
    val enabledBooks: Set<Pair<String, String>>? = null,
) {
    fun applyTo(snapshot: CalinoSnapshot): CalinoSnapshot {
        if (!settings.enabled) return snapshot
        val calendar = CalinoCalendar(
            BirthdayCalendarId, label, 0xFFC2697F, readOnly = true, components = setOf("VEVENT"),
            visible = settings.visible, showTasksInViews = false, notifyReminders = settings.notify,
        )
        val books = snapshot.addressBooks.filter { it.enabled }.map { it.accountId to it.id }
            .filter { enabledBooks == null || it in enabledBooks }.toSet()
        // The same card can arrive twice. Count distinct identities even for
        // legacy markers, whose unscoped id can also belong to a different book.
        val distinct = if (settings.calino) snapshot.contacts.distinctBy {
            Triple(it.accountId, it.addressBookId, it.id)
        } else emptyList()
        val contacts = distinct.filter {
            it.accountId.isNotBlank() && !it.isGroup && (it.accountId to it.addressBookId) in books
        }
        val visible = visibleCalendarIds(snapshot.calendars)
        val manual = snapshot.events.filter {
            it.allDay && it.calendarId in visible && it.url?.startsWith(ContactBirthdayPrefix) == true
        }.groupBy { it.url }
        // The legacy marker carries no book/account. Ambiguous IDs prove nothing.
        val counts = if (manual.isEmpty()) emptyMap() else distinct.groupingBy { it.id }.eachCount()
        val events = mutableListOf<CalEvent>()
        val withoutAlarm = mutableListOf<ManualBirthday>()
        val androidEventIds = mutableSetOf<String>()
        val calinoEventBooks = mutableMapOf<String, Pair<String, String>>()
        fun add(identity: String, name: String, birth: BirthdayDate, contact: Contact?) {
            val book = contact?.let { it.accountId to it.addressBookId }
            val matches = contact?.takeIf { counts[it.id] == 1 }
                ?.let { manual[contactEventMarker(it.id)] }.orEmpty()
            // Never put a contact URL, UID or name in a widget link or saved navigation state.
            val key = UUID.nameUUIDFromBytes(identity.toByteArray())
            val title = "🎂 " + name.trim().ifBlank { label }
            for (target in year - 1..year + 2) {
                val date = birth.inYear(target) ?: continue
                val covering = matches.filter { it.occursOn(date) }
                if (book != null && covering.isNotEmpty()) {
                    if (covering.none { it.reminders.isNotEmpty() }) {
                        withoutAlarm += ManualBirthday(date, title, covering, book)
                    }
                    continue
                }
                val id = "$BirthdayCalendarId:$key:$date"
                if (book == null) androidEventIds += id else calinoEventBooks[id] = book
                events += CalEvent(
                    id = id,
                    title = title,
                    color = calendar.color, start = null, durationMinutes = null,
                    calendarId = calendar.id, allDay = true, date = date, availability = Availability.Free,
                )
            }
        }

        contacts.forEach { contact ->
            val birth = contact.birthDate() ?: return@forEach
            add(
                "calino\u0000${contact.accountId}\u0000${contact.addressBookId}\u0000${contact.id}",
                contact.displayName, birth, contact,
            )
        }
        if (settings.android) {
            // Only a unique shared UUID and compatible birthday prove the two sources overlap.
            // Source IDs are otherwise opaque, often short account-local numbers.
            val byUid = contacts.groupBy { it.uid?.syncUuid() }
            val bySource = device.groupBy { it.sourceId?.syncUuid() }
            device.groupBy { it.contactId to it.date.day }.forEach { (key, rows) ->
                val known = rows.map { it.date }.distinct().filter { it.year != null }
                val birth = known.singleOrNull() ?: BirthdayDate(key.second)
                val match = if (known.size > 1) null else rows.mapNotNull { row ->
                    val uuid = row.sourceId?.syncUuid() ?: return@mapNotNull null
                    if (bySource[uuid].orEmpty().any { it.contactId != key.first }) return@mapNotNull null
                    byUid[uuid]?.singleOrNull()?.takeIf { it.birthDate()?.compatible(birth) == true }
                }.distinct().singleOrNull()
                if (match == null) {
                    add("android:${key.first}:${key.second}", rows.first().name, birth, null)
                }
            }
        }
        return snapshot.copy(
            calendars = snapshot.calendars + calendar,
            events = snapshot.events + events,
            birthdays = BirthdayOccurrences(settings, loading, androidEventIds, calinoEventBooks, withoutAlarm),
        )
    }
}

private fun Contact.birthDate(): BirthdayDate? = birthday?.let(BirthdayDate::from)
    ?: partialBirthday?.let { partial -> partial.day?.let { BirthdayDate(MonthDay.of(partial.month, it)) } }

private fun BirthdayDate.compatible(other: BirthdayDate) =
    day == other.day && (year == null || other.year == null || year == other.year)
