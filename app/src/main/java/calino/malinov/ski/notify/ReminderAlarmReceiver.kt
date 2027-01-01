package calino.malinov.ski.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import calino.malinov.ski.data.CalinoContainer
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Instant

/**
 * The alarm landed: post whatever is owed, then arm the next one.
 *
 * It posts everything [ReminderScheduleStore.due] reports, not only the firing
 * the alarm was set for. A device that was asleep, or that missed the exact
 * moment, can owe more than one; the grace window is what stops a machine that
 * was off for a week from emptying a fortnight of reminders into the shade at
 * once.
 */
class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ActionFire) return
        val app = context.applicationContext
        val now = Instant.now()
        val store = Reminders.scheduleStore(app)
        val notifier = Reminders.notifier(app)

        ReminderChannels.ensure(app)
        val remaining = store.deliverOrdinary(now, notifier::post)
        val nags = remaining.filter { it.nag }
        // Nags are the repeats of a reminder that was already missed, so a
        // slot shows the longest-overdue few and folds the rest into one line
        // instead of filling the shade.
        if (nags.isNotEmpty()) {
            val ordered = nags.sortedWith(compareBy({ it.anchor }, { it.key }))
            ordered.take(MaxNagsPerSlot).forEach {
                if (notifier.post(it)) store.markDelivered(it.key, now)
            }
            val folded = ordered.drop(MaxNagsPerSlot)
            if (folded.isEmpty()) notifier.cancelNagSummary()
            else if (notifier.postNagSummary(folded.size)) folded.forEach { store.markDelivered(it.key, now) }
        }
        Reminders.scheduler(app).syncNextAlarm(now)
        remaining.firstOrNull { it.isBirthday }?.let { firing ->
            val pending = goAsync()
            val container = CalinoContainer.get(app)
            container.scope.launch {
                try {
                    deliverWithinBroadcast(
                        deliver = { container.deliverBirthdays(firing.key) },
                        retry = {
                            WorkManager.getInstance(app).enqueueUniqueWork(
                                "calino.birthday-delivery", ExistingWorkPolicy.KEEP,
                                OneTimeWorkRequestBuilder<BirthdayDeliveryWorker>().build(),
                            )
                        },
                    )
                } finally {
                    pending.finish()
                }
            }
        }
    }

    companion object {
        const val ActionFire = "calino.reminder.FIRE"

        /** Overdue tasks posted individually in one slot; the rest are summarised. */
        const val MaxNagsPerSlot = 3
    }
}

/** A replaced alarm's broadcast can already be in flight. Check outstanding
 * keys and acknowledge successful posts together. Return the digests and
 * nags from the same read for their separate delivery paths. */
internal fun ReminderScheduleStore.deliverOrdinary(
    now: Instant,
    post: (ReminderFiring) -> Boolean,
): List<ReminderFiring> = synchronized(this) {
    val (remaining, ordinary) = due(now, ReminderGrace).partition { it.isBirthday || it.nag }
    ordinary.forEach { firing ->
        if (post(firing)) markDelivered(firing.key, now)
    }
    remaining
}

/** Leave the receiver budget intact even when every cold query is slow.
 * The worker can join the process-owned read or start again after process death. */
internal suspend fun deliverWithinBroadcast(deliver: suspend () -> Unit, retry: () -> Unit) {
    if (withTimeoutOrNull(8_000L) { deliver() } == null) retry()
}

class BirthdayDeliveryWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val due = Reminders.scheduleStore(applicationContext).due(Instant.now(), ReminderGrace)
            .firstOrNull { it.isBirthday } ?: return Result.success()
        CalinoContainer.get(applicationContext).deliverBirthdays(due.key)
        return Result.success()
    }
}
