package calino.malinov.ski

import calino.malinov.ski.data.repository.enabledBirthdayBooks
import calino.malinov.ski.data.repository.forBirthdayDisplay
import calino.malinov.ski.data.model.BirthdayCalendarId
import calino.malinov.ski.data.model.isBirthdayId
import calino.malinov.ski.data.model.BirthdaySettings
import calino.malinov.ski.notify.isBirthday
import calino.malinov.ski.platform.AndroidBirthdays
import calino.malinov.ski.platform.SharedPhoto
import calino.malinov.ski.platform.grantedImportUri
import calino.malinov.ski.platform.readImportPhoto
import calino.malinov.ski.ui.components.CalinoPressPoint
import calino.malinov.ski.ui.components.SurfaceOriginBounds
import calino.malinov.ski.ui.components.applyOriginMorph
import calino.malinov.ski.ui.year.YearGrowFadeMillis
import calino.malinov.ski.ui.year.YearGrowHoldMillis
import calino.malinov.ski.ui.year.YearTileCornerRadius
import calino.malinov.ski.ui.components.LocalCalinoPressPoint
import calino.malinov.ski.ui.components.recordCalinoPressPoint
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.activity.compose.BackHandler
import calino.malinov.ski.ui.components.pockRouteIcon
import calino.malinov.ski.ui.components.PillRoute
import calino.malinov.ski.ui.components.pockRouteKey
import calino.malinov.ski.ui.components.AddPillCreate
import calino.malinov.ski.ui.components.AddPillMode
import android.app.Application
import android.view.KeyEvent
import android.content.Intent
import android.provider.CalendarContract
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.core.content.FileProvider
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import calino.malinov.ski.data.caldav.CalDavConnectionManager
import calino.malinov.ski.data.caldav.CalDavDiscovery
import calino.malinov.ski.data.caldav.CalDavFetcher
import calino.malinov.ski.data.caldav.CalDavWriter
import calino.malinov.ski.data.caldav.normalizedCalendarAddress
import calino.malinov.ski.data.caldav.CardDavWriter
import calino.malinov.ski.data.caldav.CredentialStore
import calino.malinov.ski.data.caldav.DavHttp
import calino.malinov.ski.data.caldav.KeystoreCredentialStore
import calino.malinov.ski.data.caldav.SharedPreferencesAccountPersistence
import calino.malinov.ski.data.model.CalDavCalendar
import calino.malinov.ski.data.model.CalDavForm
import calino.malinov.ski.data.model.CalendarProtocol
import calino.malinov.ski.data.ical.IcsImportBatch
import calino.malinov.ski.data.ical.IcsInterop
import calino.malinov.ski.data.caldav.FileCalendarCache
import calino.malinov.ski.data.repository.CalDavRepository
import calino.malinov.ski.data.sync.BackgroundSyncCadence
import calino.malinov.ski.data.sync.BackgroundSyncStatus
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.CompositingStrategy
import calino.malinov.ski.ui.components.drawCalendarWithSoftAgendaEdge
import calino.malinov.ski.ui.surfaces.AgendaStartRequest
import calino.malinov.ski.ui.components.drawCalendarIntoYearTile
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import calino.malinov.ski.data.model.CalDavAccount
import calino.malinov.ski.data.model.WebcalForm
import calino.malinov.ski.data.model.WebcalSubscription
import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.data.model.Reminder
import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.data.model.occursOn
import calino.malinov.ski.data.model.placementDate
import calino.malinov.ski.data.model.JournalEntry
import calino.malinov.ski.data.model.Contact
import calino.malinov.ski.data.model.NewContact
import calino.malinov.ski.data.model.toNewContact
import calino.malinov.ski.data.model.derivedDisplayName
import calino.malinov.ski.data.model.contactReminderEvent
import calino.malinov.ski.data.model.NewEvent
import calino.malinov.ski.data.model.NewJournal
import calino.malinov.ski.state.defaultEventCalendarId
import calino.malinov.ski.state.eventDestinationCalendars
import calino.malinov.ski.data.repository.setCancelled
import calino.malinov.ski.state.isRecurringTask
import calino.malinov.ski.state.weekTask
import calino.malinov.ski.state.scheduledTask
import calino.malinov.ski.util.startOfWeek
import calino.malinov.ski.data.model.NewTask
import calino.malinov.ski.data.model.EditorDraft
import calino.malinov.ski.data.model.blankEditorDraft
import calino.malinov.ski.data.model.editorDraftFor
import calino.malinov.ski.data.ai.AiEventCandidate
import calino.malinov.ski.data.ai.AiVisionClient
import calino.malinov.ski.data.ai.AiVisionSettings
import calino.malinov.ski.data.ai.AiVisionSettingsStore
import calino.malinov.ski.data.parser.PocQuickAddKind
import calino.malinov.ski.data.search.CalinoSearchResult
import calino.malinov.ski.data.search.resolveCurrentSearchResult
import calino.malinov.ski.data.repository.CalDavAccountStore
import calino.malinov.ski.data.repository.CalDavClient
import calino.malinov.ski.data.repository.CalinoRepository
import calino.malinov.ski.data.repository.CalinoSnapshot
import calino.malinov.ski.data.CalinoContainer
import calino.malinov.ski.data.update.AppUpdateChecker
import calino.malinov.ski.data.update.AppUpdateState
import calino.malinov.ski.notify.LocalNotificationPermission
import calino.malinov.ski.notify.localReminderKey
import calino.malinov.ski.notify.ReminderChannels
import calino.malinov.ski.notify.AgendaDeepLinks
import calino.malinov.ski.data.repository.displayTitle
import calino.malinov.ski.notify.ReminderDeepLink
import calino.malinov.ski.notify.ReminderDeepLinks
import calino.malinov.ski.notify.ReminderKind
import calino.malinov.ski.notify.rememberNotificationPermission
import calino.malinov.ski.data.repository.FixtureRepository
import calino.malinov.ski.data.repository.UndoableChange
import calino.malinov.ski.ui.components.SubtaskCompletionPrompt
import calino.malinov.ski.ui.components.SubtaskCompletionRequest
import calino.malinov.ski.data.repository.WriteResult
import calino.malinov.ski.data.repository.PendingChange
import calino.malinov.ski.data.repository.reparentTask
import calino.malinov.ski.data.repository.duplicateTask
import calino.malinov.ski.data.repository.duplicateEvent
import calino.malinov.ski.data.repository.convertTaskToEvent
import calino.malinov.ski.data.repository.convertEventToTask
import calino.malinov.ski.platform.AndroidCalendarId
import calino.malinov.ski.platform.AndroidCalendarSource
import calino.malinov.ski.data.repository.moveEventToDate
import calino.malinov.ski.data.repository.moveEventToDateTime
import calino.malinov.ski.data.repository.resizeEvent
import calino.malinov.ski.data.repository.accepts
import calino.malinov.ski.data.model.RecurrenceEditScope
import calino.malinov.ski.design.CalinoMotion
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.design.CalinoSpacing
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.core.view.WindowCompat
import calino.malinov.ski.design.CalinoTheme
import calino.malinov.ski.design.CalinoThemes
import calino.malinov.ski.util.CalinoThemeChoice
import androidx.compose.ui.unit.Density
import calino.malinov.ski.state.LocalTaskLookup
import calino.malinov.ski.state.SampleClock
import calino.malinov.ski.state.CalinoFoldPosture
import calino.malinov.ski.state.LocalFoldPosture
import kotlin.math.roundToInt
import calino.malinov.ski.state.CalinoWindowClass
import calino.malinov.ski.state.calinoLayoutSpec
import calino.malinov.ski.state.LocalHingeOpenness
import calino.malinov.ski.state.hingeOpenness
import calino.malinov.ski.state.foldPostureOf
import calino.malinov.ski.state.LocalCalinoNow
import calino.malinov.ski.state.CalinoSyncStatus
import calino.malinov.ski.state.LocalCalinoSync
import calino.malinov.ski.state.LocalCalinoPreferences
import calino.malinov.ski.state.LocalCalinoDeviceDefaults
import calino.malinov.ski.state.rememberCalinoDeviceDefaults
import calino.malinov.ski.state.SharedPreferencesPreferenceStore
import calino.malinov.ski.state.rememberCalinoPreferences
import calino.malinov.ski.state.rememberCalinoNow
import calino.malinov.ski.state.FeatureAvailability
import calino.malinov.ski.state.featureAvailabilityAfter
import calino.malinov.ski.design.CalinoTypography
import calino.malinov.ski.state.EndLaneWidthDp
import calino.malinov.ski.state.shouldSplit
import calino.malinov.ski.state.PocReturnTarget
import calino.malinov.ski.ui.components.AddPill
import calino.malinov.ski.ui.components.DayPaneDivider
import calino.malinov.ski.ui.components.rememberSplitDayPaneState
import calino.malinov.ski.ui.surfaces.DayPane
import calino.malinov.ski.state.tasksDueOn
import calino.malinov.ski.state.foldSplitProgress
import calino.malinov.ski.util.EventDateIndex
import calino.malinov.ski.ui.components.CalinoPillLane
import calino.malinov.ski.ui.components.CalinoPillFeedback
import calino.malinov.ski.ui.components.LocalCalinoPillLane
import calino.malinov.ski.ui.components.PillWriteKind
import calino.malinov.ski.ui.components.CalinoIcon
import calino.malinov.ski.ui.components.CalinoToast
import calino.malinov.ski.ui.components.NavSidebar
import calino.malinov.ski.util.localizedReason
import calino.malinov.ski.ui.components.pockRouteLabel
import calino.malinov.ski.ui.home.HomeScreen
import calino.malinov.ski.ui.home.PillSwipeDays
import calino.malinov.ski.ui.range.RangeScreen
import calino.malinov.ski.ui.home.CalendarEdge
import calino.malinov.ski.ui.home.CalendarEdgeTransition
import androidx.compose.ui.semantics.clearAndSetSemantics
import calino.malinov.ski.ui.year.YearScreen
import calino.malinov.ski.ui.components.SwipeDownDismiss
import calino.malinov.ski.ui.surfaces.DayModalSurface
import calino.malinov.ski.ui.surfaces.EventDetail
import calino.malinov.ski.ui.surfaces.EventDeleteDialog
import calino.malinov.ski.ui.surfaces.TaskDeleteSheet
import calino.malinov.ski.ui.surfaces.isRecurringEvent
import calino.malinov.ski.ui.surfaces.TaskDetail
import calino.malinov.ski.ui.surfaces.NotificationsSurface
import calino.malinov.ski.ui.surfaces.RecentlyDeletedSurface
import calino.malinov.ski.ui.surfaces.rememberNotificationSurfaceState
import calino.malinov.ski.ui.surfaces.AgendaScreen
import calino.malinov.ski.ui.surfaces.CalendarAccountsSurface
import calino.malinov.ski.ui.surfaces.PockRoute
import calino.malinov.ski.ui.surfaces.detailOriginRootRoute
import calino.malinov.ski.ui.surfaces.QuickAddKind
import calino.malinov.ski.ui.surfaces.QuickAddSheet
import calino.malinov.ski.ui.surfaces.QuickAddSheetState
import calino.malinov.ski.ui.surfaces.toParserKind
import calino.malinov.ski.ui.surfaces.JournalSurface
import calino.malinov.ski.ui.surfaces.ContactsSurface
import calino.malinov.ski.ui.surfaces.CategoryCatalog
import calino.malinov.ski.ui.surfaces.SettingsSurface
import calino.malinov.ski.ui.surfaces.CalinoSearchCommand
import calino.malinov.ski.ui.surfaces.CalinoSearchSheet
import calino.malinov.ski.ui.surfaces.Tasks
import calino.malinov.ski.ui.surfaces.TaskMenuAction
import calino.malinov.ski.ui.surfaces.EventMenuAction
import calino.malinov.ski.ui.surfaces.AiCandidateReview
import calino.malinov.ski.ui.surfaces.AiProcessingOverlay
import calino.malinov.ski.ui.surfaces.defaultEventDeleteScope
import calino.malinov.ski.ui.surfaces.updateLauncherShortcuts
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect

private val PredictiveBackEasing = CubicBezierEasing(0f, 0f, 0f, 1f)
private const val PredictiveBackFadeThreshold = .35f

private fun fallbackRescheduleDate(
    taskDate: LocalDate?,
    selectedDate: LocalDate,
    today: LocalDate,
): LocalDate = maxOf(
    today.plusDays(1),
    taskDate?.plusDays(1) ?: selectedDate.plusDays(1),
)

private val LocalDateSaver = Saver<LocalDate, Long>(
    save = { it.toEpochDay() },
    restore = { LocalDate.ofEpochDay(it) },
)

private val RouteSaver = Saver<PockRoute, String>(
    save = { it.saveableKey() },
    restore = { key ->
        when (key) {
            "agenda" -> PockRoute.Agenda
            "year" -> PockRoute.Year
            "range" -> PockRoute.Range
            "detail" -> PockRoute.Detail
            "task-detail" -> PockRoute.TaskDetail
            "tasks" -> PockRoute.Tasks
            "journal" -> PockRoute.Journal
            "contacts" -> PockRoute.Contacts
            "settings" -> PockRoute.Settings
            "accounts" -> PockRoute.Accounts
            "quick-add" -> PockRoute.QuickAdd
            "notifications" -> PockRoute.Notifications
            "recently-deleted" -> PockRoute.RecentlyDeleted
            else -> PockRoute.Day
        }
    },
)

private val ReturnTargetSaver = Saver<PocReturnTarget, String>(
    save = { it.name },
    restore = { value -> runCatching { PocReturnTarget.valueOf(value) }.getOrDefault(PocReturnTarget.Calendar) },
)

private val QuickAddKindSaver = Saver<QuickAddKind, String>(
    save = { it.name },
    restore = { value -> runCatching { QuickAddKind.valueOf(value) }.getOrDefault(QuickAddKind.Event) },
)

private fun PockRoute.saveableKey(): String = when (this) {
    PockRoute.Day -> "calendar"
    PockRoute.Year -> "year"
    PockRoute.Range -> "range"
    PockRoute.Agenda -> "agenda"
    PockRoute.Detail -> "detail"
    PockRoute.TaskDetail -> "task-detail"
    PockRoute.Tasks -> "tasks"
    PockRoute.Journal -> "journal"
    PockRoute.Contacts -> "contacts"
    PockRoute.Settings -> "settings"
    PockRoute.Accounts -> "accounts"
    PockRoute.QuickAdd -> "quick-add"
    PockRoute.Notifications -> "notifications"
    PockRoute.RecentlyDeleted -> "recently-deleted"
}

private fun PockRoute.rootOrder(): Int = when (this) {
    PockRoute.Day -> 0
    PockRoute.Year -> 1
    PockRoute.Range -> 2
    PockRoute.Agenda -> 3
    PockRoute.Tasks -> 4
    PockRoute.Journal -> 5
    PockRoute.Contacts -> 6
    PockRoute.Settings -> 7
    PockRoute.Accounts -> 8
    // Detail and notification previews are pushed destinations. Keeping them
    // after the root destinations makes opening them enter from the right and
    // returning from them reverse the same motion, instead of treating them
    // as another instance of the calendar route.
    PockRoute.Detail -> 9
    PockRoute.TaskDetail -> 9
    PockRoute.Notifications -> 9
    PockRoute.RecentlyDeleted -> 9
    PockRoute.QuickAdd -> 9
}

data class CalendarViewRequest(val date: LocalDate? = null, val eventId: String? = null)

/** A link to an ordinary event can outlive calendar visibility. Keep its
 * own page when the visible day has no such event, even if it has neighbours. */
internal fun eventDetailPages(target: CalEvent, visible: List<CalEvent>, day: LocalDate): List<CalEvent> {
    val pages = visible.filter { it.occursOn(day) }
    if (pages.none { it.id == target.id }) return listOf(target)
    return pages.sortedWith(compareBy<CalEvent> { !it.allDay }
        .thenBy { it.start?.toLocalTime() }.thenBy { it.id })
}

/** What a hardware-keyboard shortcut asked for; the composition decides what it means. */
enum class CalinoHotkey { Search, NewEvent, Dismiss }

class MainActivity : ComponentActivity() {
    internal var incomingImage by mutableStateOf<SharedPhoto?>(null)
        private set
    var incomingCalendar by mutableStateOf<Uri?>(null)
        private set
    var incomingText by mutableStateOf<String?>(null)
        private set
    var incomingEventDraft by mutableStateOf<EditorDraft?>(null)
        private set
    var incomingEventKey by mutableStateOf<String?>(null)
        private set
    var aiShortcutRequest by mutableIntStateOf(0)
        private set
    var searchShortcutPending by mutableStateOf(false)
        private set

    /**
     * A hardware-keyboard shortcut waiting for the composition to act on it.
     * Held like the other pending requests: the composition owns the routes and
     * the sheets, so the Activity only reports the key.
     */
    var hotkeyRequest by mutableStateOf<CalinoHotkey?>(null)
        private set

    fun consumeHotkey(): CalinoHotkey? = hotkeyRequest.also { hotkeyRequest = null }

    /**
     * A keyboard cover on a Fold is a real keyboard, and the web app's palette is
     * reached with one: Cmd/Ctrl+K for search, Cmd/Ctrl+N for a new event, Esc to
     * close what is open. Handled before focus so a text field cannot swallow
     * them, and only for the plain press (no repeats, no Alt combos).
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        // `onKeyDown` rather than `dispatchKeyEvent`: the latter is a restricted
        // API on ComponentActivity (lint), and a chord with a modifier is not
        // something a focused text field consumes, so it still reaches here.
        if (event.repeatCount == 0 && !event.isAltPressed) {
            val withCommand = event.isCtrlPressed || event.isMetaPressed
            when {
                keyCode == KeyEvent.KEYCODE_ESCAPE -> {
                    hotkeyRequest = CalinoHotkey.Dismiss
                    return true
                }
                withCommand && keyCode == KeyEvent.KEYCODE_K -> {
                    hotkeyRequest = CalinoHotkey.Search
                    return true
                }
                withCommand && keyCode == KeyEvent.KEYCODE_N -> {
                    hotkeyRequest = CalinoHotkey.NewEvent
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    /**
     * Settings asking Calino to add an account, through the account
     * authenticator. Held like the other pending intents because the
     * composition that owns the route does not exist yet on a cold start.
     */
    var addAccountPending by mutableStateOf(false)
        private set

    /** A "sync problem" notification was tapped; open the queued changes. */
    var syncIssuesPending by mutableStateOf(false)
        private set

    fun consumeSyncIssues() { syncIssuesPending = false }

    /**
     * A notification tap, waiting for a snapshot that can resolve it.
     *
     * Held rather than acted on: a cold start arrives here before the calendar
     * data does, and the record the link names may not exist yet.
     */
    var pendingReminderLink by mutableStateOf<ReminderDeepLink?>(null)
        private set

    /**
     * A widget tap on a day header: "show me the calendar on this date".
     *
     * Separate from [pendingReminderLink] because it needs no snapshot to
     * resolve -- a date is a date -- but it is still held rather than applied,
     * because the composition that owns the selected date does not exist yet
     * when a cold start parses the intent.
     */
    var pendingAgendaDate by mutableStateOf<LocalDate?>(null)
        private set

    /** The overdue-nag summary was tapped: show the Tasks list. */
    var tasksPending by mutableStateOf(false)
        private set

    fun consumeTasks() { tasksPending = false }

    var pendingCalendarView by mutableStateOf<CalendarViewRequest?>(null)
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ReminderChannels.ensure(this)
        consumeLauncherShortcut(intent)
        consumeAiIntent(intent)
        consumeReminderIntent(intent)
        consumeInteropIntent(intent)
        consumeCalendarViewIntent(intent)
        enableEdgeToEdge()
        setContent { CalinoApp() }
    }

    override fun onStart() {
        super.onStart()
        CalinoContainer.get(application).setForeground(true)
    }

    override fun onStop() {
        CalinoContainer.get(application).setForeground(false)
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeLauncherShortcut(intent)
        consumeAiIntent(intent)
        consumeReminderIntent(intent)
        consumeInteropIntent(intent)
        consumeCalendarViewIntent(intent)
    }

    internal fun consumeIncomingImage(share: SharedPhoto): Boolean {
        if (incomingImage !== share) return false
        incomingImage = null
        return true
    }

    fun consumeIncomingCalendar() { incomingCalendar = null }
    fun acceptIncomingCalendar(uri: Uri) { incomingCalendar = uri }
    fun consumeIncomingText() { incomingText = null }
    fun consumeIncomingEventDraft() { incomingEventDraft = null; incomingEventKey = null }

    fun consumeReminderLink() { pendingReminderLink = null }

    fun consumeAgendaDate() { pendingAgendaDate = null }

    fun consumeCalendarView() { pendingCalendarView = null }

    private fun consumeCalendarViewIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val uri = intent.data
        when {
            uri == null && intent.type == null -> pendingCalendarView = CalendarViewRequest()
            uri?.scheme == "content" && uri.authority == CalendarContract.AUTHORITY &&
                uri.pathSegments.firstOrNull() == "time" -> {
                val millis = uri.lastPathSegment?.toLongOrNull() ?: return
                pendingCalendarView = CalendarViewRequest(
                    date = java.time.Instant.ofEpochMilli(millis)
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate(),
                )
            }
            uri?.scheme == "content" && uri.authority == CalendarContract.AUTHORITY &&
                uri.pathSegments.firstOrNull() == "events" -> {
                val rowId = uri.lastPathSegment?.toLongOrNull() ?: return
                val occurrenceStart = intent.getLongExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, -1L)
                var date = occurrenceStart.takeIf { it >= 0 }?.let {
                    java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                }
                var eventId: String? = null
                if (checkSelfPermission(android.Manifest.permission.READ_CALENDAR) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    try {
                        contentResolver.query(
                            uri,
                            arrayOf(CalendarContract.Events._SYNC_ID, CalendarContract.Events.DTSTART,
                                CalendarContract.Events.ALL_DAY, CalendarContract.Events.CALENDAR_ID),
                            null, null, null,
                        )?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val start = occurrenceStart.takeIf { it >= 0 } ?: cursor.getLong(1)
                                val zone = if (cursor.getInt(2) != 0) java.time.ZoneOffset.UTC
                                    else java.time.ZoneId.systemDefault()
                                date = java.time.Instant.ofEpochMilli(start).atZone(zone).toLocalDate()
                                val calendarUri = android.content.ContentUris.withAppendedId(
                                    CalendarContract.Calendars.CONTENT_URI, cursor.getLong(3),
                                )
                                contentResolver.query(calendarUri,
                                    arrayOf(CalendarContract.Calendars.ACCOUNT_TYPE), null, null, null,
                                )?.use { calendar ->
                                    if (calendar.moveToFirst()) {
                                        eventId = if (calendar.getString(0) == getString(R.string.calino_account_type))
                                            cursor.getString(0)
                                        else calino.malinov.ski.platform.AndroidCalendarId.event(rowId, start)
                                    }
                                }
                            }
                        }
                    } catch (_: SecurityException) {
                        // A revoked provider permission still leaves the calendar route usable.
                    }
                }
                pendingCalendarView = CalendarViewRequest(date, eventId)
            }
        }
    }

    fun consumeSearchShortcut() { searchShortcutPending = false }

    fun consumeAddAccount() { addAccountPending = false }

    private fun consumeLauncherShortcut(intent: Intent?) {
        if (intent?.action == ActionSearch || intent?.action == Intent.ACTION_SEARCH) searchShortcutPending = true
        if (intent?.action == ActionAddAccount) addAccountPending = true
    }

    private fun consumeReminderIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val raw = intent.data?.toString()
        ReminderDeepLinks.parse(raw)?.let { pendingReminderLink = it }
        if (calino.malinov.ski.notify.SyncIssueNotifier.isDeepLink(raw)) syncIssuesPending = true
        AgendaDeepLinks.parse(raw)?.let { pendingAgendaDate = it }
        if (calino.malinov.ski.notify.TasksDeepLinks.isDeepLink(raw)) tasksPending = true
    }

    private fun consumeAiIntent(intent: Intent?) {
        if (intent == null) return
        if ((intent.action == Intent.ACTION_SEND || intent.action == Intent.ACTION_SEND_MULTIPLE) &&
            intent.type?.startsWith("image/", ignoreCase = true) == true
        ) {
            incomingImage = SharedPhoto.from(this, intent)
        } else if (intent.data?.host == "ai-photo-import") {
            aiShortcutRequest += 1
        }
    }

    private fun consumeInteropIntent(intent: Intent?) {
        intent ?: return
        when {
            intent.action == Intent.ACTION_SEND && intent.type == "text/plain" ->
                incomingText = intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { it.isNotBlank() }
            intent.action == Intent.ACTION_SEND &&
                (intent.type?.contains("calendar", ignoreCase = true) == true ||
                    intent.type.equals("application/ics", ignoreCase = true)) -> {
                @Suppress("DEPRECATION")
                incomingCalendar = intent.getParcelableExtra(Intent.EXTRA_STREAM)
                    ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
            }
            intent.action == Intent.ACTION_VIEW && intent.data != null &&
                (intent.type?.contains("calendar", ignoreCase = true) == true ||
                    intent.type.equals("application/ics", ignoreCase = true) ||
                    intent.data?.lastPathSegment?.endsWith(".ics", ignoreCase = true) == true) ->
                incomingCalendar = intent.data
            intent.action == ActionDraftTask -> {
                incomingEventKey = null
                val dueMinute = intent.getIntExtra(ExtraTaskDueMinute, -1)
                val title = intent.getStringExtra(ExtraTaskTitle).orEmpty()
                incomingEventDraft = EditorDraft(
                    kind = PocQuickAddKind.Task,
                    rawInput = title,
                    title = title,
                    date = java.time.LocalDate.ofEpochDay(
                        intent.getLongExtra(ExtraTaskDueDay, java.time.LocalDate.now().toEpochDay()),
                    ),
                    startTime = dueMinute.takeIf { it in 0 until 24 * 60 }
                        ?.let { java.time.LocalTime.MIDNIGHT.plusMinutes(it.toLong()) },
                    touched = calino.malinov.ski.data.model.EditorField.entries.toSet(),
                )
            }
            intent.action == Intent.ACTION_INSERT || intent.action == Intent.ACTION_EDIT -> {
                incomingEventKey = if (intent.action == Intent.ACTION_EDIT) {
                    intent.getStringExtra("calino.malinov.ski.extra.EVENT_ID")
                        ?: intent.getStringExtra("calino.malinov.ski.extra.EVENT_UID")
                } else null
                val begin = intent.getLongExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, -1L)
                val end = intent.getLongExtra(CalendarContract.EXTRA_EVENT_END_TIME, -1L)
                val zone = java.time.ZoneId.systemDefault()
                val start = begin.takeIf { it >= 0 }?.let { java.time.Instant.ofEpochMilli(it).atZone(zone).toLocalDateTime() }
                val allDay = intent.getBooleanExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, false)
                incomingEventDraft = EditorDraft(
                    kind = PocQuickAddKind.Event,
                    rawInput = intent.getStringExtra(CalendarContract.Events.TITLE).orEmpty(),
                    title = intent.getStringExtra(CalendarContract.Events.TITLE).orEmpty(),
                    date = start?.toLocalDate() ?: java.time.LocalDate.now(),
                    startTime = if (allDay) null else start?.toLocalTime(),
                    durationMinutes = if (begin >= 0 && end > begin) ((end - begin) / 60_000L).toInt() else 60,
                    allDay = allDay,
                    location = intent.getStringExtra(CalendarContract.Events.EVENT_LOCATION),
                    description = intent.getStringExtra(CalendarContract.Events.DESCRIPTION),
                    attendees = intent.getStringExtra(Intent.EXTRA_EMAIL)?.split(',')
                        ?.map(String::trim)?.filter(String::isNotEmpty)
                        ?.map { calino.malinov.ski.data.model.Attendee(it, it) }.orEmpty(),
                    touched = calino.malinov.ski.data.model.EditorField.entries.toSet(),
                )
            }
        }
    }

    companion object {
        private const val ActionSearch = "calino.malinov.ski.action.SEARCH"

        /** Sent by [calino.malinov.ski.platform.CalinoAuthenticator]. */
        const val ActionAddAccount = "calino.malinov.ski.action.ADD_ACCOUNT"

        /**
         * A prefilled task editor, from an assistant's draftTask. Explicit
         * intents only; it opens the editor and never saves on its own.
         */
        const val ActionDraftTask = "calino.malinov.ski.action.DRAFT_TASK"
        const val ExtraTaskTitle = "calino.malinov.ski.extra.TASK_TITLE"
        const val ExtraTaskDueDay = "calino.malinov.ski.extra.TASK_DUE_DAY"
        const val ExtraTaskDueMinute = "calino.malinov.ski.extra.TASK_DUE_MINUTE"
    }
}

