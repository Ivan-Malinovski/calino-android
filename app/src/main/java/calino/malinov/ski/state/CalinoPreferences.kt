package calino.malinov.ski.state

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import calino.malinov.ski.data.model.AutoCategoryRule
import calino.malinov.ski.data.model.CategoryStyleRule
import calino.malinov.ski.data.model.DefaultCategoryStyleRules
import calino.malinov.ski.data.model.decodeCategoryStyleRules
import calino.malinov.ski.data.model.encodeCategoryStyleRules
import calino.malinov.ski.data.model.decodeAutoCategoryRules
import calino.malinov.ski.data.model.decodeCategoryNames
import calino.malinov.ski.data.model.encodeAutoCategoryRules
import calino.malinov.ski.data.model.encodeCategoryNames
import calino.malinov.ski.notify.TaskNagCadence
import calino.malinov.ski.util.CalinoDefaultDuration
import calino.malinov.ski.util.CalinoDefaultReminder
import calino.malinov.ski.util.CalinoDefaultView
import calino.malinov.ski.util.CalinoEventDensity
import calino.malinov.ski.util.CalinoEventSyncRange
import calino.malinov.ski.util.CalinoRangeMode
import calino.malinov.ski.util.CalinoDisplaySize
import calino.malinov.ski.util.CalinoThemeChoice
import calino.malinov.ski.util.CalinoTimeFormat
import calino.malinov.ski.util.CalinoWeekStart
import calino.malinov.ski.util.WidgetEarlierToday
import calino.malinov.ski.widget.DEFAULT_WIDGET_BACKGROUND_OPACITY
import calino.malinov.ski.util.WidgetLookAhead
import kotlin.math.min
import kotlinx.coroutines.launch

/** Independent Range-view preference buckets for adaptive window shapes. */
enum class CalinoRangeProfile {
    PhonePortrait,
    PhoneLandscape,
    TabletPortrait,
    TabletLandscape,
}

fun rangeProfileFor(device: CalinoDeviceDefaults): CalinoRangeProfile {
    val tablet = min(device.windowWidthDp, device.windowHeightDp) >= 600
    val landscape = device.orientation == CalinoOrientation.Landscape ||
        device.orientation == CalinoOrientation.Unknown && device.windowWidthDp > device.windowHeightDp
    return when {
        tablet && landscape -> CalinoRangeProfile.TabletLandscape
        tablet -> CalinoRangeProfile.TabletPortrait
        landscape -> CalinoRangeProfile.PhoneLandscape
        else -> CalinoRangeProfile.PhonePortrait
    }
}

/**
 * The user's display preferences, and the callbacks that change them.
 *
 * Settings rows used to hold their own `rememberSaveable` state, so choosing a
 * clock moved a segmented control and nothing else. Reading the preference
 * from one composition local means every surface that writes a time --
 * agenda, day rail, editor, event detail -- follows the choice.
 *
 * User-facing defaults that can be derived from Android use a System choice;
 * the effective values are resolved once at the app shell against the current
 * device profile. Other defaults remain explicit product defaults.
 */
@Immutable
data class CalinoPreferences(
    /**
     * Which palette the app paints itself in. Resolved to a
     * `CalinoPalette` once, at the root, rather than by each surface.
     */
    val themeChoice: CalinoThemeChoice = CalinoThemeChoice.Default,
    val setThemeChoice: (CalinoThemeChoice) -> Unit = {},
    /** App-wide scale, applied once at the root as a density override. */
    val displaySize: CalinoDisplaySize = CalinoDisplaySize.Default,
    val setDisplaySize: (CalinoDisplaySize) -> Unit = {},
    /** Expanded month grid: let event titles wrap to a second line when the month has room. Off by default. */
    val monthTwoLineTitles: Boolean = true,
    val exitOnBack: Boolean = false,
    val editTasksOnTap: Boolean = false,
    val setMonthTwoLineTitles: (Boolean) -> Unit = {},
    val setExitOnBack: (Boolean) -> Unit = {},
    val setEditTasksOnTap: (Boolean) -> Unit = {},
    /** The effective clock used by every surface. */
    val timeFormat: CalinoTimeFormat = CalinoTimeFormat.TwelveHour,
    /** The stored choice, which may be [CalinoTimeFormat.System]. */
    val timeFormatChoice: CalinoTimeFormat = CalinoTimeFormat.Default,
    val setTimeFormat: (CalinoTimeFormat) -> Unit = {},
    /**
     * Whether the calendar shows the pull bar between the grid and the day
     * surface. On by default: it is the discoverable way to change zoom, and
     * turning it off leaves the vertical drag on the grid itself.
     */
    val showZoomHandle: Boolean = true,
    val setShowZoomHandle: (Boolean) -> Unit = {},
    /** Continue past the compact calendar endpoints to reveal Year or Agenda. */
    val calendarEdgeSwipes: Boolean = true,
    val setCalendarEdgeSwipes: (Boolean) -> Unit = {},
    /**
     * Whether an event's detail card grows out of the event that was tapped.
     * Off, it arrives with its surface's ordinary slide.
     */
    val growDetailFromEvent: Boolean = true,
    val setGrowDetailFromEvent: (Boolean) -> Unit = {},
    /**
     * Whether the root pill carries the view menu (tap, swipe up or hold its
     * view icon). Off restores the swipe-only add pill.
     */
    val menuPill: Boolean = true,
    val setMenuPill: (Boolean) -> Unit = {},
    /** Whether the root pill rests as the dock of view icons (held into, held out of). */
    val pillDocked: Boolean = false,
    val setPillDocked: (Boolean) -> Unit = {},
    /** Where the optional first-run tour stands: offered once, then answered or finished. */
    val tourState: CalinoTourState = CalinoTourState.NotOffered,
    val setTourState: (CalinoTourState) -> Unit = {},
    /**
     * Whether the calendar with no account starts with sample events. Asked once on
     * the very first run, and changeable in Settings while no account is connected.
     */
    val sampleChoice: SampleCalendarChoice = SampleCalendarChoice.Show,
    val setSampleChoice: (SampleCalendarChoice) -> Unit = {},
    /**
     * Sample calendars (Personal, Work, Travel) the person turned off. Hiding is
     * not deleting: their events stay, and turning one back on shows them again.
     * Only meaningful while no account is connected.
     */
    val hiddenSampleCalendars: Set<String> = emptySet(),
    val setSampleCalendarHidden: (String, Boolean) -> Unit = { _, _ -> },
    /** Sample calendars whose tasks the person keeps out of the task views. */
    val hiddenSampleTaskCalendars: Set<String> = emptySet(),
    val setSampleTaskCalendarHidden: (String, Boolean) -> Unit = { _, _ -> },
    /**
     * Route names the root pill leaves out of its menu, dock and swipe. The
     * views stay reachable from the sidebar. Month is never hidden, so the
     * pill always has a way home.
     */
    val pillHiddenViews: Set<String> = emptySet(),
    val setPillViewHidden: (String, Boolean) -> Unit = { _, _ -> },
    /** The effective week start used by every grid and pager. */
    val weekStart: CalinoWeekStart = CalinoWeekStart.Monday,
    /** The stored choice, which may be [CalinoWeekStart.System]. */
    val weekStartChoice: CalinoWeekStart = CalinoWeekStart.Default,
    val setWeekStart: (CalinoWeekStart) -> Unit = {},
    val eventDensity: CalinoEventDensity = CalinoEventDensity.Default,
    val setEventDensity: (CalinoEventDensity) -> Unit = {},
    val showWeekNumbers: Boolean = true,
    val setShowWeekNumbers: (Boolean) -> Unit = {},
    /** IANA id of a second zone labelled beside the hour rail, or null for none. */
    val secondaryZoneId: String? = null,
    val setSecondaryZoneId: (String?) -> Unit = {},
    val defaultView: CalinoDefaultView = CalinoDefaultView.Default,
    val setDefaultView: (CalinoDefaultView) -> Unit = {},
    val rangeMode: CalinoRangeMode = CalinoRangeMode.Default,
    val setRangeMode: (CalinoRangeMode) -> Unit = {},
    /** Display timed events covering multiple dates in Range's spanning header. */
    val rangeMultiDayEventsInHeader: Boolean = true,
    val setRangeMultiDayEventsInHeader: (Boolean) -> Unit = {},
    val defaultDuration: CalinoDefaultDuration = CalinoDefaultDuration.Default,
    val setDefaultDuration: (CalinoDefaultDuration) -> Unit = {},
    val defaultReminder: CalinoDefaultReminder = CalinoDefaultReminder.Default,
    val setDefaultReminder: (CalinoDefaultReminder) -> Unit = {},
    val hideCompletedTasks: Boolean = false,
    val setHideCompletedTasks: (Boolean) -> Unit = {},
    val widgetLookAhead: WidgetLookAhead = WidgetLookAhead.Default,
    val setWidgetLookAhead: (WidgetLookAhead) -> Unit = {},
    val widgetEarlierToday: WidgetEarlierToday = WidgetEarlierToday.Default,
    val setWidgetEarlierToday: (WidgetEarlierToday) -> Unit = {},
    val widgetBackgroundOpacity: Int = DEFAULT_WIDGET_BACKGROUND_OPACITY,
    val setWidgetBackgroundOpacity: (Int) -> Unit = {},
    val widgetWallpaperBlur: Boolean = false,
    val setWidgetWallpaperBlur: (Boolean) -> Unit = {},
    val widgetOutline: Boolean = false,
    val setWidgetOutline: (Boolean) -> Unit = {},
    val showEndTimes: Boolean = true,
    val setShowEndTimes: (Boolean) -> Unit = {},
    val showLocations: Boolean = true,
    val setShowLocations: (Boolean) -> Unit = {},
    /** "in 3 hours" on the right edge of event rows in lists. */
    val showListCountdowns: Boolean = true,
    val setShowListCountdowns: (Boolean) -> Unit = {},
    /** The same count on the opened event card, opposite its kicker. */
    val showCardCountdowns: Boolean = true,
    val setShowCardCountdowns: (Boolean) -> Unit = {},
    val eventSyncRange: CalinoEventSyncRange = CalinoEventSyncRange.Default,
    val setEventSyncRange: (CalinoEventSyncRange) -> Unit = {},
    val journalEnabled: Boolean = false,
    val setJournalEnabled: (Boolean) -> Unit = {},
    val contactsEnabled: Boolean = false,
    val setContactsEnabled: (Boolean) -> Unit = {},
    /** Whether a reminder on an event is delivered to the device at all. */
    val eventRemindersEnabled: Boolean = true,
    val setEventRemindersEnabled: (Boolean) -> Unit = {},
    val taskRemindersEnabled: Boolean = true,
    val setTaskRemindersEnabled: (Boolean) -> Unit = {},
    val taskNagCadence: TaskNagCadence = TaskNagCadence.Daily,
    val setTaskNagCadence: (TaskNagCadence) -> Unit = {},
    /**
     * Whether another calendar app delivers the reminders for projected
     * calendars, instead of Calino.
     *
     * Off by default, and never inferred from what is installed: the person
     * is the only one who knows which app they want to hear from.
     */
    val providerRemindersEnabled: Boolean = false,
    val setProviderRemindersEnabled: (Boolean) -> Unit = {},
    /** Whether the sidebar's compact month calendar disclosure is open. */
    val sidebarCalendarExpanded: Boolean = false,
    val setSidebarCalendarExpanded: (Boolean) -> Unit = {},
    /**
     * Whether the day rail's "Tasks due" disclosure, under the week strip, is
     * open. One setting for every day rather than per-day: the point is the
     * choice the user made last time they toggled it, not a memory of which
     * particular days they happened to leave open.
     */
    val dayTasksExpanded: Boolean = true,
    val setDayTasksExpanded: (Boolean) -> Unit = {},
    /** Category names the person defined in Settings, offered in the editor. */
    val userCategories: List<String> = emptyList(),
    val setUserCategories: (List<String>) -> Unit = {},
    /** Keyword rules that add a category from a title on Save. Empty by default. */
    val autoCategoryRules: List<AutoCategoryRule> = emptyList(),
    val setAutoCategoryRules: (List<AutoCategoryRule>) -> Unit = {},
    /** Ordered rules that style an event by its categories. Defaults to the web's two. */
    val categoryStyleRules: List<CategoryStyleRule> = DefaultCategoryStyleRules,
    val setCategoryStyleRules: (List<CategoryStyleRule>) -> Unit = {},
    /**
     * Whether those rules travel through the account's hidden Calino Settings
     * calendar, the same one the web app uses. Off by default: it writes to the
     * server, and nobody should discover that by surprise.
     */
    val settingsSyncEnabled: Boolean = false,
    val setSettingsSyncEnabled: (Boolean) -> Unit = {},
    /** Last few queries the person acted on in search, newest first. Stays on the device. */
    val recentSearches: List<String> = emptyList(),
    val rememberSearch: (String) -> Unit = {},
    val clearRecentSearches: () -> Unit = {},
)

