package calino.malinov.ski.notify

import calino.malinov.ski.data.model.BirthdaySettings
import calino.malinov.ski.data.repository.CalinoRepository
import calino.malinov.ski.data.repository.CalinoSnapshot
import calino.malinov.ski.data.repository.forBirthdayDisplay
import calino.malinov.ski.state.CalinoPreferenceStore
import java.io.Closeable
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Keeps the durable schedule level with the repository.
 *
 * `CalDavRepository.publish()` is the one funnel every change passes through --
 * an optimistic edit, a queue replay, a sync reconciliation -- so observing the
 * repository is already "after a sync that changes a scheduled record" and no
 * new hook is needed. What it is not is *quiet*: a single reload publishes
 * several times, so emissions are conflated and only the latest is planned.
 */
class ReminderSchedulerBridge(
    private val preferences: CalinoPreferenceStore,
    private val store: ReminderScheduleStore,
    private val syncNextAlarm: (Instant) -> Unit,
    private val notifications: BirthdayNotifications,
    private val contactsPermitted: () -> Boolean,
    private val birthdayBooks: () -> Set<Pair<String, String>>,
    /**
     * The calendars currently projected into `CalendarContract`, or empty
     * when nothing is.
     *
     * Read fresh on every plan rather than captured: projection can be turned
     * off between one sync and the next, and a stale set would leave a
     * calendar with nobody reminding for it.
     */
    private val projectedCalendarIds: () -> Set<String> = { emptySet() },
    /**
     * The imported calendars whose own app does the reminding, read fresh for
     * the same reason.
     *
     * Defaults to every imported calendar: somebody is already notifying for
     * one of these, and Calino joining in unasked would simply mean two
     * notifications for one meeting.
     */
    private val importedCalendarsRemindedElsewhere: () -> Set<String> = { emptySet() },
    /** Device-only reminders on read-only events, read fresh on every plan. */
    private val localEventReminders: () -> Map<String, List<calino.malinov.ski.data.model.Reminder>> = { emptyMap() },
    /**
     * A task that was being nagged no longer is: done, rescheduled, deleted or
     * the setting turned off. Called with the id of the notification that may
     * still be in the shade, because a nag nobody can act on is just noise.
     */
    private val onNagResolved: (Int) -> Unit = {},
    /** No task is being nagged any more, so the "N more" summary has nothing to say. */
    private val onNagsGone: () -> Unit = {},
    private val birthdaySettings: () -> BirthdaySettings = { BirthdaySettings() },
    private val zone: () -> ZoneId = { ZoneId.systemDefault() },
    private val now: () -> Instant = { Instant.now() },
) {

    private var source: CalinoRepository? = null
    private var lastSettings = birthdaySettings()
    private val snapshots = MutableSharedFlow<Unit>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    private var subscription: Closeable? = null

    /**
     * Follow [repository] until the returned handle is closed.
     *
     * `collectLatest` is doing the conflation: a burst of publishes cancels the
     * half-finished plan and re-plans from the newest snapshot, which is both
     * cheaper and more correct than planning each one.
     */
    @Synchronized
    fun attach(repository: CalinoRepository, scope: CoroutineScope): Closeable {
        detach()
        source = repository
        val job = scope.launch {
            snapshots.collectLatest { refresh() }
        }
        val handle = repository.observe { snapshots.tryEmit(Unit) }
        subscription = Closeable {
            handle.close()
            job.cancel()
        }
        return Closeable { detach() }
    }

    @Synchronized
    fun detach() {
        source = null
        subscription?.close()
        subscription = null
    }

    /** Re-plan from [snapshot] and re-arm. Safe to call from anywhere. */
    private fun refresh(snapshot: CalinoSnapshot) {
        val at = now()
        val currentZone = zone()
        val firings = ReminderPlanner.planWithPending(
            previous = store.load(),
            snapshot = snapshot,
            now = at,
            zone = currentZone,
            options = ReminderPlanOptions(
                eventRemindersEnabled = preferences.loadEventRemindersEnabled(),
                taskRemindersEnabled = preferences.loadTaskRemindersEnabled(),
                taskNagCadence = preferences.loadTaskNagCadence(),
                // Only when the person has handed delivery over. Both halves
                // are required: a projected calendar with the setting off is
                // still Calino's to remind for, and the setting on with
                // nothing projected changes nothing.
                //
                // The imported half is added unconditionally and works the
                // other way round: an imported calendar's own app already
                // notifies for it, so Calino stays quiet unless the person
                // opts that calendar back out of this set.
                localEventReminders = localEventReminders(),
                // Visible, and only where the event itself cannot carry one.
                localReminderCalendarIds = snapshot.calendars
                    .filter { it.visible && it.readOnly }.map { it.id }.toSet(),
                providerOwnedCalendarIds = if (preferences.loadProviderRemindersEnabled()) {
                    projectedCalendarIds() + importedCalendarsRemindedElsewhere()
                } else {
                    importedCalendarsRemindedElsewhere()
                },
            ),
        )
        resolveNags(firings)
        store.replace(firings + birthdays(snapshot, at, currentZone), at, currentZone)
        syncNextAlarm(at)
    }

    /**
     * Withdraw the notification of every task that was nagging under the old
     * schedule and is absent from the new plan. Comparing against what is
     * stored, rather than asking the shade, keeps this pure and testable and
     * needs no notification-listener access.
     */
    private fun resolveNags(planned: List<ReminderFiring>) {
        val resolution = NagResolution.between(store.load().firings, planned)
        resolution.notificationIds.forEach(onNagResolved)
        if (resolution.allGone) onNagsGone()
    }

    /** Re-plan from whatever was last observed; used when a preference changes. */
    @Synchronized
    fun refresh() {
        source?.snapshot()?.let(::refresh)
    }

    private fun birthdays(snapshot: CalinoSnapshot, at: Instant, zone: ZoneId): List<ReminderFiring> {
        val settings = birthdaySettings()
        val old = lastSettings
        lastSettings = settings
        val previous = store.load().firings.filter { it.isBirthday }
        if (!old.enabled && !settings.enabled && previous.isEmpty()) return emptyList()
        val permitted = !settings.android || contactsPermitted()
        val allowed = preferences.loadEventRemindersEnabled() && (settings.calino || permitted)
        val local = localEventReminders().keys
        val checked = snapshot.forBirthdayDisplay(settings, permitted, birthdayBooks())
        // A notification outlives the process. Reconcile here as well as on
        // provider callbacks, so account, book and contact removals reach it.
        val posted = notifications.postedBirthday()
        val sourceLost = (old.android && !settings.android) || (old.calino && !settings.calino) || !permitted
        if (!allowed || (sourceLost && posted?.androidNames.isNullOrEmpty()) ||
            posted?.stillCurrent(checked, settings, at, zone, local, permitted) == false
        ) notifications.cancelBirthdays()
        if (!allowed) return emptyList()
        return birthdayFirings(checked, settings, at, zone, previous, local)
    }

    /** Boot, time changes and provider callbacks must leave unrelated alarms intact. */
    @Synchronized
    fun refreshBirthdays(snapshot: () -> CalinoSnapshot) {
        val at = now()
        val zone = zone()
        val existing = store.load()
        val next = birthdays(snapshot(), at, zone)
        if (existing.firings.filter { it.isBirthday } != next) {
            store.replace(existing.firings.filterNot { it.isBirthday } + next, at, zone)
        }
        syncNextAlarm(at)
    }

    /** Serialize the final check, post and acknowledgement with both kinds of
     * replan and with concurrent deliveries of the same alarm. */
    @Synchronized
    fun deliverBirthday(
        key: String,
        androidReadComplete: Boolean = true,
        snapshot: () -> CalinoSnapshot,
    ): Boolean {
        val at = now()
        val slot = store.due(at, ReminderGrace).firstOrNull { it.isBirthday && it.key == key } ?: return false
        val settings = birthdaySettings()
        val current = snapshot()
        val books = birthdayBooks()
        val permitted = !settings.android || contactsPermitted()
        val verified = if (androidReadComplete) current else
            current.copy(birthdays = current.birthdays?.copy(androidPending = true))
        val notification = birthdayNotification(
            slot, verified, settings, permitted,
            preferences.loadEventRemindersEnabled(), at, zone(), localEventReminders().keys, books,
        ) ?: return false
        // The primary can publish while names are being resolved. Leave the
        // retry armed if the snapshot or consent changed under this attempt.
        if (snapshot() !== current || settings != birthdaySettings() || books != birthdayBooks() ||
            !preferences.loadEventRemindersEnabled() ||
            (settings.android && contactsPermitted() != permitted)
        ) return false
        val posted = notifications.postBirthday(slot, notification)
        if (posted) store.markDelivered(slot.key, at)
        syncNextAlarm(at)
        return posted
    }

    /**
     * Drop everything scheduled: no account, or reminders turned off entirely.
     * Apart from private birthdays, notifications in the shade are the user's
     * to dismiss, and withdrawing one they have not read is worse than leaving
     * it.
     */
    @Synchronized
    fun clear() {
        detach()
        resolveNags(emptyList())
        val at = now()
        notifications.cancelBirthdays()
        store.replace(emptyList(), at, zone())
        syncNextAlarm(at)
    }
}
