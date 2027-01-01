package calino.malinov.ski.data.repository

import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.data.model.Contact
import calino.malinov.ski.data.model.NewContact
import calino.malinov.ski.data.model.JournalEntry
import calino.malinov.ski.data.model.NewEvent
import calino.malinov.ski.data.model.NewJournal
import calino.malinov.ski.data.model.NewTask
import java.time.Instant
import java.util.UUID

/**
 * Local edits layered over server data until the next authoritative answer
 * confirms them. A successful CalDAV write is reflected here immediately so
 * the UI does not wait for a second REPORT; [reconcile] removes that temporary
 * layer once the server sends the same record back.
 */
internal class LocalOverlay(private val now: () -> Instant = Instant::now) {

    private val events = LinkedHashMap<String, CalEvent>()
    private val deletedEvents = mutableSetOf<String>()
    private val tasks = LinkedHashMap<String, CalTask>()
    private val deletedTasks = mutableSetOf<String>()
    // A series changes shape between one cancelled master and N open slots.
    // Keep that replacement separate from the server snapshot so discard works.
    private data class SeriesLayer(val owner: String, val rows: List<CalTask>)
    private val seriesLayers = mutableMapOf<Pair<String, String>, SeriesLayer>()

    fun putSeries(owner: String, calendarId: String, uid: String, rows: List<CalTask>) {
        val key = calendarId to uid
        tasks.entries.removeIf { it.value.calendarId == calendarId && it.value.uid == uid }
        stampedAt[owner] = now()
        seriesLayers[key] = SeriesLayer(owner, rows.filter { it.calendarId == calendarId && it.uid == uid })
    }
    private val journals = LinkedHashMap<String, JournalEntry>()
    private val deletedJournals = mutableSetOf<String>()
    private val contacts = LinkedHashMap<String, Contact>()
    private val deletedContacts = mutableSetOf<String>()

    /** When each layer or tombstone was last written, so [reconcile] can tell which reads postdate it. */
    private val stampedAt = HashMap<String, Instant>()

    fun clear() {
        stampedAt.clear()
        events.clear()
        deletedEvents.clear()
        tasks.clear()
        seriesLayers.clear()
        deletedTasks.clear()
        journals.clear()
        deletedJournals.clear()
        contacts.clear()
        deletedContacts.clear()
    }

    fun clearContacts() {
        contacts.clear()
        deletedContacts.clear()
    }

    /** Drops one pending layer when a person discards its dead-lettered write. */
    fun dropEvent(id: String) {
        stampedAt.remove(id)
        events.remove(id)
        deletedEvents.remove(id)
    }

    fun dropTask(id: String) {
        seriesLayers.entries.removeIf { it.value.owner == id }
        stampedAt.remove(id)
        tasks.remove(id)
        deletedTasks.remove(id)
    }

    fun dropJournal(id: String) {
        stampedAt.remove(id)
        journals.remove(id)
        deletedJournals.remove(id)
    }

    fun dropContact(id: String) {
        stampedAt.remove(id)
        contacts.remove(id)
        deletedContacts.remove(id)
    }

    fun applyToEvents(base: List<CalEvent>): List<CalEvent> =
        merge(base, events) { it.id }.without(deletedEvents) { it.id }

    fun applyToTasks(base: List<CalTask>): List<CalTask> {
        val visible = if (seriesLayers.isEmpty()) base else
            base.filterNot { (it.calendarId to it.uid) in seriesLayers } + seriesLayers.values.flatMap { it.rows }
        return merge(visible, tasks.supersededBy(visible)) { it.id }.without(deletedTasks) { it.id }
    }

    /**
     * A one-off that was just made to repeat is saved under its own id, but the
     * server copy is expanded into per-occurrence ids. Once those exist, the
     * local master row would show the first occurrence twice, so it steps aside.
     */
    private fun Map<String, CalTask>.supersededBy(server: List<CalTask>): Map<String, CalTask> {
        if (isEmpty()) return this
        val seriesUids = server.mapNotNullTo(HashSet()) { task -> task.uid.takeIf { task.recurrence != null } }
        if (seriesUids.isEmpty()) return this
        val serverIds = server.mapTo(HashSet()) { it.id }
        return filterValues { local -> !local.isSupersededMaster(seriesUids, serverIds) }
    }