const val MaxRecentSearches = 5

/** [query] moved to the front, case-insensitively de-duplicated, capped at [MaxRecentSearches]. */
fun withRecentSearch(recents: List<String>, query: String): List<String> {
    val clean = query.trim()
    if (clean.isEmpty()) return recents
    return (listOf(clean) + recents.filterNot { it.equals(clean, ignoreCase = true) }).take(MaxRecentSearches)
}

val LocalCalinoPreferences = staticCompositionLocalOf { CalinoPreferences() }

/** Shorthand for the common case: the clock the app is currently set to. */
val LocalTimeFormat: CalinoTimeFormat
    @Composable get() = LocalCalinoPreferences.current.timeFormat

/**
 * Preference storage. Backed by [android.content.SharedPreferences] in the
 * app; the in-memory default keeps unit tests and previews off disk.
 */
interface CalinoPreferenceStore {
    fun loadThemeChoice(): CalinoThemeChoice
    fun saveThemeChoice(choice: CalinoThemeChoice)
    fun loadDisplaySize(): CalinoDisplaySize
    fun saveDisplaySize(size: CalinoDisplaySize)
    fun loadMonthTwoLineTitles(): Boolean
    fun loadExitOnBack(): Boolean
    fun loadEditTasksOnTap(): Boolean
    fun saveMonthTwoLineTitles(enabled: Boolean)
    fun saveExitOnBack(enabled: Boolean)
    fun saveEditTasksOnTap(enabled: Boolean)
    fun loadTimeFormat(): CalinoTimeFormat
    fun saveTimeFormat(format: CalinoTimeFormat)
    fun loadShowZoomHandle(): Boolean
    fun saveShowZoomHandle(show: Boolean)
    fun loadCalendarEdgeSwipes(): Boolean
    fun saveCalendarEdgeSwipes(enabled: Boolean)
    fun loadGrowDetailFromEvent(): Boolean
    fun saveGrowDetailFromEvent(grow: Boolean)
    fun loadMenuPill(): Boolean
    fun saveMenuPill(enabled: Boolean)
    fun loadPillDocked(): Boolean
    fun savePillDocked(docked: Boolean)
    fun loadTourState(): CalinoTourState = CalinoTourState.NotOffered
    fun saveTourState(state: CalinoTourState) {}
    fun loadSampleChoice(): SampleCalendarChoice = SampleCalendarChoice.Show
    fun saveSampleChoice(choice: SampleCalendarChoice) {}
    /** Ids of sample calendars turned off. Empty shows all of them. */
    fun loadHiddenSampleCalendars(): Set<String> = emptySet()
    fun saveHiddenSampleCalendars(ids: Set<String>) {}
    fun loadHiddenSampleTaskCalendars(): Set<String> = emptySet()
    fun saveHiddenSampleTaskCalendars(ids: Set<String>) {}
    /** Route names kept off the root pill's menu, dock and swipe. Empty shows every view. */
    fun loadPillHiddenViews(): Set<String> = emptySet()
    fun savePillHiddenViews(names: Set<String>) {}
    fun loadWeekStart(): CalinoWeekStart
    fun saveWeekStart(weekStart: CalinoWeekStart)
    fun loadEventDensity(): CalinoEventDensity
    fun saveEventDensity(density: CalinoEventDensity)
    fun loadShowWeekNumbers(): Boolean
    fun saveShowWeekNumbers(show: Boolean)
    fun loadSecondaryZone(): String? = null
    fun saveSecondaryZone(zoneId: String?) {}
    fun loadDefaultView(): CalinoDefaultView
    fun saveDefaultView(view: CalinoDefaultView)
    fun loadRangeMode(profile: CalinoRangeProfile): CalinoRangeMode
    fun saveRangeMode(profile: CalinoRangeProfile, mode: CalinoRangeMode)
    fun loadDefaultDuration(): CalinoDefaultDuration
    fun saveDefaultDuration(duration: CalinoDefaultDuration)
    fun loadDefaultReminder(): CalinoDefaultReminder
    fun saveDefaultReminder(reminder: CalinoDefaultReminder)
    fun loadHideCompletedTasks(): Boolean
    fun saveHideCompletedTasks(hide: Boolean)
    fun loadWidgetLookAhead(): WidgetLookAhead
    fun saveWidgetLookAhead(lookAhead: WidgetLookAhead)
    fun loadWidgetEarlierToday(): WidgetEarlierToday
    fun saveWidgetEarlierToday(earlier: WidgetEarlierToday)
    fun loadWidgetBackgroundOpacity(): Int
    fun saveWidgetBackgroundOpacity(percent: Int)
    fun loadWidgetWallpaperBlur(): Boolean
    fun saveWidgetWallpaperBlur(enabled: Boolean)
    fun loadWidgetOutline(): Boolean
    fun saveWidgetOutline(show: Boolean)
    fun loadShowEndTimes(): Boolean
    fun loadRangeMultiDayEventsInHeader(): Boolean
    fun saveRangeMultiDayEventsInHeader(enabled: Boolean)
    fun saveShowEndTimes(show: Boolean)
    fun loadShowLocations(): Boolean
    fun saveShowLocations(show: Boolean)
    fun loadShowListCountdowns(): Boolean
    fun saveShowListCountdowns(show: Boolean)
    fun loadShowCardCountdowns(): Boolean
    fun saveShowCardCountdowns(show: Boolean)
    fun loadEventSyncRange(): CalinoEventSyncRange
    fun saveEventSyncRange(range: CalinoEventSyncRange)
    fun loadJournalEnabled(): Boolean
    fun saveJournalEnabled(enabled: Boolean)
    fun loadContactsEnabled(): Boolean
    fun saveContactsEnabled(enabled: Boolean)
    fun loadEventRemindersEnabled(): Boolean
    fun saveEventRemindersEnabled(enabled: Boolean)
    fun loadTaskRemindersEnabled(): Boolean
    fun saveTaskRemindersEnabled(enabled: Boolean)
    fun loadTaskNagCadence(): TaskNagCadence
    fun saveTaskNagCadence(cadence: TaskNagCadence)
    fun loadProviderRemindersEnabled(): Boolean
    fun saveProviderRemindersEnabled(enabled: Boolean)

