package calino.malinov.ski.ui.home

import android.os.Build
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.platform.LocalContext
import calino.malinov.ski.R
import calino.malinov.ski.util.localizedDateFormatter
import calino.malinov.ski.util.LocalCalinoLocale
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import android.os.SystemClock
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.data.model.lastCoveredDate
import calino.malinov.ski.data.model.occurrenceStartCovering
import calino.malinov.ski.data.model.placementDate
import calino.malinov.ski.data.model.spanLengthDays
import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.data.model.CategoryAppearance
import calino.malinov.ski.ui.components.AbsentParentRow
import calino.malinov.ski.ui.components.CategoryStyledText
import calino.malinov.ski.ui.components.cardFill
import calino.malinov.ski.ui.components.categoryEdge
import calino.malinov.ski.ui.components.categoryTexture
import calino.malinov.ski.ui.components.rememberCategoryAppearance
import calino.malinov.ski.ui.components.AllDayBand
import calino.malinov.ski.ui.components.calinoSurfaceOrigin
import calino.malinov.ski.ui.components.AllDayBandDensity
import calino.malinov.ski.ui.components.taskNestIndent
import calino.malinov.ski.state.LocalTaskLookup
import calino.malinov.ski.state.TaskListRow
import calino.malinov.ski.state.nestWithinList
import calino.malinov.ski.data.model.JournalEntry
import calino.malinov.ski.data.model.occursOn
import calino.malinov.ski.data.repository.CalinoRepository
import calino.malinov.ski.data.repository.FixtureRepository
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.design.CalinoPalette
import calino.malinov.ski.design.CalinoMotion
import calino.malinov.ski.design.CalinoShapes
import calino.malinov.ski.design.CalinoSpacing
import calino.malinov.ski.design.CalinoTypography
import calino.malinov.ski.design.eventTint
import calino.malinov.ski.qa.shouldExpandFromDayRail
import calino.malinov.ski.qa.timelineCreateMinute
import calino.malinov.ski.qa.edgeScrollDirection
import calino.malinov.ski.qa.timelineScaleAfterPinch
import calino.malinov.ski.qa.zoomSettleLevel
import calino.malinov.ski.qa.calendarTransitionFrame
import calino.malinov.ski.qa.monthRowHingeOffset
import calino.malinov.ski.qa.monthRowReveal
import calino.malinov.ski.qa.monthSelectorMorphProgress
import calino.malinov.ski.qa.monthUnfoldPhase
import calino.malinov.ski.qa.monthCanvasVisibleDuringWeekPreview
import calino.malinov.ski.util.CalinoDefaultView
import calino.malinov.ski.state.SampleClock
import calino.malinov.ski.state.LocalCalinoNow
import calino.malinov.ski.state.LocalCalinoPreferences
import calino.malinov.ski.state.LocalTimeFormat
import calino.malinov.ski.state.BookPostureSplitMinWidthDp
import calino.malinov.ski.state.LocalFoldPosture
import calino.malinov.ski.state.LocalHingeOpenness
import calino.malinov.ski.state.foldSplitProgress
import calino.malinov.ski.state.SplitPaneWidthDp
import calino.malinov.ski.state.calinoLayoutSpec
import calino.malinov.ski.state.openTasksDueOn
import calino.malinov.ski.state.tasksDueOn
import calino.malinov.ski.util.EventDateIndex
import calino.malinov.ski.util.sortAgendaEvents
import calino.malinov.ski.ui.components.CalinoIcon
import calino.malinov.ski.ui.components.CalinoIcons
import calino.malinov.ski.ui.components.TimelineNowMarker
import calino.malinov.ski.ui.components.CalinoMonthHeading
import calino.malinov.ski.ui.components.rememberMonthYearPicker
import calino.malinov.ski.ui.components.eventDescription
import calino.malinov.ski.ui.components.MenuButton
import calino.malinov.ski.ui.components.TaskRow
import calino.malinov.ski.ui.components.calinoPressable
import calino.malinov.ski.ui.components.calinoLongPressDrag
import calino.malinov.ski.state.LocalCalinoTour
import calino.malinov.ski.state.TourEvent
import calino.malinov.ski.ui.components.SplitDayPaneState
import calino.malinov.ski.ui.components.DayPaneDivider
import calino.malinov.ski.ui.components.animatedDayPaneWidth
import calino.malinov.ski.ui.surfaces.DayPane
import calino.malinov.ski.ui.surfaces.TaskActionMenu
import calino.malinov.ski.ui.surfaces.TaskMenuAction
import calino.malinov.ski.ui.surfaces.EventActionMenu
import calino.malinov.ski.ui.surfaces.EventMenuAction
import calino.malinov.ski.util.CalinoTimeFormat
import calino.malinov.ski.util.CalinoEventDensity
import calino.malinov.ski.util.CalinoWeekStart
import calino.malinov.ski.util.DayRailSlot
import calino.malinov.ski.util.formatCalinoDuration
import calino.malinov.ski.util.layoutAllDayBand
import calino.malinov.ski.util.resolveAllDaySpans
import calino.malinov.ski.util.WashKind
import calino.malinov.ski.util.gridStart
import calino.malinov.ski.util.isoWeekNumber
import calino.malinov.ski.util.monthWashPlan
import calino.malinov.ski.util.layoutDayRail
import calino.malinov.ski.util.eventOnDayRail
import calino.malinov.ski.util.leadingCells
import calino.malinov.ski.util.startOfWeek
import calino.malinov.ski.util.weekdayColumn
import calino.malinov.ski.util.weekdayLetters
import calino.malinov.ski.util.weekendColumns
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

/**
 * The fixed origin for pager page arithmetic.
 *
 * Deliberately *not* "today". Page indices are offsets from this date, so it
 * has to be a constant: were it to advance at midnight, every mounted pager
 * would silently renumber its pages under the user. Today lives in
 * [LocalCalinoNow].
 */
private val PagerEpoch = LocalDate.of(2026, 5, 18)
private const val DaytimeScrollHour = 9
private const val TimelineBaseHourHeightDp = 62f
private const val TimelineMinScale = .65f
private const val TimelineMaxScale = 1.8f

/**
 * Smallest relative width change that counts as a fold rather than as insets
 * moving. Four percent is well under a hinge and well over a status bar.
 */
private const val MinFoldMorphRatio = .04f
private const val DayPagerCenter = 100_000
internal const val DayPagerPageCount = DayPagerCenter * 2 + 1
private const val WeekPagerCenter = 10_000
private const val WeekPagerPageCount = WeekPagerCenter * 2 + 1
internal const val MonthPagerCenter = 10_000
internal const val MonthPagerPageCount = MonthPagerCenter * 2 + 1
// Retained by the deprecated compatibility month renderer below. The active
// calendar path uses StaticMonthGrid and does not use these crossfade bounds.
private const val CompactMonthRowPlaceholderThreshold = .62f
private const val CollapsedMonthRowThreshold = .92f
private const val CompactMonthRowCrossfadeHalfWidth = .06f
private const val CollapsedMonthRowCrossfadeHalfWidth = .06f
private const val MonthEndpointBlendStart = .10f
private const val MonthEndpointBlendEnd = .18f

/** Month event chips become direct targets only at the fully detailed level. */
internal fun monthEventsOwnInput(zoom: Float): Boolean = zoom >= 1.5f


/**
 * Geometry shared by the compact month endpoint and its interactive pager.
 * Keeping these values together prevents the ownership handoff from moving
 * the selected week by a few pixels when the pager becomes visible.
 */
private object CompactWeekMetrics {
    val Height = 80.dp
    val HorizontalPadding = 14.dp
    val VerticalPadding = 7.dp
    val PillHeight = 58.dp
    val PillHorizontalPadding = 3.dp
    val PillRadius = 14.dp

    /**
     * The rail down the left of the grid that carries the week numbers.
     *
     * It lives here rather than with the month renderer because the compact
     * week endpoint has to reserve exactly the same rail: the morph blends the
     * two geometries frame by frame, and a gutter present in one endpoint but
     * not the other would slide every cell sideways as the grid opens.
     */
    val WeekGutterWidth = 22.dp
}

/**
 * The space the zoom handle takes between the calendar and the day surface.
 * Its touch lane stays at [ZoomHandleTouchHeight] and overflows this band, so
 * halving the painted bar did not halve what a finger has to hit.
 */
private val ZoomHandleHeight = 22.dp

private val ZoomHandleTouchHeight = 44.dp

/**
 * How far the day rail reaches up behind the compact strip and the zoom
 * handle: the whole of both, so the glass starts at the very top of the strip
 * rather than partway down the dates. It changes only with the pull-bar
 * setting, never during a zoom drag, so the overlap stays out of that measure
 * pass.
 */
private fun compactLaneOverlap(handleHeight: Dp) = CompactWeekMetrics.Height + handleHeight

/** The height over which the lane's scrim dissolves into the rail below it. */
private val CompactLaneSoftEdge = 10.dp

private data class BoundaryPagerSnapshot(
    val compactBoundaryDay: LocalDate?,
    val blockedBoundaryDay: LocalDate?,
    val committedEpochDay: Long,
    val dayInProgress: Boolean,
    val dayCurrentPage: Int,
    val dayTargetPage: Int,
    val daySettledPage: Int,
    /**
     * Whether the day pager is resting on a whole page.
     *
     * Between a drag ending and its fling starting, the pager reports
     * `isScrollInProgress == false` with [dayTargetPage] collapsed back onto
     * [dayCurrentPage] for a single snapshot, which is indistinguishable from a
     * cancelled drag by page numbers alone. It is not indistinguishable by
     * position: a real settle sits on a whole page, and that gap is mid-page.
     */
    val dayAtRestOnPage: Boolean,
    val monthInProgress: Boolean,
    val monthSettledPage: Int,
)

private data class WeekPreviewSuppression(
    val targetPage: Int,
    val committedPage: Int,
    val boundaryDay: LocalDate,
    val generation: Long,
    val cancelled: Boolean = false,
)

/**
 * The two days the add pill's label is between: the day of the page a pager is
 * on, and the day of the neighbour its offset leans toward. Both are named at
 * once so the pill can draw them as one strip of text moved by the page, with
 * no notion of which is "current" -- at the halfway mark they swap roles and
 * nothing about the drawing changes.
 */
data class PillSwipeDays(val from: LocalDate, val to: LocalDate)

/**
 * Where a pager is, as one continuous number: page index plus the fraction it
 * is offset by. The two halves are not written in the same frame -- around the
 * halfway mark of a swipe the fraction can flip sign a frame or two before the
 * index follows it -- so anything that reads them apart sees the page jump a
 * whole step backward and then forward again. Their sum never does.
 */
/** Stands in for "no gesture is steering the label", where a page index goes. */
private const val NoSwipeBase = Int.MIN_VALUE

private fun pagePosition(pager: PagerState): Float =
    pager.currentPage + pager.currentPageOffsetFraction

internal fun dayPageFor(date: LocalDate): Int =
    (DayPagerCenter.toLong() + date.toEpochDay() - PagerEpoch.toEpochDay())
        .coerceIn(0L, (DayPagerPageCount - 1).toLong())
        .toInt()

internal fun dateForDayPage(page: Int): LocalDate =
    PagerEpoch.plusDays((page - DayPagerCenter).toLong())

/**
 * Maps live day-pager travel onto the compact row's visible selector column.
 *
 * This is the mapping for a surface whose row does *not* move under the pill --
 * the month grid and the compact month row, which pick their own row and keep a
 * Sunday/Monday wrap inside it. The week strip pages a whole week's width during
 * the same gesture, so it binds its pill to the day each page is showing rather
 * than to travel measured in a week that is itself moving.
 */
internal fun selectorColumnForDayTravel(selectedColumn: Int, liveOffset: Float): Float {
    val continuousColumn = selectedColumn - liveOffset
    val lower = floor(continuousColumn).toInt()
    val fraction = continuousColumn - floor(continuousColumn)
    val lowerColumn = Math.floorMod(lower, 7)
    return if (lowerColumn == 6 && fraction > .001f) {
        6f * (1f - fraction)
    } else {
        lowerColumn + fraction
    }
}

/**
 * Where the expanded month grid's selection pill sits during day travel.
 *
 * The compact row has one week to work with, so a Sunday/Monday crossing there
 * has nowhere to go but back across the row. The open grid shows the
 * destination week already, and dragging the pill the long way past five days
 * it never visits reads as a mistake. Here the crossing leaves through the edge
 * it is heading for and the next week's pill arrives through the opposite edge,
 * each carrying the alpha of how far the crossing has come.
 */
/**
 * A committed single-day move that leaves one edge of the grid's week and
 * arrives at the opposite edge of the next.
 */
/**
 * Paging to another month, as opposed to a day or week step that happens to
 * cross into one. The open grid fades the marker with its pages instead, so
 * the strip's pill has no travel to show for it either.
 */
internal fun isSelectorMonthJump(from: LocalDate, to: LocalDate): Boolean =
    abs(to.toEpochDay() - from.toEpochDay()) > 7L && YearMonth.from(from) != YearMonth.from(to)

internal data class MonthSelectorCrossing(
    val from: LocalDate,
    val to: LocalDate,
    val progress: Float,
)

internal data class MonthSelectorPlacement(
    val row: Int,
    val column: Float,
    val alpha: Float,
)

/**
 * A pill for the cell [cell] of a grid holding [rows] weeks, nudged [offset]
 * columns past its own. Cells outside the page are simply not drawn.
 */
internal fun monthSelectorPlacementAt(
    cell: Int,
    offset: Float,
    alpha: Float,
    rows: Int,
): MonthSelectorPlacement? {
    if (cell < 0 || cell >= rows * 7) return null
    return MonthSelectorPlacement(
        Math.floorDiv(cell, 7),
        Math.floorMod(cell, 7) + offset,
        alpha,
    )
}

internal fun monthSelectorPlacements(
    selectedCell: Float,
    liveOffset: Float,
): List<MonthSelectorPlacement> {
    val continuousCell = selectedCell - liveOffset
    val lowerCell = floor(continuousCell).toInt()
    val fraction = (continuousCell - floor(continuousCell)).toFloat()
    val row = Math.floorDiv(lowerCell, 7)
    val column = Math.floorMod(lowerCell, 7)
    if (column != 6 || fraction <= .001f) {
        return listOf(MonthSelectorPlacement(row, column + fraction, 1f))
    }
    // Mid-crossing: both halves are drawn, so the week being left and the week
    // being entered each show the part of the pill that belongs to them.
    return listOf(
        MonthSelectorPlacement(row, 6f + fraction, 1f - fraction),
        MonthSelectorPlacement(row + 1, -1f + fraction, fraction),
    )
}

/**
 * The day one week-strip page is showing.
 *
 * The week being revealed shows the previewed day itself; any week merely
 * sliding past shows the committed weekday in its own week. The strip's pill is
 * this day's column, which is what keeps the indicator and the date underneath
 * it the same fact rather than two things that have to be kept in step.
 */
internal fun weekStripPageDay(
    pageWeekStart: LocalDate,
    displayedWeekDay: LocalDate,
    committedColumn: Int,
    weekStart: CalinoWeekStart,
): LocalDate = if (pageWeekStart == displayedWeekDay.startOfWeek(weekStart)) {
    displayedWeekDay
} else {
    pageWeekStart.plusDays(committedColumn.toLong())
}

/**
 * The compact pill's column, measured in the week the row is actually showing.
 *
 * [distanceInPages] is the day pager's `getOffsetDistanceInPages` from the
 * committed day's page -- target minus current, so travelling forward is
 * negative and subtracting it advances the column.
 *
 * The frame matters more than the arithmetic. Measuring this travel in the
 * *committed* day's week is correct only while that week stays under the pill;
 * a week crossing pages the row to the destination week, and the two then
 * disagree by exactly one week's worth of columns, which is the distance the
 * pill was seen to wander. Reading it against the row's own week start keeps
 * the pill and the dates beneath it the same fact on every frame, with nothing
 * retained between frames to fall out of step.
 *
 * The result is allowed one column beyond each edge so a crossing slides off
 * one side and in from the other rather than snapping.
 */
internal fun selectorColumnInRowWeek(
    committedDay: LocalDate,
    rowWeekStart: LocalDate,
    distanceInPages: Float,
): Float {
    val committedOffsetInRow = (committedDay.toEpochDay() - rowWeekStart.toEpochDay()).toFloat()
    return (committedOffsetInRow - distanceInPages).coerceIn(-1f, 7f)
}

internal fun weekPageFor(date: LocalDate, weekStart: CalinoWeekStart): Int {
    val epochWeek = PagerEpoch.startOfWeek(weekStart)
    val week = date.startOfWeek(weekStart)
    return (WeekPagerCenter + ((week.toEpochDay() - epochWeek.toEpochDay()) / 7L))
        .coerceIn(0L, (WeekPagerPageCount - 1).toLong())
        .toInt()
}

internal fun weekStartForPage(page: Int, weekStart: CalinoWeekStart): LocalDate =
    PagerEpoch.startOfWeek(weekStart).plusWeeks((page - WeekPagerCenter).toLong())

internal fun monthPageFor(month: YearMonth): Int {
    val fixtureMonth = YearMonth.from(PagerEpoch)
    return (MonthPagerCenter + (month.year - fixtureMonth.year) * 12 + month.monthValue - fixtureMonth.monthValue)
        .coerceIn(0, MonthPagerPageCount - 1)
}

internal fun monthForPage(page: Int): YearMonth =
    YearMonth.from(PagerEpoch).plusMonths((page - MonthPagerCenter).toLong())

/**
 * The native, single-surface calendar. The host only needs to call
 * [HomeScreen]. The optional [onOpenDay] callback is an explicit open affordance
 * for the split view; all existing callers remain source-compatible.
 */
@Composable
fun HomeScreen(
    // Required, with no fixture default. A default here silently constructed a
    // second, unconnected repository at any call site that omitted it, which
    // now means quietly showing sample data instead of the user's calendar.
    repository: CalinoRepository,
    journals: List<JournalEntry> = emptyList(),
    tasks: List<CalTask> = repository.tasks(),
    /**
     * The events to draw. This must be passed by a caller that reads them from
     * observed state: `repository.events()` is a plain field read, so taking
     * them here directly subscribed this composable to nothing and a write
     * stayed invisible until some unrelated change happened to recompose it.
     * The default keeps previews and standalone call sites working.
     */
    sourceEvents: List<CalEvent> = repository.events(),
    visibleCalendarIds: Set<String> = emptySet(),
    filterCalendarVisibility: Boolean = false,
    modifier: Modifier = Modifier,
    initialDate: LocalDate = SampleClock.today(),
    onOpenMenu: (() -> Unit)? = null,
    onDateChanged: (LocalDate) -> Unit = {},
    onDayClick: ((LocalDate) -> Unit)? = null,
    onEventClick: ((CalEvent) -> Unit)? = null,
    /**
     * Null rather than a no-op default: every card below takes this nullable
     * and shows its long-press menu only when it is non-null, so a no-op here
     * gave a surface a menu whose every item silently did nothing.
     */
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)? = null,
    onEventDrop: (CalEvent, LocalDate) -> Unit = { _, _ -> },
    onEventTimeDrop: (CalEvent, LocalDateTime) -> Unit = { _, _ -> },
    onCreateEventAt: ((LocalDateTime) -> Unit)? = null,
    /** Holding empty space in the selected-day list: a new event on that day, at the editor's default time. */
    onCreateEventOnDay: ((LocalDate) -> Unit)? = null,
    onTaskDone: (CalTask, Boolean) -> Unit = { _, _ -> },
    onTaskClick: ((CalTask) -> Unit)? = null,
    onTaskAction: (TaskMenuAction, CalTask) -> Unit = { _, _ -> },
    onTaskDrop: (CalTask, LocalDate) -> Unit = { _, _ -> },
    onOpenDay: ((LocalDate) -> Unit)? = null,
    interactionEnabled: Boolean = true,
    /**
     * How much room the host keeps free at the bottom of the surface for its
     * own chrome: the add pill's lane, plus anything currently floating above
     * it (a toast, a sync alert). The detailed month endpoint stops here so
     * the zoom handle it carries is never underneath one of those.
     */
    bottomClearance: () -> Dp = { CalinoSpacing.PillClearance },
    /**
     * A one-shot ask to open at the month level: each new value snaps the zoom
     * there, without a zoom animation, because the host's route transition is
     * already carrying the motion in. Year uses it when a tile is tapped.
     */
    monthZoomRequest: Int = 0,
    /**
     * False while the host owns Back, so the zoom-out step does not sit
     * between the month and the Year page it was opened from.
     */
    zoomBackEnabled: Boolean = true,
    /** Live preview beyond either endpoint, with route commitment owned by the shell. */
    onEdgeDrag: (CalendarEdge?, Float) -> Unit = { _, _ -> },
    onEdgeRelease: (Float, Boolean) -> Unit = { _, _ -> },
    agendaEdgeProgress: () -> Float = { 0f },
    onZoomViewportBounds: (Rect) -> Unit = {},
    /** Reports whether the large split month layout is active. */
    onSplitPaneChanged: (Boolean) -> Unit = {},
    /** A split-layout host may keep the agenda outside the route animation. */
    sharedDayPane: SplitDayPaneState? = null,
    dayPaneExternallyHosted: Boolean = false,
    /**
     * Whether a single day is actually in focus on screen. False at the month
     * endpoint, where the grid fills the surface and picking a day out of it
     * takes a modal, so the shell's add pill can stay generic rather than
     * naming a day nobody chose. The split layout keeps its day pane's date,
     * since that pane is a day in focus.
     */
    onDayInFocusChanged: (Boolean) -> Unit = {},
    /**
     * The two days the add pill's label sits between. Always reported, never
     * null: at rest both halves are the committed day, which draws exactly as
     * a single label would. Changes once per page crossing, not per frame.
     */
    onSwipeLabelDaysChanged: (PillSwipeDays) -> Unit = {},
    /**
     * Where between those two days the label is, signed and bounded to half a
     * page either side: the driving pager's own offset. Handed over as a
     * lambda to be read per frame from a draw or measure scope -- reading it
     * as state would recompose the whole screen on every frame of a drag.
     */
    onSwipeLabelTravel: (() -> Float) -> Unit = {},
) {
    // Hoisted: the compact lane's draw scope cannot read the composition local.
    var selectedEpoch by rememberSaveable { mutableStateOf(initialDate.toEpochDay()) }
    // The default view seeds the zoom once, on the first composition of a
    // session. Reading it continuously would pin the calendar to that level and
    // leave the user unable to zoom away from their own default.
    val initialZoom = LocalCalinoPreferences.current.defaultView.zoomLevel
        ?: CalinoDefaultView.Default.zoomLevel!!
    val zoomState = rememberSaveable { mutableFloatStateOf(initialZoom) }
    var settledZoom by rememberSaveable { mutableFloatStateOf(initialZoom) }
    LaunchedEffect(initialDate) { selectedEpoch = initialDate.toEpochDay() }

    val selected = LocalDate.ofEpochDay(selectedEpoch)
    val openMonthYearPicker = rememberMonthYearPicker(initial = { LocalDate.ofEpochDay(selectedEpoch) }) { month ->
        val current = LocalDate.ofEpochDay(selectedEpoch)
        val date = month.atDay(current.dayOfMonth.coerceAtMost(month.lengthOfMonth()))
        selectedEpoch = date.toEpochDay()
        onDateChanged(date)
    }
    val today = LocalCalinoNow.current.today
    val events = remember(sourceEvents, filterCalendarVisibility, visibleCalendarIds) {
        sourceEvents.filter { event ->
            !filterCalendarVisibility || event.calendarId in visibleCalendarIds
        }
    }
    val eventDateIndex = remember(events) { EventDateIndex.build(events) }
    val hideCompletedTasks = LocalCalinoPreferences.current.hideCompletedTasks
    val tasksByDueDate = remember(tasks, hideCompletedTasks) {
        tasks.filter { it.due != null && !(hideCompletedTasks && it.closed) }
            .groupBy { it.due!! }
            .mapValues { (date, dueTasks) -> tasksDueOn(dueTasks, date) }
    }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val preferences = LocalCalinoPreferences.current
    val weekStart = preferences.weekStart
    // A week page is an offset from an epoch week, and that offset does not
    // survive a change of week start: for a Sunday it shifts by one, for every
    // other day it does not. A pager left on the old index reads back a date a
    // week off and the settled-page collector commits it, so the pagers are
    // rebuilt when the setting changes -- seeded from the live selected date
    // rather than `initialDate`, which would throw the calendar back to
    // wherever the session began.
    val pagerAnchor = LocalDate.ofEpochDay(selectedEpoch)
    val localDayPagerState = key(weekStart) {
        rememberPagerState(initialPage = dayPageFor(pagerAnchor)) { DayPagerPageCount }
    }
    val dayPagerState = sharedDayPane?.pager ?: localDayPagerState
    val weekPagerState = key(weekStart) {
        rememberPagerState(initialPage = weekPageFor(pagerAnchor, weekStart)) { WeekPagerPageCount }
    }
    val monthPagerState = key(weekStart) {
        rememberPagerState(initialPage = monthPageFor(YearMonth.from(pagerAnchor))) { MonthPagerPageCount }
    }
    // Boundary previews move the week pager ahead of the committed date so
    // the compact row can stay continuous. Do not let that visual sync
    // become a second, possibly wrong date commit when it settles.
    var suppressedWeekPreview by remember { mutableStateOf<WeekPreviewSuppression?>(null) }
    var weekPreviewGeneration by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    var compactBoundaryDay by remember { mutableStateOf<LocalDate?>(null) }
    var blockedBoundaryDay by remember { mutableStateOf<LocalDate?>(null) }
    var weekUserGestureActive by remember { mutableStateOf(false) }
    // Holds the already-arrived agenda above the real day pager for the two
    // frames that pager needs to publish its destination after a week settle.
    var weekAgendaHandoffDay by remember { mutableStateOf<LocalDate?>(null) }
    var zoomJob by remember { mutableStateOf<Job?>(null) }
    var returningFromCancelledEdge by remember { mutableStateOf(false) }
    var weekRollbackJob by remember { mutableStateOf<Job?>(null) }
    val currentZoom = zoomState
    val currentSelectedEpoch = rememberUpdatedState(selectedEpoch)
    // Only a user drag may commit a pager destination. Synchronizing a pager
    // to a clicked date must never feed intermediate pages back into selection.
    val pagerDragOrigins = remember { androidx.compose.runtime.mutableStateMapOf<PagerState, Long>() }
    listOf(dayPagerState, weekPagerState, monthPagerState).forEach { pager ->
        LaunchedEffect(pager) {
            pager.interactionSource.interactions.collect { interaction ->
                if (interaction is DragInteraction.Start) {
                    pagerDragOrigins[pager] = currentSelectedEpoch.value
                }
            }
        }
    }

    fun isUserSettle(pager: PagerState): Boolean =
        pagerDragOrigins[pager] == currentSelectedEpoch.value
    val selectedWeekdayIndex = selected.weekdayColumn(weekStart)
    // A day swipe across a week boundary pages the strip to the neighboring
    // week while the drag is still live. Aim the pill at the previewed day
    // from the moment that starts, so it travels with the incoming week
    // instead of resting on the old column and jumping once the date commits.
    val selectorWeekdayIndex = (compactBoundaryDay ?: selected).weekdayColumn(weekStart)
    val compactSelectorPosition = remember {
        Animatable(selectedWeekdayIndex.toFloat())
    }
    // Bridges the single frame in which a day pager settle becomes committed
    // selection. Live drag/fling positions come straight from PagerState; do
    // not mirror every sample into Animatable, which adds redundant state
    // writes on the hottest frame path and can still arrive a frame late.
    var compactSelectorHandoff by remember { mutableStateOf<Float?>(null) }

    // The open month shows the destination week already, so a week boundary is
    // crossed by leaving one edge and arriving at the other. Only the compact
    // row, which has a single week to work with, slides back across it.
    val selectorDay = compactBoundaryDay ?: selected
    var monthCrossingEnds by remember { mutableStateOf<Pair<LocalDate, LocalDate>?>(null) }
    val monthCrossingProgress = remember { Animatable(0f) }
    var lastSelectorDay by remember { mutableStateOf(selectorDay) }
    var selectorMonthJump by remember { mutableStateOf(false) }
    // The effects below run a frame after the date commits. On a month jump
    // the pill must already stand on its new column in that frame.
    val currentSelectorDay by rememberUpdatedState(selectorDay)
    val currentSelectorColumn by rememberUpdatedState(selectorWeekdayIndex)
    val selectorMonthJumpPending = {
        selectorMonthJump || isSelectorMonthJump(lastSelectorDay, currentSelectorDay)
    }
    LaunchedEffect(selectorDay, weekStart) {
        val previous = lastSelectorDay
        lastSelectorDay = selectorDay
        val step = selectorDay.toEpochDay() - previous.toEpochDay()
        if (isSelectorMonthJump(previous, selectorDay)) {
            // The open grid already faded this across with its pages.
            selectorMonthJump = true
            return@LaunchedEffect
        }
        val fromColumn = previous.weekdayColumn(weekStart)
        val toColumn = selectorDay.weekdayColumn(weekStart)
        val wraps = (fromColumn == 6 && toColumn == 0) || (fromColumn == 0 && toColumn == 6)
        if (abs(step) == 1L && wraps) {
            monthCrossingEnds = previous to selectorDay
            monthCrossingProgress.snapTo(0f)
            monthCrossingProgress.animateTo(1f, animationSpec = tween(220, easing = LinearEasing))
        }
        monthCrossingEnds = null
    }

    // Changing the week start moves the selected day to a different column.
    // Springing it across the strip would read as a week change that is not
    // happening, and any preview token still in flight describes pages that no
    // longer mean the same thing.
    LaunchedEffect(weekStart) {
        suppressedWeekPreview = null
        compactBoundaryDay = null
        blockedBoundaryDay = null
        weekPreviewGeneration += 1
        compactSelectorHandoff = null
        compactSelectorPosition.snapTo(selected.weekdayColumn(weekStart).toFloat())
    }

    LaunchedEffect(selectorWeekdayIndex, compactSelectorHandoff) {
        val target = selectorWeekdayIndex.toFloat()
        val handoff = compactSelectorHandoff
        if (handoff != null) {
            // A week settle can preserve the weekday column. In that case the
            // selector key does not change, so an effect keyed only on the
            // column never consumed this bridge and it overrode every later
            // tap until another swipe. Consume every handoff when published,
            // whether or not it moved the selector.
            if (handoff == target) compactSelectorPosition.snapTo(target)
            compactSelectorHandoff = null
            if (handoff == target) return@LaunchedEffect
        }
        if (selectorMonthJump) {
            // A month away is not a place along the strip either.
            selectorMonthJump = false
            compactSelectorPosition.snapTo(target)
            return@LaunchedEffect
        }
        if (abs(compactSelectorPosition.value - target) > 3f) {
            // Sunday/Monday crossings deliberately traverse the row in one
            // uninterrupted linear motion. Keeping this a single animation
            // avoids the old off-screen wrap and its visible edge snap.
            compactSelectorPosition.animateTo(
                target,
                animationSpec = tween(220, easing = LinearEasing),
            )
        } else {
            compactSelectorPosition.animateTo(
                target,
                animationSpec = spring(dampingRatio = .82f, stiffness = 520f),
            )
        }
    }

    fun cancelMotion() {
        zoomJob?.cancel()
        zoomJob = null
        returningFromCancelledEdge = false
    }

    fun animateZoomTo(targetValue: Float, cancelledEdge: Boolean = false) {
        cancelMotion()
        returningFromCancelledEdge = cancelledEdge
        val target = targetValue.coerceIn(0f, 2f)
        val start = zoomState.floatValue
        zoomJob = scope.launch {
            animate(
                initialValue = start,
                targetValue = target,
                animationSpec = spring(dampingRatio = .85f, stiffness = 380f),
            ) { value, _ -> zoomState.floatValue = value.coerceIn(0f, 2f) }
            zoomState.floatValue = target
            settledZoom = target
            returningFromCancelledEdge = false
        }
    }

    LaunchedEffect(interactionEnabled) {
        // The host disables input while the Year preview retracts. A cancelled
        // pull from split must finish restoring the grid in that same interval.
        if (!interactionEnabled && !returningFromCancelledEdge) {
            cancelMotion()
        }
    }

    // The tour's hold step needs empty agenda space under the events, which the
    // month zoom leaves little of: settle to the agenda when that step starts.
    val zoomTour = LocalCalinoTour.current
    LaunchedEffect(zoomTour.step) {
        if (zoomTour.step == calino.malinov.ski.state.TourStep.Hold && zoomState.floatValue > .001f) {
            animateZoomTo(0f)
        }
    }

    // Saved with the zoom, so a recreated Activity does not replay a request
    // it already honoured.
    var handledMonthZoomRequest by rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }
    // A page that grows out of a Year tile is already on screen while the
    // pagers catch up with the tapped date; they jump there instead of
    // scrolling across the months in between. Time-boxed, never a stuck flag.
    val snapDateSyncUntil = remember { longArrayOf(0L) }
    LaunchedEffect(monthZoomRequest) {
        if (monthZoomRequest != handledMonthZoomRequest) {
            handledMonthZoomRequest = monthZoomRequest
            snapDateSyncUntil[0] = android.os.SystemClock.uptimeMillis() + SnapDateSyncMillis
            cancelMotion()
            zoomState.floatValue = 2f
            settledZoom = 2f
        }
    }

    // Commit a day only after the official pager has settled. During the drag,
    // the selected date remains stable while the visible page is allowed to
    // preview its neighbor.
    LaunchedEffect(dayPagerState) {
        snapshotFlow { dayPagerState.isScrollInProgress to dayPagerState.settledPage }
            .distinctUntilChanged()
            .collect { (scrolling, it) ->
                if (scrolling) return@collect
                if (sharedDayPane != null) {
                    pagerDragOrigins.remove(dayPagerState)
                    return@collect
                }
                if (!isUserSettle(dayPagerState)) return@collect
                val date = dateForDayPage(it)
                if (date.toEpochDay() != currentSelectedEpoch.value) {
                    // Publish the final selector position before changing the
                    // committed date or releasing pager ownership. This makes
                    // the drag-to-selection handoff one atomic visual state.
                    compactSelectorHandoff = date.weekdayColumn(weekStart).toFloat()
                    selectedEpoch = date.toEpochDay()
                    onDateChanged(date)
                }
                // Keep ownership through the date commit. Removing it in the
                // guard made the live selector preview disappear one frame
                // before [selectedEpoch] reached the settled page, exposing
                // the date we had just left underneath the strip.
                pagerDragOrigins.remove(dayPagerState)
            }
    }

    // The week strip is an independent seven-day pager. A swipe advances a
    // whole week while preserving the selected weekday; the committed date is
    // still written only after the pager settles.
    LaunchedEffect(weekPagerState) {
        snapshotFlow { weekPagerState.isScrollInProgress to weekPagerState.settledPage }
            .distinctUntilChanged()
            .collect { (scrolling, it) ->
                if (scrolling || !isUserSettle(weekPagerState)) return@collect
                val suppression = suppressedWeekPreview
                if (suppression?.targetPage == it) {
                    val activeGeneration = suppression.generation == weekPreviewGeneration
                    val activeBoundary = compactBoundaryDay == suppression.boundaryDay
                    // A live boundary preview is synthetic and must not write
                    // the selected date. A cancelled preview is also ignored
                    // until its rollback reaches the committed page. The
                    // latter closes the race where a stale synthetic target
                    // settles after the day gesture has been cancelled.
                    if (suppression.cancelled || (activeGeneration && activeBoundary)) {
                        if (suppression.committedPage == it) {
                            suppressedWeekPreview = null
                        }
                        return@collect
                    }
                    // The token no longer owns this settle (for example a
                    // user gesture invalidated it), so let the real pager
                    // destination commit normally.
                    suppressedWeekPreview = null
                } else if (suppression?.committedPage == it) {
                    // Clear a token when rollback reaches its owner even if
                    // the target page was cancelled before settling.
                    suppressedWeekPreview = null
                }
                val targetWeekStart = weekStartForPage(it, weekStart)
                val currentDate = LocalDate.ofEpochDay(currentSelectedEpoch.value)
                val targetDate = targetWeekStart.plusDays(currentDate.weekdayColumn(weekStart).toLong())
                if (targetDate.toEpochDay() != currentSelectedEpoch.value) {
                    // The week surface, title and timeline have all previewed
                    // this destination from the week pager. Move the real day
                    // pager before publishing the committed date or releasing
                    // week ownership, so the preview cannot uncover the day
                    // being left for one frame and then animate forward again.
                    weekAgendaHandoffDay = targetDate
                    dayPagerState.requestScrollToPage(dayPageFor(targetDate))
                    compactSelectorHandoff = targetDate.weekdayColumn(weekStart).toFloat()
                    selectedEpoch = targetDate.toEpochDay()
                    onDateChanged(targetDate)
                }
                pagerDragOrigins.remove(weekPagerState)
            }
    }

    LaunchedEffect(weekAgendaHandoffDay, dayPagerState) {
        val handoffDay = weekAgendaHandoffDay ?: return@LaunchedEffect
        val targetPage = dayPageFor(handoffDay)
        snapshotFlow {
            dayPagerState.currentPage == targetPage &&
                dayPagerState.settledPage == targetPage &&
                !dayPagerState.isScrollInProgress
        }.first { it }
        // currentPage changing schedules the destination composition; retain
        // the identical preview until that page has survived layout and draw.
        withFrameNanos { }
        withFrameNanos { }
        if (weekAgendaHandoffDay == handoffDay) weekAgendaHandoffDay = null
    }

    // A cancelled tap/drag can return to the current week without changing
    // settledPage. Clear the user-ownership guard when the pager's settle
    // animation is actually finished so a later boundary transition is not
    // mistaken for the original gesture.
    LaunchedEffect(weekPagerState) {
        snapshotFlow { weekPagerState.isScrollInProgress }
            .distinctUntilChanged()
            .collect { scrolling ->
                if (!scrolling) weekUserGestureActive = false
            }
    }

    // The add pill names the day it would create on, and every pager here
    // moves that day. The label is a carousel on those pagers rather than an
    // animation in its own right: its position is the pager's own fractional
    // page offset, read fresh in the pill's measure and draw passes, and its
    // two days are the page the pager is on and the neighbour that offset
    // leans toward.
    //
    // Nothing here animates. A label with a clock of its own has to guess when
    // the gesture ends and what it meant -- and every guess is a way for the
    // two to disagree: a tween that lands before the page does, a spring-back
    // the label plays as a commit, a commit it plays backwards. Taking the
    // position from the page instead makes those states unrepresentable. The
    // label follows the finger exactly because the page does, settles on the
    // pager's own spring because that is the only spring involved, and returns
    // on it too; an abandoned swipe needs no special case, because an offset
    // going back to zero already is one.
    //
    // The pair also survives the page index flipping under it at the halfway
    // mark. [PagerState.currentPageOffsetFraction] is bounded to a half page
    // either side, so at the flip the two days swap roles and the offset swaps
    // sign -- which places both labels, and sizes the pill, exactly where they
    // already were.
    //
    // Day first, then week, then month. A day swipe across a week boundary
    // pages the strip underneath it, so more than one can be moving at once;
    // the innermost is the one the finger is on.
    // Which pager, if any, the user is driving. Only a gesture steers the
    // label: the pagers are also animated programmatically to follow a date
    // that was tapped, and chasing that would walk the label through every day
    // between here and there.
    val swipeOwner by remember(dayPagerState, weekPagerState, monthPagerState) {
        derivedStateOf {
            listOf(dayPagerState, weekPagerState, monthPagerState).firstOrNull { isUserSettle(it) }
        }
    }
    val swipeLabelDays by remember(dayPagerState, weekPagerState, monthPagerState, weekStart) {
        derivedStateOf {
            // [selectedEpoch] itself, not the [rememberUpdatedState] mirror of
            // it the rest of this screen reads. That mirror is only rewritten
            // in composition, so it trails the settle that commits a date by a
            // frame -- and ownership of the gesture ends in that same frame.
            // Read through it, the pill spent two frames naming the day the
            // swipe had just left.
            val committed = LocalDate.ofEpochDay(selectedEpoch)
            val owner = swipeOwner
                // At rest the committed day is both halves of the pair, which
                // draws it exactly as a single label would. Reporting nothing
                // here instead is what used to blink: the pill would fall back
                // to its own committed label, and that label is a recomposition
                // behind, so for a frame or two it named the day just left.
                // There is no fallback to be stale now -- the pair is always
                // mounted, and it always names the page the calendar is on.
                ?: return@derivedStateOf NoSwipeBase to PillSwipeDays(committed, committed)
            val dayAt: (Int) -> LocalDate = when (owner) {
                dayPagerState -> ::dateForDayPage
                weekPagerState -> { page ->
                    weekStartForPage(page, weekStart)
                        .plusDays(committed.weekdayColumn(weekStart).toLong())
                }
                else -> { page ->
                    val month = monthForPage(page)
                    month.atDay(committed.dayOfMonth.coerceAtMost(month.lengthOfMonth()))
                }
            }
            val base = floor(pagePosition(owner)).toInt()
            base to PillSwipeDays(
                from = dayAt(base.coerceIn(0, owner.pageCount - 1)),
                to = dayAt((base + 1).coerceIn(0, owner.pageCount - 1)),
            )
        }
    }
    val daysReporter = rememberUpdatedState(onSwipeLabelDaysChanged)
    // The page the pill's current pair was built from. The pair reaches the
    // pill through a recomposition and the travel below is read straight out
    // of the pager in the same frame it is drawn, so the two run a frame
    // apart. Measuring the travel from the base that was actually reported --
    // rather than from wherever the pager happens to be floored right now --
    // is what keeps them describing the same picture: as the page crosses a
    // boundary the travel simply reaches 1, which draws the arriving day dead
    // centre, and that is exactly what the next frame draws at a travel of 0
    // once the new pair lands. Read them apart and that frame instead drew the
    // day being left, centred, for as long as the pair took to catch up.
    val reportedBase = remember { mutableIntStateOf(NoSwipeBase) }
    LaunchedEffect(Unit) {
        snapshotFlow { swipeLabelDays }.collect { (base, days) ->
            reportedBase.intValue = base
            daysReporter.value(days)
        }
    }
    // Read per frame from the pill's draw and measure scopes. Deliberately not
    // state the pill observes: a drag must move the label without recomposing
    // this screen sixty times a second.
    val ownerState = rememberUpdatedState(swipeOwner)
    val swipeLabelTravel = remember {
        {
            val pager = ownerState.value
            val base = reportedBase.intValue
            if (pager == null || base == NoSwipeBase) {
                0f
            } else {
                (pagePosition(pager) - base).coerceIn(0f, 1f)
            }
        }
    }
    val travelReporter = rememberUpdatedState(onSwipeLabelTravel)
    DisposableEffect(Unit) {
        travelReporter.value(swipeLabelTravel)
        onDispose { travelReporter.value { 0f } }
    }

    // A month swipe preserves the selected day number where possible. The
    // date-keyed pages keep the grid's hit regions aligned with what is drawn.
    LaunchedEffect(monthPagerState) {
        snapshotFlow { monthPagerState.isScrollInProgress to monthPagerState.settledPage }
            .distinctUntilChanged()
            .collect { (scrolling, it) ->
                if (scrolling || !isUserSettle(monthPagerState)) return@collect
                val targetMonth = monthForPage(it)
                val currentDate = LocalDate.ofEpochDay(currentSelectedEpoch.value)
                if (YearMonth.from(currentDate) != targetMonth) {
                    val date = targetMonth.atDay(currentDate.dayOfMonth.coerceAtMost(targetMonth.lengthOfMonth()))
                    if (sharedDayPane == null) dayPagerState.requestScrollToPage(dayPageFor(date))
                    selectedEpoch = date.toEpochDay()
                    onDateChanged(date)
                }
                pagerDragOrigins.remove(monthPagerState)
            }
    }

    // Keep both pagers in sync when a date is selected from another surface.
    // animateScrollToPage gives clicks and external date changes the same
    // physically continuous motion as a finger swipe.
    LaunchedEffect(selectedEpoch) {
        val jump = android.os.SystemClock.uptimeMillis() < snapDateSyncUntil[0]
        val targetDayPage = dayPageFor(selected)
        val targetMonthPage = monthPageFor(YearMonth.from(selected))
        // These are independent surfaces. Starting both children before
        // awaiting either one keeps a boundary day change from making the
        // month/week morph wait for the day agenda to finish. The selected
        // date is still committed only by the settled-page collectors above;
        // this effect only brings the visual pagers to an already committed
        // selection.
        launch {
            if (sharedDayPane == null &&
                (dayPagerState.currentPage != targetDayPage || abs(dayPagerState.currentPageOffsetFraction) > .001f)
            ) {
                if (jump) dayPagerState.scrollToPage(targetDayPage) else dayPagerState.animateScrollToPage(targetDayPage)
            }
        }
        launch {
            val targetWeekPage = weekPageFor(selected, weekStart)
            if (weekPagerState.currentPage != targetWeekPage || abs(weekPagerState.currentPageOffsetFraction) > .001f) {
                if (jump) weekPagerState.scrollToPage(targetWeekPage) else weekPagerState.animateScrollToPage(targetWeekPage)
            }
        }
        launch {
            if (monthPagerState.currentPage != targetMonthPage || abs(monthPagerState.currentPageOffsetFraction) > .001f) {
                if (jump) monthPagerState.scrollToPage(targetMonthPage) else monthPagerState.animateScrollToPage(targetMonthPage)
            }
        }
    }

    val selectedDayPage = dayPageFor(selected)
    val dayPagerTravel = remember(dayPagerState, selectedDayPage) {
        derivedStateOf {
            if (pagerDragOrigins[dayPagerState] != selected.toEpochDay()) return@derivedStateOf 0f
            // This API accounts for currentPageOffsetFraction flipping when
            // currentPage crosses the halfway point. Building this from
            // currentPage + fraction manually makes the indicator jump to
            // the opposite day at exactly that boundary.
            val distance = dayPagerState.getOffsetDistanceInPages(selectedDayPage)
            // A fast fling can travel more than one page. Ownership above
            // already excludes calendar-cell/programmatic motion, so retain
            // the full live distance instead of freezing the selector once a
            // fling crosses the old one-page cutoff.
            distance.coerceIn(-7f, 7f)
        }
    }
    // The day the strip is representing right now: the boundary preview when a
    // drag has chosen a neighbouring week, otherwise the day pager's own
    // predicted destination, otherwise the committed date.
    //
    // Without the middle term the pill would be bound to a day that only
    // changes on settle, which is the same "it updates when I let go" the
    // boundary case had. [compactBoundaryDay] already covers the destinations
    // that page the strip; this covers the ones inside the current week, which
    // move no page and so were never previewed anywhere.
    val stripPreviewDay by remember(dayPagerState, selected, weekStart) {
        derivedStateOf {
            if (pagerDragOrigins[dayPagerState] != selected.toEpochDay()) {
                return@derivedStateOf selected
            }
            // As the boundary observer does: a fling's target may leap several
            // days before they have crossed the viewport, so preview only the
            // adjacent page and let currentPage carry it forward.
            val current = dayPagerState.currentPage
            val predicted = dayPagerState.targetPage
            val preview = dateForDayPage(
                when {
                    predicted > current + 1 -> current + 1
                    predicted < current - 1 -> current - 1
                    else -> predicted
                },
            )
            // Deliberately confined to the committed week. Anything that
            // changes the week is [compactBoundaryDay]'s to publish, through
            // the suppression and rollback machinery that keeps the week pager
            // and the selected date in step; a second, ungoverned week opinion
            // here would drive the preview and month-canvas rules that read
            // this day.
            if (preview.startOfWeek(weekStart) == selected.startOfWeek(weekStart)) {
                preview
            } else {
                selected
            }
        }
    }
    val weekStripDay = compactBoundaryDay ?: stripPreviewDay
    // Null while the day pager is at rest. The pill follows PagerState directly
    // whenever it is moving; the Animatable below owns it only at rest and
    // during non-gesture changes.
    val compactSelectorPreview = remember(dayPagerState, selectedDayPage, weekStripDay, weekStart) {
        derivedStateOf {
            // Measured in the week the row is actually showing.
            //
            // Every version of this bug was one subtraction in the wrong frame.
            // The pill used to be travel away from the *committed* day's
            // column, but a week crossing pages the row out from under it: the
            // row becomes the destination week while the travel is still
            // counted in the week being left, and the two disagree by exactly
            // the distance the pill was seen to wander. A boundary preview then
            // moved the Animatable's target from column 6 to column 0, so the
            // selector's own tween crawled backwards across the incoming week
            // -- the "jumping to the middle of the week" that no amount of
            // pinning could fix, because the pin was fighting an animation
            // rather than removing it.
            //
            // The live day position is continuous across the crossing, and the
            // row's own week start is the only frame it can be read in. Their
            // difference is the column, every frame, with nothing retained
            // between frames and nothing to fall out of step.
            val distance = dayPagerState.getOffsetDistanceInPages(selectedDayPage)
            if (abs(distance) <= .001f) return@derivedStateOf null
            selectorColumnInRowWeek(
                committedDay = selected,
                rowWeekStart = weekStripDay.startOfWeek(weekStart),
                distanceInPages = distance,
            )
        }
    }
    val compactSelectorIndex = remember(compactSelectorPreview) {
        derivedStateOf {
            compactSelectorPreview.value ?: compactSelectorHandoff
                ?: if (selectorMonthJumpPending()) currentSelectorColumn.toFloat()
                else compactSelectorPosition.value
        }
    }

    /**
     * One locked recognizer owns vertical zoom on the strip, month pager, and
     * handle. Horizontal travel is deliberately left to HorizontalPager's
     * touch/slop/fling machinery. Pulling down increases zoom; pulling up
     * decreases it.
     */
    val splitOpenDay = if (interactionEnabled) onOpenDay ?: onDayClick else null
    // A boundary week should begin its own transition as soon as the pager
    // has selected that destination, rather than waiting for settledPage to
    // update the app's committed date after the animation completes. Keep
    // that preview alive through the last settling frame as well: the pager
    // can report that scrolling has stopped one frame before its settled-page
    // collector commits the new date, which otherwise exposes a blank/old
    // month row at the handoff.
    LaunchedEffect(dayPagerState, monthPagerState) {
        snapshotFlow {
            BoundaryPagerSnapshot(
                compactBoundaryDay = compactBoundaryDay,
                blockedBoundaryDay = blockedBoundaryDay,
                committedEpochDay = currentSelectedEpoch.value,
                dayInProgress = dayPagerState.isScrollInProgress &&
                    pagerDragOrigins[dayPagerState] == currentSelectedEpoch.value,
                dayCurrentPage = dayPagerState.currentPage,
                dayTargetPage = dayPagerState.targetPage,
                daySettledPage = dayPagerState.settledPage,
                dayAtRestOnPage = abs(dayPagerState.currentPageOffsetFraction) <= .001f,
                monthInProgress = monthPagerState.isScrollInProgress,
                monthSettledPage = monthPagerState.settledPage,
            )
        }.collect { snapshot ->
            val committed = LocalDate.ofEpochDay(snapshot.committedEpochDay)
            val predictedDistance = snapshot.dayTargetPage - snapshot.dayCurrentPage
            // targetPage is a fling prediction and may leap several days
            // before those pages have crossed the viewport. Preview at most
            // the adjacent page in that direction; as currentPage advances,
            // subsequent snapshots carry the selector forward naturally.
            val previewPage = when {
                predictedDistance > 1 -> snapshot.dayCurrentPage + 1
                predictedDistance < -1 -> snapshot.dayCurrentPage - 1
                else -> snapshot.dayTargetPage
            }
            val target = dateForDayPage(previewPage)
            val targetIsBoundary = target.startOfWeek(weekStart) != committed.startOfWeek(weekStart)

            if (snapshot.dayInProgress && targetIsBoundary && target != snapshot.blockedBoundaryDay) {
                // Start the preview as soon as the day pager chooses a
                // boundary destination. The selected date itself remains
                // committed by the settled-page collector above.
                blockedBoundaryDay = null
                compactBoundaryDay = target
            } else {
                val boundary = snapshot.compactBoundaryDay
                if (boundary != null) {
                    // Both arms require the pager to be resting on a whole page.
                    // Without that, the one mid-page snapshot between drag-end
                    // and fling-start reads as a cancelled drag: the preview was
                    // cleared and re-armed a frame later, and the row flicked
                    // back to the week being left for exactly one frame.
                    val daySettled = !snapshot.dayInProgress && snapshot.dayAtRestOnPage
                    val daySettledElsewhere =
                        daySettled && snapshot.daySettledPage != dayPageFor(boundary)
                    val dayTransitionComplete =
                        daySettled && snapshot.daySettledPage == dayPageFor(boundary)
                    val monthTransitionComplete =
                        !snapshot.monthInProgress &&
                            snapshot.monthSettledPage == monthPageFor(YearMonth.from(boundary))

                    // The compact target is shared by the month grid and the
                    // week strip. Keep it alive until both independent
                    // pagers have finished their part of a cross-month
                    // boundary transition. In particular, the day pager can
                    // settle one frame before the selected-date collector
                    // starts the month pager animation; clearing here would
                    // briefly restore the old month's grid in that gap.
                    if (daySettledElsewhere ||
                        (dayTransitionComplete && monthTransitionComplete && committed == boundary)
                    ) {
                        if (daySettledElsewhere) {
                            // Mark the synthetic week target as cancelled
                            // before clearing the boundary state. This write
                            // must happen in the same snapshot as the clear;
                            // otherwise the week settled collector could see
                            // a late target between the two effects and commit
                            // the cancelled preview as a real date change.
                            suppressedWeekPreview?.let { preview ->
                                if (preview.boundaryDay == boundary && !preview.cancelled) {
                                    suppressedWeekPreview = preview.copy(cancelled = true)
                                }
                            }
                        }
                        compactBoundaryDay = null
                    }
                }
                if (!snapshot.dayInProgress && blockedBoundaryDay != null) {
                    blockedBoundaryDay = null
                }
            }
        }
    }
    LaunchedEffect(compactBoundaryDay, selectedEpoch) {
        val boundary = compactBoundaryDay
        if (boundary == null) {
            // A real week swipe owns the pager while it is settling. Do not
            // let clearing a concurrent day-boundary preview start a rollback
            // that fights the user's horizontal gesture.
            if (weekUserGestureActive) return@LaunchedEffect
            weekRollbackJob?.cancel()
            weekRollbackJob = null
            // A boundary drag can cancel after the week preview animation has
            // already reached its destination but before its settled-page
            // collector runs. Return that visual preview to the committed
            // week instead of allowing a stale suppression token to leave the
            // week pager ahead of the selected date.
            val committedWeekPage = weekPageFor(selected, weekStart)
            val preview = suppressedWeekPreview
            if (preview != null) {
                if (preview.targetPage == committedWeekPage) {
                    // The boundary target is already the committed week; no
                    // suppression is needed if the collector has not consumed
                    // it yet.
                    suppressedWeekPreview = null
                } else if (!preview.cancelled) {
                    // Retain a tombstone until rollback reaches the owner.
                    // Clearing this immediately would let a late synthetic
                    // target settle into selected-date state.
                    suppressedWeekPreview = preview.copy(cancelled = true)
                }
            }
            if (weekPagerState.currentPage != committedWeekPage ||
                weekPagerState.targetPage != committedWeekPage
            ) {
                // Supersede an in-flight preview immediately. Waiting for
                // isScrollInProgress to clear leaves a race in which the
                // stale target can settle before the rollback starts. A user
                // gesture can invalidate this rollback through the observer
                // above; it cancels this job and invalidates its generation.
                weekRollbackJob?.cancel()
                val rollbackGeneration = weekPreviewGeneration
                weekRollbackJob = scope.launch {
                    val runningJob = currentCoroutineContext()[Job]
                    try {
                        if (weekUserGestureActive || weekPreviewGeneration != rollbackGeneration) {
                            return@launch
                        }
                        weekPagerState.animateScrollToPage(committedWeekPage)
                    } finally {
                        if (weekRollbackJob === runningJob) {
                            weekRollbackJob = null
                        }
                    }
                }
            }
            return@LaunchedEffect
        }

        val targetWeekPage = weekPageFor(boundary, weekStart)
        weekRollbackJob?.cancel()
        weekRollbackJob = null
        if (!weekPagerState.isScrollInProgress && weekPagerState.currentPage != targetWeekPage) {
            val committedWeekPage = weekPageFor(selected, weekStart)
            weekPreviewGeneration += 1
            suppressedWeekPreview = WeekPreviewSuppression(
                targetPage = targetWeekPage,
                committedPage = committedWeekPage,
                boundaryDay = boundary,
                generation = weekPreviewGeneration,
            )
            var completed = false
            try {
                weekPagerState.animateScrollToPage(targetWeekPage)
                completed = true
            } finally {
                // If the boundary drag reverses or the route disables
                // interaction before the target settles, do not leave a
                // one-shot suppression token behind to swallow a later
                // genuine week swipe. A completed animation keeps its token
                // until the settled collector consumes it or the cancellation
                // path above animates back to the committed week.
                if (!completed && suppressedWeekPreview?.targetPage == targetWeekPage) {
                    suppressedWeekPreview = null
                }
            }
        }
    }
    val isDayPagerBoundaryTransition = compactBoundaryDay != null

    val agendaOwnsInputNow = interactionEnabled &&
        calendarTransitionFrame(zoomState.floatValue).agendaVisible

    val zoomLevel by remember(zoomState) {
        derivedStateOf { zoomState.floatValue.roundToInt().coerceIn(0, 2) }
    }
    val zoomBand by remember(zoomState) {
        derivedStateOf {
            when {
                zoomState.floatValue < .5f -> 0
                zoomState.floatValue < 1.5f -> 1
                else -> 2
            }
        }
    }

    PredictiveBackHandler(enabled = interactionEnabled && zoomBackEnabled && settledZoom > .01f) { events ->
        cancelMotion()
        val start = settledZoom
        val target = if (start.roundToInt() >= 2) 1f else 0f
        try {
            events.collect { event ->
                zoomState.floatValue = androidx.compose.ui.util.lerp(
                    start,
                    target,
                    event.progress.coerceIn(0f, 1f),
                )
            }
            zoomState.floatValue = target
            settledZoom = target
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            animateZoomTo(start)
            throw cancelled
        }
    }

    // Landscape on a wide window is a different layout, not a wider version
    // of the zoom continuum: the month grid is pinned open beside a day pane,
    // so the week strip, the day rail and the zoom gesture are not composed.
    var localDayPaneCollapsed by rememberSaveable { mutableStateOf(false) }
    val dayPaneCollapsed = sharedDayPane?.collapsed ?: localDayPaneCollapsed
    // The zoom the compact layout was left at, so folding back does not dump
    // the calendar at the split layout's pinned endpoint.
    var zoomBeforeSplit by rememberSaveable { mutableFloatStateOf(initialZoom) }
    BoxWithConstraints(
        modifier.fillMaxSize().background(CalinoColors.Canvas)
            .testTag("calendar-home")
            .semantics { testTagsAsResourceId = true },
    ) {
    val layoutSpec = calinoLayoutSpec(
        widthDp = maxWidth.value.toInt(),
        heightDp = maxHeight.value.toInt(),
        posture = LocalFoldPosture.current,
    )
    val hingeOpenness = LocalHingeOpenness.current
    /**
     * How far the fold has divided the layout, 0 flat and 1 properly bent.
     *
     * Quantized before it reaches the layout: the sensor delivers a fine
     * stream and the month grid is expensive to remeasure, so the panes move in
     * one-percent steps. That is well under what an eye can see moving and well
     * over what a pager wants to be remeasured at.
     */
    val splitProgress by remember(hingeOpenness) {
        derivedStateOf {
            val openness = hingeOpenness?.value ?: return@derivedStateOf 0f
            (foldSplitProgress(openness) * 100f).roundToInt() / 100f
        }
    }
    // Bending the device divides the layout even where width alone would not:
    // the crease is doing the dividing, so the rule only has to be wide enough
    // for two readable columns.
    val foldSplitting = splitProgress > 0f && maxWidth.value >= BookPostureSplitMinWidthDp
    val splitLayout = layoutSpec.splitPanes || foldSplitting

    /**
     * How far the arrangement has settled after a fold, 0 at the change and 1
     * once it is done.
     *
     * Android hands the app a new window size; the swap between the physical
     * panels belongs to the system and cannot be animated from here. What can
     * be animated is everything after: rather than appearing already at its new
     * size, the calendar starts at the geometry it had and settles into the one
     * it now has, under a brief blur that covers the frame in which it
     * re-lays-out.
     *
     * Keyed on the width the calendar actually gets, not on the split
     * decision. A book-style foldable unfolds into a portrait window that is
     * wider but still one pane -- keying on the arrangement meant the most
     * common unfold on the device this was built for changed nothing at all.
     */
    val morph = remember { Animatable(1f) }
    // Scale the incoming layout starts at. Captured when the change fires,
    // since it depends on the width the calendar is coming *from*.
    var morphStartScale by remember { mutableFloatStateOf(1f) }
    var lastSplit by remember { mutableStateOf<Boolean?>(null) }
    var lastContentWidth by remember { mutableFloatStateOf(0f) }
    // Width the grid itself gets: the window, less the pane when there is one.
    // A physical hinge may put the split somewhere other than the conventional
    // 360dp day lane. The month grid's transition math must use the pane it
    // actually receives or it visibly scales through the crease.
    val contentWidth = if (splitLayout && layoutSpec.splitPanes) {
        layoutSpec.startPane.widthDp
    } else {
        maxWidth.value - if (splitLayout) SplitPaneWidthDp.toFloat() else 0f
    }
        .coerceAtLeast(1f)
    LaunchedEffect(splitLayout, contentWidth) {
        val previousSplit = lastSplit
        val previousWidth = lastContentWidth
        lastSplit = splitLayout
        lastContentWidth = contentWidth
        if (previousSplit == null) {
            // First measure. There is no previous geometry to travel from.
            morph.snapTo(1f)
            return@LaunchedEffect
        }
        val ratio = previousWidth / contentWidth
        // A few dp of inset shuffling is not a fold. Only a real change moves.
        if (previousSplit == splitLayout && abs(1f - ratio) < MinFoldMorphRatio) {
            morph.snapTo(1f)
            return@LaunchedEffect
        }
        if (previousSplit != splitLayout) {
            if (splitLayout) {
                // The split grid is pinned to the detailed endpoint. Entering,
                // the compact surface is already gone, so there is nothing to
                // animate; remember where it was instead.
                zoomBeforeSplit = settledZoom
                cancelMotion()
                zoomState.floatValue = 2f
                settledZoom = 2f
            } else {
                animateZoomTo(zoomBeforeSplit)
            }
        }
        if (foldSplitting) {
            // The hinge is already driving this one. Running a timed animation
            // over the top would be the app moving on its own while the user
            // is still moving the device.
            morph.snapTo(1f)
            return@LaunchedEffect
        }
        // Clamped hard: this should read as the grid settling into its new
        // size, not as a zoom.
        morphStartScale = ratio.coerceIn(.88f, 1.14f)
        morph.snapTo(0f)
        morph.animateTo(1f, tween(CalinoMotion.FoldMorphMillis, easing = FastOutSlowInEasing))
    }
    val morphFraction = morph.value
    val foldMorph = if (morphFraction >= 1f) {
        Modifier
    } else {
        Modifier.graphicsLayer {
            // Read here rather than in composition: the layer repaints without
            // recomposing the calendar.
            val scale = morphStartScale + (1f - morphStartScale) * morph.value
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin.Center
        }
    }
    // This callback describes the layout, rather than the pane's visibility:
    // the shell uses it to keep the add pill in the same right-side lane while
    // the day pane is collapsed and expanded.
    LaunchedEffect(splitLayout) { onSplitPaneChanged(splitLayout) }
    DisposableEffect(Unit) { onDispose { onSplitPaneChanged(false) } }
    // The day is in focus for as long as any of it is on screen. At the month
    // endpoint nothing of it is, and the split layout answers with its day
    // pane instead of the zoom it has pinned open.
    val agendaInView by remember(zoomState) {
        derivedStateOf { calendarTransitionFrame(zoomState.value).agendaVisible }
    }
    val dayInFocus = if (splitLayout) !dayPaneCollapsed else agendaInView
    val focusReporter = rememberUpdatedState(onDayInFocusChanged)
    LaunchedEffect(dayInFocus) { focusReporter.value(dayInFocus) }
    DisposableEffect(Unit) { onDispose { focusReporter.value(true) } }
    if (splitLayout) {
        SplitHomeLayout(
            bottomClearance = bottomClearance,
            modifier = foldMorph,
            morphFraction = morphFraction,
            splitProgress = splitProgress,
            windowWidth = maxWidth,
            hingeStartDp = layoutSpec.hingeStartDp,
            hingeBandDp = layoutSpec.hingeBandDp,
            selected = selected,
            weekStart = weekStart,
            events = events,
            eventDateIndex = eventDateIndex,
            journals = journals,
            tasksByDueDate = tasksByDueDate,
            dayPagerState = dayPagerState,
            monthPagerState = monthPagerState,
            interactionEnabled = interactionEnabled,
            dayPaneCollapsed = dayPaneCollapsed,
            onToggleDayPane = {
                if (sharedDayPane != null) sharedDayPane.collapsed = !sharedDayPane.collapsed
                else localDayPaneCollapsed = !localDayPaneCollapsed
            },
            sharedDayPane = sharedDayPane,
            dayPaneExternallyHosted = dayPaneExternallyHosted,
            onOpenMenu = onOpenMenu,
            onMonthYearClick = openMonthYearPicker,
            onPreviousMonth = {
                scope.launch {
                    pagerDragOrigins[monthPagerState] = selectedEpoch
                    monthPagerState.animateScrollToPage((monthPagerState.currentPage - 1).coerceAtLeast(0))
                }
            },
            onNextMonth = {
                scope.launch {
                    pagerDragOrigins[monthPagerState] = selectedEpoch
                    monthPagerState.animateScrollToPage((monthPagerState.currentPage + 1).coerceAtMost(MonthPagerPageCount - 1))
                }
            },
            onToday = {
                selectedEpoch = today.toEpochDay()
                onDateChanged(today)
            },
            onDay = { date ->
                // A first tap selects the day into the pane. Only a tap on the
                // day already showing there drills into the day modal.
                val reselected = date == selected
                selectedEpoch = date.toEpochDay()
                onDateChanged(date)
                if (reselected) onDayClick?.invoke(date)
            },
            onEventClick = onEventClick,
            onEventAction = onEventAction,
            onEventDrop = onEventDrop,
            onTaskClick = onTaskClick,
            onTaskAction = onTaskAction,
            onTaskDrop = onTaskDrop,
            onTaskDone = onTaskDone,
            onAddOn = { date -> onOpenDay?.invoke(date) },
        )
        return@BoxWithConstraints
    }
    val compactHeadingDay by remember(dayPagerState, weekPagerState, selected, weekStart) {
        derivedStateOf {
            when {
                dayPagerState.isScrollInProgress && isUserSettle(dayPagerState) ->
                    dateForDayPage(dayPagerState.targetPage)
                weekPagerState.isScrollInProgress && isUserSettle(weekPagerState) -> {
                    val targetWeek = weekStartForPage(weekPagerState.targetPage, weekStart)
                    targetWeek.plusDays(selected.weekdayColumn(weekStart).toLong())
                }
                else -> selected
            }
        }
    }
    val headingUsesMonthPager by remember(zoomState) {
        derivedStateOf { zoomState.value >= MonthEndpointBlendEnd }
    }
    val headingPager = if (headingUsesMonthPager) monthPagerState else weekPagerState
    val headingMonthForPage: (Int) -> YearMonth = if (headingUsesMonthPager) {
        ::monthForPage
    } else {
        { page ->
            YearMonth.from(
                weekStartForPage(page, weekStart)
                    .plusDays(selected.weekdayColumn(weekStart).toLong()),
            )
        }
    }
    Column(foldMorph.fillMaxSize()) {
        MonthHeading(
            day = compactHeadingDay,
            onMonthYearClick = openMonthYearPicker,
            headingPagerState = headingPager,
            monthForHeadingPage = headingMonthForPage,
            onOpenMenu = onOpenMenu,
            onPreviousMonth = {
                scope.launch {
                    pagerDragOrigins[monthPagerState] = selectedEpoch
                    monthPagerState.animateScrollToPage((monthPagerState.currentPage - 1).coerceAtLeast(0))
                }
            },
            onNextMonth = {
                scope.launch {
                    pagerDragOrigins[monthPagerState] = selectedEpoch
                    monthPagerState.animateScrollToPage((monthPagerState.currentPage + 1).coerceAtMost(MonthPagerPageCount - 1))
                }
            },
            onToday = {
                selectedEpoch = today.toEpochDay()
                onDateChanged(today)
            },
        )
        val liveAgendaEdgeProgress by rememberUpdatedState(agendaEdgeProgress)
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().clipToBounds()
                .onGloballyPositioned { onZoomViewportBounds(it.boundsInRoot()) },
        ) {
            val showZoomHandle = preferences.showZoomHandle
            val calendarEdgeSwipes = preferences.calendarEdgeSwipes
            val handleHeight = if (showZoomHandle) ZoomHandleHeight else 0.dp

            val splitGridHeight = 292.dp
            // The root add pill floats over this surface. Keep the detailed
            // month endpoint above its lane so events in the bottom week stay
            // visible and tappable instead of disappearing behind the pill.
            // Using the shared clearance keeps this aligned with the other
            // root surfaces and lets the existing zoom interpolation reveal
            // the space continuously rather than jumping at level 2.
            val detailedGridHeight = (maxHeight - handleHeight - bottomClearance())
                .coerceAtLeast(splitGridHeight)
            val daySurfaceHeight = (maxHeight - handleHeight - 80.dp).coerceAtLeast(0.dp)
            // Keep the expensive month and day surfaces at stable measured
            // sizes. The zoom frame only clips the month endpoint and places
            // the handle/day surface, which avoids remeasuring the whole
            // pager and its long agenda on every drag sample.
            val calendarHeight = remember(maxHeight, splitGridHeight, detailedGridHeight) {
                derivedStateOf {
                    val currentZoom = currentZoom.value
                    if (currentZoom <= 1f) {
                        lerpDp(80.dp, splitGridHeight, currentZoom)
                    } else {
                        lerpDp(splitGridHeight, detailedGridHeight, (currentZoom - 1f).coerceIn(0f, 1f))
                    }
                }
            }

            // The agenda below scrolls, and the zoom drag reads its edges to
            // know when the list has nothing left to give in that direction.
            // One state for every day page, like the day rail's own scroll.
            val agendaScroll = rememberScrollState()

            /**
             * The zoom drag, hosted on the container rather than on the
             * layers it moves.
             *
             * The week strip leaves the composition at [MonthEndpointBlendEnd],
             * so a drag that started on it died a fifth of the way through and
             * the rest of the travel was lost -- the zoom stopped following
             * the finger and snapped, which is what made the gesture feel like
             * an either/or rather than the continuous morph it is. The
             * container outlives every layer, so one drag stays gradual from
             * the first pixel to release.
             *
             * It watches the initial pointer pass and claims the gesture only
             * once it is decisively vertical, leaving taps and the pagers'
             * horizontal swipes to the children. The host container covers the
             * day surface too, so the calendar can be collapsed or expanded
             * from the space below the visible month/week surface.
             */
            val edgeDrag by rememberUpdatedState(onEdgeDrag)
            val edgeRelease by rememberUpdatedState(onEdgeRelease)
            var gestureCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
            val tour = LocalCalinoTour.current
            val calendarZoomGesture = Modifier.pointerInput(handleHeight, calendarEdgeSwipes) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    // The rail is laid out underneath the compact strip and
                    // starts below the calendar plus the optional handle. A
                    // down in that lower region belongs to the rail unless a
                    // downward pull has reached its top boundary.
                    val daySurfaceStartPx = with(density) {
                        (calendarHeight.value + handleHeight).toPx()
                    }
                    val startedOnDaySurface = down.position.y >= daySurfaceStartPx
                    val handleStartPx = with(density) { calendarHeight.value.toPx() }
                    val startedOnHandle = showZoomHandle &&
                        down.position.y in handleStartPx..(handleStartPx + with(density) { handleHeight.toPx() })
                    var travel = Offset.Zero
                    var owned = false
                    var anchorLevel = 0
                    var velocityTracker = VelocityTracker()
                    var extendedZoom = zoomState.floatValue
                    var previousRoot = gestureCoordinates?.localToRoot(down.position) ?: down.position
                    var edge: CalendarEdge? = when {
                        !calendarEdgeSwipes -> null
                        settledZoom >= 1.999f -> CalendarEdge.Year
                        settledZoom <= .001f -> CalendarEdge.Agenda
                        else -> null
                    }
                    // Mount and measure the destination before the first outward frame.
                    edgeDrag(edge, 0f)
                    var released = false
                    try {
                        while (true) {
                            // Observe after descendants. An armed event-card drag
                            // consumes its movement in Initial; seeing that here
                            // lets the card keep the stream while an unconsumed
                            // vertical drag on empty month space can zoom.
                            val event = awaitPointerEvent(PointerEventPass.Final)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            // A second pointer belongs to the timeline pinch
                            // recognizer below. Do not let the one-finger calendar
                            // zoom claim the stream before the pinch can start.
                            if (event.changes.count { it.pressed } > 1) break
                            // Compose represents ACTION_CANCEL as a consumed release.
                            // A consumed up must return, never commit a destination.
                            if (!change.pressed && change.isConsumed) break
                            // Ignore-consumed: once this gesture consumes a change,
                            // `positionChange` reports zero for the rest of the
                            // drag. Reading that, the zoom stopped following the
                            // finger after the first frame and only the settling
                            // fling moved it -- which is what made a continuous
                            // morph behave like a switch.
                            // Screen travel remains stable across the host's other
                            // transforms, including a month opened from a Year tile.
                            val rootPosition = gestureCoordinates?.localToRoot(change.position) ?: change.position
                            val rootDelta = rootPosition - previousRoot
                            previousRoot = rootPosition
                            travel += rootDelta
                            var claimed = 0f
                            if (!owned && change.pressed) {
                                // The agenda owns a drag it can still scroll on.
                                // Only once it sits against the matching edge --
                                // top for a downward pull, bottom for an upward one
                                // -- does the calendar take the drag over.
                                val agendaCanScroll = startedOnDaySurface && (
                                    if (travel.y > 0f) agendaScroll.canScrollBackward
                                    else agendaScroll.canScrollForward
                                    )
                                // Travel the agenda is still absorbing is not
                                // ours; keeping it would make the calendar jump in
                                // by the whole scrolled distance at the handover.
                                if (agendaCanScroll) travel = Offset.Zero
                                // A short upward wobble must not steal a fast
                                // side swipe from the week/day pagers. Require
                                // deliberate travel within ~18° of vertical
                                // before locking this pointer stream to zoom.
                                if (!agendaCanScroll &&
                                    abs(travel.y) > viewConfiguration.touchSlop * 1.5f &&
                                    abs(travel.y) > abs(travel.x) * 3f
                                ) {
                                    // A held event chip consumes position changes
                                    // before this Final-pass observer. Preserve its
                                    // drag, but do not reject the whole month grid:
                                    // that blanket rejection made levels 1 and 2
                                    // impossible to expand or collapse by swiping.
                                    if (!startedOnDaySurface &&
                                        !startedOnHandle &&
                                        change.positionChange() == Offset.Zero &&
                                        change.positionChangeIgnoreConsumed() != Offset.Zero
                                    ) {
                                        break
                                    }
                                    owned = true
                                    cancelMotion()
                                    anchorLevel = zoomState.floatValue.roundToInt().coerceIn(0, 2)
                                    velocityTracker = VelocityTracker()
                                    // The travel spent deciding belongs to the same
                                    // drag; dropping it made the calendar jump in
                                    // rather than start under the finger.
                                    claimed = travel.y
                                } else if (abs(travel.x) > viewConfiguration.touchSlop) {
                                    break
                                }
                            }
                            // The up event can carry the last part of the drag,
                            // especially while the Year grid is first being laid
                            // out. Apply it before choosing the destination.
                            if (owned && (change.pressed || rootDelta.y != 0f)) {
                                velocityTracker.addPosition(change.uptimeMillis, rootPosition)
                                if (change.pressed) change.consume()
                                val delta = with(density) { (if (claimed != 0f) claimed else rootDelta.y).toDp().value }
                                extendedZoom = calendarZoomForDrag(extendedZoom, delta, anchorLevel, calendarEdgeSwipes)
                                zoomState.floatValue = extendedZoom.coerceIn(0f, 2f)
                                edge = when {
                                    extendedZoom > 2f -> CalendarEdge.Year
                                    // Start measuring Year once Month is the
                                    // nearest stop so a cold pull has time to
                                    // prepare its destination before the edge.
                                    calendarEdgeSwipes && anchorLevel == 1 && extendedZoom >= 1.5f -> CalendarEdge.Year
                                    extendedZoom < 0f -> CalendarEdge.Agenda
                                    else -> null
                                }
                                edgeDrag(edge, when (edge) {
                                    CalendarEdge.Year -> (extendedZoom - 2f).coerceAtLeast(0f)
                                    CalendarEdge.Agenda -> -extendedZoom
                                    null -> 0f
                                })
                            }
                            if (!change.pressed) {
                                if (owned) {
                                    val velocity = velocityTracker.calculateVelocity()
                                    if (edge != null && (extendedZoom < 0f || extendedZoom > 2f)) {
                                        // Returning from the new root must restore the
                                        // endpoint reached by this same continuous pull.
                                        settledZoom = zoomState.floatValue
                                        tour.report(TourEvent.CalendarZoomed)
                                        edgeRelease(if (edge == CalendarEdge.Year) velocity.y.toDp().value else -velocity.y.toDp().value, false)
                                    } else {
                                        edgeDrag(null, 0f)
                                        val settleLevel = zoomSettleLevel(
                                            zoom = zoomState.floatValue,
                                            anchorLevel = anchorLevel,
                                            // Positive y velocity means a downward pull.
                                            zoomVelocityDpPerSecond = velocity.y.toDp().value,
                                        )
                                        if (settleLevel != anchorLevel) tour.report(TourEvent.CalendarZoomed)
                                        animateZoomTo(settleLevel.toFloat())
                                    }
                                } else edgeDrag(null, 0f)
                                released = true
                                break
                            }
                        }
                    } finally {
                        if (!released) {
                            if (owned) {
                                edgeRelease(0f, true)
                                animateZoomTo(anchorLevel.toFloat(), cancelledEdge = edge != null && anchorLevel == 1)
                            } else edgeDrag(null, 0f)
                        }
                    }
                }
            }
            val laneOverlap = compactLaneOverlap(handleHeight)
            Box(
                Modifier.fillMaxSize()
                    .clipToBounds()
                    .onGloballyPositioned { gestureCoordinates = it }
                    .testTag("calendar-zoom-surface")
                    .then(if (interactionEnabled) calendarZoomGesture else Modifier)
                    .drawWithContent {
                        // Roll the strip and day list beneath the fixed month
                        // heading. Drawing moves; the pointer owner stays put.
                        val stripTravel = 80.dp.toPx() * liveAgendaEdgeProgress()
                        withTransform({ translate(top = -stripTravel) }) {
                            this@drawWithContent.drawContent()
                        }
                    },
            ) {
                // The week pager is the compact endpoint of the same
                // selected-week geometry drawn by StaticMonthGrid. Keeping it
                // underneath the morphing canvas lets the canvas take over
                // at the exact shared row instead of painting a separate
                // week surface on top of a fading month.
                // While the week pager owns the compact lane it is the only
                // surface allowed to draw that row: the month canvas hides
                // its own copy instead of the strip painting an opaque
                // backing over it. An opaque backing was what made the lane
                // lose its translucency over the rail mid-swipe.
                val weekPreviewActive = remember(weekPagerState, weekStripDay, weekStart) {
                    derivedStateOf {
                        weekPagerState.isScrollInProgress ||
                            abs(weekPagerState.currentPageOffsetFraction) > .001f ||
                            weekPageFor(weekStripDay, weekStart) != weekPagerState.settledPage
                    }
                }
                // Both of these are booleans that flip twice in a whole drag,
                // but reading the zoom float in composition made every sample
                // of that drag recompose the calendar, the month pager's three
                // page trees and the day surface underneath them.
                val weekStripMounted by remember(zoomState) {
                    derivedStateOf { zoomState.value < MonthEndpointBlendEnd }
                }
                val monthPagerScrollable by remember(zoomState) {
                    derivedStateOf { zoomState.value >= MonthEndpointBlendEnd }
                }
                if (weekStripMounted) {
                        WeekStrip(
                        state = weekPagerState,
                        day = selected,
                        displayedWeekDay = weekStripDay,
                        weekStart = weekStart,
                        events = events,
                        eventDateIndex = eventDateIndex,
                        tasksByDueDate = tasksByDueDate,
                        gestureModifier = Modifier,
                        interactionEnabled = interactionEnabled,
                            onUserSwipeStart = {
                                weekAgendaHandoffDay = null
                                weekRollbackJob?.cancel()
                                weekRollbackJob = null
                                weekUserGestureActive = true
                                compactBoundaryDay?.let { boundary ->
                                    // Prevent the day-boundary observer from
                                    // recreating this preview while the real
                                    // week pager gesture owns the strip.
                                    blockedBoundaryDay = boundary
                                    compactBoundaryDay = null
                                }
                                weekPreviewGeneration += 1
                                // A human horizontal gesture takes ownership
                                // from any boundary preview. Without this
                                // invalidation, a quick swipe to the same page as
                                // a cancelled synthetic preview could be mistaken
                                // for that preview's settle.
                                suppressedWeekPreview = null
                            },
                        modifier = Modifier
                            .zIndex(5f)
                            .fillMaxWidth()
                            .requiredHeight(CompactWeekMetrics.Height)
                            .drawWithContent {
                                // The month Canvas owns the idle endpoint.
                                // During a horizontal preview this layer
                                // becomes the sole owner of the compact lane,
                                // and the month row underneath goes away on
                                // its own, so nothing has to be painted over
                                // it. Keeping the lane unpainted is what lets
                                // the rail keep showing through the strip.
                                if (weekPreviewActive.value) {
                                    drawContent()
                                }
                            },
                        onDay = { date ->
                            if (interactionEnabled) {
                                selectedEpoch = date.toEpochDay()
                                onDateChanged(date)
                            }
                        },
                    )
                }
                Box(
                    Modifier.fillMaxWidth()
                        // Above the rail, so the compact row keeps its own
                        // contrast where the two overlap. The rail's glass
                        // lane is a backdrop for the strip, not a veil over
                        // it: drawn on top, it left the dates reading through
                        // a tint whose legibility depended on whichever event
                        // happened to be blurred underneath. The grid below
                        // the lane cannot cover the rail in turn because it is
                        // clipped to the calendar's visible height.
                        .zIndex(4f)
                        // The grid stays measured at its full height so the
                        // zoom drag never remeasures it, but the lane it
                        // *occupies* has to end where it is visible: the rail
                        // sits under this layer, and a full-height touch
                        // box would hand every scroll on the day list to the
                        // calendar's zoom gesture instead.
                        .clipToBounds()
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            val visible = calendarHeight.value.roundToPx().coerceIn(0, placeable.height)
                            layout(placeable.width, visible) { placeable.place(0, 0) }
                        }
                        .requiredHeight(detailedGridHeight)
                        .drawWithContent {
                            val visibleHeight = calendarHeight.value.toPx().coerceIn(0f, size.height)
                            clipRect(bottom = visibleHeight) {
                                this@drawWithContent.drawContent()
                            }
                        },
                ) {
                    MonthPager(
                        state = monthPagerState,
                        selected = selected,
                        weekStart = weekStart,
                        events = events,
                        eventDateIndex = eventDateIndex,
                        journals = journals,
                        tasksByDueDate = tasksByDueDate,
                        zoomState = currentZoom,
                        compactGridHeight = splitGridHeight,
                        detailedGridHeight = detailedGridHeight,
                        // The day rail is intentionally pulled upward behind
                        // the handle. The visible month ends where that rail
                        // begins, not at the full measured month layer.
                        // Deferred: this tracks the zoom, and reading it here
                        // recomposed the month pager, all three of its page
                        // trees and their 42 hit nodes on every drag sample.
                        // Its only consumer is a drop, which reads it then.
                        visibleGridHeight = {
                            (calendarHeight.value + handleHeight - laneOverlap)
                                .coerceAtLeast(0.dp)
                        },
                        compactDay = weekStripDay,
                        compactSelectorIndex = { compactSelectorIndex.value },
                        compactDayPagerTravel = {
                            dayPagerTravel.value.takeIf { abs(it) > .001f }
                        },
                        monthSelectorCrossing = {
                            monthCrossingEnds?.let { (from, to) ->
                                MonthSelectorCrossing(from, to, monthCrossingProgress.value)
                            }
                        },
                        compactBoundaryTransition = isDayPagerBoundaryTransition,
                        compactLaneOwnedByWeek = weekPreviewActive,
                        modifier = Modifier.fillMaxSize(),
                        gestureModifier = Modifier,
                        // At the compact endpoint the week pager is the sole
                        // horizontal owner. Disable the month pager as soon
                        // as the visual morph reaches its handoff threshold,
                        // including while a reverse zoom settle is still in
                        // flight.
                        userScrollEnabled = interactionEnabled && monthPagerScrollable,
                        onDay = { date ->
                            if (interactionEnabled) {
                                // The split level is a selection surface. Only
                                // the detailed settled level opens the day modal.
                                val isDetailed = zoomState.floatValue >= 1.5f
                                selectedEpoch = date.toEpochDay()
                                onDateChanged(date)
                                if (isDetailed) onDayClick?.invoke(date)
                            }
                        },
                        onEventClick = onEventClick,
                        onEventAction = onEventAction,
                    )
                }
                // The handle stays attached to the shared surface, so it
                // travels with the month-to-week morph as one gesture
                // affordance. Turned off, it gives its band back to the day
                // surface and the vertical drag on the grid remains the way to
                // change zoom.
                if (showZoomHandle) {
                    Box(
                        Modifier.fillMaxWidth()
                            .requiredHeight(handleHeight)
                            .zIndex(6f)
                            .offset {
                                IntOffset(0, with(density) { calendarHeight.value.roundToPx() })
                            },
                        // The bar occupies a half-height band but keeps a full
                        // touch lane, which overflows this box evenly.
                        contentAlignment = Alignment.Center,
                    ) {
                        ZoomHandle(
                            zoomLevel = zoomLevel,
                            zoomBand = zoomBand,
                            gestureModifier = Modifier,
                            onTap = {
                                val level = zoomState.floatValue.roundToInt().coerceIn(0, 2)
                                animateZoomTo(if (level < 2) level + 1f else 1f)
                            },
                        )
                    }
                }

                // The rail runs up behind the handle and the compact strip
                // instead of starting below them, so hours slide under a
                // translucent lane rather than stopping at a hard edge. The
                // overlap only changes with the pull-bar setting, so this
                // never remeasures during a zoom drag; the lane's own scrim is
                // what hides the rail again once the month grid owns that
                // space.
                Box(
                    Modifier.fillMaxWidth()
                    // Keep the rail above the month surface where the two
                    // surfaces overlap. The handle is explicitly above this
                    // layer, so its compact tap lane cannot be swallowed by
                    // the rail's large scroll container.
                    .zIndex(2f)
                        .requiredHeight(daySurfaceHeight + laneOverlap)
                        .offset {
                            IntOffset(
                                0,
                                with(density) {
                                    (calendarHeight.value + handleHeight - laneOverlap).roundToPx()
                                },
                            )
                        }
                        .clipToBounds(),
                ) {
                    val selectedMonthPage = monthPageFor(YearMonth.from(selected))
                    val monthPreviewPage by remember(monthPagerState, selectedMonthPage) {
                        derivedStateOf {
                            val distance = monthPagerState.getOffsetDistanceInPages(selectedMonthPage)
                            when {
                                distance < -.001f -> selectedMonthPage + 1
                                distance > .001f -> selectedMonthPage - 1
                                else -> selectedMonthPage
                            }.coerceIn(0, MonthPagerPageCount - 1)
                        }
                    }
                    val monthAgendaPreview = headingUsesMonthPager && agendaOwnsInputNow &&
                        monthPagerState.isScrollInProgress && isUserSettle(monthPagerState) &&
                        monthPreviewPage != selectedMonthPage
                    val selectedWeekPage = weekPageFor(selected, weekStart)
                    val weekPreviewPage by remember(weekPagerState, selectedWeekPage) {
                        derivedStateOf {
                            val distance = weekPagerState.getOffsetDistanceInPages(selectedWeekPage)
                            when {
                                distance < -.001f -> selectedWeekPage + 1
                                distance > .001f -> selectedWeekPage - 1
                                else -> selectedWeekPage
                            }.coerceIn(0, WeekPagerPageCount - 1)
                        }
                    }
                    val liveWeekAgendaPreview = !headingUsesMonthPager && agendaOwnsInputNow &&
                        isUserSettle(weekPagerState) && weekPreviewPage != selectedWeekPage
                    val weekAgendaPreviewDay = when {
                        liveWeekAgendaPreview -> weekStartForPage(weekPreviewPage, weekStart)
                            .plusDays(selected.weekdayColumn(weekStart).toLong())
                        weekAgendaHandoffDay != null -> weekAgendaHandoffDay
                        else -> null
                    }
                    val weekAgendaPreview = !headingUsesMonthPager && agendaOwnsInputNow &&
                        weekAgendaPreviewDay != null
                    DayPagerSurface(
                        state = dayPagerState,
                        events = events,
                        eventDateIndex = eventDateIndex,
                        tasksByDueDate = tasksByDueDate,
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            translationX = when {
                                monthAgendaPreview -> monthPagerState
                                    .getOffsetDistanceInPages(selectedMonthPage) * size.width
                                liveWeekAgendaPreview -> weekPagerState
                                    .getOffsetDistanceInPages(selectedWeekPage) * size.width
                                else -> 0f
                            }
                        },
                        interactionEnabled = interactionEnabled,
                        zoomState = currentZoom,
                        laneOverlap = laneOverlap,
                        agendaOwnsInput = agendaOwnsInputNow,
                        agendaScroll = agendaScroll,
                        onEvent = onEventClick,
                        onEventAction = onEventAction,
                        onEventDrop = onEventDrop,
                        onTaskDone = onTaskDone,
                        onTaskClick = onTaskClick,
                        onTaskAction = onTaskAction,
                        onTaskDrop = onTaskDrop,
                        onOpenDay = splitOpenDay,
                        onCreateEventOnDay = if (interactionEnabled) onCreateEventOnDay else null,
                    )
                    if (monthAgendaPreview) {
                        val previewMonth = monthForPage(monthPreviewPage)
                        val previewDay = previewMonth.atDay(
                            selected.dayOfMonth.coerceAtMost(previewMonth.lengthOfMonth()),
                        )
                        Box(
                            Modifier.fillMaxSize().graphicsLayer {
                                translationX = monthPagerState
                                    .getOffsetDistanceInPages(monthPreviewPage) * size.width
                            }.background(CalinoColors.Canvas).padding(top = laneOverlap),
                        ) {
                            SelectedDayAgendaPage(
                                day = previewDay,
                                dayEvents = remember(eventDateIndex, previewDay) { eventDateIndex.eventsOn(previewDay) },
                                dayTasks = tasksByDueDate[previewDay].orEmpty(),
                                active = false,
                                onEvent = null,
                                onEventAction = null,
                                onEventDrop = null,
                                onTaskDone = null,
                                onTaskClick = null,
                                onTaskAction = null,
                                onTaskDrop = null,
                                onOpenDay = null,
                            )
                        }
                    }
                    if (weekAgendaPreview) {
                        val previewDay = checkNotNull(weekAgendaPreviewDay)
                        Box(
                            Modifier.fillMaxSize().graphicsLayer {
                                translationX = if (liveWeekAgendaPreview) {
                                    weekPagerState
                                        .getOffsetDistanceInPages(weekPreviewPage) * size.width
                                } else {
                                    0f
                                }
                            }.background(CalinoColors.Canvas).padding(top = laneOverlap),
                        ) {
                            SelectedDayAgendaPage(
                                day = previewDay,
                                dayEvents = remember(eventDateIndex, previewDay) {
                                    eventDateIndex.eventsOn(previewDay)
                                },
                                dayTasks = tasksByDueDate[previewDay].orEmpty(),
                                active = false,
                                onEvent = null,
                                onEventAction = null,
                                onEventDrop = null,
                                onTaskDone = null,
                                onTaskClick = null,
                                onTaskAction = null,
                                onTaskDrop = null,
                                onOpenDay = null,
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

/**
 * The landscape month root: the grid pinned open on the left, the selected
 * day's agenda on the right, and a rule between them carrying the pane's own
 * collapse control. The zoom continuum is deliberately absent here — with the
 * day already beside the grid there is nothing for the month-to-day morph to
 * reveal.
 */
@Composable
private fun SplitHomeLayout(
    modifier: Modifier = Modifier,
    /** Bottom inset for the host's feedback lane; this layout has no zoom
     * canvas to keep clear of it. */
    bottomClearance: () -> Dp = { CalinoSpacing.PillClearance },
    morphFraction: Float,
    splitProgress: Float,
    windowWidth: Dp,
    hingeStartDp: Float?,
    hingeBandDp: Float,
    selected: LocalDate,
    weekStart: CalinoWeekStart,
    events: List<CalEvent>,
    eventDateIndex: EventDateIndex,
    journals: List<JournalEntry>,
    tasksByDueDate: Map<LocalDate, List<CalTask>>,
    dayPagerState: PagerState,
    monthPagerState: PagerState,
    interactionEnabled: Boolean,
    dayPaneCollapsed: Boolean,
    onToggleDayPane: () -> Unit,
    sharedDayPane: SplitDayPaneState?,
    dayPaneExternallyHosted: Boolean,
    onOpenMenu: (() -> Unit)?,
    onMonthYearClick: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    onDay: (LocalDate) -> Unit,
    onEventClick: ((CalEvent) -> Unit)?,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)?,
    onEventDrop: (CalEvent, LocalDate) -> Unit,
    onTaskClick: ((CalTask) -> Unit)?,
    onTaskAction: (TaskMenuAction, CalTask) -> Unit,
    onTaskDrop: (CalTask, LocalDate) -> Unit,
    onTaskDone: (CalTask, Boolean) -> Unit,
    onAddOn: (LocalDate) -> Unit,
) {
    // The grid is drawn at its detailed endpoint and stays there. MonthPager
    // reads this as a plain State, so a constant is all the zoom it needs.
    val pinnedZoom = remember { mutableFloatStateOf(2f) }
    // The pinned grid carries the second level's selected-day marker, so it
    // owes the reader the second level's motion as well. That motion is not an
    // animation of its own: the marker is simply where the day pane currently
    // is, read from the pager every frame. Running a second spring beside the
    // pane's scroll put the two on different clocks, and the marker visibly
    // arrived after the day it was naming.
    val selectedDayPage = dayPageFor(selected)
    val daySelectorTravel = remember(dayPagerState, selectedDayPage) {
        derivedStateOf {
            // Distance from where the pane is to the committed day's page, so
            // it closes to zero as the pane settles and the marker lands with
            // it. A swipe of the pane itself drives it the same way.
            val distance = dayPagerState.getOffsetDistanceInPages(selectedDayPage)
            if (abs(distance) <= .001f) null else distance
        }
    }
    val settledPaneWidth = sharedDayPane?.width ?: animatedDayPaneWidth(dayPaneCollapsed)
    // The pane grows with the grid settling rather than arriving already open,
    // so an unfold reads as one motion.
    val restingWidth = settledPaneWidth * morphFraction
    // Folding drives the two panes towards equal shares. The rule between them
    // is 44dp wide, so an even split is half of what is left after it.
    val evenWidth = ((windowWidth - 44.dp) / 2f).coerceAtLeast(0.dp)
    val paneWidth = lerpDp(restingWidth, evenWidth, splitProgress.coerceIn(0f, 1f))
    // Half open, the crease is a real edge: put the rule in the band so
    // neither pane straddles it.
    val hingeSplit = hingeStartDp != null && hingeStartDp > 0f && !dayPaneCollapsed

    Row(modifier.fillMaxSize()) {
        Column(
            if (hingeSplit) {
                Modifier.width(hingeStartDp!!.dp).fillMaxHeight()
            } else {
                Modifier.weight(1f).fillMaxHeight()
            },
        ) {
            MonthHeading(
                day = selected,
                onMonthYearClick = onMonthYearClick,
                headingPagerState = monthPagerState,
                monthForHeadingPage = ::monthForPage,
                onOpenMenu = onOpenMenu,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onToday = onToday,
            )
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                // The wide layout draws the grid directly rather than through the
                // zoom canvas, so it has to keep the feedback lane clear itself:
                // a first-run notice floats over the bottom of this pane, and the
                // last week row was disappearing under it.
                val gridHeight = (maxHeight - bottomClearance()).coerceAtLeast(0.dp)
                MonthPager(
                    state = monthPagerState,
                    selected = selected,
                    weekStart = weekStart,
                    events = events,
                    eventDateIndex = eventDateIndex,
                    journals = journals,
                    tasksByDueDate = tasksByDueDate,
                    zoomState = pinnedZoom,
                    compactGridHeight = gridHeight,
                    detailedGridHeight = gridHeight,
                    visibleGridHeight = { gridHeight },
                    compactDay = selected,
                    compactSelectorIndex = { selected.weekdayColumn(weekStart).toFloat() },
                    compactDayPagerTravel = { daySelectorTravel.value },
                    monthSelectorCrossing = { null },
                    selectionVisibleWhenExpanded = !dayPaneCollapsed,
                    compactBoundaryTransition = false,
                    compactLaneOwnedByWeek = remember { mutableStateOf(false) },
                    modifier = Modifier.fillMaxSize(),
                    // No vertical zoom drag in this layout, so the pager is
                    // the sole owner of the pointer stream over the grid.
                    gestureModifier = Modifier,
                    userScrollEnabled = interactionEnabled,
                    onDay = { date -> if (interactionEnabled) onDay(date) },
                    onEventClick = onEventClick,
                    onEventAction = onEventAction,
                )
            }
        }
        if (hingeSplit) {
            Spacer(Modifier.width((hingeBandDp.dp - 44.dp).coerceAtLeast(0.dp)).fillMaxHeight())
        }
        if (dayPaneExternallyHosted) {
            Spacer(Modifier.width(44.dp + paneWidth).fillMaxHeight())
            return@Row
        }
        DayPaneDivider(collapsed = dayPaneCollapsed, onToggle = onToggleDayPane)
        if (paneWidth > 0.dp) {
            DayPane(
                state = dayPagerState,
                eventDateIndex = eventDateIndex,
                tasksByDueDate = tasksByDueDate,
                interactionEnabled = interactionEnabled,
                modifier = (if (hingeSplit) Modifier.weight(1f) else Modifier.width(paneWidth))
                    .fillMaxHeight()
                    .clipToBounds(),
                onEventClick = { _, event -> onEventClick?.invoke(event) },
                onEventAction = onEventAction,
                onTaskClick = onTaskClick,
                onTaskAction = onTaskAction,
                onTaskDrop = onTaskDrop,
                onTaskDone = onTaskDone,
                onAdd = onAddOn,
            )
        }
    }
}

private fun smoothStep(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
private fun MonthHeading(
    day: LocalDate,
    onMonthYearClick: () -> Unit,
    headingPagerState: PagerState?,
    monthForHeadingPage: ((Int) -> YearMonth)?,
    onOpenMenu: (() -> Unit)?,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
) = CalinoMonthHeading(
    day = day,
    onMonthYearClick = onMonthYearClick,
    onOpenMenu = onOpenMenu,
    onPreviousMonth = onPreviousMonth,
    onNextMonth = onNextMonth,
    onToday = onToday,
    showToday = day != LocalCalinoNow.current.today,
    // The grid's own selection pill says which day is selected and the week
    // rail down its left edge says which week, so the heading needs neither.
    subtitle = null,
    monthPagerState = headingPagerState,
    monthForPage = monthForHeadingPage,
)

/**
 * The compact week row is drawn in exactly one place, by [drawCompactWeekRow],
 * and both the week pager and the month canvas go through it. They used to
 * paint the same row from two independent trees that agreed only by
 * convention, and the conventions had drifted: the numbers landed on
 * different subpixels, days outside the displayed month kept their full ink
 * in one and not the other, and the markers came out in a different order.
 * Every one of those differences showed up as a flinch the moment a
 * horizontal drag handed the row from one renderer to the other.
 */
private val CompactWeekDateStyle =
    ComposeTextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Medium)

private val CompactWeekWeekdayStyle = ComposeTextStyle(fontSize = 10.sp)

/** Everything [drawCompactWeekRow] needs, measured once per week. */
private class CompactWeekRowVisual(
    val dates: List<LocalDate>,
    val weekdayLayouts: List<TextLayoutResult>,
    val dateLayouts: List<TextLayoutResult>,
    val markers: List<List<CalEvent>>,
    val inMonth: List<Boolean>,
    val today: LocalDate,
)

/**
 * [anchorDay] decides which month the row belongs to, and so which of its days
 * are drawn as spill-over from a neighbouring month. The month canvas anchors
 * on the day it is showing compactly; the week pager anchors on the day its
 * page carries, which is the same day.
 */
@Composable
private fun rememberCompactWeekRowVisual(
    firstDay: LocalDate,
    weekStart: CalinoWeekStart,
    events: List<CalEvent>,
    eventDateIndex: EventDateIndex,
    anchorDay: LocalDate,
): CompactWeekRowVisual {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val today = LocalCalinoNow.current.today
    val eventDensity = LocalCalinoPreferences.current.eventDensity
    val locale = LocalCalinoLocale
    return remember(firstDay, weekStart, events, eventDateIndex, anchorDay, today, eventDensity, density, measurer, locale) {
        val dates = List(7) { firstDay.plusDays(it.toLong()) }
        val anchorMonth = YearMonth.from(anchorDay)
        CompactWeekRowVisual(
            dates = dates,
            weekdayLayouts = weekdayLetters(weekStart, locale).map {
                measurer.measure(it, CompactWeekWeekdayStyle)
            },
            dateLayouts = dates.map {
                measurer.measure(it.dayOfMonth.toString(), CompactWeekDateStyle)
            },
            markers = dates.map { date ->
                // Same lane priority the expanded month uses, so a day's dots
                // do not reshuffle on the way between the two surfaces.
                eventDateIndex.eventsOn(date)
                    .sortedBy(::expandedMonthEventPriority)
                    .take(monthCellMarkerCap(eventDensity, 4))
            },
            inMonth = dates.map { YearMonth.from(it) == anchorMonth },
            today = today,
        )
    }
}

/**
 * Paints one week into the band between [bandTop] and [bandTop] + [bandHeight],
 * with the selection pill sitting at [selectorIndex] -- a fractional column, so
 * the pill travels with a drag instead of jumping between days.
 */
private fun DrawScope.drawCompactWeekRow(
    visual: CompactWeekRowVisual,
    colors: CalinoPalette,
    selectorIndex: Float,
    bandTop: Float,
    bandHeight: Float,
    alpha: Float = 1f,
    gutterPx: Float = 0f,
) {
    if (alpha <= .001f) return
    // Fast multi-page pager travel may transiently exceed the row. Boundary
    // crossings themselves stay in 0..6 and traverse the visible columns.
    val selector = selectorIndex.coerceIn(-1f, 7f)
    val paddingPx = CompactWeekMetrics.HorizontalPadding.toPx()
    // The week-number rail is carved out of the content width, so the row's
    // right edge stays put whether or not the numbers are showing.
    val insetPx = paddingPx + gutterPx
    val cellWidthPx = ((size.width - insetPx - paddingPx) / 7f).coerceAtLeast(0f)
    val weekdayHeightPx = visual.weekdayLayouts.maxOf { it.size.height }.toFloat()
    val weekdayGapPx = 4.dp.toPx()
    val dateSizePx = 22.dp.toPx()
    val dateGapPx = 1.dp.toPx()
    val markerGapPx = 3.dp.toPx()
    val markerBandPx = 7.dp.toPx()
    val contentHeightPx =
        weekdayHeightPx + weekdayGapPx + dateSizePx + dateGapPx + markerBandPx
    val contentTop = bandTop + (bandHeight - contentHeightPx) / 2f
    val dateTop = contentTop + weekdayHeightPx + weekdayGapPx
    val markerAreaTop = dateTop + dateSizePx + dateGapPx

    fun faded(color: Color, factor: Float = 1f) =
        color.copy(alpha = color.alpha * alpha * factor)

    fun selectionWeight(column: Int) =
        (1f - abs(selector - column.toFloat())).coerceIn(0f, 1f)

    // One pill for the whole row: its position is what makes Monday to Tuesday
    // a physical move rather than two cells swapping backgrounds.
    val pillHeightPx = min(CompactWeekMetrics.PillHeight.toPx(), bandHeight)
    val pillTopLeft = Offset(
        insetPx + cellWidthPx * selector,
        bandTop + (bandHeight - pillHeightPx) / 2f,
    )
    val pillSize = Size(cellWidthPx, pillHeightPx)
    val pillCorner = CornerRadius(CompactWeekMetrics.PillRadius.toPx())
    drawRoundRect(
        color = faded(colors.SelectionFill.copy(alpha = colors.SelectionFill.alpha * .95f)),
        topLeft = pillTopLeft,
        size = pillSize,
        cornerRadius = pillCorner,
    )
    if (colors.SelectionBorder.alpha > 0f) {
        // Inset by half the stroke so the edge lands inside the pill rather
        // than straddling its bounds and reading a pixel wider than the fill.
        val strokePx = 1.dp.toPx()
        drawRoundRect(
            color = faded(colors.SelectionBorder),
            topLeft = pillTopLeft + Offset(strokePx / 2f, strokePx / 2f),
            size = Size(pillSize.width - strokePx, pillSize.height - strokePx),
            cornerRadius = pillCorner,
            style = Stroke(width = strokePx),
        )
    }

    repeat(7) { column ->
        val date = visual.dates[column]
        val cellLeft = insetPx + cellWidthPx * column
        val weight = selectionWeight(column)
        val isToday = date == visual.today
        if (isToday) {
            // Today keeps its own identity under the moving selector.
            drawCircle(
                color = faded(colors.Accent),
                radius = dateSizePx / 2f,
                center = Offset(cellLeft + cellWidthPx / 2f, dateTop + dateSizePx / 2f),
            )
        }
        val dateLayout = visual.dateLayouts[column]
        drawText(
            dateLayout,
            topLeft = Offset(
                cellLeft + (cellWidthPx - dateLayout.size.width) / 2f,
                dateTop + (dateSizePx - dateLayout.size.height) / 2f,
            ),
            color = faded(
                if (isToday) {
                    colors.OnAccent
                } else {
                    lerpColor(
                        if (visual.inMonth[column]) colors.Ink2 else colors.Ink3.copy(.5f),
                        colors.OnSelection,
                        weight,
                    )
                },
            ),
        )

        val dayMarkers = visual.markers[column]
        val widths = FloatArray(dayMarkers.size) {
            if (dayMarkers[it].allDay) 18.dp.toPx() else 5.dp.toPx()
        }
        val totalGapPx = markerGapPx * (widths.size - 1).coerceAtLeast(0)
        var rawTotal = totalGapPx
        widths.forEach { width -> rawTotal += width }
        val markerScale = if (rawTotal > 0f) {
            min(1f, (cellWidthPx - totalGapPx).coerceAtLeast(1f) / rawTotal)
        } else {
            1f
        }
        var markerLeft = cellLeft + (cellWidthPx - rawTotal * markerScale) / 2f
        dayMarkers.forEachIndexed { index, event ->
            val markerWidth = widths[index] * markerScale
            val markerHeight = if (event.allDay) 3.dp.toPx() else 5.dp.toPx()
            drawRoundRect(
                color = faded(colors.eventFill(colors.forEvent(Color(event.color)))),
                topLeft = Offset(markerLeft, markerAreaTop + (markerBandPx - markerHeight) / 2f),
                size = Size(markerWidth, markerHeight),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
            markerLeft += markerWidth + markerGapPx
        }
    }

    // Headings last, so a selected column's letter reads over its pill.
    repeat(7) { column ->
        val layout = visual.weekdayLayouts[column]
        drawText(
            layout,
            topLeft = Offset(
                insetPx + cellWidthPx * column + (cellWidthPx - layout.size.width) / 2f,
                contentTop,
            ),
            color = faded(lerpColor(colors.Ink3, colors.OnSelection, selectionWeight(column))),
        )
    }
}

@Composable
private fun WeekStrip(
    state: PagerState,
    day: LocalDate,
    displayedWeekDay: LocalDate,
    weekStart: CalinoWeekStart,
    events: List<CalEvent>,
    eventDateIndex: EventDateIndex,
    tasksByDueDate: Map<LocalDate, List<CalTask>>,
    gestureModifier: Modifier,
    interactionEnabled: Boolean,
    onUserSwipeStart: () -> Unit,
    modifier: Modifier = Modifier,
    onDay: (LocalDate) -> Unit,
) {
    val semanticsModifier = if (interactionEnabled) Modifier else Modifier.clearAndSetSemantics { }
    val currentOnUserSwipeStart = rememberUpdatedState(onUserSwipeStart)
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val observeHorizontalSwipe = Modifier.pointerInput(interactionEnabled, touchSlop) {
        if (interactionEnabled) {
            awaitEachGesture {
                val down = awaitFirstDown(
                    requireUnconsumed = false,
                    pass = PointerEventPass.Initial,
                )
                var lastPosition = down.position
                var totalX = 0f
                var totalY = 0f
                var axisDecided = false
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    val delta = change.position - lastPosition
                    lastPosition = change.position
                    totalX += delta.x
                    totalY += delta.y
                    if (!axisDecided &&
                        (abs(totalX) > touchSlop || abs(totalY) > touchSlop)
                    ) {
                        axisDecided = true
                        if (abs(totalX) > abs(totalY)) {
                            currentOnUserSwipeStart.value()
                        }
                    }
                }
            }
        }
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(CompactWeekMetrics.Height)
            .then(observeHorizontalSwipe)
            .then(gestureModifier)
            .then(semanticsModifier)
            .clipToBounds(),
    ) {
        // The pill is bound to the day each page is showing -- nothing else.
        //
        // It used to be derived from the day pager's live offset, with a settle
        // handoff and a spring behind it. On a surface that pages under the
        // pill those three disagree: the offset is measured in the committed
        // week's columns while the page being drawn is the neighbouring week,
        // so a week crossing put the pill on the far side of the incoming week,
        // and holding the drag let the spring and the week preview's own
        // animation walk it through days that were never the destination.
        //
        // A page knows which day it is showing. Reading the column off that day
        // makes every one of those states unrepresentable: there is no clock,
        // no handoff frame, and nothing to disagree with, because the indicator
        // and the date under it are the same fact.
        HorizontalPager(
            state = state,
            // No padding here: the shared row insets itself exactly as the
            // month canvas does, and a page narrower than the screen would
            // travel a different distance per week than the month pager.
            modifier = Modifier.fillMaxSize().testTag("week-pager"),
            beyondViewportPageCount = 0,
            userScrollEnabled = interactionEnabled,
            key = { page -> page },
        ) { page ->
            val pageWeekStart = weekStartForPage(page, weekStart)
            val pageDay = weekStripPageDay(
                pageWeekStart = pageWeekStart,
                displayedWeekDay = displayedWeekDay,
                committedColumn = day.weekdayColumn(weekStart),
                weekStart = weekStart,
            )
            // [pageDay] is the previewed day on the week being revealed and the
            // committed weekday on any week merely sliding past, so this one
            // expression already places the pill correctly on both.
            WeekStripPage(
                firstDay = pageWeekStart,
                weekStart = weekStart,
                selected = pageDay,
                indicatorIndex = pageDay.weekdayColumn(weekStart).toFloat(),
                events = events,
                eventDateIndex = eventDateIndex,
                tasksByDueDate = tasksByDueDate,
                interactionEnabled = interactionEnabled,
                onDay = onDay,
            )
        }
    }
}

@Composable
private fun WeekStripPage(
    firstDay: LocalDate,
    weekStart: CalinoWeekStart,
    selected: LocalDate,
    indicatorIndex: Float,
    events: List<CalEvent>,
    eventDateIndex: EventDateIndex,
    tasksByDueDate: Map<LocalDate, List<CalTask>>,
    interactionEnabled: Boolean,
    onDay: (LocalDate) -> Unit,
) {
    val visual = rememberCompactWeekRowVisual(firstDay, weekStart, events, eventDateIndex, selected)
    val colors = CalinoColors
    val today = LocalCalinoNow.current.today
    val fullDateFormatter = localizedDateFormatter("EEEE, MMMM d")
    val showWeekNumbers = LocalCalinoPreferences.current.showWeekNumbers
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val weekNumberLayout = remember(firstDay, showWeekNumbers, density, textMeasurer) {
        if (showWeekNumbers) {
            textMeasurer.measure(
                text = isoWeekNumber(firstDay).toString(),
                style = ComposeTextStyle(fontSize = 10.sp, lineHeight = 12.sp),
            )
        } else {
            null
        }
    }
    val weekGutter = if (showWeekNumbers) CompactWeekMetrics.WeekGutterWidth else 0.dp
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val gutterPx = weekGutter.toPx()
            drawCompactWeekRow(
                visual = visual,
                colors = colors,
                selectorIndex = indicatorIndex,
                bandTop = 0f,
                bandHeight = size.height,
                gutterPx = gutterPx,
            )
            weekNumberLayout?.let { layout ->
                val paddingPx = CompactWeekMetrics.HorizontalPadding.toPx()
                drawText(
                    layout,
                    topLeft = Offset(
                        paddingPx + (gutterPx - layout.size.width) / 2f,
                        (size.height - layout.size.height) / 2f,
                    ),
                    color = colors.Ink3.copy(alpha = colors.Ink3.alpha * .75f),
                )
            }
        }
        // The row itself is painted; these lanes exist only to be touched and
        // to be read out. Keeping them free of any drawing is what stops a
        // second version of the row from growing back.
        Row(
            Modifier.fillMaxSize().padding(
                start = CompactWeekMetrics.HorizontalPadding + weekGutter,
                end = CompactWeekMetrics.HorizontalPadding,
            ),
        ) {
            visual.dates.forEach { date ->
                val tasksDueCount = openTasksDueOn(tasksByDueDate[date].orEmpty(), date).size
                val selectedLabel = if (date == selected) stringResource(R.string.cal_selected) else null
                val todayLabel = if (date == today) stringResource(R.string.cal_today) else null
                val tasksDueLabel = if (tasksDueCount > 0) pluralStringResource(R.plurals.cal_open_tasks_due, tasksDueCount, tasksDueCount) else null
                val dateDescription = buildString {
                    append(date.format(fullDateFormatter))
                    selectedLabel?.let { append(", ").append(it) }
                    todayLabel?.let { append(", ").append(it) }
                    tasksDueLabel?.let { append(", ").append(it) }
                }
                Box(
                    Modifier.weight(1f)
                        .fillMaxHeight()
                        .then(
                            if (interactionEnabled) {
                                Modifier.clickable { onDay(date) }
                                    .semantics(mergeDescendants = true) { contentDescription = dateDescription }
                            } else {
                                Modifier.clearAndSetSemantics { }
                            },
                        ),
                )
            }
        }
    }
}

/** Centre of a compact task row's checkbox: its 8dp inset plus half a 36dp box. */
private val CompactTaskCheckboxCentre = 26.dp

/** Left edge of that checkbox, which is what a task row lines up by. */
private val CompactTaskCheckboxLeading = 15.5.dp

/**
 * The tasks-due block, shared so a day reads the same in the week strip's lane
 * and in the day pane: one collapsible header, and rows pulled left by their
 * checkbox inset so the circles line up with the header rather than sitting
 * indented under it.
 */
@Composable
private fun DayTasksSection(
    day: LocalDate,
    dayTasks: List<CalTask>,
    onTaskDone: ((CalTask, Boolean) -> Unit)?,
    onTaskClick: ((CalTask) -> Unit)?,
    onTaskAction: ((TaskMenuAction, CalTask) -> Unit)?,
    onTaskDrop: ((CalTask, LocalDate) -> Unit)?,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    if (dayTasks.isEmpty()) return
    val preferences = LocalCalinoPreferences.current
    val fullDateFormatter = localizedDateFormatter("EEEE, MMMM d")
    val dueDateLabel = day.format(fullDateFormatter)
    val expanded = preferences.dayTasksExpanded
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) -90f else 90f,
        animationSpec = tween(180),
        label = "day tasks chevron",
    )
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 32.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(
                    enabled = enabled,
                    onClickLabel = stringResource(if (expanded) R.string.cal_collapse_tasks_due else R.string.cal_expand_tasks_due, dueDateLabel),
                ) { preferences.setDayTasksExpanded(!expanded) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                pluralStringResource(R.plurals.cal_tasks_due_heading, dayTasks.count { !it.closed }, dayTasks.count { !it.closed }),
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = CalinoColors.Green,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = CalinoIcons.ChevronRight,
                contentDescription = null,
                tint = CalinoColors.Green,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer { rotationZ = chevronRotation },
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(180)) + fadeIn(tween(140)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
        ) {
            Column(
                Modifier.offset(x = -CompactTaskCheckboxLeading),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                val taskLookup = LocalTaskLookup.current
                nestWithinList(dayTasks, taskLookup).forEach { row ->
                    when (row) {
                        // Indented to the checkbox column, like the rows: the
                        // rail drops from where the parent's own checkbox would
                        // have been, not from the block's edge.
                        is TaskListRow.AbsentParent -> AbsentParentRow(
                            parent = row.parent,
                            railOffset = CompactTaskCheckboxCentre,
                            onClick = onTaskClick?.let { callback -> { callback(row.parent) } },
                        )

                        is TaskListRow.Item -> CalendarTaskRow(
                            task = row.task,
                            onTaskDone = onTaskDone?.let { callback -> { done -> callback(row.task, done) } },
                            onTaskClick = onTaskClick?.let { callback -> { callback(row.task) } },
                            onTaskAction = onTaskAction?.let { callback -> { action, target -> callback(action, target) } },
                            onTaskDrop = onTaskDrop,
                            depth = row.depth,
                            nestingLines = row.nestingLines,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarTaskRow(
    task: CalTask,
    onTaskDone: ((Boolean) -> Unit)?,
    onTaskClick: (() -> Unit)?,
    onTaskAction: ((TaskMenuAction, CalTask) -> Unit)?,
    onTaskDrop: ((CalTask, LocalDate) -> Unit)? = null,
    depth: Int = 0,
    nestingLines: List<Boolean> = emptyList(),
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember(task.id) { mutableStateOf(false) }
    val baseDate = task.due ?: LocalCalinoNow.current.today

    Column(modifier.fillMaxWidth()) {
        Row(
            // No card behind these rows, so the connector has to join the two
            // checkboxes itself: down from the parent's, across into the
            // child's, and up over the gap between the rows.
            Modifier.fillMaxWidth().taskNestIndent(
                depth,
                nestingLines,
                elbowInset = 14.dp,
                railOffset = CompactTaskCheckboxCentre,
                railOverhang = 10.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskRow(
                task = task,
                modifier = Modifier.weight(1f),
                onCheckedChange = onTaskDone,
                onClick = onTaskClick,
                onLongClick = if (onTaskAction != null) { { menuOpen = true } } else null,
                onDragEnd = onTaskDrop?.let { callback -> { offset ->
                    if (abs(offset.y) > 36f) callback(task, baseDate.plusDays((offset.y / 76f).roundToInt().toLong()))
                } },
                compact = true,
            )
        }
        TaskActionMenu(
            task = task,
            expanded = menuOpen,
            onDismiss = { menuOpen = false },
            onAction = { action -> onTaskAction?.invoke(action, task) },
        )
    }
}

@Composable
private fun MonthPager(
    state: PagerState,
    selected: LocalDate,
    weekStart: CalinoWeekStart,
    events: List<CalEvent>,
    eventDateIndex: EventDateIndex,
    journals: List<JournalEntry>,
    tasksByDueDate: Map<LocalDate, List<CalTask>>,
    zoomState: androidx.compose.runtime.State<Float>,
    compactGridHeight: Dp,
    detailedGridHeight: Dp,
    visibleGridHeight: () -> Dp,
    compactDay: LocalDate,
    compactSelectorIndex: () -> Float,
    compactDayPagerTravel: () -> Float?,
    monthSelectorCrossing: () -> MonthSelectorCrossing?,
    // The expanded month normally drops its selected-day marker: on a phone
    // the open grid is the only surface there is, and the day it was opened
    // from is not what the reader is looking at. Beside a day pane it is,
    // so the marker the second level uses stays on to name the day the pane
    // is showing.
    selectionVisibleWhenExpanded: Boolean = false,
    compactBoundaryTransition: Boolean,
    compactLaneOwnedByWeek: androidx.compose.runtime.State<Boolean>,
    modifier: Modifier,
    gestureModifier: Modifier,
    userScrollEnabled: Boolean,
    onDay: (LocalDate) -> Unit,
    onEventClick: ((CalEvent) -> Unit)? = null,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)? = null,
) {
    val compactPreviewVisible by remember(zoomState) {
        derivedStateOf { zoomState.value < .999f }
    }
    val monthInteractive by remember(zoomState) {
        derivedStateOf { zoomState.value >= .2f }
    }
    // StaticMonthGrid owns the compact endpoint as well as the expanded
    // month. The week pager remains an interaction/preview layer, so the
    // selected week never fades out while a second idle row fades in.
    // Hidden outright while the week pager is previewing another week: at the
    // compact endpoint the only thing this canvas contributes is the very row
    // the strip is drawing, and two copies of it would read as a double strip.
    val monthVisualAlpha = remember(zoomState, compactLaneOwnedByWeek) {
        derivedStateOf {
            // The week pager is only actually mounted below the endpoint
            // handoff. A week pager syncing in the background must never hide
            // the whole month canvas during the level 2 -> 1 settle.
            if (monthCanvasVisibleDuringWeekPreview(
                    zoom = zoomState.value,
                    weekPreviewActive = compactLaneOwnedByWeek.value,
                    endpointHandoff = MonthEndpointBlendEnd,
                )
            ) 1f else 0f
        }
    }
    Box(modifier.clipToBounds().then(gestureModifier)) {
        fun effectiveMonth(page: Int): YearMonth {
            val pagerMonth = monthForPage(page)
            val compactTargetPage = compactBoundaryTransition && page == state.currentPage && compactPreviewVisible
            return if (compactTargetPage) YearMonth.from(compactDay) else pagerMonth
        }

        HorizontalPager(
            state = state,
            modifier = Modifier.fillMaxSize().testTag("month-pager"),
            // The in-viewport neighbour is still composed during a swipe.
            // Keeping two extra full day surfaces mounted made every zoom
            // frame measure five rail/agenda trees unnecessarily.
            beyondViewportPageCount = 0,
            userScrollEnabled = userScrollEnabled,
            // Page identity is stable while boundary preview content changes.
            // Re-keying from transient preview state would recreate the page
            // mid-gesture and can cause a jump or blank frame.
            key = { page -> page },
        ) { page ->
            val pagerMonth = monthForPage(page)
            // While compacting, the visible row belongs to the targeted day,
            // not necessarily to the month page that is still settling. This
            // keeps a boundary swipe from briefly exposing the first row of
            // the old/next month.
            val compactTargetPage = compactBoundaryTransition && page == state.currentPage && compactPreviewVisible
            val pageMonth = effectiveMonth(page)
            val pageSelected = pageMonth.atDay(
                (if (compactTargetPage) compactDay.dayOfMonth else selected.dayOfMonth)
                    .coerceAtMost(pageMonth.lengthOfMonth()),
            )
            val monthLayer = Modifier
                .fillMaxWidth()
                .requiredHeight(detailedGridHeight)
            Box(Modifier.fillMaxSize()) {
                Box(monthLayer) {
                    StaticMonthGrid(
                        selected = pageSelected,
                        month = pageMonth,
                        weekStart = weekStart,
                        events = events,
                        eventDateIndex = eventDateIndex,
                        journals = journals,
                        tasksByDueDate = tasksByDueDate,
                        visualAlpha = monthVisualAlpha,
                        zoomState = zoomState,
                        compactGridHeight = compactGridHeight,
                        detailedGridHeight = detailedGridHeight,
                        visibleGridHeight = visibleGridHeight,
                        compactDay = compactDay,
                        compactSelectorIndex = compactSelectorIndex,
                        compactDayPagerTravel = compactDayPagerTravel,
                        monthSelectorCrossing = monthSelectorCrossing,
                        // Each page marks the day it would select. The marker
                        // leaves with its page and arrives with the next, so a
                        // month swipe fades it along with the finger and the
                        // settle has nothing left to move.
                        monthSelectorAlpha = {
                            (1f - 2f * abs(state.getOffsetDistanceInPages(page))).coerceIn(0f, 1f)
                        },
                        selectionVisibleWhenExpanded = selectionVisibleWhenExpanded,
                        interactionEnabled = monthInteractive,
                        onDay = onDay,
                        onEventClick = onEventClick,
                        onEventAction = onEventAction,
                    )
                }
            }
        }
    }
}

/**
 * One canvas owns the compact-to-detailed month morph. Keeping the row
 * geometry in one draw pass avoids crossfading two full month grids with
 * different row heights, which both looked like a ghosted double calendar
 * and forced the renderer to maintain two large layers.
 */
@Composable
private fun MorphingMonthGrid(
    selected: LocalDate,
    month: YearMonth,
    weekStart: CalinoWeekStart,
    events: List<CalEvent>,
    journals: List<JournalEntry>,
    zoomState: androidx.compose.runtime.State<Float>,
    compactGridHeight: Dp,
    detailedGridHeight: Dp,
    interactionEnabled: Boolean,
    targetHeight: Dp,
    onDay: (LocalDate) -> Unit,
) {
    // Hoisted once: draw scopes cannot read the palette's composition local.
    val colors = CalinoColors
    // Read here rather than inside the draw scope, which is not composable.
    val today = LocalCalinoNow.current.today
    val locale = LocalCalinoLocale
    val eventDensity = LocalCalinoPreferences.current.eventDensity
    val geometry = remember(month, weekStart) { monthGridGeometry(month, weekStart) }
    val start = geometry.start
    val rows = geometry.rows
    val monthEvents = remember(events, geometry) { monthEventIndex(events, month, weekStart) }
    val monthJournalDates = remember(journals, geometry) { monthJournalDates(journals, month, weekStart) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val dateStyle = remember {
        ComposeTextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
    val weekdayStyle = remember { ComposeTextStyle(fontSize = 10.sp) }
    val eventStyle = remember { ComposeTextStyle(fontSize = 10.5.sp, lineHeight = 12.sp) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val horizontalPadding = CompactWeekMetrics.HorizontalPadding
        val headerHeight = 22.dp
        val cellWidth = ((maxWidth - horizontalPadding * 2) / 7).coerceAtLeast(0.dp)
        val eventTextMaxWidth = with(density) {
            (cellWidth - 2.dp - 8.dp - 3.dp).toPx().roundToInt().coerceAtLeast(1)
        }
        val dateLayouts = remember(geometry, density) {
            List(rows * 7) { index ->
                textMeasurer.measure(
                    start.plusDays(index.toLong()).dayOfMonth.toString(),
                    dateStyle,
                )
            }
        }
        val weekdayLayouts = remember(density, weekStart, locale) {
            weekdayLetters(weekStart, locale).map { textMeasurer.measure(it, weekdayStyle) }
        }
        val eventLayouts = remember(geometry, events, eventTextMaxWidth, density) {
            buildMap {
                monthEvents.values.flatten().forEach { event ->
                    put(
                        event.id,
                        textMeasurer.measure(
                            event.title,
                            eventStyle,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            constraints = Constraints(maxWidth = eventTextMaxWidth),
                        ),
                    )
                }
            }
        }
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                val zoom = zoomState.value.coerceIn(0f, 2f)
                val detailProgress = smoothStep((zoom - 1f).coerceIn(0f, 1f))
                val compactReveal = if (zoom < 1f) {
                    smoothStep(
                        ((zoom - MonthEndpointBlendStart) /
                            (1f - MonthEndpointBlendStart)).coerceIn(0f, 1f),
                    )
                } else {
                    1f
                }
                val revealAlpha = compactReveal
                val horizontalPaddingPx = with(density) { horizontalPadding.toPx() }
                val headerHeightPx = with(density) { headerHeight.toPx() }
                val compactHeightPx = with(density) { compactGridHeight.toPx() }
                val detailedHeightPx = with(density) { detailedGridHeight.toPx() }
                val gridHeightPx = compactHeightPx + (detailedHeightPx - compactHeightPx) * detailProgress
                val cellWidthPx = ((size.width - horizontalPaddingPx * 2f) / 7f).coerceAtLeast(0f)
                val rowHeightPx = ((gridHeightPx - headerHeightPx) / rows).coerceAtLeast(0f)
                val dateSizePx = with(density) {
                    (22.dp.toPx() + (25.dp.toPx() - 22.dp.toPx()) * detailProgress)
                }
                val dateTopPaddingPx = with(density) { 2.dp.toPx() }
                val dateGapPx = with(density) { 1.dp.toPx() }
                val eventMarkerGapPx = with(density) { 3.dp.toPx() }
                val journalRadiusPx = with(density) { 2.dp.toPx() }
                val chipHeightPx = with(density) { 20.dp.toPx() }
                val chipHorizontalPaddingPx = with(density) { 2.dp.toPx() }
                val chipTextStartPx = with(density) { 8.dp.toPx() }

                fun faded(color: Color, factor: Float = 1f): Color =
                    color.copy(alpha = color.alpha * revealAlpha * factor.coerceIn(0f, 1f))

                weekdayLetters(weekStart, locale).forEachIndexed { column, _ ->
                    val layout = weekdayLayouts[column]
                    drawText(
                        layout,
                        topLeft = Offset(
                            horizontalPaddingPx + cellWidthPx * column + (cellWidthPx - layout.size.width) / 2f,
                            (headerHeightPx - layout.size.height) / 2f,
                        ),
                        color = faded(colors.Ink3),
                    )
                }

                repeat(rows * 7) { index ->
                    val row = index / 7
                    val column = index % 7
                    val date = start.plusDays(index.toLong())
                    val cellLeft = horizontalPaddingPx + cellWidthPx * column
                    val cellTop = headerHeightPx + rowHeightPx * row
                    val isSelected = date == selected
                    val isToday = date == today
                    val cellFill = if (isToday) colors.AccentSoft.copy(alpha = .45f) else Color.Transparent
                    if (cellFill != Color.Transparent) {
                        drawRoundRect(
                            color = faded(cellFill),
                            topLeft = Offset(cellLeft, cellTop),
                            size = Size(cellWidthPx, rowHeightPx),
                            cornerRadius = CornerRadius(with(density) { 4.dp.toPx() }),
                        )
                    }

                    val dateTop = cellTop + dateTopPaddingPx
                    if (isToday) {
                        drawCircle(
                            color = faded(
                                if (isSelected) colors.Accent else colors.Accent.copy(alpha = .78f),
                            ),
                            radius = dateSizePx / 2f,
                            center = Offset(cellLeft + cellWidthPx / 2f, dateTop + dateSizePx / 2f),
                        )
                    }
                    val dateLayout = dateLayouts[index]
                    val dateColor = if (isToday) colors.OnAccent else if (YearMonth.from(date) == month) {
                        colors.Ink2
                    } else {
                        colors.Ink3.copy(.5f)
                    }
                    drawText(
                        dateLayout,
                        topLeft = Offset(
                            cellLeft + (cellWidthPx - dateLayout.size.width) / 2f,
                            dateTop + (dateSizePx - dateLayout.size.height) / 2f,
                        ),
                        color = faded(dateColor),
                    )

                    val dayEvents = monthEvents[date].orEmpty()
                    val eventAreaTop = dateTop + dateSizePx + dateGapPx
                    val markerEvents = dayEvents.take(monthCellMarkerCap(eventDensity, 4))
                    val rawWidths = markerEvents.map { event ->
                        with(density) { if (event.allDay) 18.dp.toPx() else 5.dp.toPx() }
                    }
                    val totalGap = eventMarkerGapPx * (markerEvents.size - 1).coerceAtLeast(0)
                    val rawTotal = rawWidths.sum() + totalGap
                    val markerScale = if (rawTotal > 0f) {
                        min(1f, (cellWidthPx - totalGap).coerceAtLeast(1f) / rawTotal)
                    } else {
                        1f
                    }
                    val markerTotal = rawTotal * markerScale
                    var markerLeft = cellLeft + (cellWidthPx - markerTotal) / 2f
                    val eventMorph = smoothStep((detailProgress - .18f).coerceIn(0f, 1f) / .82f)
                    // Only ever two chips here, however dense the setting: the
                    // morph measures these on the hot zoom path. Quiet lowers
                    // it; the settled grid below honours the full cap.
                    val morphChipCount = monthCellMarkerCap(eventDensity, 2)
                    markerEvents.forEachIndexed { eventIndex, event ->
                        val markerWidth = rawWidths[eventIndex] * markerScale
                        val markerHeight = with(density) { if (event.allDay) 3.dp.toPx() else 5.dp.toPx() }
                        val markerTop = eventAreaTop + (with(density) { 7.dp.toPx() } - markerHeight) / 2f
                        if (eventIndex < morphChipCount) {
                            val span = expandedMonthSpanSegment(event, date, column)
                            val targetLeft = cellLeft + if (span.continuesFromPrevious) 0f else chipHorizontalPaddingPx
                            val targetRight = cellLeft + cellWidthPx -
                                if (span.continuesToNext) 0f else chipHorizontalPaddingPx
                            val chipWidth = (targetRight - targetLeft).coerceAtLeast(1f)
                            val chipTop = eventAreaTop + chipHeightPx * eventIndex
                            val x = markerLeft + (targetLeft - markerLeft) * eventMorph
                            val y = markerTop + (chipTop - markerTop) * eventMorph
                            val width = markerWidth + (chipWidth - markerWidth) * eventMorph
                            val height = markerHeight + (chipHeightPx - markerHeight) * eventMorph
                            val eventColor = colors.forEvent(Color(event.color))
                            val chipColor = colors.tint(Color(event.color), if (event.allDay) .18f else .10f)
                            val textMorph = smoothStep(((eventMorph - .55f) / .45f).coerceIn(0f, 1f))
                            val outerCorner = with(density) { 2.dp.toPx() + 4.dp.toPx() * eventMorph }
                            val leftCorner = outerCorner * if (span.continuesFromPrevious) 1f - eventMorph else 1f
                            val rightCorner = outerCorner * if (span.continuesToNext) 1f - eventMorph else 1f
                            drawPath(
                                Path().apply {
                                    addRoundRect(
                                        RoundRect(
                                            Rect(x, y, x + width, y + height),
                                            topLeft = CornerRadius(leftCorner),
                                            bottomLeft = CornerRadius(leftCorner),
                                            topRight = CornerRadius(rightCorner),
                                            bottomRight = CornerRadius(rightCorner),
                                        ),
                                    )
                                },
                                color = faded(lerpColor(eventColor, chipColor, eventMorph)),
                            )
                            if (eventMorph > .01f) {
                                drawRoundRect(
                                    color = faded(eventColor, eventMorph),
                                    topLeft = Offset(x, y + 3.dp.toPx()),
                                    size = Size(with(density) { 2.5.dp.toPx() }, height - 6.dp.toPx()),
                                    cornerRadius = CornerRadius(with(density) { 1.dp.toPx() }),
                                )
                                if (textMorph > .01f) eventLayouts[event.id]?.let { layout ->
                                    drawText(
                                        layout,
                                        topLeft = Offset(
                                            x + chipTextStartPx,
                                            y + (height - layout.size.height) / 2f,
                                        ),
                                        color = faded(colors.Ink, textMorph),
                                    )
                                }
                            }
                        } else {
                            drawRoundRect(
                                color = faded(colors.forEvent(Color(event.color)), 1f - eventMorph),
                                topLeft = Offset(markerLeft, markerTop),
                                size = Size(markerWidth, markerHeight),
                                cornerRadius = CornerRadius(with(density) { 2.dp.toPx() }),
                            )
                        }
                        markerLeft += markerWidth + eventMarkerGapPx
                    }
                    // Every "+n" in the app is the count that did not fit,
                    // never a literal: the shown count and the overflow have to
                    // come from the same cap or they disagree.
                    val overflow = dayEvents.size - monthCellShownCount(dayEvents.size, morphChipCount)
                    val overflowMorph = smoothStep(((eventMorph - .55f) / .45f).coerceIn(0f, 1f))
                    if (overflow > 0 && overflowMorph > .01f) {
                        val layout = textMeasurer.measure(
                            "+$overflow",
                            ComposeTextStyle(fontSize = 10.sp),
                        )
                        drawText(
                            layout,
                            topLeft = Offset(
                                cellLeft + (cellWidthPx - layout.size.width) / 2f,
                                eventAreaTop + 2 * chipHeightPx,
                            ),
                            color = faded(colors.Ink3, overflowMorph),
                        )
                    }
                    if (date in monthJournalDates) {
                        drawCircle(
                            color = faded(colors.Plum),
                            radius = journalRadiusPx,
                            center = Offset(
                                cellLeft + cellWidthPx / 2f,
                                cellTop + rowHeightPx - journalRadiusPx - 1.dp.toPx(),
                            ),
                        )
                    }
                }
            }
            MonthGridHitTargets(
                selected = selected,
                month = month,
                events = monthEvents,
                journalDates = monthJournalDates,
                weekStart = weekStart,
                targetHeight = targetHeight,
                interactionEnabled = interactionEnabled,
                onDay = onDay,
            )
        }
    }
}

@Composable
private fun MonthGridHitTargets(
    selected: LocalDate,
    month: YearMonth,
    weekStart: CalinoWeekStart,
    events: Map<LocalDate, List<CalEvent?>>,
    journalDates: Set<LocalDate>,
    tasks: Map<LocalDate, List<CalTask>> = emptyMap(),
    targetHeight: Dp,
    zoomState: androidx.compose.runtime.State<Float>? = null,
    compactGridHeight: Dp = targetHeight,
    detailedGridHeight: Dp = targetHeight,
    visibleGridHeight: () -> Dp = { detailedGridHeight },
    compactDay: LocalDate = selected,
    interactionEnabled: Boolean,
    onDay: (LocalDate) -> Unit,
    onEventClick: ((CalEvent) -> Unit)? = null,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)? = null,
    weekGutter: Dp = 0.dp,
    /** Lane heights the painted cards use per week row; the tap lanes follow them. */
    rowLanes: List<MonthRowLanes>? = null,
    /** Each expanded row's height as a multiple of an equal row; null is level. */
    rowScales: List<Float>? = null,
) {
    // Read here rather than inside the draw scope, which is not composable.
    val today = LocalCalinoNow.current.today
    val eventDensity = LocalCalinoPreferences.current.eventDensity
    val geometry = remember(month, weekStart) { monthGridGeometry(month, weekStart) }
    val start = geometry.start
    val rows = geometry.rows
    val zoom = zoomState?.value?.coerceIn(0f, 2f) ?: 2f
    val density = LocalDensity.current
    val detailedRowHeightPx = with(density) {
        ((detailedGridHeight - 22.dp).toPx() / rows).coerceAtLeast(0f)
    }
    val chipHeightPx = with(density) { 20.dp.toPx() }
    val chipGapPx = with(density) { 2.dp.toPx() }
    val oneLineLanes = remember(chipHeightPx, chipGapPx) { MonthRowLanes(FloatArray(0), chipGapPx, chipHeightPx) }
    fun lanesFor(row: Int): MonthRowLanes = rowLanes?.getOrNull(row) ?: oneLineLanes
    val chipAreaHeightPx = (
        detailedRowHeightPx - with(density) { 2.dp.toPx() } -
            with(density) { 25.dp.toPx() } - with(density) { 1.dp.toPx() } -
            with(density) { 2.dp.toPx() }
        ).coerceAtLeast(0f)
    fun scaleFor(row: Int): Float = rowScales?.getOrNull(row) ?: 1f
    val eventCapacities = remember(rowLanes, rowScales, rows, chipAreaHeightPx, detailedRowHeightPx, eventDensity, oneLineLanes) {
        List(rows) { row ->
            val area = (chipAreaHeightPx + detailedRowHeightPx * (scaleFor(row) - 1f)).coerceAtLeast(0f)
            lanesFor(row).fit(area, eventDensity.maxItems)
        }
    }
    val compactWeekRow = ((compactDay.startOfWeek(weekStart).toEpochDay() - start.toEpochDay()) / 7L)
        .toInt()
        .coerceIn(0, rows - 1)
    val eventEntries = remember(
        events,
        start,
        rows,
        interactionEnabled,
        onEventClick,
        onEventAction,
        zoom,
        compactWeekRow,
        eventCapacities,
    ) {
        if (
            !interactionEnabled ||
            !monthEventsOwnInput(zoom) ||
            (onEventClick == null && onEventAction == null)
        ) {
            emptyList()
        } else {
            buildList {
                for (index in 0 until rows * 7) {
                    val row = index / 7
                    // At the compact endpoint the canvas only exposes the
                    // selected week row. Keeping hidden rows out of the
                    // target list prevents an invisible event from owning a
                    // gesture that began on a neighboring surface.
                    if (zoom <= 1f && row != compactWeekRow) continue
                    val date = start.plusDays(index.toLong())
                    events[date].orEmpty().take(eventCapacities[row]).forEach { event -> if (event != null) add(date to event) }
                }
            }
        }
    }

    val fullDateFormatter = localizedDateFormatter("EEEE, MMMM d")
    val selectedLabel = stringResource(R.string.cal_selected)
    val eventsLabel = stringResource(R.string.cal_events_prefix)
    val journalEntryLabel = stringResource(R.string.cal_journal_entry)
    Layout(
        content = {
            repeat(rows) { row ->
                repeat(7) { column ->
                    val date = start.plusDays((row * 7 + column).toLong())
                    val dayEvents = events[date].orEmpty().filterNotNull()
                    val dueTasks = tasks[date].orEmpty()
                    val openTaskCount = dueTasks.count { !it.closed }
                    val openTaskLabel = if (openTaskCount > 0) pluralStringResource(R.plurals.cal_open_tasks_due, openTaskCount, openTaskCount) else null
                    val dateDescription = remember(date, selected, dayEvents, date in journalDates, openTaskLabel, fullDateFormatter, selectedLabel, eventsLabel, journalEntryLabel) {
                        buildString {
                            append(date.format(fullDateFormatter))
                            if (date == selected) append(", ").append(selectedLabel)
                            if (dayEvents.isNotEmpty()) append(", ").append(eventsLabel).append(": ").append(dayEvents.joinToString { it.title })
                            if (date in journalDates) append(", ").append(journalEntryLabel)
                            openTaskLabel?.let { append(", ").append(it) }
                        }
                    }
                    val cellModifier = if (interactionEnabled) {
                        Modifier
                            .clickable { onDay(date) }
                            .semantics(mergeDescendants = true) {
                                contentDescription = dateDescription
                            }
                    } else {
                        Modifier.clearAndSetSemantics { }
                    }
                    Box(cellModifier)
                }
            }
            eventEntries.forEachIndexed { eventIndex, (date, event) ->
                MonthEventTarget(
                    event = event,
                    sourceDate = date,
                    onDay = onDay,
                    onEventClick = onEventClick,
                    onEventAction = onEventAction,
                    eventIndex = eventIndex,
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val horizontalPaddingPx = CompactWeekMetrics.HorizontalPadding.roundToPx()
        // Rounded the same way the canvas rounds it, or the tap lanes would
        // sit a pixel off the cells they belong to.
        val gridLeftPx = horizontalPaddingPx + weekGutter.roundToPx()
        val headerHeightPx = 22.dp.roundToPx().toFloat()
        val compactHeightPx = compactGridHeight.roundToPx().toFloat()
        val detailedHeightPx = detailedGridHeight.roundToPx().toFloat()
        // Read the animated zoom in measurement, not composition. The 42
        // semantic hit nodes keep a stable composition tree while only their
        // bounds are remeasured as the canvas morphs.
        val zoom = zoomState?.value?.coerceIn(0f, 2f) ?: 2f
        val compactProgress = smoothStep(1f - zoom.coerceIn(0f, 1f))
        val detailProgress = smoothStep((zoom - 1f).coerceIn(0f, 1f))
        val compactWeekStart = compactDay.startOfWeek(weekStart)
        val compactWeekRow = ((compactWeekStart.toEpochDay() - start.toEpochDay()) / 7L)
            .toInt()
            .coerceIn(0, rows - 1)
        val compactStartHeightPx = CompactWeekMetrics.Height.roundToPx().toFloat()
        val visibleHeightPx = if (zoom <= 1f) {
            compactStartHeightPx + (compactHeightPx - compactStartHeightPx) * zoom
        } else {
            compactHeightPx + (detailedHeightPx - compactHeightPx) * (zoom - 1f)
        }
        val contentHeaderHeightPx = headerHeightPx * (1f - compactProgress)
        val compactAvailableHeightPx = (compactStartHeightPx +
            (compactHeightPx - compactStartHeightPx) * zoom.coerceIn(0f, 1f) - contentHeaderHeightPx)
            .coerceAtLeast(0f)
        val compactOtherRowWeight = (1f - compactProgress).coerceAtLeast(.001f)
        val compactTotalRowWeight = 1f + compactOtherRowWeight * (rows - 1)
        val compactEqualRowHeightPx = ((compactHeightPx - headerHeightPx) / rows).coerceAtLeast(0f)
        val detailedRowHeightPx = ((detailedHeightPx - headerHeightPx) / rows).coerceAtLeast(0f)
        fun rowHeight(row: Int): Float = if (zoom <= 1f) {
            val weight = if (row == compactWeekRow) 1f else compactOtherRowWeight
            compactAvailableHeightPx * weight / compactTotalRowWeight
        } else {
            compactEqualRowHeightPx +
                (detailedRowHeightPx * scaleFor(row) - compactEqualRowHeightPx) * detailProgress
        }
        val cellWidth =
            ((constraints.maxWidth - gridLeftPx - horizontalPaddingPx) / 7).coerceAtLeast(1)
        val cellCount = rows * 7
        val cellPlaceables = measurables.take(cellCount).mapIndexed { index, measurable ->
            val row = index / 7
            measurable.measure(
                Constraints.fixed(cellWidth, rowHeight(row).roundToInt().coerceAtLeast(1)),
            )
        }
        val eventHitHeightPx = 44.dp.roundToPx().toFloat()
        val eventPlaceables = measurables.drop(cellCount).map { measurable ->
            measurable.measure(
                Constraints.fixed(cellWidth, eventHitHeightPx.roundToInt().coerceAtLeast(1)),
            )
        }
        val layoutHeight = if (zoomState == null) {
            targetHeight.roundToPx()
        } else {
            visibleHeightPx.roundToInt().coerceIn(constraints.minHeight, constraints.maxHeight)
        }
        layout(constraints.maxWidth, layoutHeight) {
            var y = contentHeaderHeightPx
            repeat(rows) { row ->
                val rowHeightPx = rowHeight(row)
                // Keep a row interactive while it is still visibly large
                // enough to contain its painted dates. Only unplace rows once
                // the same interpolated geometry has collapsed them below a
                // meaningful visual lane; this avoids showing dates that no
                // longer respond during the reverse morph.
                val rowHidden = zoomState != null && zoom <= 1f &&
                    row != compactWeekRow && rowHeightPx < 20.dp.roundToPx()
                if (!rowHidden) {
                    repeat(7) { column ->
                        val index = row * 7 + column
                        cellPlaceables[index].placeRelative(
                            x = gridLeftPx + column * cellWidth,
                            y = y.roundToInt(),
                        )
                    }
                }
                y += rowHeightPx
            }
            if (eventPlaceables.isNotEmpty()) {
                var eventIndex = 0
                repeat(rows * 7) { index ->
                    val row = index / 7
                    val column = index % 7
                    val rowHeightPx = rowHeight(row)
                    val rowHidden = zoomState != null && zoom <= 1f &&
                        row != compactWeekRow && rowHeightPx < 20.dp.roundToPx()
                    val date = start.plusDays(index.toLong())
                    val dateEvents = if (zoom <= 1f && row != compactWeekRow) {
                        emptyList()
                    } else {
                        events[date].orEmpty().take(eventCapacities[row])
                    }
                    if (rowHidden) {
                        eventIndex += dateEvents.count { it != null }
                    } else {
                        val eventTop = contentHeaderHeightPx +
                            (0 until row).sumOf { previous -> rowHeight(previous).toDouble() }.toFloat() +
                            25.dp.roundToPx()
                        dateEvents.forEachIndexed { eventOffset, event ->
                            if (event == null) return@forEachIndexed
                            val placeable = eventPlaceables.getOrNull(eventIndex++) ?: return@forEachIndexed
                            placeable.placeRelative(
                                x = gridLeftPx + column * cellWidth,
                                y = eventTop.roundToInt() + lanesFor(row).top(eventOffset, column).roundToInt(),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Month events are painted in the shared canvas, so each visible event also
 * gets a transparent semantic/input lane for tap and the long-press menu.
 * Month cards do not move by drag; rescheduling by drag belongs to the Range
 * views.
 */
@Composable
private fun MonthEventTarget(
    event: CalEvent,
    sourceDate: LocalDate,
    onDay: (LocalDate) -> Unit,
    onEventClick: ((CalEvent) -> Unit)?,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)?,
    eventIndex: Int,
) {
    var menuOpen by remember(event.id) { mutableStateOf(false) }
    val timeFormat = LocalTimeFormat
    val locale = LocalCalinoLocale
    val click = {
        // The month cell can be tapped without selecting its day first. Detail
        // uses the committed day to seed an occurrence's editable date.
        onDay(sourceDate)
        onEventClick?.invoke(event)
        Unit
    }
    Box(
        Modifier
            .fillMaxSize()
            .calinoSurfaceOrigin(event.id, 6.dp)
            .combinedClickable(
                interactionSource = null,
                indication = null,
                onClick = click,
                onLongClick = onEventAction?.let { { menuOpen = true } },
            )
            .zIndex(eventIndex.toFloat())
            .semantics(mergeDescendants = true) {
                contentDescription = eventDescription(event, timeFormat, locale)
                if (onEventClick != null) {
                    onClick {
                        click()
                        true
                    }
                }
            },
    ) {
        EventActionMenu(
            event = event,
            expanded = menuOpen,
            onDismiss = { menuOpen = false },
            onAction = { action -> onEventAction?.invoke(action, event) },
        )
    }
}

/**
 * One fixed-size month surface owns the compact-to-detailed morph. Text and
 * event labels are laid out once, while the draw pass interpolates row bounds
 * and marker/chip geometry without crossfading two month grids.
 */
@Composable
private fun StaticMonthGrid(
    selected: LocalDate,
    month: YearMonth,
    weekStart: CalinoWeekStart,
    events: List<CalEvent>,
    eventDateIndex: EventDateIndex,
    journals: List<JournalEntry>,
    tasksByDueDate: Map<LocalDate, List<CalTask>>,
    visualAlpha: androidx.compose.runtime.State<Float>,
    zoomState: androidx.compose.runtime.State<Float>,
    compactGridHeight: Dp,
    detailedGridHeight: Dp,
    visibleGridHeight: () -> Dp,
    compactDay: LocalDate,
    compactSelectorIndex: () -> Float,
    compactDayPagerTravel: () -> Float?,
    monthSelectorCrossing: () -> MonthSelectorCrossing?,
    monthSelectorAlpha: () -> Float = { 1f },
    selectionVisibleWhenExpanded: Boolean = false,
    interactionEnabled: Boolean,
    onDay: (LocalDate) -> Unit,
    onEventClick: ((CalEvent) -> Unit)? = null,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)? = null,
) {
    // Hoisted once: draw scopes cannot read the palette's composition local.
    val colors = CalinoColors
    val dayBlockRadius = CalinoShapes.DayBlock
    // Read here rather than inside the draw scope, which is not composable.
    val today = LocalCalinoNow.current.today
    val locale = LocalCalinoLocale
    val eventDensity = LocalCalinoPreferences.current.eventDensity
    val twoLineTitles = LocalCalinoPreferences.current.monthTwoLineTitles
    val showWeekNumbers = LocalCalinoPreferences.current.showWeekNumbers
    val geometry = remember(month, weekStart) { monthGridGeometry(month, weekStart) }
    val start = geometry.start
    val rows = geometry.rows
    val monthEvents = remember(eventDateIndex, geometry) { monthEventIndex(eventDateIndex, month, weekStart) }
    val laneSlots = remember(monthEvents, geometry) { monthLaneSlots(monthEvents, geometry.start, geometry.rows) }
    val monthJournalDates = remember(journals, geometry) { monthJournalDates(journals, month, weekStart) }
    val textMeasurer = rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    // The same styles the shared compact row measures with, so the morph
    // leaves the endpoint without the numbers changing size.
    val dateStyle = CompactWeekDateStyle
    val weekdayStyle = CompactWeekWeekdayStyle
    val eventStyle = remember {
        ComposeTextStyle(fontSize = 10.5.sp, lineHeight = CompactEventLineHeight)
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val horizontalPadding = CompactWeekMetrics.HorizontalPadding
        val headerHeight = 22.dp
        // The week-number rail is taken out of the content width rather than
        // added to the left padding, so turning the numbers on narrows the
        // cells instead of pushing the grid off its right margin.
        val weekGutter = if (showWeekNumbers) CompactWeekMetrics.WeekGutterWidth else 0.dp
        val gridWidth = (maxWidth - horizontalPadding * 2 - weekGutter).coerceAtLeast(0.dp)
        val cellWidth = gridWidth / 7
        val cellWidthPx = with(density) { cellWidth.toPx() }
        val headerHeightPx = with(density) { headerHeight.toPx() }
        val compactGridHeightPx = with(density) { compactGridHeight.toPx() }
        val detailedGridHeightPx = with(density) { detailedGridHeight.toPx() }
        val detailedRowHeightPx = ((detailedGridHeightPx - headerHeightPx) / rows).coerceAtLeast(0f)
        val horizontalPaddingPx = with(density) { horizontalPadding.toPx() }
        val weekGutterPx = with(density) { weekGutter.toPx() }
        /** Where column 0 begins: the page margin plus the week-number rail. */
        val gridLeftPx = horizontalPaddingPx + weekGutterPx
        val dateGapPx = with(density) { 1.dp.toPx() }
        val dateTopPaddingPx = with(density) { 2.dp.toPx() }
        val compactDateSizePx = with(density) { 22.dp.toPx() }
        val detailedDateSizePx = with(density) { 25.dp.toPx() }
        val eventMarkerGapPx = with(density) { 3.dp.toPx() }
        val eventAreaHeightPx = with(density) { 7.dp.toPx() }
        val oneLineChipHeightPx = with(density) { 20.dp.toPx() }
        val eventLineHeightPx = with(density) { eventStyle.lineHeight.toPx() }
        val chipGapPx = with(density) { 2.dp.toPx() }
        val chipHorizontalPaddingPx = with(density) { 2.dp.toPx() }
        // No colour rail any more, so the title starts at the card's own
        // inset. It is symmetric with the trailing inset so a truncated title
        // does not read as pushed against the border.
        val chipTextStartPx = with(density) { 6.dp.toPx() }
        val chipTextEndPx = with(density) { 6.dp.toPx() }
        val chipCornerPx = with(density) { 8.dp.toPx() }
        val chipBorderPx = with(density) { 1.dp.toPx() }
        val overflowHeightPx = with(density) { 14.dp.toPx() }
        val dateLayouts = remember(geometry, density) {
            List(rows * 7) { index ->
                textMeasurer.measure(
                    text = start.plusDays(index.toLong()).dayOfMonth.toString(),
                    style = dateStyle,
                )
            }
        }
        val weekdayLayouts = remember(density, weekStart, locale) {
            weekdayLetters(weekStart, locale).map { textMeasurer.measure(it, weekdayStyle) }
        }
        val weekNumberStyle = remember { ComposeTextStyle(fontSize = 10.sp, lineHeight = 12.sp) }
        val weekNumberLayouts = remember(geometry, showWeekNumbers, density) {
            if (!showWeekNumbers) emptyList() else List(rows) { row ->
                textMeasurer.measure(
                    text = isoWeekNumber(start.plusDays(row * 7L)).toString(),
                    style = weekNumberStyle,
                )
            }
        }
        val eventTextMaxWidth = (cellWidthPx - chipHorizontalPaddingPx * 2f - chipTextStartPx - chipTextEndPx)
            .roundToInt()
            .coerceAtLeast(1)
        val cellDates = remember(geometry) {
            List(rows * 7) { index -> start.plusDays(index.toLong()) }
        }
        // Slots, not a plain list: a span holds one lane across its week row,
        // and `null` is a lane left empty so the span below it stays level.
        val cellEvents = remember(laneSlots, geometry) {
            cellDates.map { date -> laneSlots[date].orEmpty() }
        }
        val inMonthFlags = remember(geometry) {
            cellDates.map { date -> YearMonth.from(date) == month }
        }
        // The compact endpoint is drawn by the same routine the week pager
        // uses. Below it the month morph owns the row again, and the two agree
        // at the endpoint because the endpoint is literally the same code.
        val compactRowVisual = rememberCompactWeekRowVisual(
            firstDay = compactDay.startOfWeek(weekStart),
            weekStart = weekStart,
            events = events,
            eventDateIndex = eventDateIndex,
            anchorDay = compactDay,
        )
        val compactMarkerWidths = remember(geometry, events, density, eventDensity) {
            // Markers are dots, not lanes: they skip empty slots.
            cellEvents.map { slots ->
                val dayEvents = slots.filterNotNull()
                FloatArray(dayEvents.size.coerceAtMost(monthCellMarkerCap(eventDensity, 4))) { index ->
                    with(density) { if (dayEvents[index].allDay) 18.dp.toPx() else 5.dp.toPx() }
                }
            }
        }
        val overflowStyle = remember { ComposeTextStyle(fontSize = 10.sp) }
        // How many cards a fully expanded cell can actually hold. A day only
        // rolls up into "+n" once the stack would run past the bottom of its
        // row -- a fixed two-card limit was hiding events under a "+1" with
        // half the cell still empty.
        val chipAreaHeightPx = (
            detailedRowHeightPx - dateTopPaddingPx - detailedDateSizePx - dateGapPx -
                with(density) { 2.dp.toPx() }
            ).coerceAtLeast(0f)
        val twoLineChipHeightPx = monthTwoLineChipHeightPx(oneLineChipHeightPx, eventLineHeightPx)
        val oneLineLayouts = remember(geometry, events, eventTextMaxWidth, density) {
            buildMap {
                monthEvents.values.flatten().forEach { event ->
                    put(
                        event.id,
                        textMeasurer.measure(
                            text = event.title,
                            style = eventStyle,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            constraints = Constraints(maxWidth = eventTextMaxWidth),
                        ),
                    )
                }
            }
        }
        // Only measured when the setting is on. A card's title may take a
        // second line, but a title that fits on one line keeps a one-line card.
        val twoLineLayouts = remember(geometry, events, eventTextMaxWidth, twoLineTitles, density) {
            if (!twoLineTitles) emptyMap() else buildMap {
                monthEvents.values.flatten().forEach { event ->
                    put(
                        event.id,
                        textMeasurer.measure(
                            text = event.title,
                            style = eventStyle,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2,
                            constraints = Constraints(maxWidth = eventTextMaxWidth),
                        ),
                    )
                }
            }
        }
        // Whether each card's own title needs a second line. A span's title
        // belongs to the whole run of days it covers, so the run shares one
        // answer.
        val wrapFlags = remember(
            cellEvents, twoLineLayouts, cellWidthPx, twoLineTitles, density,
        ) {
            val flags = List(rows * 7) { index -> BooleanArray(cellEvents[index].size) }
            if (twoLineTitles) {
                for (row in 0 until rows) for (column in 0 until 7) {
                    val index = row * 7 + column
                    cellEvents[index].forEachIndexed { lane, event ->
                        if (event == null) return@forEachIndexed
                        val span = expandedMonthSpanSegment(event, cellDates[index], column)
                        if (!span.isSpan) {
                            flags[index][lane] = (twoLineLayouts[event.id]?.lineCount ?: 1) > 1
                        } else if (!span.continuesFromPrevious) {
                            var end = column
                            while (end < 6 && cellEvents[index + end - column + 1].getOrNull(lane)?.id == event.id) end++
                            val runWidth = (cellWidthPx * (end - column + 1) - chipHorizontalPaddingPx * 2f -
                                chipTextStartPx - chipTextEndPx).roundToInt().coerceAtLeast(1)
                            val wraps = textMeasurer.measure(
                                text = event.title,
                                style = eventStyle,
                                maxLines = 2,
                                constraints = Constraints(maxWidth = runWidth),
                            ).lineCount > 1
                            for (c in column..end) flags[index + c - column][lane] = wraps
                        }
                    }
                }
            }
            flags
        }
        // Lanes are shared by the days of a week row, so a span stays level.
        // A lane keeps the taller pitch when any of its cards wraps, but a
        // card whose title fits on one line is still drawn one line high. A
        // row only grows when everything the density setting shows still fits.
        val rowLaneWraps = remember(cellEvents, wrapFlags) {
            List(rows) { row ->
                val laneCount = (0 until 7).maxOf { column -> cellEvents[row * 7 + column].size }
                List(laneCount) { lane ->
                    (0 until 7).any { column -> wrapFlags[row * 7 + column].getOrElse(lane) { false } }
                }
            }
        }
        // Past weeks give up height to the current and coming weeks, the way
        // the web's adaptive rows do, so those get their second lines first.
        // Only with two-line titles on; otherwise every row stays level.
        val rowDayWraps = remember(wrapFlags) {
            List(rows) { row -> List(7) { column -> wrapFlags[row * 7 + column].toList() } }
        }
        val rowScales = remember(
            rowLaneWraps, rowDayWraps, twoLineTitles, today, geometry, chipAreaHeightPx, detailedRowHeightPx,
            eventDensity, density,
        ) {
            val firstLiveRow = (0 until rows).firstOrNull { row ->
                !start.plusDays(row * 7L + 6).isBefore(today)
            } ?: rows
            if (!twoLineTitles) List(rows) { 1f } else monthRowHeightScales(
                rowLaneWraps = rowLaneWraps,
                firstLiveRow = firstLiveRow,
                equalRowPx = detailedRowHeightPx,
                chromePx = detailedRowHeightPx - chipAreaHeightPx,
                oneLineHeightPx = oneLineChipHeightPx,
                twoLineHeightPx = twoLineChipHeightPx,
                gapPx = chipGapPx,
                overflowHeightPx = overflowHeightPx,
                densityCap = eventDensity.maxItems,
                rowDayWraps = rowDayWraps,
            )
        }
        val rowChipAreas = remember(rowScales, detailedRowHeightPx, chipAreaHeightPx) {
            List(rows) { row ->
                (chipAreaHeightPx + detailedRowHeightPx * (rowScales[row] - 1f)).coerceAtLeast(0f)
            }
        }
        val rowLanes = remember(
            rowLaneWraps, rowDayWraps, rowChipAreas, eventDensity, twoLineTitles, density,
        ) {
            List(rows) { row ->
                val rowWide = monthRowLanes(
                    laneWraps = rowLaneWraps[row],
                    oneLineHeightPx = oneLineChipHeightPx,
                    twoLineHeightPx = twoLineChipHeightPx,
                    gapPx = chipGapPx,
                    areaPx = rowChipAreas[row],
                    densityCap = eventDensity.maxItems,
                    dayWraps = rowDayWraps[row],
                )
                if (!rowWide.hasTallLane) {
                    rowWide
                } else {
                    // A tall title only costs its own day room: the other days'
                    // cards close up under their own cards instead of leaving a
                    // gap the width of the row's tallest lane.
                    rowWide.packedByDay(
                        ids = List(7) { column -> cellEvents[row * 7 + column].map { it?.id } },
                        wraps = List(7) { column -> wrapFlags[row * 7 + column].toList() },
                        laneCount = rowLaneWraps[row].size,
                        twoLineHeightPx = twoLineChipHeightPx,
                        oneLineHeightPx = oneLineChipHeightPx,
                        gapPx = chipGapPx,
                    )
                }
            }
        }
        // The "+n" line is 14dp of text, not a 20dp card, so a rolled-up day
        // charges it at that height instead of surrendering a whole card slot.
        // In the band where a cell holds two cards and no more, that is the
        // difference between one card under a "+2" and two under a "+1".
        val shownCounts = remember(geometry, events, rowLanes, rowChipAreas, eventDensity) {
            cellEvents.mapIndexed { index, dayEvents ->
                val lanes = rowLanes[index / 7]
                val areaPx = rowChipAreas[index / 7]
                monthCellShownCount(
                    dayEvents.size,
                    lanes.fit(areaPx, eventDensity.maxItems),
                    lanes.fit(
                        (areaPx - overflowHeightPx - chipGapPx).coerceAtLeast(0f),
                        eventDensity.maxItems,
                    ),
                )
            }
        }
        val overflowLayouts = remember(geometry, events, shownCounts, density) {
            cellEvents.mapIndexed { index, dayEvents ->
                val overflow = dayEvents.count { it != null } -
                    dayEvents.take(shownCounts[index]).count { it != null }
                if (overflow > 0) {
                    textMeasurer.measure("+$overflow", overflowStyle)
                } else {
                    null
                }
            }
        }
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                // Pager motion is draw-only. Reading the deferred value here
                // invalidates this canvas without recomposing the month grid,
                // its event hit lanes, or the day rail below it.
                val compactSelectorIndex = compactSelectorIndex()
                val liveDayTravel = compactDayPagerTravel()
                val drawAlpha = visualAlpha.value.coerceIn(0f, 1f)
                val transition = calendarTransitionFrame(zoomState.value)
                val zoom = transition.zoom
                val unfoldZoom = zoom.coerceIn(0f, 1f)
                val compactProgress = transition.compactProgress
                // Exactly at rest, not merely close to it: the shared row is
                // the endpoint geometry, and anything past zero is already
                // morphing.
                val sharedCompactRow = zoom <= .001f
                val detailProgress = transition.detailProgress
                // How much of the selected-day marker survives the last
                // level. It leaves with the expansion rather than at the
                // moment the grid passes level 2, so the dot and the white
                // number go together instead of one blinking out.
                val expandedSelectionAlpha =
                    if (selectionVisibleWhenExpanded) 1f else 1f - detailProgress
                val compactWeekStart = compactDay.startOfWeek(weekStart)
                val compactWeekRow = ((compactWeekStart.toEpochDay() - start.toEpochDay()) / 7L)
                    .toInt()
                    .coerceIn(0, rows - 1)
                // A boundary preview already belongs to the destination week.
                // Its compact row remains the selector owner while the pill
                // crosses directly between the Sunday and Monday columns.
                val fallbackSelectorWeekRow = compactWeekRow
                // An active day drag owns the selector geometry directly.
                // While the row still stands alone, a Sunday/Monday boundary
                // has to be crossed inside it, so the pill interpolates
                // straight across from 6 to 0 (or 0 to 6) from actual
                // fractional pager travel, never its potentially unstable
                // fling target. Once the grid is open the destination week is
                // already on screen, so the crossing leaves through one edge
                // and arrives through the other instead.
                var selectorPlacements = listOf(
                    MonthSelectorPlacement(fallbackSelectorWeekRow, compactSelectorIndex, 1f),
                )
                if (liveDayTravel != null) {
                    val selectedCell = selected.toEpochDay().toFloat() - start.toEpochDay().toFloat()
                    if (compactProgress < .5f) {
                        selectorPlacements = monthSelectorPlacements(selectedCell, liveDayTravel)
                            .map { it.copy(row = it.row.coerceIn(0, rows - 1)) }
                    } else {
                        val continuousCell = selectedCell - liveDayTravel
                        val lowerCell = floor(continuousCell).toInt()
                        val lowerRow = Math.floorDiv(lowerCell, 7)
                        val lowerColumn = Math.floorMod(lowerCell, 7)
                        val fraction = continuousCell - floor(continuousCell)
                        val row = if (lowerColumn == 6 && fraction > .001f) compactWeekRow else lowerRow
                        selectorPlacements = listOf(
                            MonthSelectorPlacement(
                                row.coerceIn(0, rows - 1),
                                selectorColumnForDayTravel(
                                    selected.weekdayColumn(weekStart),
                                    liveDayTravel,
                                ),
                                1f,
                            ),
                        )
                    }
                } else if (compactProgress < .5f) {
                    // The open grid names the committed day on its own page.
                    // The strip's week row and column describe a single week
                    // and trail a month change, so they only steer the pill
                    // within the week the strip is showing.
                    val selectedCell = (selected.toEpochDay() - start.toEpochDay()).toInt()
                    selectorPlacements = listOfNotNull(
                        monthSelectorPlacementAt(selectedCell, 0f, monthSelectorAlpha(), rows)?.let { placement ->
                            if (selected.startOfWeek(weekStart) == compactWeekStart) {
                                placement.copy(column = compactSelectorIndex)
                            } else placement
                        },
                    )
                    val crossing = monthSelectorCrossing()
                    if (crossing != null) {
                        val progress = crossing.progress.coerceIn(0f, 1f)
                        val fromCell = (crossing.from.toEpochDay() - start.toEpochDay()).toInt()
                        val toCell = (crossing.to.toEpochDay() - start.toEpochDay()).toInt()
                        val forward = toCell > fromCell
                        // The pill leaves through the edge it is heading for
                        // and the next week's arrives through the opposite
                        // one, each carrying the alpha of the crossing.
                        val leaving = if (forward) progress else -progress
                        val arriving = if (forward) -(1f - progress) else (1f - progress)
                        selectorPlacements = listOfNotNull(
                            monthSelectorPlacementAt(fromCell, leaving, 1f - progress, rows),
                            monthSelectorPlacementAt(toCell, arriving, progress, rows),
                        )
                    }
                }
                val contentHeaderHeightPx = headerHeightPx * (1f - compactProgress)
                val compactStartHeightPx = with(density) { CompactWeekMetrics.Height.toPx() }
                val compactVisibleHeightPx = compactStartHeightPx +
                    (compactGridHeightPx - compactStartHeightPx) * zoom.coerceIn(0f, 1f)
                val compactAvailableHeightPx = (compactVisibleHeightPx - contentHeaderHeightPx).coerceAtLeast(0f)
                val compactOtherRowWeight = compactProgress.let { (1f - it).coerceAtLeast(.001f) }
                val compactTotalRowWeight = 1f + compactOtherRowWeight * (rows - 1)
                val compactEqualRowHeightPx =
                    ((compactGridHeightPx - headerHeightPx) / rows).coerceAtLeast(0f)
                fun compactRowHeightFor(row: Int): Float {
                    val weight = if (row == compactWeekRow) 1f else compactOtherRowWeight
                    return compactAvailableHeightPx * weight / compactTotalRowWeight
                }
                fun rowHeightFor(row: Int): Float {
                    return if (zoom <= 1f) {
                        compactRowHeightFor(row)
                    } else {
                        compactEqualRowHeightPx +
                            (detailedRowHeightPx * rowScales[row] - compactEqualRowHeightPx) * detailProgress
                    }
                }
                fun rowTopFor(row: Int): Float {
                    var top = contentHeaderHeightPx
                    repeat(row) { previous -> top += rowHeightFor(previous) }
                    return top
                }
                // The compact selected row starts as the 80dp week lane. Its
                // natural month-grid center is introduced gradually so the
                // first frames of the morph do not nudge the strip downward.
                val stripGeometryProgress = smoothStep((zoom / .22f).coerceIn(0f, 1f))
                val naturalWeekTop = rowTopFor(compactWeekRow)
                val naturalWeekHeight = rowHeightFor(compactWeekRow)
                val compactWeekCenter = if (compactWeekRow == 0) {
                    // The first week is already at the top. Do not track the
                    // weighted row's expanding center and then spring back.
                    val monthCenter = headerHeightPx + compactEqualRowHeightPx / 2f
                    monthCenter + (compactStartHeightPx / 2f - monthCenter) * compactProgress
                } else compactStartHeightPx / 2f +
                    (naturalWeekTop + naturalWeekHeight / 2f - compactStartHeightPx / 2f) *
                    stripGeometryProgress
                // The week endpoint reserves the same rail the month grid
                // does, so the morph moves cells vertically only.
                val compactWeekInsetPx = gridLeftPx
                val compactWeekCellWidthPx =
                    ((size.width - compactWeekInsetPx - horizontalPaddingPx) / 7f).coerceAtLeast(0f)
                val compactWeekContentHeightPx = weekdayLayouts.maxOf { it.size.height } +
                    with(density) { 4.dp.toPx() } + compactDateSizePx + dateGapPx + eventAreaHeightPx
                var contentFade = 1f
                fun faded(color: Color, factor: Float = 1f): Color = color.copy(
                    alpha = color.alpha * drawAlpha * factor * contentFade,
                )

                // Reuse the month headings at the week endpoint, without a
                // second set fading into the selected row.
                val compactWeekContentTop = compactWeekCenter - compactWeekContentHeightPx / 2f
                fun dateTopFor(row: Int, column: Int): Float {
                    val cellTop = rowTopFor(row)
                    val hingeOffset = with(density) { 6.dp.toPx() } *
                        monthRowHingeOffset(unfoldZoom, row, compactWeekRow)
                    val compactWeekStyle = zoom < 1f && row == compactWeekRow
                    return if (compactWeekStyle) {
                        val monthDateTop = if (compactWeekRow == 0) {
                            headerHeightPx + dateTopPaddingPx
                        } else cellTop + dateTopPaddingPx
                        val weekContentTop = if (compactWeekRow == 0) {
                            (compactStartHeightPx - compactWeekContentHeightPx) / 2f
                        } else compactWeekContentTop
                        val weekDateTop = weekContentTop + weekdayLayouts[column].size.height +
                            with(density) { 4.dp.toPx() }
                        monthDateTop + (weekDateTop - monthDateTop) * compactProgress
                    } else {
                        cellTop + dateTopPaddingPx + if (zoom <= 1f) hingeOffset else 0f
                    }
                }
                // The letters exist at both endpoints, so they travel rather
                // than fade: this row is the one element the unfold never
                // reveals or hides.
                fun drawWeekdayHeadings() {
                    weekdayLetters(weekStart, locale).forEachIndexed { column, _ ->
                        val layout = weekdayLayouts[column]
                        drawText(
                            layout,
                            topLeft = Offset(
                                gridLeftPx + cellWidthPx * column + (cellWidthPx - layout.size.width) / 2f,
                                (headerHeightPx - layout.size.height) / 2f * (1f - compactProgress) +
                                    (compactStartHeightPx - compactWeekContentHeightPx) / 2f * compactProgress,
                            ),
                            color = faded(
                                lerpColor(colors.Ink3, colors.OnSelection,
                                    (1f - abs(compactSelectorIndex - column)).coerceIn(0f, 1f) * compactProgress),
                            ),
                        )
                    }
                }
                /**
                 * The week numbers, one per row, centred in the rail.
                 *
                 * A collapsing row's number fades with the row rather than
                 * sliding, so the numbers do not pile up on top of each other
                 * as the grid closes onto the week strip. The selected week
                 * keeps its number at both endpoints: the strip reserves the
                 * same rail, so there is somewhere for it to sit.
                 */
                fun drawWeekNumbers() {
                    if (weekNumberLayouts.isEmpty()) return
                    // Aligned with the dates rather than centred in the row. A
                    // detailed row is tall enough that its middle is nowhere
                    // near the week it labels, and a number parked there reads
                    // as adrift between two rows instead of heading one.
                    // [dateTopFor] also carries the strip's own placement, so
                    // the number rides the morph along with the dates.
                    val dateSizePx = compactDateSizePx +
                        (detailedDateSizePx - compactDateSizePx) * detailProgress
                    weekNumberLayouts.forEachIndexed { row, layout ->
                        val rowAlpha = if (zoom <= 1f) {
                            monthRowReveal(unfoldZoom, row, compactWeekRow)
                        } else 1f
                        if (rowAlpha <= .001f) return@forEachIndexed
                        val dateCenter = dateTopFor(row, 0) + dateSizePx / 2f
                        val center = if (sharedCompactRow) {
                            if (row != compactWeekRow) return@forEachIndexed
                            compactStartHeightPx / 2f
                        } else if (zoom < 1f && row == compactWeekRow) {
                            // The strip centres its number in the band, not on
                            // the dates. Ride the same morph the row does into
                            // that centre, so the last frame is already where
                            // the strip draws it and nothing steps at the end.
                            dateCenter + (compactWeekCenter - dateCenter) * compactProgress
                        } else {
                            dateCenter
                        }
                        drawText(
                            layout,
                            topLeft = Offset(
                                horizontalPaddingPx + (weekGutterPx - layout.size.width) / 2f,
                                center - layout.size.height / 2f,
                            ),
                            // A reference rail, not content: it sits a step
                            // quieter than the dates it indexes.
                            color = faded(colors.Ink3, factor = .75f * rowAlpha),
                        )
                    }
                }
                // The month's structural wash, under everything else. It is
                // painted as whole regions rather than per cell: square cell
                // corners read as a spreadsheet against the rounded blocks the
                // rest of the calendar is built from, and a band drawn whole
                // also keeps the weekend columns continuous instead of
                // breaking into a row of beads.
                //
                // The regions abut rather than overlap -- two translucent
                // washes stacked on one cell compound into a patch far darker
                // than either, which drew the eye to the corner of the grid
                // that deserves the least of it. So a corner is rounded only
                // where the region meets paper; where a borrowed run runs into
                // the weekend band the touching corners stay square on both
                // sides, and the two read as one continuous shape rather than
                // as two pills with a pinch between them.
                //
                // The whole thing retreats as the grid collapses into the week
                // strip, which has its own selected-day pill to carry.
                if (compactProgress < .999f) {
                    val washAlpha = monthUnfoldPhase(unfoldZoom, .18f, .72f)
                    // A single-column band under a Sunday start is only one
                    // cell wide, so the block radius has to fit inside it.
                    val washRadius = min(
                        with(density) { dayBlockRadius.toPx() },
                        cellWidthPx / 2f,
                    )
                    val gridTop = rowTopFor(0)
                    val gridBottom = rowTopFor(rows - 1) + rowHeightFor(rows - 1)
                    monthWashPlan(
                        weekStart = weekStart,
                        leadingCells = geometry.leadingCells,
                        trailingIndex = geometry.trailingIndex,
                        rows = rows,
                    ).forEach { region ->
                        val top = region.row?.let { rowTopFor(it) } ?: gridTop
                        val bottom = region.row?.let { it -> rowTopFor(it) + rowHeightFor(it) } ?: gridBottom
                        val rect = Rect(
                            gridLeftPx + cellWidthPx * region.columns.first,
                            top,
                            gridLeftPx + cellWidthPx * (region.columns.last + 1),
                            bottom,
                        )
                        fun radius(round: Boolean) = CornerRadius(if (round) washRadius else 0f)
                        drawPath(
                            Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        rect,
                                        topLeft = radius(region.roundTopLeft),
                                        topRight = radius(region.roundTopRight),
                                        bottomRight = radius(region.roundBottomRight),
                                        bottomLeft = radius(region.roundBottomLeft),
                                    ),
                                )
                            },
                            color = faded(
                                when (region.kind) {
                                    WashKind.Weekend -> colors.WeekendWash
                                    WashKind.OutsideMonth -> colors.OutsideMonthWash
                                },
                                washAlpha,
                            ),
                        )
                    }
                }
                if (!sharedCompactRow && (zoom <= 1f || expandedSelectionAlpha > .001f)) {
                    val pillHeight = min(
                        with(density) { CompactWeekMetrics.PillHeight.toPx() },
                        naturalWeekHeight.coerceAtLeast(1f),
                    )
                    val compactPillTopLeft = Offset(
                        compactWeekInsetPx + compactWeekCellWidthPx * compactSelectorIndex.coerceIn(-1f, 7f),
                        compactWeekCenter - pillHeight / 2f,
                    )
                    val selectorMorph = monthSelectorMorphProgress(unfoldZoom)
                    val compactCorner = with(density) { CompactWeekMetrics.PillRadius.toPx() }
                    // A crossing pill is only ever part way into its week, so
                    // hold it inside the grid rather than letting it paint over
                    // the week-number rail beside it.
                    clipRect(
                        left = gridLeftPx,
                        top = 0f,
                        right = gridLeftPx + cellWidthPx * 7f,
                        bottom = size.height,
                    ) {
                        selectorPlacements.forEach { placement ->
                            val selectorColumn = placement.column.coerceIn(-1f, 7f)
                            val selectorDateTop = dateTopFor(
                                placement.row,
                                selectorColumn.roundToInt().coerceIn(0, 6),
                            )
                            val selectorSize = compactDateSizePx +
                                (detailedDateSizePx - compactDateSizePx) * detailProgress
                            val targetTopLeft = Offset(
                                gridLeftPx + cellWidthPx * (selectorColumn + .5f) - selectorSize / 2f,
                                selectorDateTop,
                            )
                            val selectorTopLeft = Offset(
                                compactPillTopLeft.x + (targetTopLeft.x - compactPillTopLeft.x) * selectorMorph,
                                compactPillTopLeft.y + (targetTopLeft.y - compactPillTopLeft.y) * selectorMorph,
                            )
                            val selectorWidth = compactWeekCellWidthPx +
                                (selectorSize - compactWeekCellWidthPx) * selectorMorph
                            val selectorHeight = pillHeight + (selectorSize - pillHeight) * selectorMorph
                            val selectorCorner = compactCorner + (selectorSize / 2f - compactCorner) * selectorMorph
                            drawRoundRect(
                                // Same .95 as the week strip pill, so the selector keeps its shade as it morphs.
                                color = faded(colors.SelectionFill, placement.alpha * expandedSelectionAlpha * .95f),
                                topLeft = selectorTopLeft,
                                size = Size(selectorWidth, selectorHeight),
                                cornerRadius = CornerRadius(selectorCorner),
                            )
                            if (colors.SelectionBorder.alpha > 0f) {
                                // Inset by half the stroke so the edge lands inside
                                // the pill rather than straddling its bounds and
                                // reading a pixel wider than the fill.
                                val strokePx = with(density) { 1.dp.toPx() }
                                drawRoundRect(
                                    color = faded(colors.SelectionBorder, placement.alpha * expandedSelectionAlpha),
                                    topLeft = selectorTopLeft + Offset(strokePx / 2f, strokePx / 2f),
                                    size = Size(selectorWidth - strokePx, selectorHeight - strokePx),
                                    cornerRadius = CornerRadius((selectorCorner - strokePx / 2f).coerceAtLeast(0f)),
                                    style = Stroke(width = strokePx),
                                )
                            }
                        }
                    }
                }
                // The day pager remains the gesture owner while the grid is
                // open. Read its selector position directly here so the
                // month marker follows the finger instead of waiting for the
                // settled page to commit [selected]. The compact week pill
                // hands into this date-sized marker over the zoom morph.
                repeat(rows * 7) { index ->
                    val row = index / 7
                    val column = index % 7
                    val date = cellDates[index]
                    val cellTop = rowTopFor(row)
                    val cellRowHeight = rowHeightFor(row)
                    val compactWeekStyle = zoom < 1f && row == compactWeekRow
                    if (sharedCompactRow && row == compactWeekRow) return@repeat
                    val cellLeft = gridLeftPx + cellWidthPx * column
                    contentFade = if (zoom <= 1f) {
                        monthRowReveal(unfoldZoom, row, compactWeekRow)
                    } else 1f
                    clipRect(
                        left = cellLeft,
                        top = cellTop,
                        right = cellLeft + cellWidthPx,
                        bottom = cellTop + cellRowHeight,
                    ) {
                    val isSelected = date == selected
                    val isToday = date == today
                    val dateSizePx = compactDateSizePx +
                        (detailedDateSizePx - compactDateSizePx) * detailProgress
                    val compactWeekSelectionWeight = if (compactWeekStyle) {
                        (1f - abs(compactSelectorIndex.coerceIn(-1f, 7f) - column.toFloat()))
                            .coerceIn(0f, 1f) * compactProgress
                    } else {
                        0f
                    }
                    // As the compact week pill gives the grid back its full
                    // geometry, resolve it into a date-sized selector. This
                    // remains visible at both the half-month and expanded
                    // month endpoints instead of leaving only today's marker.
                    val monthSelectionWeight = if (isToday) 0f else {
                        selectorPlacements.fold(0f) { weight, placement ->
                            if (placement.row != row) weight else max(
                                weight,
                                (1f - abs(placement.column.coerceIn(-1f, 7f) - column.toFloat()))
                                    .coerceIn(0f, 1f) * placement.alpha * (1f - compactProgress) *
                                    expandedSelectionAlpha,
                            )
                        }
                    }
                    val dateTop = dateTopFor(row, column)
                    val compactFill = if (isToday) {
                        colors.AccentSoft.copy(alpha = .45f * (1f - compactProgress))
                    } else Color.Transparent
                    if (compactFill != Color.Transparent) {
                        drawRoundRect(
                            color = faded(compactFill),
                            topLeft = Offset(cellLeft, cellTop),
                            size = Size(cellWidthPx, cellRowHeight),
                            cornerRadius = CornerRadius(with(density) { 4.dp.toPx() }),
                        )
                    }
                    val detailFill = if (isToday) {
                        colors.AccentSoft.copy(alpha = .45f * detailProgress)
                    } else Color.Transparent
                    if (detailFill != Color.Transparent) {
                        drawRoundRect(
                            color = faded(detailFill),
                            topLeft = Offset(cellLeft, cellTop),
                            size = Size(cellWidthPx, cellRowHeight),
                            cornerRadius = CornerRadius(with(density) { 4.dp.toPx() }),
                        )
                    }
                    if (isToday) {
                        // The compact selector replaces the ordinary selected
                        // marker, but it must not replace today's identity.
                        // Keep today's accent disc above the shared pill even
                        // when today is also the selected date.
                        drawCircle(
                            color = faded(colors.Accent),
                            radius = dateSizePx / 2f,
                            center = Offset(cellLeft + cellWidthPx / 2f, dateTop + dateSizePx / 2f),
                        )
                    }
                    val dateLayout = dateLayouts[index]
                    drawText(
                        dateLayout,
                        topLeft = Offset(
                            cellLeft + (cellWidthPx - dateLayout.size.width) / 2f,
                            dateTop + (dateSizePx - dateLayout.size.height) / 2f,
                        ),
                        color = faded(if (compactWeekStyle) {
                            if (isToday) {
                                // Today's accent disc is independent of the
                                // moving selection, so its legible foreground
                                // must be independent as well.
                                colors.OnAccent
                            } else {
                                // Include the exact zero-weight endpoint. The
                                // previous condition fell through to
                                // [isSelected] for the last pre-commit frame,
                                // flashing the departed number white once.
                                lerpColor(
                                    if (inMonthFlags[index]) colors.Ink2 else colors.Ink3.copy(.5f),
                                    colors.OnSelection,
                                    max(compactWeekSelectionWeight, monthSelectionWeight),
                                )
                            }
                        } else if (isToday) {
                            colors.OnAccent
                        } else if (monthSelectionWeight > .001f) {
                            lerpColor(
                                if (inMonthFlags[index]) colors.Ink2 else colors.Ink3.copy(.5f),
                                colors.OnSelection,
                                monthSelectionWeight,
                            )
                        } else if (inMonthFlags[index]) {
                            colors.Ink2
                        } else {
                            colors.Ink3.copy(.5f)
                        }),
                    )

                    val dayEvents = cellEvents[index]
                    val shownCount = shownCounts[index]
                    val lanes = rowLanes[row]
                    val eventAreaTop = dateTop + dateSizePx + dateGapPx
                    val rawWidths = compactMarkerWidths[index]
                    val totalGap = eventMarkerGapPx * (rawWidths.size - 1).coerceAtLeast(0)
                    var rawTotal = totalGap
                    rawWidths.forEach { width -> rawTotal += width }
                    val markerScale = if (rawTotal > 0f) {
                        min(1f, (cellWidthPx - totalGap).coerceAtLeast(1f) / rawTotal)
                    } else {
                        1f
                    }
                    val markerEntrance = if (zoom <= 1f) {
                        .86f + .14f * monthRowReveal(unfoldZoom, row, compactWeekRow)
                    } else 1f
                    var markerLeft = cellLeft + (cellWidthPx - rawTotal * markerScale) / 2f
                    // The collapsed grid only ever carries four markers, so a
                    // card past the fourth has nothing to grow out of: it
                    // simply fades in where it belongs.
                    var markerOrdinal = 0
                    for (eventIndex in dayEvents.indices) {
                        if (eventIndex >= shownCount && markerOrdinal >= rawWidths.size) break
                        val event = dayEvents[eventIndex] ?: continue
                        val hasMarker = markerOrdinal < rawWidths.size
                        val baseMarkerWidth = if (hasMarker) rawWidths[markerOrdinal++] * markerScale else 0f
                        val baseMarkerHeight = with(density) { if (event.allDay) 3.dp.toPx() else 5.dp.toPx() }
                        val markerWidth = baseMarkerWidth * markerEntrance
                        val markerHeight = baseMarkerHeight * markerEntrance
                        val markerX = markerLeft + (baseMarkerWidth - markerWidth) / 2f
                        val markerTop = eventAreaTop + (eventAreaHeightPx - markerHeight) / 2f
                        if (eventIndex < shownCount) {
                            val morph = if (hasMarker) detailProgress else 1f
                            val chipFade = if (hasMarker) 1f else detailProgress
                            val span = expandedMonthSpanSegment(event, date, column)
                            val chipLeft = cellLeft + if (span.continuesFromPrevious) 0f else chipHorizontalPaddingPx
                            val chipRight = cellLeft + cellWidthPx -
                                if (span.continuesToNext) 0f else chipHorizontalPaddingPx
                            val chipWidth = (chipRight - chipLeft).coerceAtLeast(1f)
                            val chipTop = eventAreaTop + lanes.top(eventIndex, column)
                            val chipHeightPx = lanes.height(eventIndex, column)
                            val chipWraps = chipHeightPx > oneLineChipHeightPx
                            val fromX = if (hasMarker) markerX else chipLeft
                            val fromY = if (hasMarker) markerTop else chipTop
                            val fromWidth = if (hasMarker) markerWidth else chipWidth
                            val fromHeight = if (hasMarker) markerHeight else chipHeightPx
                            val x = fromX + (chipLeft - fromX) * morph
                            val y = fromY + (chipTop - fromY) * morph
                            val width = fromWidth + (chipWidth - fromWidth) * morph
                            val height = fromHeight + (chipHeightPx - fromHeight) * morph
                            val eventColor = colors.forEvent(Color(event.color))
                            // The very swatch the compact marker wears, so
                            // the card it unfolds into is the same color at
                            // every size and only its shape ever changes.
                            val chipColor = colors.eventFill(eventColor)
                            val outerCorner = with(density) { 2.dp.toPx() } +
                                (chipCornerPx - with(density) { 2.dp.toPx() }) * morph
                            val leftCorner = outerCorner * if (span.continuesFromPrevious) 1f - morph else 1f
                            val rightCorner = outerCorner * if (span.continuesToNext) 1f - morph else 1f
                            fun chipPath(inset: Float = 0f): Path {
                                val rect = Rect(x + inset, y + inset, x + width - inset, y + height - inset)
                                if (span.continuesFromPreviousWeek || span.continuesToNextWeek) {
                                    // The point is sized on the card itself and the
                                    // border follows it inward, so the border is as
                                    // thick on the slopes as along the top.
                                    val outer = Rect(x, y, x + width, y + height)
                                    return monthArrowPath(
                                        rect = outer,
                                        arrow = min(outer.width / 3f, outer.height * .42f),
                                        pointFromPrevious = span.continuesFromPreviousWeek,
                                        pointToNext = span.continuesToNextWeek,
                                        leftCorner = leftCorner,
                                        rightCorner = rightCorner,
                                        inset = inset,
                                    )
                                }
                                return Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        rect,
                                        topLeft = CornerRadius((leftCorner - inset).coerceAtLeast(0f)),
                                        bottomLeft = CornerRadius((leftCorner - inset).coerceAtLeast(0f)),
                                        topRight = CornerRadius((rightCorner - inset).coerceAtLeast(0f)),
                                        bottomRight = CornerRadius((rightCorner - inset).coerceAtLeast(0f)),
                                    ),
                                )
                            }
                            }
                            drawPath(
                                chipPath(),
                                color = faded(chipColor, chipFade),
                            )
                            if (morph > .01f && !span.isSpan) {
                                drawPath(
                                    chipPath(chipBorderPx / 2f),
                                    color = faded(eventColor.copy(alpha = .16f), morph * chipFade),
                                    style = Stroke(width = chipBorderPx),
                                )
                                val textProgress = smoothStep(((morph - .5f) / .5f).coerceIn(0f, 1f))
                                val layouts = if (chipWraps) twoLineLayouts else oneLineLayouts
                                if (textProgress > .01f) layouts[event.id]?.let { layout ->
                                    drawText(
                                        layout,
                                        topLeft = Offset(
                                            x + chipTextStartPx,
                                            y + (height - layout.size.height) / 2f,
                                        ),
                                        color = faded(colors.Ink, textProgress * chipFade),
                                    )
                                }
                            }
                        } else if (hasMarker) {
                            drawRoundRect(
                                color = faded(
                                    colors.eventFill(colors.forEvent(Color(event.color))),
                                    1f - detailProgress,
                                ),
                                topLeft = Offset(markerX, markerTop),
                                size = Size(markerWidth, markerHeight),
                                cornerRadius = CornerRadius(2.dp.toPx()),
                            )
                        }
                        if (hasMarker) markerLeft += baseMarkerWidth + eventMarkerGapPx
                    }
                    val overflowProgress = smoothStep(((detailProgress - .5f) / .5f).coerceIn(0f, 1f))
                    if (overflowProgress > .01f) {
                        overflowLayouts[index]?.let { layout ->
                            drawText(
                                layout,
                                topLeft = Offset(
                                    cellLeft + (cellWidthPx - layout.size.width) / 2f,
                                    eventAreaTop + lanes.top(shownCount, column) +
                                        (overflowHeightPx - layout.size.height) / 2f,
                                ),
                                color = faded(colors.Ink3, overflowProgress),
                            )
                        }
                    }
                }
                // A multi-day title belongs to the weekly run, not to each
                // individual day segment. Draw it after the cell clips so it
                // can use the complete connected width.
                if (detailProgress > .01f) {
                    // The run grows out of its first day's marker the way
                    // a single-day card does, so re-derive the marker a lane
                    // occupies in a cell with the same math the cells use.
                    fun laneMarker(cellIndex: Int, lane: Int): Rect? {
                        val widths = compactMarkerWidths[cellIndex]
                        val slots = cellEvents[cellIndex]
                        val slotEvent = slots.getOrNull(lane) ?: return null
                        // Markers skip empty slots, so a lane maps to the
                        // count of real events above it.
                        val marker = slots.take(lane).count { it != null }
                        if (marker >= widths.size) return null
                        val gaps = eventMarkerGapPx * (widths.size - 1).coerceAtLeast(0)
                        var rawTotal = gaps
                        widths.forEach { width -> rawTotal += width }
                        val scale = if (rawTotal > 0f) {
                            min(1f, (cellWidthPx - gaps).coerceAtLeast(1f) / rawTotal)
                        } else {
                            1f
                        }
                        val markerRow = cellIndex / 7
                        val markerColumn = cellIndex % 7
                        var left = gridLeftPx + cellWidthPx * markerColumn +
                            (cellWidthPx - rawTotal * scale) / 2f
                        repeat(marker) { earlier -> left += widths[earlier] * scale + eventMarkerGapPx }
                        val width = widths[marker] * scale
                        val height = with(density) {
                            if (slotEvent.allDay) 3.dp.toPx() else 5.dp.toPx()
                        }
                        val areaTop = dateTopFor(markerRow, markerColumn) +
                            (compactDateSizePx + (detailedDateSizePx - compactDateSizePx) * detailProgress) +
                            dateGapPx
                        val markerTop = areaTop + (eventAreaHeightPx - height) / 2f
                        return Rect(left, markerTop, left + width, markerTop + height)
                    }
                    repeat(rows) { row ->
                        repeat(7) { column ->
                            val index = row * 7 + column
                            val date = cellDates[index]
                            val dayEvents = cellEvents[index]
                            val lanes = rowLanes[row]
                            dayEvents.take(shownCounts[index]).forEachIndexed { lane, event ->
                                if (event == null) return@forEachIndexed
                                val chipHeightPx = lanes.height(lane, column)
                                val chipWraps = chipHeightPx > oneLineChipHeightPx
                                val span = expandedMonthSpanSegment(event, date, column)
                                if (!span.isSpan || span.continuesFromPrevious) return@forEachIndexed
                                var endColumn = column
                                while (endColumn < 6) {
                                    val nextIndex = row * 7 + endColumn + 1
                                    if (lane >= shownCounts[nextIndex] || cellEvents[nextIndex].getOrNull(lane)?.id != event.id) break
                                    endColumn++
                                }
                                val lastDate = cellDates[row * 7 + endColumn]
                                val endSpan = expandedMonthSpanSegment(event, lastDate, endColumn)
                                val barLeft = gridLeftPx + cellWidthPx * column +
                                    if (span.continuesFromPreviousWeek) 0f else chipHorizontalPaddingPx
                                val barRight = gridLeftPx + cellWidthPx * (endColumn + 1) -
                                    if (endSpan.continuesToNextWeek) 0f else chipHorizontalPaddingPx
                                val chipTop = rowTopFor(row) + dateTopPaddingPx +
                                    (compactDateSizePx + (detailedDateSizePx - compactDateSizePx) * detailProgress) +
                                    dateGapPx + lanes.top(lane, column)
                                // Run the whole bar through the marker-to-card
                                // morph its day segments take, so a span opens
                                // and closes with the rest of the grid instead
                                // of fading in over it at full width.
                                val startMarker = laneMarker(index, lane)
                                val endMarker = laneMarker(row * 7 + endColumn, lane)
                                val morph = if (startMarker != null && endMarker != null) detailProgress else 1f
                                val fromLeft = startMarker?.left ?: barLeft
                                val fromTop = startMarker?.top ?: chipTop
                                val fromHeight = startMarker?.height ?: chipHeightPx
                                // Reaching from the first marker to the last
                                // one starts the bar at nearly its full width,
                                // so it can only appear rather than arrive.
                                // Instead it sits exactly on the first day's
                                // own card and unrolls from there across the
                                // run, closing one gutter after another.
                                val firstChipRight = gridLeftPx + cellWidthPx * (column + 1) -
                                    if (span.continuesToNext) 0f else chipHorizontalPaddingPx
                                val firstRight = startMarker?.let {
                                    it.right + (firstChipRight - it.right) * morph
                                } ?: firstChipRight
                                val join = smoothStep(((morph - .4f) / .6f).coerceIn(0f, 1f))
                                val leftEdge = fromLeft + (barLeft - fromLeft) * morph
                                val rightEdge = firstRight + (barRight - firstRight) * join
                                val top = fromTop + (chipTop - fromTop) * morph
                                val bottom = top + fromHeight + (chipHeightPx - fromHeight) * morph
                                val markerCornerPx = with(density) { 2.dp.toPx() }
                                val runCornerPx = markerCornerPx + (chipCornerPx - markerCornerPx) * morph
                                fun weeklyPath(inset: Float = 0f): Path {
                                    val corner = (runCornerPx - inset).coerceAtLeast(0f)
                                    return if (
                                        span.continuesFromPreviousWeek || endSpan.continuesToNextWeek
                                    ) {
                                        val outer = Rect(leftEdge, top, rightEdge, bottom)
                                        monthArrowPath(
                                            rect = outer,
                                            arrow = min(outer.width / 3f, outer.height * .42f),
                                            pointFromPrevious = span.continuesFromPreviousWeek,
                                            pointToNext = endSpan.continuesToNextWeek,
                                            leftCorner = runCornerPx,
                                            rightCorner = runCornerPx,
                                            inset = inset,
                                        )
                                    } else Path().apply {
                                        addRoundRect(
                                            RoundRect(
                                                Rect(leftEdge + inset, top + inset, rightEdge - inset, bottom - inset),
                                                cornerRadius = CornerRadius(corner),
                                            ),
                                        )
                                    }
                                }
                                val eventColor = colors.forEvent(Color(event.color))
                                // Sitting on a card that is already drawn,
                                // the bar needs no fade of its own; a lane
                                // with no marker to grow from still does.
                                val runFade = if (startMarker != null) 1f else detailProgress
                                drawPath(
                                    weeklyPath(),
                                    color = faded(colors.eventFill(eventColor), runFade),
                                )
                                drawPath(
                                    weeklyPath(chipBorderPx / 2f),
                                    color = faded(eventColor.copy(alpha = .16f), morph * runFade),
                                    style = Stroke(width = chipBorderPx),
                                )
                                val textProgress = smoothStep(((morph - .5f) / .5f).coerceIn(0f, 1f)) * runFade
                                if (textProgress <= .01f) return@forEachIndexed
                                val arrow = min((barRight - barLeft) / 3f, chipHeightPx * .42f)
                                val textLeft = barLeft +
                                    if (span.continuesFromPreviousWeek) arrow + chipTextStartPx / 2f else chipTextStartPx
                                val textRight = barRight -
                                    if (endSpan.continuesToNextWeek) arrow + chipTextEndPx / 2f else chipTextEndPx
                                val titleLayout = textMeasurer.measure(
                                    text = event.title,
                                    style = eventStyle,
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = if (chipWraps) 2 else 1,
                                    constraints = Constraints(
                                        maxWidth = (textRight - textLeft).roundToInt().coerceAtLeast(1),
                                    ),
                                )
                                // The title is laid out for the finished run,
                                // so keep it inside the bar that is still
                                // unrolling: it is uncovered as the days join
                                // rather than lying across bare paper.
                                clipRect(left = leftEdge, top = top, right = rightEdge, bottom = bottom) {
                                    drawText(
                                        titleLayout,
                                        topLeft = Offset(
                                            textLeft + (leftEdge - barLeft),
                                            (top + bottom) / 2f - titleLayout.size.height / 2f,
                                        ),
                                        color = faded(colors.Ink, textProgress),
                                    )
                                }
                            }
                        }
                    }
                }
            }
                contentFade = 1f
                drawWeekNumbers()
                if (sharedCompactRow) {
                    drawCompactWeekRow(
                        visual = compactRowVisual,
                        colors = colors,
                        selectorIndex = compactSelectorIndex,
                        bandTop = 0f,
                        bandHeight = compactStartHeightPx,
                        alpha = drawAlpha,
                        gutterPx = weekGutterPx,
                    )
                } else {
                    drawWeekdayHeadings()
                }
            }
            MonthGridHitTargets(
                selected = selected,
                month = month,
                weekStart = weekStart,
                events = laneSlots,
                journalDates = monthJournalDates,
                tasks = tasksByDueDate,
                targetHeight = detailedGridHeight,
                zoomState = zoomState,
                compactGridHeight = compactGridHeight,
                detailedGridHeight = detailedGridHeight,
                visibleGridHeight = visibleGridHeight,
                compactDay = compactDay,
                interactionEnabled = interactionEnabled,
                onDay = onDay,
                onEventClick = onEventClick,
                onEventAction = onEventAction,
                weekGutter = weekGutter,
                rowLanes = rowLanes,
                rowScales = rowScales,
            )
        }
    }
}

@Composable
private fun MonthGrid(
    selected: LocalDate,
    month: YearMonth,
    weekStart: CalinoWeekStart,
    events: List<CalEvent>,
    journals: List<JournalEntry>,
    detailProgress: Float,
    compactProgress: Float,
    compactDay: LocalDate,
    compactPagerOffset: Float,
    interactionEnabled: Boolean,
    onDay: (LocalDate) -> Unit,
) {
    // Read here rather than inside the draw scope, which is not composable.
    val today = LocalCalinoNow.current.today
    val locale = LocalCalinoLocale
    val eventDensity = LocalCalinoPreferences.current.eventDensity
    val geometry = remember(month, weekStart) { monthGridGeometry(month, weekStart) }
    val start = geometry.start
    val rows = geometry.rows
    // Index the month once per data/month change. The zoom animation only
    // changes layout progress; it must not make every cell rescan and
    // reparse the complete event list on every frame.
    val monthEvents = remember(events, geometry) { monthEventIndex(events, month, weekStart) }
    val monthJournalDates = remember(journals, geometry) { monthJournalDates(journals, month, weekStart) }
    val compactWeekStart = compactDay.startOfWeek(weekStart)
    val compactWeekRow = ((compactWeekStart.toEpochDay() - start.toEpochDay()) / 7L).toInt()
    val compactWeekIsInGrid = compactWeekRow in 0 until rows
    val indicatorIndex = (compactDay.weekdayColumn(weekStart) - compactPagerOffset).coerceIn(0f, 6f)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // One constraint subcomposition serves the entire grid. A
        // BoxWithConstraints per row caused six independent remeasurements on
        // every zoom frame just to calculate the indicator width.
        val gridHorizontalPadding = lerpDp(16.dp, 14.dp, compactProgress)
        val gridWidth = (maxWidth - gridHorizontalPadding - gridHorizontalPadding).coerceAtLeast(0.dp)
        val cellWidth = gridWidth / 7
        Column(
            Modifier.fillMaxSize().padding(horizontal = gridHorizontalPadding),
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .height(lerpDp(22.dp, 0.dp, compactProgress))
                    .graphicsLayer { alpha = 1f - compactProgress },
            ) {
                weekdayLetters(weekStart, locale).forEach {
                    Text(
                        it,
                        Modifier.weight(1f),
                        fontSize = 10.sp,
                        color = CalinoColors.Ink3,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            (0 until rows).forEach { row ->
                val isCompactWeek = compactWeekIsInGrid && row == compactWeekRow
                val rowWeight = when {
                    compactProgress <= .001f || !compactWeekIsInGrid -> 1f
                    isCompactWeek -> 1f
                    else -> (1f - compactProgress).coerceAtLeast(.001f)
                }
                Box(
                    Modifier.fillMaxWidth()
                        .weight(rowWeight)
                        .clipToBounds()
                        .graphicsLayer { alpha = if (isCompactWeek) 1f else 1f - compactProgress },
                ) {
                    if (isCompactWeek && compactProgress > .001f) {
                        Box(
                            Modifier.offset(x = cellWidth * indicatorIndex)
                                .width(cellWidth)
                                .height(58.dp)
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 3.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CalinoColors.Ink.copy(alpha = .95f * compactProgress)),
                        )
                    }
                    if (isCompactWeek) {
                        Row(Modifier.fillMaxSize()) {
                            (0 until 7).forEach { col ->
                                val date = start.plusDays((row * 7 + col).toLong())
                                DayCell(
                                    date = date,
                                    selected = date == selected,
                                    compactSelectedWeight = if (isCompactWeek) {
                                        (1f - abs(indicatorIndex - col.toFloat())).coerceIn(0f, 1f) * compactProgress
                                    } else {
                                        0f
                                    },
                                    inMonth = YearMonth.from(date) == month,
                                    events = monthEvents[date].orEmpty(),
                                    hasJournal = date in monthJournalDates,
                                    detailProgress = detailProgress,
                                    compactProgress = compactProgress,
                                    interactive = interactionEnabled && (isCompactWeek || compactProgress < .86f),
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    onDay = { onDay(date) },
                                )
                            }
                        }
                    } else {
                        // Swap the expensive month cells for the lightweight
                        // row only through an explicit, short crossfade. This
                        // removes the old hard pop at the optimization
                        // threshold while keeping the expensive trees mounted
                        // for only a small overlap window.
                        val placeholderStart = CompactMonthRowPlaceholderThreshold - CompactMonthRowCrossfadeHalfWidth
                        val placeholderEnd = CompactMonthRowPlaceholderThreshold + CompactMonthRowCrossfadeHalfWidth
                        val placeholderBlend = ((compactProgress - placeholderStart) /
                            (placeholderEnd - placeholderStart)).coerceIn(0f, 1f)
                        val collapseStart = CollapsedMonthRowThreshold - CollapsedMonthRowCrossfadeHalfWidth
                        val collapseEnd = CollapsedMonthRowThreshold + CollapsedMonthRowCrossfadeHalfWidth
                        val collapseBlend = ((compactProgress - collapseStart) /
                            (collapseEnd - collapseStart)).coerceIn(0f, 1f)
                        val fullCellAlpha = 1f - placeholderBlend
                        val compactRowAlpha = placeholderBlend * (1f - collapseBlend)

                        if (fullCellAlpha > .001f) {
                            Row(
                                Modifier.fillMaxSize().graphicsLayer { alpha = fullCellAlpha },
                            ) {
                                (0 until 7).forEach { col ->
                                    val date = start.plusDays((row * 7 + col).toLong())
                                    DayCell(
                                        date = date,
                                        selected = date == selected,
                                        compactSelectedWeight = 0f,
                                        inMonth = YearMonth.from(date) == month,
                                        events = monthEvents[date].orEmpty(),
                                        hasJournal = date in monthJournalDates,
                                        detailProgress = detailProgress,
                                        compactProgress = compactProgress,
                                        interactive = interactionEnabled && compactProgress < .86f,
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        onDay = { onDay(date) },
                                    )
                                }
                            }
                        }
                        if (compactRowAlpha > .001f) {
                            // Before the row becomes fully collapsed, retain
                            // its date labels and marker affordances with the
                            // cheap representation. It preserves the visible
                            // fade and geometry without measuring a full
                            // DayCell/EventDensity tree for every hidden row.
                            CompactMonthRow(
                                start = start.plusDays((row * 7).toLong()),
                                month = month,
                                selected = selected,
                                events = monthEvents,
                                journalDates = monthJournalDates,
                                weekStart = weekStart,
                                compactProgress = compactProgress,
                                interactive = interactionEnabled && compactProgress < .86f,
                                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = compactRowAlpha },
                                onDay = onDay,
                            )
                        }
                        if (fullCellAlpha <= .001f && compactRowAlpha <= .001f) {
                            // At this point the row is almost fully transparent.
                            // Retain its weighted box so the shared month-to-
                            // week geometry remains continuous, but compose no
                            // date/event content for the final frames.
                            Box(Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactMonthRow(
    start: LocalDate,
    month: YearMonth,
    selected: LocalDate,
    weekStart: CalinoWeekStart,
    events: Map<LocalDate, List<CalEvent>>,
    journalDates: Set<LocalDate>,
    compactProgress: Float,
    interactive: Boolean,
    modifier: Modifier,
    onDay: (LocalDate) -> Unit,
) {
    val calinoToday = LocalCalinoNow.current.today
    val fullDateFormatter = localizedDateFormatter("EEEE, MMMM d")
    val selectedLabel = stringResource(R.string.cal_selected)
    val eventsLabel = stringResource(R.string.cal_events_prefix)
    Row(modifier) {
        repeat(7) { column ->
            val date = start.plusDays(column.toLong())
            val inMonth = YearMonth.from(date) == month
            val today = date == calinoToday
            val dayEvents = events[date].orEmpty()
            val dateDescription = remember(date, selected, dayEvents, fullDateFormatter, selectedLabel, eventsLabel) {
                buildString {
                    append(date.format(fullDateFormatter))
                    // Preserve selection in the spoken label throughout the collapse.
                    if (date == selected) append(", ").append(selectedLabel)
                    if (dayEvents.isNotEmpty()) append(", ").append(eventsLabel).append(": ").append(dayEvents.joinToString { it.title })
                }
            }
            val cellModifier = if (interactive) {
                Modifier
                    .clickable { onDay(date) }
                    .semantics(mergeDescendants = true) { contentDescription = dateDescription }
            } else {
                Modifier.clearAndSetSemantics { }
            }
            val eventDensity = LocalCalinoPreferences.current.eventDensity
            // The Today fill fades out before the compact row settles. Keep
            // the label dark rather than leaving white text on the canvas.
            val regularDateColor = if (inMonth) CalinoColors.Ink2 else CalinoColors.Ink3.copy(.5f)
            val dateColor = if (today) {
                lerpColor(CalinoColors.OnAccent, CalinoColors.Ink2, compactProgress)
            } else {
                regularDateColor
            }
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(lerpDp(4.dp, 14.dp, compactProgress)))
                    .background(if (today) CalinoColors.Accent.copy(.05f * (1f - compactProgress)) else Color.Transparent)
                    .then(cellModifier)
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.fillMaxWidth().height(15.dp * compactProgress),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        date.dayOfWeek.getDisplayName(TextStyle.NARROW, LocalCalinoLocale),
                        fontSize = 10.sp,
                        color = CalinoColors.Ink3,
                    )
                }
                Box(
                    Modifier.width(18.dp).height(18.dp).clip(CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        date.dayOfMonth.toString(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = dateColor,
                    )
                }
                Row(
                    Modifier.fillMaxWidth().height(7.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dayEvents.take(monthCellMarkerCap(eventDensity, 3)).forEach { event ->
                        Box(
                            Modifier
                                .width(if (event.allDay) 16.dp else 4.dp)
                                .height(if (event.allDay) 3.dp else 4.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(CalinoColors.forEvent(Color(event.color))),
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth().height(6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (date in journalDates) {
                        Box(Modifier.size(4.dp).clip(CircleShape).background(CalinoColors.Plum))
                    }
                }
            }
        }
    }
}

/**
 * How many event cards fit in one expanded month cell: cards of [chipHeightPx]
 * stacked [chipGapPx] apart inside [chipAreaHeightPx]. The last card needs no
 * trailing gap, so the gap is added back before dividing.
 */
/**
 * The same capacity, lowered by the user's density setting.
 *
 * A cap over the measured geometry, never a replacement for it: Dense means
 * "everything that fits", not cards drawn past the bottom of the cell.
 */
internal fun monthCellChipCapacity(
    chipAreaHeightPx: Float,
    chipHeightPx: Float,
    chipGapPx: Float,
    densityCap: Int,
): Int = min(
    monthCellChipCapacity(chipAreaHeightPx, chipHeightPx, chipGapPx),
    densityCap.coerceAtLeast(0),
)

/**
 * How many markers a compact cell draws: the renderer's own structural limit,
 * then the user's. A renderer that only has room for three never draws four
 * because the setting says Dense.
 */
internal fun monthCellMarkerCap(density: CalinoEventDensity, rendererMax: Int): Int =
    min(rendererMax, density.maxItems)

/** The event-title line height every expanded-month card measures with. */
private val CompactEventLineHeight = 12.sp

/** A card tall enough for two lines of the event style: the one-line card plus one more line. */
internal fun monthTwoLineChipHeightPx(oneLineHeightPx: Float, lineHeightPx: Float): Float =
    oneLineHeightPx + lineHeightPx

/**
 * The stacked card lanes of one week row. Every day in the row shares them, so
 * a multi-day span stays level across its days. A lane is one line tall unless
 * a title in it needs a second line, in which case that lane alone is taller:
 * a card whose title fits on one line stays one line.
 */
internal class MonthRowLanes(
    private val heightsPx: FloatArray,
    private val gapPx: Float,
    private val oneLineHeightPx: Float,
    /** Per day: where each card of that day starts and how tall it is, once packed. */
    private val columnTops: Array<FloatArray>? = null,
    private val columnHeights: Array<FloatArray>? = null,
) {
    private val tops = FloatArray(heightsPx.size + 1).also { tops ->
        var y = 0f
        heightsPx.forEachIndexed { lane, height ->
            tops[lane] = y
            y += height + gapPx
        }
        tops[heightsPx.size] = y
    }

    /** Distance from the top of the card area to the top of [lane]. */
    fun top(lane: Int): Float =
        if (lane <= heightsPx.size) tops[lane.coerceAtLeast(0)]
        else tops[heightsPx.size] + (lane - heightsPx.size) * (oneLineHeightPx + gapPx)

    fun height(lane: Int): Float = heightsPx.getOrElse(lane) { oneLineHeightPx }

    /**
     * Where [lane] starts on day [column]. Once the row has been packed
     * ([packedByDay]) a day's cards sit directly under that day's own card
     * above, so one tall title does not push the other days' cards down.
     */
    fun top(lane: Int, column: Int): Float {
        val tops = columnTops?.getOrNull(column) ?: return top(lane)
        return if (lane < tops.size) tops[lane.coerceAtLeast(0)]
        else tops.last() + (lane - tops.size + 1) * (oneLineHeightPx + gapPx)
    }

    /** How tall the card in [lane] on day [column] is. */
    fun height(lane: Int, column: Int): Float =
        columnHeights?.getOrNull(column)?.getOrNull(lane) ?: oneLineHeightPx

    internal fun rowHeights(): FloatArray = heightsPx.copyOf()

    /** Whether any lane here is taller than a one-line card. */
    val hasTallLane: Boolean get() = heightsPx.any { it > oneLineHeightPx }

    /**
     * How many lanes, counted from the top, end inside [areaPx], never more
     * than [densityCap]. Lanes past the measured ones count as one-line cards.
     */
    fun fit(areaPx: Float, densityCap: Int): Int {
        val cap = densityCap.coerceAtLeast(0)
        var count = 0
        val days = columnTops?.size ?: 0
        while (count < cap) {
            val fits = if (days == 0) {
                top(count) + height(count) <= areaPx
            } else {
                (0 until days).all { top(count, it) + height(count, it) <= areaPx }
            }
            if (!fits) break
            count++
        }
        return count
    }
}

/**
 * Packs one week row day by day. [ids] is each day's cards by lane (null for an
 * empty slot) and [wraps] says which of them need a second line; a card only
 * takes that line where the row's lanes allow its lane to be tall. A card
 * starts under the lowest card above it on any day it covers, so a multi-day
 * span stays level across its days while days it does not touch close up
 * around a short card.
 */
internal fun <T> MonthRowLanes.packedByDay(
    ids: List<List<T?>>,
    wraps: List<List<Boolean>>,
    laneCount: Int,
    twoLineHeightPx: Float,
    oneLineHeightPx: Float,
    gapPx: Float,
): MonthRowLanes {
    val days = ids.size
    val bottoms = FloatArray(days)
    val tops = Array(days) { FloatArray(laneCount + 1) }
    val heights = Array(days) { FloatArray(laneCount) { oneLineHeightPx } }
    for (lane in 0 until laneCount) {
        var day = 0
        while (day < days) {
            val id = ids[day].getOrNull(lane)
            if (id == null) {
                tops[day][lane] = bottoms[day]
                day++
                continue
            }
            var end = day
            while (end + 1 < days && ids[end + 1].getOrNull(lane) == id) end++
            val top = (day..end).maxOf { bottoms[it] }
            val tall = height(lane) > oneLineHeightPx &&
                (day..end).any { wraps[it].getOrElse(lane) { false } }
            val height = if (tall) twoLineHeightPx else oneLineHeightPx
            for (c in day..end) {
                tops[c][lane] = top
                heights[c][lane] = height
                bottoms[c] = top + height + gapPx
            }
            day = end + 1
        }
    }
    for (day in 0 until days) tops[day][laneCount] = bottoms[day]
    return MonthRowLanes(
        heightsPx = rowHeights(),
        gapPx = gapPx,
        oneLineHeightPx = oneLineHeightPx,
        columnTops = tops,
        columnHeights = heights,
    )
}

/**
 * The lanes of one week row. [laneWraps] says, per lane, whether a title there
 * needs a second line. Wrapping lanes are made taller from the top down for as
 * long as every lane the user's [densityCap] shows still fits in [areaPx], so a
 * taller card never costs anyone an event. A lane that no longer fits stays one
 * line while the ones above it keep their second line.
 */
internal fun monthRowLanes(
    laneWraps: List<Boolean>,
    oneLineHeightPx: Float,
    twoLineHeightPx: Float,
    gapPx: Float,
    areaPx: Float,
    densityCap: Int,
    /**
     * Which cards wrap, by day then lane. When given, a lane may be tall as long
     * as the tallest single day still fits: days are stacked separately, so wraps
     * on different days do not add up.
     */
    dayWraps: List<List<Boolean>>? = null,
): MonthRowLanes {
    val shown = min(laneWraps.size, densityCap.coerceAtLeast(0))
    val extraPx = twoLineHeightPx - oneLineHeightPx
    val baseStackPx = shown * oneLineHeightPx + gapPx * (shown - 1).coerceAtLeast(0)
    var usedPx = baseStackPx
    val dayExtras = IntArray(dayWraps?.size ?: 0)
    val heights = FloatArray(laneWraps.size) { lane ->
        val tall = lane < shown && laneWraps[lane] && if (dayWraps == null) {
            usedPx + extraPx <= areaPx
        } else {
            val worst = dayWraps.indices.maxOf { day ->
                dayExtras[day] + if (dayWraps[day].getOrElse(lane) { false }) 1 else 0
            }
            baseStackPx + extraPx * worst <= areaPx
        }
        if (tall) {
            usedPx += extraPx
            dayWraps?.forEachIndexed { day, flags ->
                if (flags.getOrElse(lane) { false }) dayExtras[day]++
            }
            twoLineHeightPx
        } else {
            oneLineHeightPx
        }
    }
    return MonthRowLanes(heights, gapPx, oneLineHeightPx)
}

/**
 * How tall each expanded week row is, as a multiple of the equal row height, so
 * the weeks that matter get room for taller cards.
 *
 * The web app's adaptive month rows open the focus week first, then the weeks
 * after it, and the weeks before it last. This is the same rule for a grid whose
 * rows start out equal: [firstLiveRow] is the first week that has not finished
 * (rows above it are past). A live row that would like more than an equal share
 * to show every card the density setting allows -- with its wrapping titles on
 * two lines -- takes the difference from the past rows, the oldest first, and
 * past rows never shrink below one-line cards under the date. Live rows are
 * served in order, the current week before the ones after it. Nothing moves
 * when no live row wants more, so a grid with room to spare stays level.
 *
 * Rows always add up to [rowLaneWraps]`.size` equal rows.
 */
internal fun monthRowHeightScales(
    rowLaneWraps: List<List<Boolean>>,
    firstLiveRow: Int,
    equalRowPx: Float,
    chromePx: Float,
    oneLineHeightPx: Float,
    twoLineHeightPx: Float,
    gapPx: Float,
    overflowHeightPx: Float,
    densityCap: Int,
    /** Which cards wrap, by row, day, lane; each day stacks on its own. Null means one day per row. */
    rowDayWraps: List<List<List<Boolean>>>? = null,
): List<Float> {
    val rows = rowLaneWraps.size
    val level = List(rows) { 1f }
    if (rows == 0 || equalRowPx <= 0f || firstLiveRow >= rows) return level
    val cap = densityCap.coerceAtLeast(0)
    val extraPx = twoLineHeightPx - oneLineHeightPx
    fun need(row: Int, tall: Boolean): Float {
        val wraps = rowLaneWraps[row]
        val shown = min(wraps.size, cap)
        var stack = shown * oneLineHeightPx + gapPx * (shown - 1).coerceAtLeast(0)
        if (tall) {
            val days = rowDayWraps?.getOrNull(row) ?: listOf(wraps)
            stack += extraPx * days.maxOf { day -> day.take(shown).count { it } }
        }
        if (wraps.size > shown) stack += overflowHeightPx + gapPx
        return chromePx + stack
    }
    val floorPx = chromePx + oneLineHeightPx
    // What each row can give up, and what each live row still asks for. A past
    // row gives up anything beyond one-line cards; a live row that asks for
    // nothing gives up only what it does not need for its own second lines.
    val heights = FloatArray(rows) { equalRowPx }
    val want = FloatArray(rows) { row ->
        if (row < firstLiveRow) 0f else (need(row, tall = true) - equalRowPx).coerceAtLeast(0f)
    }
    val spare = FloatArray(rows) { row ->
        when {
            row < firstLiveRow ->
                (equalRowPx - maxOf(need(row, tall = false), floorPx)).coerceAtLeast(0f)
            want[row] > 0f -> 0f
            else -> (equalRowPx - maxOf(need(row, tall = true), floorPx)).coerceAtLeast(0f)
        }
    }
    var available = spare.sum()
    for (row in firstLiveRow until rows) {
        if (available <= 0f) break
        val give = min(want[row], available)
        heights[row] += give
        available -= give
    }
    // The donors pay for exactly what the live rows took: past rows first,
    // oldest first, then the weeks furthest ahead.
    var owed = spare.sum() - available
    for (row in (0 until firstLiveRow) + (rows - 1 downTo firstLiveRow)) {
        val take = min(spare[row], owed)
        heights[row] -= take
        owed -= take
    }
    return List(rows) { heights[it] / equalRowPx }
}

internal fun monthCellChipCapacity(chipAreaHeightPx: Float, chipHeightPx: Float, chipGapPx: Float): Int {
    val pitch = chipHeightPx + chipGapPx
    if (pitch <= 0f) return 0
    return ((chipAreaHeightPx + chipGapPx) / pitch).toInt().coerceAtLeast(0)
}

/**
 * How many of a day's [eventCount] events get their own card. A day rolls up
 * only once it genuinely overruns its cell. When it does, the "+n" line has to
 * be paid for -- but it is a 14dp text line, not a 20dp card, so it is charged
 * at its own height via [overflowCapacity] (how many cards still fit once the
 * line is reserved) rather than by evicting a whole card. Those two are equal
 * when the line happens to cost a full slot, which is why a caller with only
 * one number can pass it twice.
 */
internal fun monthCellShownCount(eventCount: Int, capacity: Int, overflowCapacity: Int = capacity - 1): Int =
    if (eventCount <= capacity) {
        eventCount
    } else {
        // Never the whole count: a day that rolls up must still have something
        // left to roll up, or the "+n" would be counting nothing.
        overflowCapacity.coerceIn(0, eventCount - 1)
    }

/**
 * How many cards fit beside the "+n" line: the same measurement as
 * [monthCellChipCapacity], with the line's own height taken off the top.
 */
internal fun monthCellOverflowChipCapacity(
    chipAreaHeightPx: Float,
    chipHeightPx: Float,
    chipGapPx: Float,
    overflowHeightPx: Float,
    densityCap: Int,
): Int = monthCellChipCapacity(
    (chipAreaHeightPx - overflowHeightPx - chipGapPx).coerceAtLeast(0f),
    chipHeightPx,
    chipGapPx,
    densityCap,
)

internal fun monthEventIndex(
    events: List<CalEvent>,
    month: YearMonth,
    weekStart: CalinoWeekStart,
): Map<LocalDate, List<CalEvent>> = monthEventIndex(EventDateIndex.build(events), month, weekStart)

internal fun monthEventIndex(
    eventDateIndex: EventDateIndex,
    month: YearMonth,
    weekStart: CalinoWeekStart,
): Map<LocalDate, List<CalEvent>> {
    val start = month.gridStart(weekStart)
    val cellCount = monthGridRows(month, weekStart) * 7
    return buildMap {
        repeat(cellCount) { index ->
            val date = start.plusDays(index.toLong())
            val dayEvents = eventDateIndex.eventsOn(date).sortedBy(::expandedMonthEventPriority)
            if (dayEvents.isNotEmpty()) put(date, dayEvents)
        }
    }
}

/**
 * Per-cell card slots for the month grid, `null` for a reserved empty lane.
 *
 * Within each week row a multi-day span keeps one lane on every day it covers,
 * so its segments join into a single bar. Lanes are assigned greedily, longest
 * run first, then earliest start, then id -- the same rule as Calino Web's
 * `assignSpanLanes`. A lane a span leaves free on a day is filled by that
 * day's next single-day event, and only stays empty when none is left.
 */
internal fun monthLaneSlots(
    monthEvents: Map<LocalDate, List<CalEvent>>,
    start: LocalDate,
    rows: Int,
): Map<LocalDate, List<CalEvent?>> = buildMap {
    repeat(rows) { row ->
        val dates = List(7) { column -> start.plusDays((row * 7 + column).toLong()) }
        val columnsOf = linkedMapOf<String, MutableList<Int>>()
        dates.forEachIndexed { column, date ->
            monthEvents[date].orEmpty().forEach { event ->
                if (expandedMonthSpanSegment(event, date, column).isSpan) {
                    columnsOf.getOrPut(event.id) { mutableListOf() } += column
                }
            }
        }
        val laneOf = HashMap<String, Int>()
        val occupied = mutableListOf<BooleanArray>()
        columnsOf.entries
            .sortedWith(
                compareByDescending<Map.Entry<String, MutableList<Int>>> { it.value.size }
                    .thenBy { it.value.first() }
                    .thenBy { it.key },
            )
            .forEach { (id, columns) ->
                var lane = 0
                while (lane < occupied.size && columns.any { occupied[lane][it] }) lane++
                if (lane == occupied.size) occupied += BooleanArray(7)
                columns.forEach { occupied[lane][it] = true }
                laneOf[id] = lane
            }
        dates.forEach { date ->
            val dayEvents = monthEvents[date].orEmpty()
            if (dayEvents.isEmpty()) return@forEach
            val byLane = HashMap<Int, CalEvent>()
            val singles = ArrayDeque<CalEvent>()
            dayEvents.forEach { event ->
                val lane = laneOf[event.id]
                if (lane != null && lane !in byLane) byLane[lane] = event else singles += event
            }
            val maxLane = byLane.keys.maxOrNull() ?: -1
            val slots = ArrayList<CalEvent?>(dayEvents.size)
            for (lane in 0..maxLane) slots += byLane[lane] ?: singles.removeFirstOrNull()
            slots += singles
            put(date, slots)
        }
    }
}

/** Stable lane priority for the expanded month: spans, recurrence members, then one-offs. */
private fun expandedMonthEventPriority(event: CalEvent): Int {
    return when {
        event.lastCoveredDate() != null -> 0
        event.recurrence != null || event.recurrenceId != null || event.recurrenceDate != null -> 1
        else -> 2
    }
}

internal data class ExpandedMonthSpanSegment(
    val isSpan: Boolean,
    val continuesFromPrevious: Boolean,
    val continuesToNext: Boolean,
    val continuesFromPreviousWeek: Boolean,
    val continuesToNextWeek: Boolean,
)

/**
 * The outline of a multi-day card that carries on into the neighbouring week:
 * a pennant with a sharp point (and a point on the side it arrives from).
 *
 * [rect] is the card itself. With an [inset] the outline is moved inward by
 * that distance *perpendicular to every edge*, slopes included, which is what a
 * border stroked along it needs to stay one thickness all the way round.
 * Insetting each side by the same amount along x and y instead leaves the
 * slanted edges thinner, so the border reads as uneven and jagged there.
 */
internal fun monthArrowPath(
    rect: Rect,
    arrow: Float,
    pointFromPrevious: Boolean,
    pointToNext: Boolean,
    leftCorner: Float,
    rightCorner: Float,
    inset: Float = 0f,
): Path {
    val (corners, radii) = monthArrowVertices(rect, arrow, pointFromPrevious, pointToNext, leftCorner, rightCorner)
    return roundedPolygonPath(
        insetConvexPolygon(corners, inset),
        radii.map { (it - inset).coerceAtLeast(0f) },
    )
}

/** The vertices of [monthArrowPath], clockwise from the top-left, with their corner radii (0 = sharp). */
internal fun monthArrowVertices(
    rect: Rect,
    arrow: Float,
    pointFromPrevious: Boolean,
    pointToNext: Boolean,
    leftCorner: Float,
    rightCorner: Float,
): Pair<List<Offset>, List<Float>> {
    val cy = rect.center.y
    val corners = ArrayList<Offset>(8)
    val radii = ArrayList<Float>(8)
    fun vertex(x: Float, y: Float, radius: Float) {
        corners += Offset(x, y)
        radii += radius
    }
    if (pointFromPrevious) vertex(rect.left + arrow, rect.top, 0f) else vertex(rect.left, rect.top, leftCorner)
    if (pointToNext) {
        vertex(rect.right - arrow, rect.top, 0f)
        vertex(rect.right, cy, 0f)
        vertex(rect.right - arrow, rect.bottom, 0f)
    } else {
        vertex(rect.right, rect.top, rightCorner)
        vertex(rect.right, rect.bottom, rightCorner)
    }
    if (pointFromPrevious) {
        vertex(rect.left + arrow, rect.bottom, 0f)
        vertex(rect.left, cy, 0f)
    } else {
        vertex(rect.left, rect.bottom, leftCorner)
    }
    return corners to radii
}

/**
 * [vertices] (a convex polygon, clockwise on screen) with every edge moved
 * [distance] inward; each new vertex is where its two moved edges meet.
 */
internal fun insetConvexPolygon(vertices: List<Offset>, distance: Float): List<Offset> {
    if (distance <= 0f) return vertices
    val count = vertices.size
    fun normal(from: Offset, to: Offset): Offset {
        val dx = to.x - from.x
        val dy = to.y - from.y
        val length = kotlin.math.sqrt(dx * dx + dy * dy)
        return if (length <= 0f) Offset.Zero else Offset(-dy / length, dx / length)
    }
    return List(count) { i ->
        val before = normal(vertices[(i + count - 1) % count], vertices[i])
        val after = normal(vertices[i], vertices[(i + 1) % count])
        val scale = distance / (1f + before.x * after.x + before.y * after.y).coerceAtLeast(.2f)
        Offset(vertices[i].x + (before.x + after.x) * scale, vertices[i].y + (before.y + after.y) * scale)
    }
}

/**
 * A closed polygon whose vertices are rounded by a quadratic curve that starts
 * and ends [radii] along its two edges (never more than half an edge). A
 * radius of 0 leaves the vertex sharp.
 */
internal fun roundedPolygonPath(vertices: List<Offset>, radii: List<Float>): Path {
    val corners = roundedPolygonCorners(vertices, radii)
    return Path().apply {
        moveTo(corners[0].second.x, corners[0].second.y)
        for (i in 1 until corners.size) {
            lineTo(corners[i].first.x, corners[i].first.y)
            quadraticTo(vertices[i].x, vertices[i].y, corners[i].second.x, corners[i].second.y)
        }
        lineTo(corners[0].first.x, corners[0].first.y)
        quadraticTo(vertices[0].x, vertices[0].y, corners[0].second.x, corners[0].second.y)
        close()
    }
}

/** Where each rounded vertex's curve starts (on the edge before it) and ends (on the edge after). */
internal fun roundedPolygonCorners(vertices: List<Offset>, radii: List<Float>): List<Pair<Offset, Offset>> {
    val count = vertices.size
    return List(count) { i ->
        val here = vertices[i]
        fun toward(other: Offset): Offset {
            val dx = other.x - here.x
            val dy = other.y - here.y
            val length = kotlin.math.sqrt(dx * dx + dy * dy)
            if (length <= 0f) return here
            val reach = min(radii[i], length / 2f) / length
            return Offset(here.x + dx * reach, here.y + dy * reach)
        }
        toward(vertices[(i + count - 1) % count]) to toward(vertices[(i + 1) % count])
    }
}

internal fun expandedMonthSpanSegment(
    event: CalEvent,
    date: LocalDate,
    column: Int,
): ExpandedMonthSpanSegment {
    // A recurring span's model dates describe its master occurrence. Resolve
    // the occurrence covering this cell before deciding which edges continue;
    // comparing a later occurrence with the master's dates makes every later
    // segment look like a trailing fragment, so it is painted without a title.
    val spanLength = event.spanLengthDays()
    val first = event.occurrenceStartCovering(date)
    val last = first?.plusDays(spanLength)
    val isSpan = first != null && spanLength > 0L
    return ExpandedMonthSpanSegment(
        isSpan = isSpan,
        continuesFromPrevious = isSpan && date > first && column > 0,
        continuesToNext = isSpan && date < last && column < 6,
        continuesFromPreviousWeek = isSpan && date > first && column == 0,
        continuesToNextWeek = isSpan && date < last && column == 6,
    )
}

private fun monthJournalDates(
    journals: List<JournalEntry>,
    month: YearMonth,
    weekStart: CalinoWeekStart,
): Set<LocalDate> {
    val start = month.gridStart(weekStart)
    val endExclusive = start.plusDays((monthGridRows(month, weekStart) * 7).toLong())
    return journals.asSequence()
        .mapNotNull { it.date }
        .filter { it >= start && it < endExclusive }
        .toSet()
}

private fun monthGridRows(month: YearMonth, weekStart: CalinoWeekStart): Int {
    val start = month.gridStart(weekStart)
    return ((month.atEndOfMonth().toEpochDay() - start.toEpochDay()) / 7 + 1).toInt()
}

/**
 * Everything about a month's grid that depends on where the week begins.
 *
 * `rows` is 5 or 6 for the *same* month depending on the week start, so every
 * cache sized `rows * 7` has to be rebuilt when it changes. Keying those caches
 * on this value rather than on the month alone makes that automatic: a cache
 * that forgets the week start is the one bug in this area that stays invisible
 * until a user toggles the setting.
 */
@Immutable
internal data class MonthGridGeometry(
    val month: YearMonth,
    val weekStart: CalinoWeekStart,
    val start: LocalDate,
    val rows: Int,
) {
    val cellCount: Int get() = rows * 7

    /** How many borrowed cells precede the 1st. */
    val leadingCells: Int get() = month.leadingCells(weekStart)

    /** The flat cell index just past the last day of the month. */
    val trailingIndex: Int get() = leadingCells + month.lengthOfMonth()

    fun dateAt(index: Int): LocalDate = start.plusDays(index.toLong())
}

internal fun monthGridGeometry(month: YearMonth, weekStart: CalinoWeekStart): MonthGridGeometry =
    MonthGridGeometry(
        month = month,
        weekStart = weekStart,
        start = month.gridStart(weekStart),
        rows = monthGridRows(month, weekStart),
    )

@Composable
private fun DayCell(
    date: LocalDate,
    selected: Boolean,
    compactSelectedWeight: Float,
    inMonth: Boolean,
    events: List<CalEvent>,
    hasJournal: Boolean,
    detailProgress: Float,
    compactProgress: Float,
    interactive: Boolean,
    modifier: Modifier,
    onDay: () -> Unit,
) {
    val today = date == LocalCalinoNow.current.today
    val fullDateFormatter = localizedDateFormatter("EEEE, MMMM d")
    val selectedLabel = stringResource(R.string.cal_selected)
    val eventsLabel = stringResource(R.string.cal_events_prefix)
    val journalEntryLabel = stringResource(R.string.cal_journal_entry)
    val compactFade = (1f - compactProgress).coerceIn(0f, 1f)
    val selectedWeight = max(compactFade.takeIf { selected } ?: 0f, compactSelectedWeight)
        .coerceIn(0f, 1f)
    val monthFill = when {
        selected -> CalinoColors.AccentSoft.copy(alpha = .72f * compactFade)
        today -> CalinoColors.AccentSoft.copy(alpha = .45f * compactFade)
        else -> Color.Transparent
    }
    val dateDescription = remember(date, selected, events, hasJournal, fullDateFormatter, selectedLabel, eventsLabel, journalEntryLabel) {
        buildString {
            append(date.format(fullDateFormatter))
            if (selected) append(", ").append(selectedLabel)
            if (events.isNotEmpty()) append(", ").append(eventsLabel).append(": ").append(events.joinToString { it.title })
            if (hasJournal) append(", ").append(journalEntryLabel)
        }
    }
    val interactionModifier = if (interactive) {
        Modifier
            .clickable(interactionSource = null, indication = null, onClick = onDay)
            .semantics(mergeDescendants = true) {
                contentDescription = dateDescription
            }
    } else {
        Modifier.clearAndSetSemantics { }
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(lerpDp(4.dp, 14.dp, compactProgress)))
            .background(monthFill)
            .then(interactionModifier)
            .padding(
                horizontal = lerpDp(2.dp, 5.dp, compactProgress),
                vertical = lerpDp(2.dp, 11.dp, compactProgress),
            ),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        val weekdayHeight = lerpDp(0.dp, 15.dp, compactProgress)
        Box(
            Modifier.fillMaxWidth()
                .height(weekdayHeight)
                .graphicsLayer { alpha = compactProgress },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                date.dayOfWeek.getDisplayName(TextStyle.NARROW, LocalCalinoLocale),
                fontSize = 10.sp,
                color = lerpColor(CalinoColors.Ink3, CalinoColors.OnSelection, compactSelectedWeight),
            )
        }
        val dateSize = lerpDp(lerpDp(22.dp, 25.dp, detailProgress), 18.dp, compactProgress)
        val monthDateColor = when {
            inMonth -> CalinoColors.Ink2
            else -> CalinoColors.Ink3.copy(.5f)
        }
        val compactDateColor = if (compactSelectedWeight > .5f) CalinoColors.OnSelection else CalinoColors.Ink2
        Row(
            Modifier.fillMaxWidth().height(dateSize),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            val dateFontScale = (
                (12f + 1.5f * detailProgress) * (1f - compactProgress) +
                    16f * compactProgress
                ) / 16f
            Box(
                Modifier.width(lerpDp(dateSize, 30.dp, compactProgress)).height(dateSize).clip(CircleShape)
                    .background(
                        when {
                            selected -> CalinoColors.Accent.copy(alpha = compactFade)
                            today -> CalinoColors.Accent.copy(alpha = .78f * compactFade)
                            else -> Color.Transparent
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    date.dayOfMonth.toString(),
                    Modifier.graphicsLayer {
                        scaleX = dateFontScale
                        scaleY = dateFontScale
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = lerpColor(
                        lerpColor(monthDateColor, if (selected || today) CalinoColors.OnAccent else monthDateColor, selectedWeight),
                        compactDateColor,
                        compactProgress,
                    ),
                )
            }
        }
        EventDensityContent(events, detailProgress, Modifier.fillMaxWidth())
        // Journal dates are fixture/state data during this transition. Avoid
        // one AnimatedVisibility state machine in every cell; if journal data
        // changes later, the enclosing grid can animate that state change.
        Row(
            Modifier.fillMaxWidth().height(6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (hasJournal) {
                Box(Modifier.size(4.dp).clip(CircleShape).background(CalinoColors.Plum))
            }
        }
    }
}

/**
 * A single measured child per event continuously grows from its coarse dot or
 * all-day line into a readable chip. The layout interpolates positions and
 * widths rather than replacing the cell tree at a threshold.
 */
@Composable
private fun EventDensityContent(events: List<CalEvent>, detailProgress: Float, modifier: Modifier) {
    // Hoisted once: draw scopes cannot read the palette's composition local.
    val colors = CalinoColors
    // Only the first two events ever become readable chips. The remaining
    // events stay compact dots/lines and fade out as detail expands, so
    // measuring them as full composable subtrees only adds work to the hot
    // zoom path.
    val eventDensity = LocalCalinoPreferences.current.eventDensity
    val chipCount = monthCellMarkerCap(eventDensity, 2)
    val shownCount = events.size.coerceAtMost(chipCount)
    val compactExtraCount = (events.size - chipCount).coerceIn(0, 2)
    val overflow = events.size - monthCellShownCount(events.size, chipCount)
    val visibleMarkerCount = (shownCount + compactExtraCount)
        .coerceAtMost(monthCellMarkerCap(eventDensity, 4))
    val density = LocalDensity.current
    val compactMarkerWidthsPx = remember(events, density) {
        IntArray(visibleMarkerCount) { index ->
            with(density) { if (events[index].allDay) 18.dp.roundToPx() else 5.dp.roundToPx() }
        }
    }
    val compactMarkerTotalWidthPx = remember(events, density) { compactMarkerWidthsPx.sum() }
    Layout(
        content = {
            repeat(shownCount) { index -> EventDensityItem(events[index], detailProgress) }
            if (overflow > 0) {
                Text(
                    "+$overflow",
                    fontSize = 10.sp,
                    color = colors.Ink3,
                    modifier = Modifier.graphicsLayer { alpha = detailProgress },
                )
            }
        },
        modifier = modifier.drawBehind {
            val progress = detailProgress.coerceIn(0f, 1f)
            val gap = 3.dp.toPx()
            val totalGap = gap * (visibleMarkerCount - 1).coerceAtLeast(0)
            val compactScale = if (compactMarkerTotalWidthPx > 0) {
                min(1f, ((size.width - totalGap).coerceAtLeast(1f) / compactMarkerTotalWidthPx))
            } else {
                1f
            }
            val totalWidth = compactMarkerTotalWidthPx * compactScale + totalGap
            val compactStart = ((size.width - totalWidth) / 2f).coerceAtLeast(0f)
            var precedingWidth = 0f
            repeat(shownCount) { index -> precedingWidth += compactMarkerWidthsPx[index] * compactScale }
            repeat(compactExtraCount) { extraIndex ->
                val event = events[extraIndex + 2]
                val index = extraIndex + 2
                val compactWidth = compactMarkerWidthsPx[index] * compactScale
                val compactX = compactStart + precedingWidth + gap * index
                val childWidth = lerpInt(compactWidth.roundToInt(), 5.dp.toPx().roundToInt(), progress).toFloat()
                val compactHeight = if (event.allDay) 3.dp.toPx() else 5.dp.toPx()
                val childHeight = lerpInt(compactHeight.roundToInt(), 5.dp.toPx().roundToInt(), progress).toFloat()
                val x = lerpInt(compactX.roundToInt(), 0, progress).toFloat()
                val y = lerpInt(
                    ((size.height - compactHeight) / 2f).roundToInt(),
                    0,
                    progress,
                ).toFloat()
                val color = colors.forEvent(Color(event.color))
                val chipColor = colors.tint(Color(event.color), if (event.allDay) .18f else .10f)
                drawRoundRect(
                    color = lerpColor(color, chipColor, progress).copy(alpha = 1f - progress),
                    topLeft = androidx.compose.ui.geometry.Offset(
                        x.coerceIn(0f, max(0f, size.width - childWidth)),
                        y.coerceIn(0f, max(0f, size.height - childHeight)),
                    ),
                    size = androidx.compose.ui.geometry.Size(
                        childWidth.coerceAtLeast(1f),
                        childHeight.coerceAtLeast(1f),
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )
                precedingWidth += compactWidth
            }
        },
    ) { measurables, constraints ->
        val progress = detailProgress.coerceIn(0f, 1f)
        val width = constraints.maxWidth
        val gap = 3.dp.roundToPx()
        val totalGap = gap * (visibleMarkerCount - 1).coerceAtLeast(0)
        val compactScale = if (compactMarkerTotalWidthPx > 0) {
            min(1f, ((width - totalGap).coerceAtLeast(1) / compactMarkerTotalWidthPx.toFloat()))
        } else {
            1f
        }
        val totalWidth = (compactMarkerTotalWidthPx * compactScale + totalGap).roundToInt()
        val compactStart = ((width - totalWidth) / 2).coerceAtLeast(0)
        val chipHeight = 20.dp.roundToPx()
        val overflowHeight = 14.dp.roundToPx()
        val coarseHeight = 7.dp.roundToPx()
        val detailHeight = shownCount * chipHeight + if (overflow > 0) overflowHeight else 0
        val height = lerpInt(coarseHeight, detailHeight.coerceAtLeast(coarseHeight), progress)
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        val places = measurables.mapIndexed { index, measurable ->
            val isOverflow = overflow > 0 && index == shownCount
            if (isOverflow) {
                measurable.measure(Constraints.fixed(maxOf(1, width), maxOf(1, overflowHeight)))
            } else {
                val event = events[index]
                val compactWidth = (compactMarkerWidthsPx[index] * compactScale).roundToInt().coerceAtLeast(1)
                val targetWidth = width
                val childHeight = if (index < 2) {
                    lerpInt(if (event.allDay) 3.dp.roundToPx() else 5.dp.roundToPx(), chipHeight, progress)
                } else {
                    if (event.allDay) 3.dp.roundToPx() else 5.dp.roundToPx()
                }
                val childWidth = lerpInt(compactWidth, if (index < 2) targetWidth else 5.dp.roundToPx(), progress)
                    .coerceIn(1, maxOf(1, width))
                measurable.measure(Constraints.fixed(childWidth, maxOf(1, childHeight)))
            }
        }
        layout(width, height) {
            var precedingWidth = 0
            places.forEachIndexed { index, placeable ->
                if (overflow > 0 && index == shownCount) {
                    val y = lerpInt(coarseHeight + 2.dp.roundToPx(), shownCount * chipHeight, progress)
                    placeable.placeRelative(0, y.coerceIn(0, max(0, height - placeable.height)))
                } else {
                    val event = events[index]
                    val compactX = compactStart + precedingWidth + gap * index
                    val compactHeight = if (event.allDay) 3.dp.roundToPx() else 5.dp.roundToPx()
                    val coarseX = compactX
                    val coarseY = ((coarseHeight - compactHeight) / 2).coerceAtLeast(0)
                    val targetY = if (index < 2) index * chipHeight else 0
                    val x = lerpInt(coarseX, 0, progress)
                    val y = lerpInt(coarseY, targetY, progress)
                    placeable.placeRelative(
                        x.coerceIn(0, max(0, width - placeable.width)),
                        y.coerceIn(0, max(0, height - placeable.height)),
                    )
                    precedingWidth += (compactMarkerWidthsPx[index] * compactScale).roundToInt().coerceAtLeast(1)
                }
            }
        }
    }
}

@Composable
private fun EventDensityItem(event: CalEvent, detailProgress: Float) {
    val progress = detailProgress.coerceIn(0f, 1f)
    val color = CalinoColors.forEvent(Color(event.color))
    val chipColor = eventTint(color, if (event.allDay) .18f else .10f)
    Box(
        Modifier.fillMaxSize()
            .clip(RoundedCornerShape(lerpDp(2.dp, 6.dp, progress)))
            .background(lerpColor(color, chipColor, progress)),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier.padding(vertical = 3.dp)
                .width(lerpDp(0.dp, 2.5.dp, progress))
                .fillMaxHeight()
                .background(color)
                .alpha(progress),
        ) { }
        Text(
            event.title,
            Modifier.padding(start = lerpDp(0.dp, 8.dp, progress), end = 3.dp)
                .alpha(progress),
            fontSize = 10.5.sp,
            lineHeight = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = CalinoColors.Ink,
        )
    }
}

private fun lerpInt(start: Int, stop: Int, fraction: Float): Int =
    (start + (stop - start) * fraction.coerceIn(0f, 1f)).roundToInt()

private fun eventsFor(events: List<CalEvent>, date: LocalDate): List<CalEvent> =
    events.filter { it.occursOn(date) }

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EventChip(
    event: CalEvent,
    minHeight: Dp = 34.dp,
    onClick: (() -> Unit)? = null,
    agendaStyle: Boolean = false,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)? = null,
    onEventDrop: ((CalEvent, Float) -> Unit)? = null,
) {
    var menuOpen by remember(event.id) { mutableStateOf(false) }
    val timeFormat = LocalTimeFormat
    val locale = LocalCalinoLocale
    val context = LocalContext.current
    val preferences = LocalCalinoPreferences.current
    val metadata = buildString {
        if (event.allDay) {
            append(stringResource(R.string.cal_all_day))
        } else {
            event.start?.let { append(timeFormat.format(it, locale)) }
            event.durationMinutes?.takeIf { preferences.showEndTimes }?.let { duration ->
                if (isNotEmpty()) append(" · ")
                append(formatCalinoDuration(context, duration))
            }
        }
        event.location?.takeIf { preferences.showLocations }?.let { location ->
            if (isNotEmpty()) append(" · ")
            append(location)
        }
    }
    val shape = RoundedCornerShape(if (agendaStyle) 10.dp else 6.dp)
    val categoryAppearance = rememberCategoryAppearance(event.categories)
    val interaction = when {
        onClick != null && onEventAction != null -> Modifier.combinedClickable(
            interactionSource = null,
            indication = null,
            onClick = onClick,
            onLongClick = { menuOpen = true },
        )
        onClick != null -> Modifier.clickable(interactionSource = null, indication = null) { onClick() }
        onEventAction != null -> Modifier.combinedClickable(
            interactionSource = null,
            indication = null,
            onClick = {},
            onLongClick = { menuOpen = true },
        )
        else -> Modifier
    }
    var dragDistance by remember(event.id) { mutableFloatStateOf(0f) }
    val rowInteraction = if (onEventDrop != null) {
        Modifier.calinoLongPressDrag(
            onClick = onClick,
            onLongPress = onEventAction?.let { { menuOpen = true } },
            onDragArmed = { dragDistance = 0f },
            onDragStart = { menuOpen = false },
            onDrag = { amount -> dragDistance += amount.y },
            onDragEnd = { _ -> onEventDrop(event, dragDistance); dragDistance = 0f },
            onDragCancel = { dragDistance = 0f },
        )
    } else {
        interaction
    }
    Column {
    Row(
        Modifier.fillMaxWidth().heightIn(min = maxOf(44.dp, minHeight))
            .then(rowInteraction)
            .graphicsLayer { translationY = dragDistance }
            .zIndex(if (abs(dragDistance) > .5f) 1f else 0f)
            .semantics(mergeDescendants = true) { contentDescription = eventDescription(event, timeFormat, locale) }
            .background(categoryAppearance.cardFill(eventTint(Color(event.color), if (agendaStyle) .12f else .10f, CalinoColors.Panel)), shape)
            .categoryTexture(categoryAppearance, shape)
            .categoryEdge(
                categoryAppearance,
                1.dp,
                CalinoColors.forEvent(Color(event.color)).copy(alpha = if (agendaStyle) .16f else .12f),
                shape,
            )
            .padding(horizontal = if (agendaStyle) 10.dp else 4.dp, vertical = if (agendaStyle) 7.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.width(if (agendaStyle) 4.dp else 2.dp)
                .height(if (agendaStyle) 30.dp else 22.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(CalinoColors.forEvent(Color(event.color))),
        )
        if (agendaStyle) {
            Column(Modifier.padding(start = 10.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                CategoryStyledText(
                    event.title,
                    categoryAppearance,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = CalinoColors.Ink,
                )
                Text(metadata, fontSize = 11.sp, lineHeight = 14.sp, color = CalinoColors.Ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        } else {
            CategoryStyledText(
                event.title,
                categoryAppearance,
                Modifier.padding(start = 7.dp),
                fontSize = 9.sp,
                lineHeight = 10.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = CalinoColors.Ink,
                compact = true,
            )
        }
    }
    EventActionMenu(
        event = event,
        expanded = menuOpen,
        onDismiss = { menuOpen = false },
        onAction = { action -> onEventAction?.invoke(action, event) },
    )
    }
}

/**
 * The Home day surface is deliberately agenda-only. The hour timeline remains
 * available to the dedicated Range page, where its pinch, create and drag
 * gestures have an unambiguous owner.
 */
@Composable
private fun DayPagerSurface(
    state: PagerState,
    events: List<CalEvent>,
    eventDateIndex: EventDateIndex,
    tasksByDueDate: Map<LocalDate, List<CalTask>>,
    modifier: Modifier,
    interactionEnabled: Boolean,
    zoomState: androidx.compose.runtime.State<Float>,
    laneOverlap: Dp,
    agendaOwnsInput: Boolean,
    agendaScroll: androidx.compose.foundation.ScrollState,
    onEvent: ((CalEvent) -> Unit)?,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)?,
    onEventDrop: ((CalEvent, LocalDate) -> Unit)?,
    onTaskDone: ((CalTask, Boolean) -> Unit)?,
    onTaskClick: ((CalTask) -> Unit)?,
    onTaskAction: ((TaskMenuAction, CalTask) -> Unit)?,
    onTaskDrop: ((CalTask, LocalDate) -> Unit)?,
    onOpenDay: ((LocalDate) -> Unit)?,
    onCreateEventOnDay: ((LocalDate) -> Unit)?,
) {
    HorizontalPager(
        state = state,
        modifier = modifier.clipToBounds().testTag("day-pager"),
        beyondViewportPageCount = 0,
        userScrollEnabled = interactionEnabled,
        key = { page -> dateForDayPage(page).toEpochDay() },
    ) { page ->
        val pageDay = dateForDayPage(page)
        val dayEvents = remember(eventDateIndex, pageDay) { eventDateIndex.eventsOn(pageDay) }
        val dayTasks = tasksByDueDate[pageDay].orEmpty()
        Box(
            Modifier.fillMaxSize().padding(top = laneOverlap).graphicsLayer {
                alpha = 1f - calendarTransitionFrame(zoomState.value).detailProgress
            }.drawWithContent {
                if (calendarTransitionFrame(zoomState.value).agendaVisible) drawContent()
            },
        ) {
            SelectedDayAgendaPage(
                day = pageDay,
                dayEvents = dayEvents,
                dayTasks = dayTasks,
                scrollState = agendaScroll,
                active = agendaOwnsInput,
                onEvent = if (agendaOwnsInput) onEvent else null,
                onEventAction = if (agendaOwnsInput) onEventAction else null,
                onEventDrop = if (agendaOwnsInput) onEventDrop else null,
                onTaskDone = if (agendaOwnsInput) onTaskDone else null,
                onTaskClick = if (agendaOwnsInput) onTaskClick else null,
                onTaskAction = if (agendaOwnsInput) onTaskAction else null,
                onTaskDrop = if (agendaOwnsInput) onTaskDrop else null,
                onOpenDay = if (agendaOwnsInput) onOpenDay else null,
                onCreateEventOnDay = if (agendaOwnsInput) onCreateEventOnDay else null,
            )
        }
    }
}

@Composable
private fun LegacyDayPagerSurface(
    state: PagerState,
    events: List<CalEvent>,
    eventDateIndex: EventDateIndex,
    tasksByDueDate: Map<LocalDate, List<CalTask>>,
    scrollState: androidx.compose.foundation.ScrollState,
    modifier: Modifier,
    interactionEnabled: Boolean,
    zoomState: androidx.compose.runtime.State<Float>,
    timelineScale: Float,
    laneOverlap: Dp,
    dayRailOwnsInput: Boolean,
    agendaOwnsInput: Boolean,
    onTimelinePinch: (scaleFactor: Float, anchorY: Float, laneHeight: Dp) -> Unit,
    onEvent: ((CalEvent) -> Unit)?,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)?,
    onEventDrop: ((CalEvent, LocalDate) -> Unit)?,
    onEventTimeDrop: ((CalEvent, LocalDateTime) -> Unit)?,
    onCreateEventAt: ((LocalDateTime) -> Unit)?,
    onTaskDone: ((CalTask, Boolean) -> Unit)?,
    onTaskClick: ((CalTask) -> Unit)?,
    onTaskAction: ((TaskMenuAction, CalTask) -> Unit)?,
    onTaskDrop: ((CalTask, LocalDate) -> Unit)?,
    onOpenDay: ((LocalDate) -> Unit)?,
) {
    // Hoisted once: draw scopes cannot read the palette's composition local.
    val colors = CalinoColors
    val dayRailVisibility = Modifier.drawWithContent {
        if (calendarTransitionFrame(zoomState.value).railVisible) drawContent()
    }
    val density = LocalDensity.current
    val timeFormat = LocalTimeFormat
    val locale = LocalCalinoLocale
    val hostPreferences = LocalCalinoPreferences.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val railGestureEnabled = dayRailOwnsInput && (onEventTimeDrop != null || onCreateEventAt != null)
    // Hit testing does not follow the draw condition below: kept composed while
    // it was invisible, the agenda page still sat in front of the rail and
    // swallowed every tap in the lane -- the tasks-due rows above the hours
    // could not be tapped at all, and only the host's own rail gesture ever saw
    // those taps. Mount it when it starts to show. Derived so crossing the
    // threshold recomposes once, not on every frame of the zoom.
    val agendaMounted by remember(zoomState) {
        derivedStateOf { calendarTransitionFrame(zoomState.value).agendaVisible }
    }
    // Every rail card on every composed page, in root coordinates. The host
    // cannot hit-test a gesture it owns without knowing where the pages put
    // their cards, and a page publishes its own far more cheaply than the host
    // could measure them from the outside.
    val cardBounds = remember { mutableStateMapOf<String, TimelineCardBounds>() }
    var dragSession by remember { mutableStateOf<TimelineDragSession?>(null) }
    var pendingDrop by remember { mutableStateOf<PendingTimelineDrop?>(null) }
    // Released as soon as the published events carry the new time, so the
    // optimistic placement is only ever ahead of the data, never instead of it.
    LaunchedEffect(events, pendingDrop) {
        val drop = pendingDrop ?: return@LaunchedEffect
        if (events.firstOrNull { it.id == drop.eventId }?.start == drop.start) pendingDrop = null
    }
    // A write that is rejected or never lands must not pin the card to a time
    // the event does not have. Letting go here snaps it back to the truth.
    LaunchedEffect(pendingDrop) {
        if (pendingDrop == null) return@LaunchedEffect
        delay(PendingDropHoldMillis)
        pendingDrop = null
    }
    var createSession by remember { mutableStateOf<TimelineCreateSession?>(null) }
    var activeLaneHeightPx by remember { mutableFloatStateOf(0f) }
    var hostOrigin by remember { mutableStateOf(Offset.Zero) }
    var hostWidth by remember { mutableIntStateOf(0) }
    var hostHeight by remember { mutableIntStateOf(0) }
    // -1, 0, 1: which edge the lifted card is resting against.
    var flipDirection by remember { mutableIntStateOf(0) }
    var autoScrollDirection by remember { mutableIntStateOf(0) }
    val hourHeightPx = with(density) { (TimelineBaseHourHeightDp * timelineScale).dp.toPx() }

    fun dropTargetFor(session: TimelineDragSession): LocalDateTime? {
        val start = session.card.event.start ?: return null
        val scrollDelta = scrollState.value - session.scrollAtLift
        val minutes = timelineDropMinutes(session.drag.y + scrollDelta, hourHeightPx)
        val moved = start.plusMinutes(minutes.toLong())
        val day = dateForDayPage(state.currentPage)
        return LocalDateTime.of(day, moved.toLocalTime())
    }

    fun createTargetFor(point: Offset, intervalMinutes: Int): TimelineCreateSession? {
        if (point.x < with(density) { 52.dp.toPx() } || hourHeightPx <= 0f) return null
        // The lane above the hours is not the timeline: it carries the week
        // strip's handle band, the tasks-due rows and the all-day chips, each
        // with its own controls. Treating a tap there as a tap on empty rail
        // stole it from them -- a tap on a task's completion circle opened the
        // event composer instead of completing the task.
        if (point.y < activeLaneHeightPx) return null
        val rawMinutes = ((point.y - activeLaneHeightPx + scrollState.value) / hourHeightPx * 60f)
        val minutes = timelineCreateMinute(rawMinutes, intervalMinutes) ?: return null
        return TimelineCreateSession(
            dateTime = LocalDateTime.of(
                dateForDayPage(state.currentPage),
                java.time.LocalTime.MIDNIGHT.plusMinutes(minutes.toLong()),
            ),
            indicatorY = activeLaneHeightPx - scrollState.value + hourHeightPx * minutes / 60f,
        )
    }

    // A drag parked at either edge turns the days over, one at a time, for as
    // long as it stays there. The pause between them is deliberate: days that
    // flew past faster than the label could be read were impossible to aim.
    LaunchedEffect(flipDirection, railGestureEnabled) {
        if (flipDirection == 0 || !railGestureEnabled) return@LaunchedEffect
        while (true) {
            delay(TimelineDayFlipDelayMs)
            val target = state.currentPage + flipDirection
            if (target < 0 || target >= state.pageCount) break
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            state.animateScrollToPage(target)
        }
    }

    LaunchedEffect(autoScrollDirection, railGestureEnabled) {
        if (autoScrollDirection == 0 || !railGestureEnabled) return@LaunchedEffect
        val step = with(density) { TimelineAutoScrollStep.toPx() }
        while (true) {
            val consumed = scrollState.scrollBy(autoScrollDirection * step)
            if (consumed == 0f) break
            delay(TimelineAutoScrollFrameMillis)
        }
    }

    Box(
        modifier
            .onGloballyPositioned { coords ->
                hostOrigin = coords.positionInRoot()
                hostWidth = coords.size.width
                hostHeight = coords.size.height
            }
            .timelineLiftDrag(
                enabled = railGestureEnabled,
                hitTest = { point ->
                    // The recognizer reports points local to this host; the
                    // pages publish their cards in root coordinates.
                    val root = point + hostOrigin
                    val day = dateForDayPage(state.currentPage)
                    cardBounds.values.firstOrNull { it.day == day && it.rootRect.contains(root) }
                },
                onLift = { card, pointer ->
                    dragSession = TimelineDragSession(
                        card = card,
                        pointer = pointer,
                        scrollAtLift = scrollState.value,
                    )
                },
                onDrag = { delta, pointer ->
                    val previous = dragSession ?: return@timelineLiftDrag
                    val moved = previous.copy(
                        drag = previous.drag + delta,
                        pointer = pointer,
                    )
                    if (hourHeightPx > 0f &&
                        timelineDropMinutes(moved.drag.y, hourHeightPx) !=
                        timelineDropMinutes(previous.drag.y, hourHeightPx)
                    ) {
                        // The drop time moves in fifteen-minute steps, so the
                        // drag has detents. Ticking on each one crossed lets
                        // the time be felt without reading the label.
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    dragSession = moved
                    val edge = with(density) { TimelineDayFlipEdge.toPx() }
                    val localX = pointer.x
                    flipDirection = when {
                        hostWidth <= 0 -> 0
                        localX < edge -> -1
                        localX > hostWidth - edge -> 1
                        else -> 0
                    }
                    autoScrollDirection = edgeScrollDirection(
                        pointer = pointer.y,
                        extent = hostHeight,
                        edge = with(density) { TimelineAutoScrollEdge.toPx() },
                    )
                },
                onRelease = {
                    val session = dragSession
                    flipDirection = 0
                    autoScrollDirection = 0
                    dragSession = null
                    if (session != null) {
                        val target = dropTargetFor(session)
                        val start = session.card.event.start
                        if (target != null && start != null && target != start) {
                            pendingDrop = PendingTimelineDrop(session.card.event.id, target)
                            onEventTimeDrop?.invoke(session.card.event, target)
                        }
                    }
                },
                onCancel = {
                    flipDirection = 0
                    autoScrollDirection = 0
                    dragSession = null
                },
                emptyTarget = ::createTargetFor,
                onEmptyPreview = { target ->
                    if (createSession != null && createSession?.dateTime != target.dateTime) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    createSession = target
                },
                onEmptyCommit = { target ->
                    createSession = null
                    onCreateEventAt?.invoke(target.dateTime)
                },
                onEmptyCancel = { createSession = null },
            ),
    ) {
    HorizontalPager(
        state = state,
        modifier = Modifier.fillMaxSize().clipToBounds().testTag("day-pager"),
            // The pager itself keeps the adjacent page that is entering the
            // viewport. Extra eagerly composed month grids are expensive while
            // zoom continuously changes every cell's measured height.
            beyondViewportPageCount = 0,
        userScrollEnabled = interactionEnabled,
        key = { page -> dateForDayPage(page).toEpochDay() },
    ) { page ->
        val pageDay = dateForDayPage(page)
        val placedEvents = remember(events, pendingDrop) { withPendingDrop(events, pendingDrop) }
        val placedEventIndex = remember(placedEvents, eventDateIndex) {
            if (placedEvents === events) eventDateIndex else EventDateIndex.build(placedEvents)
        }
        val dayEvents = remember(placedEventIndex, pageDay) { placedEventIndex.eventsOn(pageDay) }
        val dayTasks = tasksByDueDate[pageDay].orEmpty()
        Box(Modifier.fillMaxSize()) {
            // Keep the rail mounted until the agenda has covered it. The
            // incoming surface uses an opaque clipped reveal instead of a
            // full-screen alpha crossfade: both endpoint trees remain stable,
            // but their text and event cards never render as a ghosted double.
            Box(Modifier.fillMaxSize().then(dayRailVisibility)) {
                DayRailPage(
                    day = pageDay,
                    dayEvents = dayEvents,
                    scrollState = scrollState,
                    dayTasks = dayTasks,
                    laneOverlap = laneOverlap,
                    timelineScale = timelineScale,
                    onTimelinePinch = onTimelinePinch,
                    laneBlend = { (1f - zoomState.value / MonthEndpointBlendEnd).coerceIn(0f, 1f) },
                    active = dayRailOwnsInput,
                    scrollEnabled = dayRailOwnsInput,
                    onEvent = if (dayRailOwnsInput) onEvent else null,
                    onEventAction = if (dayRailOwnsInput) onEventAction else null,
                    onEventDrop = if (dayRailOwnsInput) onEventDrop else null,
                    draggingCardKey = dragSession?.card?.key,
                    onCardBounds = if (railGestureEnabled) {
                        { bounds -> cardBounds[bounds.key] = bounds }
                    } else {
                        null
                    },
                    onCardGone = if (railGestureEnabled) {
                        { key -> cardBounds.remove(key) }
                    } else {
                        null
                    },
                    onTaskDone = if (dayRailOwnsInput) onTaskDone else null,
                    onTaskClick = if (dayRailOwnsInput) onTaskClick else null,
                    onTaskAction = if (dayRailOwnsInput) onTaskAction else null,
                    onTaskDrop = if (dayRailOwnsInput) onTaskDrop else null,
                    onLaneHeight = { activeLaneHeightPx = it },
                )
            }
            Box(
                Modifier.fillMaxSize().padding(top = laneOverlap).drawWithContent {
                    val transition = calendarTransitionFrame(zoomState.value)
                    if (transition.agendaVisible) {
                        val reveal = transition.unfoldProgress
                        clipRect(bottom = size.height * reveal) {
                            // Cover the rail before drawing the incoming
                            // agenda so the transition has one readable
                            // surface at every frame.
                            drawRect(colors.Canvas)
                            this@drawWithContent.drawContent()
                        }
                    }
                },
            ) {
                if (agendaMounted) SelectedDayAgendaPage(
                    day = pageDay,
                    dayEvents = dayEvents,
                    dayTasks = dayTasks,
                    active = agendaOwnsInput,
                    onEvent = if (agendaOwnsInput) onEvent else null,
                    onEventAction = if (agendaOwnsInput) onEventAction else null,
                    onEventDrop = if (agendaOwnsInput) onEventDrop else null,
                    onTaskDone = if (agendaOwnsInput) onTaskDone else null,
                    onTaskClick = if (agendaOwnsInput) onTaskClick else null,
                    onTaskAction = if (agendaOwnsInput) onTaskAction else null,
                    onTaskDrop = if (agendaOwnsInput) onTaskDrop else null,
                    onOpenDay = if (agendaOwnsInput) onOpenDay else null,
                )
            }
        }
    }

        // The lifted card and its drop line are siblings of the pager, not
        // children of a page: drawn here they stay under the finger while the
        // days turn over beneath them, and they outlive the page that was
        // disposed on the way out.
        dragSession?.let { session ->
            val start = session.card.event.start
            val snappedMinutes = timelineDropMinutes(session.drag.y, hourHeightPx)
            val targetMinutes = timelineDropMinutes(
                session.drag.y + scrollState.value - session.scrollAtLift,
                hourHeightPx,
            )
            val cardRect = session.card.rootRect.translate(Offset(0f, session.drag.y))
            val cardLeft = with(density) { (cardRect.left - hostOrigin.x).toDp() }
            val cardTop = with(density) { (session.card.rootRect.top - hostOrigin.y).toDp() }
            val cardWidth = with(density) { cardRect.width.toDp() }
            val cardHeight = with(density) { cardRect.height.toDp() }
            if (start != null) {
                val targetTime = start.plusMinutes(targetMinutes.toLong())
                val snappedOffset = (TimelineBaseHourHeightDp * timelineScale * snappedMinutes / 60f).dp
                TimelineDropIndicator(
                    modifier = Modifier
                        .offset(y = cardTop + snappedOffset - 31.dp)
                        .fillMaxWidth()
                        .height(51.dp)
                        .zIndex(21f),
                    time = timeFormat.format(targetTime, locale),
                    railStart = 52.dp,
                    colors = colors,
                )
            }
            TimelineEventCard(
                modifier = Modifier
                    .offset(x = cardLeft, y = cardTop)
                    .width(cardWidth)
                    .height(cardHeight)
                    .graphicsLayer { translationY = session.drag.y }
                    .zIndex(20f),
                event = session.card.event,
                showMetadata = session.card.showMetadata,
                timeFormat = timeFormat,
                preferences = hostPreferences,
                colors = colors,
                lifted = true,
            )
        }
        createSession?.let { session ->
            TimelineDropIndicator(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            0,
                            session.indicatorY.roundToInt() - with(density) { 41.dp.roundToPx() },
                        )
                    }
                    .fillMaxWidth()
                    .height(51.dp)
                    .zIndex(21f),
                time = timeFormat.format(session.dateTime.toLocalTime(), locale),
                railStart = 52.dp,
                colors = colors,
            )
        }
    }
}

@Composable
private fun SelectedDayAgendaPage(
    day: LocalDate,
    dayEvents: List<CalEvent>,
    dayTasks: List<CalTask>,
    modifier: Modifier = Modifier.fillMaxSize(),
    scrollState: androidx.compose.foundation.ScrollState? = null,
    active: Boolean,
    onEvent: ((CalEvent) -> Unit)?,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)?,
    onEventDrop: ((CalEvent, LocalDate) -> Unit)?,
    onTaskDone: ((CalTask, Boolean) -> Unit)?,
    onTaskClick: ((CalTask) -> Unit)?,
    onTaskAction: ((TaskMenuAction, CalTask) -> Unit)?,
    onTaskDrop: ((CalTask, LocalDate) -> Unit)?,
    onOpenDay: ((LocalDate) -> Unit)?,
    onCreateEventOnDay: ((LocalDate) -> Unit)? = null,
 ) {
    val haptics = LocalHapticFeedback.current
    val currentCreate by rememberUpdatedState(onCreateEventOnDay)
    val fullDateFormatter = localizedDateFormatter("EEEE, MMMM d")
    val agendaDateFormatter = localizedDateFormatter("EEE, MMM d")
    val agendaDescription = stringResource(R.string.cal_agenda_for_date, day.format(fullDateFormatter))
    val interactionModifier = if (active) {
        modifier.semantics { contentDescription = agendaDescription }
    } else {
        modifier.clearAndSetSemantics { }
    }
    // A full day overflowed this column and the hidden chips were
    // unreachable: every vertical drag here was claimed by the calendar zoom.
    // The list scrolls first now; the zoom takes the drag back at the edges.
    val agendaScroll = scrollState ?: rememberScrollState()
    // No overscroll: its stretch consumes the leftover drag at the edges, and
    // that swallowed the very travel the calendar zoom takes over on. The
    // handover is the edge feedback here.
    CompositionLocalProvider(LocalOverscrollFactory provides null) {
    Column(
        interactionModifier
            // Holding empty space starts an event on this day. It sits outside
            // the scroll so the list's own drag cancels the hold, and chips,
            // task rows and buttons consume their presses first, so only a
            // press on nothing gets here. The delay is the system long-press
            // timeout, the same one the cards use.
            .pointerInput(day, onCreateEventOnDay != null) {
                if (currentCreate == null) return@pointerInput
                detectTapGestures(onLongPress = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    currentCreate?.invoke(day)
                })
            }
            .verticalScroll(agendaScroll, enabled = active)
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                day.format(agendaDateFormatter),
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = CalinoColors.Ink2,
                modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(R.string.cal_open_day),
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = CalinoColors.Accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .heightIn(min = 36.dp)
                    .clickable(enabled = onOpenDay != null) { onOpenDay?.invoke(day) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        DayTasksSection(
            day = day,
            dayTasks = dayTasks,
            onTaskDone = onTaskDone,
            onTaskClick = onTaskClick,
            onTaskAction = onTaskAction,
            onTaskDrop = onTaskDrop,
            enabled = active,
        )
        val orderedEvents = remember(dayEvents) { sortAgendaEvents(dayEvents) }
        if (orderedEvents.isEmpty()) {
            Text(stringResource(R.string.cal_nothing_scheduled), fontSize = 13.sp, color = CalinoColors.Ink3, modifier = Modifier.padding(vertical = 8.dp))
        } else {
            Column(
                Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                orderedEvents.forEach { event ->
                    EventChip(
                        event,
                        minHeight = 44.dp,
                        onClick = onEvent?.let { callback -> { callback(event) } },
                        agendaStyle = true,
                        onEventAction = onEventAction,
                    )
                }
            }
        }
        // The root add pill floats over the last chip; same clearance the day
        // rail leaves at the end of its own scroll.
        Spacer(Modifier.height(CalinoSpacing.PillClearance))
    }
    }
}

/** Lanes shown at rest before the day rail's all-day band overflow row takes over. */
private const val DayRailBandLaneLimit = 2

@Composable
private fun DayRailPage(
    day: LocalDate,
    dayEvents: List<CalEvent>,
    dayTasks: List<CalTask>,
    scrollState: androidx.compose.foundation.ScrollState,
    active: Boolean,
    scrollEnabled: Boolean,
    laneOverlap: Dp,
    timelineScale: Float,
    onTimelinePinch: (scaleFactor: Float, anchorY: Float, laneHeight: Dp) -> Unit,
    laneBlend: () -> Float,
    onEvent: ((CalEvent) -> Unit)?,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)?,
    onEventDrop: ((CalEvent, LocalDate) -> Unit)?,
    draggingCardKey: String?,
    onCardBounds: ((TimelineCardBounds) -> Unit)?,
    onCardGone: ((String) -> Unit)?,
    onTaskDone: ((CalTask, Boolean) -> Unit)?,
    onTaskClick: ((CalTask) -> Unit)?,
    onTaskAction: ((TaskMenuAction, CalTask) -> Unit)?,
    onTaskDrop: ((CalTask, LocalDate) -> Unit)?,
    onLaneHeight: (Float) -> Unit,
) {
    val timelineDescription = stringResource(R.string.cal_timeline_pinch)
    val interactionModifier = if (active) {
        Modifier.semantics { contentDescription = timelineDescription }
    } else {
        Modifier.clearAndSetSemantics { }
    }
    val density = LocalDensity.current
    // The all-day strip still never scrolls, but it is now an overlay rather
    // than a row above the rail: the rail has to start at the very top of the
    // lane for hours to pass under it and under the compact strip.
    // Tasks are not passed to the packer here: the day rail keeps
    // `DayTasksSection` for tasks, which renders a real sub-task tree that
    // cannot survive being collapsed into a band chip. The band on this
    // surface handles all-day events only.
    val daySpans = remember(dayEvents, day) { resolveAllDaySpans(listOf(day)) { dayEvents } }
    var bandExpanded by rememberSaveable(day) { mutableStateOf(false) }
    val bandLayout = remember(daySpans, day, bandExpanded) {
        layoutAllDayBand(listOf(day), daySpans, emptyList(), if (bandExpanded) Int.MAX_VALUE else DayRailBandLaneLimit)
    }
    val hasHeader = dayTasks.isNotEmpty() || bandLayout.placements.isNotEmpty() || bandLayout.overflow.isNotEmpty()
    var measuredHeader by remember { mutableStateOf(0.dp) }
    // A day with nothing above the hours gives the space straight back.
    val headerHeight = if (hasHeader) measuredHeader else 0.dp
    val laneHeight = laneOverlap + headerHeight
    SideEffect { onLaneHeight(with(density) { laneHeight.toPx() }) }
    val railLayer = rememberGraphicsLayer()
    val currentOnTimelinePinch = rememberUpdatedState(onTimelinePinch)
    val timelinePinchGesture = if (scrollEnabled) {
        Modifier.pointerInput(scrollEnabled) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                var pinching = false
                var previousSpan = 0f
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val pressed = event.changes.filter { it.pressed }
                    if (pressed.isEmpty()) break
                    if (pressed.size < 2) continue

                    val first = pressed[0].position
                    val second = pressed[1].position
                    val span = (first - second).getDistance()
                    val anchorY = (first.y + second.y) / 2f
                    if (!pinching) {
                        pinching = true
                        previousSpan = span
                        continue
                    }
                    if (span > 0f && previousSpan > 0f) {
                        val factor = (span / previousSpan).coerceIn(.85f, 1.18f)
                        if (abs(factor - 1f) > .001f) {
                            // Once two fingers are changing the scale, keep
                            // the vertical rail from interpreting the same
                            // stream as a one-finger scroll.
                            pressed.forEach { it.consume() }
                            currentOnTimelinePinch.value(factor, anchorY, laneHeight)
                        }
                        previousSpan = span
                    }
                }
            }
        }
    } else {
        Modifier
    }

    Box(interactionModifier.fillMaxSize().then(timelinePinchGesture)) {
        Column(
            Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    // Recorded so the lane above can draw a blurred copy of
                    // exactly what is passing under it.
                    railLayer.record { this@drawWithContent.drawContent() }
                    drawLayer(railLayer)
                    // The lane owns its own band: the rail stops drawing there
                    // so what shows through the glass is only the blurred
                    // copy. Drawn twice -- once crisp, once blurred -- it read
                    // as smudged text instead of as something underneath.
                    val fadeIn = CompactLaneSoftEdge.toPx()
                    val laneBottom = laneHeight.toPx().coerceIn(0f, size.height)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0f to Color.Transparent,
                                (laneBottom / size.height).coerceIn(0f, 1f) to Color.Transparent,
                                ((laneBottom + fadeIn) / size.height).coerceIn(0f, 1f) to Color.Black,
                            ),
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                }
                .verticalScroll(scrollState, enabled = scrollEnabled),
        ) {
            // At rest the hours sit where they always did; this is the space
            // the lane and the all-day strip occupy above them.
            Spacer(Modifier.height(laneOverlap + headerHeight))
            HourRailContent(
                day = day,
                dayEvents = dayEvents,
                onEvent = onEvent,
                onEventAction = onEventAction,
                onEventDrop = onEventDrop,
                timelineScale = timelineScale,
                draggingCardKey = draggingCardKey,
                onCardBounds = onCardBounds,
                onCardGone = onCardGone,
                growFromEvents = false,
            )
            // The add pill floats over this rail; keep the last hours
            // scrollable clear of it.
            Spacer(Modifier.height(CalinoSpacing.PillClearance))
        }

        CompactLaneScrim(
            source = railLayer,
            blend = laneBlend,
            modifier = Modifier
                .fillMaxWidth()
                .height(laneHeight + CompactLaneSoftEdge)
                .align(Alignment.TopCenter),
        )

        if (hasHeader) {
            Column(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .offset(y = laneOverlap)
                    .onSizeChanged { size ->
                        measuredHeader = with(density) { size.height.toDp() }
                    }
                    .padding(start = CalinoSpacing.RailGutter, end = CalinoSpacing.LaneEdge, top = 5.dp, bottom = 5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DayTasksSection(
                    day = day,
                    dayTasks = dayTasks,
                    onTaskDone = onTaskDone,
                    onTaskClick = onTaskClick,
                    onTaskAction = onTaskAction,
                    onTaskDrop = onTaskDrop,
                )
                // No silent cap here any more: past the lane limit, the band's
                // own overflow row is the affordance to see the rest.
                AllDayBand(
                    days = listOf(day),
                    layout = bandLayout,
                    density = AllDayBandDensity.Wide,
                    gutterWidth = 0.dp,
                    columnGap = 0.dp,
                    expanded = bandExpanded,
                    onExpandedChange = { bandExpanded = it },
                    onEventClick = { _, event -> onEvent?.invoke(event) },
                    onEventAction = { action, event -> onEventAction?.invoke(action, event) },
                    onTaskClick = {},
                    onTaskAction = { _, _ -> },
                    onTaskDone = { _, _ -> },
                )
            }
        }
    }
}

/**
 * The frosted lane the compact strip, the zoom handle, and the all-day strip
 * sit on. It is deliberately not a bar: it is mildly transparent over a blurred
 * copy of the rail, and its lower edge dissolves rather than ending on a line,
 * so hours read as passing underneath.
 *
 * [blend] is 1 at the compact endpoint and 0 once the month grid owns the
 * space, where the lane turns fully opaque again so the rail behind it cannot
 * bleed through the grid.
 */
@Composable
internal fun CompactLaneScrim(
    source: GraphicsLayer,
    blend: () -> Float,
    modifier: Modifier = Modifier,
    dissolveEdge: Boolean = true,
) {
    // Hoisted once: draw scopes cannot read the palette's composition local.
    val colors = CalinoColors
    val blurred = rememberGraphicsLayer()
    // RenderEffect is Android 12+. Below it, the tint and the dissolving edge
    // carry the effect on their own.
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Box(
        modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawBehind {
                val laneBlend = blend().coerceIn(0f, 1f)
                if (canBlur && laneBlend > 0f) {
                    // The rail has erased itself here, so this copy is the
                    // only thing showing through the glass.
                    blurred.renderEffect = BlurEffect(26f, 26f, TileMode.Clamp)
                    blurred.record { drawLayer(source) }
                    drawLayer(blurred)
                    // The tint mutes it to a suggestion of what is underneath
                    // and keeps the strip on top legible. It goes fully opaque
                    // as the month grid takes the lane.
                    drawRect(colors.Canvas.copy(alpha = lerp(1f, .74f, laneBlend)))
                } else {
                    drawRect(colors.Canvas)
                }
                if (dissolveEdge) {
                    val softEdge = CompactLaneSoftEdge.toPx().coerceAtMost(size.height)
                    val fadeStart = ((size.height - softEdge) / size.height).coerceIn(0f, 1f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Black,
                            fadeStart to Color.Black,
                            1f to Color.Transparent,
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                }
            },
    )
}

/** The hour height below which the secondary zone's labels are left out. */
private val SecondaryHourMinHeight = 30.dp

@Composable
internal fun HourRailContent(
    day: LocalDate,
    dayEvents: List<CalEvent>,
    onEvent: ((CalEvent) -> Unit)?,
    onEventAction: ((EventMenuAction, CalEvent) -> Unit)?,
    onEventDrop: ((CalEvent, LocalDate) -> Unit)?,
    timelineScale: Float,
    draggingCardKey: String?,
    menuDismissalGeneration: Int = 0,
    onCardBounds: ((TimelineCardBounds) -> Unit)?,
    onCardGone: ((String) -> Unit)?,
    showHourLabels: Boolean = true,
    onEventDragEnd: ((CalEvent, Offset) -> DirectTimelineDrop?)? = null,
    compactRangeCards: Boolean = false,
    // Off in the single-day rail, whose full-width cards read like list rows.
    growFromEvents: Boolean = true,
) {
    // Hoisted once: draw scopes cannot read the palette's composition local.
    val colors = CalinoColors
    val timeFormat = LocalTimeFormat
    val locale = LocalCalinoLocale
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val slots = remember(dayEvents, day) { layoutDayRail(dayEvents, day) }
    val hourHeight = (TimelineBaseHourHeightDp * timelineScale).dp
    val railStart = if (showHourLabels) 52.dp else 0.dp
    Box(Modifier.fillMaxWidth().height((hourHeight.value * 24f).dp)) {
        Canvas(Modifier.fillMaxSize()) {
            repeat(24) { hour ->
                val y = hour * hourHeight.toPx()
                drawLine(colors.Ink.copy(.08f), androidx.compose.ui.geometry.Offset(railStart.toPx(), y), androidx.compose.ui.geometry.Offset(size.width, y), 1f)
            }
        }
        if (showHourLabels) {
            val secondary = LocalCalinoPreferences.current.secondaryZoneId
                ?.let { runCatching { java.time.ZoneId.of(it) }.getOrNull() }
                // Two labels need room; at the tightest zoom only the device's fits.
                ?.takeIf { hourHeight >= SecondaryHourMinHeight }
            val device = remember { java.time.ZoneId.systemDefault() }
            (0..23).forEach { hour ->
                Text(
                    timeFormat.formatHour(hour, locale),
                    Modifier.offset(x = 8.dp, y = (hour * hourHeight.value - 7f).dp),
                    fontSize = 10.sp,
                    color = colors.Ink3,
                )
                if (secondary != null) {
                    Text(
                        calino.malinov.ski.util.CalinoZones.secondaryHour(day, hour, device, secondary, timeFormat, locale),
                        Modifier.offset(x = 8.dp, y = (hour * hourHeight.value + 5f).dp),
                        fontSize = 9.sp,
                        color = colors.Ink3,
                    )
                }
            }
        }
        // Overlapping events share the rail's width instead of being stacked
        // on top of each other, where the later one hid the earlier one.
        val railPreferences = LocalCalinoPreferences.current
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val railEndInset = if (compactRangeCards) 1.dp else 20.dp
            val railWidth = (maxWidth - railStart - railEndInset).coerceAtLeast(0.dp)
            val laneGap = 3.dp
            // Seven-day columns are too narrow to split into conventional
            // side-by-side lanes. Cascade collisions instead: the earliest
            // (and, for equal starts, longest) event stays left and beneath,
            // while later/shorter events reveal themselves slightly to the
            // right without surrendering most of their title width.
            slots.forEach { slot ->
                val event = slot.event
                val displayEvent = eventOnDayRail(event, day)!!
                val compactCascade = if (slot.columns > 1) {
                    minOf(8.dp, (railWidth - 24.dp).coerceAtLeast(0.dp) / (slot.columns - 1))
                } else {
                    0.dp
                }
                val laneWidth = if (compactRangeCards) {
                    (railWidth - compactCascade * slot.column).coerceAtLeast(24.dp)
                } else {
                    ((railWidth - laneGap * (slot.columns - 1)) / slot.columns).coerceAtLeast(0.dp)
                }
                val top = (hourHeight.value * (slot.startMinute / 60f)).dp
                val height = (hourHeight.value * ((slot.endMinute - slot.startMinute) / 60f) - 4f)
                    .coerceAtLeast(24f).dp
                // Only a block with room for a second line gets one; a
                // half-width 30-minute event would otherwise clip its title.
                // Seven-day columns never reach the wide threshold, so they
                // qualify on their own, smaller, budget and the card decides
                // how many of those lines it can actually afford.
                val showMetadata = if (compactRangeCards) {
                    compactChipDetail(height, laneWidth, hasLocation = false) != CompactChipDetail.TitleOnly
                } else {
                    height >= 42.dp && laneWidth >= 110.dp
                }
                val cardX = if (compactRangeCards) {
                    railStart + compactCascade * slot.column
                } else {
                    railStart + (laneWidth + laneGap) * slot.column
                }
                var menuOpen by remember(event.id) { mutableStateOf(false) }
                var directDragActive by remember(event.id) { mutableStateOf(false) }
                var directDragSettlingBack by remember(event.id) { mutableStateOf(false) }
                var directDragOffset by remember(event.id) { mutableStateOf(Offset.Zero) }
                var pendingDirectDrop by remember(event.id) { mutableStateOf<DirectTimelineDrop?>(null) }
                var lastDragMinute by remember(event.id) { mutableIntStateOf(0) }
                LaunchedEffect(event.start, pendingDirectDrop) {
                    val pending = pendingDirectDrop ?: return@LaunchedEffect
                    if (event.start == pending.targetStart) {
                        pendingDirectDrop = null
                        directDragOffset = Offset.Zero
                    }
                }
                LaunchedEffect(pendingDirectDrop) {
                    if (pendingDirectDrop == null) return@LaunchedEffect
                    delay(PendingDropHoldMillis)
                    pendingDirectDrop = null
                    directDragSettlingBack = true
                    directDragOffset = Offset.Zero
                }
                val settlingDragX by animateFloatAsState(
                    targetValue = directDragOffset.x,
                    animationSpec = spring(dampingRatio = .78f, stiffness = 520f),
                    label = "range card drag x",
                )
                val settlingDragY by animateFloatAsState(
                    targetValue = directDragOffset.y,
                    animationSpec = spring(dampingRatio = .78f, stiffness = 520f),
                    label = "range card drag y",
                )
                val cardKey = remember(day, event.id) { timelineCardKey(day, event.id) }
                LaunchedEffect(menuDismissalGeneration) {
                    if (menuDismissalGeneration > 0) menuOpen = false
                }
                val eventInteraction = when {
                    onEvent != null && onEventAction != null -> Modifier.combinedClickable(
                        interactionSource = null,
                        indication = null,
                        onClick = { onEvent(event) },
                        onLongClick = { menuOpen = true },
                    )
                    onEvent != null -> Modifier.clickable(interactionSource = null, indication = null) { onEvent(event) }
                    onEventAction != null -> Modifier.combinedClickable(
                        interactionSource = null,
                        indication = null,
                        onClick = {},
                        onLongClick = { menuOpen = true },
                    )
                    else -> Modifier
                }
                val directDragInteraction = if (onEventDragEnd != null) {
                    Modifier.calinoLongPressDrag(
                        onClick = onEvent?.let { callback -> { callback(event) } },
                        onLongPress = onEventAction?.let { { menuOpen = true } },
                        onDragArmed = {
                            directDragSettlingBack = false
                            directDragActive = true
                            lastDragMinute = 0
                        },
                        onDragStart = {
                            menuOpen = false
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onDrag = { delta ->
                            directDragOffset += delta
                            val minute = timelineDropMinutes(
                                directDragOffset.y,
                                with(density) { hourHeight.toPx() },
                            )
                            if (minute != lastDragMinute) {
                                lastDragMinute = minute
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = { offset ->
                            val drop = onEventDragEnd(event, offset)
                            directDragActive = false
                            if (drop != null) {
                                pendingDirectDrop = drop
                                directDragSettlingBack = false
                                directDragOffset = drop.offset
                            } else {
                                directDragSettlingBack = true
                                directDragOffset = Offset.Zero
                            }
                        },
                        onDragCancel = {
                            directDragActive = false
                            directDragSettlingBack = true
                            directDragOffset = Offset.Zero
                        },
                    )
                } else eventInteraction
                // The lift belongs to the pager host, not to this card: a
                // drag that can walk into another day has to outlive the page,
                // and the pager disposes a page as soon as it leaves the
                // viewport. The card only publishes where it sits and drops
                // its paint once the host has picked it up.
                if (onCardBounds != null) {
                    DisposableEffect(cardKey) {
                        onDispose { onCardGone?.invoke(cardKey) }
                    }
                }
                // Travel time sits on the rail as a faint band ending where
                // the event starts, as Calino Web draws it. It steps aside
                // while its card is carried, since the band belongs to the
                // committed start, not the one under the finger.
                val travelMinutes = event.travelTimeMinutes?.takeIf { it > 0 && !event.allDay }
                if (travelMinutes != null) {
                    val travelTop = (hourHeight.value * ((slot.startMinute - travelMinutes) / 60f))
                        .coerceAtLeast(0f).dp
                    val travelHeight = top - travelTop
                    val travelAlpha by animateFloatAsState(
                        targetValue = if (
                            directDragActive || pendingDirectDrop != null || draggingCardKey == cardKey
                        ) 0f else 1f,
                        animationSpec = tween(CalinoMotion.FadeThroughMillis),
                        label = "travel band alpha",
                    )
                    if (travelHeight > 0.dp) {
                        // Runs on under the card's rounded top so the band
                        // reads as tucked beneath the event, not butted to it.
                        val tuck = if (compactRangeCards) 6.dp else 11.dp
                        TravelTimeBand(
                            modifier = Modifier.offset(x = cardX, y = travelTop)
                                .width(laneWidth)
                                .height(travelHeight + tuck)
                                .zIndex(if (compactRangeCards) slot.column.toFloat() else 0f)
                                .graphicsLayer { alpha = travelAlpha }
                                .then(
                                    if (onEvent != null) Modifier.clickable(
                                        interactionSource = null,
                                        indication = null,
                                    ) { onEvent(event) } else Modifier,
                                )
                                .clearAndSetSemantics { },
                            minutes = travelMinutes,
                            color = Color(event.color),
                            colors = colors,
                            compact = compactRangeCards,
                        )
                    }
                }
                TimelineEventCard(
                    modifier = Modifier.offset(x = cardX, y = top)
                        .width(laneWidth)
                        .height(height)
                        .graphicsLayer {
                            translationX = when {
                                directDragActive -> directDragOffset.x
                                pendingDirectDrop != null -> pendingDirectDrop?.offset?.x ?: 0f
                                directDragSettlingBack -> settlingDragX
                                else -> 0f
                            }
                            translationY = when {
                                directDragActive -> directDragOffset.y
                                pendingDirectDrop != null -> pendingDirectDrop?.offset?.y ?: 0f
                                directDragSettlingBack -> settlingDragY
                                else -> 0f
                            }
                        }
                        .zIndex(if (directDragActive || pendingDirectDrop != null) 50f else if (compactRangeCards) slot.column.toFloat() else 0f)
                        .onGloballyPositioned { coords ->
                            onCardBounds?.invoke(
                                TimelineCardBounds(
                                    key = cardKey,
                                    event = event,
                                    day = day,
                                    rootRect = Rect(
                                        coords.positionInRoot(),
                                        Size(coords.size.width.toFloat(), coords.size.height.toFloat()),
                                    ),
                                    showMetadata = showMetadata,
                                ),
                            )
                        }
                        .alpha(if (draggingCardKey == cardKey) 0f else 1f)
                        .calinoSurfaceOrigin(event.id, if (laneWidth < 72.dp) 6.dp else 11.dp, growFromEvents)
                        .then(directDragInteraction)
                        .semantics(mergeDescendants = true) {
                            contentDescription = eventDescription(displayEvent, timeFormat, locale)
                            if (onEvent != null) {
                                onClick {
                                    onEvent(event)
                                    true
                                }
                            }
                        },
                    event = displayEvent,
                    showMetadata = showMetadata,
                    timeFormat = timeFormat,
                    preferences = railPreferences,
                    colors = colors,
                    lifted = directDragActive,
                    hideAccentRail = compactRangeCards,
                ) {
                    EventActionMenu(
                        event = event,
                        expanded = menuOpen,
                        onDismiss = { menuOpen = false },
                        onAction = { action -> onEventAction?.invoke(action, event) },
                    )
                }
                if (directDragActive && event.start != null) {
                    val snappedMinutes = timelineDropMinutes(
                        directDragOffset.y,
                        with(density) { hourHeight.toPx() },
                    )
                    val snappedOffset = (hourHeight.value * snappedMinutes / 60f).dp
                    TimelineDropIndicator(
                        modifier = Modifier
                            .offset(y = top + snappedOffset - 31.dp)
                            .fillMaxWidth()
                            .height(51.dp)
                            .graphicsLayer { translationX = directDragOffset.x }
                            .zIndex(49f),
                        time = timeFormat.format(event.start.plusMinutes(snappedMinutes.toLong()), locale),
                        railStart = 0.dp,
                        colors = colors,
                        compact = true,
                    )
                }
            }


        }
        // The current-time marker, on today's rail only; TimelineNowMarker owns
        // the drawing so Range's multi-day rails show the same line.
        TimelineNowMarker(
            day = day,
            hourHeight = hourHeight.value.dp,
            railStart = railStart,
        )
    }
}

internal data class DirectTimelineDrop(
    val offset: Offset,
    val targetStart: LocalDateTime,
)

/** Identifies one event card on one day's rail. */
private fun timelineCardKey(day: LocalDate, eventId: String) = "${day.toEpochDay()}:$eventId"

/** Where a rail card sits on screen, published by the page for the host. */
internal data class TimelineCardBounds(
    val key: String,
    val event: CalEvent,
    val day: LocalDate,
    val rootRect: Rect,
    val showMetadata: Boolean,
)

/** A lift in flight, owned by the pager host so it can outlive its page. */
/**
 * Where a just-dropped card should be drawn until the write comes back.
 *
 * Releasing the card ends the drag, but the event behind it still carries its
 * old time for as long as the round trip takes. Without this the card returned
 * to the hour it came from and then jumped to the new one a second later.
 */
internal data class PendingTimelineDrop(
    val eventId: String,
    val start: LocalDateTime,
)

private data class TimelineDragSession(
    val card: TimelineCardBounds,
    val drag: Offset = Offset.Zero,
    val pointer: Offset = Offset.Zero,
    val scrollAtLift: Int = 0,
)

private data class TimelineCreateSession(
    val dateTime: LocalDateTime,
    val indicatorY: Float,
)

/** How close to the viewport edge a held drag starts walking days. */
private val TimelineDayFlipEdge = 52.dp

/** How long the drag rests in the edge zone before each day it turns over. */
private const val TimelineDayFlipDelayMs = 420L

/** Vertical edge lane and cadence for scrolling a lifted event through time. */
private val TimelineAutoScrollEdge = 64.dp
private val TimelineAutoScrollStep = 10.dp
private const val TimelineAutoScrollFrameMillis = 16L

/**
 * The rail's lift gesture, hoisted above the day pager.
 *
 * It reads like [calinoLongPressDrag] and follows the same ownership rule -
 * nothing is consumed until the hold outlasts the activation delay, so an
 * ordinary scroll still belongs to the rail underneath. What it adds is
 * survival: living on the pager host rather than on a card means the page can
 * turn over mid-drag without disposing the node that owns the stream, which is
 * what lets a lifted event walk into another day.
 *
 * [hitTest] answers which card the finger went down on, in root coordinates.
 * A miss stays unclaimed while the finger is moving (so ordinary scrolling
 * still belongs to the rail), but a tap creates at the snapped slot and a
 * stationary hold promotes the miss into the empty-slot selector.
 */
@Composable
private fun Modifier.timelineLiftDrag(
    enabled: Boolean,
    hitTest: (Offset) -> TimelineCardBounds?,
    onLift: (TimelineCardBounds, Offset) -> Unit,
    onDrag: (Offset, Offset) -> Unit,
    onRelease: () -> Unit,
    onCancel: () -> Unit,
    emptyTarget: (Offset, Int) -> TimelineCreateSession?,
    onEmptyPreview: (TimelineCreateSession) -> Unit,
    onEmptyCommit: (TimelineCreateSession) -> Unit,
    onEmptyCancel: () -> Unit,
): Modifier {
    if (!enabled) return this
    val currentHitTest by rememberUpdatedState(hitTest)
    val currentOnLift by rememberUpdatedState(onLift)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnRelease by rememberUpdatedState(onRelease)
    val currentOnCancel by rememberUpdatedState(onCancel)
    val currentEmptyTarget by rememberUpdatedState(emptyTarget)
    val currentOnEmptyPreview by rememberUpdatedState(onEmptyPreview)
    val currentOnEmptyCommit by rememberUpdatedState(onEmptyCommit)
    val currentOnEmptyCancel by rememberUpdatedState(onEmptyCancel)
    val haptics = LocalHapticFeedback.current
    return this.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val pointerId = down.id
            val downRoot = down.position
            val downClock = SystemClock.uptimeMillis()
            val touchSlop = viewConfiguration.touchSlop
            val liftDelay = minOf(viewConfiguration.longPressTimeoutMillis.toLong(), 220L)
            var card: TimelineCardBounds? = null
            var lifted = false
            var selectingEmpty = false
            var finished = false
            try {
                while (!finished) {
                    val remainingToLift = liftDelay - (SystemClock.uptimeMillis() - downClock)
                    val event = if (!lifted && remainingToLift > 0) {
                        withTimeoutOrNull(remainingToLift) {
                            awaitPointerEvent(PointerEventPass.Initial)
                        }
                    } else {
                        awaitPointerEvent(PointerEventPass.Initial)
                    }
                    if (event == null) {
                        // The hold outlasted the delay with the finger still
                        // down. Announce the lift now rather than on the first
                        // movement, so the affordance is there to be seen
                        // before the drag rather than after it.
                        card = currentHitTest(downRoot)
                        if (card != null) {
                            lifted = true
                            currentOnLift(card, downRoot)
                        } else {
                            val target = currentEmptyTarget(downRoot, 15) ?: break
                            selectingEmpty = true
                            currentOnEmptyPreview(target)
                        }
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        continue
                    }
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (!change.pressed) {
                        when {
                            lifted -> currentOnRelease()
                            selectingEmpty -> {
                                val target = currentEmptyTarget(change.position, 15)
                                if (target != null) currentOnEmptyCommit(target) else currentOnEmptyCancel()
                            }
                            currentHitTest(downRoot) == null &&
                                (change.position - downRoot).getDistance() <= touchSlop ->
                                currentEmptyTarget(change.position, 30)?.let(currentOnEmptyCommit)
                        }
                        finished = true
                        continue
                    }
                    if (!lifted && !selectingEmpty && (change.position - downRoot).getDistance() > touchSlop) {
                        // Moved before the hold matured: an ordinary scroll.
                        break
                    }
                    if (lifted) {
                        change.consume()
                        currentOnDrag(change.positionChangeIgnoreConsumed(), change.position)
                    } else if (selectingEmpty) {
                        change.consume()
                        currentEmptyTarget(change.position, 15)?.let(currentOnEmptyPreview)
                    }
                }
            } finally {
                if (lifted && !finished) currentOnCancel()
                if (selectingEmpty && !finished) currentOnEmptyCancel()
            }
        }
    }
}

private data class TimelineEventDragVisual(
    val event: CalEvent,
    val x: Dp,
    val top: Dp,
    val width: Dp,
    val height: Dp,
    val showMetadata: Boolean,
    val offsetY: Float = 0f,
)

/** How long a dropped card may sit ahead of its event before giving up. */
internal const val PendingDropHoldMillis = 4_000L

/** The events as drawn, with a just-dropped card already at its new time. */
internal fun withPendingDrop(events: List<CalEvent>, drop: PendingTimelineDrop?): List<CalEvent> {
    if (drop == null) return events
    if (events.none { it.id == drop.eventId }) return events
    return events.map { event ->
        if (event.id != drop.eventId) event else event.copy(start = drop.start)
    }
}

private fun timelineDropMinutes(offsetPx: Float, hourHeightPx: Float): Int {
    if (hourHeightPx <= 0f) return 0
    val minutes = (offsetPx / hourHeightPx * 60f).roundToInt()
    return (minutes / 15f).roundToInt() * 15
}

@Composable
private fun TimelineDropIndicator(
    modifier: Modifier,
    time: String,
    railStart: Dp,
    colors: calino.malinov.ski.design.CalinoPalette,
    compact: Boolean = false,
) {
    val labelShape = RoundedCornerShape(7.dp)
    Box(
        modifier
            .clearAndSetSemantics { }
            .drawBehind {
                val lineY = 41.dp.toPx()
                val startX = railStart.toPx()
                drawLine(
                    color = colors.Accent.copy(alpha = .72f),
                    start = Offset(startX, lineY),
                    end = Offset(size.width, lineY),
                    strokeWidth = 2.dp.toPx(),
                )
                drawCircle(
                    color = colors.Accent,
                    radius = 5.dp.toPx(),
                    center = Offset(startX, lineY),
                )
            },
    ) {
        val labelModifier = if (railStart > 0.dp) {
            // Centre the label on the target line inside the hour gutter. The
            // line starts at the gutter boundary, so time and destination now
            // read as one continuous marker instead of two stacked hints.
            Modifier
                .offset(y = 30.dp)
                .width(railStart)
                .padding(horizontal = 3.dp)
        } else {
            Modifier
                .offset(x = railStart + 8.dp)
                .then(if (compact) Modifier.requiredWidth(64.dp) else Modifier)
        }
        Box(
            labelModifier
                .clip(labelShape)
                .background(colors.Panel.copy(alpha = .96f))
                .border(1.dp, colors.Accent.copy(alpha = .7f), labelShape)
                .padding(horizontal = if (railStart > 0.dp) 2.dp else 7.dp, vertical = 3.dp),
        ) {
            Text(
                time,
                fontSize = if (railStart > 0.dp) 9.sp else 10.sp,
                lineHeight = 13.sp,
                letterSpacing = if (railStart > 0.dp) 0.sp else .7.sp,
                fontWeight = FontWeight.Bold,
                color = colors.Accent,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Compact chip line budget: a 7-day column stacks title, time, then place. */
internal val CompactTitleLine = 11.dp
internal val CompactMetaLine = 10.dp
internal val CompactCardVerticalPadding = 6.dp
internal val CompactMetadataHeight = CompactCardVerticalPadding + CompactTitleLine + CompactMetaLine
internal val CompactMetadataWidth = 34.dp
internal val CompactLocationWidth = 44.dp

/** What a narrow 7-day chip can afford to say at a given size. */
internal enum class CompactChipDetail { TitleOnly, Time, TimeAndPlace }

/**
 * A 7-day column is too narrow to put time and place on the title's line, so
 * each earns its own line and only once the chip is tall and wide enough to
 * add one without eating into the title.
 */
internal fun compactChipDetail(height: Dp, width: Dp, hasLocation: Boolean): CompactChipDetail = when {
    height < CompactMetadataHeight || width < CompactMetadataWidth -> CompactChipDetail.TitleOnly
    hasLocation &&
        width >= CompactLocationWidth &&
        height >= CompactCardVerticalPadding + CompactTitleLine + CompactMetaLine * 2 ->
        CompactChipDetail.TimeAndPlace
    else -> CompactChipDetail.Time
}

/**
 * Travel time before a timed event: a faint wash in the event's colour whose
 * bottom edge meets the card, labelled when there is room for it.
 */
@Composable
private fun TravelTimeBand(
    modifier: Modifier,
    minutes: Int,
    color: Color,
    colors: calino.malinov.ski.design.CalinoPalette,
    compact: Boolean,
) {
    val corner = if (compact) 6.dp else 11.dp
    val context = LocalContext.current
    val durationLabel = formatCalinoDuration(context, minutes)
    // The bottom [corner] is hidden under the card; centre the label above it.
    BoxWithConstraints(
        modifier
            .clip(RoundedCornerShape(topStart = corner, topEnd = corner))
            .background(color.copy(alpha = .08f))
            .drawBehind {
                // A dashed spine marks it as time spent getting there, not a
                // second, lighter event.
                val x = if (compact) 1.5.dp.toPx() else 3.dp.toPx()
                drawLine(
                    color.copy(alpha = .45f),
                    Offset(x, 0f),
                    Offset(x, size.height),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(3.dp.toPx(), 3.dp.toPx()),
                    ),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        if (maxHeight - corner >= 13.dp && maxWidth >= 36.dp) {
            Text(
                if (maxWidth >= 88.dp) stringResource(R.string.cal_travel_time, durationLabel) else durationLabel,
                Modifier.padding(start = 4.dp, end = 4.dp, bottom = corner),
                fontSize = 10.sp,
                lineHeight = 11.sp,
                color = colors.Ink3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun TimelineEventCard(
    modifier: Modifier,
    event: CalEvent,
    showMetadata: Boolean,
    timeFormat: CalinoTimeFormat,
    preferences: calino.malinov.ski.state.CalinoPreferences,
    colors: calino.malinov.ski.design.CalinoPalette,
    lifted: Boolean = false,
    // A card stretched by its end edge keeps its start where the rail puts
    // it, so its lift grows from the top instead of around its centre.
    liftFromTop: Boolean = false,
    hideAccentRail: Boolean = false,
    content: @Composable (() -> Unit)? = null,
) {
    val locale = LocalCalinoLocale
    val context = LocalContext.current
    val liftScale by animateFloatAsState(
        targetValue = if (lifted) 1.035f else 1f,
        animationSpec = spring(dampingRatio = .78f, stiffness = 520f),
        label = "timeline card lift",
    )
    val liftShadow by animateDpAsState(
        targetValue = if (lifted) 18.dp else 0.dp,
        animationSpec = spring(dampingRatio = .78f, stiffness = 520f),
        label = "timeline card shadow",
    )
    val shape = RoundedCornerShape(11.dp)
    BoxWithConstraints(
        modifier
            .graphicsLayer {
                scaleX = liftScale
                scaleY = liftScale
                if (liftFromTop) transformOrigin = TransformOrigin(.5f, 0f)
                shadowElevation = liftShadow.toPx()
                this.shape = shape
            },
    ) {
        // Seven equal day columns are intentionally narrow on a phone. At
        // that width use the month cell's compact chip priorities: the title
        // gets the available pixels first, with a slim accent and tight
        // insets, instead of leaving only an accent rail and an ellipsis.
        val compact = maxWidth < 72.dp
        // Measured out here: inside the Column the constraints receiver is
        // shadowed, and the chip needs to know what it can still afford.
        val compactLocation = event.location?.takeIf { preferences.showLocations && it.isNotBlank() }
        val compactDetail = compactChipDetail(maxHeight, maxWidth, compactLocation != null)
        val cardShape = RoundedCornerShape(if (compact) 6.dp else 11.dp)
        val categoryAppearance = rememberCategoryAppearance(event.categories)
        Box(
            Modifier.fillMaxSize()
                .background(categoryAppearance.cardFill(eventTint(Color(event.color), if (compact) .10f else .13f, colors.Panel)), cardShape)
                .categoryTexture(categoryAppearance, cardShape)
                .categoryEdge(
                    // A lifted card keeps its solid accent ring; the dashed edge returns on drop.
                    if (lifted) CategoryAppearance.None else categoryAppearance,
                    if (lifted) 2.dp else 1.dp,
                    if (lifted) colors.Accent.copy(alpha = .72f) else Color(event.color).copy(alpha = if (compact) .12f else .16f),
                    cardShape,
                ),
        ) {
            Row(
                Modifier.fillMaxSize().padding(
                    horizontal = if (compact) 3.dp else 8.dp,
                    vertical = if (compact) 3.dp else 5.dp,
                ),
                verticalAlignment = Alignment.Top,
            ) {
            if (!hideAccentRail) {
                Box(
                    Modifier.width(if (compact) 2.dp else 4.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(CalinoColors.forEvent(Color(event.color))),
                )
            }
            Column(
                Modifier.padding(start = if (hideAccentRail) 1.dp else if (compact) 3.dp else 8.dp).weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                CategoryStyledText(
                    event.title,
                    categoryAppearance,
                    fontSize = if (compact) 9.sp else 13.5.sp,
                    lineHeight = if (compact) 11.sp else 17.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = !compact,
                    overflow = TextOverflow.Ellipsis,
                    color = colors.Ink,
                    compact = compact,
                    // The title starts 9dp in once the rail is hidden, and the lane
                    // clips at the card's edge beside the hour column.
                    loopReachStart = if (hideAccentRail) 8.dp else 16.dp,
                )
                if (showMetadata && compact) {
                    // A narrow column cannot hold time and place on one line,
                    // so they stack, and each line only appears once the card
                    // is tall enough to have spent nothing the title needed.
                    Text(
                        timeFormat.format(event.start!!, locale),
                        fontSize = 8.sp,
                        lineHeight = CompactMetaLine.value.sp,
                        color = colors.Ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (compactDetail == CompactChipDetail.TimeAndPlace) {
                        Text(
                            compactLocation!!,
                            fontSize = 8.sp,
                            lineHeight = CompactMetaLine.value.sp,
                            color = colors.Ink3,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else if (showMetadata) {
                    val metadata = buildString {
                        append(timeFormat.format(event.start!!, locale))
                        event.durationMinutes
                            ?.takeIf { preferences.showEndTimes }
                            ?.let { append(" · ").append(formatCalinoDuration(context, it)) }
                        event.location
                            ?.takeIf { preferences.showLocations }
                            ?.let { append(" · ").append(it) }
                    }
                    Text(metadata, fontSize = 11.sp, lineHeight = 14.sp, color = colors.Ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            }
            content?.invoke()
        }
    }
}

@Composable
private fun ZoomHandle(
    zoomLevel: Int,
    zoomBand: Int,
    gestureModifier: Modifier,
    onTap: () -> Unit,
) {
    val zoomAccessibilityLabel = stringResource(R.string.cal_change_zoom_level, zoomLevel + 1)
    val calendarEdgeSwipes = LocalCalinoPreferences.current.calendarEdgeSwipes
    val pullLabel = stringResource(when (zoomBand) {
        0 -> if (calendarEdgeSwipes) R.string.cal_zoom_week_edge_hint else R.string.cal_zoom_week_only_hint
        1 -> R.string.cal_pull_again_for_detail
        else -> if (calendarEdgeSwipes) R.string.cal_zoom_month_edge_hint else R.string.cal_zoom_month_only_hint
    })
    Row(
        Modifier.fillMaxWidth().requiredHeight(ZoomHandleTouchHeight).then(gestureModifier)
            .clickable(onClick = onTap)
            .semantics(mergeDescendants = true) { contentDescription = zoomAccessibilityLabel }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.width(26.dp).height(3.dp).background(CalinoColors.Ink.copy(.25f)))
        Text(
            pullLabel,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            color = CalinoColors.Ink3,
        )
        repeat(3) { index ->
            Box(
                Modifier.width(if (index == zoomLevel) 14.dp else 6.dp)
                    .height(5.dp).clip(RoundedCornerShape(3.dp))
                    .background(if (index == zoomLevel) CalinoColors.Accent else CalinoColors.Ink3.copy(.3f)),
            )
        }
        Box(Modifier.width(26.dp).height(3.dp).background(CalinoColors.Ink.copy(.25f)))
    }
}

/** How long after a Year-tile request the pagers jump, not scroll, to the tapped date. */
private const val SnapDateSyncMillis = 700L