    private fun CalTask.isSupersededMaster(seriesUids: Set<String>, serverIds: Set<String>): Boolean =
        recurrence != null && recurrenceDate == null && recurrenceId == null &&
            id !in serverIds && uid != null && uid in seriesUids

    fun applyToJournals(base: List<JournalEntry>): List<JournalEntry> =
        merge(base, journals) { it.id }.without(deletedJournals) { it.id }

    fun applyToContacts(base: List<Contact>, deniedBooks: Set<Pair<String, String>> = emptySet()): List<Contact> {
        fun readable(contact: Contact) = (contact.accountId to contact.addressBookId) !in deniedBooks
        // A denied edit must not displace a readable card with the same UID.
        val edits = if (deniedBooks.isEmpty()) contacts else contacts.filterValues(::readable)
        val merged = merge(base, edits) { it.id }.without(deletedContacts) { it.id }
        return if (deniedBooks.isEmpty()) merged else merged.filter(::readable)
    }

    /**
     * Identity matters here, not just contents. The UI caches month indices
     * and measured text against the list it was handed, and an unconditional
     * filter handed it a fresh list on every publish -- dozens of times during
     * a sync -- throwing all of that away each time for an overlay that was
     * usually empty.
     */
    private fun <T> List<T>.without(deleted: Set<String>, id: (T) -> String): List<T> =
        if (deleted.isEmpty()) this else filterNot { id(it) in deleted }

    /** Server records first, with local edits replacing matches in place. */
    private fun <T> merge(base: List<T>, edits: Map<String, T>, id: (T) -> String): List<T> {
        if (edits.isEmpty()) return base
        val replaced = base.map { edits[id(it)] ?: it }
        val seen = base.map(id).toSet()
        return replaced + edits.values.filterNot { id(it) in seen }
    }

    fun newEvent(input: NewEvent): CalEvent =
        eventFrom(newId("event"), input)

    fun addEvent(input: NewEvent): CalEvent = newEvent(input).also(::putEvent)

    fun updateEvent(id: String, input: NewEvent, existing: List<CalEvent>): CalEvent {
        val current = events[id] ?: existing.firstOrNull { it.id == id } ?: error("Unknown event: $id")
        return eventFrom(id, input)
            // Server identity survives a local edit so a later write path can
            // still address the resource it came from.
            .copy(uid = current.uid, href = current.href, etag = current.etag, conferenceUrl = current.conferenceUrl)
            .let { if (input.attachments == null) it.copy(attachments = current.attachments) else it }
            .also(::putEvent)
    }

    fun newTask(input: NewTask): CalTask =
        taskFrom(newId("task"), input, done = false)

    fun addTask(input: NewTask): CalTask = newTask(input).also(::putTask)

    fun updateTask(id: String, input: NewTask, done: Boolean, existing: List<CalTask>): CalTask {
        val current = tasks[id] ?: existing.firstOrNull { it.id == id } ?: error("Unknown task: $id")
        return taskFrom(id, input, done)
            .copy(uid = current.uid, href = current.href, etag = current.etag)
            .also(::putTask)
    }

    fun putEvent(event: CalEvent): CalEvent = event.also {
        stampedAt[it.id] = now()
        events[it.id] = it
        deletedEvents.remove(it.id)
    }

    fun deleteEvent(id: String) {
        stampedAt[id] = now()
        events.remove(id)
        deletedEvents += id
    }

    fun putTask(task: CalTask): CalTask = task.also {
        stampedAt[it.id] = now()
        tasks[it.id] = it
        deletedTasks.remove(it.id)
    }

    fun deleteTask(id: String) {
        stampedAt[id] = now()
        tasks.remove(id)
        deletedTasks += id
    }