    /**
     * The CalDAV calendars published into Android's calendar store.
     *
     * Deliberately not a field on [CalinoPreferences]: this is not a setting
     * the Settings screen renders, it is per-calendar state that
     * `CalinoContainer` owns and the calendar accounts surface edits. An empty
     * set means projection is off entirely.
     */
    fun loadProjectedCalendarIds(): Set<String>
    fun saveProjectedCalendarIds(ids: Set<String>)

    /**
     * The device's own calendars that Calino shows, and the subset of those
     * it also reminds for.
     *
     * Store-only for the same reason as the projected set above: this is
     * per-calendar state `CalinoContainer` owns, not a row the Settings
     * screen renders. An empty import set means the feature is off entirely
     * and the composite repository is not even in the graph.
     *
     * The reminder set is always a subset of the import set and is off by
     * default, because the app that owns an imported calendar is already
     * notifying for it -- and Calino cannot stop it doing so.
     */
    fun loadImportedCalendarIds(): Set<String>
    fun saveImportedCalendarIds(ids: Set<String>)
    fun loadImportedReminderCalendarIds(): Set<String>
    fun saveImportedReminderCalendarIds(ids: Set<String>)
    fun loadWritableImportedCalendarIds(): Set<String>
    fun hasWritableImportedCalendarPreference(): Boolean
    fun saveWritableImportedCalendarIds(ids: Set<String>)
    fun loadSidebarCalendarExpanded(): Boolean
    fun saveSidebarCalendarExpanded(expanded: Boolean)
    fun loadDayTasksExpanded(): Boolean
    fun saveDayTasksExpanded(expanded: Boolean)
    fun loadUserCategories(): List<String> = emptyList()
    fun saveUserCategories(names: List<String>) {}
    fun loadAutoCategoryRules(): List<AutoCategoryRule> = emptyList()
    fun saveAutoCategoryRules(rules: List<AutoCategoryRule>) {}
    fun loadCategoryStyleRules(): List<CategoryStyleRule> = DefaultCategoryStyleRules
    fun saveCategoryStyleRules(rules: List<CategoryStyleRule>) {}
    /** Whether category styles travel through the account's Calino Settings calendar. */
    fun loadSettingsSyncEnabled(): Boolean = false
    fun saveSettingsSyncEnabled(enabled: Boolean) {}
    /** When the remote was last read, epoch millis; 0 means never. */
    fun loadSettingsSyncPulledAt(): Long = 0L
    fun saveSettingsSyncPulledAt(millis: Long) {}
    /** When the rules were last changed here, epoch millis; 0 means never. */
    fun loadSettingsSyncChangedAt(): Long = 0L
    fun saveSettingsSyncChangedAt(millis: Long) {}
    /** The hidden collection, remembered so a sync need not rediscover it. */
    fun loadSettingsSyncCollection(): String? = null
    fun saveSettingsSyncCollection(url: String?) {}
    fun loadRecentSearches(): List<String> = emptyList()
    fun saveRecentSearches(queries: List<String>) {}
    /**
     * Whether the notification permission has already been asked for once.
     *
     * Read by the app shell, not by a settings row: the request is made on a
     * resume after the update rather than on the very first frame of a first
     * launch, and this is what keeps it to exactly one asking.
     */
    fun loadNotificationPromptShown(): Boolean
    fun saveNotificationPromptShown(shown: Boolean)

    object InMemory : CalinoPreferenceStore {
        private var themeChoice = CalinoThemeChoice.Default
        private var displaySize = CalinoDisplaySize.Default
        private var monthTwoLineTitles = true
        private var exitOnBack = false
        private var editTasksOnTap = false
        private var timeFormat = CalinoTimeFormat.Default
        private var zoomHandle = true
        private var calendarEdgeSwipes = true
        private var growDetail = true
        private var menuPill = true
        private var pillDocked = false
        private var weekStart = CalinoWeekStart.Default
        private var density = CalinoEventDensity.Default
        private var weekNumbers = true
        private var defaultView = CalinoDefaultView.Default
        private val rangeModes = mutableMapOf<CalinoRangeProfile, CalinoRangeMode>()
        private var duration = CalinoDefaultDuration.Default
        private var reminder = CalinoDefaultReminder.Default
        private var hideCompleted = false
        private var widgetLookAhead = WidgetLookAhead.Default
        private var widgetEarlierToday = WidgetEarlierToday.Default
        private var widgetBackgroundOpacity = DEFAULT_WIDGET_BACKGROUND_OPACITY
        private var widgetWallpaperBlur = false
        private var widgetOutline = false
        private var endTimes = true
        private var rangeMultiDayEventsInHeader = true
        private var locations = true
        private var listCountdowns = true
        private var cardCountdowns = true
        private var syncRange = CalinoEventSyncRange.Default
        private var journal = false
        private var contacts = false

