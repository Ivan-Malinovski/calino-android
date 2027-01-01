package calino.malinov.ski.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import calino.malinov.ski.data.CalinoContainer
import calino.malinov.ski.widget.CalinoWidgets
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Instant

/**
 * Re-arm after the things that silently throw alarms away.
 *
 * A reboot clears every alarm; a package replacement does too; a clock or
 * timezone change moves what the alarm should have been set for.
 *
 * Re-arm regular reminders from disk. Birthdays use the local cache and a
 * permission-checked device read to recompute wall times without a DAV sync.
 *
 * The receiver is exported because system broadcasts require it, so it accepts
 * only the actions it recognises.
 */
class ReminderSystemReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in Handled) return

        val app = context.applicationContext
        ReminderChannels.ensure(app)
        Reminders.scheduler(app).syncNextAlarm(Instant.now())
        val container = CalinoContainer.get(app)
        if (!container.birthdaySettings.value.enabled &&
            Reminders.scheduleStore(app).load().firings.none { it.isBirthday }
        ) return
        val pending = goAsync()
        container.scope.launch {
            try {
                withTimeoutOrNull(8_000L) {
                    container.refreshBirthdays()
                    CalinoWidgets.update(app)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private companion object {
        val Handled = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
        )
    }
}