    fun newJournal(input: NewJournal): JournalEntry = JournalEntry(
            id = newId("journal"),
            date = input.date,
            title = input.title,
            body = input.body,
            categories = input.categories.map(String::trim).filter(String::isNotEmpty).distinct(),
        )

    fun addJournal(input: NewJournal): JournalEntry = newJournal(input).also { journals[it.id] = it }

    fun updateJournal(id: String, input: NewJournal, existing: List<JournalEntry>): JournalEntry {
        val current = journals[id] ?: existing.firstOrNull { it.id == id } ?: error("Unknown journal: $id")
        return current.copy(
            date = input.date,
            title = input.title,
            body = input.body,
            categories = input.categories.map(String::trim).filter(String::isNotEmpty).distinct(),
        ).also(::putJournal)
    }

    fun putJournal(entry: JournalEntry): JournalEntry = entry.also {
        stampedAt[it.id] = now()
        journals[it.id] = it
        deletedJournals.remove(it.id)
    }

    fun deleteJournal(id: String) {
        stampedAt[id] = now()
        journals.remove(id)
        deletedJournals += id
    }

    fun addContact(input: NewContact): Contact = contactFrom(newId("contact"), input)
        .also { stampedAt[it.id] = now(); contacts[it.id] = it }

    /**
     * These IDs become CalDAV/CardDAV UIDs and resource names. They therefore
     * have to remain unique across process restarts, not merely within one
     * in-memory overlay.
     */
    private fun newId(kind: String): String = "local-$kind-${UUID.randomUUID()}"

    fun putContact(contact: Contact): Contact = contact.also {
        stampedAt[it.id] = now()
        contacts[it.id] = it
        deletedContacts.remove(it.id)
    }

    fun updateContact(id: String, input: NewContact, existing: List<Contact>): Contact {
        val current = contacts[id] ?: existing.firstOrNull { it.id == id } ?: error("Unknown contact: $id")
        // The editor intentionally exposes only a subset of vCard fields.
        // Preserve every other field in the model while replacing the fields
        // the editor owns; otherwise CardDavWriter would see an apparently
        // empty ROLE/ADR/IMPP/LANG/RELATED/etc. and delete it from the raw
        // server card on an unrelated name change.
        return current.copy(
            addressBookId = input.addressBookId,
            displayName = input.displayName.trim(),
            givenName = input.givenName.trim(),
            familyName = input.familyName.trim(),
            organization = input.organization.trim(),
            department = input.department.trim(),
            title = input.title.trim(),
            nickname = input.nickname.trim(),
            emails = input.emails,
            phones = input.phones,
            urls = input.urls,
            birthday = input.birthday,
            partialBirthday = input.partialBirthday,
            anniversary = input.anniversary,
            note = input.note.trim(),
            categories = input.categories,
        )
            .also(::putContact)
    }

    fun deleteContact(id: String) {
        stampedAt[id] = now()
        contacts.remove(id)
        deletedContacts += id
    }

    fun removeContactEvents(id: String) {
        val markers = setOf("calino:contact:$id", "calino:contact:$id:anniversary")
        events.entries.removeIf { it.value.url in markers }
    }