/**
 * Compose-state facade over the process-wide [CalinoContainer].
 *
 * Two repositories exist and one is active at a time. With no account
 * connected the fixture repository serves the sample data, so
 * the app is never an empty shell; connecting an account switches to the
 * CalDAV-backed one. [activeRepository] is Compose state, so the swap
 * recomposes and the observer bridge re-subscribes on its own.
 *
 * The data layer itself no longer lives here. A notification action arrives in
 * a receiver with no Activity and must write through the same repository and
 * the same durable queue, so construction moved to [CalinoContainer] and this
 * class kept only the job Compose actually needs: mirroring that state into
 * the composition. See the comment on the container for the full reasoning.
 */
class PocRepositoryViewModel(application: Application) : AndroidViewModel(application) {

    private val container = CalinoContainer.get(application)

    val accountStore get() = container.accountStore

    val webcalStore get() = container.webcalStore

    /** Display preferences (clock, and whatever joins it), persisted. */
    val preferenceStore get() = container.preferenceStore

    /** Bumped when a settings sync rewrites the store underneath Compose. */
    val settingsRevision = container.settingsRevision.asStateFlow()

    /** Real discovery. This is the seam `FixtureCalDavClient` used to fill. */
    val calDavClient: CalDavClient get() = container.calDavClient

    private val repositoryState = mutableStateOf(container.activeRepository)
    val activeRepository: CalinoRepository get() = repositoryState.value

    private val installedVersion = application.packageManager
        .getPackageInfo(application.packageName, 0).versionName.orEmpty()
    private val appUpdateChecker = AppUpdateChecker(application, installedVersion)

    // False in the Google Play build (-PplayStore=true): Play updates the app,
    // and its policy rules out pointing people at another source for updates.
    private val appUpdateCheckEnabled =
        application.resources.getBoolean(R.bool.calino_update_check_enabled)
    var appUpdateState by mutableStateOf(
        if (appUpdateCheckEnabled) appUpdateChecker.cachedState() else AppUpdateState(),
    )
        private set

    private val hasAccountsState = mutableStateOf(container.hasAccounts)
    private val hasLiveDataState = mutableStateOf(container.hasLiveData)
    var backgroundSyncCadence by mutableStateOf(container.backgroundSyncStore.cadence())
        private set
    var backgroundSyncStatus by mutableStateOf(container.backgroundSyncStore.status())
        private set
    private val syncStatusHandler = Handler(Looper.getMainLooper())
    private val backgroundSyncSubscription = container.backgroundSyncStore.observe { store ->
        val latestCadence = store.cadence()
        val latestStatus = store.status()
        syncStatusHandler.post {
            backgroundSyncCadence = latestCadence
            backgroundSyncStatus = latestStatus
        }
    }

    /** Whether any CalDAV account is connected. Drives the calendar's anchor date. */
    val hasAccounts: Boolean get() = hasAccountsState.value

    /** CalDAV or a webcal overlay: not the frozen fixture. */
    val hasLiveData: Boolean get() = hasLiveDataState.value

    private val repositorySubscription = container.observeRepository { repository ->
        repositoryState.value = repository
        hasAccountsState.value = container.hasAccounts
        hasLiveDataState.value = container.hasLiveData
    }

    init {
        // A persisted account restores and refetches without asking for the
        // password again; the credential store still holds it.
        container.ensureConnected()
        container.startReminderScheduling()
        container.startWidgetUpdates()
        container.scope.launch { runCatching { container.syncConnectedAccounts() } }
        syncState()
    }

    override fun onCleared() {
        super.onCleared()
        repositorySubscription.close()
        backgroundSyncSubscription.close()
    }

    suspend fun importAccounts(forms: List<CalDavForm>) {
        container.importAccounts(forms)
        syncState()
    }

    fun onAccountConnected(form: CalDavForm, calendars: List<CalDavCalendar>) {
        container.onAccountConnected(form, calendars)
        syncState()
    }

    fun onCalendarEnabled(accountId: String, calendarId: String, enabled: Boolean) {
        container.accountStore.setCalendarEnabled(accountId, calendarId, enabled)
        container.onCalendarsToggled()
    }

    fun onCalendarVisibilityChanged(accountId: String, calendarId: String, visible: Boolean) {
        container.accountStore.updateCalendarPresentation(accountId, calendarId, visible = visible)
        container.onCalendarsToggled()
    }

    /** Many calendars at once: one stored write and one sync, not one of each per calendar. */
    fun onCalendarsVisibilityChanged(visibility: Map<String, Map<String, Boolean>>) {
        if (visibility.isEmpty()) return
        container.accountStore.updateCalendarsVisibility(visibility)
        container.onCalendarsToggled()
    }

    fun onCalendarTasksChanged(accountId: String, calendarId: String, show: Boolean) {
        container.accountStore.updateCalendarPresentation(accountId, calendarId, showTasksInViews = show)
        container.onCalendarsToggled()
    }

    fun onCalendarRenamed(accountId: String, calendarId: String, name: String) {
        container.accountStore.updateCalendarPresentation(accountId, calendarId, name = name)
        container.onCalendarsToggled()
    }

    fun onCalendarColorChanged(accountId: String, calendarId: String, color: Long) {
        container.accountStore.updateCalendarPresentation(accountId, calendarId, color = color)
        container.onCalendarsToggled()
    }

    /** The calendars published into Android's calendar store. */
    var projectedCalendarIds by mutableStateOf(container.projectedCalendarIds.orEmpty())
        private set

    fun onProjectedCalendarsChanged(ids: Set<String>) {
        container.setProjectedCalendars(ids)
        projectedCalendarIds = container.projectedCalendarIds.orEmpty()
    }

    val birthdaySettings get() = container.birthdaySettings
    fun setBirthdays(settings: BirthdaySettings) = container.setBirthdays(settings)

    /** The device's own calendars Calino shows, and which it reminds for. */
    var importedCalendarIds by mutableStateOf(container.importedCalendars)
        private set

    var importedReminderCalendarIds by mutableStateOf(container.importedReminderCalendarIds)
        private set

    var writableImportedCalendarIds by mutableStateOf(container.writableImportedCalendarIds)
        private set

    /**
     * The device's calendars, as a roster to choose from.
     *
     * Read on demand rather than observed: which calendars *exist* changes
     * when an account is added in system Settings, which is a trip out of
     * Calino and back. Their contents are followed by a content observer in
     * the container; this is only the list of names.
     */
    fun availableDeviceCalendars(): List<AndroidCalendarSource.ImportableCalendar> =
        AndroidCalendarSource.availableCalendars(getApplication())

    fun onImportedCalendarsChanged(ids: Set<String>) {
        container.setImportedCalendars(ids)
        importedCalendarIds = container.importedCalendars
        importedReminderCalendarIds = container.importedReminderCalendarIds
        writableImportedCalendarIds = container.writableImportedCalendarIds
    }

    fun onWritableImportedCalendarsChanged(ids: Set<String>) {
        container.setWritableImportedCalendars(ids)
        writableImportedCalendarIds = container.writableImportedCalendarIds
    }

    fun onImportedReminderCalendarsChanged(ids: Set<String>) {
        container.setImportedReminderCalendars(ids)
        importedReminderCalendarIds = container.importedReminderCalendarIds
    }

    fun onAddressBookEnabled(accountId: String, addressBookId: String, enabled: Boolean) {
        container.accountStore.setAddressBookEnabled(accountId, addressBookId, enabled)
        container.onCalendarsToggled()
    }

    fun onAccountProtocolChanged(accountId: String, protocol: CalendarProtocol) {
        if (container.onAccountProtocolChanged(accountId, protocol)) syncState()
    }

    fun onAccountCertificateChanged(accountId: String, alias: String?) {
        container.onAccountCertificateChanged(accountId, alias)
        syncState()
    }

    fun onAccountRemoved(accountId: String) {
        container.onAccountRemoved(accountId)
        syncState()
    }

    fun drainPendingWrites() = container.calDavRepository.drainPendingWrites()

    fun checkForAppUpdate() {
        if (!appUpdateCheckEnabled) return
        // Debug builds are installed beside release and carry a suffixed
        // version. They must not interrupt deterministic device tests or ask
        // developers to replace the build they are actively testing.
        if (getApplication<Application>().applicationInfo.flags and
            android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
        ) return
        viewModelScope.launch { appUpdateState = appUpdateChecker.check() }
    }

    fun dismissAppUpdate() {
        appUpdateState.available?.let { appUpdateState = appUpdateChecker.dismiss(it) }
    }

    fun showAppUpdate() {
        if (appUpdateState.available != null) {
            appUpdateState = appUpdateState.copy(promptVisible = true)
        }
    }

    fun refreshImportedCalendars() = container.refreshImportedCalendars()

    // Sample mode (no account) keeps its own in-memory trash so Recently deleted
    // works in a demo; a connected account uses the durable CalDAV trash.
    private val inSampleMode get() = container.activeRepository === container.fixtureRepository

    fun trashedItems() =
        if (inSampleMode) container.fixtureRepository.trashedItems() else container.calDavRepository.trashedItems()

    fun deleteTrashed(entryId: String) =
        if (inSampleMode) container.fixtureRepository.deleteTrashed(entryId) else container.calDavRepository.deleteTrashed(entryId)

    fun emptyTrash() =
        if (inSampleMode) container.fixtureRepository.emptyTrash() else container.calDavRepository.emptyTrash()

    suspend fun restoreFromTrash(entryId: String) =
        if (inSampleMode) container.fixtureRepository.restoreFromTrash(entryId) else container.calDavRepository.restoreFromTrash(entryId)

    fun pendingChanges(): List<PendingChange> = container.calDavRepository.pendingChanges()

    fun retryPendingChange(id: String): Boolean = container.calDavRepository.retryPendingChange(id)

    fun discardPendingChange(id: String): Boolean = container.calDavRepository.discardPendingChange(id)

    fun retryAllPendingChanges(): Boolean = container.calDavRepository.retryAllPendingChanges()

    fun setEventWindowMonths(months: Long) = container.calDavRepository.setWindowMonths(months)

    fun updateBackgroundSyncCadence(cadence: BackgroundSyncCadence) {
        container.setBackgroundSyncCadence(cadence)
        backgroundSyncCadence = container.backgroundSyncStore.cadence()
    }

    /** Starts a wider CalDAV read when calendar navigation reaches an unseen month. */
    fun extendEventWindowToInclude(date: LocalDate): Boolean =
        if (container.hasAccounts) container.calDavRepository.extendWindowToInclude(date) else false

    suspend fun exportCalendarEvents(calendarId: String): String =
        container.calDavRepository.exportCalendarEvents(calendarId)

    /** Re-plan the reminder schedule from the latest snapshot. */
    fun replanReminders() = container.reminderBridge.refresh()

    /**
     * The container notifies only when the repository actually swaps, which is
     * the point of the listener; `hasAccounts` can change without a swap (a
     * second account on an already-connected app), so it is re-read here too.
     */
    private fun syncState() {
        repositoryState.value = container.activeRepository
        hasAccountsState.value = container.hasAccounts
        hasLiveDataState.value = container.hasLiveData
    }

    suspend fun addWebcalSubscription(form: WebcalForm) {
        container.addWebcalSubscription(form)
        syncState()
    }

    fun removeWebcalSubscription(id: String) {
        container.removeWebcalSubscription(id)
        syncState()
    }

    fun onWebcalVisibilityChanged(id: String, visible: Boolean) =
        container.onWebcalVisibilityChanged(id, visible)

    /** Device-only reminders on read-only events; see `LocalReminderStore`. */
    var localReminders by mutableStateOf(container.localReminderStore.all())
        private set

    fun setLocalReminders(event: CalEvent, reminders: List<Reminder>) {
        container.setLocalReminders(event, reminders)
        localReminders = container.localReminderStore.all()
    }

    fun onWebcalNotifyRemindersChanged(id: String, notify: Boolean) =
        container.onWebcalNotifyRemindersChanged(id, notify)

    fun onWebcalRenamed(id: String, name: String) = container.onWebcalRenamed(id, name)

    fun onWebcalRenamedByCalendarId(calendarId: String, name: String) =
        container.onWebcalRenamedByCalendarId(calendarId, name)

    fun onWebcalColorChanged(id: String, color: Long) = container.onWebcalColorChanged(id, color)

    fun syncWebcal(id: String) {
        container.scope.launch { runCatching { container.syncWebcal(id) } }
    }

    fun refresh() {
        container.refreshImportedCalendars()
        container.scope.launch {
            runCatching { container.syncConnectedAccounts() }
            runCatching { container.syncWebcalAll() }
        }
    }

    suspend fun searchRecordIds(
        query: String,
        journalsEnabled: Boolean,
        contactsEnabled: Boolean,
    ): Set<String>? = container.searchRecordIds(query, journalsEnabled, contactsEnabled)

    fun setSearchAvailability(journalsEnabled: Boolean, contactsEnabled: Boolean) =
        container.setSearchAvailability(journalsEnabled, contactsEnabled)
}

/** The launch shell for the native app. No WebView or Capacitor is involved. */
@Composable
fun CalinoApp() {
    val pocViewModel = viewModel<PocRepositoryViewModel>()
    // The clock runs for real with or without an account. Only the device-test
    // runner freezes the sample (SampleClock.frozen) so its dates are exact.
    val now by rememberCalinoNow(live = pocViewModel.hasLiveData)
    val deviceDefaults = rememberCalinoDeviceDefaults()
    // Read before the theme, not inside it: the palette is a function of a
    // preference, so the preference has to exist first.
    val settingsRevision by pocViewModel.settingsRevision.collectAsState()
    val preferences = rememberCalinoPreferences(
        store = pocViewModel.preferenceStore,
        deviceDefaults = deviceDefaults,
        // A reminder switched off must stop arriving now, not after the next
        // sync happens to publish something.
        onRemindersChanged = { pocViewModel.replanReminders() },
        onSearchAvailabilityChanged = pocViewModel::setSearchAvailability,
        settingsRevision = settingsRevision,
    )
    val notificationPermission = rememberNotificationPermission(pocViewModel.preferenceStore)
    LaunchedEffect(preferences.eventSyncRange) {
        pocViewModel.setEventWindowMonths(preferences.eventSyncRange.months)
    }
    val dark = when (preferences.themeChoice) {
        CalinoThemeChoice.System -> deviceDefaults.isDarkMode
        CalinoThemeChoice.Light -> false
        CalinoThemeChoice.Dark -> true
    }
    val pressPoint = remember { CalinoPressPoint() }
    val pillLane = remember { CalinoPillLane() }
    // The lane owns delayed work (a write's "Saved" beat, an offer's window),
    // so a recreated Activity has to take its timer down with it.
    androidx.compose.runtime.DisposableEffect(pillLane) { onDispose { pillLane.close() } }
    // The display size scales the density for the whole tree, so every dp,
    // sp and fold measurement below it agrees with what is drawn. It animates
    // so choosing a size reads as the app resizing, not a relaunch.
    val systemDensity = LocalDensity.current
    val displayScale by androidx.compose.animation.core.animateFloatAsState(
        preferences.displaySize.scale,
        androidx.compose.animation.core.tween(280),
        label = "display size",
    )
    CompositionLocalProvider(
        LocalDensity provides Density(systemDensity.density * displayScale, systemDensity.fontScale),
    ) {
    CalinoTheme(if (dark) CalinoThemes.PaperDark else CalinoThemes.PaperLight) {
        SystemBarAppearance(light = !dark)
        CompositionLocalProvider(
            LocalCalinoNow provides now,
            LocalCalinoPreferences provides preferences,
            LocalCalinoDeviceDefaults provides deviceDefaults,
            LocalNotificationPermission provides notificationPermission,
            LocalFoldPosture provides rememberFoldPosture(),
            LocalHingeOpenness provides rememberHingeOpenness(),
            // One pill lane for the whole app: the root add pill and every
            // modal's action pill are the same object changing shape in it.
            LocalCalinoPillLane provides pillLane,
            calino.malinov.ski.state.LocalCalinoTour provides remember { calino.malinov.ski.state.CalinoTour() },
            LocalCalinoPressPoint provides pressPoint,
        ) {
            CalinoPillFeedback {
                Box(Modifier.fillMaxSize().recordCalinoPressPoint(pressPoint)) {
                    CalinoAppContent(pocViewModel)
                }
            }
        }
    }
    }
}

/**
 * The hinge, as the layout rules want it: in dp, and reduced to the few facts
 * that change a layout. `BoxWithConstraints` cannot see a fold, so this is the
 * one place the app asks the platform about the device's shape.
 */
@Composable
private fun rememberFoldPosture(): CalinoFoldPosture {
    val activity = LocalActivity.current ?: return CalinoFoldPosture.None
    val density = LocalDensity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val tracker = remember(activity) { WindowInfoTracker.getOrCreate(activity) }
    var posture by remember { mutableStateOf(CalinoFoldPosture.None) }
    LaunchedEffect(tracker, density, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            tracker.windowLayoutInfo(activity).collect { info ->
                val fold = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
                posture = if (fold == null) {
                    CalinoFoldPosture.None
                } else {
                    val vertical = fold.orientation == FoldingFeature.Orientation.VERTICAL
                    // A vertical hinge divides the window left/right; a
                    // horizontal one divides it top/bottom.
                    val start = if (vertical) fold.bounds.left else fold.bounds.top
                    val end = if (vertical) fold.bounds.right else fold.bounds.bottom
                    with(density) {
                        foldPostureOf(
                            isVerticalHinge = vertical,
                            isHalfOpen = fold.state == FoldingFeature.State.HALF_OPENED,
                            isSeparating = fold.isSeparating,
                            hingeStartDp = start.toDp().value,
                            hingeEndDp = end.toDp().value,
                        )
                    }
                }
            }
        }
    }
    return posture
}

/**
 * The hinge angle as a 0..1 openness, or null where there is no such sensor.
 *
 * It is an on-change wake-up sensor, so it costs nothing while the device sits
 * still and delivers a stream while it moves -- which is exactly the shape the
 * fold morph wants. The value is a plain `MutableFloatState` read inside a
 * `graphicsLayer` block, so a fold repaints without recomposing the calendar.
 */
@Composable
private fun rememberHingeOpenness(): State<Float>? {
    val context = LocalActivity.current ?: return null
    val lifecycleOwner = LocalLifecycleOwner.current
    val sensorManager = remember(context) {
        context.getSystemService(SensorManager::class.java)
    }
    val hinge = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE)
    } ?: return null
    val openness = remember { mutableFloatStateOf(1f) }
    DisposableEffect(sensorManager, hinge, lifecycleOwner) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val degrees = event.values.firstOrNull() ?: return
                openness.floatValue = hingeOpenness(degrees, hinge.maximumRange)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START ->
                    sensorManager?.registerListener(listener, hinge, SensorManager.SENSOR_DELAY_GAME)
                Lifecycle.Event.ON_STOP -> sensorManager?.unregisterListener(listener)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager?.unregisterListener(listener)
        }
    }
    return openness
}

/**
 * Keeps the status and navigation bar icons legible against whatever the app is
 * painted in.
 *
 * The manifest theme used to assert dark icons unconditionally, which is right
 * for paper and unreadable over ink. It has to be the insets controller rather
 * than a resource qualifier, because an in-app Light or Dark choice must beat
 * the system's night setting -- and `values-night` cannot see that choice.
 */
@Composable
@Suppress("DEPRECATION") // Required below API 35 to clear the system navigation-bar fill.
private fun SystemBarAppearance(light: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = (view.context as? android.app.Activity)?.window ?: return
    SideEffect {
        // Keep the gesture-navigation lane visually continuous with the app.
        // Some platform versions otherwise add their own contrast scrim behind
        // the navigation pill even though this window is edge-to-edge.
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }
}

/** Private editor seeds and queued photo candidates stay in memory only. */
private class QuickAddInputs : ViewModel() {
    val seed = mutableStateOf("")
    val external = mutableStateOf<EditorDraft?>(null)
    val photo = mutableStateOf<EditorDraft?>(null)
    val queue = mutableStateOf<List<AiEventCandidate>>(emptyList())

    fun clear() {
        seed.value = ""
        external.value = null
        photo.value = null
        queue.value = emptyList()
    }
}

