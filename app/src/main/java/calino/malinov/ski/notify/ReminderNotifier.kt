package calino.malinov.ski.notify

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import calino.malinov.ski.MainActivity
import calino.malinov.ski.R
import calino.malinov.ski.ui.components.eventLocationIntent
import java.time.Instant

/**
 * Posting a reminder, and taking it away again.
 *
 * Every notification carries the deep link that reopens the record, plus the
 * actions the shade offers. Keeping the construction in one place is what makes
 * the "confirmation" path -- the notification a completed task is replaced by
 * -- look like the original rather than like a second, unrelated notification.
 */
class ReminderNotifier(private val context: Context) : BirthdayNotifications {

    private val manager = NotificationManagerCompat.from(context)

    override fun postBirthday(firing: ReminderFiring, digest: PostedBirthday): Boolean =
        post(firing.copy(title = digest.title), digest.androidNames)

    fun post(firing: ReminderFiring): Boolean = post(firing, emptyList())

    private fun post(firing: ReminderFiring, androidNames: List<Boolean>): Boolean {
        ReminderChannels.ensure(context)
        val builder = NotificationCompat.Builder(context, ReminderChannels.channelFor(firing.kind))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(firing.title)
            .setContentText(localizedSubtitle(firing))
            .setWhen(firing.anchor.toEpochMilli())
            .setShowWhen(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(
                if (firing.kind == ReminderKind.Event) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                },
            )
            .setAutoCancel(true)
            .setContentIntent(openIntent(firing))

        if (firing.isBirthday) {
            // Only source flags for the displayed names. No contact identifiers
            // and no changes to the durable, date-only alarm schedule.
            builder.addExtras(Bundle().apply { putBooleanArray(AndroidBirthdayNames, androidNames.toBooleanArray()) })
                .setLocalOnly(true).setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setTimeoutAfter(24 * 60 * 60 * 1000L)
        } else {
            builder.addAction(0, context.getString(R.string.sys_snooze), actionIntent(firing, ReminderActions.Snooze))
        }

        joinIntent(firing)?.let { intent ->
            builder.addAction(0, context.getString(R.string.sys_join), intent)
        }

        directionsIntent(firing)?.let { intent ->
            builder.addAction(0, context.getString(R.string.sys_directions), intent)
        }

        if (firing.kind == ReminderKind.Task) {
            builder
                .addAction(0, context.getString(R.string.sys_mark_done), actionIntent(firing, ReminderActions.MarkDone))
                .addAction(0, context.getString(R.string.sys_tomorrow), actionIntent(firing, ReminderActions.Tomorrow))
        }

        return notify(if (firing.isBirthday) BirthdayId else firing.notificationId, builder)
    }

    /**
     * Replace a reminder with the outcome of the button the user pressed.
     *
     * The notification is not simply cancelled: a tap in the shade that appears
     * to do nothing reads as a bug, and the write may still be queued offline,
     * which is exactly the state worth saying out loud.
     */
    fun postConfirmation(firing: ReminderFiring, message: String) {
        ReminderChannels.ensure(context)
        val builder = NotificationCompat.Builder(context, ReminderChannels.channelFor(firing.kind))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(firing.title)
            .setContentText(message)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setTimeoutAfter(ConfirmationTimeoutMillis)
            .setAutoCancel(true)
            .setContentIntent(openIntent(firing))
        notify(firing.notificationId, builder)
    }

    /** Format at delivery time so a queued reminder follows a later language change. */
    private fun localizedSubtitle(firing: ReminderFiring): String {
        if (firing.nag) {
            val locale = context.resources.configuration.locales[0]
            val since = firing.displayDate ?: firing.anchor.atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            return context.getString(
                R.string.sys_overdue_since,
                since.format(calino.malinov.ski.util.localizedDisplayFormatter("d MMM", locale)),
            )
        }
        if (firing.displayAllDay == null) return firing.subtitle // Older durable schedule.
        val locale = context.resources.configuration.locales[0]
        val deviceClock = calino.malinov.ski.state.CalinoDeviceDefaults.from(context).timeFormat
        val clock = calino.malinov.ski.state.SharedPreferencesPreferenceStore(context).loadTimeFormat().resolved(deviceClock)
        val time = firing.displayTime?.let { clock.format(it, locale) }
        if (firing.kind == ReminderKind.Event) {
            val head = if (firing.displayAllDay) context.getString(R.string.sys_all_day) else time
            return listOfNotNull(head, firing.location).joinToString(" · ")
        }
        val today = java.time.LocalDate.now()
        val date = firing.displayDate
        val head = when (date) {
            null -> context.getString(R.string.sys_task_reminder)
            today -> context.getString(R.string.sys_due_today)
            today.plusDays(1) -> context.getString(R.string.sys_due_tomorrow)
            else -> context.getString(R.string.sys_due_date, date.format(calino.malinov.ski.util.localizedDisplayFormatter("d MMM", locale)))
        }
        return listOfNotNull(head, time, firing.displayCategory).joinToString(" · ")
    }