    /**
     * Drops only overlays which the server has now confirmed. A partial
     * component read may confirm a changed record, but it must not prove that
     * a missing record was deleted, hence the [authoritative] guard for
     * tombstones. A tombstone also lifts when a read that began after it still
     * serves the record: the delete (or the hide that preceded a series
     * rewrite) was acknowledged, so the server's copy is what exists now, be it
     * a recreation or the rewritten series under unchanged ids. Dead-lettered
     * tombstones stay until the person discards them.
     *
     * An acknowledged write leaves its layer behind carrying the ETag the
     * server answered with. If a later read serves that resource under a
     * different ETag, someone else changed it (an attendee's RSVP, another
     * client): the layer is stale and would mask the newer server copy for as
     * long as the process lives. Layers whose write has not been acknowledged
     * -- still queued ([guardedIds]) or dead-lettered ([deadLetterIds]) -- keep
     * their pre-write ETag, so they are exempt from that comparison. A read
     * that started before the layer was written ([readStartedAt]) may simply
     * predate the write, so it cannot supersede it either.
     */
    fun reconcile(
        serverEvents: List<CalEvent>,
        serverTasks: List<CalTask>,
        serverJournals: List<JournalEntry>,
        serverContacts: List<Contact> = emptyList(),
        authoritative: Boolean,
        guardedIds: Set<String> = emptySet(),
        deadLetterIds: Set<String> = emptySet(),
        readStartedAt: Instant = now(),
        guardedContactIds: Set<String> = emptySet(),
        deadLetterContactIds: Set<String> = emptySet(),
    ) {
        fun readPostdates(id: String) = stampedAt[id]?.let { readStartedAt.isAfter(it) }
        fun supersedes(local: String?, server: String?, id: String, deadLetters: Set<String>): Boolean =
            id !in deadLetters && local.supersededBy(server) && readPostdates(id) != false
        fun tombstoneLifts(id: String, served: Boolean, deadLetters: Set<String>): Boolean =
            if (served) id !in deadLetters && readPostdates(id) == true else authoritative
        events.entries.removeIf { (_, local) ->
            local.id !in guardedIds && serverEvents.firstOrNull { it.id == local.id }?.let { server ->
                server.sameContent(local) ||
                    supersedes(local.etag, server.etag, local.id, deadLetterIds)
            } == true
        }
        seriesLayers.entries.removeIf { (_, layer) ->
            authoritative && layer.owner !in guardedIds && layer.owner !in deadLetterIds &&
                readPostdates(layer.owner) == true
        }
        val seriesUids = serverTasks.mapNotNullTo(HashSet()) { task -> task.uid.takeIf { task.recurrence != null } }
        val serverTaskIds = serverTasks.mapTo(HashSet()) { it.id }
        tasks.entries.removeIf { (_, local) ->
            local.id !in guardedIds &&
                (serverTasks.firstOrNull { it.id == local.id }?.let { server ->
                    server.sameContent(local) ||
                        supersedes(local.etag, server.etag, local.id, deadLetterIds)
                } == true ||
                    local.isSupersededMaster(seriesUids, serverTaskIds))
        }
        journals.entries.removeIf { (_, local) ->
            local.id !in guardedIds && serverJournals.firstOrNull { it.id == local.id }?.let { server ->
                server.sameContent(local) ||
                    supersedes(local.etag, server.etag, local.id, deadLetterIds)
            } == true
        }
        contacts.entries.removeIf { (_, local) ->
            local.id !in guardedContactIds && serverContacts.firstOrNull { it.sameIdentity(local) }?.let { server ->
                server.sameContent(local) ||
                    supersedes(local.etag, server.etag, local.id, deadLetterContactIds)
            } == true
        }
        deletedEvents.removeIf { id ->
            id !in guardedIds && tombstoneLifts(id, serverEvents.any { it.id == id }, deadLetterIds)
        }
        deletedTasks.removeIf { id ->
            id !in guardedIds && tombstoneLifts(id, serverTasks.any { it.id == id }, deadLetterIds)
        }
        deletedJournals.removeIf { id ->
            id !in guardedIds && tombstoneLifts(id, serverJournals.any { it.id == id }, deadLetterIds)
        }
        deletedContacts.removeIf { id ->
            id !in guardedContactIds &&
                tombstoneLifts(id, serverContacts.any { it.id == id || it.uid == id }, deadLetterContactIds)
        }
    }