@Composable
private fun CalinoAppContent(pocViewModel: PocRepositoryViewModel) {
    val textContext = androidx.compose.ui.platform.LocalContext.current
    val DateLabel = calino.malinov.ski.util.localizedDateFormatter("EEE, d MMM")
    val now = LocalCalinoNow.current
    val preferences = LocalCalinoPreferences.current
    val tour = calino.malinov.ski.state.LocalCalinoTour.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val appUpdateState = pocViewModel.appUpdateState
    val birthdaySettings by pocViewModel.birthdaySettings.collectAsState()
    val repository = pocViewModel.activeRepository
    val accountStore = pocViewModel.accountStore
    val contactsPermitted = !birthdaySettings.android || AndroidBirthdays.permitted(textContext)
    val rawSnapshot = rememberRepositorySnapshot(repository)
    val birthdayBooks = if (birthdaySettings.calino) accountStore.enabledBirthdayBooks() else emptySet()
    val snapshot = remember(rawSnapshot, birthdaySettings, contactsPermitted, birthdayBooks) {
        rawSnapshot.forBirthdayDisplay(birthdaySettings, contactsPermitted, birthdayBooks)
    }
    // Sample calendars the person turned off. Persisted preferences, not
    // composition state, so the choice survives a restart.
    val fixtureHiddenCalendarIds = preferences.hiddenSampleCalendars
    val fixtureHiddenTaskCalendarIds = preferences.hiddenSampleTaskCalendars
    val visibleCalendarIds = remember(snapshot.calendars, fixtureHiddenCalendarIds) {
        snapshot.calendars.filter { it.visible && it.id !in fixtureHiddenCalendarIds }.map { it.id }.toSet()
    }
    val taskCalendarIds = remember(snapshot.calendars, fixtureHiddenCalendarIds, fixtureHiddenTaskCalendarIds) {
        snapshot.calendars.filter {
            it.visible && it.id !in fixtureHiddenCalendarIds &&
                it.showTasksInViews && it.id !in fixtureHiddenTaskCalendarIds
        }.map { it.id }.toSet()
    }
    val calendarEvents = remember(snapshot.events, visibleCalendarIds) {
        snapshot.events.filter { event -> event.calendarId in visibleCalendarIds }
    }
    /**
     * Calendars nothing may be written to.
     *
     * Derived beside the visible set for the same reason that one was
     * extracted: every surface that offers an edit has to agree about which
     * events it may offer it for, and four copies of the rule is how they
     * stop agreeing. Covers imported device calendars, subscribed .ics feeds
     * and CalDAV collections the server grants no write privilege on -- the
     * last of which the app previously only checked when *choosing* a
     * calendar, never when editing something already in one.
     */
    val readOnlyCalendarIds = remember(snapshot.calendars) {
        snapshot.calendars.filter { it.readOnly }.map { it.id }.toSet()
    }
    /**
     * Why the calendar will not take the edit, in the words that fit it.
     * A device calendar belongs to another app on the phone; a subscribed
     * feed belongs to whoever publishes the .ics, and there is no server
     * holding it that Calino could write back to at all.
     */
    fun readOnlyRefusal(calendarId: String?): String =
        if (calendarId != null && WebcalSubscription.isWebcalCalendarId(calendarId)) {
            textContext.getString(R.string.host_readonly_subscription)
        } else {
            textContext.getString(R.string.host_readonly_device)
        }
    val calendarTasks = remember(snapshot.tasks, taskCalendarIds) {
        snapshot.tasks.filter { it.calendarId in taskCalendarIds }
    }
    val pendingChanges = remember(snapshot.revision) { pocViewModel.pendingChanges() }
    val writeHealth = remember(pendingChanges) {
        val attention = pendingChanges.filter {
            it.state == calino.malinov.ski.data.repository.PendingChangeState.DEAD_LETTER
        }
        calino.malinov.ski.state.WriteQueueHealth(
            waiting = pendingChanges.size - attention.size,
            attentionIds = attention.mapTo(LinkedHashSet()) { it.id },
            firstAttentionTitle = attention.firstNotNullOfOrNull { it.displayTitle() },
        )
    }
    // The in-app alert covers the foreground; this only withdraws a shade
    // notification whose problem has since been resolved.
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    LaunchedEffect(pendingChanges) {
        calino.malinov.ski.notify.SyncIssueNotifier.reconcile(appContext, pendingChanges, post = false)
    }
    val calDavAccounts = rememberCalDavAccounts(accountStore)
    val webcalSubscriptions = rememberWebcalSubscriptions(pocViewModel.webcalStore)
    val saveableStateHolder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    var route by rememberSaveable(stateSaver = RouteSaver) {
        mutableStateOf<PockRoute>(when (preferences.defaultView) {
            calino.malinov.ski.util.CalinoDefaultView.Range -> PockRoute.Range
            calino.malinov.ski.util.CalinoDefaultView.Agenda -> PockRoute.Agenda
            else -> PockRoute.Day
        })
    }
    var selectedContactId by rememberSaveable { mutableStateOf<String?>(null) }
    // Both the sample calendar and a real one open on today: the sample data
    // is laid out around the current week (see SampleClock).
    var selectedDate by rememberSaveable(stateSaver = LocalDateSaver) {
        mutableStateOf(if (pocViewModel.hasLiveData) LocalDate.now() else SampleClock.today())
    }
    var sampleNoticeDismissed by rememberSaveable { mutableStateOf(false) }
    // How much room the feedback lane above the add pill is currently taking,
    // so the calendar can keep its zoom handle clear of it.
    var toastLaneHeight by remember { mutableStateOf(0.dp) }
    val toastLaneDensity = androidx.compose.ui.platform.LocalDensity.current
    val toastClearance = animateDpAsState(
        targetValue = toastLaneHeight,
        animationSpec = androidx.compose.animation.core.tween(CalinoMotion.ContentEnterMillis),
        label = "toast lane clearance",
    )
    // Read inside the calendar's composition, not here: the route content is
    // memoised, so a changed parameter value would never reach it. A lambda that
    // reads the state does.
    val bottomClearance = remember { { CalinoSpacing.PillClearance + toastClearance.value } }
    // The two days a live swipe has the add pill's label between, ahead of
    // the commit. Only chrome that merely names the day reads this; the
    // calendar itself still follows the committed [selectedDate].
    var swipeLabelDays by remember { mutableStateOf<PillSwipeDays?>(null) }
    var agendaPillLabelDirection by remember { mutableIntStateOf(0) }
    // Where between them it is. A lambda rather than a value, and held in its
    // own state: the pill reads it inside its own draw and measure passes, so
    // a drag moves the label without recomposing this screen per frame.
    var swipeLabelTravel by remember { mutableStateOf<() -> Float>({ 0f }) }
    // The agenda keeps its own pair and travel rather than sharing the
    // calendar's. One screen leaves as the other arrives, and the departing
    // one clears the lane on its way out -- into whatever the arriving one had
    // just put there.
    var agendaSwipeLabelDays by remember { mutableStateOf<PillSwipeDays?>(null) }
    var agendaSwipeLabelTravel by remember { mutableStateOf<() -> Float>({ 0f }) }
    // Connecting the first account mid-session moves the calendar to today
    // for the same reason.
    LaunchedEffect(pocViewModel.hasLiveData) {
        if (pocViewModel.hasLiveData && selectedDate == SampleClock.today()) {
            selectedDate = LocalDate.now()
        }
    }

    /**
     * Calendar navigation is the point at which an out-of-range one-off can
     * become visible. Keep the local route state responsive, then let the
     * connected repository widen its server window in the background.
     */
    fun selectCalendarDate(date: LocalDate) {
        selectedDate = date
        pocViewModel.extendEventWindowToInclude(date)
    }

    // Most calendar surfaces route changes through selectCalendarDate, but a
    // restored Activity, reminder deep link, or editor return can assign the
    // saved date directly. Re-check the committed date after composition so
    // those entry paths cannot reopen beyond the server window and stay empty.
    LaunchedEffect(selectedDate, pocViewModel.hasAccounts) {
        pocViewModel.extendEventWindowToInclude(selectedDate)
    }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // Every foreground is an explicit retry opportunity in addition
            // to the account-connect and periodic ViewModel triggers.
            pocViewModel.drainPendingWrites()
            pocViewModel.checkForAppUpdate()
            pocViewModel.refreshImportedCalendars()
            kotlinx.coroutines.awaitCancellation()
        }
    }
    var showDayModal by rememberSaveable { mutableStateOf(false) }
    // Set when a Year tile opened the month, so Back returns to the year
    // instead of stepping down the zoom levels; any root navigation clears it.
    var monthOpenedFromYear by rememberSaveable { mutableStateOf(false) }
    // One-shot: each new value asks the calendar to open at the month level.
    var monthZoomRequest by rememberSaveable { mutableIntStateOf(0) }
    // Where the tapped tile sat, so the month can grow out of it the way an
    // event card grows out of its event.
    var yearZoomOrigin by remember { mutableStateOf<SurfaceOriginBounds?>(null) }
    var selectedEventId by rememberSaveable { mutableStateOf<String?>(null) }
    // Keep the calendar occurrence separate from the event's series
    // anchor. Detail can then show the occurrence the user actually
    // tapped while retaining the original event identity for editing.
    var selectedEventOccurrenceDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var editEventId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailOrigin by rememberSaveable(stateSaver = ReturnTargetSaver) { mutableStateOf(PocReturnTarget.Calendar) }
    var selectedTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var taskDetailOrigin by rememberSaveable(stateSaver = ReturnTargetSaver) { mutableStateOf(PocReturnTarget.Calendar) }
    var quickAddOrigin by rememberSaveable(stateSaver = ReturnTargetSaver) { mutableStateOf(PocReturnTarget.Calendar) }
    var quickAddKind by rememberSaveable(stateSaver = QuickAddKindSaver) { mutableStateOf(QuickAddKind.Event) }
    val quickAddInputs = viewModel { QuickAddInputs() }
    var quickAddSeed by quickAddInputs.seed
    LaunchedEffect(route) {
        if (route != PockRoute.QuickAdd) quickAddInputs.clear()
    }
    var quickAddStartMinute by rememberSaveable { mutableStateOf<Int?>(null) }
    // A multi-day range has no selected day to speak of, so its add pill opens
    // an editor anchored on the first day on screen rather than on whichever
    // day the pager last settled on. Held as an epoch day so it survives the
    // same process death the rest of the quick-add state does.
    var quickAddDateEpoch by rememberSaveable { mutableStateOf<Long?>(null) }
    var rangeFirstVisibleEpoch by rememberSaveable { mutableStateOf<Long?>(null) }
    var rangeWeekPopoverVisible by remember { mutableStateOf(false) }
    var quickAddParentTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var quickAddMorphFromAddPill by rememberSaveable { mutableStateOf(false) }
    var searchVisible by rememberSaveable { mutableStateOf(false) }
    // The root pill's menu shape. Held here rather than in the pill so Back,
    // the outside-tap scrim and a modal taking the lane can all put it away.
    var pillMode by rememberSaveable {
        mutableStateOf(if (preferences.menuPill && preferences.pillDocked) AddPillMode.Dock else AddPillMode.Rest)
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchOriginRoute by rememberSaveable(stateSaver = RouteSaver) { mutableStateOf<PockRoute>(PockRoute.Day) }
    var notificationOrigin by rememberSaveable(stateSaver = ReturnTargetSaver) { mutableStateOf(PocReturnTarget.Calendar) }
    // Calendar management is reached from Settings and from a calendar root's
    // sync marker, so Back returns to whichever surface opened it.
    var accountsOrigin by rememberSaveable(stateSaver = ReturnTargetSaver) { mutableStateOf(PocReturnTarget.Calendar) }
    // Set when Settings opens the surface via its add button, so the add
    // sheet is already showing on arrival.
    var accountsAutoAdd by rememberSaveable { mutableStateOf(false) }
    // Which account a Settings "Manage" row asked to be brought into view.
    var accountsFocusId by rememberSaveable { mutableStateOf<String?>(null) }
    // Arriving from a sync alert brings the queued-changes card into view.
    var accountsFocusSyncIssues by rememberSaveable { mutableStateOf(false) }
    // Failed changes the in-app alert has already raised (and the person has
    // acted on or dismissed), so a problem is announced once, not per screen.
    var acknowledgedSyncIssues by rememberSaveable { mutableStateOf(listOf<String>()) }
    var journalReviewVisible by rememberSaveable { mutableStateOf(false) }
    var journalEditorVisible by rememberSaveable { mutableStateOf(false) }
    var journalOpenEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var journalSearchReturn by rememberSaveable { mutableStateOf(false) }
    var sidebarVisible by rememberSaveable { mutableStateOf(false) }
    var rootBackProgress by remember { mutableFloatStateOf(0f) }
    var rootBackInProgress by remember { mutableStateOf(false) }
    var predictiveRouteCommit by remember { mutableStateOf(false) }
    // The large landscape month root reserves a right-side lane for the pill,
    // even while the day pane itself is collapsed. That keeps the affordance
    // anchored when the pane opens or closes.
    var splitMonthLayoutVisible by remember { mutableStateOf(false) }
    // Whether the calendar has a day in focus. At the fully expanded month it
    // does not, and the add pill stops naming one.
    var calendarDayInFocus by remember { mutableStateOf(true) }
    var journalEntryRequest by rememberSaveable { mutableIntStateOf(0) }
    var contactRequest by rememberSaveable { mutableIntStateOf(0) }
    var writeError by remember { mutableStateOf<String?>(null) }
    var importBatch by remember { mutableStateOf<IcsImportBatch?>(null) }
    var importCalendarId by remember { mutableStateOf<String?>(null) }
    var exportCalendarPicker by remember { mutableStateOf(false) }
    var pendingExportText by remember { mutableStateOf<String?>(null) }
    var externalDraft by quickAddInputs.external
    // The overflow menu can act on one occurrence of a series, so its delete
    // asks for a scope instead of defaulting to the whole series.
    var pendingEventDelete by remember { mutableStateOf<CalEvent?>(null) }
    var pendingTaskDelete by remember { mutableStateOf<CalTask?>(null) }
    // A repeating task asks which part of the series to remove, so it skips the pill's hold.
    var taskDeleteSheetTarget by remember { mutableStateOf<CalTask?>(null) }
    var eventDeleteDialogTarget by remember { mutableStateOf<CalEvent?>(null) }
    // A parent just completed with subtasks still open: the question of
    // whether to finish those too. The parent itself is already done.
    var pendingSubtaskCompletion by remember { mutableStateOf<SubtaskCompletionRequest?>(null) }
    var parentCompletionUndo by remember { mutableStateOf<UndoableChange?>(null) }
    val writeScope = androidx.compose.runtime.rememberCoroutineScope()
    val calendarEdge = remember { CalendarEdgeTransition(writeScope) }
    var agendaStartRequestId by rememberSaveable { mutableIntStateOf(0) }
    var agendaStartRequest by remember { mutableStateOf<AgendaStartRequest?>(null) }
    var edgeMonthBounds by remember { mutableStateOf<Rect?>(null) }
    var rootSurfaceBounds by remember { mutableStateOf<Rect?>(null) }
    var calendarViewportBounds by remember { mutableStateOf<Rect?>(null) }
    // The lane the add pill lives in, so a deliberate save can be reported on
    // the pill that started it.
    val savePillLane = LocalCalinoPillLane.current
    val activity = LocalActivity.current as? MainActivity ?: return
    val aiSettingsStore = remember { AiVisionSettingsStore(activity) }
    val aiClient = remember { AiVisionClient() }
    LaunchedEffect(Unit) { updateLauncherShortcuts(activity, aiSettingsStore.load().hasApiKey) }
    var aiCandidates by remember { mutableStateOf<List<AiEventCandidate>?>(null) }
    var aiQueue by quickAddInputs.queue
    var aiDraft by quickAddInputs.photo
    var aiBusy by remember { mutableStateOf(false) }
    var aiStage by remember { mutableStateOf(textContext.getString(R.string.host_ai_sending)) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var aiErrorNeedsSettings by remember { mutableStateOf(false) }
    var showPhotoSource by remember { mutableStateOf(false) }
    var openAiSettingsRequest by remember { mutableIntStateOf(0) }
    var pickedImage by remember { mutableStateOf<PhotoForExtraction?>(null) }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { activity.readImportPhoto(it) }?.let { pickedImage = PhotoForExtraction(it, aiSettingsStore.load()) }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let { image ->
            val bytes = ByteArrayOutputStream().use {
                image.compress(Bitmap.CompressFormat.JPEG, 90, it)
                it.toByteArray()
            }
            pickedImage = PhotoForExtraction(bytes to "image/jpeg", aiSettingsStore.load())
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) activity.acceptIncomingCalendar(uri)
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/calendar")) { uri ->
        val text = pendingExportText
        if (uri != null && text != null) {
            runCatching { activity.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(text) } }
                .onFailure { writeError = textContext.getString(R.string.host_export_write_error) }
        }
        pendingExportText = null
    }

    LaunchedEffect(activity.incomingCalendar) {
        val uri = activity.incomingCalendar ?: return@LaunchedEffect
        activity.consumeIncomingCalendar()
        runCatching {
            val granted = activity.grantedImportUri(uri) ?: error(textContext.getString(R.string.host_import_read_error))
            val bytes = activity.contentResolver.openInputStream(granted)?.use(IcsInterop::readLimited)
                ?: error(textContext.getString(R.string.host_import_read_error))
            IcsInterop.withDuplicates(IcsInterop.parseEvents(bytes.toString(Charsets.UTF_8)), snapshot.events)
        }.onSuccess { batch ->
            importBatch = batch
            importCalendarId = defaultEventCalendarId(
                eventDestinationCalendars(snapshot.calendars, null, fixtureHiddenCalendarIds),
                null,
            )
        }.onFailure { writeError = it.message ?: textContext.getString(R.string.host_import_read_error) }
    }

    fun requestPhotoImport() {
        if (!aiSettingsStore.load().hasApiKey) {
            aiError = textContext.getString(R.string.host_ai_setup)
            aiErrorNeedsSettings = true
            openAiSettingsRequest += 1
            route = PockRoute.Settings
        } else showPhotoSource = true
    }

    activity.incomingImage?.let { share ->
        val settings = remember(share) { aiSettingsStore.load() }
        if (!settings.hasApiKey) {
            LaunchedEffect(share) {
                if (activity.consumeIncomingImage(share)) requestPhotoImport()
            }
        } else {
            SharedPhotoConfirmation(activity, share, settings, activity::consumeIncomingImage) { image ->
                if (image == null) {
                    aiErrorNeedsSettings = false
                    aiError = textContext.getString(R.string.host_photo_read_error)
                } else pickedImage = PhotoForExtraction(image, settings)
            }
        }
    }
    LaunchedEffect(activity.aiShortcutRequest) { if (activity.aiShortcutRequest > 0) requestPhotoImport() }
    LaunchedEffect(pickedImage) {
        val (image, settings) = pickedImage ?: return@LaunchedEffect
        if (settings != aiSettingsStore.load()) {
            pickedImage = null
            return@LaunchedEffect
        }
        val key = aiSettingsStore.apiKey() ?: return@LaunchedEffect
        aiBusy = true
        aiStage = textContext.getString(R.string.host_ai_sending)
        val stageJob = launch { delay(1500); aiStage = textContext.getString(R.string.host_ai_reading); delay(7500); aiStage = textContext.getString(R.string.host_ai_working) }
        runCatching { aiClient.extract(settings, key, image.first, image.second) }
            .onSuccess { found -> if (found.any(AiEventCandidate::isUsable)) aiCandidates = found else { aiErrorNeedsSettings = false; aiError = textContext.getString(R.string.host_ai_empty) } }
            .onFailure { error ->
                aiErrorNeedsSettings = Regex("authentication|401|403", RegexOption.IGNORE_CASE).containsMatchIn(error.message.orEmpty())
                android.util.Log.e("CalinoAiVision", "Photo extraction failed: ${error::class.java.simpleName}: ${error.message}")
                aiError = if (aiErrorNeedsSettings) {
                    textContext.getString(R.string.host_ai_key_invalid)
                } else {
                    val detail = error.message?.trim()?.take(240).orEmpty()
                    if (detail.isBlank()) textContext.getString(R.string.host_ai_read_error)
                    else textContext.getString(R.string.host_ai_read_detail, detail)
                }
            }
        stageJob.cancel()
        aiBusy = false
        // Clearing the effect key before the request completed cancelled this
        // coroutine immediately. Consume the image only after all result state
        // has been committed.
        pickedImage = null
    }

    LaunchedEffect(snapshot.revision) {
        val detected = featureAvailabilityAfter(
            snapshot,
            FeatureAvailability(preferences.journalEnabled, preferences.contactsEnabled),
        )
        if (detected.journalEnabled != preferences.journalEnabled) preferences.setJournalEnabled(detected.journalEnabled)
        if (detected.contactsEnabled != preferences.contactsEnabled) preferences.setContactsEnabled(detected.contactsEnabled)
    }
    LaunchedEffect(preferences.journalEnabled, preferences.contactsEnabled) {
        if (route == PockRoute.Journal && !preferences.journalEnabled) route = PockRoute.Day
        if (route == PockRoute.Contacts && !preferences.contactsEnabled) route = PockRoute.Day
    }

    // RouteSaver can restore a destination before the preference effect above
    // gets its first frame. Do not compose a surface that is currently hidden.
    val visibleRoute = when {
        route == PockRoute.Journal && !preferences.journalEnabled -> PockRoute.Day
        route == PockRoute.Contacts && !preferences.contactsEnabled -> PockRoute.Day
        else -> route
    }

    LaunchedEffect(writeError) {
        val message = writeError ?: return@LaunchedEffect
        delay(5_000)
        if (writeError == message) writeError = null
    }

    val birthdayVisible = ReminderDeepLinks.birthdaysVisible(
        snapshot, birthdaySettings, contactsPermitted,
    )
    val selectedEvent = snapshot.events.firstOrNull { it.id == selectedEventId }
        ?.takeIf { it.calendarId != BirthdayCalendarId || birthdayVisible }
    val selectedTask = snapshot.tasks.firstOrNull { it.id == selectedTaskId }
    val selectedContact = snapshot.contacts.firstOrNull { it.id == selectedContactId }
    val calendarDayModalVisible = showDayModal && (
        route == PockRoute.Day ||
            (route == PockRoute.QuickAdd && quickAddOrigin == PocReturnTarget.DayModal)
        )

    fun openQuickAdd(
        kind: QuickAddKind,
        origin: PocReturnTarget,
        morphFromAddPill: Boolean = false,
        parentTaskId: String? = null,
        startMinute: Int? = null,
        date: LocalDate? = null,
    ) {
        externalDraft = null
        editEventId = null
        quickAddSeed = ""
        quickAddStartMinute = startMinute
        quickAddDateEpoch = date?.toEpochDay()
        quickAddParentTaskId = parentTaskId
        quickAddMorphFromAddPill = morphFromAddPill
        quickAddKind = kind
        quickAddOrigin = origin
        route = PockRoute.QuickAdd
    }

    LaunchedEffect(activity.searchShortcutPending) {
        if (!activity.searchShortcutPending) return@LaunchedEffect
        activity.consumeSearchShortcut()
        searchOriginRoute = route
        sidebarVisible = false
        searchVisible = true
    }

    /**
     * Android Settings sent the person here to add an account. There is one
     * add-account flow, and this is how the authenticator reaches it rather
     * than growing a second one.
     */
    LaunchedEffect(activity.addAccountPending) {
        if (!activity.addAccountPending) return@LaunchedEffect
        activity.consumeAddAccount()
        sidebarVisible = false
        route = PockRoute.Accounts
    }

    LaunchedEffect(activity.syncIssuesPending) {
        if (!activity.syncIssuesPending) return@LaunchedEffect
        activity.consumeSyncIssues()
        sidebarVisible = false
        accountsFocusSyncIssues = true
        route = PockRoute.Accounts
    }

    /** The same editor, seeded from a record that already exists. */
    fun openEditor(event: CalEvent, origin: PocReturnTarget) {
        // The last gate. The detail card already hides its Open action for a
        // read-only event, but the editor can be reached from a menu and a
        // deep link too, and an editor whose Save can only fail is worse than
        // no editor.
        if (event.calendarId == BirthdayCalendarId || event.calendarId in readOnlyCalendarIds) {
            writeError = readOnlyRefusal(event.calendarId)
            return
        }
        externalDraft = null
        editEventId = event.id
        quickAddSeed = ""
        quickAddStartMinute = null
        quickAddDateEpoch = null
        quickAddParentTaskId = null
        // Open replaces the preview's action face directly. The root/dock is
        // still the return target, but is not an intermediate entrance face.
        if (route == PockRoute.Detail) savePillLane.handoffModalActions()
        quickAddMorphFromAddPill = true
        quickAddKind = QuickAddKind.Event
        quickAddOrigin = origin
        route = PockRoute.QuickAdd
    }

    LaunchedEffect(activity.incomingText) {
        val text = activity.incomingText ?: return@LaunchedEffect
        activity.consumeIncomingText()
        selectedDate = now.today
        openQuickAdd(QuickAddKind.Event, PocReturnTarget.Calendar)
        quickAddSeed = text
    }
    LaunchedEffect(activity.incomingEventDraft) {
        val draft = activity.incomingEventDraft ?: return@LaunchedEffect
        val existing = activity.incomingEventKey?.let { key -> snapshot.events.firstOrNull { it.id == key || it.uid == key } }
        activity.consumeIncomingEventDraft()
        if (existing?.calendarId == BirthdayCalendarId) return@LaunchedEffect
        selectedDate = draft.date
        if (draft.kind == PocQuickAddKind.Task) {
            openQuickAdd(QuickAddKind.Task, PocReturnTarget.Tasks)
            externalDraft = draft.copy(
                calendarId = snapshot.calendars.firstOrNull { !it.readOnly && it.accepts("VTODO") }?.id ?: draft.calendarId,
            )
            return@LaunchedEffect
        }
        openQuickAdd(QuickAddKind.Event, PocReturnTarget.Calendar)
        externalDraft = draft.copy(
            editingId = existing?.id,
            calendarId = existing?.calendarId
                ?: defaultEventCalendarId(
                    eventDestinationCalendars(snapshot.calendars, null, fixtureHiddenCalendarIds),
                    null,
                )
                ?: draft.calendarId,
            uid = existing?.uid, href = existing?.href, etag = existing?.etag,
            recurrence = existing?.recurrence, recurrenceId = existing?.recurrenceId,
            recurrenceDate = existing?.recurrenceDate, sequence = existing?.sequence,
        )
    }

    /**
     * Every person-initiated repository mutation reports through the pill by
     * default. [indicatorAlreadyStarted] lets an editor begin that report at
     * the exact Save press, before focus clearing and its exit animation, while
     * this gateway still owns finishing it from the real repository result.
     * Background writes can explicitly pass a null [indicate].
     */
    suspend fun <T> performWrite(
        operation: suspend () -> WriteResult<T>,
        indicate: PillWriteKind? = PillWriteKind.Save,
        indicatorAlreadyStarted: Boolean = false,
        onApplied: (T) -> Unit = {},
    ): Boolean {
        writeError = null
        if (indicate != null && !indicatorAlreadyStarted) savePillLane.saveStarted(indicate)
        var landed = false
        try {
            when (val result = operation()) {
                is WriteResult.Applied -> { landed = true; onApplied(result.record) }
                is WriteResult.Queued -> { landed = true; onApplied(result.record) }
                is WriteResult.Rejected -> writeError = result.localizedReason(textContext)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            writeError = error.message ?: textContext.getString(R.string.host_write_error)
        } finally {
            if (indicate != null) savePillLane.saveFinished(success = landed)
        }
        return landed
    }

    fun <T> launchWrite(
        operation: suspend () -> WriteResult<T>,
        indicate: PillWriteKind? = PillWriteKind.Save,
        indicatorAlreadyStarted: Boolean = false,
        onApplied: (T) -> Unit = {},
    ) {
        writeError = null
        if (indicate != null && !indicatorAlreadyStarted) savePillLane.saveStarted(indicate)
        writeScope.launch { performWrite(operation, indicate, indicatorAlreadyStarted = true, onApplied) }
    }

    suspend fun addWeekTask(title: String, first: LocalDate, last: LocalDate): Boolean {
        writeError = null
        val calendar = snapshot.calendars.firstOrNull { !it.readOnly && it.accepts("VTODO") }
        if (calendar == null) { writeError = textContext.getString(R.string.host_tasks_no_calendar); return false }
        savePillLane.saveStarted(PillWriteKind.Save)
        var landed = false
        try {
            when (val result = repository.addTask(NewTask(title = title.trim(), due = last, startDate = first, calendarId = calendar.id, color = calendar.color))) {
                is WriteResult.Rejected -> writeError = result.localizedReason(textContext)
                else -> landed = true
            }
            return landed
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            writeError = error.message ?: textContext.getString(R.string.host_task_write_error)
            return false
        } finally {
            savePillLane.saveFinished(success = landed)
        }
    }

    fun showUndo(change: UndoableChange) {
        // Named on the add pill rather than a banner of its own: the pill
        // already narrates the deliberate saves it starts, and an undoable
        // change from elsewhere on screen is the same kind of outcome.
        savePillLane.showUndo(calino.malinov.ski.util.localizedUndoDescription(textContext, change)) {
            launchWrite({ repository.undo(change) })
        }
    }

    fun openTaskDetail(task: CalTask, origin: PocReturnTarget) {
        selectedTaskId = task.id
        taskDetailOrigin = origin
        route = PockRoute.TaskDetail
    }

    /**
     * A notification tap, landed.
     *
     * Keyed on the snapshot revision as well as the link: a cold start opens
     * before the calendar data arrives, so the first attempt usually fails and
     * the second, once a snapshot exists, succeeds. An unresolvable link still
     * moves the calendar to the day it named -- a stale notification should
     * take you to roughly the right place rather than nowhere.
     */
    LaunchedEffect(activity.pendingReminderLink, snapshot.revision, birthdayVisible) {
        val link = activity.pendingReminderLink ?: return@LaunchedEffect
        when (link.kind) {
            ReminderKind.Event -> {
                val event = ReminderDeepLinks.resolveEvent(link, snapshot.events, birthdayVisible)
                if (event != null) {
                    selectedEventId = event.id
                    selectedEventOccurrenceDay = link.occurrenceDay ?: event.placementDate()?.toEpochDay()
                    detailOrigin = PocReturnTarget.Calendar
                    route = PockRoute.Detail
                    activity.consumeReminderLink()
                } else if (isBirthdayId(link.recordId) || snapshot.events.isNotEmpty()) {
                    link.fallbackDate?.let(::selectCalendarDate)
                    route = PockRoute.Day
                    activity.consumeReminderLink()
                }
            }
            ReminderKind.Task -> {
                val task = ReminderDeepLinks.resolveTask(link, snapshot.tasks)
                if (task != null) {
                    openTaskDetail(task, PocReturnTarget.Tasks)
                    activity.consumeReminderLink()
                } else if (snapshot.tasks.isNotEmpty()) {
                    route = PockRoute.Tasks
                    activity.consumeReminderLink()
                }
            }
        }
    }

    /**
     * A widget tap on a day header, landed.
     *
     * Needs no snapshot, so it applies immediately -- but it must not fight the
     * reminder link above for the route when an intent somehow carries both.
     */
    LaunchedEffect(activity.pendingAgendaDate) {
        val date = activity.pendingAgendaDate ?: return@LaunchedEffect
        if (activity.pendingReminderLink != null) return@LaunchedEffect
        selectCalendarDate(date)
        route = PockRoute.Day
        activity.consumeAgendaDate()
    }

    LaunchedEffect(activity.tasksPending) {
        if (!activity.tasksPending) return@LaunchedEffect
        if (activity.pendingReminderLink != null) return@LaunchedEffect
        route = PockRoute.Tasks
        activity.consumeTasks()
    }

    LaunchedEffect(activity.pendingCalendarView, snapshot.revision) {
        val request = activity.pendingCalendarView ?: return@LaunchedEffect
        val event = request.eventId?.let { id -> snapshot.events.firstOrNull { it.id == id } }
            ?.takeIf { it.calendarId != BirthdayCalendarId || birthdayVisible }
        if (event != null) {
            val date = request.date ?: event.placementDate() ?: selectedDate
            selectCalendarDate(date)
            selectedEventId = event.id
            selectedEventOccurrenceDay = date.toEpochDay()
            detailOrigin = PocReturnTarget.Calendar
            route = PockRoute.Detail
        } else if (request.date != null) {
            selectCalendarDate(request.date)
            route = PockRoute.Day
        } else {
            route = PockRoute.Day
        }
        activity.consumeCalendarView()
    }

    fun openSubtasksOf(task: CalTask): List<CalTask> {
        val tasks = snapshot.tasks
        val open = mutableListOf<CalTask>()
        val pending = ArrayDeque(listOf(task.id))
        val visited = mutableSetOf(task.id)
        while (pending.isNotEmpty()) {
            val parentId = pending.removeFirst()
            tasks.filter { it.parentTaskId == parentId && visited.add(it.id) }.forEach { child ->
                if (!child.closed) open += child
                pending += child.id
            }
        }
        return open
    }

    /**
     * Every completion goes through here, so completing a parent from any
     * surface asks about its open subtasks. The parent is written at once
     * either way; surfaces such as the task list commit it at release.
     */
    fun setTaskDone(task: CalTask, done: Boolean, undoable: Boolean = true) {
        if (task.cancelled) {
            launchWrite({ repository.setCancelled(task, false) })
            return
        }
        val open = if (done) openSubtasksOf(task) else emptyList()
        if (open.isNotEmpty()) {
            // The parent's undo waits for the answer: offered on the pill
            // under the prompt, the tap that answers it would dismiss it.
            parentCompletionUndo = null
            pendingSubtaskCompletion = SubtaskCompletionRequest(task, open)
        }
        launchWrite({ repository.setTaskDone(task.id, done) }) { change ->
            when {
                !undoable -> Unit
                open.isEmpty() -> showUndo(change)
                pendingSubtaskCompletion?.parent?.id == task.id -> parentCompletionUndo = change
                else -> showUndo(change)
            }
        }
    }

    fun handleTaskAction(action: TaskMenuAction, task: CalTask) {
        when (action) {
            TaskMenuAction.ThisWeek -> {
                val first = (if (route == PockRoute.Range) (rangeFirstVisibleEpoch?.let(LocalDate::ofEpochDay) ?: selectedDate) else selectedDate).startOfWeek(preferences.weekStart)
                launchWrite({ repository.updateTask(task.id, task.weekTask(first, first.plusDays(6)), task.done) })
            }
            TaskMenuAction.Edit, TaskMenuAction.Schedule -> openTaskDetail(task, when (route) {
                PockRoute.Year -> PocReturnTarget.Year
                PockRoute.Range -> PocReturnTarget.Range
                PockRoute.Agenda -> PocReturnTarget.Agenda
                PockRoute.Tasks -> PocReturnTarget.Tasks
                else -> PocReturnTarget.Calendar
            })
            TaskMenuAction.AddSubtask -> openQuickAdd(
                QuickAddKind.Task,
                when (route) {
                    PockRoute.Year -> PocReturnTarget.Year
                    PockRoute.Range -> PocReturnTarget.Range
                    PockRoute.Agenda -> PocReturnTarget.Agenda
                    else -> PocReturnTarget.Tasks
                },
                morphFromAddPill = true,
                parentTaskId = task.id,
                date = task.due,
            )
            TaskMenuAction.Promote -> launchWrite({ repository.reparentTask(task, null) })
            TaskMenuAction.Today -> launchWrite({ repository.rescheduleTask(task.id, now.today) }) { showUndo(it) }
            TaskMenuAction.Tomorrow -> launchWrite({ repository.rescheduleTask(task.id, now.today.plusDays(1)) }) { showUndo(it) }
            TaskMenuAction.NextWeek -> launchWrite({ repository.rescheduleTask(task.id, now.today.plusDays(7)) }) { showUndo(it) }
            TaskMenuAction.Cancel -> launchWrite({ repository.setCancelled(task, true, RecurrenceEditScope.This) })
            TaskMenuAction.CancelSeries -> launchWrite({ repository.setCancelled(task, true, RecurrenceEditScope.All) })
            TaskMenuAction.ToggleDone -> setTaskDone(task, !task.closed)
            TaskMenuAction.Duplicate -> launchWrite({ repository.duplicateTask(task, textContext.getString(R.string.host_copy_suffix)) })
            TaskMenuAction.ConvertToEvent -> launchWrite({ repository.convertTaskToEvent(task) })
            TaskMenuAction.Delete -> if (task.isRecurringTask()) taskDeleteSheetTarget = task else pendingTaskDelete = task
        }
    }

    fun openAttachment(event: CalEvent, attachment: calino.malinov.ski.data.model.EventAttachment) {
        attachment.uri?.let { link ->
            runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(link))) }
                .onFailure { writeError = textContext.getString(R.string.host_attachment_no_app) }
            return
        }
        writeScope.launch {
            val opened = runCatching {
                val file = withContext(Dispatchers.IO) {
                    val bytes = attachment.data ?: repository.inlineAttachment(event, attachment) ?: return@withContext null
                    // One file per name, replaced each time: the cache holds
                    // what is open now, never a second copy of the calendar.
                    val directory = java.io.File(activity.cacheDir, "attachments").also { it.mkdirs() }
                    val name = (attachment.fileName ?: "attachment").replace(Regex("[^A-Za-z0-9._-]"), "-").take(64)
                    java.io.File(directory, name).also { it.writeBytes(bytes) }
                } ?: return@runCatching false
                val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.files", file)
                activity.startActivity(Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, attachment.mimeType ?: activity.contentResolver.getType(uri) ?: "application/octet-stream")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                })
                true
            }.getOrDefault(false)
            if (!opened) writeError = textContext.getString(R.string.host_attachment_error)
        }
    }

    fun handleEventAction(action: EventMenuAction, event: CalEvent) {
        if (event.calendarId == BirthdayCalendarId) return
        when (action) {
            EventMenuAction.Edit -> openEditor(event, when (route) {
                PockRoute.Year -> PocReturnTarget.Year
                PockRoute.Range -> PocReturnTarget.Range
                PockRoute.Agenda -> PocReturnTarget.Agenda
                else -> PocReturnTarget.Calendar
            })
            EventMenuAction.Share -> runCatching {
                val text = IcsInterop.export(listOf(event))
                val directory = java.io.File(activity.cacheDir, "calendar-exports").also { it.mkdirs() }
                val file = java.io.File(directory, "${event.title.ifBlank { "event" }.replace(Regex("[^A-Za-z0-9._-]"), "-").take(48)}.ics")
                file.writeText(text)
                val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.files", file)
                activity.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                    type = "text/calendar"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = android.content.ClipData.newRawUri(textContext.getString(R.string.host_event_clip), uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }, textContext.getString(R.string.host_share_event)))
            }.onFailure { writeError = textContext.getString(R.string.host_share_error) }
            EventMenuAction.Duplicate -> launchWrite({ repository.duplicateEvent(event, textContext.getString(R.string.host_copy_suffix)) })
            EventMenuAction.ConvertToTask -> launchWrite({ repository.convertEventToTask(event) })
            EventMenuAction.Delete ->
                if (event.calendarId in readOnlyCalendarIds) {
                    writeError = readOnlyRefusal(event.calendarId)
                } else if (isRecurringEvent(event)) {
                    eventDeleteDialogTarget = event
                } else {
                    pendingEventDelete = event
                }
        }
    }

    /**
     * Whether a drag may move [event] at all.
     *
     * Checked before the write rather than after: the grid animates an event
     * to the finger, so a move that the repository then refuses leaves the
     * card sitting on a day it was never actually moved to until the next
     * snapshot snaps it back.
     */
    fun eventIsMovable(event: CalEvent) = event.calendarId !in readOnlyCalendarIds

    fun handleEventDrop(event: CalEvent, date: LocalDate) {
        if (event.placementDate() == date || !eventIsMovable(event)) return
        launchWrite({ repository.moveEventToDate(event, date) }, indicate = PillWriteKind.Save)
    }

    fun handleEventTimeDrop(event: CalEvent, start: java.time.LocalDateTime) {
        if (event.start == start || !eventIsMovable(event)) return
        launchWrite({ repository.moveEventToDateTime(event, start) }, indicate = PillWriteKind.Save)
    }

    fun handleEventResize(event: CalEvent, durationMinutes: Int) {
        if (event.durationMinutes == durationMinutes || !eventIsMovable(event)) return
        launchWrite({ repository.resizeEvent(event, durationMinutes) }, indicate = PillWriteKind.Save)
    }

    fun restoreDetailOrigin() {
        when (detailOrigin) {
            PocReturnTarget.DayModal -> {
                route = PockRoute.Day
                showDayModal = true
            }
            PocReturnTarget.Agenda -> route = PockRoute.Agenda
            PocReturnTarget.Year -> route = PockRoute.Year
            PocReturnTarget.Range -> route = PockRoute.Range
            PocReturnTarget.Tasks -> route = PockRoute.Tasks
            PocReturnTarget.Journal -> route = PockRoute.Journal
            PocReturnTarget.Search -> {
                route = searchOriginRoute
                searchVisible = true
            }
            else -> {
                route = PockRoute.Day
                showDayModal = false
            }
        }
    }

    LaunchedEffect(route, selectedEventId, selectedEvent) {
        if (route == PockRoute.Detail && selectedEvent == null &&
            selectedEventId?.let(::isBirthdayId) == true
        ) {
            selectedEventId = null
            selectedEventOccurrenceDay = null
            restoreDetailOrigin()
        }
    }

    fun restoreTaskDetailOrigin() {
        route = when (taskDetailOrigin) {
            PocReturnTarget.Year -> PockRoute.Year
            PocReturnTarget.Range -> PockRoute.Range
            PocReturnTarget.Tasks -> PockRoute.Tasks
            PocReturnTarget.Agenda -> PockRoute.Agenda
            PocReturnTarget.Search -> searchOriginRoute.also { searchVisible = true }
            else -> PockRoute.Day
        }
    }

    // Cancelling a series replaces the edited occurrence with its master.
    // The disappearing detail can no longer run its delayed onSaved callback.
    // Clear the route now so reopening cannot resurrect that editor.
    LaunchedEffect(route, selectedTaskId, selectedTask == null) {
        if (route == PockRoute.TaskDetail && selectedTaskId != null && selectedTask == null) {
            selectedTaskId = null
            restoreTaskDetailOrigin()
        }
    }

    fun dismissQuickAdd(closeDetailStack: Boolean = false) {
        editEventId = null
        quickAddInputs.clear()
        quickAddParentTaskId = null
        quickAddStartMinute = null
        quickAddDateEpoch = null
        quickAddMorphFromAddPill = false
        if (closeDetailStack && quickAddOrigin == PocReturnTarget.Detail) {
            selectedEventId = null
            selectedEventOccurrenceDay = null
            restoreDetailOrigin()
            return
        }
        when (quickAddOrigin) {
            PocReturnTarget.Year -> {
                route = PockRoute.Year
                showDayModal = false
            }
            PocReturnTarget.Range -> {
                route = PockRoute.Range
                showDayModal = false
            }
            PocReturnTarget.DayModal -> {
                route = PockRoute.Day
                showDayModal = true
            }
            PocReturnTarget.Tasks -> {
                route = PockRoute.Tasks
                showDayModal = false
            }
            PocReturnTarget.Journal -> {
                route = PockRoute.Journal
                showDayModal = false
            }
            PocReturnTarget.Contacts -> {
                route = PockRoute.Contacts
                showDayModal = false
            }
            PocReturnTarget.Settings -> {
                route = PockRoute.Settings
                showDayModal = false
            }
            PocReturnTarget.Accounts -> {
                route = PockRoute.Accounts
                showDayModal = false
            }
            PocReturnTarget.Detail -> route = PockRoute.Detail
            PocReturnTarget.TaskDetail -> route = PockRoute.TaskDetail
            PocReturnTarget.Agenda -> {
                route = PockRoute.Agenda
                showDayModal = false
            }
            PocReturnTarget.Search -> {
                route = searchOriginRoute
                searchVisible = true
            }
            PocReturnTarget.Calendar -> {
                route = PockRoute.Day
                showDayModal = false
            }
        }
    }

    LaunchedEffect(activity.hotkeyRequest) {
        when (activity.consumeHotkey()) {
            CalinoHotkey.Search -> {
                searchOriginRoute = route
                sidebarVisible = false
                searchVisible = true
            }
            CalinoHotkey.NewEvent -> {
                if (!searchVisible) openQuickAdd(QuickAddKind.Event, PocReturnTarget.Calendar, morphFromAddPill = true)
            }
            // Esc closes the topmost thing that is open, and nothing else: it
            // must not walk the person back out of the app.
            CalinoHotkey.Dismiss -> when {
                searchVisible -> searchVisible = false
                showDayModal -> showDayModal = false
                sidebarVisible -> sidebarVisible = false
                route == PockRoute.QuickAdd -> dismissQuickAdd()
            }
            null -> Unit
        }
    }

    fun navigateRoot(next: PockRoute) {
        // Another root choice supersedes an in-flight edge settle.
        calendarEdge.drag(null, 0f)
        showDayModal = false
        monthOpenedFromYear = false
        journalReviewVisible = false
        editEventId = null
        selectedEventId = null
        selectedEventOccurrenceDay = null
        route = next
    }

    fun commitRootBack() {
        when {
            sidebarVisible -> sidebarVisible = false
            journalReviewVisible -> journalReviewVisible = false
            route == PockRoute.QuickAdd -> dismissQuickAdd(closeDetailStack = true)
            route == PockRoute.Detail -> {
                selectedEventId = null
                selectedEventOccurrenceDay = null
                restoreDetailOrigin()
            }
            route == PockRoute.TaskDetail -> {
                selectedTaskId = null
                restoreTaskDetailOrigin()
            }
            route == PockRoute.Notifications -> route = if (notificationOrigin == PocReturnTarget.Settings) PockRoute.Settings else PockRoute.Day
            route == PockRoute.RecentlyDeleted -> route = PockRoute.Settings
            route == PockRoute.Accounts -> {
                accountsAutoAdd = false
                route = when (accountsOrigin) {
                    PocReturnTarget.Settings -> PockRoute.Settings
                    PocReturnTarget.Year -> PockRoute.Year
                    PocReturnTarget.Range -> PockRoute.Range
                    PocReturnTarget.Agenda -> PockRoute.Agenda
                    else -> PockRoute.Day
                }
            }
            showDayModal -> showDayModal = false
            route == PockRoute.Day && monthOpenedFromYear -> {
                monthOpenedFromYear = false
                route = PockRoute.Year
            }
            else -> route = PockRoute.Day
        }
    }
    val currentRootRoute = when (visibleRoute) {
        PockRoute.Day -> PockRoute.Day
        PockRoute.Year -> PockRoute.Year
        PockRoute.Range -> PockRoute.Range
        PockRoute.Agenda -> PockRoute.Agenda
        PockRoute.Tasks -> PockRoute.Tasks
        PockRoute.Journal -> PockRoute.Journal
        PockRoute.Contacts -> PockRoute.Contacts
        PockRoute.Settings -> PockRoute.Settings
        PockRoute.Accounts -> PockRoute.Accounts
        PockRoute.Detail -> detailOriginRootRoute(detailOrigin, searchOriginRoute)
        PockRoute.TaskDetail -> when (taskDetailOrigin) {
            PocReturnTarget.Agenda -> PockRoute.Agenda
            PocReturnTarget.Year -> PockRoute.Year
            PocReturnTarget.Range -> PockRoute.Range
            PocReturnTarget.Tasks -> PockRoute.Tasks
            PocReturnTarget.Search -> searchOriginRoute
            else -> PockRoute.Day
        }
        PockRoute.QuickAdd -> when (quickAddOrigin) {
            PocReturnTarget.Agenda -> PockRoute.Agenda
            PocReturnTarget.Year -> PockRoute.Year
            PocReturnTarget.Range -> PockRoute.Range
            PocReturnTarget.Tasks -> PockRoute.Tasks
            PocReturnTarget.Journal -> PockRoute.Journal
            PocReturnTarget.Contacts -> PockRoute.Contacts
            PocReturnTarget.Settings -> PockRoute.Settings
            PocReturnTarget.Detail -> detailOriginRootRoute(detailOrigin, searchOriginRoute)
            PocReturnTarget.Search -> searchOriginRoute
            else -> PockRoute.Day
        }
        PockRoute.Notifications -> PockRoute.Notifications
        PockRoute.RecentlyDeleted -> PockRoute.RecentlyDeleted
    }
    fun computePredictiveBackDestination() = when (route) {
        PockRoute.Notifications -> if (notificationOrigin == PocReturnTarget.Settings) PockRoute.Settings else PockRoute.Day
        PockRoute.RecentlyDeleted -> PockRoute.Settings
        PockRoute.Accounts -> when (accountsOrigin) {
            PocReturnTarget.Settings -> PockRoute.Settings
            PocReturnTarget.Year -> PockRoute.Year
            PocReturnTarget.Range -> PockRoute.Range
            PocReturnTarget.Agenda -> PockRoute.Agenda
            else -> PockRoute.Day
        }
        PockRoute.Day -> if (monthOpenedFromYear) PockRoute.Year else PockRoute.Day
        else -> PockRoute.Day
    }
    // Captured once per gesture, at its first frame, and held there through
    // the whole drag and the settle handoff below -- never re-derived from
    // `route` after `commitRootBack()` changes it. `route` itself is what
    // the destination formula above switches on, so recomputing live after
    // commit can name a *different* screen (e.g. back from Notifications
    // lands on Settings, whose own back destination is Day): the movable
    // content keyed on this value would then be recreated mid-handoff,
    // reintroducing the exact jump this is meant to prevent.
    var predictiveBackDestination by remember { mutableStateOf<PockRoute>(PockRoute.Day) }
    val rootPredictiveBackEnabled = calendarEdge.target == null && !sidebarVisible && !journalReviewVisible && !journalEditorVisible &&
        !showDayModal && (route != PockRoute.Day || monthOpenedFromYear) && route != PockRoute.Detail &&
        route != PockRoute.TaskDetail && route != PockRoute.QuickAdd
    PredictiveBackHandler(enabled = rootPredictiveBackEnabled) { events ->
        try {
            rootBackInProgress = true
            predictiveBackDestination = computePredictiveBackDestination()
            events.collect { event ->
                rootBackProgress = PredictiveBackEasing.transform(event.progress.coerceIn(0f, 1f))
            }
            rootBackProgress = 1f
            predictiveRouteCommit = true
            commitRootBack()
            // Snapshot writes are applied together: the departing route's
            // final gesture frame is followed by the destination at rest,
            // without replaying the ordinary quarter-width route animation.
            rootBackProgress = 0f
            rootBackInProgress = false
        } catch (cancelled: CancellationException) {
            androidx.compose.animation.core.animate(
                rootBackProgress,
                0f,
                animationSpec = CalinoMotion.gestureReturn(),
            ) { value, _ -> rootBackProgress = value }
            rootBackInProgress = false
            throw cancelled
        }
    }
    // Registered after the root handler so an open pill menu or dock is
    // what Back closes first, before any route or sheet.
    // The dock is a saved resting shape; Back only closes what opened over it.
    val pillBaseMode = if (preferences.menuPill && preferences.pillDocked) AddPillMode.Dock else AddPillMode.Rest
    BackHandler(enabled = pillMode != pillBaseMode) { pillMode = pillBaseMode }

    val aiContextBlur by animateDpAsState(
        targetValue = if (aiBusy || aiCandidates != null) 10.dp else 0.dp,
        animationSpec = tween(CalinoMotion.SurfaceFadeMillis),
        label = "AI context blur",
    )
    // One sync marker for the whole app. The calendar headings read it from
    // here; the Calendars screen remains the place that explains and retries.
    // Both halves are remembered: this is a static local wrapping the entire
    // app, so a value with a fresh identity on every recomposition would
    // invalidate every surface under it.
    val syncRoute = rememberUpdatedState(route)
    val openSyncDetail: () -> Unit = remember {
        {
            // Come back to the calendar the marker was tapped from, not to
            // Day: the marker is on three different roots.
            accountsOrigin = when (syncRoute.value) {
                PockRoute.Year -> PocReturnTarget.Year
                PockRoute.Range -> PocReturnTarget.Range
                PockRoute.Agenda -> PocReturnTarget.Agenda
                else -> PocReturnTarget.Calendar
            }
            accountsFocusSyncIssues = true
            route = PockRoute.Accounts
        }
    }
    val syncStatus = remember(snapshot.sync, writeHealth, openSyncDetail) {
        CalinoSyncStatus(state = snapshot.sync, writes = writeHealth, onOpenDetail = openSyncDetail)
    }
    // Every surface shows a slice of the tasks; a subtask's parent can sit
    // outside the slice, and still has to be nameable there.
    val taskLookup: (String) -> CalTask? = remember(calendarTasks) {
        val byId = calendarTasks.associateBy { it.id }
        ({ id: String -> byId[id] })
    }
    CompositionLocalProvider(
        LocalCalinoSync provides syncStatus,
        LocalTaskLookup provides taskLookup,
        calino.malinov.ski.state.LocalAttachmentOpener provides ::openAttachment,
    ) {
    // Keep the blur on the calendar/content sibling only. AI surfaces are
    // drawn after this block and must stay crisp above the blurred context.
    BoxWithConstraints(Modifier.fillMaxSize()) {
    // The add pill follows the month split's right-side lane on every root
    // that exposes it. Use the same width/height rule here so changing roots
    // does not make the pill jump back to the center on a tablet in landscape.
    val tabletLandscape = shouldSplit(maxWidth.value.toInt(), maxHeight.value.toInt())
    val compactWindow = calinoLayoutSpec(
        maxWidth.value.roundToInt(), maxHeight.value.roundToInt(), LocalFoldPosture.current,
    ).windowClass == CalinoWindowClass.Compact
    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize()
            .background(CalinoColors.Canvas)
            .blur(aiContextBlur)
            // Let each active surface paint behind the gesture-navigation
            // lane. Interactive floating controls still apply that bottom
            // inset themselves below.
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                ),
            ),
    ) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
        val rootRoute = currentRootRoute
        val rootTransition = updateTransition(rootRoute, label = "root destination")
        val calendarRoots = remember { setOf(PockRoute.Day, PockRoute.Year) }
        val sharedSplitGeometry = shouldSplit(maxWidth.value.toInt(), maxHeight.value.toInt()) &&
            !LocalFoldPosture.current.isBookPosture &&
            (LocalHingeOpenness.current?.value?.let(::foldSplitProgress) ?: 0f) == 0f
        val sharedDayPane = rememberSplitDayPaneState(
            day = selectedDate,
            enabled = sharedSplitGeometry && rootRoute in calendarRoots,
            onDateChanged = ::selectCalendarDate,
        )
        // One pane stays mounted during Month/Year transitions and predictive
        // back between them. Other routes keep their ordinary full-page motion.
        val stationaryDayPane = sharedSplitGeometry &&
            rootTransition.currentState in calendarRoots && rootTransition.targetState in calendarRoots &&
            (!rootBackInProgress || predictiveBackDestination in calendarRoots)
        val sharedLaneWidth = sharedDayPane.width + 44.dp
        val sharedLaneWidthPx = with(LocalDensity.current) { sharedLaneWidth.toPx() }
        val sharedEventIndex = remember(calendarEvents) { EventDateIndex.build(calendarEvents) }
        val sharedTasksByDueDate = remember(calendarTasks, preferences.hideCompletedTasks) {
            calendarTasks.filter { it.due != null && !(preferences.hideCompletedTasks && it.closed) }
                .groupBy { it.due!! }
                .mapValues { (date, tasks) -> tasksDueOn(tasks, date) }
        }
        // The add pill is frosted glass over whatever surface is behind it, so
        // that surface is recorded here and the pill draws a blurred copy of
        // its own patch of it. The pill is a sibling of this stack, never a
        // child, so nothing recurses.
        val surfaceLayer = rememberGraphicsLayer()
        var surfaceOrigin by remember { mutableStateOf(Offset.Zero) }
        val rootDestination: @Composable (PockRoute) -> Unit = { currentRoute ->
            saveableStateHolder.SaveableStateProvider("root:${currentRoute.saveableKey()}") {
                when (currentRoute) {
                    PockRoute.Day -> HomeScreen(
                        // A toast sits in the lane the zoom handle travels to at
                        // the detailed month level; the calendar gives that lane
                        // its own room so the handle stays tappable.
                        bottomClearance = bottomClearance,
                        repository = repository,
                        journals = snapshot.journals,
                        tasks = calendarTasks,
                        sourceEvents = snapshot.events,
                        visibleCalendarIds = visibleCalendarIds,
                        filterCalendarVisibility = true,
                        modifier = Modifier.fillMaxSize(),
                        interactionEnabled = route == PockRoute.Day && !showDayModal && !journalReviewVisible && !calendarEdge.settling,
                        monthZoomRequest = monthZoomRequest,
                        zoomBackEnabled = !preferences.exitOnBack && !monthOpenedFromYear && calendarEdge.target == null,
                        agendaEdgeProgress = { if (calendarEdge.target == CalendarEdge.Agenda) calendarEdge.progress else 0f },
                        onZoomViewportBounds = { calendarViewportBounds = it },
                        onEdgeDrag = { edge, progress ->
                            if (edge == CalendarEdge.Agenda && calendarEdge.target != edge) {
                                agendaStartRequestId += 1
                                agendaStartRequest = AgendaStartRequest(agendaStartRequestId, selectedDate)
                            }
                            calendarEdge.drag(edge, progress)
                        },
                        onEdgeRelease = { velocity, cancelled ->
                            calendarEdge.release(velocity, cancelled) { edge ->
                                // The live destination migrates into its settled slot.
                                // Suppress a second route animation after the geometric settle.
                                predictiveRouteCommit = true
                                navigateRoot(if (edge == CalendarEdge.Year) PockRoute.Year else PockRoute.Agenda)
                            }
                        },
                        initialDate = selectedDate,
                        sharedDayPane = sharedDayPane.takeIf { sharedSplitGeometry },
                        dayPaneExternallyHosted = stationaryDayPane,
                        onOpenMenu = { sidebarVisible = true },
                        onDateChanged = ::selectCalendarDate,
                        onSwipeLabelDaysChanged = { swipeLabelDays = it },
                        onSwipeLabelTravel = { swipeLabelTravel = it },
                        onDayClick = { date -> selectCalendarDate(date); showDayModal = true; route = PockRoute.Day },
                        onEventClick = { event ->
                            selectedEventId = event.id
                            selectedEventOccurrenceDay = selectedDate.toEpochDay()
                            detailOrigin = PocReturnTarget.Calendar
                            showDayModal = false
                            route = PockRoute.Detail
                        },
                        onEventAction = ::handleEventAction,
                        onEventDrop = ::handleEventDrop,
                        onEventTimeDrop = ::handleEventTimeDrop,
                        onCreateEventAt = { start ->
                            tour.report(calino.malinov.ski.state.TourEvent.EditorOpenedByHold)
                            selectCalendarDate(start.toLocalDate())
                            openQuickAdd(
                                QuickAddKind.Event,
                                PocReturnTarget.Calendar,
                                morphFromAddPill = true,
                                startMinute = start.toLocalTime().toSecondOfDay() / 60,
                            )
                        },
                        onCreateEventOnDay = { day ->
                            tour.report(calino.malinov.ski.state.TourEvent.EditorOpenedByHold)
                            selectCalendarDate(day)
                            openQuickAdd(QuickAddKind.Event, PocReturnTarget.Calendar, morphFromAddPill = true, date = day)
                        },
                        onTaskDrop = { task, date ->
                            launchWrite({ repository.rescheduleTask(task.id, date) }) { showUndo(it) }
                        },
                        onTaskDone = { task, done ->
                            setTaskDone(task, done)
                        },
                        onTaskClick = { task ->
                            openTaskDetail(task, PocReturnTarget.Calendar)
                        },
                        onTaskAction = ::handleTaskAction,
                        onSplitPaneChanged = { splitMonthLayoutVisible = it },
                        onDayInFocusChanged = { calendarDayInFocus = it },
                    )
                    PockRoute.Year -> {
                    val yearToday = LocalCalinoNow.current.today
                    YearScreen(
                        events = calendarEvents,
                        tasks = calendarTasks,
                        initialDate = selectedDate,
                        sharedDayPane = sharedDayPane.takeIf { sharedSplitGeometry },
                        dayPaneExternallyHosted = stationaryDayPane,
                        modifier = Modifier.fillMaxSize(),
                        onOpenMenu = { sidebarVisible = true },
                        onDateChanged = { if (route == PockRoute.Year) selectCalendarDate(it) },
                        onMonthBounds = { month, bounds ->
                            if (month == YearMonth.from(selectedDate) && bounds.width > 0f && bounds.height > 0f) {
                                edgeMonthBounds = bounds
                            }
                        },
                        onOpenMonth = { month, tile ->
                            yearZoomOrigin = SurfaceOriginBounds(tile, YearTileCornerRadius)
                            selectCalendarDate(
                                if (sharedSplitGeometry && YearMonth.from(selectedDate) == month) selectedDate
                                else if (YearMonth.from(yearToday) == month) yearToday else month.atDay(1),
                            )
                            monthZoomRequest += 1
                            navigateRoot(PockRoute.Day)
                            monthOpenedFromYear = true
                        },
                        onEventClick = { day, event ->
                            selectedEventId = event.id
                            selectedEventOccurrenceDay = day.toEpochDay()
                            detailOrigin = PocReturnTarget.Year
                            route = PockRoute.Detail
                        },
                        onEventAction = ::handleEventAction,
                        onTaskClick = { task -> openTaskDetail(task, PocReturnTarget.Year) },
                        onTaskAction = ::handleTaskAction,
                        onTaskDone = { task, done ->
                            setTaskDone(task, done)
                        },
                        onAddOn = { day ->
                            selectCalendarDate(day)
                            openQuickAdd(QuickAddKind.Event, PocReturnTarget.Year, morphFromAddPill = true)
                        },
                    )
                    }
                    PockRoute.Range -> RangeScreen(
                        events = calendarEvents,
                        tasks = calendarTasks,
                        initialDate = selectedDate,
                        modifier = Modifier.fillMaxSize(),
                        onOpenMenu = { sidebarVisible = true },
                        onDateChanged = ::selectCalendarDate,
                        onFirstVisibleDayChanged = { rangeFirstVisibleEpoch = it.toEpochDay() },
                        onWeekPopoverVisibilityChange = { rangeWeekPopoverVisible = it },
                        onEventClick = { day, event ->
                            selectedEventId = event.id
                            selectedEventOccurrenceDay = day.toEpochDay()
                            detailOrigin = PocReturnTarget.Range
                            route = PockRoute.Detail
                        },
                        onEventAction = ::handleEventAction,
                        onEventDrop = ::handleEventDrop,
                        onEventTimeDrop = ::handleEventTimeDrop,
                        onEventResize = ::handleEventResize,
                        onCreateEventAt = { start ->
                            selectCalendarDate(start.toLocalDate())
                            openQuickAdd(
                                QuickAddKind.Event,
                                PocReturnTarget.Range,
                                morphFromAddPill = true,
                                startMinute = start.toLocalTime().toSecondOfDay() / 60,
                            )
                        },
                        taskIsWritable = { it.calendarId !in readOnlyCalendarIds },
                        onTaskSchedule = { task, day, time -> launchWrite({ repository.updateTask(task.id, task.scheduledTask(day, time), task.done) }) },
                        onTaskWeek = { task, first, last -> launchWrite({ repository.updateTask(task.id, task.weekTask(first, last), task.done) }) },
                        onAddWeekTask = ::addWeekTask,
                        onWeekTaskDetails = { title, first, last ->
                            val calendar = snapshot.calendars.firstOrNull { !it.readOnly && it.accepts("VTODO") }
                            if (calendar == null) writeError = textContext.getString(R.string.host_tasks_no_calendar)
                            else {
                                openQuickAdd(QuickAddKind.Task, PocReturnTarget.Range, morphFromAddPill = true, date = first)
                                externalDraft = blankEditorDraft(kind = PocQuickAddKind.Task, date = last, title = title)
                                    .copy(taskStartDate = first, taskDueAbsent = false, calendarId = calendar.id, color = calendar.color, allDay = true,
                                        touched = setOf(calino.malinov.ski.data.model.EditorField.Date, calino.malinov.ski.data.model.EditorField.Time))
                            }
                        },
                        onTaskClick = { task -> openTaskDetail(task, PocReturnTarget.Range) },
                        onTaskAction = ::handleTaskAction,
                        onTaskDone = { task, done ->
                            setTaskDone(task, done)
                        },
                    )
                    PockRoute.Agenda -> AgendaScreen(
                        // The snapshot rather than a direct repository
                        // read: a plain read inside composition does not
                        // subscribe, so an async refresh would not repaint.
                        events = calendarEvents,
                        tasks = calendarTasks,
                        pendingInvitations = calendarEvents.filter { invitation ->
                            val account = calDavAccounts.firstOrNull { candidate ->
                                candidate.calendars.any { it.id == invitation.calendarId }
                            }
                            val own = account?.calendarUserAddresses.orEmpty().map(::normalizedCalendarAddress).toSet()
                            account?.autoSchedule == true && invitation.calendarId !in readOnlyCalendarIds &&
                                invitation.organizer != null &&
                                normalizedCalendarAddress(invitation.organizer.address) !in own &&
                                invitation.attendees.count {
                                    normalizedCalendarAddress(it.email) in own &&
                                        it.participationStatus.equals("NEEDS-ACTION", ignoreCase = true)
                                } == 1
                        }.distinctBy { it.uid ?: it.id },
                        modifier = Modifier.fillMaxSize(),
                        initialDate = selectedDate,
                        focusReportingEnabled = route == PockRoute.Agenda,
                        startRequest = agendaStartRequest,
                        onOpenMenu = { sidebarVisible = true },
                        onDateChanged = {
                            agendaPillLabelDirection = it.compareTo(selectedDate)
                            selectCalendarDate(it)
                        },
                        onSwipeLabelDaysChanged = { agendaSwipeLabelDays = it },
                        onSwipeLabelTravel = { agendaSwipeLabelTravel = it },
                        onEventClick = { day, event ->
                            selectedEventId = event.id
                            selectedEventOccurrenceDay = day.toEpochDay()
                            detailOrigin = PocReturnTarget.Agenda
                            route = PockRoute.Detail
                        },
                        onEventAction = ::handleEventAction,
                        onEventDrop = ::handleEventDrop,
                        onTaskDrop = { task, date ->
                            launchWrite({ repository.rescheduleTask(task.id, date) }) { showUndo(it) }
                        },
                        onTaskClick = { task ->
                            openTaskDetail(task, PocReturnTarget.Agenda)
                        },
                        onTaskAction = ::handleTaskAction,
                        onTaskDone = { task, done ->
                            setTaskDone(task, done)
                        },
                        onAddOn = { date ->
                            selectCalendarDate(date)
                            openQuickAdd(QuickAddKind.Event, PocReturnTarget.Agenda, morphFromAddPill = true)
                        },
                    )
                    PockRoute.Tasks -> Tasks(
                        tasks = snapshot.tasks,
                        onComplete = { task -> setTaskDone(task, true) },
                        onReopen = { task -> setTaskDone(task, false) },
                        onReschedule = { task ->
                            launchWrite({ repository.rescheduleTask(task.id, fallbackRescheduleDate(task.due, selectedDate, now.today)) }) {
                                showUndo(it)
                            }
                        },
                        onRescheduleTo = { task, date ->
                            launchWrite({ repository.rescheduleTask(task.id, date) }) { showUndo(it) }
                        },
                        onTaskClick = { task ->
                            openTaskDetail(task, PocReturnTarget.Tasks)
                        },
                        onOpenMenu = { sidebarVisible = true },
                        onTaskAction = ::handleTaskAction,
                        onTaskDrop = { task, target ->
                            launchWrite({ repository.reparentTask(task, target?.id) }, indicate = PillWriteKind.Save)
                        },
                    )
                    PockRoute.Journal -> JournalSurface(
                        entries = snapshot.journals,
                        newEntryDate = selectedDate,
                        // The same category list the event and task editors offer,
                        // so an entry can be tagged with what the calendar uses.
                        knownCategories = remember(snapshot.categories, preferences.userCategories, preferences.autoCategoryRules) {
                            (snapshot.categories + preferences.userCategories + preferences.autoCategoryRules.map { it.category })
                                .distinct()
                        },
                        onCreate = { entry ->
                            performWrite(
                                operation = {
                                    repository.addJournal(
                                        NewJournal(entry.date, entry.title, entry.body, entry.categories),
                                    )
                                },
                                indicate = PillWriteKind.Save,
                            )
                        },
                        onUpdate = { entry ->
                            performWrite(
                                operation = {
                                    repository.updateJournal(
                                        entry.id,
                                        NewJournal(entry.date, entry.title, entry.body, entry.categories),
                                    )
                                },
                                indicate = PillWriteKind.Save,
                            )
                        },
                        onDelete = { entry -> launchWrite(operation = { repository.deleteJournal(entry.id) }, indicate = PillWriteKind.Remove) { it?.let(::showUndo) } },
                        onEditingChanged = { editing ->
                            journalEditorVisible = editing
                            if (!editing && journalSearchReturn && journalOpenEntryId == null) {
                                journalSearchReturn = false
                                route = searchOriginRoute
                                searchVisible = true
                            }
                        },
                        openEntryId = journalOpenEntryId,
                        onOpenEntryConsumed = { journalOpenEntryId = null },
                        onOpenMenu = { sidebarVisible = true },
                        onOpenSearch = {
                            searchOriginRoute = PockRoute.Journal
                            searchVisible = true
                        },
                        startEntryRequest = journalEntryRequest,
                    )
                    PockRoute.Contacts -> ContactsSurface(
                        contacts = snapshot.contacts,
                        addressBooks = snapshot.addressBooks,
                        events = snapshot.events,
                        selectedContactId = selectedContactId,
                        onSelectedContactChanged = { selectedContactId = it },
                        onCreate = { input ->
                            performWrite(operation = { repository.addContact(input) }) {
                                selectedContactId = it.id
                            }
                        },
                        onUpdate = { contact ->
                            performWrite(operation = { repository.updateContact(contact.id, contact.toNewContact()) }) {
                                selectedContactId = it.id
                            }
                        },
                        onDelete = { contact ->
                            launchWrite(
                                operation = { repository.deleteContact(contact.id) },
                                indicate = PillWriteKind.Remove,
                            ) {
                                it?.let(::showUndo)
                                if (selectedContactId == contact.id) selectedContactId = null
                            }
                        },
                        onAddBirthday = { contact, date, anniversary ->
                            savePillLane.saveStarted(PillWriteKind.Save)
                            var landed = false
                            try {
                                val reminderCalendarId = defaultEventCalendarId(
                                    eventDestinationCalendars(snapshot.calendars, null, fixtureHiddenCalendarIds),
                                    null,
                                ) ?: error(textContext.getString(R.string.ed_editor_no_calendar))
                                repository.addLocalEvent(
                                    contactReminderEvent(
                                        contact = contact,
                                        date = date,
                                        calendarId = reminderCalendarId,
                                        anniversary = anniversary,
                                    ),
                                )
                                landed = true
                            } catch (error: Throwable) {
                                writeError = error.message ?: textContext.getString(R.string.host_reminder_write_error)
                            } finally {
                                savePillLane.saveFinished(success = landed)
                            }
                        },
                        onOpenMenu = { sidebarVisible = true },
                        startEntryRequest = contactRequest,
                    )
                    PockRoute.Settings -> SettingsSurface(
                        onOpenNotifications = {
                            notificationOrigin = PocReturnTarget.Settings
                            route = PockRoute.Notifications
                        },
                        onOpenRecentlyDeleted = { route = PockRoute.RecentlyDeleted },
                        onOpenMenu = { sidebarVisible = true },
                        calDavAccounts = calDavAccounts,
                        hasLiveData = pocViewModel.hasLiveData,
                        onOpenAccounts = { startAdding, focusAccountId ->
                            accountsOrigin = PocReturnTarget.Settings
                            accountsAutoAdd = startAdding
                            accountsFocusId = focusAccountId
                            route = PockRoute.Accounts
                        },
                        openAiVisionRequest = openAiSettingsRequest,
                        onImportCalendar = { importLauncher.launch(arrayOf("text/calendar", "application/ics", "application/octet-stream")) },
                        onExportCalendar = { exportCalendarPicker = true },
                        webcalSubscriptions = webcalSubscriptions,
                        onSubscribeWebcal = { form -> pocViewModel.addWebcalSubscription(form) },
                        onRemoveWebcal = pocViewModel::removeWebcalSubscription,
                        onSyncWebcal = pocViewModel::syncWebcal,
                        onToggleWebcalNotify = pocViewModel::onWebcalNotifyRemindersChanged,
                        backgroundSyncCadence = pocViewModel.backgroundSyncCadence,
                        backgroundSyncStatus = pocViewModel.backgroundSyncStatus,
                        onBackgroundSyncCadenceChanged = pocViewModel::updateBackgroundSyncCadence,
                        categoryCatalog = remember(snapshot.categories, snapshot.events, snapshot.tasks) {
                            CategoryCatalog(
                                knownCategories = snapshot.categories,
                                // One entry per series, not per expanded occurrence.
                                records = snapshot.events.filterNot { it.calendarId == BirthdayCalendarId }
                                    .distinctBy { it.uid ?: it.id }.map { it.title to it.categories } +
                                    snapshot.tasks.map { it.title to listOfNotNull(it.category) },
                            )
                        },
                    )
                    PockRoute.Accounts -> CalendarAccountsSurface(
                        accounts = calDavAccounts,
                        // Read on entry, on resume and after a grant: the
                        // roster is what exists on the device, which changes
                        // while Calino is not looking. The surface holds the
                        // last read so nothing is queried per frame.
                        readDeviceCalendars = { pocViewModel.availableDeviceCalendars() },
                        birthdaySettings = birthdaySettings,
                        onBirthdaysChanged = pocViewModel::setBirthdays,
                        importedCalendarIds = pocViewModel.importedCalendarIds,
                        onImportedCalendarsChanged = {
                            pocViewModel.onImportedCalendarsChanged(it)
                        },
                        importedReminderCalendarIds = pocViewModel.importedReminderCalendarIds,
                        writableImportedCalendarIds = pocViewModel.writableImportedCalendarIds,
                        onWritableImportedCalendarsChanged = pocViewModel::onWritableImportedCalendarsChanged,
                        onImportedReminderCalendarsChanged = {
                            pocViewModel.onImportedReminderCalendarsChanged(it)
                        },
                        client = pocViewModel.calDavClient,
                        onImportAccounts = pocViewModel::importAccounts,
                        onAddAccount = { form, calendars -> pocViewModel.onAccountConnected(form, calendars) },
                        onCalendarEnabled = { accountId, calendarId, enabled ->
                            pocViewModel.onCalendarEnabled(accountId, calendarId, enabled)
                        },
                        onAddressBookEnabled = { accountId, addressBookId, enabled ->
                            pocViewModel.onAddressBookEnabled(accountId, addressBookId, enabled)
                        },
                        onRemoveAccount = { pocViewModel.onAccountRemoved(it) },
                        onAccountProtocolChanged = { accountId, protocol ->
                            pocViewModel.onAccountProtocolChanged(accountId, protocol)
                        },
                        onAccountCertificateChanged = { accountId, alias ->
                            pocViewModel.onAccountCertificateChanged(accountId, alias)
                        },
                        projectedCalendarIds = pocViewModel.projectedCalendarIds,
                        onProjectedCalendarsChanged = { pocViewModel.onProjectedCalendarsChanged(it) },
                        syncState = snapshot.sync,
                        onRefresh = { pocViewModel.refresh() },
                        pendingChanges = pendingChanges,
                        onRetryPendingChange = { pocViewModel.retryPendingChange(it) },
                        onDiscardPendingChange = { pocViewModel.discardPendingChange(it) },
                        onRetryAllPendingChanges = { pocViewModel.retryAllPendingChanges() },
                        modifier = Modifier.fillMaxSize(),
                        onOpenMenu = { sidebarVisible = true },
                        startAdding = accountsAutoAdd,
                        onStartAddingConsumed = { accountsAutoAdd = false },
                        focusAccountId = accountsFocusId,
                        onFocusAccountConsumed = { accountsFocusId = null },
                        focusPendingWrites = accountsFocusSyncIssues,
                        onFocusPendingWritesConsumed = { accountsFocusSyncIssues = false },
                    )
                    PockRoute.Detail, PockRoute.TaskDetail -> Unit
                    PockRoute.RecentlyDeleted -> {
                        var trashVersion by remember { mutableIntStateOf(0) }
                        val trashed = remember(trashVersion, snapshot.revision) { pocViewModel.trashedItems() }
                        RecentlyDeletedSurface(
                            items = trashed,
                            onRestore = { entry ->
                                launchWrite({ pocViewModel.restoreFromTrash(entry.id) }) { trashVersion++ }
                                trashVersion++
                            },
                            onDeleteForever = { entry ->
                                pocViewModel.deleteTrashed(entry.id)
                                trashVersion++
                            },
                            onEmpty = {
                                pocViewModel.emptyTrash()
                                trashVersion++
                            },
                        )
                    }
                    PockRoute.Notifications -> NotificationsSurface(
                        state = rememberNotificationSurfaceState(),
                        onOpenFiring = { firing ->
                            if (firing.isBirthday && firing.displayDate != null) {
                                selectCalendarDate(firing.displayDate)
                                route = PockRoute.Day
                                return@NotificationsSurface
                            }
                            // The surface lists what is scheduled, so a row is
                            // a way into the record just as the notification is.
                            val link = ReminderDeepLink(
                                kind = firing.kind,
                                recordId = firing.recordId,
                                uid = firing.uid,
                                occurrenceDay = firing.occurrenceDay,
                            )
                            when (firing.kind) {
                                ReminderKind.Event -> ReminderDeepLinks.resolveEvent(link, snapshot.events)?.let { event ->
                                    selectedEventId = event.id
                                    selectedEventOccurrenceDay = firing.occurrenceDay ?: event.placementDate()?.toEpochDay()
                                    detailOrigin = PocReturnTarget.Settings
                                    route = PockRoute.Detail
                                }
                                ReminderKind.Task -> ReminderDeepLinks.resolveTask(link, snapshot.tasks)?.let { task ->
                                    openTaskDetail(task, PocReturnTarget.Settings)
                                }
                            }
                        },
                    )
                    PockRoute.QuickAdd -> Unit
                }
            }
        }
        // The predictive-back destination is composed once, through a movable
        // reference, and only ever migrates between the live preview below
        // and the settled AnimatedContent slot -- never disposed and
        // recreated between them. Two separate `rootDestination(...)` call
        // sites here would each mount their own composition of "the same"
        // screen: `remember` state built up while the preview tracked the
        // finger (scroll position, in-flight layout) would be discarded the
        // instant the gesture committed and a fresh instance took over,
        // which read as a one-frame jump, and dragged the header controls
        // (menu button) along with it since they live inside that subtree.
        //
        // One movable reference per route, kept for the activity's lifetime, so a
        // route's composition never swaps between a movable and a direct call
        // site when the gesture's destination changes: a swap mounts the new
        // copy before the old one is disposed, and both claim the same
        // SaveableStateProvider key ("Key root:calendar was used multiple times").
        val currentRootDestination by rememberUpdatedState(rootDestination)
        val movableDestinations = remember { mutableMapOf<PockRoute, @Composable () -> Unit>() }
        val destinationContent: (PockRoute) -> (@Composable () -> Unit) = { target ->
            movableDestinations.getOrPut(target) {
                movableContentOf { currentRootDestination(target) }
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .clipToBounds()
                .onGloballyPositioned {
                    surfaceOrigin = it.positionInRoot()
                    rootSurfaceBounds = Rect(surfaceOrigin, androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat()))
                }
                .drawWithContent {
                    surfaceLayer.record { this@drawWithContent.drawContent() }
                    drawLayer(surfaceLayer)
                },
        ) {
            Box(
                Modifier.fillMaxSize().drawWithContent {
                    if (stationaryDayPane) {
                        // The entire moving route is clipped to the grid lane;
                        // its empty reserved sidebar can never paint over the pane.
                        clipRect(right = (size.width - sharedLaneWidth.toPx()).coerceAtLeast(0f)) {
                            this@drawWithContent.drawContent()
                        }
                    } else drawContent()
                },
            ) {
            val edgeTarget = calendarEdge.target
            if (rootRoute == PockRoute.Day && edgeTarget != null) {
                val previewRoute = if (edgeTarget == CalendarEdge.Year) PockRoute.Year else PockRoute.Agenda
                Box(
                    Modifier.fillMaxSize()
                        .clearAndSetSemantics { }
                        .pointerInput(edgeTarget) {
                            // A preview is paint only until route commitment.
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).consume()
                                do {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    event.changes.forEach { it.consume() }
                                } while (event.changes.any { it.pressed })
                            }
                        }
                        .graphicsLayer {
                            val progress = calendarEdge.progress
                            // Agenda rests under the lifted calendar, with a small
                            // parallax travel. Year stays still while Month contracts.
                            translationY = if (edgeTarget == CalendarEdge.Agenda) size.height * .12f * (1f - progress) else 0f
                            alpha = if (progress > 0f) 1f else 0f
                        },
                ) {
                    destinationContent(previewRoute)()
                }
            }
            if (rootBackInProgress) {
                val destinationProgress = ((rootBackProgress - PredictiveBackFadeThreshold) /
                    (1f - PredictiveBackFadeThreshold)).coerceIn(0f, 1f)
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (stationaryDayPane) {
                                transformOrigin = TransformOrigin((size.width - sharedLaneWidthPx) / (2f * size.width), .5f)
                            }
                            scaleX = 1.1f - .1f * destinationProgress
                            scaleY = scaleX
                            alpha = destinationProgress
                        },
                ) {
                    destinationContent(predictiveBackDestination)()
                }
            }
            rootTransition.AnimatedContent(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (stationaryDayPane) {
                            transformOrigin = TransformOrigin((size.width - sharedLaneWidthPx) / (2f * size.width), .5f)
                        }
                        scaleX = 1f - .1f * rootBackProgress
                        scaleY = scaleX
                        alpha = 1f - (rootBackProgress / PredictiveBackFadeThreshold)
                            .coerceIn(0f, 1f)
                        shape = RoundedCornerShape(28.dp)
                        clip = rootBackProgress > 0f
                        compositingStrategy = if (rootRoute == PockRoute.Day && edgeTarget == CalendarEdge.Agenda) {
                            CompositingStrategy.Offscreen
                        } else CompositingStrategy.Auto
                        if (rootRoute == PockRoute.Day && edgeTarget == CalendarEdge.Year) {
                            // Fade throughout the contraction rather than waiting
                            // until the miniature is almost in its Year tile.
                            val fade = ((calendarEdge.progress - .08f) / .74f).coerceIn(0f, 1f)
                            alpha = 1f - fade * fade * (3f - 2f * fade)
                        }
                    }
                    .drawWithContent {
                        val progress = calendarEdge.progress
                        val page = rootSurfaceBounds
                        if (rootRoute == PockRoute.Day && edgeTarget == CalendarEdge.Year &&
                            edgeMonthBounds != null && page != null
                        ) {
                            drawCalendarIntoYearTile(edgeMonthBounds!!, page, progress, YearTileCornerRadius.toPx())
                        } else if (rootRoute == PockRoute.Day && edgeTarget == CalendarEdge.Agenda && page != null) {
                            val header = ((calendarViewportBounds?.top ?: page.top) - page.top).coerceIn(0f, size.height)
                            // A soft moving edge rolls away below the shared heading.
                            drawCalendarWithSoftAgendaEdge(header, progress)
                        } else drawContent()
                    },
                transitionSpec = {
                    if (predictiveRouteCommit) {
                        return@AnimatedContent EnterTransition.None togetherWith ExitTransition.None
                    }
                    // A Year tile opens its month by growing out of the tile: the
                    // month page morphs itself (below) while the year stays put
                    // underneath, fading only once the month has covered it. An
                    // exit of None would unmount the year on the first frame and
                    // leave the growing page over a blank window. Back is the
                    // ordinary predictive root back, so every other pair slides.
                    if (initialState == PockRoute.Year && targetState == PockRoute.Day && monthOpenedFromYear) {
                        return@AnimatedContent EnterTransition.None togetherWith
                            fadeOut(tween(YearGrowFadeMillis, delayMillis = YearGrowHoldMillis))
                    }
                    val direction = if (targetState.rootOrder() >= initialState.rootOrder()) 1 else -1
                    (slideInHorizontally(tween(260)) {
                        direction * (if (stationaryDayPane) it - sharedLaneWidthPx.roundToInt() else it) / 4
                    } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(tween(210)) {
                            -direction * (if (stationaryDayPane) it - sharedLaneWidthPx.roundToInt() else it) / 4
                        } + fadeOut(tween(140)))
                },
            ) { currentRoute ->
                // Fixed once per arrival: a month opened from a Year tile
                // grows out of that tile. The morph rides this page's own
                // enter state, so it never touches the other routes.
                val growOrigin = remember {
                    if (currentRoute == PockRoute.Day && monthOpenedFromYear &&
                        transition.currentState == EnterExitState.PreEnter
                    ) yearZoomOrigin else null
                }
                val morph by transition.animateFloat(
                    transitionSpec = { if (growOrigin == null) snap() else CalinoMotion.containerTransform() },
                    label = "year tile grow",
                ) { state -> if (state == EnterExitState.PreEnter && growOrigin != null) 0f else 1f }
                var pageBounds by remember { mutableStateOf<Rect?>(null) }
                Box(
                    Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { coords ->
                            pageBounds = Rect(
                                coords.positionInRoot(),
                                androidx.compose.ui.geometry.Size(
                                    coords.size.width.toFloat() - if (stationaryDayPane && currentRoute in calendarRoots) sharedLaneWidthPx else 0f,
                                    coords.size.height.toFloat(),
                                ),
                            )
                        }
                        .graphicsLayer {
                            val from = growOrigin?.rect
                            val progress = morph.coerceIn(0f, 1f)
                            if (from != null && progress < 1f) {
                                val to = pageBounds
                                if (to == null || to.width <= 0f) {
                                    alpha = 0f
                                } else {
                                    applyOriginMorph(from, to, progress, growOrigin!!.cornerRadius.toPx(), 0f)
                                }
                            }
                        },
                ) {
                    destinationContent(currentRoute)()
                }
            }
            LaunchedEffect(rootRoute, predictiveRouteCommit) {
                if (predictiveRouteCommit) {
                    // Keep the no-transition decision stable until the new
                    // destination has owned complete frames. Clearing this
                    // from transitionSpec itself raced recomposition on real
                    // devices and let the ordinary slide replay after commit.
                    withFrameNanos {}
                    withFrameNanos {}
                    predictiveRouteCommit = false
                }
            }
            }
            if (stationaryDayPane) {
                Row(
                    Modifier.align(Alignment.CenterEnd).width(sharedLaneWidth).fillMaxHeight()
                        .background(CalinoColors.Canvas),
                ) {
                    DayPaneDivider(
                        collapsed = sharedDayPane.collapsed,
                        onToggle = { sharedDayPane.collapsed = !sharedDayPane.collapsed },
                    )
                    if (sharedDayPane.width > 0.dp) DayPane(
                        state = sharedDayPane.pager,
                        eventDateIndex = sharedEventIndex,
                        tasksByDueDate = sharedTasksByDueDate,
                        interactionEnabled = route in calendarRoots && !sidebarVisible && !showDayModal &&
                            !journalReviewVisible && !rootBackInProgress && !sharedDayPane.collapsed,
                        modifier = Modifier.width(sharedDayPane.width).fillMaxHeight().clipToBounds(),
                        onEventClick = { day, event ->
                            selectedEventId = event.id
                            selectedEventOccurrenceDay = day.toEpochDay()
                            detailOrigin = if (rootRoute == PockRoute.Year) PocReturnTarget.Year else PocReturnTarget.Calendar
                            route = PockRoute.Detail
                        },
                        onEventAction = ::handleEventAction,
                        onTaskClick = { task ->
                            openTaskDetail(task, if (rootRoute == PockRoute.Year) PocReturnTarget.Year else PocReturnTarget.Calendar)
                        },
                        onTaskAction = ::handleTaskAction,
                        onTaskDrop = { task, date ->
                            launchWrite({ repository.rescheduleTask(task.id, date) }) { showUndo(it) }
                        },
                        onTaskDone = { task, done -> setTaskDone(task, done) },
                        onAdd = { day ->
                            selectCalendarDate(day)
                            openQuickAdd(
                                QuickAddKind.Event,
                                if (rootRoute == PockRoute.Year) PocReturnTarget.Year else PocReturnTarget.Calendar,
                                morphFromAddPill = true,
                            )
                        },
                    )
                }
            }
        }

        when (route) {
            PockRoute.Detail -> selectedEvent?.let { event ->
                val accountForEvent: (CalEvent) -> calino.malinov.ski.data.model.CalDavAccount? = { target ->
                    calDavAccounts.firstOrNull { account -> account.calendars.any { it.id == target.calendarId } }
                }
                val addressesForEvent: (CalEvent) -> Set<String> = { target ->
                    accountForEvent(target)?.calendarUserAddresses.orEmpty()
                }
                val nonOrganizerCopy: (CalEvent) -> Boolean = { target ->
                    val normalizedSelf = addressesForEvent(target).map(::normalizedCalendarAddress).toSet()
                    target.organizer != null && normalizedCalendarAddress(target.organizer.address) !in normalizedSelf &&
                        accountForEvent(target) != null
                }
                val readOnlyForEvent: (CalEvent) -> Boolean = { target ->
                    target.calendarId in readOnlyCalendarIds || nonOrganizerCopy(target)
                }
                val canRespondToEvent: (CalEvent) -> Boolean = { target ->
                    val self = addressesForEvent(target).map(::normalizedCalendarAddress).toSet()
                    nonOrganizerCopy(target) && accountForEvent(target)?.autoSchedule == true &&
                        target.attendees.count { normalizedCalendarAddress(it.email) in self } == 1 &&
                        target.calendarId !in readOnlyCalendarIds
                    }
                EventDetail(
                    event = event,
                    readOnly = readOnlyForEvent(event),
                    selfAddresses = addressesForEvent(event),
                    canRespond = canRespondToEvent(event),
                    readOnlyForEvent = readOnlyForEvent,
                    selfAddressesForEvent = addressesForEvent,
                    canRespondToEvent = canRespondToEvent,
                    onRespond = { target, status, scope ->
                        when (val result = repository.respondToEvent(target.id, status, scope)) {
                            is WriteResult.Applied, is WriteResult.Queued -> true
                            is WriteResult.Rejected -> { writeError = result.localizedReason(textContext); false }
                        }
                    },
                    localReminders = { pocViewModel.localReminders[localReminderKey(it)] },
                    onLocalReminders = pocViewModel::setLocalReminders,
                    calendars = snapshot.calendars,
                    events = remember(calendarEvents, event, selectedEventOccurrenceDay, selectedDate) {
                        eventDetailPages(event, calendarEvents,
                            selectedEventOccurrenceDay?.let(LocalDate::ofEpochDay) ?: selectedDate)
                    },
                    onEventSelected = { selectedEventId = it.id },
                    onEditEvent = { openEditor(it, PocReturnTarget.Detail) },
                    onDeleteEvent = { target, scope ->
                        // Which occurrence the card was showing, read before
                        // the selection is cleared: a scoped delete that lost
                        // it would fall back to the series anchor and remove
                        // the wrong day.
                        val occurrence = selectedEventOccurrenceDay?.let(LocalDate::ofEpochDay)
                        // Leave the detail route as soon as its exit animation
                        // completes; the write itself may be queued and must
                        // not cause the detail surface to remount underneath.
                        selectedEventId = null
                        selectedEventOccurrenceDay = null
                        restoreDetailOrigin()
                        launchWrite(
                            { repository.deleteEvent(target.id, scope, occurrence) },
                            indicate = PillWriteKind.Remove,
                        ) { it?.let(::showUndo) }
                    },
                    onEventAction = ::handleEventAction,
                    onInlineSave = { target, input, scope ->
                        writeError = null
                        savePillLane.saveStarted(PillWriteKind.Save)
                        var landed = false
                        try {
                            when (val result = repository.updateEvent(target.id, input.copy(
                                recurrenceScope = scope,
                                recurrenceDate = if (repository is FixtureRepository && scope == RecurrenceEditScope.This)
                                    selectedEventOccurrenceDay?.let(LocalDate::ofEpochDay) else input.recurrenceDate,
                            ))) {
                                is WriteResult.Applied -> true.also { landed = true }
                                is WriteResult.Queued -> true.also { landed = true }
                                is WriteResult.Rejected -> { writeError = result.localizedReason(textContext); false }
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (error: Throwable) {
                            writeError = error.message ?: textContext.getString(R.string.host_write_error)
                            false
                        } finally {
                            savePillLane.saveFinished(success = landed)
                        }
                    },
                    occurrenceDate = selectedEventOccurrenceDay?.let(LocalDate::ofEpochDay),
                    onBack = {
                        selectedEventId = null
                        selectedEventOccurrenceDay = null
                        restoreDetailOrigin()
                    },
                    // The editor is an overlay route, so the selected
                    // event stays set and a save lands back on this
                    // detail surface.
                    onPrimaryAction = {
                        selectedEventId = event.id
                        openEditor(event, PocReturnTarget.Detail)
                    },
                )
            }
            PockRoute.TaskDetail -> selectedTask?.let { task ->
                TaskDetail(
                    task = task,
                    planningDate = if (taskDetailOrigin == PocReturnTarget.Range) rangeFirstVisibleEpoch?.let(LocalDate::ofEpochDay) ?: selectedDate else selectedDate,
                    tasks = snapshot.tasks,
                    categories = LocalCalinoPreferences.current.let { prefs ->
                        remember(snapshot.categories, prefs.userCategories, prefs.autoCategoryRules) {
                            (snapshot.categories + prefs.userCategories + prefs.autoCategoryRules.map { it.category })
                                .distinct()
                        }
                    },
                    onBack = {
                        selectedTaskId = null
                        restoreTaskDetailOrigin()
                    },
                    onSave = { input, done ->
                        writeError = null
                        savePillLane.saveStarted(PillWriteKind.Save)
                        var landed = false
                        try {
                            when (val result = repository.updateTask(task.id, input, done)) {
                                is WriteResult.Applied -> {
                                    landed = true
                                    true
                                }
                                is WriteResult.Queued -> {
                                    landed = true
                                    true
                                }
                                is WriteResult.Rejected -> {
                                    writeError = result.localizedReason(textContext)
                                    false
                                }
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (error: Throwable) {
                            writeError = error.message ?: textContext.getString(R.string.host_write_error)
                            false
                        } finally {
                            savePillLane.saveFinished(success = landed)
                        }
                    },
                    onSaved = {
                        selectedTaskId = null
                        restoreTaskDetailOrigin()
                    },
                    onInlineNotesSave = { input, done ->
                        writeError = null
                        savePillLane.saveStarted(PillWriteKind.Save)
                        var landed = false
                        try {
                            when (val result = repository.updateTask(task.id, input, done)) {
                                is WriteResult.Applied -> true.also { landed = true }
                                is WriteResult.Queued -> true.also { landed = true }
                                is WriteResult.Rejected -> { writeError = result.localizedReason(textContext); false }
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (error: Throwable) {
                            writeError = error.message ?: textContext.getString(R.string.host_checklist_write_error)
                            false
                        } finally {
                            savePillLane.saveFinished(success = landed)
                        }
                    },
                    onDelete = { scope ->
                        writeError = null
                        savePillLane.saveStarted(PillWriteKind.Remove)
                        var landed = false
                        try {
                            when (val result = repository.deleteTask(task.id, scope)) {
                                is WriteResult.Applied -> {
                                    landed = true
                                    result.record?.let(::showUndo)
                                    selectedTaskId = null
                                    restoreTaskDetailOrigin()
                                    true
                                }
                                is WriteResult.Queued -> {
                                    landed = true
                                    result.record?.let(::showUndo)
                                    selectedTaskId = null
                                    restoreTaskDetailOrigin()
                                    true
                                }
                                is WriteResult.Rejected -> {
                                    writeError = result.localizedReason(textContext)
                                    false
                                }
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (error: Throwable) {
                            writeError = error.message ?: textContext.getString(R.string.host_task_delete_error)
                            false
                        } finally {
                            savePillLane.saveFinished(success = landed)
                        }
                    },
                    onAddSubtask = {
                        openQuickAdd(QuickAddKind.Task, PocReturnTarget.TaskDetail, morphFromAddPill = true, parentTaskId = task.id, date = task.due)
                    },
                    // Same route, same origin: back still returns to where the
                    // parent was opened from.
                    onOpenSubtask = { child -> openTaskDetail(child, taskDetailOrigin) },
                    onToggleSubtask = { child -> setTaskDone(child, !child.closed) },
                )
            }
            else -> Unit
        }

        if (calendarDayModalVisible) {
            DayModalSurface(
                date = selectedDate,
                events = calendarEvents,
                journals = snapshot.journals,
                onDateChanged = ::selectCalendarDate,
                onDismiss = { showDayModal = false; route = PockRoute.Day },
                onAdd = {
                    // Unmount the day sheet while Quick Add owns the
                    // overlay. The return target restores a fresh sheet,
                    // avoiding a hidden modal left behind the editor.
                    showDayModal = false
                    openQuickAdd(QuickAddKind.Event, PocReturnTarget.DayModal, morphFromAddPill = true)
                },
                onEvent = { event ->
                    selectedEventId = event.id
                    selectedEventOccurrenceDay = selectedDate.toEpochDay()
                    detailOrigin = PocReturnTarget.DayModal
                    showDayModal = false
                    route = PockRoute.Detail
                },
                onJournal = { journal ->
                    journalOpenEntryId = journal.id
                    showDayModal = false
                    route = PockRoute.Journal
                },
            )
        }

        when (route) {
            // Consecutive candidates of the same kind each need their own
            // retained draft, even though the editor route stays mounted.
            PockRoute.QuickAdd -> androidx.compose.runtime.key(aiQueue.size) {
                val editing = editEventId?.let { id -> snapshot.events.firstOrNull { it.id == id } }
                val quickAddDate = quickAddDateEpoch?.let(LocalDate::ofEpochDay) ?: selectedDate
                val quickAddParent = quickAddParentTaskId?.let { id -> snapshot.tasks.firstOrNull { it.id == id } }
                QuickAddSheet(
                    demoMode = !pocViewModel.hasLiveData,
                    state = QuickAddSheetState(
                        visible = true,
                        kind = quickAddKind,
                        date = quickAddDate,
                        morphFromAddPill = quickAddMorphFromAddPill,
                        draft = editing
                            ?.let(::editorDraftFor)
                            ?: aiDraft
                            ?: externalDraft
                            ?: run {
                                val defaults = LocalCalinoPreferences.current
                                blankEditorDraft(
                                    kind = quickAddKind.toParserKind(),
                                    date = quickAddDate,
                                    title = quickAddSeed,
                                    defaultDurationMinutes = defaults.defaultDuration.minutes,
                                    defaultReminderMinutes = defaults.defaultReminder.minutesBefore,
                                    defaultTaskDue = quickAddParentTaskId == null && when (quickAddOrigin) {
                                        PocReturnTarget.Agenda, PocReturnTarget.Year, PocReturnTarget.DayModal -> true
                                        PocReturnTarget.Calendar -> calendarDayInFocus || quickAddDateEpoch != null ||
                                            quickAddStartMinute != null
                                        PocReturnTarget.Range -> defaults.rangeMode.dayCount == 1 ||
                                            quickAddStartMinute != null
                                        else -> false
                                    },
                                ).let { draft ->
                                    // Only a grid slot overrides the time parsed from Search or shared text.
                                    val minute = quickAddStartMinute
                                    draft.copy(
                                        startTime = minute?.let { java.time.LocalTime.MIDNIGHT.plusMinutes(it.toLong()) }
                                            ?: draft.startTime,
                                        parentTaskId = quickAddParentTaskId,
                                        touched = if (minute == null) draft.touched
                                            else draft.touched + calino.malinov.ski.data.model.EditorField.Time,
                                    )
                                }.let { draft ->
                                    // A subtask starts in its parent's list, categories and colour.
                                    quickAddParent?.let {
                                        draft.copy(calendarId = it.calendarId, categories = listOfNotNull(it.category), color = it.color)
                                    } ?: draft
                                }
                            },
                    ),
                    // Connected or not, an editor with nothing to file a new event
                    // in says so instead of saving into a calendar that is gone.
                    calendarsRequired = true,
                    calendars = remember(snapshot.calendars, editEventId) {
                        val editing = snapshot.events.firstOrNull { it.id == editEventId }
                        if (editing == null) snapshot.calendars
                        else if (AndroidCalendarId.isImported(editing.calendarId)) {
                            snapshot.calendars.filter { it.id == editing.calendarId }
                        } else {
                            snapshot.calendars.filterNot { AndroidCalendarId.isImported(it.id) }
                        }
                    },
                    // Every category a rule can add is offered up front, so a
                    // match as the title is typed selects a chip that is already
                    // there instead of making one appear.
                    categories = LocalCalinoPreferences.current.let { prefs ->
                        remember(snapshot.categories, prefs.userCategories, prefs.autoCategoryRules) {
                            (snapshot.categories + prefs.userCategories + prefs.autoCategoryRules.map { it.category })
                                .distinct()
                        }
                    },
                    relatedCandidates = remember(snapshot.tasks) {
                        snapshot.tasks.filterNot { it.closed }.map { it.id to it.title }
                    },
                    onPhoto = if (quickAddKind == QuickAddKind.Event && aiSettingsStore.load().hasApiKey) ::requestPhotoImport else null,
                    // Opening the full editor replaces the compact event
                    // preview. Cancelling it closes that whole modal stack;
                    // successful saves still use dismissQuickAdd() below to
                    // return to the refreshed event preview.
                    onDismiss = { dismissQuickAdd(closeDetailStack = true) },
                    // The editor owns every field now, so the host only
                    // decides between creating and updating a record.
                    // Where this editor is going back to, decided as Save is
                    // pressed rather than once the record is written: the pill
                    // starts morphing back immediately, and it morphs into the
                    // add pill of the screen it will land on.
                    onSaveStarted = { draft ->
                        savePillLane.saveStarted(PillWriteKind.Save)
                        if (draft.kind == PocQuickAddKind.Journal) {
                            journalReviewVisible = false
                            quickAddOrigin = PocReturnTarget.Journal
                        }
                    },
                    onSave = { draft ->
                        val scopedDraft = if (repository is FixtureRepository &&
                            draft.kind == PocQuickAddKind.Event && draft.editingId != null &&
                            draft.recurrenceScope == RecurrenceEditScope.This
                        ) {
                            val occurrence = selectedEventOccurrenceDay?.let(LocalDate::ofEpochDay)
                            val anchor = editing?.placementDate()
                            if (occurrence != null && anchor != null) draft.copy(
                                date = if (draft.date == anchor) occurrence else draft.date,
                                recurrenceDate = occurrence,
                            ) else draft
                        } else draft
                        performWrite(
                            operation = { saveEditorDraft(repository, scopedDraft) },
                            indicate = PillWriteKind.Save,
                            indicatorAlreadyStarted = true,
                        )
                    },
                    onSaved = { draft ->
                        selectedDate = draft.date
                        if (aiQueue.isNotEmpty()) {
                            val next = aiQueue.first()
                            aiQueue = aiQueue.drop(1)
                            aiDraft = aiDraftFor(next, selectedDate)
                            quickAddKind = if (next.kind == "task") QuickAddKind.Task else QuickAddKind.Event
                        } else {
                            aiDraft = null
                            dismissQuickAdd()
                        }
                    },
                )
            }
            else -> Unit
        }

        val pillLane = LocalCalinoPillLane.current
        val pillHeight = pillLane.addPillBounds?.let { with(toastLaneDensity) { it.height.toDp() } }
            ?.coerceAtLeast(CalinoSpacing.ActionPillHeight) ?: CalinoSpacing.ActionPillHeight
        val pillBottom = 20.dp + pillLane.bottomLift
        // Keep feedback in one compact lane above the add pill. The old
        // full-width banners made ordinary list content feel blocked, and the
        // error variant had no automatic expiry.
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .imePadding()
                // The calendar keeps its detailed month endpoint above this
                // lane: the zoom handle travels to the bottom of the surface,
                // and a toast sitting on top of it made the wrap back a level
                // impossible to tap. Published rather than assumed, so the
                // handle moves up exactly as far as the lane actually is.
                .onGloballyPositioned { coordinates ->
                    val measured = with(toastLaneDensity) { coordinates.size.height.toDp() }
                    toastLaneHeight = (measured - CalinoSpacing.PillClearance).coerceAtLeast(0.dp)
                }
                .navigationBarsPadding()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = pillBottom + pillHeight + 10.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedVisibility(
                visible = !pocViewModel.hasLiveData && !sampleNoticeDismissed && writeError == null &&
                    !calino.malinov.ski.state.sampleChoicePending(preferences.sampleChoice, pocViewModel.hasLiveData, SampleClock.frozen) &&
                    route == currentRootRoute && !showDayModal && !journalReviewVisible &&
                    currentRootRoute in listOf(PockRoute.Day, PockRoute.Year, PockRoute.Range, PockRoute.Agenda),
                enter = slideInVertically(CalinoMotion.expressiveSpatial(), initialOffsetY = { it / 2 }) +
                    fadeIn(tween(CalinoMotion.ContentEnterMillis)),
                exit = slideOutVertically(tween(CalinoMotion.ContentExitMillis), targetOffsetY = { it / 2 }) +
                    fadeOut(tween(CalinoMotion.ContentExitMillis)),
            ) {
                CalinoToast(
                    message = textContext.getString(R.string.host_sample_notice),
                    icon = CalinoIcon.Calendar,
                    actionLabel = textContext.getString(R.string.host_add_calendar),
                    onAction = {
                        accountsOrigin = when (currentRootRoute) {
                            PockRoute.Year -> PocReturnTarget.Year
                            PockRoute.Range -> PocReturnTarget.Range
                            PockRoute.Agenda -> PocReturnTarget.Agenda
                            else -> PocReturnTarget.Calendar
                        }
                        accountsAutoAdd = true
                        accountsFocusId = null
                        accountsFocusSyncIssues = false
                        route = PockRoute.Accounts
                    },
                    onDismiss = { sampleNoticeDismissed = true },
                    dismissDescription = textContext.getString(R.string.host_sample_dismiss),
                )
            }
            // A saved change that could not sync is raised once, wherever the
            // person is in the calendar, rather than waiting to be found under
            // Calendars. It yields to an immediate write error.
            val unannouncedIssues = writeHealth.attentionIds - acknowledgedSyncIssues.toSet()
            val syncAlertVisible = unannouncedIssues.isNotEmpty() && writeError == null &&
                route == currentRootRoute && !showDayModal && currentRootRoute != PockRoute.Accounts
            androidx.compose.animation.AnimatedVisibility(
                visible = syncAlertVisible,
                enter = slideInVertically(CalinoMotion.expressiveSpatial(), initialOffsetY = { it / 2 }) +
                    fadeIn(tween(CalinoMotion.ContentEnterMillis)),
                exit = slideOutVertically(tween(CalinoMotion.ContentExitMillis), targetOffsetY = { it / 2 }) +
                    fadeOut(tween(CalinoMotion.ContentExitMillis)),
            ) {
                // Keep the last text through the exit animation.
                val shown = remember { mutableStateOf("") }
                if (syncAlertVisible) {
                    shown.value = if (writeHealth.needsAttention == 1) {
                        writeHealth.firstAttentionTitle?.let { textContext.getString(R.string.host_sync_item, it) } ?: textContext.getString(R.string.host_sync_change)
                    } else {
                        textContext.getString(R.string.host_sync_changes, writeHealth.needsAttention)
                    }
                }
                CalinoToast(
                    message = shown.value,
                    icon = CalinoIcon.Bell,
                    accent = CalinoColors.Rose,
                    actionLabel = textContext.getString(R.string.host_review),
                    actionDescription = textContext.getString(R.string.host_review_sync),
                    onAction = {
                        acknowledgedSyncIssues = writeHealth.attentionIds.toList()
                        openSyncDetail()
                    },
                    onDismiss = { acknowledgedSyncIssues = writeHealth.attentionIds.toList() },
                    dismissDescription = textContext.getString(R.string.host_dismiss_sync),
                )
            }
            androidx.compose.animation.AnimatedVisibility(
                visible = writeError != null,
                enter = slideInVertically(tween(200), initialOffsetY = { it / 2 }) + fadeIn(tween(170)),
                exit = slideOutVertically(tween(170), targetOffsetY = { it / 2 }) + fadeOut(tween(130)),
            ) {
                writeError?.let { message ->
                    CalinoToast(
                        message = message,
                        icon = CalinoIcon.Bell,
                        accent = CalinoColors.Rose,
                        actionLabel = textContext.getString(R.string.host_dismiss),
                        onAction = { writeError = null },
                    )
                }
            }
        }

        // The add affordance floats over the surfaces instead of taking
        // layout space; every scrollable root reserves PillClearance for it.
        // Keep the root glass source in the lane before any modal exists. A
        // modal can then draw its first collapsed frame from the same source;
        // its own recorded card backdrop replaces this on the next effect.
        androidx.compose.runtime.SideEffect {
            pillLane.setRootBackdrop(surfaceLayer, surfaceOrigin)
        }
        // The silent handback lasts only until this pill is back on screen.
        LaunchedEffect(pillLane.handingBack) {
            if (pillLane.handingBack) {
                withFrameNanos {}
                withFrameNanos {}
                pillLane.handingBack = false
            }
        }
        val pillVisible = when (rootRoute) {
            PockRoute.Day -> route == PockRoute.Day && !showDayModal && !journalReviewVisible && editEventId == null
            PockRoute.Year -> route == PockRoute.Year
            PockRoute.Range -> route == PockRoute.Range
            PockRoute.Agenda -> route == PockRoute.Agenda
            PockRoute.Tasks -> route == PockRoute.Tasks
            PockRoute.Journal -> route == PockRoute.Journal && !journalEditorVisible
            PockRoute.Contacts -> route == PockRoute.Contacts && selectedContactId == null
            else -> false
        }
        // A predictive-back gesture fades the pill continuously with the
        // outgoing surface instead of toggling `pillVisible`: the origin and
        // destination routes are both pill-eligible almost every time this
        // gesture runs, so a boolean gate never actually changes value across
        // the gesture -- it only flips once, right as the gesture completes,
        // which made `AnimatedVisibility` replay a full slide/fade entrance
        // at the exact moment everything else had already settled. Deriving
        // the alpha straight from `rootBackProgress` keeps it locked to the
        // same frame-by-frame value the content behind it already fades on.
        val predictiveBackPillAlpha = 1f - (rootBackProgress / PredictiveBackFadeThreshold).coerceIn(0f, 1f)
        // A modal's pill takes this lane over and morphs out of this pill's
        // shape, so the handoff in both directions has to be silent: sliding
        // this one away under the modal's, or back in under its returning
        // shape, would show two pills where the whole point is one.
        // The claim decides how this pill leaves and returns, never whether:
        // `pillVisible` is already false for every surface that hosts a lane
        // pill, and it flips in the same composition as the route, while the
        // claim is released a frame later, at disposal. Gating visibility on
        // the claim as well left one frame with no pill in the lane at all,
        // which is the blink at the end of the morph.
        // What the root pill says, published whether or not it is on screen:
        // a modal pill morphs back into this exact label, and it can change
        // (the selected day moves) while a modal holds the lane.
        // A 3- or 7-day range shows no selected day, so naming one here would
        // name a day the person never picked. The pill stays generic and the
        // editor it opens anchors on the first day on screen.
        // The fully expanded month is the same story: the grid fills the
        // surface, no day is picked out of it, and only the tablet split --
        // which keeps a day pane beside the grid -- still has a day to name.
        val rangeSpansDays = rootRoute == PockRoute.Range && preferences.rangeMode.dayCount > 1
        val monthNamesNoDay = rootRoute == PockRoute.Day && !calendarDayInFocus
        val addPillLabel = when {
            rootRoute == PockRoute.Tasks -> textContext.getString(R.string.host_new_task)
            rootRoute == PockRoute.Journal -> textContext.getString(R.string.host_new_entry)
            rootRoute == PockRoute.Contacts -> textContext.getString(R.string.host_new_contact)
            rangeSpansDays || monthNamesNoDay -> textContext.getString(R.string.host_new_event)
            else -> textContext.getString(R.string.host_add_on, selectedDate.format(DateLabel))
        }
        val addPillLeadingIcon = if (preferences.menuPill && !preferences.pillDocked) pockRouteIcon(rootRoute) else null
        // Views the person moved to the sidebar only are left out here, and
        // so out of the pill's swipe and dock too. Month always stays.
        val menuPillRoutes = listOfNotNull(
            PockRoute.Day,
            PockRoute.Year,
            PockRoute.Range,
            PockRoute.Agenda,
            PockRoute.Tasks,
            PockRoute.Journal.takeIf { preferences.journalEnabled },
            PockRoute.Contacts.takeIf { preferences.contactsEnabled },
        ).filter { it == PockRoute.Day || pockRouteKey(it) !in preferences.pillHiddenViews }
        // The calendar views, then the rest: the menu divides the two.
        val pillRouteLabels = menuPillRoutes.map { pockRouteLabel(it) }
        val pillRouteItems = menuPillRoutes.map {
            PillRoute(
                pockRouteLabel(it),
                pockRouteIcon(it),
                current = it == rootRoute,
                section = if (it == PockRoute.Day || it == PockRoute.Year || it == PockRoute.Range || it == PockRoute.Agenda) 0 else 1,
            )
        }
        val addPillDock = if (pillBaseMode == AddPillMode.Dock) pillRouteItems else null
        androidx.compose.runtime.SideEffect {
            pillLane.addPillLabel = addPillLabel
            pillLane.addPillLeadingIcon = addPillLeadingIcon
            pillLane.addPillDock = addPillDock
        }
        val laneHandoff = pillLane.claimedByModal || pillLane.handingBack
        // Anything that hides the pill or takes its lane puts the menu away.
        val pillMenuShown = pillVisible && !sidebarVisible && !searchVisible && !pillLane.claimedByModal
        LaunchedEffect(pillMenuShown, pillBaseMode) {
            if (!pillMenuShown || pillMode == AddPillMode.Rest || pillMode == AddPillMode.Dock) pillMode = pillBaseMode
        }
        // Only the transient shapes over the resting one take the screen's
        // taps; a docked pill leaves everything else usable.
        if (pillMode != pillBaseMode) {
            // Clear, not a dim: a tap anywhere else only closes the menu,
            // and is not also delivered to whatever it landed on.
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false).consume()
                            pillMode = AddPillMode.Rest
                        }
                    },
            )
        }
        // On a phone search grows out of the pill and shrinks back into it,
        // so the pill hands over in place rather than sliding off first.
        val searchMorphsFromPill = pillLane.addPillBounds != null && compactWindow
        val pillHandoff = laneHandoff || (searchMorphsFromPill && searchVisible)
        // Whatever hid the pill last decides how it returns: out of search it
        // is already there as the shrunken capsule, out of the sidebar it slides.
        var pillHiddenBySearch by remember { mutableStateOf(false) }
        SideEffect {
            if (searchVisible) pillHiddenBySearch = true else if (sidebarVisible) pillHiddenBySearch = false
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = pillVisible && !sidebarVisible && !searchVisible,
            enter = if (laneHandoff || (searchMorphsFromPill && pillHiddenBySearch)) EnterTransition.None else slideInVertically(tween(240), initialOffsetY = { it }) + fadeIn(tween(180)),
            exit = if (pillHandoff) ExitTransition.None else slideOutVertically(tween(200), targetOffsetY = { it }) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(bottom = pillBottom)
                .graphicsLayer { alpha = predictiveBackPillAlpha },
            label = "add pill visibility",
        ) {
            // In the large landscape split the pill rides in the right-side
            // lane. Keep that lane even when the day pane is collapsed, so
            // toggling the pane does not recenter the pill.
            val pillLaneWidth by animateDpAsState(
                targetValue = if (splitMonthLayoutVisible || tabletLandscape) EndLaneWidthDp.dp else 0.dp,
                animationSpec = tween(CalinoMotion.SurfaceFadeMillis),
                label = "add pill lane",
            )
            // The pill also carries the three main views: a horizontal
            // drag steps through them in the same order the sidebar lists.
            val pillRoutes = menuPillRoutes
            val pillIndex = pillRoutes.indexOf(rootRoute)
            Box(
                if (pillLaneWidth > 0.dp) Modifier.width(pillLaneWidth)
                // A gutter, so on a cover-screen width the pill never meets the
                // edges; the same 16dp a modal pill keeps (RootAnchoredPill).
                else Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
            AddPill(
                // AnimatedVisibility can retain its outgoing content for one
                // draw after a modal has claimed the lane. The modal pill is
                // already drawing at the same coordinates on that frame, so
                // stacking the two translucent surfaces doubles both the
                // shadow and the glass fill. Keep the root pill measured for
                // its handoff anchor, but let only the lane owner paint.
                modifier = Modifier.graphicsLayer { alpha = if (pillLane.claimedByModal) 0f else 1f },
                backdrop = surfaceLayer,
                backdropOrigin = { surfaceOrigin },
                canSwipe = { direction -> pillIndex >= 0 && (pillIndex + direction) in pillRoutes.indices },
                destinationLabel = { direction ->
                    pillRouteLabels.getOrNull(pillIndex + direction)
                },
                onSwipe = { direction ->
                    pillRoutes.getOrNull(pillIndex + direction)?.let(::navigateRoot)
                },
                onSearch = {
                    searchOriginRoute = rootRoute
                    searchVisible = true
                },
                routes = if (preferences.menuPill) pillRouteItems else emptyList(),
                mode = pillMode,
                onOpenSidebar = { sidebarVisible = true },
                // Entering the dock saves it; holding it again un-saves it.
                // Every other close returns to whichever shape is saved.
                onModeChange = { next ->
                    when {
                        next == AddPillMode.Dock -> preferences.setPillDocked(true)
                        next == AddPillMode.Rest && pillMode == AddPillMode.Dock -> preferences.setPillDocked(false)
                    }
                    pillMode = when {
                        next == AddPillMode.Rest && pillMode != AddPillMode.Dock -> pillBaseMode
                        else -> next
                    }
                },
                onNavigate = { index -> pillRoutes.getOrNull(index)?.let(::navigateRoot) },
                onCreate = { kind ->
                    val origin = when (rootRoute) {
                        PockRoute.Tasks -> PocReturnTarget.Tasks
                        PockRoute.Year -> PocReturnTarget.Year
                        PockRoute.Range -> PocReturnTarget.Range
                        PockRoute.Agenda -> PocReturnTarget.Agenda
                        PockRoute.Journal -> PocReturnTarget.Journal
                        PockRoute.Contacts -> PocReturnTarget.Contacts
                        else -> PocReturnTarget.Calendar
                    }
                    when (kind) {
                        AddPillCreate.Event -> openQuickAdd(QuickAddKind.Event, origin, morphFromAddPill = true)
                        AddPillCreate.Task -> openQuickAdd(QuickAddKind.Task, origin, morphFromAddPill = true)
                        // The journal screen has its own entry editor; elsewhere
                        // the quick-add sheet's journal kind is the way in.
                        AddPillCreate.Journal -> if (rootRoute == PockRoute.Journal) {
                            journalEntryRequest += 1
                        } else {
                            openQuickAdd(QuickAddKind.Journal, origin, morphFromAddPill = true)
                        }
                    }
                },
                label = addPillLabel,
                labelSlideDirection = if (rootRoute == PockRoute.Agenda) agendaPillLabelDirection else 0,
                // A swipe names both of the days it is between and lets the
                // pill carry them across the gesture, rather than renaming
                // itself once everything has settled.
                swipeLabels = when {
                    rangeSpansDays || monthNamesNoDay -> null
                    rootRoute == PockRoute.Agenda -> agendaSwipeLabelDays
                    rootRoute == PockRoute.Day || rootRoute == PockRoute.Range -> swipeLabelDays
                    else -> null
                }?.let { textContext.getString(R.string.host_add_on, it.from.format(DateLabel)) to textContext.getString(R.string.host_add_on, it.to.format(DateLabel)) },
                swipeTravel = {
                    if (rootRoute == PockRoute.Agenda) agendaSwipeLabelTravel() else swipeLabelTravel()
                },
                confirmationActive = pendingEventDelete != null || pendingTaskDelete != null,
                onConfirmationExpired = {
                    pendingEventDelete = null
                    pendingTaskDelete = null
                },
                onConfirmed = {
                    val event = pendingEventDelete
                    val task = pendingTaskDelete
                    pendingEventDelete = null
                    pendingTaskDelete = null
                    when {
                        event != null -> launchWrite(
                            {
                                repository.deleteEvent(
                                    event.id,
                                    defaultEventDeleteScope(event),
                                    event.placementDate(),
                                )
                            },
                            indicate = PillWriteKind.Remove,
                        ) { it?.let(::showUndo) }
                        task != null -> launchWrite(
                            { repository.deleteTask(task.id, task.recurrenceScope) },
                            indicate = PillWriteKind.Remove,
                        ) { it?.let(::showUndo) }
                    }
                },
                onClick = {
                    when (rootRoute) {
                        PockRoute.Tasks -> openQuickAdd(QuickAddKind.Task, PocReturnTarget.Tasks, morphFromAddPill = true)
                        PockRoute.Journal -> journalEntryRequest += 1
                        PockRoute.Contacts -> contactRequest += 1
                        PockRoute.Year -> openQuickAdd(QuickAddKind.Event, PocReturnTarget.Year, morphFromAddPill = true)
                        PockRoute.Range -> openQuickAdd(
                            QuickAddKind.Event,
                            PocReturnTarget.Range,
                            morphFromAddPill = true,
                            date = if (rangeSpansDays) {
                                rangeFirstVisibleEpoch?.let(LocalDate::ofEpochDay)
                            } else {
                                null
                            },
                        )
                        // The agenda used to fall through to the calendar's
                        // origin, so finishing an event there put the person
                        // in the month view they never asked for. Every root
                        // that can add names itself.
                        PockRoute.Agenda -> openQuickAdd(QuickAddKind.Event, PocReturnTarget.Agenda, morphFromAddPill = true)
                        else -> openQuickAdd(QuickAddKind.Event, PocReturnTarget.Calendar, morphFromAddPill = true)
                    }
                },
            )
            }
        }

        // Range is clipped inside the root transition. Its matching system-bar
        // veil belongs here, alongside the other shell-level transient hosts.
        calino.malinov.ski.ui.range.WeekTaskStatusBarScrim(
            visible = rangeWeekPopoverVisible && route == PockRoute.Range,
        )
        NavSidebar(
            visible = sidebarVisible,
            selectedRoute = rootRoute,
            onRoute = { next -> navigateRoot(next) },
            onDismiss = { sidebarVisible = false },
            snapshot = snapshot,
            accounts = calDavAccounts,
            selectedDate = selectedDate,
            onDateChanged = ::selectCalendarDate,
            onToggleCalendar = { accountId, calendarId, visible ->
                if (calendarId == BirthdayCalendarId) {
                    pocViewModel.setBirthdays(birthdaySettings.copy(visible = visible))
                } else if (accountId == WebcalSubscription.AccountId) {
                    pocViewModel.webcalStore.findByCalendarId(calendarId)?.let {
                        pocViewModel.onWebcalVisibilityChanged(it.id, visible)
                    }
                } else {
                    pocViewModel.onCalendarVisibilityChanged(accountId, calendarId, visible)
                }
            },
            onToggleCalendarTasks = { accountId, calendarId, show ->
                if (accountId != WebcalSubscription.AccountId) {
                    pocViewModel.onCalendarTasksChanged(accountId, calendarId, show)
                }
            },
            fixtureHiddenCalendarIds = fixtureHiddenCalendarIds,
            fixtureHiddenTaskCalendarIds = fixtureHiddenTaskCalendarIds,
            onSetCalendarsVisible = { changes ->
                changes.firstOrNull { it.calendarId == BirthdayCalendarId }?.let {
                    pocViewModel.setBirthdays(birthdaySettings.copy(visible = it.visible))
                }
                changes.filter { it.accountId == null }.forEach { change ->
                    preferences.setSampleCalendarHidden(change.calendarId, !change.visible)
                }
                changes.filter { it.accountId == WebcalSubscription.AccountId }.forEach { change ->
                    pocViewModel.webcalStore.findByCalendarId(change.calendarId)?.let {
                        pocViewModel.onWebcalVisibilityChanged(it.id, change.visible)
                    }
                }
                pocViewModel.onCalendarsVisibilityChanged(
                    changes
                        .filter { it.accountId != null && it.accountId != WebcalSubscription.AccountId && it.calendarId != BirthdayCalendarId }
                        .groupBy({ it.accountId!! }, { it.calendarId to it.visible })
                        .mapValues { (_, pairs) -> pairs.toMap() },
                )
            },
            onToggleFixtureCalendar = { calendarId, visible ->
                preferences.setSampleCalendarHidden(calendarId, !visible)
            },
            onToggleFixtureCalendarTasks = { calendarId, visible ->
                preferences.setSampleTaskCalendarHidden(calendarId, !visible)
            },
            onRenameCalendar = { accountId, calendarId, name ->
                if (accountId == WebcalSubscription.AccountId ||
                    WebcalSubscription.isWebcalCalendarId(calendarId)
                ) {
                    pocViewModel.onWebcalRenamedByCalendarId(calendarId, name)
                } else {
                    pocViewModel.onCalendarRenamed(accountId, calendarId, name)
                }
            },
            onColorCalendar = { accountId, calendarId, color ->
                if (accountId == WebcalSubscription.AccountId) {
                    pocViewModel.webcalStore.findByCalendarId(calendarId)?.let {
                        pocViewModel.onWebcalColorChanged(it.id, color)
                    }
                } else {
                    pocViewModel.onCalendarColorChanged(accountId, calendarId, color)
                }
            },
            onSyncAll = { pocViewModel.refresh() },
            onSyncCalendar = { accountId, calendarId ->
                if (accountId == WebcalSubscription.AccountId) {
                    pocViewModel.webcalStore.findByCalendarId(calendarId)?.let {
                        pocViewModel.syncWebcal(it.id)
                    }
                } else {
                    pocViewModel.refresh()
                }
            },
            onTaskClick = { task ->
                sidebarVisible = false
                openTaskDetail(task, PocReturnTarget.Tasks)
            },
            onTaskComplete = { task, done -> setTaskDone(task, done, undoable = false) },
            onTaskAction = { action, task ->
                if (action == TaskMenuAction.Edit || action == TaskMenuAction.AddSubtask || action == TaskMenuAction.Delete) {
                    sidebarVisible = false
                }
                handleTaskAction(action, task)
            },
            updateAvailable = appUpdateState.available != null,
            onUpdateClick = {
                sidebarVisible = false
                pocViewModel.showAppUpdate()
            },
        )
    }
    }

    TaskDeleteSheet(
        task = taskDeleteSheetTarget,
        onDismiss = { taskDeleteSheetTarget = null },
        onDelete = { target, scope ->
            taskDeleteSheetTarget = null
            launchWrite({ repository.deleteTask(target.id, scope) }, indicate = PillWriteKind.Remove) { it?.let(::showUndo) }
        },
    )

    // The optional first-run tour. It is offered once, in the pill lane, when
    // the calendar is quiet: on the calendar itself, nothing open over it, and
    // the first read finished so the offer does not land on an empty grid.
    // Answering it is the swipe away (decline) or Start. Nothing the tour does
    // writes data: the editor a step opens is closed without saving.
    val tourLane = LocalCalinoPillLane.current
    // The offer belongs to the calendar, because that is the surface every
    // gesture it teaches lives on. "Quiet" is about the page, not the lane: the
    // lane check happens once, when the offer is about to be shown, because
    // showing it makes the lane busy by definition.
    // How long the question may hold the pill lane. Long enough to read and
    // answer, short enough that an ignored question stops hiding the add pill.
    val TourOfferLingerMillis = 12_000L
    val tourOnCalendar = route == PockRoute.Day &&
        !showDayModal && !sidebarVisible && !searchVisible && !journalReviewVisible
    var tourOffer by remember { mutableStateOf<calino.malinov.ski.ui.components.PillUndoState?>(null) }
    // The first-run sample-events question goes first: the tour is offered only
    // once it has been answered, so two questions never stack.
    val sampleQuestionPending = calino.malinov.ski.state.sampleChoicePending(
        choice = preferences.sampleChoice,
        hasLiveData = pocViewModel.hasLiveData,
        frozenForTests = SampleClock.frozen,
    )
    LaunchedEffect(tourOnCalendar, preferences.tourState, sampleQuestionPending) {
        if (!tourOnCalendar || sampleQuestionPending ||
            preferences.tourState != calino.malinov.ski.state.CalinoTourState.NotOffered
        ) {
            return@LaunchedEffect
        }
        delay(1800)
        // A standing undo offer is newer news than a question, and a write in
        // flight owns the label; ask again later rather than over the top of it.
        if (tour.running || tourLane.undo != null ||
            snapshot.sync is calino.malinov.ski.data.repository.SyncState.Loading
        ) {
            return@LaunchedEffect
        }
        preferences.setTourState(calino.malinov.ski.state.CalinoTourState.Offered)
        val shown = tourLane.showOffer(
            message = textContext.getString(R.string.tour_offer_message),
            actionLabel = textContext.getString(R.string.tour_offer_action),
            icon = CalinoIcon.Calendar,
            onAccept = {
                tourOffer = null
                tour.start(calino.malinov.ski.state.tourSteps(preferences.menuPill, preferences.journalEnabled, preferences.contactsEnabled))
            },
            onDecline = {
                tourOffer = null
                preferences.setTourState(calino.malinov.ski.state.CalinoTourState.Declined)
            },
        )
        tourOffer = shown
    }
    // A question that stands in the lane forever hides the add pill's label
    // behind it, so it lets go of the lane by itself. It is still recorded as
    // offered (asked once), and Settings can replay the tour. Its own effect,
    // not the tail of the one above: writing the state above restarts that one
    // and would cancel the wait with it.
    LaunchedEffect(tourOffer) {
        val standing = tourOffer ?: return@LaunchedEffect
        delay(TourOfferLingerMillis)
        if (tourOffer === standing) {
            tourLane.withdraw(standing)
            tourOffer = null
        }
    }
    // Leaving the page takes the question with us rather than parking it in the
    // lane of whatever page the person moved to, where it would hide that page's
    // own label ("New task" on Tasks, "Add on ..." on Agenda) until answered. It
    // is still written as offered, so it is not asked a second time; Settings can
    // replay it.
    LaunchedEffect(tourOnCalendar, tourOffer) {
        if (tourOnCalendar) return@LaunchedEffect
        tourOffer?.let { offer ->
            tourLane.withdraw(offer)
            tourOffer = null
        }
    }
    LaunchedEffect(preferences.menuPill, preferences.journalEnabled, preferences.contactsEnabled) {
        tour.refreshSteps(calino.malinov.ski.state.tourSteps(preferences.menuPill, preferences.journalEnabled, preferences.contactsEnabled))
    }
    // "Replay tour" in Settings: back to the calendar, then the cards again.
    LaunchedEffect(tour.replayRequests) {
        if (tour.replayRequests == 0) return@LaunchedEffect
        navigateRoot(PockRoute.Day)
        delay(600)
        tour.start(calino.malinov.ski.state.tourSteps(preferences.menuPill, preferences.journalEnabled, preferences.contactsEnabled))
    }
    // The Clock step needs an editor that already has a time to slide: the Hold
    // step's draft has none, so this one is opened with a start. It is closed,
    // unsaved, when the step is left.
    LaunchedEffect(tour.step) {
        if (tour.step == calino.malinov.ski.state.TourStep.Clock && route != PockRoute.QuickAdd) {
            delay(450)
            openQuickAdd(QuickAddKind.Event, PocReturnTarget.Calendar, morphFromAddPill = true, startMinute = 10 * 60)
        }
    }
    // The pill's shape when the hold card began, so the tour hands it back as found.
    var tourPillDocked by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(tour.step) {
        if (tour.step == calino.malinov.ski.state.TourStep.PillHold) tourPillDocked = preferences.pillDocked
    }
    fun leaveTourStep() {
        when (tour.step) {
            // The Hold step opens the editor; leaving it drops that draft.
            calino.malinov.ski.state.TourStep.Hold, calino.malinov.ski.state.TourStep.Clock -> if (route == PockRoute.QuickAdd) dismissQuickAdd()
            // The swipe step leaves the menu open, or lands on whichever view the finger released over.
            calino.malinov.ski.state.TourStep.PillSwipe -> {
                pillMode = pillBaseMode
                if (route != PockRoute.Day) navigateRoot(PockRoute.Day)
            }
            calino.malinov.ski.state.TourStep.PillHold -> {
                tourPillDocked?.let { if (it != preferences.pillDocked) preferences.setPillDocked(it) }
                tourPillDocked = null
                pillMode = if (preferences.menuPill && preferences.pillDocked) AddPillMode.Dock else AddPillMode.Rest
            }
            else -> Unit
        }
    }
    calino.malinov.ski.ui.tour.CalinoTourHost(
        tour = tour,
        onNext = {
            leaveTourStep()
            if (!tour.advance()) preferences.setTourState(calino.malinov.ski.state.CalinoTourState.Completed)
        },
        onSkip = {
            leaveTourStep()
            tour.stop()
            preferences.setTourState(calino.malinov.ski.state.CalinoTourState.Declined)
        },
    )
    calino.malinov.ski.ui.tour.SampleCalendarQuestion(
        visible = sampleQuestionPending,
        onShowSamples = { preferences.setSampleChoice(calino.malinov.ski.state.SampleCalendarChoice.Show) },
        onStartEmpty = {
            preferences.setSampleChoice(calino.malinov.ski.state.SampleCalendarChoice.Skip)
            CalinoContainer.get(textContext.applicationContext).fixtureRepository.setSamplesShown(false)
        },
    )

    EventDeleteDialog(
        event = eventDeleteDialogTarget,
        onDismiss = { eventDeleteDialogTarget = null },
        onDelete = { target, scope ->
            eventDeleteDialogTarget = null
            launchWrite(
                { repository.deleteEvent(target.id, scope, target.placementDate()) },
                indicate = PillWriteKind.Remove,
            ) { it?.let(::showUndo) }
        },
    )

    val searchRoutes = listOf(
        PockRoute.Day,
        PockRoute.Year,
        PockRoute.Range,
        PockRoute.Agenda,
        PockRoute.Tasks,
        PockRoute.Journal,
        PockRoute.Contacts,
        PockRoute.Settings,
    )
    // What the search sheet can do, beside what it can find: the same set the
    // web's command palette carries, named the way each surface is named in the
    // sidebar so a typed word lands somewhere the person recognises.
    val searchCommands = buildList {
        add(CalinoSearchCommand("command:new-event", textContext.getString(R.string.host_new_event), pockRouteIcon(PockRoute.Day)))
        add(CalinoSearchCommand("command:new-task", textContext.getString(R.string.ed_new_task), pockRouteIcon(PockRoute.Tasks)))
        add(CalinoSearchCommand("command:sync", textContext.getString(R.string.set_sync_now), calino.malinov.ski.ui.components.CalinoIcons.Refresh))
        searchRoutes
            .filter { it != PockRoute.Journal && it != PockRoute.Contacts }
            .forEach { route ->
                add(
                    CalinoSearchCommand(
                        "route:${pockRouteKey(route)}",
                        textContext.getString(R.string.cal_search_go_to, pockRouteLabel(route)),
                        // The glyph the sidebar gives that surface, so the sheet
                        // and the sidebar name the same place the same way.
                        icon = pockRouteIcon(route),
                    ),
                )
            }
        if (preferences.journalEnabled) {
            add(
                CalinoSearchCommand(
                    "route:${pockRouteKey(PockRoute.Journal)}",
                    textContext.getString(R.string.cal_search_go_to, pockRouteLabel(PockRoute.Journal)),
                    pockRouteIcon(PockRoute.Journal),
                ),
            )
        }
        if (preferences.contactsEnabled) {
            add(
                CalinoSearchCommand(
                    "route:${pockRouteKey(PockRoute.Contacts)}",
                    textContext.getString(R.string.cal_search_go_to, pockRouteLabel(PockRoute.Contacts)),
                    pockRouteIcon(PockRoute.Contacts),
                ),
            )
        }
    }

    if (searchVisible) {
        CalinoSearchSheet(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            snapshot = snapshot,
            baseDate = selectedDate,
            journalsEnabled = preferences.journalEnabled,
            searchRecords = pocViewModel::searchRecordIds,
            onDismiss = { searchVisible = false; searchQuery = "" },
            recentSearches = preferences.recentSearches,
            onRememberSearch = preferences.rememberSearch,
            onClearRecentSearches = preferences.clearRecentSearches,
            commands = searchCommands,
            onCommand = command@{ id ->
                searchVisible = false
                searchQuery = ""
                when {
                    id == "command:new-event" -> openQuickAdd(
                        QuickAddKind.Event,
                        PocReturnTarget.Search,
                        morphFromAddPill = false,
                    )
                    id == "command:new-task" -> openQuickAdd(
                        QuickAddKind.Task,
                        PocReturnTarget.Search,
                        morphFromAddPill = false,
                    )
                    id == "command:sync" -> pocViewModel.refresh()
                    id.startsWith("route:") -> {
                        val key = id.removePrefix("route:")
                        val route = searchRoutes.firstOrNull { pockRouteKey(it) == key }
                        if (route != null) navigateRoot(route)
                    }
                }
            },
            onSelect = selectResult@{ candidate ->
                val result = resolveCurrentSearchResult(
                    snapshot = pocViewModel.activeRepository.snapshot(),
                    result = candidate,
                    journalsEnabled = preferences.journalEnabled,
                    contactsEnabled = preferences.contactsEnabled,
                ) ?: return@selectResult
                searchVisible = false
                when (result) {
                    is CalinoSearchResult.NavigateDate -> {
                        selectedDate = result.date
                        navigateRoot(PockRoute.Day)
                        searchQuery = ""
                    }
                    is CalinoSearchResult.AddEvent -> {
                        // The editor parses the line against the same anchor as its preview.
                        // Using the result date here would advance “tomorrow” twice.
                        openQuickAdd(QuickAddKind.Event, PocReturnTarget.Search, date = result.inputBaseDate)
                        quickAddSeed = result.raw
                    }
                    is CalinoSearchResult.Event -> {
                        selectedEventId = result.event.id
                        selectedEventOccurrenceDay = result.event.placementDate()?.toEpochDay()
                        detailOrigin = PocReturnTarget.Search
                        route = PockRoute.Detail
                    }
                    is CalinoSearchResult.Task -> {
                        selectedTaskId = result.task.id
                        taskDetailOrigin = PocReturnTarget.Search
                        route = PockRoute.TaskDetail
                    }
                    is CalinoSearchResult.Journal -> {
                        journalOpenEntryId = result.journal.id
                        journalSearchReturn = true
                        route = PockRoute.Journal
                    }
                    is CalinoSearchResult.Contact -> {
                        selectedContactId = result.contact.id
                        route = PockRoute.Contacts
                    }
                }
            },
        )
    }

    if (journalReviewVisible) {
        JournalReviewDialog(
            journals = snapshot.journals,
            onDismiss = { journalReviewVisible = false },
        )
    }

    val update = appUpdateState.available
    val updateContext = LocalActivity.current
    Box(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .padding(top = 10.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = update != null && appUpdateState.promptVisible,
            enter = slideInVertically(CalinoMotion.expressiveSpatial(), initialOffsetY = { -it }) +
                fadeIn(tween(CalinoMotion.ContentEnterMillis)),
            exit = slideOutVertically(tween(CalinoMotion.ContentExitMillis), targetOffsetY = { -it }) +
                fadeOut(tween(CalinoMotion.ContentExitMillis)),
        ) {
            update?.let {
                CalinoToast(
                    message = textContext.getString(R.string.host_update_ready, it.version),
                    icon = CalinoIcon.Repeat,
                    actionLabel = textContext.getString(R.string.host_view),
                    actionDescription = textContext.getString(R.string.host_view_update, it.version),
                    onAction = {
                        pocViewModel.dismissAppUpdate()
                        runCatching {
                            updateContext?.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it.releaseUrl)))
                        }
                    },
                    onDismiss = pocViewModel::dismissAppUpdate,
                    dismissDescription = textContext.getString(R.string.host_dismiss_update),
                )
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        SubtaskCompletionPrompt(
            request = pendingSubtaskCompletion,
            onLeaveOpen = {
                pendingSubtaskCompletion = null
                parentCompletionUndo?.let(::showUndo)
                parentCompletionUndo = null
            },
            onMarkDone = { open ->
                val parentChange = parentCompletionUndo
                pendingSubtaskCompletion = null
                parentCompletionUndo = null
                launchWrite({
                    val changes = mutableListOf<UndoableChange>()
                    for (child in open) {
                        when (val result = repository.setTaskDone(child.id, true)) {
                            is WriteResult.Rejected -> return@launchWrite result
                            is WriteResult.Applied -> changes += result.record
                            is WriteResult.Queued -> changes += result.record
                        }
                    }
                    WriteResult.Applied(changes.toList())
                }) { changes ->
                    // One undo reopens the whole family, newest first.
                    val all = (listOfNotNull(parentChange) + changes).asReversed()
                    savePillLane.showUndo(textContext.getString(R.string.host_completed_tasks, all.size)) {
                        launchWrite({
                            for (change in all) {
                                val result = repository.undo(change)
                                if (result is WriteResult.Rejected) return@launchWrite result
                            }
                            WriteResult.Applied(Unit)
                        })
                    }
                }
            },
        )
    }

    importBatch?.let { batch ->
        val writable = eventDestinationCalendars(snapshot.calendars, null, fixtureHiddenCalendarIds)
        AlertDialog(
            onDismissRequest = { importBatch = null },
            title = { Text(textContext.resources.getQuantityString(R.plurals.host_import_events, batch.events.size, batch.events.size)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (batch.unsupportedComponents > 0) Text(textContext.getString(R.string.host_import_unsupported, batch.unsupportedComponents))
                    if (batch.duplicateUids.isNotEmpty()) Text(textContext.getString(R.string.host_import_duplicates, batch.duplicateUids.size))
                    Text(textContext.getString(R.string.host_choose_calendar))
                    writable.forEach { calendar ->
                        TextButton(onClick = { importCalendarId = calendar.id }) {
                            Text(if (importCalendarId == calendar.id) "✓ ${calendar.name}" else calendar.name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = importCalendarId != null, onClick = {
                    val target = importCalendarId ?: return@TextButton
                    val candidates = batch.events.filterNot { it.uid in batch.duplicateUids }
                    importBatch = null
                    savePillLane.saveStarted(PillWriteKind.Save)
                    writeScope.launch {
                        var imported = 0; var queued = 0; var failed = 0
                        try {
                            candidates.forEach { event ->
                                when (repository.addEvent(IcsInterop.asNewEvent(event, target))) {
                                    is WriteResult.Applied -> imported++
                                    is WriteResult.Queued -> queued++
                                    is WriteResult.Rejected -> failed++
                                }
                            }
                        } finally {
                            savePillLane.saveFinished(
                                success = failed == 0 && imported + queued == candidates.size,
                            )
                        }
                        writeError = textContext.getString(R.string.host_import_result, imported, queued, batch.duplicateUids.size, failed)
                    }
                }) { Text(textContext.getString(R.string.host_import)) }
            },
            dismissButton = { TextButton(onClick = { importBatch = null }) { Text(textContext.getString(R.string.host_cancel)) } },
        )
    }
    if (exportCalendarPicker) AlertDialog(
        onDismissRequest = { exportCalendarPicker = false },
        title = { Text(textContext.getString(R.string.host_export_calendar)) },
        text = {
            Column {
                snapshot.calendars.filterNot { it.id == BirthdayCalendarId }.forEach { calendar ->
                    TextButton(onClick = {
                        exportCalendarPicker = false
                        writeScope.launch {
                            runCatching {
                                if (pocViewModel.hasAccounts) pocViewModel.exportCalendarEvents(calendar.id)
                                else IcsInterop.export(snapshot.events.filter { it.calendarId == calendar.id })
                            }.onSuccess { text ->
                                pendingExportText = text
                                exportLauncher.launch("${calendar.name.replace(Regex("[^A-Za-z0-9._-]"), "-")}.ics")
                            }.onFailure { writeError = it.message ?: textContext.getString(R.string.host_export_read_error) }
                        }
                    }) { Text(calendar.name) }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = { exportCalendarPicker = false }) { Text(textContext.getString(R.string.host_cancel)) } },
    )

    AiProcessingOverlay(aiBusy, aiStage)
    AiCandidateReview(aiCandidates, onCancel = { aiCandidates = null }) { selected ->
        aiCandidates = null
        if (selected.isNotEmpty()) {
            val first = selected.first()
            aiQueue = selected.drop(1)
            aiDraft = aiDraftFor(first, selectedDate)
            selectedDate = aiDraft!!.date
            openQuickAdd(if (first.kind == "task") QuickAddKind.Task else QuickAddKind.Event, PocReturnTarget.Calendar)
        }
    }
    if (showPhotoSource) AlertDialog(
        onDismissRequest = { showPhotoSource = false },
        title = { Text(textContext.getString(R.string.host_import_photo)) },
        text = { Text(textContext.getString(R.string.host_photo_source)) },
        confirmButton = { TextButton(onClick = { showPhotoSource = false; cameraLauncher.launch(null) }) { Text(textContext.getString(R.string.host_camera)) } },
        dismissButton = { TextButton(onClick = { showPhotoSource = false; galleryLauncher.launch("image/*") }) { Text(textContext.getString(R.string.host_photos)) } },
    )
    aiError?.let { message ->
        AlertDialog(
            onDismissRequest = { aiError = null },
            title = { Text(textContext.getString(R.string.host_ai_title)) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = {
                aiError = null
                if (aiErrorNeedsSettings) { openAiSettingsRequest += 1; route = PockRoute.Settings }
                else openQuickAdd(QuickAddKind.Event, PocReturnTarget.Calendar)
            }) { Text(if (aiErrorNeedsSettings) textContext.getString(R.string.host_open_settings) else textContext.getString(R.string.host_add_manually)) } },
            dismissButton = { TextButton(onClick = { aiError = null }) { Text(textContext.getString(R.string.host_cancel)) } },
        )
    }

}
}
}
}