        override fun loadThemeChoice() = themeChoice
        override fun saveThemeChoice(choice: CalinoThemeChoice) { themeChoice = choice }
        override fun loadDisplaySize() = displaySize
        override fun saveDisplaySize(size: CalinoDisplaySize) { displaySize = size }
        override fun loadMonthTwoLineTitles() = monthTwoLineTitles
        override fun loadExitOnBack() = exitOnBack
        override fun loadEditTasksOnTap() = editTasksOnTap
        override fun saveMonthTwoLineTitles(enabled: Boolean) { monthTwoLineTitles = enabled }
        override fun saveExitOnBack(enabled: Boolean) { exitOnBack = enabled }
        override fun saveEditTasksOnTap(enabled: Boolean) { editTasksOnTap = enabled }
        override fun loadTimeFormat() = timeFormat
        override fun saveTimeFormat(format: CalinoTimeFormat) { timeFormat = format }
        override fun loadShowZoomHandle() = zoomHandle
        override fun saveShowZoomHandle(show: Boolean) { zoomHandle = show }
        override fun loadCalendarEdgeSwipes() = calendarEdgeSwipes
        override fun saveCalendarEdgeSwipes(enabled: Boolean) { calendarEdgeSwipes = enabled }
        override fun loadGrowDetailFromEvent() = growDetail
        override fun saveGrowDetailFromEvent(grow: Boolean) { growDetail = grow }
        override fun loadMenuPill() = menuPill
        override fun saveMenuPill(enabled: Boolean) { menuPill = enabled }
        override fun loadPillDocked() = pillDocked
        override fun savePillDocked(docked: Boolean) { pillDocked = docked }
        private var tourState = CalinoTourState.NotOffered
        override fun loadTourState() = tourState
        override fun saveTourState(state: CalinoTourState) { tourState = state }
        private var sampleChoice = SampleCalendarChoice.Show
        override fun loadSampleChoice() = sampleChoice
        override fun saveSampleChoice(choice: SampleCalendarChoice) { sampleChoice = choice }
        private var hiddenSampleCalendars = emptySet<String>()
        override fun loadHiddenSampleCalendars() = hiddenSampleCalendars
        override fun saveHiddenSampleCalendars(ids: Set<String>) { hiddenSampleCalendars = ids }
        private var hiddenSampleTaskCalendars = emptySet<String>()
        override fun loadHiddenSampleTaskCalendars() = hiddenSampleTaskCalendars
        override fun saveHiddenSampleTaskCalendars(ids: Set<String>) { hiddenSampleTaskCalendars = ids }
        private var pillHiddenViews = emptySet<String>()
        override fun loadPillHiddenViews() = pillHiddenViews
        override fun savePillHiddenViews(names: Set<String>) { pillHiddenViews = names }
        override fun loadWeekStart() = weekStart
        override fun saveWeekStart(weekStart: CalinoWeekStart) { this.weekStart = weekStart }
        override fun loadEventDensity() = density
        override fun saveEventDensity(density: CalinoEventDensity) { this.density = density }
        override fun loadShowWeekNumbers() = weekNumbers
        override fun saveShowWeekNumbers(show: Boolean) { weekNumbers = show }
        private var secondaryZone: String? = null
        override fun loadSecondaryZone() = secondaryZone
        override fun saveSecondaryZone(zoneId: String?) { secondaryZone = zoneId }
        override fun loadDefaultView() = defaultView
        override fun saveDefaultView(view: CalinoDefaultView) { defaultView = view }
        override fun loadRangeMode(profile: CalinoRangeProfile) = rangeModes[profile] ?: CalinoRangeMode.Default
        override fun saveRangeMode(profile: CalinoRangeProfile, mode: CalinoRangeMode) { rangeModes[profile] = mode }
        override fun loadDefaultDuration() = duration
        override fun saveDefaultDuration(duration: CalinoDefaultDuration) { this.duration = duration }
        override fun loadDefaultReminder() = reminder
        override fun saveDefaultReminder(reminder: CalinoDefaultReminder) { this.reminder = reminder }
        override fun loadHideCompletedTasks() = hideCompleted
        override fun saveHideCompletedTasks(hide: Boolean) { hideCompleted = hide }
        override fun loadWidgetLookAhead() = widgetLookAhead
        override fun saveWidgetLookAhead(lookAhead: WidgetLookAhead) { widgetLookAhead = lookAhead }
        override fun loadWidgetEarlierToday() = widgetEarlierToday
        override fun saveWidgetEarlierToday(earlier: WidgetEarlierToday) { widgetEarlierToday = earlier }
        override fun loadWidgetBackgroundOpacity() = widgetBackgroundOpacity
        override fun saveWidgetBackgroundOpacity(percent: Int) { widgetBackgroundOpacity = percent.coerceIn(0, 100) }
        override fun loadWidgetWallpaperBlur() = widgetWallpaperBlur
        override fun saveWidgetWallpaperBlur(enabled: Boolean) { widgetWallpaperBlur = enabled }
        override fun loadWidgetOutline() = widgetOutline
        override fun saveWidgetOutline(show: Boolean) { widgetOutline = show }
        override fun loadShowEndTimes() = endTimes
        override fun loadRangeMultiDayEventsInHeader() = rangeMultiDayEventsInHeader
        override fun saveRangeMultiDayEventsInHeader(enabled: Boolean) { rangeMultiDayEventsInHeader = enabled }
        override fun saveShowEndTimes(show: Boolean) { endTimes = show }
        override fun loadShowLocations() = locations
        override fun saveShowLocations(show: Boolean) { locations = show }
        override fun loadShowListCountdowns() = listCountdowns
        override fun saveShowListCountdowns(show: Boolean) { listCountdowns = show }
        override fun loadShowCardCountdowns() = cardCountdowns
        override fun saveShowCardCountdowns(show: Boolean) { cardCountdowns = show }
        override fun loadEventSyncRange() = syncRange
        override fun saveEventSyncRange(range: CalinoEventSyncRange) { syncRange = range }
        override fun loadJournalEnabled() = journal
        override fun saveJournalEnabled(enabled: Boolean) { journal = enabled }
        private var settingsSync = false
        private var settingsSyncPulledAt = 0L
        private var settingsSyncChangedAt = 0L
        private var settingsSyncCollection: String? = null
        override fun loadSettingsSyncEnabled() = settingsSync
        override fun saveSettingsSyncEnabled(enabled: Boolean) { settingsSync = enabled }
        override fun loadSettingsSyncPulledAt() = settingsSyncPulledAt
        override fun saveSettingsSyncPulledAt(millis: Long) { settingsSyncPulledAt = millis }
        override fun loadSettingsSyncChangedAt() = settingsSyncChangedAt
        override fun saveSettingsSyncChangedAt(millis: Long) { settingsSyncChangedAt = millis }
        override fun loadSettingsSyncCollection() = settingsSyncCollection
        override fun saveSettingsSyncCollection(url: String?) { settingsSyncCollection = url }
        override fun loadContactsEnabled() = contacts
        override fun saveContactsEnabled(enabled: Boolean) { contacts = enabled }
        private var eventReminders = true
        private var taskReminders = true
        private var providerReminders = false
        private var projected = emptySet<String>()
        private var notificationPrompt = false
        private var sidebarCalendarExpanded = false
        private var dayTasksExpanded = true
        private var imported = emptySet<String>()
        private var importedReminders = emptySet<String>()
        private var writableImported = emptySet<String>()
        private var hasWritableImportedPreference = false
        override fun loadEventRemindersEnabled() = eventReminders
        override fun saveEventRemindersEnabled(enabled: Boolean) { eventReminders = enabled }
        override fun loadTaskRemindersEnabled() = taskReminders
        override fun saveTaskRemindersEnabled(enabled: Boolean) { taskReminders = enabled }
        private var taskNag = TaskNagCadence.Daily
        override fun loadTaskNagCadence() = taskNag
        override fun saveTaskNagCadence(cadence: TaskNagCadence) { taskNag = cadence }
        override fun loadProviderRemindersEnabled() = providerReminders
        override fun saveProviderRemindersEnabled(enabled: Boolean) { providerReminders = enabled }
        override fun loadProjectedCalendarIds() = projected
        override fun saveProjectedCalendarIds(ids: Set<String>) { projected = ids }
        override fun loadImportedCalendarIds() = imported
        override fun saveImportedCalendarIds(ids: Set<String>) { imported = ids }
        override fun loadImportedReminderCalendarIds() = importedReminders
        override fun saveImportedReminderCalendarIds(ids: Set<String>) { importedReminders = ids }
        override fun loadWritableImportedCalendarIds() = writableImported
        override fun hasWritableImportedCalendarPreference() = hasWritableImportedPreference
        override fun saveWritableImportedCalendarIds(ids: Set<String>) {
            writableImported = ids
            hasWritableImportedPreference = true
        }
        override fun loadSidebarCalendarExpanded() = sidebarCalendarExpanded
        override fun saveSidebarCalendarExpanded(expanded: Boolean) { sidebarCalendarExpanded = expanded }
        override fun loadDayTasksExpanded() = dayTasksExpanded
        override fun saveDayTasksExpanded(expanded: Boolean) { dayTasksExpanded = expanded }
        private var userCategories = emptyList<String>()
        private var autoCategoryRules = emptyList<AutoCategoryRule>()
        override fun loadUserCategories() = userCategories
        override fun saveUserCategories(names: List<String>) { userCategories = names }
        private var recentSearches = emptyList<String>()
        override fun loadRecentSearches() = recentSearches
        override fun saveRecentSearches(queries: List<String>) { recentSearches = queries }
        override fun loadAutoCategoryRules() = autoCategoryRules
        override fun saveAutoCategoryRules(rules: List<AutoCategoryRule>) { autoCategoryRules = rules }
        private var categoryStyleRules = DefaultCategoryStyleRules
        override fun loadCategoryStyleRules() = categoryStyleRules
        override fun saveCategoryStyleRules(rules: List<CategoryStyleRule>) { categoryStyleRules = rules }
        override fun loadNotificationPromptShown() = notificationPrompt
        override fun saveNotificationPromptShown(shown: Boolean) { notificationPrompt = shown }
    }
}

class SharedPreferencesPreferenceStore(context: Context) : CalinoPreferenceStore {

    private val prefs = context.applicationContext
        .getSharedPreferences("calino_preferences", Context.MODE_PRIVATE)