    private fun eventFrom(id: String, input: NewEvent): CalEvent = CalEvent(
        id = id,
        title = input.title,
        color = input.color,
        start = if (input.allDay) null else input.date.atTime(input.startTime ?: java.time.LocalTime.of(9, 0)),
        durationMinutes = if (input.allDay) null else (input.durationMinutes ?: 60),
        allDay = input.allDay,
        date = if (input.allDay) input.date else null,
        endDate = if (input.allDay) input.endDate else null,
        recurrence = input.recurrence,
        location = input.location,
        notes = input.notes,
        attendees = input.attendees,
        calendarId = input.calendarId,
        availability = input.availability,
        categories = input.categories,
        reminders = input.reminders,
        travelTimeMinutes = input.travelTimeMinutes,
        attachments = input.attachments.orEmpty(),
        attachmentsEdited = input.attachments != null,
        attachmentsRemoved = if (input.attachments != null) input.removedAttachments else emptyList(),
        attachmentsAdded = if (input.attachments != null) input.addedAttachments else emptyList(),
        zoneId = input.zoneId,
        endZoneId = input.endZoneId,
        relatedTo = input.relatedTo,
        uid = input.uid,
        url = input.url,
    )

    private fun taskFrom(id: String, input: NewTask, done: Boolean): CalTask = CalTask(
        id = id,
        title = input.title,
        color = input.color,
        due = input.due,
        dueTime = input.dueTime,
        startDate = input.startDate,
        startTime = input.startTime,
        done = done || input.percentComplete >= 100 || input.status.equals("COMPLETED", ignoreCase = true),
        priority = input.priority,
        percentComplete = if (done || input.percentComplete >= 100 || input.status.equals("COMPLETED", ignoreCase = true)) 100 else input.percentComplete.coerceIn(0, 99),
        status = if (done || input.percentComplete >= 100 || input.status.equals("COMPLETED", ignoreCase = true)) "COMPLETED" else input.status ?: if (input.percentComplete > 0) "IN-PROCESS" else "NEEDS-ACTION",
        completedAt = if (done || input.percentComplete >= 100 || input.status.equals("COMPLETED", ignoreCase = true)) input.completedAt ?: java.time.Instant.now() else null,
        category = input.category,
        notes = input.notes,
        reminder = input.reminder,
        calendarId = input.calendarId,
        parentTaskId = input.parentTaskId,
        sortOrder = input.sortOrder,
        recurrence = input.recurrence,
        recurrenceId = input.recurrenceId,
        recurrenceDate = input.recurrenceDate,
        sequence = input.sequence,
        recurrenceChanged = input.recurrenceChanged,
        recurrenceScope = input.recurrenceScope,
    )

    private fun contactFrom(id: String, input: NewContact): Contact = Contact(
        id = id,
        addressBookId = input.addressBookId,
        displayName = input.displayName.trim(),
        givenName = input.givenName.trim(),
        familyName = input.familyName.trim(),
        organization = input.organization.trim(),
        department = input.department.trim(),
        title = input.title.trim(),
        nickname = input.nickname.trim(),
        emails = input.emails,
        phones = input.phones,
        urls = input.urls,
        birthday = input.birthday,
        partialBirthday = input.partialBirthday,
        anniversary = input.anniversary,
        note = input.note.trim(),
        categories = input.categories,
    )

    /** Both tags known and different; an unknown tag proves nothing. */
    private fun String?.supersededBy(server: String?): Boolean =
        this != null && server != null && this != server

    private fun CalEvent.sameContent(other: CalEvent): Boolean =
        copy(uid = null, href = null, etag = null) == other.copy(uid = null, href = null, etag = null)

    private fun CalTask.sameContent(other: CalTask): Boolean =
        copy(uid = null, href = null, etag = null) == other.copy(uid = null, href = null, etag = null)

    private fun JournalEntry.sameContent(other: JournalEntry): Boolean =
        copy(uid = null, href = null, etag = null) == other.copy(uid = null, href = null, etag = null)

    private fun Contact.sameIdentity(other: Contact): Boolean =
        id == other.id ||
            (uid != null && uid == other.uid) ||
            (href != null && href == other.href)

    private fun Contact.sameContent(other: Contact): Boolean =
        copy(uid = null, href = null, etag = null, rawVCard = null) ==
            other.copy(uid = null, href = null, etag = null, rawVCard = null)
}