private data class PhotoForExtraction(val image: Pair<ByteArray, String>, val settings: AiVisionSettings)

@Composable
internal fun SharedPhotoConfirmation(
    context: android.content.Context,
    share: SharedPhoto,
    settings: AiVisionSettings,
    consume: (SharedPhoto) -> Boolean,
    onPhoto: (Pair<ByteArray, String>?) -> Unit,
) = androidx.compose.runtime.key(share) {
    val destination = runCatching { java.net.URI(settings.baseUrl).host }.getOrNull() ?: settings.provider.label
    AlertDialog(
        onDismissRequest = { consume(share) },
        title = { Text(context.getString(R.string.host_ai_title)) },
        text = { Text(context.getString(R.string.host_photo_share_request, destination)) },
        confirmButton = {
            TextButton(onClick = {
                if (consume(share)) onPhoto(context.readImportPhoto(share.uri))
            }) { Text(context.getString(R.string.host_photo_share_send)) }
        },
        dismissButton = {
            TextButton(onClick = { consume(share) }) { Text(context.getString(R.string.host_cancel)) }
        },
    )
}

@Composable
private fun rememberWebcalSubscriptions(
    store: calino.malinov.ski.data.repository.WebcalSubscriptionStore,
): List<WebcalSubscription> {
    var subscriptions by remember(store) { mutableStateOf(store.subscriptions()) }
    DisposableEffect(store) {
        val subscription = store.observe { subscriptions = it }
        onDispose { subscription.close() }
    }
    return subscriptions
}