    // Enums are stored by name and read back through their own tolerant
    // parser, so a value written by a build that knew a name this one does not
    // falls back to the default rather than crashing on the way in.
    private fun putString(key: String, value: String) = prefs.edit().putString(key, value).apply()
    private fun putBoolean(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()
    private fun name(key: String): String? = prefs.getString(key, null)

    fun loadContactSort(): calino.malinov.ski.data.model.ContactSort =
        calino.malinov.ski.data.model.ContactSort.fromName(name("contact_sort"))

    fun saveContactSort(sort: calino.malinov.ski.data.model.ContactSort) = putString("contact_sort", sort.name)

    override fun loadThemeChoice(): CalinoThemeChoice = CalinoThemeChoice.fromName(name(ThemeChoiceKey))
    override fun saveThemeChoice(choice: CalinoThemeChoice) = putString(ThemeChoiceKey, choice.name)
    override fun loadDisplaySize(): CalinoDisplaySize = CalinoDisplaySize.fromName(name(DisplaySizeKey))
    override fun saveDisplaySize(size: CalinoDisplaySize) = putString(DisplaySizeKey, size.name)
    override fun loadMonthTwoLineTitles(): Boolean = prefs.getBoolean(MonthTwoLineTitlesKey, true)
    override fun loadExitOnBack(): Boolean = prefs.getBoolean(ExitOnBackKey, false)
    override fun loadEditTasksOnTap(): Boolean = prefs.getBoolean(EditTasksOnTapKey, false)
    override fun saveMonthTwoLineTitles(enabled: Boolean) = putBoolean(MonthTwoLineTitlesKey, enabled)
    override fun saveExitOnBack(enabled: Boolean) = putBoolean(ExitOnBackKey, enabled)
    override fun saveEditTasksOnTap(enabled: Boolean) = putBoolean(EditTasksOnTapKey, enabled)

    override fun loadTimeFormat(): CalinoTimeFormat = CalinoTimeFormat.fromName(name(TimeFormatKey))
    override fun saveTimeFormat(format: CalinoTimeFormat) = putString(TimeFormatKey, format.name)

    override fun loadShowZoomHandle(): Boolean = prefs.getBoolean(ShowZoomHandleKey, true)
    override fun saveShowZoomHandle(show: Boolean) = putBoolean(ShowZoomHandleKey, show)
    override fun loadCalendarEdgeSwipes(): Boolean = prefs.getBoolean(CalendarEdgeSwipesKey, true)
    override fun saveCalendarEdgeSwipes(enabled: Boolean) = putBoolean(CalendarEdgeSwipesKey, enabled)
    override fun loadGrowDetailFromEvent(): Boolean = prefs.getBoolean(GrowDetailFromEventKey, true)
    override fun saveGrowDetailFromEvent(grow: Boolean) = putBoolean(GrowDetailFromEventKey, grow)
    override fun loadMenuPill(): Boolean = prefs.getBoolean(MenuPillKey, true)
    override fun saveMenuPill(enabled: Boolean) = putBoolean(MenuPillKey, enabled)
    override fun loadPillDocked(): Boolean = prefs.getBoolean(PillDockedKey, false)
    override fun savePillDocked(docked: Boolean) = putBoolean(PillDockedKey, docked)
    override fun loadTourState(): CalinoTourState = CalinoTourState.fromName(name(TourStateKey))
    override fun saveTourState(state: CalinoTourState) = putString(TourStateKey, state.name)
    // A person who already used the app saw the sample calendar without being asked,
    // so it stays. The tour state is written the first time the offer shows, which
    // makes its presence the mark of an install that has been through a first run.
    override fun loadSampleChoice(): SampleCalendarChoice = SampleCalendarChoice.fromStored(
        name = name(SampleChoiceKey),
        usedBefore = name(TourStateKey) != null,
    )
    override fun saveSampleChoice(choice: SampleCalendarChoice) = putString(SampleChoiceKey, choice.name)
    override fun loadHiddenSampleCalendars(): Set<String> =
        prefs.getStringSet(HiddenSampleCalendarsKey, emptySet()).orEmpty().toSet()
    override fun saveHiddenSampleCalendars(ids: Set<String>) {
        prefs.edit().putStringSet(HiddenSampleCalendarsKey, ids).apply()
    }
    override fun loadHiddenSampleTaskCalendars(): Set<String> =
        prefs.getStringSet(HiddenSampleTaskCalendarsKey, emptySet()).orEmpty().toSet()
    override fun saveHiddenSampleTaskCalendars(ids: Set<String>) {
        prefs.edit().putStringSet(HiddenSampleTaskCalendarsKey, ids).apply()
    }
    override fun loadPillHiddenViews(): Set<String> =
        prefs.getStringSet(PillHiddenViewsKey, emptySet()).orEmpty().toSet()
    override fun savePillHiddenViews(names: Set<String>) {
        prefs.edit().putStringSet(PillHiddenViewsKey, names).apply()
    }

    override fun loadWeekStart(): CalinoWeekStart = CalinoWeekStart.fromName(name(WeekStartKey))
    override fun saveWeekStart(weekStart: CalinoWeekStart) = putString(WeekStartKey, weekStart.name)

    override fun loadEventDensity(): CalinoEventDensity = CalinoEventDensity.fromName(name(EventDensityKey))
    override fun saveEventDensity(density: CalinoEventDensity) = putString(EventDensityKey, density.name)

    override fun loadShowWeekNumbers(): Boolean = prefs.getBoolean(ShowWeekNumbersKey, true)
    override fun saveShowWeekNumbers(show: Boolean) = putBoolean(ShowWeekNumbersKey, show)

    override fun loadSecondaryZone(): String? = name(SecondaryZoneKey)
        ?.takeIf { runCatching { java.time.ZoneId.of(it) }.isSuccess }
    override fun saveSecondaryZone(zoneId: String?) {
        if (zoneId == null) prefs.edit().remove(SecondaryZoneKey).apply() else putString(SecondaryZoneKey, zoneId)
    }

    override fun loadDefaultView(): CalinoDefaultView = CalinoDefaultView.fromName(name(DefaultViewKey))
    override fun saveDefaultView(view: CalinoDefaultView) = putString(DefaultViewKey, view.name)
    override fun loadRangeMode(profile: CalinoRangeProfile): CalinoRangeMode =
        CalinoRangeMode.fromName(name("${RangeModeKey}_${profile.name}") ?: name(RangeModeKey))
    override fun saveRangeMode(profile: CalinoRangeProfile, mode: CalinoRangeMode) =
        putString("${RangeModeKey}_${profile.name}", mode.name)

    override fun loadDefaultDuration(): CalinoDefaultDuration =
        CalinoDefaultDuration.fromName(name(DefaultDurationKey))
    override fun saveDefaultDuration(duration: CalinoDefaultDuration) =
        putString(DefaultDurationKey, duration.name)

    override fun loadDefaultReminder(): CalinoDefaultReminder =
        CalinoDefaultReminder.fromName(name(DefaultReminderKey))
    override fun saveDefaultReminder(reminder: CalinoDefaultReminder) =
        putString(DefaultReminderKey, reminder.name)

    override fun loadHideCompletedTasks(): Boolean = prefs.getBoolean(HideCompletedTasksKey, false)
    override fun saveHideCompletedTasks(hide: Boolean) = putBoolean(HideCompletedTasksKey, hide)

    internal fun loadTaskGrouping(): TaskGrouping =
        TaskGrouping.entries.firstOrNull { it.name == name("task_grouping") } ?: TaskGrouping.DueDate

    internal fun saveTaskGrouping(grouping: TaskGrouping) = putString("task_grouping", grouping.name)

    override fun loadWidgetLookAhead(): WidgetLookAhead = WidgetLookAhead.fromName(name(WidgetLookAheadKey))
    override fun saveWidgetLookAhead(lookAhead: WidgetLookAhead) = putString(WidgetLookAheadKey, lookAhead.name)

    override fun loadWidgetEarlierToday(): WidgetEarlierToday = WidgetEarlierToday.fromName(name(WidgetEarlierTodayKey))
    override fun saveWidgetEarlierToday(earlier: WidgetEarlierToday) = putString(WidgetEarlierTodayKey, earlier.name)

    override fun loadWidgetBackgroundOpacity(): Int =
        prefs.getInt(WidgetBackgroundOpacityKey, DEFAULT_WIDGET_BACKGROUND_OPACITY).coerceIn(0, 100)

    override fun saveWidgetBackgroundOpacity(percent: Int) =
        prefs.edit().putInt(WidgetBackgroundOpacityKey, percent.coerceIn(0, 100)).apply()

    override fun loadWidgetWallpaperBlur(): Boolean = prefs.getBoolean(WidgetWallpaperBlurKey, false)
    override fun saveWidgetWallpaperBlur(enabled: Boolean) = putBoolean(WidgetWallpaperBlurKey, enabled)

    override fun loadWidgetOutline(): Boolean = prefs.getBoolean(WidgetOutlineKey, false)
    override fun saveWidgetOutline(show: Boolean) = putBoolean(WidgetOutlineKey, show)

    override fun loadShowEndTimes(): Boolean = prefs.getBoolean(ShowEndTimesKey, true)
    override fun loadRangeMultiDayEventsInHeader(): Boolean = prefs.getBoolean(RangeMultiDayEventsInHeaderKey, true)
    override fun saveRangeMultiDayEventsInHeader(enabled: Boolean) = putBoolean(RangeMultiDayEventsInHeaderKey, enabled)
    override fun saveShowEndTimes(show: Boolean) = putBoolean(ShowEndTimesKey, show)

    override fun loadShowLocations(): Boolean = prefs.getBoolean(ShowLocationsKey, true)
    override fun saveShowLocations(show: Boolean) = putBoolean(ShowLocationsKey, show)
    override fun loadShowListCountdowns(): Boolean = prefs.getBoolean(ShowListCountdownsKey, true)
    override fun saveShowListCountdowns(show: Boolean) = putBoolean(ShowListCountdownsKey, show)
    override fun loadShowCardCountdowns(): Boolean = prefs.getBoolean(ShowCardCountdownsKey, true)
    override fun saveShowCardCountdowns(show: Boolean) = putBoolean(ShowCardCountdownsKey, show)
    override fun loadEventSyncRange(): CalinoEventSyncRange =
        CalinoEventSyncRange.fromName(name(EventSyncRangeKey))
    override fun saveEventSyncRange(range: CalinoEventSyncRange) = putString(EventSyncRangeKey, range.name)
    override fun loadJournalEnabled(): Boolean = prefs.getBoolean(JournalEnabledKey, false)
    override fun saveJournalEnabled(enabled: Boolean) = putBoolean(JournalEnabledKey, enabled)
    override fun loadContactsEnabled(): Boolean = prefs.getBoolean(ContactsEnabledKey, false)
    override fun saveContactsEnabled(enabled: Boolean) = putBoolean(ContactsEnabledKey, enabled)
    override fun loadEventRemindersEnabled(): Boolean = prefs.getBoolean(EventRemindersKey, true)
    override fun saveEventRemindersEnabled(enabled: Boolean) = putBoolean(EventRemindersKey, enabled)
    override fun loadTaskRemindersEnabled(): Boolean = prefs.getBoolean(TaskRemindersKey, true)
    override fun saveTaskRemindersEnabled(enabled: Boolean) = putBoolean(TaskRemindersKey, enabled)
    override fun loadTaskNagCadence(): TaskNagCadence =
        TaskNagCadence.entries.firstOrNull { it.name == prefs.getString(TaskNagCadenceKey, null) }
            ?: TaskNagCadence.Daily
    override fun saveTaskNagCadence(cadence: TaskNagCadence) = putString(TaskNagCadenceKey, cadence.name)
    override fun loadProviderRemindersEnabled(): Boolean = prefs.getBoolean(ProviderRemindersKey, false)
    override fun saveProviderRemindersEnabled(enabled: Boolean) = putBoolean(ProviderRemindersKey, enabled)
    // Copied on the way out: SharedPreferences hands back the live stored set,
    // and holding on to it is documented as undefined behaviour.
    override fun loadProjectedCalendarIds(): Set<String> =
        prefs.getStringSet(ProjectedCalendarsKey, emptySet()).orEmpty().toSet()
    override fun saveProjectedCalendarIds(ids: Set<String>) {
        prefs.edit().putStringSet(ProjectedCalendarsKey, ids).apply()
    }
    override fun loadImportedCalendarIds(): Set<String> =
        prefs.getStringSet(ImportedCalendarsKey, emptySet()).orEmpty().toSet()
    override fun saveImportedCalendarIds(ids: Set<String>) {
        prefs.edit().putStringSet(ImportedCalendarsKey, ids).apply()
    }
    override fun loadImportedReminderCalendarIds(): Set<String> =
        prefs.getStringSet(ImportedReminderCalendarsKey, emptySet()).orEmpty().toSet()
    override fun saveImportedReminderCalendarIds(ids: Set<String>) {
        prefs.edit().putStringSet(ImportedReminderCalendarsKey, ids).apply()
    }
    override fun loadWritableImportedCalendarIds(): Set<String> =
        prefs.getStringSet(WritableImportedCalendarsKey, emptySet()).orEmpty().toSet()
    override fun hasWritableImportedCalendarPreference(): Boolean =
        prefs.contains(WritableImportedCalendarsKey)
    override fun saveWritableImportedCalendarIds(ids: Set<String>) {
        prefs.edit().putStringSet(WritableImportedCalendarsKey, ids).apply()
    }
    override fun loadSidebarCalendarExpanded(): Boolean = prefs.getBoolean(SidebarCalendarExpandedKey, false)
    override fun saveSidebarCalendarExpanded(expanded: Boolean) = putBoolean(SidebarCalendarExpandedKey, expanded)
    override fun loadDayTasksExpanded(): Boolean = prefs.getBoolean(DayTasksExpandedKey, true)
    override fun saveDayTasksExpanded(expanded: Boolean) = putBoolean(DayTasksExpandedKey, expanded)
    override fun loadUserCategories(): List<String> = decodeCategoryNames(name(UserCategoriesKey))
    override fun saveUserCategories(names: List<String>) = putString(UserCategoriesKey, encodeCategoryNames(names))
    // One query per line: the search field is single-line, so no entry contains a newline.
    override fun loadRecentSearches(): List<String> = decodeCategoryNames(name(RecentSearchesKey))
    override fun saveRecentSearches(queries: List<String>) = putString(RecentSearchesKey, encodeCategoryNames(queries))
    override fun loadAutoCategoryRules(): List<AutoCategoryRule> =
        decodeAutoCategoryRules(name(AutoCategoryRulesKey))
    override fun saveAutoCategoryRules(rules: List<AutoCategoryRule>) =
        putString(AutoCategoryRulesKey, encodeAutoCategoryRules(rules))
    // An absent key means "never edited", so the defaults show; an empty string is an empty list.
    override fun loadCategoryStyleRules(): List<CategoryStyleRule> =
        decodeCategoryStyleRules(name(CategoryStyleRulesKey))
    override fun saveCategoryStyleRules(rules: List<CategoryStyleRule>) =
        putString(CategoryStyleRulesKey, encodeCategoryStyleRules(rules))
    override fun loadNotificationPromptShown(): Boolean = prefs.getBoolean(NotificationPromptKey, false)
    override fun saveNotificationPromptShown(shown: Boolean) = putBoolean(NotificationPromptKey, shown)
    override fun loadSettingsSyncEnabled(): Boolean = prefs.getBoolean(SettingsSyncEnabledKey, false)
    override fun saveSettingsSyncEnabled(enabled: Boolean) = putBoolean(SettingsSyncEnabledKey, enabled)
    override fun loadSettingsSyncPulledAt(): Long = prefs.getLong(SettingsSyncPulledAtKey, 0L)
    override fun saveSettingsSyncPulledAt(millis: Long) = prefs.edit().putLong(SettingsSyncPulledAtKey, millis).apply()
    override fun loadSettingsSyncChangedAt(): Long = prefs.getLong(SettingsSyncChangedAtKey, 0L)
    override fun saveSettingsSyncChangedAt(millis: Long) = prefs.edit().putLong(SettingsSyncChangedAtKey, millis).apply()
    override fun loadSettingsSyncCollection(): String? = name(SettingsSyncCollectionKey)
    override fun saveSettingsSyncCollection(url: String?) =
        if (url == null) prefs.edit().remove(SettingsSyncCollectionKey).apply()
        else putString(SettingsSyncCollectionKey, url)

    private companion object {
        const val ThemeChoiceKey = "theme_choice"
        const val DisplaySizeKey = "display_size"
        const val MonthTwoLineTitlesKey = "month_two_line_titles"
        const val ExitOnBackKey = "exit_on_back"
        const val EditTasksOnTapKey = "edit_tasks_on_tap"
        const val TimeFormatKey = "time_format"
        const val ShowZoomHandleKey = "show_zoom_handle"
        const val CalendarEdgeSwipesKey = "calendar_edge_swipes"
        const val GrowDetailFromEventKey = "grow_detail_from_event"
        const val MenuPillKey = "menu_pill"
        const val PillDockedKey = "pill_docked"
        const val TourStateKey = "tour_state"
        const val SampleChoiceKey = "sample_calendar_choice"
        const val PillHiddenViewsKey = "pill_hidden_views"
        const val HiddenSampleCalendarsKey = "hidden_sample_calendars"
        const val HiddenSampleTaskCalendarsKey = "hidden_sample_task_calendars"
        const val WeekStartKey = "week_start"
        const val EventDensityKey = "event_density"
        const val ShowWeekNumbersKey = "show_week_numbers"
        const val SecondaryZoneKey = "secondary_zone"
        const val DefaultViewKey = "default_view"
        const val RangeModeKey = "range_mode"
        const val DefaultDurationKey = "default_duration"
        const val DefaultReminderKey = "default_reminder"
        const val HideCompletedTasksKey = "hide_completed_tasks"
        const val WidgetLookAheadKey = "widget_look_ahead"
        const val WidgetEarlierTodayKey = "widget_earlier_today"
        const val WidgetBackgroundOpacityKey = "widget_background_opacity"
        const val WidgetWallpaperBlurKey = "widget_wallpaper_blur"
        const val WidgetOutlineKey = "widget_outline"
        const val ShowEndTimesKey = "show_end_times"
        const val RangeMultiDayEventsInHeaderKey = "range_multi_day_events_in_header"
        const val ShowLocationsKey = "show_locations"
        const val ShowListCountdownsKey = "show_list_countdowns"
        const val ShowCardCountdownsKey = "show_card_countdowns"
        const val EventSyncRangeKey = "event_sync_range"
        const val JournalEnabledKey = "journal_enabled"
        const val ContactsEnabledKey = "contacts_enabled"
        const val EventRemindersKey = "event_reminders_enabled"
        const val TaskRemindersKey = "task_reminders_enabled"
        const val TaskNagCadenceKey = "task_nag_cadence"
        const val ProviderRemindersKey = "provider_reminders_enabled"
        const val ProjectedCalendarsKey = "projected_calendar_ids"
        const val ImportedCalendarsKey = "imported_calendar_ids"
        const val ImportedReminderCalendarsKey = "imported_reminder_calendar_ids"
        const val WritableImportedCalendarsKey = "writable_imported_calendar_ids"
        const val SidebarCalendarExpandedKey = "sidebar_calendar_expanded"
        const val DayTasksExpandedKey = "day_tasks_expanded"
        const val NotificationPromptKey = "notification_prompt_shown"
        const val UserCategoriesKey = "user_categories"
        const val AutoCategoryRulesKey = "auto_category_rules"
        const val CategoryStyleRulesKey = "category_style_rules"
        const val SettingsSyncEnabledKey = "settings_sync_enabled"
        const val SettingsSyncPulledAtKey = "settings_sync_pulled_at"
        const val SettingsSyncChangedAtKey = "settings_sync_changed_at"
        const val SettingsSyncCollectionKey = "settings_sync_collection"
        const val RecentSearchesKey = "recent_searches"
    }
}

/**
 * Reads the stored preferences into Compose state and writes changes straight
 * back, so a choice survives both recomposition and a restart.
 */
@Composable
fun rememberCalinoPreferences(
    store: CalinoPreferenceStore,
    deviceDefaults: CalinoDeviceDefaults = CalinoDeviceDefaults.Fallback,
    /** Called when a reminder preference changes, so the schedule is re-planned. */
    onRemindersChanged: () -> Unit = {},
    /** Called when Journal or Contacts availability changes so private search can be reconciled. */
    onSearchAvailabilityChanged: (journalsEnabled: Boolean, contactsEnabled: Boolean) -> Unit = { _, _ -> },
    /**
     * Bumped when something outside this Composable rewrites the store -- in
     * practice a settings sync pulling rules from the server. The mirror has to
     * re-read, or the person would see their old colours until a restart.
     */
    settingsRevision: Int = 0,
): CalinoPreferences {
    var themeChoice by remember(store) { mutableStateOf(store.loadThemeChoice()) }
    var displaySize by remember(store) { mutableStateOf(store.loadDisplaySize()) }
    var monthTwoLineTitles by remember(store) { mutableStateOf(store.loadMonthTwoLineTitles()) }
    var exitOnBack by remember(store) { mutableStateOf(store.loadExitOnBack()) }
    var editTasksOnTap by remember(store) { mutableStateOf(store.loadEditTasksOnTap()) }
    var timeFormatChoice by remember(store) { mutableStateOf(store.loadTimeFormat()) }
    var showZoomHandle by remember(store) { mutableStateOf(store.loadShowZoomHandle()) }
    var calendarEdgeSwipes by remember(store) { mutableStateOf(store.loadCalendarEdgeSwipes()) }
    var growDetailFromEvent by remember(store) { mutableStateOf(store.loadGrowDetailFromEvent()) }
    var menuPill by remember(store) { mutableStateOf(store.loadMenuPill()) }
    var pillDocked by remember(store) { mutableStateOf(store.loadPillDocked()) }
    var tourState by remember(store) { mutableStateOf(store.loadTourState()) }
    var sampleChoice by remember(store) { mutableStateOf(store.loadSampleChoice()) }
    var pillHiddenViews by remember(store) { mutableStateOf(store.loadPillHiddenViews()) }
    var hiddenSampleCalendars by remember(store) { mutableStateOf(store.loadHiddenSampleCalendars()) }
    var hiddenSampleTaskCalendars by remember(store) { mutableStateOf(store.loadHiddenSampleTaskCalendars()) }
    var weekStartChoice by remember(store) { mutableStateOf(store.loadWeekStart()) }
    var eventDensity by remember(store) { mutableStateOf(store.loadEventDensity()) }
    var showWeekNumbers by remember(store) { mutableStateOf(store.loadShowWeekNumbers()) }
    var secondaryZoneId by remember(store) { mutableStateOf(store.loadSecondaryZone()) }
    var defaultView by remember(store) { mutableStateOf(store.loadDefaultView()) }
    val rangeProfile = rangeProfileFor(deviceDefaults)
    var rangeMode by remember(store, rangeProfile) { mutableStateOf(store.loadRangeMode(rangeProfile)) }
    var defaultDuration by remember(store) { mutableStateOf(store.loadDefaultDuration()) }
    var defaultReminder by remember(store) { mutableStateOf(store.loadDefaultReminder()) }
    var hideCompletedTasks by remember(store) { mutableStateOf(store.loadHideCompletedTasks()) }
    var widgetLookAhead by remember(store) { mutableStateOf(store.loadWidgetLookAhead()) }
    var widgetEarlierToday by remember(store) { mutableStateOf(store.loadWidgetEarlierToday()) }
    var widgetBackgroundOpacity by remember(store) { mutableIntStateOf(store.loadWidgetBackgroundOpacity()) }
    var widgetWallpaperBlur by remember(store) { mutableStateOf(store.loadWidgetWallpaperBlur()) }
    var widgetOutline by remember(store) { mutableStateOf(store.loadWidgetOutline()) }
    // A widget setting has to reach widgets that are already on the home screen.
    // They hold a Glance session open and do not re-read preferences on their own,
    // so a change redraws them here rather than waiting for the next sync.
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val widgetScope = androidx.compose.runtime.rememberCoroutineScope()
    var showEndTimes by remember(store) { mutableStateOf(store.loadShowEndTimes()) }
    var rangeMultiDayEventsInHeader by remember(store) { mutableStateOf(store.loadRangeMultiDayEventsInHeader()) }
    var showLocations by remember(store) { mutableStateOf(store.loadShowLocations()) }
    var showListCountdowns by remember(store) { mutableStateOf(store.loadShowListCountdowns()) }
    var showCardCountdowns by remember(store) { mutableStateOf(store.loadShowCardCountdowns()) }
    var eventSyncRange by remember(store) { mutableStateOf(store.loadEventSyncRange()) }
    var journalEnabled by remember(store) { mutableStateOf(store.loadJournalEnabled()) }
    var settingsSyncEnabled by remember(store) { mutableStateOf(store.loadSettingsSyncEnabled()) }
    var contactsEnabled by remember(store) { mutableStateOf(store.loadContactsEnabled()) }
    var eventRemindersEnabled by remember(store) { mutableStateOf(store.loadEventRemindersEnabled()) }
    var taskRemindersEnabled by remember(store) { mutableStateOf(store.loadTaskRemindersEnabled()) }
    var taskNagCadence by remember(store) { mutableStateOf(store.loadTaskNagCadence()) }
    var providerRemindersEnabled by remember(store) { mutableStateOf(store.loadProviderRemindersEnabled()) }
    var sidebarCalendarExpanded by remember(store) { mutableStateOf(store.loadSidebarCalendarExpanded()) }
    var dayTasksExpanded by remember(store) { mutableStateOf(store.loadDayTasksExpanded()) }
    var userCategories by remember(store) { mutableStateOf(store.loadUserCategories()) }
    var autoCategoryRules by remember(store) { mutableStateOf(store.loadAutoCategoryRules()) }
    var categoryStyleRules by remember(store) { mutableStateOf(store.loadCategoryStyleRules()) }
    // Declared after the state it writes: a sync that pulled new rules has to
    // show them without a restart, and the mirror is the only thing holding them.
    LaunchedEffect(settingsRevision) {
        if (settingsRevision > 0) {
            categoryStyleRules = store.loadCategoryStyleRules()
            settingsSyncEnabled = store.loadSettingsSyncEnabled()
        }
    }

    var recentSearches by remember(store) { mutableStateOf(store.loadRecentSearches()) }
    return CalinoPreferences(
        themeChoice = themeChoice,
        setThemeChoice = { value -> themeChoice = value; store.saveThemeChoice(value) },
        displaySize = displaySize,
        setDisplaySize = { value -> displaySize = value; store.saveDisplaySize(value) },
        monthTwoLineTitles = monthTwoLineTitles,
        exitOnBack = exitOnBack,
        editTasksOnTap = editTasksOnTap,
        setMonthTwoLineTitles = { value -> monthTwoLineTitles = value; store.saveMonthTwoLineTitles(value) },
        setExitOnBack = { value -> exitOnBack = value; store.saveExitOnBack(value) },
        setEditTasksOnTap = { value -> editTasksOnTap = value; store.saveEditTasksOnTap(value) },
        timeFormat = timeFormatChoice.resolved(deviceDefaults.timeFormat),
        timeFormatChoice = timeFormatChoice,
        setTimeFormat = { value -> timeFormatChoice = value; store.saveTimeFormat(value) },
        showZoomHandle = showZoomHandle,
        setShowZoomHandle = { value -> showZoomHandle = value; store.saveShowZoomHandle(value) },
        calendarEdgeSwipes = calendarEdgeSwipes,
        setCalendarEdgeSwipes = { value -> calendarEdgeSwipes = value; store.saveCalendarEdgeSwipes(value) },
        growDetailFromEvent = growDetailFromEvent,
        setGrowDetailFromEvent = { value -> growDetailFromEvent = value; store.saveGrowDetailFromEvent(value) },
        menuPill = menuPill,
        setMenuPill = { value -> menuPill = value; store.saveMenuPill(value) },
        pillDocked = pillDocked,
        setPillDocked = { value -> pillDocked = value; store.savePillDocked(value) },
        tourState = tourState,
        setTourState = { value -> tourState = value; store.saveTourState(value) },
        sampleChoice = sampleChoice,
        setSampleChoice = { value -> sampleChoice = value; store.saveSampleChoice(value) },
        hiddenSampleCalendars = hiddenSampleCalendars,
        setSampleCalendarHidden = { id, hidden ->
            hiddenSampleCalendars = if (hidden) hiddenSampleCalendars + id else hiddenSampleCalendars - id
            store.saveHiddenSampleCalendars(hiddenSampleCalendars)
        },
        hiddenSampleTaskCalendars = hiddenSampleTaskCalendars,
        setSampleTaskCalendarHidden = { id, hidden ->
            hiddenSampleTaskCalendars = if (hidden) hiddenSampleTaskCalendars + id else hiddenSampleTaskCalendars - id
            store.saveHiddenSampleTaskCalendars(hiddenSampleTaskCalendars)
        },
        pillHiddenViews = pillHiddenViews,
        setPillViewHidden = { name, hidden ->
            pillHiddenViews = if (hidden) pillHiddenViews + name else pillHiddenViews - name
            store.savePillHiddenViews(pillHiddenViews)
        },
        weekStart = weekStartChoice.resolved(deviceDefaults.weekStart),
        weekStartChoice = weekStartChoice,
        setWeekStart = { value -> weekStartChoice = value; store.saveWeekStart(value) },
        eventDensity = eventDensity,
        setEventDensity = { value -> eventDensity = value; store.saveEventDensity(value) },
        showWeekNumbers = showWeekNumbers,
        setShowWeekNumbers = { value -> showWeekNumbers = value; store.saveShowWeekNumbers(value) },
        secondaryZoneId = secondaryZoneId,
        setSecondaryZoneId = { value -> secondaryZoneId = value; store.saveSecondaryZone(value) },
        defaultView = defaultView,
        setDefaultView = { value -> defaultView = value; store.saveDefaultView(value) },
        rangeMode = rangeMode,
        setRangeMode = { value -> rangeMode = value; store.saveRangeMode(rangeProfile, value) },
        defaultDuration = defaultDuration,
        setDefaultDuration = { value -> defaultDuration = value; store.saveDefaultDuration(value) },
        defaultReminder = defaultReminder,
        setDefaultReminder = { value -> defaultReminder = value; store.saveDefaultReminder(value) },
        hideCompletedTasks = hideCompletedTasks,
        setHideCompletedTasks = { value -> hideCompletedTasks = value; store.saveHideCompletedTasks(value) },
        widgetLookAhead = widgetLookAhead,
        setWidgetLookAhead = { value ->
            widgetLookAhead = value
            store.saveWidgetLookAhead(value)
            widgetScope.launch { calino.malinov.ski.widget.CalinoWidgets.update(appContext) }
        },
        widgetEarlierToday = widgetEarlierToday,
        setWidgetEarlierToday = { value ->
            widgetEarlierToday = value
            store.saveWidgetEarlierToday(value)
            widgetScope.launch { calino.malinov.ski.widget.CalinoWidgets.update(appContext) }
        },
        widgetBackgroundOpacity = widgetBackgroundOpacity,
        setWidgetBackgroundOpacity = { value ->
            val percent = value.coerceIn(0, 100)
            if (percent != widgetBackgroundOpacity) {
                widgetBackgroundOpacity = percent
                store.saveWidgetBackgroundOpacity(percent)
                widgetScope.launch { calino.malinov.ski.widget.CalinoWidgets.update(appContext) }
            }
        },
        widgetWallpaperBlur = widgetWallpaperBlur,
        setWidgetWallpaperBlur = { enabled ->
            if (enabled != widgetWallpaperBlur) {
                widgetWallpaperBlur = enabled
                store.saveWidgetWallpaperBlur(enabled)
                widgetScope.launch { calino.malinov.ski.widget.CalinoWidgets.update(appContext) }
            }
        },
        widgetOutline = widgetOutline,
        setWidgetOutline = { value ->
            widgetOutline = value
            store.saveWidgetOutline(value)
            widgetScope.launch { calino.malinov.ski.widget.CalinoWidgets.update(appContext) }
        },
        showEndTimes = showEndTimes,
        rangeMultiDayEventsInHeader = rangeMultiDayEventsInHeader,
        setRangeMultiDayEventsInHeader = { value -> rangeMultiDayEventsInHeader = value; store.saveRangeMultiDayEventsInHeader(value) },
        setShowEndTimes = { value -> showEndTimes = value; store.saveShowEndTimes(value) },
        showLocations = showLocations,
        setShowLocations = { value -> showLocations = value; store.saveShowLocations(value) },
        showListCountdowns = showListCountdowns,
        setShowListCountdowns = { value -> showListCountdowns = value; store.saveShowListCountdowns(value) },
        showCardCountdowns = showCardCountdowns,
        setShowCardCountdowns = { value -> showCardCountdowns = value; store.saveShowCardCountdowns(value) },
        eventSyncRange = eventSyncRange,
        setEventSyncRange = { value -> eventSyncRange = value; store.saveEventSyncRange(value) },
        journalEnabled = journalEnabled,
        setJournalEnabled = { value ->
            journalEnabled = value
            store.saveJournalEnabled(value)
            onSearchAvailabilityChanged(value, contactsEnabled)
        },
        contactsEnabled = contactsEnabled,
        setContactsEnabled = { value ->
            contactsEnabled = value
            store.saveContactsEnabled(value)
            onSearchAvailabilityChanged(journalEnabled, value)
        },
        eventRemindersEnabled = eventRemindersEnabled,
        setEventRemindersEnabled = { value ->
            eventRemindersEnabled = value
            store.saveEventRemindersEnabled(value)
            onRemindersChanged()
        },
        taskRemindersEnabled = taskRemindersEnabled,
        setTaskRemindersEnabled = { value ->
            taskRemindersEnabled = value
            store.saveTaskRemindersEnabled(value)
            onRemindersChanged()
        },
        taskNagCadence = taskNagCadence,
        setTaskNagCadence = { value ->
            taskNagCadence = value
            store.saveTaskNagCadence(value)
            onRemindersChanged()
        },
        providerRemindersEnabled = providerRemindersEnabled,
        setProviderRemindersEnabled = { value ->
            providerRemindersEnabled = value
            store.saveProviderRemindersEnabled(value)
            onRemindersChanged()
        },
        sidebarCalendarExpanded = sidebarCalendarExpanded,
        setSidebarCalendarExpanded = { value ->
            sidebarCalendarExpanded = value
            store.saveSidebarCalendarExpanded(value)
        },
        dayTasksExpanded = dayTasksExpanded,
        setDayTasksExpanded = { value ->
            dayTasksExpanded = value
            store.saveDayTasksExpanded(value)
        },
        userCategories = userCategories,
        setUserCategories = { value -> userCategories = value; store.saveUserCategories(value) },
        autoCategoryRules = autoCategoryRules,
        setAutoCategoryRules = { value -> autoCategoryRules = value; store.saveAutoCategoryRules(value) },
        categoryStyleRules = categoryStyleRules,
        setCategoryStyleRules = { value ->
            categoryStyleRules = value
            store.saveCategoryStyleRules(value)
            // A local edit is what a push is for; the timestamp is the only
            // thing the conflict rule needs to know about it.
            store.saveSettingsSyncChangedAt(System.currentTimeMillis())
        },
        settingsSyncEnabled = settingsSyncEnabled,
        setSettingsSyncEnabled = { value ->
            settingsSyncEnabled = value
            store.saveSettingsSyncEnabled(value)
        },
        recentSearches = recentSearches,
        rememberSearch = { query ->
            val next = withRecentSearch(recentSearches, query)
            if (next != recentSearches) { recentSearches = next; store.saveRecentSearches(next) }
        },
        clearRecentSearches = { recentSearches = emptyList(); store.saveRecentSearches(emptyList()) },
    )
}