    override fun postedBirthday(): PostedBirthday? {
        val current = manager.activeNotifications.firstOrNull { it.id == BirthdayId }?.notification ?: return null
        return PostedBirthday(
            Instant.ofEpochMilli(current.`when`),
            current.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty(),
            current.extras.getBooleanArray(AndroidBirthdayNames)?.toList().orEmpty(),
        )
    }

    override fun cancelBirthdays() = manager.cancel(BirthdayId)

    fun cancel(notificationId: Int) = manager.cancel(notificationId)

    /**
     * One notification for the overdue tasks that did not fit in the slot.
     * It has a fixed id, so the next slot's summary replaces this one, and it
     * opens the Tasks list, where the Overdue group is.
     */
    fun postNagSummary(count: Int): Boolean {
        if (count <= 0) return false
        ReminderChannels.ensure(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(TasksDeepLinks.uri())
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val open = PendingIntent.getActivity(
            context,
            NagSummaryId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val builder = NotificationCompat.Builder(context, ReminderChannels.channelFor(ReminderKind.Task))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.sys_overdue_summary_title))
            .setContentText(context.resources.getQuantityString(R.plurals.sys_overdue_summary, count, count))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(open)
        return notify(NagSummaryId, builder)
    }

    fun cancelNagSummary() = manager.cancel(NagSummaryId)

    /**
     * Posting is checked rather than attempted.
     *
     * Without `POST_NOTIFICATIONS` the framework drops the notification
     * silently, so the check costs nothing and makes the "reminders scheduled
     * but not permitted" state explicit -- which is exactly the state the
     * Notifications screen reports. The catch is belt and braces for a
     * receiver: a `SecurityException` here would take the whole broadcast down.
     */
    private fun notify(id: Int, builder: NotificationCompat.Builder): Boolean {
        // The check is inline rather than in a helper so lint can see it, and
        // it is a check rather than a try because the framework drops the post
        // silently -- making the "scheduled but not permitted" state explicit
        // is exactly what the Notifications screen reports.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return runCatching {
            if (!manager.areNotificationsEnabled()) return false
            val notification = builder.build()
            val channel = manager.getNotificationChannel(notification.channelId) ?: return false
            if (channel.importance == NotificationManager.IMPORTANCE_NONE) return false
            manager.notify(id, notification)
        }.isSuccess
    }

    private fun openIntent(firing: ReminderFiring): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(
                if (firing.isBirthday && firing.displayDate != null) AgendaDeepLinks.uri(firing.displayDate)
                else ReminderDeepLinks.uri(firing),
            )
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            firing.notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun actionIntent(firing: ReminderFiring, action: String): PendingIntent {
        val intent = Intent(context, ReminderActionReceiver::class.java).apply {
            this.action = action
            putExtra(ReminderActions.ExtraKey, firing.key)
        }
        return PendingIntent.getBroadcast(
            context,
            // The request code must differ per action, or the extras of the
            // first one would be reused for all of them.
            (firing.notificationId + action.hashCode()) and 0x7fffffff,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    /** A plain VIEW, so the meeting app or the browser handles the link. */
    private fun joinIntent(firing: ReminderFiring): PendingIntent? {
        if (firing.kind != ReminderKind.Event) return null
        val url = firing.meetingUrl ?: return null
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        return PendingIntent.getActivity(
            context,
            (firing.notificationId + JoinRequestKey.hashCode()) and 0x7fffffff,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun directionsIntent(firing: ReminderFiring): PendingIntent? {
        if (firing.kind != ReminderKind.Event) return null
        val mapIntent = eventLocationIntent(firing.location) ?: return null
        val chooser = Intent.createChooser(mapIntent, context.getString(R.string.sys_open_maps)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        return PendingIntent.getActivity(
            context,
            (firing.notificationId + DirectionsRequestKey.hashCode()) and 0x7fffffff,
            chooser,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private companion object {
        const val AndroidBirthdayNames = "calino.birthday.androidNames"
        const val BirthdayId = -0x42444159
        const val ConfirmationTimeoutMillis = 8_000L
        const val NagSummaryId = 0x4e414753
        const val DirectionsRequestKey = "directions"
        const val JoinRequestKey = "join"
    }
}