@Composable
private fun rememberCalDavAccounts(store: CalDavAccountStore): List<CalDavAccount> {
    var accounts by remember(store) { mutableStateOf(store.accounts()) }
    DisposableEffect(store) {
        val subscription = store.observe { accounts = it }
        onDispose { subscription.close() }
    }
    return accounts
}

@Composable
private fun rememberRepositorySnapshot(repository: CalinoRepository): CalinoSnapshot {
    var snapshot by remember(repository) { mutableStateOf(repository.snapshot()) }
    DisposableEffect(repository) {
        val subscription = repository.observe { snapshot = it }
        onDispose { subscription.close() }
    }
    return snapshot
}

@Composable
private fun JournalReviewDialog(journals: List<JournalEntry>, onDismiss: () -> Unit) {
    val textContext = androidx.compose.ui.platform.LocalContext.current
    val dateLabel = calino.malinov.ski.util.localizedDateFormatter("EEE, d MMM")
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = CalinoColors.Panel, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(textContext.getString(R.string.host_journal), style = CalinoTypography.titleLarge)
                        Text(textContext.getString(R.string.host_local_entries), color = CalinoColors.Ink3, fontSize = 11.sp)
                    }
                    IconButton(onClick = onDismiss) { Text("×", fontSize = 22.sp, color = CalinoColors.Ink2) }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(journals.asReversed(), key = { it.id }) { journal ->
                        Column(
                            Modifier.fillMaxWidth()
                                .background(CalinoColors.Canvas, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                        ) {
                            Text(journal.title.ifBlank { textContext.getString(R.string.host_untitled_note) }, style = CalinoTypography.bodyLarge)
                            Text(journal.date?.format(dateLabel) ?: androidx.compose.ui.res.stringResource(R.string.ed_journal_undated), color = CalinoColors.Ink3, fontSize = 11.sp)
                            Text(journal.body, color = CalinoColors.Ink2, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(CalinoColors.Ink),
                ) { Text(textContext.getString(R.string.host_done)) }
            }
        }
    }
}

