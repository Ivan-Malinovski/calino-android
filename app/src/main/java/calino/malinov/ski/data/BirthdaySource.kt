package calino.malinov.ski.data

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import calino.malinov.ski.R
import calino.malinov.ski.data.model.BirthdaySettings
import calino.malinov.ski.data.model.DeviceBirthday
import calino.malinov.ski.data.repository.BirthdayOverlay
import calino.malinov.ski.platform.AndroidBirthdays
import calino.malinov.ski.widget.CalinoWidgets
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Owned by CalinoContainer. Only switches and the chosen minute survive the process. */
internal class BirthdaySource(
    private val context: Context,
    private val scope: CoroutineScope,
    private val changed: () -> Unit,
    private val permitted: () -> Boolean = { AndroidBirthdays.permitted(context) },
    private val monitor: (ContentObserver, Boolean) -> Unit,
) {
    private val prefs = context.getSharedPreferences("calino_birthdays", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(
        BirthdaySettings(
            calino = prefs.getBoolean("calino", false),
            android = prefs.getBoolean("android", false),
            notify = prefs.getBoolean("notify", false),
            time = LocalTime.ofSecondOfDay(prefs.getInt("minute", 540).coerceIn(0, 1439) * 60L),
            visible = prefs.getBoolean("visible", true),
        ),
    )
    val settings = state.asStateFlow()
    // The first read must also reconcile an empty provider. The last birthday
    // may have been deleted while a widget and the alarm outlived this process.
    private data class DeviceRead(val rows: List<DeviceBirthday> = emptyList(), val ready: Boolean = false)
    @Volatile private var device = DeviceRead()
    @Volatile private var reading: Job? = null
    @Volatile private var generation = 0L
    private val readLock = Mutex()
    private var observing = false
    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = refresh(debounce = true)
    }

    fun overlay(): BirthdayOverlay? = state.value.takeIf { it.enabled }?.let {
        val current = if (it.android && permitted()) device else DeviceRead()
        BirthdayOverlay(
            it, current.rows, LocalDate.now().year, context.getString(R.string.set_birthdays),
            loading = it.android && !current.ready,
        )
    }

    @Synchronized
    fun set(request: BirthdaySettings) {
        val safe = request.copy(android = request.android && permitted())
        val next = if (safe.enabled) safe else safe.copy(notify = false, visible = true)
        val old = state.value
        if (next == old) return
        prefs.edit().putBoolean("calino", next.calino).putBoolean("android", next.android)
            .putBoolean("visible", next.visible).putBoolean("notify", next.notify)
            .putInt("minute", next.time.toSecondOfDay() / 60).apply()
        state.value = next
        if (!next.android) {
            generation++
            reading?.cancel()
            reading = null
            device = DeviceRead()
        } else if (old.calino && !next.calino) {
            device = device.copy(rows = device.rows.map { it.copy(sourceId = null) })
        }
        if (old.android != next.android) observe(next.android)
        changed()
        if (next.android && (!old.android || next.calino != old.calino)) refresh()
    }

    /** Permission loss is an opt-out. Re-granting in Settings alone never resumes reads. */
    @Synchronized
    fun refresh(debounce: Boolean = false) {
        if (!state.value.android) return
        if (!permitted()) {
            set(state.value.copy(android = false))
            return
        }
        if (!observing) observe(true)
        val ticket = ++generation
        reading?.cancel()
        reading = scope.launch(Dispatchers.IO) {
            if (debounce) delay(350)
            val allowed = { ticket == generation && state.value.android && permitted() }
            val result = try {
                readLock.withLock {
                    AndroidBirthdays.read(context.contentResolver, state.value.calino, allowed)
                }
            } catch (_: SecurityException) {
                synchronized(this@BirthdaySource) {
                    if (ticket == generation) set(state.value.copy(android = false))
                }
                return@launch
            }
            synchronized(this@BirthdaySource) {
                if (ticket != generation) return@synchronized
                if (!permitted()) {
                    set(state.value.copy(android = false))
                } else {
                    // A failed query is not a deletion. Keep the last permitted
                    // view, but don't deliver unverified device names from it.
                    val next = if (result == null) device.copy(ready = false) else DeviceRead(result, ready = true)
                    if (device != next) {
                        device = next
                        changed()
                    }
                }
            }
        }
    }

    /** A cold worker or receiver can join the application startup query. */
    suspend fun refreshAndAwait() {
        synchronized(this) {
            if (state.value.android && (reading?.isActive != true || !permitted())) refresh()
        }
        awaitRead()
    }

    suspend fun awaitRead() {
        do {
            val current = reading
            current?.join()
        } while (reading !== current)
    }

    private fun observe(enable: Boolean) {
        observing = runCatching { monitor(observer, enable) }.isSuccess && enable
    }
}

private const val WorkName = "calino.android-birthdays"

internal fun monitorBirthdays(context: Context, observer: ContentObserver, enable: Boolean) {
    val manager = WorkManager.getInstance(context)
    if (!enable) {
        manager.cancelUniqueWork(WorkName)
        context.contentResolver.unregisterContentObserver(observer)
        return
    }
    // Android can kill the process on revocation. A bounded local reconciliation
    // also covers changes when no Activity, DAV account or reminder exists.
    manager.enqueueUniquePeriodicWork(
        WorkName, ExistingPeriodicWorkPolicy.KEEP,
        PeriodicWorkRequestBuilder<BirthdayRefreshWorker>(12, TimeUnit.HOURS)
            .setInitialDelay(12, TimeUnit.HOURS).build(),
    )
    context.contentResolver.registerContentObserver(ContactsContract.AUTHORITY_URI, true, observer)
}

class BirthdayRefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = CalinoContainer.get(applicationContext)
        container.refreshBirthdays()
        CalinoWidgets.update(applicationContext)
        return Result.success()
    }
}