/** Routes a finished draft to the add or update call for its kind. */
private suspend fun saveEditorDraft(repository: CalinoRepository, draft: EditorDraft): WriteResult<*> {
    val id = draft.editingId
    return when (draft.kind) {
        PocQuickAddKind.Event ->
            if (id == null) repository.addEvent(draft.toNewEvent())
            else repository.updateEvent(id, draft.toNewEvent())
        PocQuickAddKind.Task -> {
            val done = id?.let { taskId -> repository.tasks().firstOrNull { it.id == taskId }?.done } ?: false
            if (id == null) repository.addTask(draft.toNewTask())
            else repository.updateTask(id, draft.toNewTask(), done)
        }
        PocQuickAddKind.Journal ->
            if (id == null) repository.addJournal(draft.toNewJournal())
            else repository.updateJournal(id, draft.toNewJournal())
    }
}

private fun aiDraftFor(candidate: AiEventCandidate, fallbackDate: LocalDate): EditorDraft {
    val start = candidate.start
    val minutes = if (start != null && candidate.end != null) {
        java.time.Duration.between(start, candidate.end).toMinutes().toInt().takeIf { it > 0 }
    } else null
    val kind = if (candidate.kind == "task") PocQuickAddKind.Task else PocQuickAddKind.Event
    return EditorDraft(
        kind = kind,
        rawInput = candidate.title.orEmpty(),
        title = candidate.title.orEmpty(),
        date = start?.toLocalDate() ?: fallbackDate,
        startTime = if (candidate.allDay) null else start?.toLocalTime(),
        durationMinutes = minutes ?: if (kind == PocQuickAddKind.Event) EditorDraft.DefaultDurationMinutes else null,
        allDay = candidate.allDay,
        location = candidate.location,
        description = candidate.description,
        touched = calino.malinov.ski.data.model.EditorField.entries.toSet(),
    )
}
