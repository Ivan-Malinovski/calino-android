package calino.malinov.ski.ui.components

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.geometry.Rect
import android.os.SystemClock
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.runtime.key
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.ui.unit.IntSize
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.Spring
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.data.model.CategoryAppearance
import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.R
import calino.malinov.ski.design.CalinoMotion
import calino.malinov.ski.design.CalinoSegmented
import calino.malinov.ski.design.CalinoShapes
import calino.malinov.ski.design.CalinoSpacing
import calino.malinov.ski.design.CalinoTypography
import calino.malinov.ski.design.eventTint
import calino.malinov.ski.design.priorityLabel
import calino.malinov.ski.design.priorityStripeColor
import calino.malinov.ski.state.LocalCalinoNow
import calino.malinov.ski.state.LocalCalinoPreferences
import calino.malinov.ski.state.LocalCalinoSync
import calino.malinov.ski.state.LocalTimeFormat
import calino.malinov.ski.util.CalinoTimeFormat
import calino.malinov.ski.util.eventCountdown
import calino.malinov.ski.util.formatEventCountdown
import calino.malinov.ski.util.formatRecurrenceSummary
import calino.malinov.ski.util.recurrenceFields
import calino.malinov.ski.util.dayOfWeekForCode
import calino.malinov.ski.util.LocalCalinoLocale
import calino.malinov.ski.util.localizedDateFormatter
import calino.malinov.ski.state.SyncBadge
import calino.malinov.ski.state.syncBadgeFor
import java.time.LocalDate
import java.time.ZoneId
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.withTimeoutOrNull

private val Mono = androidx.compose.ui.text.font.FontFamily.Monospace

/** How far, in touch slops, a held finger must travel before it is dragging. */
private const val DragStartSlopFactor = 2f

/**
 * One gesture for an actionable row: a normal tap opens it, a held tap opens
 * its action menu, and a deliberate move after that hold becomes a drag. The
 * important detail is that movement is left unconsumed until the hold has
 * lasted the system long-press timeout. A normal scroll therefore still belongs
 * to the LazyColumn instead of every row competing with it on every move.
 *
 * Nothing arms earlier than the menu does. Arming at a fraction of the
 * long-press timeout made a tap that was merely a little slow, or drifted a
 * little, a reschedule; the drag now needs the same unmistakable hold as the
 * menu, and then a move of [DragStartSlopFactor] times the touch slop, so the
 * finger settling during the hold cannot start it either.
 *
 * The drag announces itself the moment it is available rather than on the
 * first movement: once the hold reaches the long-press timeout, [onDragArmed]
 * fires along with a short haptic tick, so the affordance appears while the
 * finger is still deciding instead of confirming a drag already underway.
 */
@Composable
fun Modifier.calinoLongPressDrag(
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    onDragArmed: (() -> Unit)? = null,
    onDragStart: (() -> Unit)? = null,
    onDragStartPosition: ((Offset) -> Unit)? = null,
    onDrag: ((Offset) -> Unit)? = null,
    onDragEnd: ((Offset) -> Unit)? = null,
    onDragCancel: (() -> Unit)? = null,
): Modifier {
    if (!enabled) return this
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val currentOnDragArmed by rememberUpdatedState(onDragArmed)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragStartPosition by rememberUpdatedState(onDragStartPosition)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    val haptics = LocalHapticFeedback.current
    return this.pointerInput(Unit) {
        awaitEachGesture {
            // Join the stream in Initial from the start. Waiting for the main
            // pass let the scroll node consume a perfectly ordinary tap before
            // this recognizer had established ownership of the event card.
            val down = awaitFirstDown(
                requireUnconsumed = false,
                pass = PointerEventPass.Initial,
            )
            val pointerId = down.id
            val downClock = SystemClock.uptimeMillis()
            val touchSlop = viewConfiguration.touchSlop
            val menuDelay = viewConfiguration.longPressTimeoutMillis.toLong()
            // The drag arms with the menu, not before it: a hold that has not
            // reached the system long-press timeout is a tap or a scroll, and
            // 220 ms was short enough for a slow tap to be neither.
            val dragDelay = menuDelay
            // Once armed, the finger must travel further than the scroll slop
            // before it counts as a drag; a held finger is never perfectly
            // still.
            val dragSlop = touchSlop * DragStartSlopFactor
            var totalDrag = Offset.Zero
            var armed = false
            var menuShown = false
            var dragging = false
            var finished = false
            // The hold has lasted: cue the drag and open the menu together, as
            // a standard long press would.
            fun arm() {
                if (armed) return
                armed = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                currentOnDragArmed?.invoke()
                if (!menuShown && currentOnLongPress != null) {
                    menuShown = true
                    currentOnLongPress?.invoke()
                }
            }
            try {
                while (!finished) {
                    // Observe the stream in Initial so a long-press drag can
                    // claim it before LazyColumn's scroll node consumes the
                    // first vertical move.  Before the activation delay we
                    // still leave the stream untouched, preserving normal
                    // scrolling performance.
                    // While the hold is still short of the activation delay we
                    // wait with a deadline rather than purely on input: a
                    // stationary finger produces no events, and the drag has to
                    // announce itself on time without one.
                    val elapsedBeforeWait = SystemClock.uptimeMillis() - downClock
                    val nextDeadline = if (!armed) dragDelay else null
                    val remainingToDeadline = nextDeadline?.minus(elapsedBeforeWait)
                    val event = if (remainingToDeadline != null && remainingToDeadline > 0) {
                        withTimeoutOrNull(remainingToDeadline) {
                            awaitPointerEvent(PointerEventPass.Initial)
                        }
                    } else {
                        awaitPointerEvent(PointerEventPass.Initial)
                    }
                    if (event == null) {
                        arm()
                        continue
                    }
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    // Use the local monotonic clock instead of the event's
                    // timestamp. It stays correct across synthesized input
                    // streams (and is equivalent for real touch events).
                    val elapsed = SystemClock.uptimeMillis() - downClock
                    val delta = change.positionChangeIgnoreConsumed()

                    if (!change.pressed) {
                        if (dragging) {
                            currentOnDragEnd?.invoke(totalDrag)
                        } else {
                            if (armed) currentOnDragCancel?.invoke()
                            // The release reaches us on Initial, before any
                            // child control has had its pass. A row that fired
                            // its own tap here stole the gesture from the
                            // controls it contains -- tapping a task's
                            // completion circle toggled the task *and* opened
                            // the row's modal (or, when the modal recomposed
                            // the row away first, only opened the modal). Let
                            // the event finish its passes and treat it as a row
                            // tap only if nothing inside claimed it.
                            val claimed = awaitPointerEvent(PointerEventPass.Final)
                                .changes
                                .firstOrNull { it.id == pointerId }
                                ?.isConsumed == true
                            if (!claimed && !menuShown) currentOnClick?.invoke()
                        }
                        finished = true
                        continue
                    }

                    val moved = (change.position - down.position).getDistance()
                    if (!dragging && !armed && moved > touchSlop) {
                        if (elapsed < dragDelay) {
                            // Let the scroll container continue to observe this
                            // stream. We deliberately do not consume it here.
                            finished = true
                            continue
                        }
                        // The deadline and this move raced; the hold had lasted.
                        arm()
                    }
                    if (!dragging && armed && moved > dragSlop) {
                        dragging = true
                        currentOnDragStart?.invoke()
                        currentOnDragStartPosition?.invoke(down.position)
                    }

                    if (dragging) {
                        change.consume()
                        totalDrag += delta
                        currentOnDrag?.invoke(delta)
                    }
                }
            } finally {
                if (armed && !finished) currentOnDragCancel?.invoke()
            }
        }
    }
}

/**
 * A stored calendar color, made fit for the current theme.
 *
 * The single seam for data-driven color. Event colors arrive as raw ARGB longs
 * from the fixtures and from CalDAV servers, chosen by whoever made the
 * calendar and usually against a white one, so they are adapted on the way out
 * rather than stored differently.
 */
@Composable
@ReadOnlyComposable
fun eventColor(value: Long): Color = CalinoColors.forEvent(Color(value))

/**
 * Adds the native downward-dismiss gesture to a surface.
 *
 * A downward drag is allowed to start anywhere on the surface. The surface
 * follows the finger, failed drags spring back instead of snapping, and an
 * accepted drag hands off at release so the host's exit animation can finish
 * the dismissal without a second, competing off-screen animation.
 *
 * [resetKey] lets a host that rejected a dismissal (for example, to show a
 * discard confirmation) ask the gesture surface to smoothly return to rest.
 * This is deliberately separate from [visible]: a host can keep the surface
 * visible underneath its confirmation UI without replaying its exit animation.
 */
/**
 * The dismissable gesture surfaces, addressed by tag.
 *
 * These two `Box`es carry no semantics of their own on purpose -- they are
 * pointer-stream owners, not controls, and the scrim behind them is what a
 * screen reader is meant to find. That leaves the device tests with nothing to
 * aim a swipe at, so they get a tag instead of a label they should not have.
 */
const val SwipeDownDismissTag = "swipe-down-dismiss"
const val SwipeEndDismissTag = "swipe-end-dismiss"

@Composable
fun SwipeDownDismiss(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissThreshold: androidx.compose.ui.unit.Dp = 112.dp,
    dismissDistance: androidx.compose.ui.unit.Dp = 720.dp,
    resetKey: Any? = null,
    canStartDismiss: () -> Boolean = { true },
    content: @Composable (Modifier) -> Unit,
) {
    // Published to the host, which owns the translation: a card that moved
    // itself would be clipped by its own container (the previews sit in a
    // pager) and could never travel past that container's edge.
    val hostDrag = LocalCalinoSurfaceDismissDrag.current
    var dragY by remember { mutableFloatStateOf(0f) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentCanStartDismiss by rememberUpdatedState(canStartDismiss)
    var dismissing by remember { mutableStateOf(false) }
    var animationJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { dismissThreshold.toPx() }
    val dismissDistancePx = with(density) { dismissDistance.toPx() }
    val axisThresholdPx = with(density) { 8.dp.toPx() }

    // Written outside composition, and read by the host from a graphicsLayer
    // lambda, so following the finger costs a re-layer and not a recomposition.
    fun publish(value: Float) {
        dragY = value
        hostDrag?.offsetY = value
        hostDrag?.progress = (value / dismissDistancePx).coerceIn(0f, 1f)
    }

    fun animateOffsetTo(target: Float, onFinished: (() -> Unit)? = null) {
        animationJob?.cancel()
        animationJob = scope.launch {
            animate(
                initialValue = dragY,
                targetValue = target,
                animationSpec = CalinoMotion.gestureReturn(),
            ) { value, _ -> publish(value) }
            publish(target)
            animationJob = null
            onFinished?.invoke()
        }
    }

    LaunchedEffect(visible, resetKey) {
        if (visible) {
            // A dirty editor can reject the gesture by opening a discard
            // prompt while remaining visible. Reset the translation as soon
            // as that state changes so the prompt never sits on a dragged
            // surface and the gesture can be tried again after cancellation.
            if (abs(dragY) > .5f) {
                animateOffsetTo(0f) { dismissing = false }
            } else {
                dismissing = false
            }
        } else {
            // A thresholded release is handed to the host immediately. Stop
            // any previous spring so it cannot continue writing dragY while
            // the host is running its exit transition.
            animationJob?.cancel()
        }
    }

    val progress = (dragY / dismissDistancePx).coerceIn(0f, 1f)
    // The card carries no pill of its own any more: the pill stands in the
    // lane, and this is how it learns the card is on its way out.
    val lane = LocalCalinoPillLane.current
    // A card that will ask before closing never previews its closing.
    val pillRelease = if (hostDrag?.releaseAsksFirst == true) 0f
        else (dragY / dismissThresholdPx).coerceIn(0f, 1f)
    if (lane.claimedByModal) {
        SideEffect { lane.dismissDrag = pillRelease }
    }
    DisposableEffect(lane) { onDispose { lane.dismissDrag = 0f } }
    DisposableEffect(hostDrag) { onDispose { hostDrag?.clear() } }
    val gestureModifier = Modifier.pointerInput(visible, dismissing) {
        if (visible && !dismissing) {
            // Observe in Initial so a downward dismissal can begin over a
            // LazyColumn/TextField, while taps and upward child scrolling keep
            // their normal behavior. We only consume after the axis is clear.
            awaitEachGesture {
                // Positions come back relative to this node, which the host
                // is translating under the finger. Adding the translation
                // actually in effect back in leaves a stationary space to
                // measure against, the way the node itself used to be.
                fun steady(position: Offset) =
                    if (hostDrag == null) position else position + Offset(0f, hostDrag.appliedY)

                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val pointerId = down.id
                var lastPosition = steady(down.position)
                var totalX = 0f
                var totalY = 0f
                var vertical = false
                var axisDecided = false
                var completed = false
                val startDragY = dragY
                // Once the child has the stream, keep it. This lets a
                // scrollable editor consume a downward drag that started away
                // from its top instead of handing it to the sheet later.
                val dismissAllowedAtDown = currentCanStartDismiss()
                animationJob?.cancel()

                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (!change.pressed) {
                        // Compose sends a consumed synthetic up for ACTION_CANCEL.
                        // Only an actual, unconsumed release may commit the exit.
                        completed = change.changedToUp()
                        break
                    }

                    val position = steady(change.position)
                    val amount = position - lastPosition
                    lastPosition = position
                    totalX += amount.x
                    totalY += amount.y
                    if (!axisDecided && (abs(totalX) > axisThresholdPx || abs(totalY) > axisThresholdPx)) {
                        vertical = abs(totalY) > abs(totalX)
                        axisDecided = true
                    }
                    if (axisDecided && vertical && totalY > 0f && dismissAllowedAtDown) {
                        change.consume()
                        publish((startDragY + totalY).coerceAtMost(dismissDistancePx))
                    }
                }

                if (completed && vertical && dismissAllowedAtDown && dragY >= dismissThresholdPx) {
                    // The parent surfaces already animate their exit after
                    // onDismiss. Calling it only after a second spring to
                    // dismissDistance made the gesture feel delayed and
                    // caused two translations to compound. Keep the
                    // finger's final position and let that host animation
                    // own the remaining travel.
                    dismissing = true
                    currentOnDismiss()
                } else {
                    animateOffsetTo(0f)
                }
            }
        }
    }

    // Keep the pointer-input node stationary while the child moves. If the
    // node receiving coordinates also moves, its local pointer coordinates
    // move against the finger and produce the characteristic pixel vibration.
    // Tagged rather than described: this is a bare gesture container with no
    // label a screen reader should read -- the scrim behind it already carries
    // "Dismiss surface". The device tests drive the downward dismissal through
    // this node, and there is no other handle on the pointer stream.
    Box(modifier.testTag(SwipeDownDismissTag).then(gestureModifier)) {
        content(
            if (hostDrag != null) {
                modifier
            } else {
                modifier
                    .offset { IntOffset(0, dragY.roundToInt()) }
                    .graphicsLayer {
                        alpha = 1f - progress * .14f
                        scaleX = 1f - progress * .018f
                        scaleY = 1f - progress * .018f
                        // Not an offscreen layer: that would clip a shadow hanging
                        // outside the card's bounds as soon as the drag fades it.
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                    }
            },
        )
    }
}

/** The three visual forms used by calendar chips. */
enum class EventChipVariant { Rail, Tint, Task }
enum class AgendaRowVariant { Card, Flat }

enum class CalinoIcon { Cancelled, Back, Forward, Down, Plus, Search, Calendar, Repeat, Check, Pin, Note, Users, Edit, Trash, Bell, Filter, Clock, More, Globe, Paperclip }

/**
 * A transient feedback toast shared by writes and undoable actions.
 *
 * It deliberately stays compact and uses the current palette's panel rather
 * than a full-width ink banner, so feedback remains legible without taking
 * over the surface underneath it.
 */
@Composable
fun CalinoToast(
    message: String,
    icon: CalinoIcon = CalinoIcon.Bell,
    accent: Color = Color.Unspecified,
    actionLabel: String? = null,
    /**
     * What the action button reads as, when the label alone is ambiguous.
     * "Undo" on its own does not say what would be undone.
     */
    actionDescription: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    dismissDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    val resolvedDismissDescription = dismissDescription ?: stringResource(R.string.cal_dismiss_notification)
    val tone = if (accent == Color.Unspecified) CalinoColors.Accent else accent
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .widthIn(min = 280.dp, max = 360.dp)
            .shadow(10.dp * CalinoColors.elevationAlpha, shape, clip = false)
            .border(1.dp, tone.copy(alpha = .32f), shape)
            // A toast arrives without the user having asked for it, and
            // disappears on a timer. Polite rather than assertive: it should
            // not cut off whatever the user is already listening to.
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = shape,
        color = CalinoColors.Panel,
        contentColor = CalinoColors.Ink,
    ) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 9.dp, end = 4.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(tone.copy(alpha = .14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CalinoIcon(icon, tint = tone, modifier = Modifier.size(16.dp), contentDescription = null)
                }
                Text(
                    message,
                    Modifier.weight(1f),
                    style = CalinoTypography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (actionLabel != null && onAction != null) {
                    TextButton(
                        onClick = onAction,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .semantics { contentDescription = actionDescription ?: actionLabel },
                    ) {
                        Text(actionLabel, color = tone, fontWeight = FontWeight.Medium)
                    }
                }
                if (onDismiss != null) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .semantics { contentDescription = resolvedDismissDescription },
                    ) {
                        Text("×", color = CalinoColors.Ink2, fontSize = 20.sp)
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(tone.copy(alpha = .34f)),
            )
        }
    }
}

/**
 * Pressed surfaces use a very small scale without a drawn selection overlay.
 */
@Composable
internal fun Modifier.calinoPressable(
    enabled: Boolean = true,
    role: Role = Role.Button,
    pressedScale: Float = .97f,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = tween(CalinoMotion.PressMillis),
        label = "pressed scale",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
}

@Composable
fun EventChip(
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
    variant: EventChipVariant = EventChipVariant.Rail,
    checked: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    EventChipContent(
        title = title,
        color = color,
        modifier = modifier,
        variant = variant,
        checked = checked,
        enabled = enabled,
        onClick = onClick,
        accessibilityDescription = if (variant == EventChipVariant.Task) "$title, task" else title,
    )
}

@Composable
private fun EventChipContent(
    title: String,
    color: Color,
    modifier: Modifier,
    variant: EventChipVariant,
    checked: Boolean,
    enabled: Boolean,
    onClick: (() -> Unit)?,
    accessibilityDescription: String,
) {
    val shape = RoundedCornerShape(CalinoShapes.Chip)
    val disabledLabel = stringResource(R.string.cal_disabled)
    val fill by animateColorAsState(
        targetValue = if (variant == EventChipVariant.Task) Color.Transparent else eventTint(color, .10f),
        animationSpec = tween(CalinoMotion.FadeThroughMillis),
        label = "event chip tint",
    )
    val pressModifier = if (onClick != null) {
        Modifier.calinoPressable(enabled = enabled, onClick = onClick)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .heightIn(min = if (onClick != null) 44.dp else 20.dp)
            .then(pressModifier)
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityDescription
                if (!enabled) stateDescription = disabledLabel
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 20.dp)
                .clip(shape)
                .background(fill, shape)
                .padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (variant == EventChipVariant.Task) {
                TaskCheckbox(checked, color, Modifier.size(13.dp), circular = false)
                Spacer(Modifier.width(5.dp))
            } else {
                Box(
                    Modifier
                        .padding(start = 3.dp, end = 6.dp)
                        .width(2.5.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(color),
                )
            }
            Text(
                title,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = if (checked) CalinoColors.Ink3 else CalinoColors.Ink,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
            )
        }
    }
}

@Composable
fun EventChip(event: CalEvent, modifier: Modifier = Modifier, variant: EventChipVariant = EventChipVariant.Rail, onClick: (() -> Unit)? = null) {
    val timeFormat = LocalTimeFormat
    val locale = LocalCalinoLocale
    val allDayLabel = stringResource(R.string.cal_all_day_caps_label).lowercase(locale)
    EventChipContent(
        title = event.title,
        color = eventColor(event.color),
        modifier = modifier,
        variant = variant,
        checked = false,
        enabled = true,
        onClick = onClick,
        accessibilityDescription = buildString {
            append(event.title)
            append(", ")
            append(event.start?.let { timeFormat.format(it, locale) } ?: allDayLabel)
            event.location?.let { append(", ").append(it) }
            append(", ").append(event.calendarId)
        },
    )
}

@Composable
fun EventDots(colors: List<Color>, modifier: Modifier = Modifier, taskIndexes: Set<Int> = emptySet(), max: Int = 4) {
    EventDotsContent(colors, modifier, taskIndexes, max)
}

@Composable
private fun EventDotsContent(colors: List<Color>, modifier: Modifier, taskIndexes: Set<Int>, max: Int) {
    Row(
        modifier.clearAndSetSemantics { },
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        colors.take(max).forEachIndexed { index, color ->
            val task = index in taskIndexes
            Box(
                Modifier
                    .size(if (task) 7.dp else 5.dp)
                    .border(if (task) 1.5.dp else 0.dp, color, CircleShape)
                    .clip(CircleShape)
                    .background(if (task) Color.Transparent else color),
            )
        }
    }
}

@Composable
fun EventDots(events: List<CalEvent>, modifier: Modifier = Modifier, max: Int = 4) {
    EventDotsContent(events.map { eventColor(it.color) }, modifier, emptySet(), max)
}

@Composable
fun EventLines(colors: List<Color>, modifier: Modifier = Modifier, max: Int = 2) {
    Column(
        modifier.clearAndSetSemantics { },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        colors.take(max).forEach { color ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
        }
    }
}

@Composable
fun EventLinesForEvents(events: List<CalEvent>, modifier: Modifier = Modifier, max: Int = 2) =
    EventLines(events.map { eventColor(it.color) }, modifier, max)

@Composable
internal fun TaskCheckbox(checked: Boolean, color: Color, modifier: Modifier, circular: Boolean) {
    val shape = if (circular) CircleShape else RoundedCornerShape(4.dp)
    val fill by animateColorAsState(
        targetValue = if (checked) color else Color.Transparent,
        animationSpec = tween(CalinoMotion.ContentEnterMillis),
        label = "task checkbox fill",
    )
    val stroke by animateColorAsState(
        targetValue = if (checked) color else lerp(CalinoColors.Ink3, color, .6f),
        animationSpec = tween(CalinoMotion.ContentEnterMillis),
        label = "task checkbox stroke",
    )
    Box(
        modifier
            .clip(shape)
            .background(fill)
            .border(1.5.dp, stroke, shape),
        contentAlignment = Alignment.Center,
    ) {
        // The tick rides the same timing as the fill behind it. Popping it in
        // whole read as two events: the box colouring, then a mark landing.
        AnimatedVisibility(
            visible = checked,
            enter = fadeIn(tween(CalinoMotion.ContentEnterMillis)) +
                scaleIn(CalinoMotion.expressiveSpatial(), initialScale = .7f),
            exit = fadeOut(tween(CalinoMotion.FadeThroughMillis)) +
                scaleOut(CalinoMotion.standardSpatial(), targetScale = .7f),
        ) {
            CalinoIcon(CalinoIcon.Check, tint = CalinoColors.OnAccent, modifier = Modifier.fillMaxSize().padding(2.dp), contentDescription = null)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AgendaRow(
    title: String,
    color: Color,
    time: String? = null,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    variant: AgendaRowVariant = AgendaRowVariant.Card,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onDragStart: (() -> Unit)? = null,
    onDragEnd: ((Offset) -> Unit)? = null,
    trailingDescription: String? = null,
    struck: Boolean = false,
    /** How long until the event starts, on the row's right edge; [countdownSoon] weights it once it is under a day. */
    countdown: String? = null,
    countdownSoon: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    /** What the event's categories ask for: fill, hatching, dashed edge, title lettering. */
    appearance: CategoryAppearance = CategoryAppearance.None,
) {
    val shape = RoundedCornerShape(CalinoShapes.Row)
    val isCard = variant == AgendaRowVariant.Card
    var dragOffsetY by remember(title) { mutableFloatStateOf(0f) }
    val surface = if (isCard) {
        Modifier
            .background(appearance.cardFill(CalinoColors.Panel), shape)
            .categoryTexture(appearance, shape)
            // The edge carries the event's colour rather than the neutral
            // hairline, so a card is identifiable before its rail is read.
            .categoryEdge(appearance, 1.dp, color.copy(alpha = .16f), shape)
    } else {
        Modifier
    }
    val pressModifier = when {
        onClick != null && onLongClick != null -> Modifier.combinedClickable(
            interactionSource = null, indication = null, onClick = onClick, onLongClick = onLongClick,
        )
        onClick != null -> Modifier.calinoPressable(onClick = onClick)
        onLongClick != null -> Modifier.combinedClickable(
            interactionSource = null, indication = null, onClick = {}, onLongClick = onLongClick,
        )
        else -> Modifier
    }
    val rowInteraction = if (onDragEnd != null) {
        Modifier.calinoLongPressDrag(
            onClick = onClick,
            onLongPress = onLongClick,
            onDragStart = { dragOffsetY = 0f; onDragStart?.invoke() },
            onDrag = { amount -> dragOffsetY += amount.y },
            onDragEnd = { offset -> onDragEnd(offset); dragOffsetY = 0f },
            onDragCancel = { dragOffsetY = 0f },
        )
    } else {
        pressModifier
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isCard) Modifier.heightIn(min = 44.dp) else Modifier)
            .then(surface)
            .then(rowInteraction)
            .graphicsLayer { translationY = dragOffsetY }
            .zIndex(if (abs(dragOffsetY) > .5f) 1f else 0f)
            .semantics(mergeDescendants = true) {
                contentDescription = buildString {
                    append(title)
                    time?.let { append(", ").append(it) }
                    subtitle?.let { append(", ").append(it) }
                    countdown?.let { append(", ").append(it) }
                    trailingDescription?.let { append(", ").append(it) }
                }
            }
            .padding(
                start = if (isCard) 10.dp else 0.dp,
                top = if (isCard) 9.dp else 6.dp,
                bottom = if (isCard) 9.dp else 6.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The same rail the day surface's event cards carry: a rounded pill
        // sitting inside the card's own inset, rather than a square-ended tab
        // pressed flush into the rounded left edge.
        Box(
            Modifier
                .width(4.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color),
        )
        Spacer(Modifier.width(10.dp))
        AgendaRowTime(time, stringResource(R.string.cal_all_day_caps_label))
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            // The checkbox beside this fades over ContentEnterMillis; a title
            // that snapped to grey on the same tap read as a separate change.
            val titleColor by animateColorAsState(
                targetValue = if (struck) CalinoColors.Ink3 else CalinoColors.Ink,
                animationSpec = tween(CalinoMotion.ContentEnterMillis),
                label = "agenda row title",
            )
            if (appearance.plainTitle) {
                Text(
                    title,
                    color = titleColor,
                    fontSize = 14.5.sp,
                    lineHeight = 21.75.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (struck) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                CategoryStyledText(
                    title,
                    appearance,
                    color = titleColor,
                    fontSize = 14.5.sp,
                    lineHeight = 21.75.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (subtitle != null) Text(
                subtitle,
                color = CalinoColors.Ink3,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // Quiet by default so a run of cards reads as a ladder of distances
        // down the right edge; the title gives way first when space is short.
        countdown?.let {
            Text(
                it,
                modifier = Modifier.padding(end = 12.dp),
                style = androidx.compose.ui.text.TextStyle(
                    color = if (countdownSoon) CalinoColors.Accent else CalinoColors.Ink3,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = if (countdownSoon) FontWeight.Medium else FontWeight.Normal,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
        trailing?.let {
            it()
            Spacer(Modifier.width(4.dp))
        }
    }
}

/**
 * The agenda gutter's clock face. The numerals and the meridiem are measured
 * as two slots rather than one string: the numerals right-align so every
 * colon in the list falls in the same column, and AM/PM sits in a fixed slot
 * after them at a smaller size and lighter ink, so it labels the time without
 * competing with it.
 *
 * The single fixed-width string this replaces was 46dp wide against a
 * monospace face that needs ~50dp for "12:30 PM", so any two-digit hour on a
 * 12-hour clock was silently clipped down to its numerals.
 */
@Composable
private fun AgendaRowTime(time: String?, allDayLabel: String) {
    val (numerals, meridiem) = remember(time, allDayLabel) { splitMeridiem(time ?: allDayLabel) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            numerals,
            modifier = if (meridiem == null) Modifier.widthIn(min = AgendaTimeNumeralWidth) else Modifier.width(AgendaTimeNumeralWidth),
            color = CalinoColors.Ink2,
            fontFamily = Mono,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            maxLines = 1,
        )
        Text(
            meridiem.orEmpty(),
            modifier = Modifier.widthIn(min = AgendaTimeMeridiemWidth).padding(start = 3.dp),
            color = CalinoColors.Ink3,
            fontFamily = Mono,
            fontSize = 8.5.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

private val AgendaTimeNumeralWidth = 34.dp
private val AgendaTimeMeridiemWidth = 17.dp

/**
 * Splits a formatted clock face into its numerals and its trailing meridiem.
 * A 24-hour face, or the all-day label, has no meridiem and keeps the whole
 * string in the numeral slot. German's longer CLDR markers stay in the same
 * trailing slot, which can grow beyond the compact AM/PM width.
 */
internal fun splitMeridiem(time: String): Pair<String, String?> {
    val cut = time.lastIndexOf(' ')
    if (cut <= 0) return time to null
    val tail = time.substring(cut + 1)
    val isEnglishMeridiem = tail.length == 2 &&
        (tail[0] == 'A' || tail[0] == 'a' || tail[0] == 'P' || tail[0] == 'p') &&
        (tail[1] == 'M' || tail[1] == 'm')
    val isGermanMeridiem = tail.lowercase(Locale.ROOT) in setOf("vorm.", "nachm.")
    return if (isEnglishMeridiem || isGermanMeridiem) time.substring(0, cut) to tail else time to null
}

/** Screen-reader description shared by every rendering of an event: title, time, location. */
fun eventDescription(event: CalEvent, timeFormat: CalinoTimeFormat, locale: Locale = Locale.US): String = buildString {
    append(event.title)
    event.start?.let { append(", ").append(timeFormat.format(it, locale)) }
    event.location?.let { append(", ").append(it) }
}

/** Shared by the agenda list, the split day pane and standalone event rows. */
@Composable
internal fun agendaEventSubtitle(event: CalEvent): String? {
    if (LocalCalinoPreferences.current.showLocations) {
        event.location?.takeIf { it.isNotBlank() }?.let { return it }
    }
    val rule = event.recurrence?.takeIf { it.isNotBlank() } ?: return null
    val context = LocalContext.current
    val locale = LocalCalinoLocale
    return remember(context, locale, event) {
        // The detail formatter understands simple rules. Avoid describing an
        // interval or an ordinal weekday as a more frequent series.
        val fields = recurrenceFields(rule)
        val supported = fields != null && fields.all { (key, value) ->
            when (key) {
                "FREQ", "UNTIL", "COUNT", "WKST" -> true
                "INTERVAL" -> value == "1"
                "BYDAY" -> fields["FREQ"] == "WEEKLY" &&
                    value.split(',').all { dayOfWeekForCode(it) != null }
                else -> false
            }
        }
        if (supported) formatRecurrenceSummary(context, event)
        else context.getString(R.string.fmt_repeating_event)
    }
}

@Composable
fun AgendaRow(event: CalEvent, modifier: Modifier = Modifier, variant: AgendaRowVariant = AgendaRowVariant.Card, onClick: (() -> Unit)? = null) {
    val timeFormat = LocalTimeFormat
    val locale = LocalCalinoLocale
    val showCountdowns = LocalCalinoPreferences.current.showListCountdowns
    val context = LocalContext.current
    val now = LocalCalinoNow.current.dateTime
    val countdown = remember(event.allDay, event.start, now, showCountdowns) {
        if (!showCountdowns || event.allDay) null else eventCountdown(event.start, now)
    }
    AgendaRow(
        title = event.title,
        color = eventColor(event.color),
        time = event.start?.let { timeFormat.format(it, locale) },
        subtitle = agendaEventSubtitle(event),
        modifier = modifier,
        variant = variant,
        onClick = onClick,
        countdown = countdown?.let { formatEventCountdown(context, it) },
        countdownSoon = countdown?.soon == true,
        appearance = rememberCategoryAppearance(event.categories),
    )
}

/**
 * The agenda-list shape of a due task: the same rail/time/card geometry as an
 * event row, with the completion circle as a trailing control. The
 * checkbox-first [AgendaRow] overload below stays the list shape used by the
 * Tasks surface.
 */
@Composable
fun AgendaTaskRow(
    task: CalTask,
    modifier: Modifier = Modifier,
    time: String? = null,
    onClick: (() -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onDragEnd: ((Offset) -> Unit)? = null,
) {
    val color = eventColor(task.color)
    val completedLabel = stringResource(R.string.cal_completed).lowercase(LocalCalinoLocale)
    val openLabel = stringResource(R.string.cal_open).lowercase(LocalCalinoLocale)
    val checkedLabel = stringResource(R.string.cal_checked)
    val notCheckedLabel = stringResource(R.string.cal_not_checked)
    val taskCheckboxLabel = stringResource(R.string.cal_checkbox_for_task, task.title)
    AgendaRow(
        title = task.title,
        color = color,
        time = time,
        subtitle = task.category,
        modifier = modifier,
        variant = AgendaRowVariant.Card,
        onClick = onClick,
        onLongClick = onLongClick,
        onDragEnd = onDragEnd,
        trailingDescription = if (task.done) completedLabel else openLabel,
        struck = task.closed,
        trailing = {
            val checkboxPressModifier = if (onCheckedChange != null) {
                Modifier.calinoPressable(role = Role.Checkbox) { onCheckedChange(!task.closed) }
            } else {
                Modifier
            }
            // Wide for the thumb, but no taller than the rail: a square 44dp
            // touch target was the tallest thing in the row and pushed every
            // task card a third taller than the event cards beside it. The
            // whole card is tappable anyway, so the checkbox only needs to be
            // comfortably hittable, not the row's height driver.
            Box(
                Modifier
                    .size(width = 44.dp, height = 30.dp)
                    .then(checkboxPressModifier)
                    .semantics {
                        contentDescription = taskCheckboxLabel
                        stateDescription = if (task.done) checkedLabel else notCheckedLabel
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (task.cancelled) androidx.compose.material3.Icon(CalinoIcons.Cancelled, stringResource(R.string.task_cancelled), Modifier.size(19.dp), tint = CalinoColors.Ink3) else TaskCheckbox(task.done, color, Modifier.size(19.dp), circular = true)
            }
        },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AgendaRow(
    task: CalTask,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    compact: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onDragEnd: ((Offset) -> Unit)? = null,
    checkboxTouchSize: androidx.compose.ui.unit.Dp? = null,
) {
    val color = eventColor(task.color)
    val stripeColor = priorityStripeColor(task.priority)
    val dateFormat = localizedDateFormatter("MMM d")
    val priorityDescription = localizedPriorityLabel(task.priority)
    val checkboxDescription = stringResource(R.string.cal_checkbox_for_task, task.title)
    val checkedLabel = stringResource(R.string.cal_checked)
    val notCheckedLabel = stringResource(R.string.cal_not_checked)
    val completedLabel = stringResource(R.string.cal_completed)
    val openLabel = stringResource(R.string.cal_open)
    var dragOffsetY by remember(task.id) { mutableFloatStateOf(0f) }
    val description = buildString {
        append(if (!compact) task.due?.let { stringResource(R.string.cal_task_due_label, task.title, it.format(dateFormat)) } ?: task.title else task.title)
        task.category?.let { append(", ").append(it) }
        priorityDescription?.let { append(", ").append(it) }
    }
    val rowPressModifier = when {
        onClick != null && onLongClick != null -> Modifier.combinedClickable(
            interactionSource = null, indication = null, onClick = onClick, onLongClick = onLongClick,
        )
        onClick != null -> Modifier.calinoPressable(onClick = onClick)
        onLongClick != null -> Modifier.combinedClickable(
            interactionSource = null, indication = null, onClick = {}, onLongClick = onLongClick,
        )
        else -> Modifier
    }
    val rowInteraction = if (onDragEnd != null) {
        Modifier.calinoLongPressDrag(
            onClick = onClick,
            onLongPress = onLongClick,
            onDragStart = { dragOffsetY = 0f },
            onDrag = { amount -> dragOffsetY += amount.y },
            onDragEnd = { offset -> onDragEnd(offset); dragOffsetY = 0f },
            onDragCancel = { dragOffsetY = 0f },
        )
    } else {
        rowPressModifier
    }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = if (compact) 36.dp else 44.dp)
            .then(rowInteraction)
            .graphicsLayer { translationY = dragOffsetY }
            .zIndex(if (abs(dragOffsetY) > .5f) 1f else 0f)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                stateDescription = if (task.done) completedLabel else openLabel
            }
            .padding(horizontal = 8.dp, vertical = if (compact) 0.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (stripeColor != null) {
            Box(
                Modifier
                    .width(3.dp)
                    .height(if (compact) 28.dp else 34.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(stripeColor),
            )
            Spacer(Modifier.width(6.dp))
        }
        val checkboxPressModifier = if (onCheckedChange != null) {
            Modifier.calinoPressable(role = Role.Checkbox) { onCheckedChange(!task.closed) }
        } else {
            Modifier
        }
        Box(
            Modifier
                .size(checkboxTouchSize ?: if (compact) 36.dp else 44.dp)
                .then(checkboxPressModifier)
                .semantics {
                    contentDescription = checkboxDescription
                    stateDescription = if (task.done) checkedLabel else notCheckedLabel
                },
            contentAlignment = Alignment.Center,
        ) {
            if (task.cancelled) androidx.compose.material3.Icon(CalinoIcons.Cancelled, stringResource(R.string.task_cancelled), Modifier.size(21.dp), tint = CalinoColors.Ink3) else TaskCheckbox(task.done, color, Modifier.size(21.dp), circular = true)
        }
        if (compact) {
            Row(
                Modifier.weight(1f).padding(start = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    task.title,
                    Modifier.weight(1f),
                    fontSize = 15.sp,
                    lineHeight = 22.5.sp,
                    color = if (task.closed) CalinoColors.Ink3 else CalinoColors.Ink,
                    textDecoration = if (task.closed) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                task.category?.let {
                    Box(
                        Modifier
                            .padding(start = 8.dp)
                            .clip(CircleShape)
                            .background(eventTint(color, .14f))
                            .padding(horizontal = 7.dp, vertical = 1.dp),
                    ) {
                        Text(
                            it,
                            color = lerp(CalinoColors.Ink, color, .7f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        } else {
            Column(Modifier.weight(1f).padding(start = 5.dp)) {
                Text(
                    task.title,
                    fontSize = 15.sp,
                    lineHeight = 22.5.sp,
                    color = if (task.closed) CalinoColors.Ink3 else CalinoColors.Ink,
                    textDecoration = if (task.closed) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (task.due != null || task.category != null) {
                    Row(
                        modifier = Modifier.padding(top = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        task.due?.let { Text(it.format(dateFormat), color = CalinoColors.Ink3, fontSize = 12.sp, lineHeight = 18.sp) }
                        task.category?.let {
                            Box(
                                Modifier
                                    .clip(CircleShape)
                                    .background(eventTint(color, .14f))
                                    .padding(horizontal = 7.dp, vertical = 1.dp),
                            ) {
                                Text(it, color = lerp(CalinoColors.Ink, color, .7f), fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * The shared calendar header: menu, month title with year, an optional
 * secondary line, previous/next month, and a Today shortcut. Used by both the
 * zooming calendar and the agenda so their headers stay identical.
 */
@Composable
fun CalinoMonthHeading(
    day: LocalDate,
    onMonthYearClick: (() -> Unit)? = null,
    onOpenMenu: (() -> Unit)?,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    showToday: Boolean,
    subtitle: String? = null,
    // Replaces [subtitle] when the secondary line must follow a gesture per
    // frame rather than swap on a state change.
    subtitleContent: (@Composable () -> Unit)? = null,
    monthPagerState: PagerState? = null,
    monthForPage: ((Int) -> YearMonth)? = null,
    showNavigationArrows: Boolean = true,
    showTodayButton: Boolean = true,
    todayIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val previousMonthLabel = stringResource(R.string.cal_previous_month)
    val nextMonthLabel = stringResource(R.string.cal_next_month)
    val chooseMonthLabel = stringResource(R.string.cal_calendar_choose_month_year)
    val goToTodayLabel = stringResource(R.string.cal_go_to_today)
    val todayLabel = stringResource(R.string.cal_today)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        onOpenMenu?.let { MenuButton(onClick = it) }
        if (showNavigationArrows) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier.semantics { contentDescription = previousMonthLabel },
            ) { Icon(CalinoIcons.ChevronLeft, contentDescription = null, tint = CalinoColors.Ink2) }
        }
        // Compose centers the title's line box, but the display face has more
        // visual weight above its baseline. Nudge the complete month/year lockup
        // to the optical center of the surrounding 48dp controls.
        Column(
            Modifier.weight(1f).heightIn(min = 48.dp).padding(horizontal = 2.dp).offset(y = 2.dp)
                .then(if (onMonthYearClick != null) Modifier.clickable(
                    interactionSource = null,
                    indication = null,
                    onClick = onMonthYearClick,
                )
                    .semantics { contentDescription = chooseMonthLabel; role = Role.Button }
                else Modifier),
            verticalArrangement = Arrangement.Center,
        ) {
            if (monthPagerState != null && monthForPage != null) {
                val centerPage = monthPagerState.currentPage
                val headingFollowsPager by remember(monthPagerState, monthForPage) {
                    derivedStateOf {
                        val position = monthPagerState.currentPage +
                            monthPagerState.currentPageOffsetFraction
                        val firstPage = kotlin.math.floor(position).toInt()
                            .coerceIn(0, monthPagerState.pageCount - 1)
                        val secondPage = kotlin.math.ceil(position).toInt()
                            .coerceIn(0, monthPagerState.pageCount - 1)
                        monthForPage(firstPage) != monthForPage(secondPage)
                    }
                }
                // One wrap-height box for both states: a fixed-height slot
                // for the sliding labels and a bare label at rest measured
                // differently, so the title hopped up and back on each swipe.
                // The slot reaches fadeEdge past the title on each side and
                // fades there, so a label fades only once it slides into the
                // margin; the settled title never sits under the mask.
                val fadeEdge = 20.dp
                Box(
                    Modifier.fillMaxWidth()
                        .layout { measurable, constraints ->
                            val extra = (fadeEdge * 2).roundToPx()
                            val placeable = measurable.measure(
                                constraints.copy(
                                    minWidth = constraints.minWidth + extra,
                                    maxWidth = constraints.maxWidth + extra,
                                ),
                            )
                            layout(placeable.width - extra, placeable.height) {
                                placeable.place(-extra / 2, 0)
                            }
                        }
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            if (!headingFollowsPager) return@drawWithContent
                            val fade = fadeEdge.toPx().coerceAtMost(size.width / 2)
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0f to Color.Transparent,
                                    fade / size.width to Color.Black,
                                    1f - fade / size.width to Color.Black,
                                    1f to Color.Transparent,
                                ),
                                blendMode = BlendMode.DstIn,
                            )
                        }
                        .padding(horizontal = fadeEdge),
                ) {
                    if (headingFollowsPager) {
                        ((centerPage - 1).coerceAtLeast(0)..(centerPage + 1).coerceAtMost(monthPagerState.pageCount - 1)).forEach { page ->
                            MonthHeadingLabel(
                                month = monthForPage(page),
                                modifier = Modifier.fillMaxWidth().graphicsLayer {
                                    val distance = monthPagerState.getOffsetDistanceInPages(page)
                                    translationX = distance * size.width
                                    alpha = (1f - kotlin.math.abs(distance)).coerceIn(0f, 1f)
                                },
                            )
                        }
                    } else {
                        // A week pager can move without changing the represented
                        // month. Keep one title fixed in that case; sliding two
                        // identical labels reads as a month transition that never
                        // happened.
                        MonthHeadingLabel(monthForPage(centerPage))
                    }
                }
            } else {
                AnimatedContent(
                    targetState = YearMonth.from(day),
                    transitionSpec = {
                        val direction = if (targetState.isAfter(initialState)) 1 else -1
                        slideInHorizontally(tween(190)) { direction * it / 4 } + fadeIn(tween(150)) togetherWith
                            slideOutHorizontally(tween(150)) { -direction * it / 4 } + fadeOut(tween(110))
                    },
                    label = "month heading",
                ) { month -> MonthHeadingLabel(month) }
            }
            if (subtitleContent != null) {
                subtitleContent()
            } else if (subtitle != null) {
                AnimatedContent(
                    targetState = subtitle,
                    transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                    label = "week heading",
                ) { line ->
                    Text(line, style = CalinoTypography.labelSmall, color = CalinoColors.Ink3, modifier = Modifier.padding(top = 1.dp))
                }
            }
        }
        CalendarSyncBadge()
        if (showTodayButton) {
            val todayAlpha by animateFloatAsState(
                targetValue = if (showToday) 1f else 0f,
                animationSpec = tween(CalinoMotion.SurfaceFadeMillis),
                label = "today shortcut opacity",
            )
            val todayModifier = Modifier
                .graphicsLayer { alpha = todayAlpha }
                .then(
                    if (showToday) {
                        Modifier.semantics { contentDescription = goToTodayLabel }
                    } else {
                        Modifier.clearAndSetSemantics { }
                    },
                )
            if (todayIcon != null) {
                IconButton(onClick = onToday, enabled = showToday, modifier = todayModifier) {
                    Icon(todayIcon, contentDescription = null, tint = CalinoColors.Accent, modifier = Modifier.size(20.dp))
                }
            } else {
                TextButton(onClick = onToday, enabled = showToday, modifier = todayModifier) {
                    Text(todayLabel, color = CalinoColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        trailingContent?.invoke()
        if (showNavigationArrows) {
            IconButton(
                onClick = onNextMonth,
                modifier = Modifier.semantics { contentDescription = nextMonthLabel },
            ) { Icon(CalinoIcons.ChevronRight, contentDescription = null, tint = CalinoColors.Ink2) }
        }
    }
    Box(
        Modifier.fillMaxWidth().height(2.dp).padding(horizontal = 16.dp)
            .background(CalinoColors.Accent.copy(alpha = .22f)),
    )
}

/**
 * The quiet sync marker every calendar heading carries.
 *
 * `snapshot.sync` used to be rendered only under Calendars, so a failed
 * refresh was invisible from the month, range, day or agenda view and a cache
 * from yesterday looked exactly like a read from a moment ago. This is the
 * smallest honest correction: nothing at all while the calendar is current,
 * and a single dot -- opening the screen that can explain and retry --  when
 * it is not. It lives in the shared heading rather than in each surface so
 * there is one marker, in one place, that cannot drift between views.
 */
@Composable
fun CalendarSyncBadge(modifier: Modifier = Modifier) {
    val status = LocalCalinoSync.current
    val now = LocalCalinoNow.current
    val zone = remember { ZoneId.systemDefault() }
    // Recomputed as the clock ticks, which is what lets a calendar left open
    // cross into "stale" on its own rather than at the next interaction.
    val badge = remember(status.state, status.writes, now, zone) {
        syncBadgeFor(status.state, now.dateTime.atZone(zone).toInstant(), writes = status.writes)
    }
    val description = when (badge) {
        SyncBadge.None -> null
        SyncBadge.Refreshing -> stringResource(R.string.cal_sync_refreshing)
        SyncBadge.Stale -> stringResource(R.string.cal_sync_stale)
        SyncBadge.Incomplete -> stringResource(R.string.cal_sync_incomplete)
        SyncBadge.Failed -> stringResource(R.string.cal_sync_failed)
        SyncBadge.WritesWaiting -> pluralStringResource(R.plurals.cal_sync_waiting, status.writes.waiting, status.writes.waiting)
        SyncBadge.WritesFailed -> pluralStringResource(R.plurals.cal_sync_could_not_sync, status.writes.needsAttention, status.writes.needsAttention)
    }
    // Fade and widen rather than appear: the heading must not jump a month
    // title sideways the instant a refresh starts.
    AnimatedVisibility(
        visible = description != null,
        enter = fadeIn(tween(CalinoMotion.SurfaceFadeMillis)) +
            expandHorizontally(tween(CalinoMotion.SurfaceFadeMillis), clip = false),
        exit = fadeOut(tween(CalinoMotion.ContentExitMillis)) +
            shrinkHorizontally(tween(CalinoMotion.ContentExitMillis), clip = false),
        modifier = modifier,
    ) {
        // The last non-null description keeps the exit animation readable
        // instead of blanking its label halfway out.
        val shown = remember { mutableStateOf(description) }
        if (description != null) shown.value = description
        val settled = shown.value.orEmpty()
        val tint by animateColorAsState(
            targetValue = when (badge) {
                SyncBadge.Failed, SyncBadge.Incomplete, SyncBadge.WritesFailed -> CalinoColors.Rose
                SyncBadge.WritesWaiting -> CalinoColors.Amber
                else -> CalinoColors.Ink3
            },
            animationSpec = tween(CalinoMotion.SurfaceFadeMillis),
            label = "sync badge tint",
        )
        // The heading is already three controls and a display-face month/year
        // lockup wide; a fourth 44dp slot wrapped "2026" onto its own line on a
        // narrow phone. So the marker *occupies* a narrow slot and keeps its
        // 44dp touch lane by overflowing it -- Row does not clip, and hit
        // testing uses the node's own bounds. The overflow leans into the
        // title, which is not clickable, rather than into the next chevron.
        Box(Modifier.width(SyncBadgeSlotWidth), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .requiredSize(44.dp)
                .clip(CircleShape)
                .calinoPressable(onClick = status.onOpenDetail)
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription = settled
                    // Quiet: it announces itself when it changes, and is not a
                    // focus trap when it does not.
                    liveRegion = LiveRegionMode.Polite
                },
            contentAlignment = Alignment.Center,
        ) {
            if (badge == SyncBadge.Refreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(13.dp),
                    strokeWidth = 1.5.dp,
                    color = tint,
                )
            } else {
                Box(Modifier.size(7.dp).clip(CircleShape).background(tint))
            }
        }
        }
    }
}

/** The layout width the marker costs the heading, as against its touch lane. */
private val SyncBadgeSlotWidth = 26.dp

@Composable
private fun MonthHeadingLabel(month: YearMonth, modifier: Modifier = Modifier) {
    val locale = LocalCalinoLocale
    Row(modifier, verticalAlignment = Alignment.Bottom) {
        // The month name yields the space, not the year: a long name may
        // ellipsize, but "2026" must never break across two lines.
        Text(
            month.month.getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.uppercase(locale) },
            style = CalinoTypography.titleLarge.copy(fontSize = 27.sp, lineHeight = 30.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Text(
            month.year.toString(),
            style = CalinoTypography.bodyMedium,
            color = CalinoColors.Ink3,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(start = 7.dp, bottom = 4.dp),
        )
    }
}

@Composable
fun DayGroupHeader(day: LocalDate, isToday: Boolean = false, eventCount: Int? = null, modifier: Modifier = Modifier, empty: Boolean = false) {
    // Hoisted: a draw scope cannot read the palette's composition local.
    val hairline = CalinoColors.Line2
    val locale = LocalCalinoLocale
    val dayFormat = localizedDateFormatter("EEEE, MMMM d")
    val dayLabel = day.format(dayFormat).let { if (isToday) stringResource(R.string.cal_day_date_today, it) else it }
    val description = when {
        empty -> stringResource(R.string.cal_day_empty, dayLabel)
        eventCount != null -> pluralStringResource(R.plurals.cal_day_event_count, eventCount, dayLabel, eventCount)
        else -> dayLabel
    }
    val todayCaps = stringResource(R.string.cal_today_caps)
    val nothingScheduled = stringResource(R.string.cal_nothing_scheduled)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .drawBehind {
                val y = size.height - 1.dp.toPx()
                drawLine(hairline, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1.dp.toPx())
            }
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(58.dp)) {
            Text(
                if (isToday) todayCaps else day.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).uppercase(locale),
                color = if (isToday) CalinoColors.Accent else CalinoColors.Ink3,
                fontFamily = Mono,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(day.dayOfMonth.toString(), fontFamily = CalinoTypography.titleMedium.fontFamily, color = CalinoColors.Ink, fontSize = 27.sp, lineHeight = 27.sp)
        }
        if (empty) Text(nothingScheduled, color = CalinoColors.Ink3, fontSize = 13.sp, lineHeight = 19.5.sp, fontStyle = FontStyle.Italic)
        else eventCount?.let { Text(it.toString(), color = CalinoColors.Ink3, fontFamily = Mono, fontSize = 11.sp, lineHeight = 13.sp) }
    }
}

@Composable
fun TaskRow(
    task: CalTask,
    modifier: Modifier = Modifier,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    compact: Boolean = false,
    onDragEnd: ((Offset) -> Unit)? = null,
) = AgendaRow(task, modifier, onClick, onCheckedChange, compact, onLongClick, onDragEnd)

/**
 * Shared compact choice control for the mobile surfaces.
 *
 * Every mutually-exclusive text picker in the app goes through here rather than
 * building its own row of highlighted boxes: the geometry lives in
 * [CalinoSegmented] and the sliding indicator is the thing a hand-rolled
 * lookalike always leaves out, which is what made them read as different
 * controls.
 *
 * The outer lane is a compact touch target; the painted track is shorter.
 * Width is bounded by [maxControlWidth] and the parent's available width, so equal
 * option lanes never force a sibling label into a one-character column.
 */
@Composable
fun CompactSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    semanticLabel: String? = null,
    maxControlWidth: androidx.compose.ui.unit.Dp = 360.dp,
) {
    if (options.isEmpty()) return

    val safeSelected = selectedIndex.coerceIn(0, options.lastIndex)
    val trackShape = RoundedCornerShape(CalinoSegmented.TrackRadius)
    val segmentShape = RoundedCornerShape(CalinoSegmented.SegmentRadius)
    val touchLaneHeight = CalinoSegmented.LaneHeight
    val trackHeight = CalinoSegmented.TrackHeight
    val horizontalPadding = CalinoSegmented.Inset
    val gap = CalinoSegmented.Inset

    BoxWithConstraints(
        modifier = Modifier
            .widthIn(max = maxControlWidth)
            .then(modifier)
            .height(touchLaneHeight)
            .selectableGroup(),
    ) {
        val availableWidth = (maxWidth - horizontalPadding * 2 - gap * (options.size - 1))
            .coerceAtLeast(0.dp)
        val segmentWidth = availableWidth / options.size
        val indicatorOffset by animateDpAsState(
            targetValue = (segmentWidth + gap) * safeSelected,
            animationSpec = CalinoMotion.expressiveSpatial(),
            label = "segmented selection position",
        )

        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(trackHeight)
                .clip(trackShape)
                .background(CalinoColors.Ink.copy(alpha = .05f)),
        )
        // CenterStart centres it in the lane, so taking the gutter off the
        // height is all that is needed to inset it top and bottom the same
        // amount the horizontal padding insets it left and right.
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = horizontalPadding)
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .height(trackHeight - horizontalPadding * 2)
                .clip(segmentShape)
                .background(CalinoColors.Panel)
                .border(1.dp, CalinoColors.Line, segmentShape),
        )
        Row(
            Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, option ->
                val active = index == safeSelected
                val optionDescription = semanticLabel?.let { stringResource(R.string.cal_segmented_option, it, option) } ?: option
                val labelColor by animateColorAsState(
                    targetValue = if (active) CalinoColors.Ink else CalinoColors.Ink2,
                    animationSpec = tween(CalinoMotion.FadeThroughMillis),
                    label = "segmented label color $index",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(segmentShape)
                        .selectable(
                            selected = active,
                            // No ripple, as everywhere else in the app: the
                            // indicator sliding under the finger is the
                            // feedback, and a grey slab flashing over the
                            // whole segment lane on the way there reads as a
                            // second, louder control answering the tap.
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.RadioButton,
                            onClick = { onSelected(index) },
                        )
                        .semantics(mergeDescendants = true) {
                            contentDescription = optionDescription
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        style = CalinoTypography.labelMedium,
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** Backwards-compatible name retained for existing previews and callers. */
@Composable
fun SegmentedControl(options: List<String>, selectedIndex: Int, onSelected: (Int) -> Unit, modifier: Modifier = Modifier) {
    CompactSegmentedControl(
        options = options,
        selectedIndex = selectedIndex,
        onSelected = onSelected,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun SectionLabel(text: String, count: Int? = null, modifier: Modifier = Modifier) {
    val locale = LocalCalinoLocale
    Row(
        modifier.fillMaxWidth().heightIn(min = 28.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Text(text.uppercase(locale), color = CalinoColors.Ink3, fontFamily = Mono, fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Spacer(Modifier.weight(1f).height(1.dp).background(CalinoColors.Line2))
        count?.let { Text(it.toString(), color = CalinoColors.Ink3, fontFamily = Mono, fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.SemiBold) }
    }
}

/**
 * The floating pill's own material: a blurred patch of whatever was recorded
 * behind it, then a translucent ink wash. Both the root add pill
 * and a modal's action pill draw themselves with this, because they are meant
 * to be the same object -- a pill that turned opaque on entering a card would
 * announce itself as a different one.
 *
 * The caller records [backdrop]; the pill must be a sibling of that recording,
 * never a child, or the layer would recurse into itself.
 */
@Composable
private fun Modifier.floatingPillSurface(
    backdrop: GraphicsLayer?,
    backdropOrigin: () -> Offset,
    backdropBase: Color? = null,
): Modifier {
    val blurred = rememberGraphicsLayer()
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    var origin by remember { mutableStateOf(Offset.Zero) }
    // Hoisted: a draw scope cannot read the palette's composition local.
    val fill = CalinoColors.FloatFill
    val fillAlpha = CalinoColors.FloatFillAlpha
    return this
        .onGloballyPositioned { origin = it.positionInRoot() }
        .drawBehind {
            // A modal layer contains the moving card but deliberately omits
            // the scrim. Give its transparent area the undimmed surface the
            // root pill was sampling; the card naturally paints over it as
            // it arrives behind the morphing pill.
            backdropBase?.let { drawRect(it) }
            // A newly published modal layer exists before it has recorded its
            // first frame. Blurring that empty layer produces a dark flash at
            // the collapsed end of the pill morph; use the transparent
            // fallback until there is real backdrop content to sample.
            if (backdrop != null && backdrop.size != IntSize.Zero && canBlur) {
                blurred.renderEffect = BlurEffect(24f, 24f, TileMode.Clamp)
                val offset = origin - backdropOrigin()
                blurred.record {
                    translate(-offset.x, -offset.y) { drawLayer(backdrop) }
                }
                drawLayer(blurred)
                // Let the blurred backdrop show through the translucent ink.
                drawRect(fill.copy(alpha = fillAlpha))
            } else {
                // The backdrop is deliberately unavailable for the brief
                // root/modal ownership handoff (and blur is unavailable
                // before API 31). Keep the wash at the same opacity so those
                // frames do not flash darker than the surrounding glass.
                drawRect(fill.copy(alpha = fillAlpha))
            }
        }
}

/**
 * The floating add affordance. A horizontal drag on the pill moves between the
 * main views, so the destination can be changed without opening the sidebar;
 * [canSwipe] lets the host refuse a direction at the ends of the row, where the
 * pill springs back instead of committing.
 *
 * The drag used to be a blind commit: nothing said where releasing would land
 * until it already had. [destinationLabel] names the view a direction leads to
 * and a chip carrying that name is revealed from under the pill as it travels,
 * filling in once the drag is past the commit threshold.
 */
/**
 * The leading text two pill labels agree on, cut back to a word boundary so a
 * day that happens to start with the same letter as the one it replaces does
 * not leave half a word behind while the rest of it moves.
 */
private fun sharedLabelPrefix(from: String, to: String): String {
    var shared = 0
    while (shared < minOf(from.length, to.length) && from[shared] == to[shared]) shared++
    if (shared == from.length && shared == to.length) return ""
    val boundary = from.lastIndexOf(' ', (shared - 1).coerceAtLeast(0))
    // Ends in a non-breaking space: an ordinary one is trimmed at the end of a
    // line and at the start of the next Text, either way closing the gap and
    // leaving the pill reading "Add onMon, 18 May".
    return if (boundary <= 0) "" else from.substring(0, boundary) + '\u00A0'
}

/**
 * The two days a swipe is between -- the earlier and the later, always in that
 * order -- drawn in one place and moved by the finger.
 * [progress] is where the pager is between them, 0 to 1, so the pair needs no
 * notion of direction: forward raises it, backward lowers it, and a page
 * boundary is just the point where it wraps and the days it names move on by
 * one. They travel a full width apart, so the one being left is always exactly
 * one label clear of the one arriving: the pair reads as a strip of text being
 * pulled through the pill rather than as two labels sharing a spot.
 *
 * Neither fades. What hides a date is the box's own edge, and that edge is a
 * short gradient rather than a cut -- a hard clip chops the text mid-letter,
 * which is the one moment in the move that looks like a rendering artefact
 * instead of a shape. The softening comes and goes with the swipe: at rest, at
 * either end, no date is near an edge and there is nothing to soften.
 *
 * The width is part of the move too. Measured to the wider of the two, the
 * pill holds the old day's width for the whole gesture and then snaps to the
 * new one when the preview clears -- a growing pill that animates and a
 * shrinking pill that jumps. Interpolated here, the shape travels with the
 * text in both directions, and there is nothing left to animate at the end.
 */
@Composable
private fun PillLabelSwipePair(
    departing: String,
    arriving: String,
    progress: () -> Float,
) {
    val edge = with(LocalDensity.current) { PillLabelEdgeFade.toPx() }
    val gap = with(LocalDensity.current) { PillLabelSwipeGap.toPx() }
    Layout(
        modifier = Modifier
            // The gradient is painted over the content with DstIn, which needs
            // the content in a layer of its own to punch holes in.
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .clipToBounds()
            .drawWithContent {
                drawContent()
                val travelled = progress().coerceIn(0f, 1f)
                // Widest halfway through, nothing at either end.
                val soften = edge * (1f - abs(2f * travelled - 1f))
                if (soften < .5f || size.width <= 0f) return@drawWithContent
                val span = (soften / size.width).coerceIn(0f, .5f)
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.Transparent,
                        span to Color.Black,
                        1f - span to Color.Black,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
        content = {
            PillLabelText(departing)
            PillLabelText(arriving)
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0)
        val outgoing = measurables[0].measure(loose)
        val incoming = measurables[1].measure(loose)
        // Read in the measure pass, so the width is remeasured on the frames
        // the finger moves rather than animated after it has stopped.
        val travelled = progress().coerceIn(0f, 1f)
        val width = (outgoing.width + (incoming.width - outgoing.width) * travelled)
            .roundToInt()
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = maxOf(outgoing.height, incoming.height)
        // A gap between the two, so the swap never reads as one date running
        // into the other. Without it they arrive shoulder to shoulder in a
        // window only one date wide, and the halfway point is two half-dates
        // spelling a word that is in neither of them.
        val span = width + gap
        // One direction only, and no special case at either end: the pair
        // always runs the earlier day out to the left as the later one comes
        // in from the right. A backward swipe is the same picture read from
        // the other end -- it lowers the position rather than raising it.
        layout(width, height) {
            outgoing.place((-travelled * span).roundToInt(), (height - outgoing.height) / 2)
            incoming.place(((1f - travelled) * span).roundToInt(), (height - incoming.height) / 2)
        }
    }
}

/**
 * What the pill's label row is showing, and whether a live swipe is moving it.
 * [previewing] is part of the state rather than a flag read alongside it so
 * that [AnimatedContent]'s transitionSpec, which sees the outgoing and the
 * incoming state, can tell a gesture starting from a gesture ending from a
 * plain relabel -- each of which wants a different transition, or none.
 */
private data class PillLabelState(
    val save: PillSaveState,
    val kind: PillWriteKind,
    val text: String,
    val previewing: Boolean,
    /** What an undo offer standing in the lane names, or null when none is. */
    val undo: String? = null,
    val confirming: Boolean = false,
    val directional: Boolean = false,
)

/** The add pill's own text style, shared by the label and its swipe pair. */
@Composable
private fun PillLabelText(text: String, modifier: Modifier = Modifier) {
    val addOnPrefix = stringResource(R.string.cal_add_on_prefix)
    Text(
        // The plus already says "add"; the pill shows only the day. The
        // label keeps the words for the pill's spoken description.
        text.removePrefix(addOnPrefix),
        modifier = modifier,
        color = CalinoColors.OnFloat,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * How wide the swipe pair's edges dissolve over. Enough that a date leaves by
 * softening rather than by being cut, short enough that the label is legible
 * for all but the moment it spends crossing.
 */
private val PillLabelEdgeFade = 22.dp

/** How far apart the two dates ride, past the width of the label itself. */
private val PillLabelSwipeGap = 18.dp

@Composable
fun AddPill(
    label: String,
    modifier: Modifier = Modifier,
    /** Direction for a settled label change: positive enters from below, negative from above. */
    labelSlideDirection: Int = 0,
    /**
     * The two labels a live swipe has the pill between, drawn as one strip and
     * positioned by [swipeTravel]. Null whenever the plain [label] is the
     * whole truth. Neither is privileged: at the halfway point of a swipe the
     * pair swaps and the drawing is unchanged.
     */
    swipeLabels: Pair<String, String>? = null,
    /**
     * Where between them it sits, signed. Read every frame from the measure
     * and draw scopes. A lambda, not a value: this changes on every frame of a
     * drag and must not recompose the pill or its host to do so.
     */
    swipeTravel: () -> Float = { 0f },
    backdrop: GraphicsLayer? = null,
    backdropOrigin: () -> Offset = { Offset.Zero },
    canSwipe: (Int) -> Boolean = { false },
    destinationLabel: (Int) -> String? = { null },
    onSwipe: (Int) -> Unit = {},
    onSearch: () -> Unit = {},
    /**
     * The views the pill's menu offers, in pager order. Empty keeps the
     * swipe-only pill: no view button, no menu, no dock.
     */
    routes: List<PillRoute> = emptyList(),
    /** Which shape the pill is in. Owned by the host so Back and the scrim can close it. */
    mode: AddPillMode = AddPillMode.Rest,
    onModeChange: (AddPillMode) -> Unit = {},
    /** Index into [routes] of a view picked from the menu or the dock. */
    onNavigate: (Int) -> Unit = {},
    /** A record type picked from the dock's add row. */
    onCreate: (AddPillCreate) -> Unit = {},
    /** A rightward swipe on the dock: the sidebar it leads to sits on that side. */
    onOpenSidebar: () -> Unit = {},
    confirmationActive: Boolean = false,
    confirmationLabel: String? = null,
    onConfirmationExpired: () -> Unit = {},
    onConfirmed: () -> Unit = {},
    onClick: () -> Unit,
) {
    val resolvedConfirmationLabel = confirmationLabel ?: stringResource(R.string.cal_are_you_sure)
    val searchLabel = stringResource(R.string.cal_search)
    val undoLabel = stringResource(R.string.cal_undo)
    val savingLabel = stringResource(R.string.cal_saving)
    val savedLabel = stringResource(R.string.cal_saved)
    val removingLabel = stringResource(R.string.cal_removing)
    val removedLabel = stringResource(R.string.cal_removed)
    val confirmDeleteEventLabel = stringResource(R.string.cal_confirm_delete_event)
    val swipeUpViewsDescription = stringResource(R.string.cal_swipe_up_views, label)
    val swipeUpSearchDescription = stringResource(R.string.cal_swipe_up_search, label)
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var suppressClickAfterDrag by remember { mutableStateOf(false) }
    val tour = calino.malinov.ski.state.LocalCalinoTour.current
    val currentOnSwipe by rememberUpdatedState(onSwipe)
    val currentCanSwipe by rememberUpdatedState(canSwipe)
    val currentDestinationLabel by rememberUpdatedState(destinationLabel)
    val currentOnSearch by rememberUpdatedState(onSearch)
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnConfirmationExpired by rememberUpdatedState(onConfirmationExpired)
    val currentOnConfirmed by rememberUpdatedState(onConfirmed)
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    // A modal pill takes over this lane and has to start from the shape the
    // person just tapped, which only the real pill can measure.
    val lane = LocalCalinoPillLane.current
    // The pill reports on the record it started: the border traces while the
    // write is in flight, then closes once in green and the label holds
    // "Saved" for a beat. Nothing new appears above the lane to say so.
    val saveState = lane.saveState
    val writeKind = lane.writeKind
    val laneUndo = lane.undo
    val currentOnUndo by rememberUpdatedState(laneUndo?.onUndo)
    // swipeLabels names both days even at rest, where they're the same day
    // twice -- only a live drag actually makes them differ, and that's the
    // hand-on-the-pill case an undo offer has to yield to.
    val swipePreviewing = swipeLabels != null && swipeLabels.first != swipeLabels.second
    // An undo offer only takes the label over when nothing else already
    // owns it: a deliberate save narrates its own outcome, a live swipe or
    // an armed delete confirmation is the person's hand still on the pill.
    val undoActive = laneUndo != null && saveState == PillSaveState.Idle &&
        !confirmationActive && !swipePreviewing
    val saveTrace = rememberPillSaveTrace()
    val deleteCountdown = remember { Animatable(0f) }
    // The offer's own window, started from its actual deadline instead of
    // animated beside it, so it cannot drift from the clock that withdraws the
    // offer (a second timer here is how the two would disagree). A finite drain
    // rather than a frame-by-frame poll of the clock: a loop that never ends
    // leaves the composition permanently "busy", so anything waiting for the
    // screen to settle -- the device tests, a screenshot pass -- waits out the
    // whole ten seconds with the pill frozen in the middle of its own frame.
    val undoDrain = remember { Animatable(1f) }
    LaunchedEffect(laneUndo, undoActive) {
        val offer = laneUndo
        if (offer == null || !undoActive) {
            undoDrain.snapTo(1f)
            return@LaunchedEffect
        }
        // Nothing draws the ring for an untimed offer (the tour's question), and
        // a drain nobody sees would keep the composition busy for its whole
        // window -- the thing the finite drain exists to avoid.
        if (!offer.timed) {
            undoDrain.snapTo(1f)
            return@LaunchedEffect
        }
        val left = offer.remaining().coerceIn(0f, 1f)
        undoDrain.snapTo(left)
        undoDrain.animateTo(0f, tween((left * UndoHoldMillis).toInt().coerceAtLeast(1), easing = LinearEasing))
    }
    val currentUndoActive by rememberUpdatedState(undoActive)
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(confirmationActive) {
        deleteCountdown.snapTo(0f)
        if (confirmationActive) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            deleteCountdown.animateTo(1f, tween(PillDeleteConfirmationMillis, easing = LinearEasing))
            currentOnConfirmationExpired()
        }
    }
    val commitPx = with(density) { 56.dp.toPx() }

    // -- Menu pill -------------------------------------------------------
    // The view button, its menu and its dock. Gesture ownership: the view
    // button's tap, scrub and hold, and the open menu's swipe-down, are all
    // read by one pointer handler on the pill itself (Initial pass, so the
    // menu rows under a scrubbing finger never see it); the label segment
    // keeps its own tap and drag handlers exactly as before.
    val menuEnabled = routes.isNotEmpty()
    val currentRouteGlyph = routes.firstOrNull { it.current }?.icon ?: CalinoIcons.Calendar
    val currentRoutes by rememberUpdatedState(routes)
    val currentMode by rememberUpdatedState(mode)
    val currentOnModeChange by rememberUpdatedState(onModeChange)
    val currentOnNavigate by rememberUpdatedState(onNavigate)
    val currentOnCreate by rememberUpdatedState(onCreate)
    val currentOnOpenSidebar by rememberUpdatedState(onOpenSidebar)
    // The dock's own sideways lean toward the sidebar. Separate from dragX so
    // the rest face's view-swipe chip never reads it as a route preview.
    var dockDragX by remember { mutableFloatStateOf(0f) }
    // Anything the pill is already narrating owns it; the view button waits.
    val menuInert = saveState != PillSaveState.Idle || confirmationActive || undoActive
    val currentMenuInert by rememberUpdatedState(menuInert)
    val currentLabelInert by rememberUpdatedState(confirmationActive || undoActive || saveState == PillSaveState.Saving)
    // Only the rest face can say "Are you sure?", "Saved" or offer Undo, so
    // while the pill is narrating one of those it steps out of the dock or
    // menu and returns once the narration ends.
    val shownMode = if (menuEnabled && !menuInert) mode else AddPillMode.Rest
    // How far the pill has grown into its menu: 0 is the rest face, 1 the
    // open list. The size, the corner and the crossfade are all read from
    // this one number, so a drag on the open menu shrinks the pill itself
    // under the finger and letting go continues the same move rather than
    // starting a second one.
    val menuOpen = remember { Animatable(0f) }
    // While a finger holds the open menu it owns the progress outright.
    var menuDrag by remember { mutableStateOf<Float?>(null) }
    // The finger's speed at release, in progress per second, so the
    // animation that takes over continues at the gesture's pace.
    var menuReleaseVelocity by remember { mutableFloatStateOf(0f) }
    val menuProgress = { menuDrag ?: menuOpen.value }
    val menuMetrics = remember { PillMenuMetrics() }
    val menuCorner = with(density) { PillMenuCorner.toPx() }
    // The corner follows the pill's live height: fully round at the rest
    // face's height, the menu's card corner at the menu's. Any measured size
    // in between gets the corner in between, with nothing tabulated.
    val pillShape = remember(menuCorner) {
        RoundedCornerShape(object : CornerSize {
            override fun toPx(shapeSize: Size, density: Density): Float {
                // Fully round in every shape but the menu, and the menu's
                // card corner in proportion to how far it has grown. Read
                // from the progress, not the height: the dock is taller
                // than the add pill and still wants round ends.
                val half = shapeSize.minDimension / 2f
                val t = menuProgress().coerceIn(0f, 1f)
                return minOf(half, androidx.compose.ui.util.lerp(half, menuCorner, t))
            }
        })
    }
    var pillCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var viewButtonBounds by remember { mutableStateOf<Rect?>(null) }
    val menuItemBounds = remember { HashMap<Int, Rect>() }
    var scrubHot by remember { mutableStateOf<Int?>(null) }
    var viewPressed by remember { mutableStateOf(false) }
    val scrubStartPx = with(density) { PillScrubStart.toPx() }
    val dismissFlingPx = with(density) { 1200.dp.toPx() }
    val dockLeanPx = with(density) { 24.dp.toPx() }
    val dockOpenFlingPx = with(density) { 800.dp.toPx() }
    LaunchedEffect(shownMode) {
        if (shownMode != AddPillMode.Menu) menuItemBounds.clear()
        // Opening is a spatial arrival and takes the expressive spring's
        // small overshoot; closing settles into the rest face without one,
        // since a pill that dips below its own size reads as a glitch.
        val opening = shownMode == AddPillMode.Menu
        menuOpen.animateTo(
            if (opening) 1f else 0f,
            if (opening) CalinoMotion.expressiveSpatial() else CalinoMotion.standardSpatial(),
            initialVelocity = menuReleaseVelocity.also { menuReleaseVelocity = 0f },
        )
    }

    /** A menu row by key: [PillMenuSearchKey] or an index into [routes]. */
    fun pickMenuItem(key: Int) {
        currentOnModeChange(AddPillMode.Rest)
        when {
            key == PillMenuSearchKey -> currentOnSearch()
            currentRoutes.getOrNull(key)?.current == false -> currentOnNavigate(key)
        }
    }

    /** Hands a released menu drag back to the animation, from where the finger left it. */
    fun releaseMenuDrag(close: Boolean, velocity: Float) {
        val from = menuDrag ?: return
        scope.launch {
            menuOpen.snapTo(from)
            menuDrag = null
            if (close) {
                menuReleaseVelocity = velocity
                currentOnModeChange(AddPillMode.Rest)
            } else {
                menuOpen.animateTo(1f, CalinoMotion.gestureReturn(), initialVelocity = velocity)
            }
        }
    }

    suspend fun PointerInputScope.menuGestures() {
        val holdMillis = minOf(viewConfiguration.longPressTimeoutMillis, PillHoldMillis)
        val slop = viewConfiguration.touchSlop
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (currentMenuInert) return@awaitEachGesture
            fun toRoot(position: Offset) = pillCoordinates?.takeIf { it.isAttached }?.localToRoot(position)
            val downRoot = toRoot(down.position) ?: return@awaitEachGesture
            when (currentMode) {
                AddPillMode.Rest -> {
                    val button = viewButtonBounds
                    if (currentMenuInert || button == null) return@awaitEachGesture
                    // 0 = still undecided when the hold fires, 1 = tap,
                    // 2 = scrub up into the menu, 3 = wandered off: cancel.
                    var outcome = 0
                    if (!button.contains(downRoot)) {
                        // Elsewhere on the pill the label keeps its tap and
                        // its sideways swipe; only an upward drag is taken,
                        // claimed at slop so the label's drag never starts.
                        while (true) {
                            val change = awaitPointerEvent(PointerEventPass.Initial).changes
                                .firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                            if (!change.pressed) return@awaitEachGesture
                            val at = toRoot(change.position) ?: return@awaitEachGesture
                            val up = downRoot.y - at.y
                            val side = abs(at.x - downRoot.x)
                            if (up > slop && up > side) {
                                change.consume()
                                outcome = 2
                                break
                            }
                            if (side > slop || -up > slop) return@awaitEachGesture
                        }
                    } else {
                        down.consume()
                        viewPressed = true
                    }
                    if (outcome == 0) withTimeoutOrNull(holdMillis) {
                        while (true) {
                            val change = awaitPointerEvent(PointerEventPass.Initial).changes
                                .firstOrNull { it.id == down.id }
                            if (change == null) { outcome = 3; break }
                            change.consume()
                            if (!change.pressed) { outcome = 1; break }
                            val at = toRoot(change.position) ?: downRoot
                            if (downRoot.y - at.y > scrubStartPx) { outcome = 2; break }
                            if (abs(at.x - downRoot.x) > slop * 2 || at.y - downRoot.y > slop * 2) { outcome = 3; break }
                        }
                    }
                    viewPressed = false
                    when (outcome) {
                        1 -> currentOnModeChange(AddPillMode.Menu)
                        0, 2 -> {
                            val scrub = outcome == 2
                            if (scrub) {
                                tour.report(calino.malinov.ski.state.TourEvent.PillSwipedUp)
                                currentOnModeChange(AddPillMode.Menu)
                            } else {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                tour.report(calino.malinov.ski.state.TourEvent.PillModeSwitched)
                                currentOnModeChange(AddPillMode.Dock)
                            }
                            // Keep the rest of this finger: in a scrub it
                            // picks a row; after a hold it must not land a
                            // tap on whichever dock icon it lifts over.
                            while (true) {
                                val change = awaitPointerEvent(PointerEventPass.Initial).changes
                                    .firstOrNull { it.id == down.id } ?: break
                                change.consume()
                                if (scrub) {
                                    val at = toRoot(change.position)
                                    val hot = at?.let { point -> menuItemBounds.entries.firstOrNull { it.value.contains(point) }?.key }
                                    if (hot != scrubHot && hot != null) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scrubHot = hot
                                }
                                if (!change.pressed) break
                            }
                            val picked = scrubHot
                            scrubHot = null
                            // Released over nothing: the menu stays open to tap.
                            if (scrub && picked != null) pickMenuItem(picked)
                        }
                        else -> Unit
                    }
                }
                AddPillMode.Menu -> {
                    // Swipe down anywhere on the open menu to fold it back
                    // into the pill. The pill's top edge stays under the
                    // finger: the drag is spent shrinking the menu toward
                    // the rest face, not moving the menu as a card. Only a
                    // downward drag past slop is taken; a tap stays with the
                    // row under it.
                    val velocity = VelocityTracker()
                    var dragging = false
                    val start = menuProgress()
                    // A menu that can still scroll up spends the drag on that, as a sheet would.
                    val canFold = menuMetrics.scroll?.canScrollBackward != true
                    while (true) {
                        val change = awaitPointerEvent(PointerEventPass.Initial).changes
                            .firstOrNull { it.id == down.id } ?: break
                        val at = toRoot(change.position) ?: break
                        velocity.addPosition(change.uptimeMillis, at)
                        val dy = at.y - downRoot.y
                        if (!dragging && canFold && dy > slop && dy > abs(at.x - downRoot.x)) dragging = true
                        if (dragging) {
                            change.consume()
                            val travel = (menuMetrics.menuHeight - menuMetrics.restHeight).coerceAtLeast(1f)
                            menuDrag = (start - (dy - slop) / travel).coerceIn(0f, 1f)
                        }
                        if (!change.pressed) break
                    }
                    if (dragging) {
                        val fling = velocity.calculateVelocity().y
                        val shown = menuDrag ?: 1f
                        // Folded a third of the way is a decision, as with a
                        // sheet; a flick up keeps it open regardless.
                        val travel = (menuMetrics.menuHeight - menuMetrics.restHeight).coerceAtLeast(1f)
                        releaseMenuDrag(
                            close = fling >= dismissFlingPx || (shown < .7f && fling > -dismissFlingPx),
                            velocity = -fling / travel,
                        )
                    }
                }
                AddPillMode.Dock -> {
                    // The dock is a resting shape, not a menu, so the way
                    // out is the way in: hold it. A tap is left to the icon
                    // under it; only a hold that stays put is taken. A drag
                    // to the right is the other exception: it pulls the
                    // sidebar out from the side it lives on.
                    var held = true
                    var swiping = false
                    val velocity = VelocityTracker()
                    withTimeoutOrNull(holdMillis) {
                        while (true) {
                            val change = awaitPointerEvent(PointerEventPass.Initial).changes
                                .firstOrNull { it.id == down.id }
                            val at = change?.let { toRoot(it.position) }
                            if (change == null || !change.pressed || at == null) {
                                held = false
                                break
                            }
                            velocity.addPosition(change.uptimeMillis, at)
                            val moved = at - downRoot
                            if (moved.x > slop && moved.x > abs(moved.y)) {
                                change.consume()
                                held = false
                                swiping = true
                                break
                            }
                            if (moved.getDistance() > slop) {
                                held = false
                                break
                            }
                        }
                    }
                    if (swiping) {
                        // The pill leans after the finger, damped, so the
                        // gesture reads as pulling rather than moving it.
                        var travel = 0f
                        while (true) {
                            val change = awaitPointerEvent(PointerEventPass.Initial).changes
                                .firstOrNull { it.id == down.id } ?: break
                            change.consume()
                            toRoot(change.position)?.let { at ->
                                velocity.addPosition(change.uptimeMillis, at)
                                travel = at.x - downRoot.x - slop
                                dockDragX = (travel * .3f).coerceIn(0f, dockLeanPx)
                            }
                            if (!change.pressed) break
                        }
                        val fling = velocity.calculateVelocity().x
                        if (travel >= commitPx || fling >= dockOpenFlingPx) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentOnOpenSidebar()
                        }
                        scope.launch {
                            animate(dockDragX, 0f, animationSpec = CalinoMotion.gestureReturn()) { value, _ -> dockDragX = value }
                        }
                    } else if (held) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        tour.report(calino.malinov.ski.state.TourEvent.PillModeSwitched)
                        currentOnModeChange(AddPillMode.Rest)
                        // Swallow the rest so the release is not a tap on an icon.
                        while (true) {
                            val change = awaitPointerEvent(PointerEventPass.Initial).changes
                                .firstOrNull { it.id == down.id } ?: break
                            change.consume()
                            if (!change.pressed) break
                        }
                    }
                }
                else -> Unit
            }
        }
    }
    // A refused direction still moves, but only enough to read as a limit.
    val maxTravelPx = with(density) { 88.dp.toPx() }
    val edgeTravelPx = with(density) { 22.dp.toPx() }

    fun settle() {
        scope.launch {
            animate(dragX, 0f, animationSpec = CalinoMotion.gestureReturn()) { value, _ -> dragX = value }
        }
        scope.launch {
            animate(dragY, 0f, animationSpec = CalinoMotion.gestureReturn()) { value, _ -> dragY = value }
        }
    }

    // A drag left moves forward through the views, matching the direction the
    // root content slides in.
    val dragDirection = if (dragX < 0f) 1 else -1
    // While an undo offer is up the sideways drag dismisses it, so it must
    // not also reveal the view it would switch to.
    val destination = if (dragX != 0f && !undoActive && currentCanSwipe(dragDirection)) currentDestinationLabel(dragDirection) else null
    val progress = (abs(dragX) / commitPx).coerceIn(0f, 1f)

    Box(modifier, contentAlignment = Alignment.Center) {
        if (dragY < 0f) {
            SwipeDestinationChip(
                label = searchLabel,
                direction = 1,
                progress = (abs(dragY) / commitPx).coerceIn(0f, 1f),
                modifier = Modifier.align(Alignment.TopCenter).wrapContentSize(unbounded = true)
                    .offset { IntOffset(0, (-dragY * .30f).roundToInt()) },
            )
        }
        if (destination != null) {
            // The chip sits on the edge the pill is vacating and trails it, so
            // it reads as something uncovered rather than a second floating
            // control. Unbounded so revealing it never resizes the lane.
            SwipeDestinationChip(
                label = destination,
                direction = dragDirection,
                progress = progress,
                modifier = Modifier
                    .align(if (dragDirection == 1) Alignment.CenterEnd else Alignment.CenterStart)
                    .wrapContentSize(unbounded = true)
                    // It slides out as the pill retreats, so the reveal reads
                    // as twice the travel and the name is legible early.
                    .offset { IntOffset((-dragX * .3f).roundToInt(), 0) },
            )
        }
        Row(
            Modifier
                .offset { IntOffset((dragX + dockDragX).roundToInt(), dragY.roundToInt()) }
                // Above the pill's own fill and border, so the trace reads as
                // something running along the edge rather than under it.
                .pillSaveTrace(saveTrace)
                .pillDeleteCountdown(
                    progress = { deleteCountdown.value },
                    active = confirmationActive,
                    color = CalinoColors.Rose,
                )
                // The same edge, running the other way: the confirmation fills
                // up to its deadline, an undo offer drains toward its own.
                .pillDeleteCountdown(
                    progress = { undoDrain.value },
                    active = undoActive && laneUndo?.timed != false,
                    color = CalinoColors.FloatAction,
                    strokeWidth = 3.dp,
                    strength = 1f,
                )
                .shadow(8.dp * CalinoColors.elevationAlpha, pillShape, clip = false)
                .clip(pillShape)
                // Carries the pill's shape where the fill is too close to the
                // canvas to do it alone. Transparent in light, which needs no
                // edge and never drew one.
                .border(1.dp, CalinoColors.FloatBorder, pillShape)
                // Where a modal's pill has to appear to continue from.
                // Only the settled add shape is worth anchoring a modal pill
                // to. "Saving" and "Saved" are narrower, and a modal opened
                // mid-save would start from one of those widths.
                .onGloballyPositioned {
                    if (saveState == PillSaveState.Idle && shownMode == AddPillMode.Rest && menuProgress() == 0f) {
                        lane.setAddPill(it.boundsInRoot(), label, if (menuEnabled) currentRouteGlyph else null, null)
                    } else if (saveState == PillSaveState.Idle && shownMode == AddPillMode.Dock) {
                        lane.setAddPill(it.boundsInRoot(), label, null, routes)
                    } else if (saveState == PillSaveState.Idle && shownMode == AddPillMode.Types) {
                        lane.setAddPill(it.boundsInRoot(), label, null, null, createTypes = true)
                    }
                }
                .floatingPillSurface(backdrop, backdropOrigin)
                // The pill reports its own coordinates to the menu gestures
                // below, which hit-test the view button and the menu rows in
                // root space: the pill changes shape under a finger that is
                // still down, so its local space is not a stable frame.
                .onGloballyPositioned { pillCoordinates = it }
                .then(if (menuEnabled) Modifier.pointerInput(Unit) { menuGestures() } else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Menu is not its own content here: it is the rest face grown,
            // which [PillMenuMorph] draws continuously from [menuOpen].
            AnimatedContent(
                targetState = if (shownMode == AddPillMode.Menu) AddPillMode.Rest else shownMode,
                transitionSpec = {
                    // The same fade-through a relabel takes, with the size
                    // carried on a spring: growing into the dock or its add
                    // row is an arrival and takes the expressive overshoot;
                    // settling back into the add pill does not.
                    val arriving = targetState != AddPillMode.Rest
                    fadeIn(tween(CalinoMotion.ContentEnterMillis, delayMillis = 90)) togetherWith
                        fadeOut(tween(CalinoMotion.FadeThroughMillis)) using
                        SizeTransform(clip = false) { _, _ ->
                            spring(
                                dampingRatio = if (arriving) .78f else Spring.DampingRatioNoBouncy,
                                stiffness = if (arriving) 520f else Spring.StiffnessMediumLow,
                                visibilityThreshold = IntSize.VisibilityThreshold,
                            )
                        }
                },
                contentAlignment = Alignment.BottomCenter,
                label = "add pill mode",
            ) { targetMode ->
                when (targetMode) {
                    // Never a target: folded into Rest above.
                    AddPillMode.Menu -> Unit
                    // The dock stays up across the views it switches
                    // between; only Back, a tap outside or add puts it away.
                    AddPillMode.Dock -> PillViewDock(
                        routes = routes,
                        onPick = { index -> if (currentRoutes.getOrNull(index)?.current == false) currentOnNavigate(index) },
                        onAdd = { currentOnModeChange(AddPillMode.Types) },
                    )
                    AddPillMode.Types -> PillCreateTypes(
                        onPick = { kind -> currentOnModeChange(AddPillMode.Rest); currentOnCreate(kind) },
                        onClose = { currentOnModeChange(AddPillMode.Rest) },
                    )
                    AddPillMode.Rest -> PillMenuMorph(
                        progress = menuProgress,
                        metrics = menuMetrics,
                        menuShown = menuEnabled && (shownMode == AddPillMode.Menu || menuProgress() > 0f),
                        menu = {
                            PillViewMenu(
                                routes = routes,
                                hot = scrubHot,
                                metrics = menuMetrics,
                                onBounds = { key, bounds -> menuItemBounds[key] = bounds },
                                onPick = ::pickMenuItem,
                            )
                        },
                    ) {
                        AddPillRestFace(
                            leading = if (!menuEnabled) null else {
                                {
                                    PillViewButton(
                                        route = routes.firstOrNull { it.current },
                                        pressed = viewPressed,
                                        enabled = !menuInert,
                                        onBounds = {
                                            viewButtonBounds = it
                                            // The tour's hold card points its finger at this button.
                                            tour.pillButtonCenter = it.center
                                        },
                                        onOpenMenu = { currentOnModeChange(AddPillMode.Menu) },
                                        onOpenDock = { currentOnModeChange(AddPillMode.Dock) },
                                    )
                                }
                            },
                            modifier = Modifier
                                // A route swipe can recompose the pill before clickable emits
                                // its release. Without this guard the release is interpreted
                                // as a tap on the newly arrived route (for example, opening a
                                // new contact immediately after swiping to Contacts).
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        suppressClickAfterDrag = false
                                        var pressed = true
                                        while (pressed) {
                                            pressed = awaitPointerEvent(PointerEventPass.Initial).changes.any { it.pressed }
                                        }
                                    }
                                }
                                .calinoPressable(
                                    pressedScale = .97f,
                                    onClick = {
                                        if (suppressClickAfterDrag) {
                                            suppressClickAfterDrag = false
                                        } else if (confirmationActive) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            currentOnConfirmed()
                                        } else if (undoActive || saveState == PillSaveState.Saving) {
                                            // The body of the pill is inert while it is
                                            // naming an undoable change -- only the Undo
                                            // word itself, below, acts -- so a stray tap
                                            // reading it can't launch the add sheet.
                                            Unit
                                        } else {
                                            currentOnClick()
                                        }
                                    },
                                )
                                .pointerInput(Unit) {
                                    var horizontal = false
                                    var vertical = false
                                    detectDragGestures(
                                        onDragStart = { horizontal = false; vertical = false },
                                        onDragEnd = {
                                            if (currentUndoActive) {
                                                // Past the commit distance the offer is let go with
                                                // no motion of its own: the pill just settles back
                                                // and the lane reads whatever comes next.
                                                if (horizontal && abs(dragX) >= commitPx) lane.undo?.onDismiss()
                                                settle()
                                                return@detectDragGestures
                                            }
                                            if (currentLabelInert) {
                                                settle()
                                                return@detectDragGestures
                                            }
                                            if (vertical && dragY <= -commitPx) {
                                                tour.report(calino.malinov.ski.state.TourEvent.PillSwipedUp)
                                                currentOnSearch()
                                            }
                                            if (horizontal) {
                                                val direction = if (dragX <= -commitPx) 1 else if (dragX >= commitPx) -1 else 0
                                                if (direction != 0 && currentCanSwipe(direction)) currentOnSwipe(direction)
                                            }
                                            settle()
                                        },
                                        onDragCancel = { settle() },
                                    ) { change, amount ->
                                        if (currentUndoActive) {
                                            if (!horizontal && !vertical) {
                                                horizontal = abs(amount.x) >= abs(amount.y)
                                                vertical = !horizontal
                                            }
                                            if (!horizontal) return@detectDragGestures
                                            change.consume()
                                            suppressClickAfterDrag = true
                                            dragX = (dragX + amount.x).coerceIn(-maxTravelPx, maxTravelPx)
                                            return@detectDragGestures
                                        }
                                        if (currentLabelInert) return@detectDragGestures
                                        if (!horizontal && !vertical) {
                                            horizontal = abs(amount.x) >= abs(amount.y)
                                            vertical = !horizontal
                                        }
                                        change.consume()
                                        suppressClickAfterDrag = true
                                        if (horizontal) {
                                            val next = dragX + amount.x
                                            val direction = if (next < 0f) 1 else -1
                                            val limit = if (currentCanSwipe(direction)) maxTravelPx else edgeTravelPx
                                            dragX = next.coerceIn(-limit, limit)
                                        } else {
                                            dragY = (dragY + amount.y).coerceIn(-maxTravelPx, edgeTravelPx)
                                        }
                                    }
                                }
                                // Undo needs two independently reachable things -- the
                                // outcome, announced as it lands, and a separately focusable
                                // Undo button -- so it stops merging the row into the one
                                // node every other state collapses into.
                                .semantics(mergeDescendants = !undoActive) {
                                    if (saveState != PillSaveState.Idle) liveRegion = LiveRegionMode.Polite
                                    if (undoActive) {
                                        liveRegion = LiveRegionMode.Polite
                                        dismiss {
                                            laneUndo?.onDismiss()
                                            true
                                        }
                                    } else {
                                        contentDescription = when (saveState) {
                                            PillSaveState.Saving -> if (writeKind == PillWriteKind.Remove) removingLabel else savingLabel
                                            PillSaveState.Saved -> if (writeKind == PillWriteKind.Remove) removedLabel else savedLabel
                                            PillSaveState.Idle -> if (confirmationActive) {
                                                confirmDeleteEventLabel
                                            } else if (menuEnabled) {
                                                swipeUpViewsDescription
                                            } else {
                                                swipeUpSearchDescription
                                            }
                                        }
                                    }
                                }
                        ) {
                            // While a swipe is live the pair names both of its days, and the
                            // first of them is the page the calendar is actually on -- so the
                            // pill never has to be told when to stop showing one day and start
                            // showing the other. It shows both, positioned by the page.
        val shownLabel = if (confirmationActive) resolvedConfirmationLabel else swipeLabels?.first ?: label
                            val directionalLabel = saveState == PillSaveState.Idle &&
                                !confirmationActive && swipeLabels == null && !undoActive && labelSlideDirection != 0
                            // Whether a swipe owns the label motion travels *in* the state,
                            // not beside it. Held in a state the effects write after the fact,
                            // transitionSpec would read the previous composition's value and
                            // get the answer backwards at both ends of a gesture: a fade
                            // through on the frame the pair appears, a hard cut on the frame
                            // it leaves.
                            AnimatedContent(
                                // Only a swipe that is actually between two days owns the
                                // motion. At rest the pair names one day twice, and a change
                                // of that day -- a tapped date, a new route -- is a relabel
                                // like any other and still fades through.
                                targetState = PillLabelState(
                                    saveState,
                                    writeKind,
                                    if (directionalLabel) DirectionalPillLabelKey else shownLabel,
                                    previewing = swipeLabels != null && swipeLabels.first != swipeLabels.second,
                                    undo = if (undoActive) laneUndo?.message else null,
                                    confirming = confirmationActive,
                                    directional = directionalLabel,
                                ),
                                transitionSpec = {
                                    val sameState = initialState.save == targetState.save &&
                                        initialState.kind == targetState.kind &&
                                        initialState.undo == targetState.undo &&
                                        initialState.confirming == targetState.confirming
                                    if (sameState && (initialState.previewing || targetState.previewing || directionalLabel)) {
                                        // The pair is already drawing both days at their drag
                                        // positions, and sizing itself to them as it goes.
                                        // Anything here would be a second, slower copy of the
                                        // move the finger is making -- including the size
                                        // animation AnimatedContent supplies by default, which
                                        // is what made the pill hunt for its width on the way
                                        // out of a swipe: it was easing toward the width of
                                        // the child it had just swapped in while the pair
                                        // underneath was already measuring itself exactly.
                                        // `using null` hands the width back to the content.
                                        EnterTransition.None togetherWith ExitTransition.None using null
                                    } else {
                                        // A genuine relabel still crosses over, and the pill
                                        // takes the width change with it on a spring rather
                                        // than a tween -- it is the one moment the size really
                                        // is animating rather than tracking something.
                                        fadeIn(tween(CalinoMotion.ContentEnterMillis, delayMillis = 90)) togetherWith
                                            fadeOut(tween(CalinoMotion.FadeThroughMillis)) using
                                            SizeTransform(clip = false) { _, _ ->
                                                spring(
                                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                                    stiffness = Spring.StiffnessMediumLow,
                                                    visibilityThreshold = IntSize.VisibilityThreshold,
                                                )
                                            }
                                    }
                                },
                                label = "add pill label",
                            ) { (state, kind, text, _, undoMessage, confirming, sliding) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    when (state) {
                                        // Saving keeps the lane quiet: the border is already
                                        // carrying the news, so the label drops its icon
                                        // rather than adding a second moving thing.
                                        PillSaveState.Saving -> Unit
                                        PillSaveState.Saved -> CalinoIcon(
                                            if (kind == PillWriteKind.Remove) CalinoIcon.Trash else CalinoIcon.Check,
                                            tint = if (kind == PillWriteKind.Remove) CalinoColors.Rose else lerp(CalinoColors.Green, CalinoColors.OnFloat, .42f),
                                            modifier = Modifier.size(19.dp),
                                            contentDescription = null,
                                        )
                                        PillSaveState.Idle -> if (undoMessage != null) {
                                            // A question (the tour offer) is words only: the
                                            // pill's own view button already sits to its left,
                                            // and the same glyph twice read as a mistake.
                                            if (laneUndo?.timed != false) {
                                            // The same outcome icon a deliberate save lands
                                            // in Saved -- this is that same kind of report,
                                            // just started somewhere else on screen.
                                            CalinoIcon(
                                                laneUndo?.icon ?: CalinoIcon.Check,
                                                tint = lerp(CalinoColors.Green, CalinoColors.OnFloat, .42f),
                                                modifier = Modifier.size(19.dp),
                                                contentDescription = null,
                                            )
                                            }
                                        } else if (!confirming) {
                                            CalinoIcon(
                                                CalinoIcon.Plus,
                                                tint = CalinoColors.OnFloat,
                                                modifier = Modifier.size(19.dp),
                                                contentDescription = null,
                                            )
                                        }
                                    }
                                    val pillText = when (state) {
                                        PillSaveState.Saving -> if (kind == PillWriteKind.Remove) removingLabel else savingLabel
                                        PillSaveState.Saved -> if (kind == PillWriteKind.Remove) removedLabel else savedLabel
                                        PillSaveState.Idle -> text
                                    }
                                    if (state == PillSaveState.Idle && undoMessage != null) {
                                        val offerAction = laneUndo?.actionLabel
                                        val undoDescription = if (offerAction != null) {
                                            "$offerAction: $undoMessage"
                                        } else {
                                            stringResource(R.string.cal_undo_message, undoMessage)
                                        }
                                        PillUndoPair(
                                            title = { PillLabelText(undoMessage) },
                                            action = {
                                                Text(
                                                    offerAction ?: undoLabel,
                                                    color = CalinoColors.FloatAction,
                                                    fontSize = 15.sp,
                                                    lineHeight = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .calinoPressable(pressedScale = .92f, role = Role.Button) {
                                                            currentOnUndo?.invoke()
                                                        }
                                                        .padding(horizontal = 8.dp, vertical = 12.dp)
                                                        .semantics { contentDescription = undoDescription },
                                                )
                                            },
                                        )
                                    } else if (state == PillSaveState.Idle && swipeLabels != null && !confirming) {
                                        // Only the part that actually differs moves. Both
                                        // labels are "Add on <day>", and sliding the whole
                                        // string sends "Add on" out of the pill and back for
                                        // a change it has no part in; kept still, it reads as
                                        // one sentence whose last words are being swapped.
                                        val addOnPrefix = stringResource(R.string.cal_add_on_prefix)
                                        val from = swipeLabels.first.removePrefix(addOnPrefix)
                                        val to = swipeLabels.second.removePrefix(addOnPrefix)
                                        val prefix = sharedLabelPrefix(from, to)
                                        val moving = prefix.length
                                        Row(horizontalArrangement = Arrangement.Start) {
                                            if (prefix.isNotEmpty()) PillLabelText(prefix)
                                            PillLabelSwipePair(
                                                departing = from.drop(moving),
                                                arriving = to.drop(moving),
                                                progress = swipeTravel,
                                            )
                                        }
                                    } else if (state == PillSaveState.Idle && sliding) {
                                        DirectionalPillLabel(shownLabel, labelSlideDirection)
                                    } else {
                                        PillLabelText(pillText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** The shapes the root pill takes. Rest is the add pill; the rest are the menu pill's. */
enum class AddPillMode { Rest, Menu, Dock, Types }

/** What the dock's add row can start. */
enum class AddPillCreate(val label: String) { Event("Event"), Task("Task"), Journal("Journal") }

/** One view the pill's menu and dock offer. */
@Immutable
data class PillRoute(
    val label: String,
    val icon: ImageVector,
    val current: Boolean,
    /** Views in different sections get a divider between them in the menu. */
    val section: Int = 0,
)

@Composable
private fun PillMenuDivider() {
    Box(Modifier.padding(horizontal = 6.dp, vertical = 4.dp).fillMaxWidth().height(1.dp).background(CalinoColors.OnFloat.copy(alpha = .16f)))
}

private const val PillMenuSearchKey = -1
private const val PillHoldMillis = 450L
/** How far up the view button has to travel before a press becomes a scrub. */
private val PillScrubStart = 14.dp

/** The open menu's corner: a row's round selector plus the menu's inset, so the two are concentric. */
private val PillMenuCorner = 28.dp

/** What [PillMenuMorph] last measured, read by the drag and the corner. Not state: size changes already redraw. */
private class PillMenuMetrics {
    var restHeight = 0f
    var menuHeight = 0f
    /** The open menu's scroll; a short window (a phone in landscape) cannot show every row. */
    var scroll: ScrollState? = null
}

/**
 * The rest pill's face: an optional leading glyph segment, then the add
 * label. The root pill and a modal pill's add form both build it here, so
 * the shape a modal hands back is the root pill's by construction.
 */
@Composable
internal fun AddPillRestFace(
    leading: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    label: @Composable RowScope.() -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) {
            leading()
            PillSeparator()
        }
        Row(
            // 1dp + a 44dp content floor is the 13dp padding around a 20dp
            // line, to the pixel, but lets a 44dp control (Undo) sit in the
            // row without growing the pill and riding up into what is above.
            modifier
                .padding(start = if (leading != null) 10.dp else 16.dp, end = 20.dp, top = 1.dp, bottom = 1.dp)
                .heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = label,
        )
    }
}

/** The leading glyph's slot. The view button draws its press wash on [modifier]. */
@Composable
internal fun PillLeadingSlot(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = CalinoColors.OnFloat,
) {
    Box(
        Modifier.padding(start = 4.dp).size(44.dp).clip(CircleShape).then(modifier),
        contentAlignment = Alignment.Center,
    ) {
        val foreground by animateColorAsState(tint, tween(CalinoMotion.ContentEnterMillis), label = "pill view tint")
        AnimatedContent(
            targetState = icon,
            transitionSpec = { fadeIn(tween(CalinoMotion.ContentEnterMillis)) togetherWith fadeOut(tween(CalinoMotion.FadeThroughMillis)) },
            label = "pill view glyph",
        ) { glyph ->
            Icon(glyph, contentDescription = null, tint = foreground, modifier = Modifier.size(19.dp))
        }
    }
}

/**
 * The rest face and the view menu as one shape. Both are measured every
 * frame and the pill takes the size between them at [progress], bottom
 * aligned so the menu grows up out of the lane; the pill's clip reveals the
 * menu rather than anything scaling it. Nothing here knows a size in
 * advance, so a longer label or another view changes the morph with it.
 */
@Composable
private fun PillMenuMorph(
    progress: () -> Float,
    metrics: PillMenuMetrics,
    menuShown: Boolean,
    menu: @Composable () -> Unit,
    rest: @Composable () -> Unit,
) {
    Layout(contents = listOf(rest, { if (menuShown) menu() })) { (restMeasurables, menuMeasurables), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val restPlaceable = restMeasurables.first().measure(loose)
        val menuPlaceable = menuMeasurables.firstOrNull()?.measure(loose)
        // A little past 1 is let through, so the expressive spring's
        // overshoot reads as the menu stretching slightly past its size.
        val p = if (menuPlaceable == null) 0f else progress().coerceIn(0f, 1.06f)
        metrics.restHeight = restPlaceable.height.toFloat()
        if (menuPlaceable != null) metrics.menuHeight = menuPlaceable.height.toFloat()
        val width = androidx.compose.ui.util.lerp(restPlaceable.width.toFloat(), (menuPlaceable?.width ?: 0).toFloat(), p).roundToInt()
        val height = androidx.compose.ui.util.lerp(restPlaceable.height.toFloat(), (menuPlaceable?.height ?: 0).toFloat(), p).roundToInt()
        layout(width, height) {
            // The face leaves over the first half and the menu arrives over
            // the second, with an overlap, as the modal pill crosses over.
            // A form that cannot be seen is not placed, so it takes no taps.
            if (p < 1f) {
                restPlaceable.placeWithLayer((width - restPlaceable.width) / 2, height - restPlaceable.height) {
                    alpha = ((.55f - progress()) / .55f).coerceIn(0f, 1f)
                }
            }
            if (menuPlaceable != null && p > 0f) {
                menuPlaceable.placeWithLayer((width - menuPlaceable.width) / 2, height - menuPlaceable.height) {
                    alpha = ((progress() - .3f) / .7f).coerceIn(0f, 1f)
                }
            }
        }
    }
}

@Composable
private fun PillSeparator() {
    Box(Modifier.width(1.dp).height(22.dp).background(CalinoColors.OnFloat.copy(alpha = .16f)))
}

/** The rest pill's leading segment: the current view's glyph, and the way into the menu. */
@Composable
private fun PillViewButton(
    route: PillRoute?,
    pressed: Boolean,
    enabled: Boolean,
    onBounds: (Rect) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenDock: () -> Unit,
) {
    val viewsLabel = stringResource(R.string.cal_views_current, route?.label.orEmpty())
    val openViewsLabel = stringResource(R.string.cal_open_views)
    val openSwitcherLabel = stringResource(R.string.cal_open_quick_switcher)
    val wash by animateColorAsState(
        if (pressed) CalinoColors.OnFloat.copy(alpha = .16f) else CalinoColors.OnFloat.copy(alpha = 0f),
        label = "pill view button press",
    )
    PillLeadingSlot(
        icon = route?.icon ?: CalinoIcons.Calendar,
        tint = CalinoColors.OnFloat.copy(alpha = if (enabled) 1f else .5f),
        modifier = Modifier
            .background(wash)
            .onGloballyPositioned { onBounds(it.boundsInRoot()) }
            // Taps, scrubs and holds are read by the pill's own handler; this
            // node only speaks for them, including the hold TalkBack cannot make.
            .semantics {
                role = Role.Button
                contentDescription = viewsLabel
                if (enabled) {
                    onClick(label = openViewsLabel) { onOpenMenu(); true }
                    customActions = listOf(CustomAccessibilityAction(openSwitcherLabel) { onOpenDock(); true })
                } else {
                    disabled()
                }
            },
    )
}

/** The pill grown upward into a list: Search, then the views nearest-last, so the nearest sits under the thumb. */
@Composable
private fun PillViewMenu(
    routes: List<PillRoute>,
    hot: Int?,
    metrics: PillMenuMetrics,
    onBounds: (Int, Rect) -> Unit,
    onPick: (Int) -> Unit,
) {
    val viewsPaneTitle = stringResource(R.string.cal_views)
    val searchLabel = stringResource(R.string.cal_search)
    // Opens at the end, so the nearest views stay under the thumb when it overflows.
    val scroll = rememberScrollState(Int.MAX_VALUE)
    DisposableEffect(scroll) {
        metrics.scroll = scroll
        onDispose { if (metrics.scroll === scroll) metrics.scroll = null }
    }
    Column(
        Modifier
            .width(IntrinsicSize.Max)
            .widthIn(min = 220.dp)
            .verticalScroll(scroll)
            .padding(6.dp)
            .semantics { paneTitle = viewsPaneTitle },
    ) {
        PillMenuRow(CalinoIcons.Search, searchLabel, selected = false, hot = hot == PillMenuSearchKey, dim = true,
            onBounds = { onBounds(PillMenuSearchKey, it) }) { onPick(PillMenuSearchKey) }
        PillMenuDivider()
        for (index in routes.indices.reversed()) {
            val route = routes[index]
            if (index < routes.lastIndex && routes[index + 1].section != route.section) PillMenuDivider()
            PillMenuRow(route.icon, route.label, selected = route.current, hot = hot == index, dim = false,
                onBounds = { onBounds(index, it) }) { onPick(index) }
        }
    }
}

@Composable
private fun PillMenuRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    hot: Boolean,
    dim: Boolean,
    onBounds: (Rect) -> Unit,
    onClick: () -> Unit,
) {
    val wash by animateColorAsState(
        CalinoColors.OnFloat.copy(alpha = if (hot) .22f else if (selected) .12f else 0f),
        label = "pill menu row",
    )
    val content = CalinoColors.OnFloat.copy(alpha = if (dim) CalinoColors.FloatSecondaryAlpha else 1f)
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .onGloballyPositioned { onBounds(it.boundsInRoot()) }
            .clip(CircleShape)
            .background(wash)
            .calinoPressable(pressedScale = .98f, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(19.dp))
        Text(label, color = CalinoColors.OnFloat, fontSize = 15.sp, lineHeight = 20.sp, maxLines = 1, modifier = Modifier.weight(1f))
    }
}

/**
 * An undo offer's message and its action. The action is measured first and
 * keeps its width; the message gets what is left, up to 240dp, and ellipsizes.
 * A cap on the message alone cannot do this: a Row measures in order, so on a
 * narrow screen the message took the width and Undo was squeezed to a letter.
 */
@Composable
private fun PillUndoPair(title: @Composable () -> Unit, action: @Composable () -> Unit) {
    Layout(contents = listOf(title, action)) { (titles, actions), constraints ->
        val gap = 8.dp.roundToPx()
        val act = actions.first().measure(Constraints(maxWidth = constraints.maxWidth))
        val room = (constraints.maxWidth - act.width - gap).coerceAtLeast(0)
        val t = titles.first().measure(Constraints(maxWidth = minOf(240.dp.roundToPx(), room)))
        val height = maxOf(t.height, act.height)
        layout(t.width + gap + act.width, height) {
            t.place(0, (height - t.height) / 2)
            act.place(t.width + gap, (height - act.height) / 2)
        }
    }
}

/** The hold shape: every view one tap away, and a copper add at the end. */
@Composable
private fun PillViewDock(
    routes: List<PillRoute>,
    onPick: (Int) -> Unit = {},
    onAdd: () -> Unit = {},
    /** False for the picture of the dock a modal pill morphs through. */
    interactive: Boolean = true,
) {
    val addLabel = stringResource(R.string.cal_add)
    // Every view plus the add button, 44dp each, is wider than a cover screen.
    // Wrap-content, so the pill still sizes to the dock on a wide screen; the
    // buttons only give up width when the screen does not have it.
    BoxWithConstraints {
        val dividers = routes.indices.count { it > 0 && routes[it - 1].section != routes[it].section }
        // padding 4+4, the gap before the add button, and each divider's box.
        val fixed = 8.dp + 4.dp + 9.dp * dividers
        val slot = ((maxWidth - fixed) / (routes.size + 1)).coerceIn(32.dp, 44.dp)
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            routes.forEachIndexed { index, route ->
                // The calendar views and the rest, divided as in the menu.
                if (index > 0 && routes[index - 1].section != route.section) {
                    Box(Modifier.padding(horizontal = 4.dp)) { PillSeparator() }
                }
                // Animated, since the dock stays up while it moves between views.
                val wash by animateColorAsState(
                    CalinoColors.OnFloat.copy(alpha = if (route.current) .16f else 0f),
                    label = "pill dock selection",
                )
                // The touch lane keeps its 44dp height; only its width yields.
                Box(
                    Modifier
                        .width(slot)
                        .height(44.dp)
                        .then(
                            if (interactive) {
                                Modifier
                                    .calinoPressable(pressedScale = .92f) { onPick(index) }
                                    .semantics { contentDescription = route.label; selected = route.current }
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val tint by animateColorAsState(
                        CalinoColors.OnFloat.copy(alpha = if (route.current) 1f else CalinoColors.FloatSecondaryAlpha),
                        tween(CalinoMotion.ContentEnterMillis), label = "pill dock tint",
                    )
                    Box(Modifier.size(slot).clip(CircleShape).background(wash), contentAlignment = Alignment.Center) {
                        Icon(route.icon, contentDescription = null, modifier = Modifier.size(19.dp), tint = tint)
                    }
                }
            }
            Spacer(Modifier.width(4.dp))
            Box(
                Modifier
                    .width(slot)
                    .height(44.dp)
                    .then(
                        if (interactive) {
                            Modifier
                                .calinoPressable(pressedScale = .92f, onClick = onAdd)
                                .semantics { contentDescription = addLabel }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(slot).clip(CircleShape).background(CalinoColors.Accent), contentAlignment = Alignment.Center) {
                    Icon(CalinoIcons.Plus, contentDescription = null, tint = CalinoColors.OnAccent, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

/** The dock's add, opened: pick what to make. The editor pill morphs from here. */
@Composable
private fun PillCreateTypes(onPick: (AddPillCreate) -> Unit = {}, onClose: () -> Unit = {}, interactive: Boolean = true) {
    val locale = LocalCalinoLocale
    val closeLabel = stringResource(R.string.cal_close)
    Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
        AddPillCreate.entries.forEach { kind ->
            val kindLabel = when (kind) {
                AddPillCreate.Event -> stringResource(R.string.cal_event)
                AddPillCreate.Task -> stringResource(R.string.cal_task)
                AddPillCreate.Journal -> stringResource(R.string.cal_journal)
            }
            val kindDescription = stringResource(R.string.cal_new_item, kindLabel.lowercase(locale))
            Row(
                Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(CalinoShapes.Pill))
                    .then(if (interactive) Modifier.calinoPressable(pressedScale = .95f) { onPick(kind) } else Modifier)
                    .semantics(mergeDescendants = true) { contentDescription = kindDescription }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(
                    when (kind) {
                        AddPillCreate.Event -> CalinoIcons.Calendar
                        AddPillCreate.Task -> CalinoIcons.ListChecks
                        AddPillCreate.Journal -> CalinoIcons.BookOpen
                    },
                    contentDescription = null,
                    tint = CalinoColors.OnFloat,
                    modifier = Modifier.size(19.dp),
                )
                Text(kindLabel, color = CalinoColors.OnFloat, fontSize = 15.sp, lineHeight = 20.sp, maxLines = 1)
            }
        }
        Box(Modifier.padding(horizontal = 4.dp)) { PillSeparator() }
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .then(if (interactive) Modifier.calinoPressable(pressedScale = .92f, onClick = onClose) else Modifier)
                .semantics { contentDescription = closeLabel },
            contentAlignment = Alignment.Center,
        ) {
            Icon(CalinoIcons.X, contentDescription = null, tint = CalinoColors.OnFloat.copy(alpha = CalinoColors.FloatSecondaryAlpha), modifier = Modifier.size(19.dp))
        }
    }
}

private const val DirectionalPillLabelKey = "__directional_pill_label__"

/** A settled Agenda relabel moves only the date. */
@Composable
private fun DirectionalPillLabel(label: String, direction: Int) {
    val addOnPrefix = stringResource(R.string.cal_add_on_prefix)
    Row(horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.CenterVertically) {
        AnimatedContent(
            targetState = label.removePrefix(addOnPrefix),
            transitionSpec = {
                // Match the horizontal pager label's soft edge departure: a
                // date loses opacity while it travels out instead of staying
                // fully painted until the pill clips it at the boundary.
                (slideInVertically(CalinoMotion.expressiveSpatial()) { direction * it } +
                    fadeIn(tween(CalinoMotion.FadeThroughMillis)) togetherWith
                    slideOutVertically(CalinoMotion.expressiveSpatial()) { -direction * it } +
                    fadeOut(tween(CalinoMotion.FadeThroughMillis))) using
                    SizeTransform(clip = false) { _, _ ->
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                            visibilityThreshold = IntSize.VisibilityThreshold,
                        )
                    }
            },
            label = "add pill focused date",
        ) { date -> PillLabelText(date) }
    }
}

/** Draws the lane's continuous write feedback on whichever pill currently owns it. */
private fun Modifier.pillSaveTrace(trace: PillSaveTrace, cornerRadius: Dp? = null) = drawWithContent {
    drawContent()
    val alpha = trace.alpha.value
    if (alpha > 0f) {
        val completion = trace.completion.value
        drawPillEdge(
            color = trace.color.value.copy(alpha = alpha),
            start = trace.phase.value,
            sweep = androidx.compose.ui.util.lerp(.22f, 1f, completion),
            strokeWidthPx = androidx.compose.ui.util.lerp(2.dp.toPx(), 3.dp.toPx(), completion),
            cornerRadiusPx = cornerRadius?.toPx(),
        )
    }
}

/**
 * Strokes part of the pill's own outline: [start] is where the segment begins
 * as a fraction of the perimeter and [sweep] how far it runs, both wrapping
 * past the end. Drawn on the border line itself rather than outside it, so a
 * save never changes the pill's footprint.
 */
private fun DrawScope.drawPillEdge(color: Color, start: Float, sweep: Float, strokeWidthPx: Float, cornerRadiusPx: Float? = null) {
    if (sweep <= 0f || size.minDimension <= strokeWidthPx) return
    val inset = strokeWidthPx / 2f
    val outline = Path().apply {
        addRoundRect(
            RoundRect(
                rect = androidx.compose.ui.geometry.Rect(
                    Offset(inset, inset),
                    Size(size.width - strokeWidthPx, size.height - strokeWidthPx),
                ),
                cornerRadius = CornerRadius(minOf(cornerRadiusPx ?: Float.MAX_VALUE, (size.minDimension - strokeWidthPx) / 2f)),
            )
        )
    }
    val measure = PathMeasure().apply { setPath(outline, false) }
    val length = measure.length
    if (length <= 0f) return
    val from = ((start % 1f) + 1f) % 1f * length
    val to = from + sweep.coerceAtMost(1f) * length
    val segment = Path()
    measure.getSegment(from, minOf(to, length), segment, true)
    if (to > length) measure.getSegment(0f, to - length, segment, true)
    drawPath(segment, color, style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round))
}

internal data class ModalPillAction(
    val label: String,
    val onClick: () -> Unit,
    val enabled: Boolean,
    val description: String,
    val tone: ModalPillActionTone = ModalPillActionTone.Neutral,
    /**
     * Drawn instead of the label. Cancel and delete are the two actions every
     * pill spells the same way, so they carry a glyph rather than a word and
     * stop competing for width with the actions that differ per modal.
     */
    val icon: CalinoIcon? = null,
    /** Drawn beside the label, for a word that should still say what it is about. */
    val leadingIcon: CalinoIcon? = null,
    /** This action owns the press that runs the hold-to-confirm countdown. */
    val holdInteraction: Boolean = false,
    val status: Boolean = false,
    val slot: ModalPillSlot,
)

// Animation identity contains paint and layout only. Callback lambdas are
// refreshed independently and must never restart a face's transition.
private data class ModalPillFace(
    val slot: ModalPillSlot,
    val label: String,
    val description: String,
    val icon: CalinoIcon?,
    val leadingIcon: CalinoIcon?,
    val tone: ModalPillActionTone,
    val status: Boolean,
)

private val ModalPillAction.face get() = ModalPillFace(slot, label, description, icon, leadingIcon, tone, status)

internal enum class ModalPillSlot { Cancel, Delete, Secondary, Primary, Confirm }

private class PillActionSnapshot(var value: ModalPillAction?)

private class DepartingPillActions(var value: List<ModalPillAction>)

/** One size clock accompanies a short crossfade between action faces. */
private fun <S> AnimatedContentTransitionScope<S>.pillFaceTransition() =
    fadeIn(tween(CalinoMotion.ContentEnterMillis, delayMillis = 90)) togetherWith
        fadeOut(tween(CalinoMotion.FadeThroughMillis)) using
        SizeTransform(clip = false) { _, _ -> CalinoMotion.standardSpatial() }

enum class ModalPillActionTone { Neutral, Save, Delete }

/**
 * The action pill shared by the root add affordance and every modal card.
 *
 * A modal does not get a pill of its own: it takes over the lane the root
 * [AddPill] occupies and changes shape there -- [inPillLane] says this pill is
 * hosted in that lane rather than inside the card, which is what lets it stay
 * put while the card arrives and leaves. [morphFromAddPill] says it is that
 * same object arriving, so it starts as the add pill and grows into the
 * modal's actions; dropping [expanded] runs the same move backwards, which is
 * how a modal hands the lane back.
 *
 * Both shapes are measured, never declared: the pill is as wide as the add
 * label at one end and as wide as its own actions at the other, and it
 * interpolates between what those two actually measure. Fixed widths per
 * action count used to stand in for this, and they were wrong for any label
 * or density they were not chosen against.
 *
 * Actions sit in fixed lanes, left to right: cancel (a down chevron, since
 * every modal dismisses the same way), delete (a red trash glyph), this
 * modal's own secondary action, and the primary action. The commit is always
 * the rightmost thing, and a lane a modal has no use for is simply absent
 * rather than reshuffling the others.
 */
@Composable
fun ModalActionPill(
    primaryLabel: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    deleteLabel: String? = null,
    onDelete: (() -> Unit)? = null,
    cancelLabel: String? = null,
    onCancel: (() -> Unit)? = null,
    addLabel: String? = null,
    morphFromAddPill: Boolean = false,
    inPillLane: Boolean = false,
    expanded: Boolean = true,
    // The least room the settled pill should give its actions. It moves the
    // expanded end of the morph and nothing else: a width asked for with a
    // modifier instead raises this layout's own minimum constraint and clamps
    // the shape in flight, which is a morph that covers part of its distance
    // and finds the rest in one frame when the pill is swapped out.
    minExpandedWidth: Dp = Dp.Unspecified,
    // Whether the primary action is offered at all. A save that has nothing
    // to write is not a disabled button, it is not a button: the pill only
    // grows a Save once the record is new or the person has changed
    // something.
    primaryVisible: Boolean = true,
    primaryEnabled: Boolean = true,
    secondaryEnabled: Boolean = true,
    deleteEnabled: Boolean = true,
    primaryTone: ModalPillActionTone = ModalPillActionTone.Neutral,
    secondaryTone: ModalPillActionTone = ModalPillActionTone.Neutral,
    primaryDescription: String = primaryLabel,
    secondaryDescription: String = secondaryLabel ?: "",
    deleteDescription: String? = null,
    cancelDescription: String? = null,
    deleteConfirmationActive: Boolean = false,
    deleteConfirmationLabel: String? = null,
    onDeleteConfirmationChange: (Boolean) -> Unit = {},
    deleteHoldToConfirm: Boolean = false,
    // What a completed hold removes, when that is deliberately less than what
    // the tap-then-confirm path would. Holding is the shortcut past the
    // questions, so it must commit to the narrowest reading of "delete this"
    // rather than to whatever scope the card's chips happen to be sitting on.
    // Null means the hold and the confirmed tap do the same thing.
    onDeleteHold: (() -> Unit)? = null,
    dismissConfirmationActive: Boolean = false,
    onDiscardChanges: () -> Unit = {},
    onKeepEditing: () -> Unit = {},
) {
    val resolvedDeleteDescription = deleteDescription ?: stringResource(R.string.cal_delete)
    val resolvedCancelDescription = cancelDescription ?: stringResource(R.string.cal_cancel)
    val resolvedDeleteConfirmationLabel = deleteConfirmationLabel ?: stringResource(R.string.cal_are_you_sure)
    val confirmDeleteDescription = stringResource(R.string.cal_confirm_delete, resolvedDeleteDescription)
    val defaultAddLabel = stringResource(R.string.cal_add)
    val hasCancel = cancelLabel != null && onCancel != null
    val hasSecondary = secondaryLabel != null && onSecondary != null
    val hasDelete = deleteLabel != null && onDelete != null

    // The lane itself is claimed by the surface hosting this pill, which can
    // do it early enough in the frame to matter; this reads the lane for the
    // things only the pill needs -- its backdrop and the dismissal drag.
    val lane = LocalCalinoPillLane.current
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val saveTrace = rememberPillSaveTrace()
    val inheritedActions = remember { if (inPillLane) lane.takeModalActions() else null }
    var arrivingActions by remember { mutableStateOf(inheritedActions) }
    LaunchedEffect(Unit) {
        if (inheritedActions != null) {
            // Paint the departing face once, then let its existing lanes retire.
            withFrameNanos { }
            arrivingActions = null
        }
    }
    val deleteInteraction = remember { MutableInteractionSource() }
    val deletePressed by deleteInteraction.collectIsPressedAsState()
    var longPressCommitted by remember { mutableStateOf(false) }
    val confirmationCountdown = remember { Animatable(0f) }
    val holdCountdown = remember { Animatable(0f) }
    val currentPrimary by rememberUpdatedState {
        if (primaryTone == ModalPillActionTone.Save) {
            focusManager.clearFocus(force = true)
        }
        onPrimary()
    }
    val currentDelete by rememberUpdatedState { onDelete?.invoke() }
    val currentDeleteHold by rememberUpdatedState { (onDeleteHold ?: { onDelete?.invoke() })() }
    val currentConfirmationChange by rememberUpdatedState(onDeleteConfirmationChange)
    LaunchedEffect(deleteConfirmationActive) {
        confirmationCountdown.snapTo(0f)
        if (deleteConfirmationActive) {
            confirmationCountdown.animateTo(1f, tween(PillDeleteConfirmationMillis, easing = LinearEasing))
            currentConfirmationChange(false)
        }
    }
    LaunchedEffect(deletePressed, deleteHoldToConfirm, deleteConfirmationActive) {
        if (deletePressed && deleteHoldToConfirm && !deleteConfirmationActive) {
            longPressCommitted = false
            holdCountdown.snapTo(0f)
            holdCountdown.animateTo(1f, tween(PillDeleteHoldMillis, easing = LinearEasing))
            longPressCommitted = true
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            currentDeleteHold()
        } else {
            holdCountdown.snapTo(0f)
        }
    }
    // In the lane, the add shape is the root pill's, not a description of it:
    // its live label, and the size that label actually measured. A modal that
    // names its own add label there hands the lane back to a pill that says
    // something else and is a different width, which reads as a blink.
    val addText = (if (inPillLane) lane.addPillLabel else null) ?: addLabel
    // Latched: whether this pill grew out of the add pill is a fact about
    // where it came from, and cannot change while it is alive. Read live, a
    // host that clears its "came from the pill" flag as part of tearing the
    // modal down -- before the pill has finished morphing back -- flips this
    // to a pill with no add shape, and the effect below snaps it to its
    // expanded form for the frames it has left.
    val morphSource = remember { morphFromAddPill }
    val canMorph = morphSource && !addText.isNullOrBlank()
    // Two different questions about the root pill, and only one of them cares
    // what it says. Where it sits is the lane, which is the same lane whatever
    // the label; how big it is was measured for one particular label, and is
    // worth nothing once the label has moved on -- then the pill measures its
    // own add form instead, which is what it would have done from the start.
    val anchor = if (inPillLane) lane.addPillBounds else null
    val addLeadingIcon = if (inPillLane) {
        lane.addPillLeadingIcon ?: lane.addPillDock?.firstOrNull { it.current }?.icon.takeIf { lane.saveState != PillSaveState.Idle }
    } else null
    val addDock = if (inPillLane) lane.addPillDock else null
    val sourceIsTypes = remember { inPillLane && lane.addPillBoundsCreateTypes }
    val showingTypesSource = expanded && sourceIsTypes && lane.saveState == PillSaveState.Idle
    val anchorSized = anchor != null && (showingTypesSource || (
        !lane.addPillBoundsCreateTypes && lane.addPillBoundsLabel == addText &&
            lane.addPillBoundsLeadingIcon == addLeadingIcon && lane.addPillBoundsDock == addDock
        ))

    val morph = remember { Animatable(if (canMorph && inheritedActions == null) 0f else 1f) }
    // A drag toward dismissal returns the pill to its add shape as it goes,
    // and re-expands it if the card springs back, so the shape always states
    // where releasing now would leave things.
    val dragged = (
        if (canMorph && inPillLane) minOf(morph.value, 1f - lane.dismissDrag) else morph.value
    ).coerceIn(0f, 1f)
    // What the pill last showed. Releasing a committed drag hands the shape
    // from the finger back to the animation, and those two do not agree for a
    // frame: the drag is reset the moment the card is let go, while the morph
    // has not started and still reads 1. Taken at face value that is one frame
    // of the modal shape in the middle of a dismissal the person has already
    // watched most of. Once the card is on its way out the shape may only
    // continue toward the add pill, never back.
    var lastShown by remember { mutableFloatStateOf(dragged) }
    val progress = if (expanded) dragged else minOf(dragged, lastShown)
    SideEffect { lastShown = progress }
    LaunchedEffect(canMorph, expanded) {
        val target = if (!canMorph || expanded) 1f else 0f
        if (!canMorph) {
            morph.snapTo(target)
        } else {
            // Continue from whatever the finger left on screen rather than
            // from the animation's own stale value, and take proportionally
            // less time for the part that is left, so the shape keeps the
            // speed the gesture had.
            val from = if (target == 0f) minOf(morph.value, lastShown) else morph.value
            if (from != morph.value) morph.snapTo(from)
            val remaining = abs(target - morph.value)
            morph.animateTo(
                target,
                // CalinoMotion.expressiveSpatial with a tight threshold: the
                // default 1% ends the spring a couple of pixels short of the
                // settled width and jumps them in its last frame.
                if (target == 1f) {
                    CalinoMotion.pillMorph()
                } else {
                    tween(
                        durationMillis = (CalinoMotion.PillUnmorphMillis * remaining).roundToInt().coerceAtLeast(1),
                        easing = FastOutSlowInEasing,
                    )
                },
            )
        }
    }
    if (inPillLane) {
        SideEffect { lane.morphProgress = progress }
    }
    // Each form owns its own half of the move, with a short overlap: the add
    // label is gone before the actions are readable, so the pill reads as one
    // shape stretching rather than two labels sharing it.
    val anchorWidth = if (anchorSized) anchor!!.width.roundToInt() else 0
    val anchorHeight = if (anchorSized) anchor!!.height.roundToInt() else 0
    val addAlpha = ((.55f - progress) / .55f).coerceIn(0f, 1f)
    val actionsAlpha = ((progress - .45f) / .55f).coerceIn(0f, 1f)
    val actionsLive = progress > .5f
    // Keep layout and backdrop sampling inside their stable 0..1 bounds, but
    // let the spring's first overshoot show as a small rendered settle. Using
    // the raw spring only here makes the bounce readable without briefly
    // widening the blur footprint (which changes the pill's apparent tone).
    val arrivalScale = if (expanded) {
        1f + ((morph.value - 1f) * 1.5f).coerceIn(0f, .025f)
    } else {
        1f
    }

    val addForm: @Composable () -> Unit = {
        // The root pill's own face, built by the same composable, so the
        // shape this pill returns to is the one that takes the lane back.
        // The whole face fades, leading glyph included.
        Box(
            Modifier
                .graphicsLayer { alpha = addAlpha }
                .clearAndSetSemantics { contentDescription = addText ?: defaultAddLabel },
        ) {
            if (showingTypesSource) {
                PillCreateTypes(interactive = false)
            } else if (addDock != null && lane.saveState == PillSaveState.Idle) {
                PillViewDock(addDock, interactive = false)
            } else {
                AddPillRestFace(leading = addLeadingIcon?.let { icon -> {
                    PillLeadingSlot(icon, tint = CalinoColors.OnFloat.copy(alpha = if (lane.saveState == PillSaveState.Idle) 1f else .5f))
                } }) {
                    val state = lane.saveState
                    val kind = lane.writeKind
                    val text = addText.orEmpty()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (state != PillSaveState.Saving) {
                            CalinoIcon(
                                if (state == PillSaveState.Idle) CalinoIcon.Plus
                                else if (kind == PillWriteKind.Remove) CalinoIcon.Trash else CalinoIcon.Check,
                                tint = if (state == PillSaveState.Idle) CalinoColors.OnFloat
                                else if (kind == PillWriteKind.Remove) CalinoColors.Rose
                                else lerp(CalinoColors.Green, CalinoColors.OnFloat, .42f),
                                modifier = Modifier.size(19.dp), contentDescription = null,
                            )
                        }
                        PillLabelText(when (state) {
                            PillSaveState.Idle -> text
                            PillSaveState.Saving -> stringResource(if (kind == PillWriteKind.Remove) R.string.cal_removing else R.string.cal_saving)
                            PillSaveState.Saved -> stringResource(if (kind == PillWriteKind.Remove) R.string.cal_removed else R.string.cal_saved)
                        })
                    }
                }
            }
        }
    }

    val normalActionsForm: @Composable () -> Unit = {
        val reporting = inPillLane && expanded && lane.saveState != PillSaveState.Idle
        val writing = reporting && lane.saveState == PillSaveState.Saving
        // Fixed lanes, left to right: dismissal, destruction, whatever this
        // modal calls its own, and the commit. Every pill in the app puts the
        // same action in the same place, so the position is learnable and a
        // modal that lacks one simply leaves the lane out.
        val actions = buildList {
            if (deleteConfirmationActive) {
                add(
                    ModalPillAction(
                        label = resolvedDeleteConfirmationLabel,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentDelete()
                        },
                        enabled = true,
                        description = confirmDeleteDescription,
                        tone = ModalPillActionTone.Delete,
                        leadingIcon = CalinoIcon.Trash,
                        slot = ModalPillSlot.Confirm,
                    )
                )
            } else {
                if (hasCancel) add(
                    ModalPillAction(
                        label = cancelLabel!!,
                        onClick = onCancel!!,
                        enabled = true,
                        description = resolvedCancelDescription,
                        icon = CalinoIcon.Down,
                        slot = ModalPillSlot.Cancel,
                    )
                )
                if (hasDelete) add(
                    ModalPillAction(
                        label = deleteLabel!!,
                        onClick = {
                            if (longPressCommitted) {
                                longPressCommitted = false
                            } else if (deleteHoldToConfirm) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDeleteConfirmationChange(true)
                            } else {
                                currentDelete()
                            }
                        },
                        enabled = deleteEnabled && !writing,
                        description = resolvedDeleteDescription,
                        tone = ModalPillActionTone.Delete,
                        icon = CalinoIcon.Trash,
                        holdInteraction = deleteHoldToConfirm,
                        slot = ModalPillSlot.Delete,
                    )
                )
                if (hasSecondary) add(
                    ModalPillAction(
                        secondaryLabel!!,
                        onSecondary!!,
                        secondaryEnabled && !writing,
                        secondaryDescription,
                        secondaryTone,
                        slot = ModalPillSlot.Secondary,
                    )
                )
                if (reporting) {
                    val removing = lane.writeKind == PillWriteKind.Remove
                    val resultLabel = stringResource(when {
                        writing && removing -> R.string.cal_removing
                        writing -> R.string.cal_saving
                        removing -> R.string.cal_removed
                        else -> R.string.cal_saved
                    })
                    add(ModalPillAction(
                        label = resultLabel, onClick = {}, enabled = false,
                        description = resultLabel,
                        tone = if (removing) ModalPillActionTone.Delete else ModalPillActionTone.Save,
                        leadingIcon = if (writing) null else if (removing) CalinoIcon.Trash else CalinoIcon.Check,
                        status = true,
                        slot = ModalPillSlot.Primary,
                    ))
                } else if (primaryVisible) add(
                    ModalPillAction(
                        label = primaryLabel,
                        onClick = { currentPrimary() },
                        enabled = primaryEnabled,
                        description = primaryDescription,
                        tone = primaryTone,
                        slot = ModalPillSlot.Primary,
                    )
                )
            }
        }
        // Retain the departing face while its host returns the lane.
        val departingActions = remember { DepartingPillActions(actions) }
        SideEffect {
            if (expanded) {
                departingActions.value = actions
                if (inPillLane) lane.recordModalActions(actions)
            }
        }
        val targetActions = arrivingActions ?: if (expanded) actions else departingActions.value
        val targetFaces = targetActions.map { it.face }
        AnimatedContent(
            targetState = targetFaces,
            contentKey = { list -> list.any { it.slot == ModalPillSlot.Confirm } },
            modifier = Modifier.graphicsLayer { alpha = actionsAlpha },
            transitionSpec = { pillFaceTransition() },
            contentAlignment = Alignment.Center,
            label = "modal pill actions",
        ) { shownFaces ->
            val retainedActions = remember { DepartingPillActions(targetActions) }
            val shownActions = if (shownFaces == targetFaces) targetActions else retainedActions.value
            SideEffect { if (shownFaces == targetFaces) retainedActions.value = targetActions }
            val currentFace = arrivingActions == null && shownFaces == targetFaces
            Row(
                Modifier
                    .then(if (currentFace) Modifier else Modifier.clearAndSetSemantics { })
                    .heightIn(min = CalinoSpacing.ActionPillHeight),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ModalPillSlot.entries.forEach { slot ->
                    key(slot) {
                        val liveAction = shownActions.firstOrNull { it.slot == slot }
                        val snapshot = remember { PillActionSnapshot(liveAction) }
                        SideEffect { if (liveAction != null) snapshot.value = liveAction }
                        AnimatedVisibility(
                            visible = liveAction != null,
                            enter = expandHorizontally(CalinoMotion.standardSpatial(), expandFrom = Alignment.Start, clip = false) +
                                fadeIn(tween(CalinoMotion.ContentEnterMillis, delayMillis = 60)),
                            exit = shrinkHorizontally(CalinoMotion.standardSpatial(), shrinkTowards = Alignment.Start, clip = false) +
                                fadeOut(tween(CalinoMotion.FadeThroughMillis)),
                            label = "pill action lane",
                        ) {
                            val action = liveAction ?: snapshot.value ?: return@AnimatedVisibility
                            val laneLive = transition.currentState == androidx.compose.animation.EnterExitState.Visible &&
                                transition.targetState == androidx.compose.animation.EnterExitState.Visible
                            Row(
                                modifier = if (liveAction == null) Modifier.clearAndSetSemantics { } else Modifier,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (shownActions.any { it.slot.ordinal < slot.ordinal }) {
                                    Box(Modifier.width(1.dp).height(22.dp).background(CalinoColors.OnFloat.copy(alpha = .28f)))
                                }
                                val saveButton = action.tone == ModalPillActionTone.Save && !action.status
                                val saveFill by animateColorAsState(
                                    if (saveButton) CalinoColors.SaveFill else Color.Transparent,
                                    tween(CalinoMotion.ContentEnterMillis), label = "save button fill",
                                )
                                val foreground = if (saveButton) CalinoColors.OnSave else CalinoColors.OnFloat
                                val tint by animateColorAsState(when (action.tone) {
                                    ModalPillActionTone.Neutral -> CalinoColors.OnFloat
                                    // Save buttons use their paired foreground. Status
                                    // icons stay green on the glass, lifted toward its
                                    // foreground so they remain readable there.
                                    ModalPillActionTone.Save -> if (saveButton) foreground else lerp(CalinoColors.Green, CalinoColors.OnFloat, .42f)
                                    ModalPillActionTone.Delete -> CalinoColors.Rose
                                }.copy(alpha = if (action.enabled || action.status) 1f else .45f), tween(CalinoMotion.ContentEnterMillis), label = "pill action tint")
                                val labelTint by animateColorAsState(
                                    foreground.copy(alpha = if (action.enabled || action.status) 1f else .45f),
                                    tween(CalinoMotion.ContentEnterMillis), label = "pill action label tint",
                                )
                                TextButton(
                                    // A half-faded action is still on its way in or out.
                                    // Taking a tap there would fire an action the person
                                    // cannot yet read.
                                    enabled = action.enabled && liveAction != null && laneLive && actionsLive && expanded && currentFace && !dismissConfirmationActive,
                                    onClick = action.onClick,
                                    interactionSource = if (action.holdInteraction) deleteInteraction else null,
                                    shape = RoundedCornerShape(CalinoShapes.Pill),
                                    colors = ButtonDefaults.textButtonColors(
                                        containerColor = saveFill,
                                        contentColor = labelTint,
                                        // Entrance/exit gates disable input, not paint. Only
                                        // a genuinely unavailable action should look disabled.
                                        disabledContainerColor = if (action.enabled || action.status) saveFill
                                            else saveFill.copy(alpha = if (saveButton) .3f else 0f),
                                        disabledContentColor = labelTint,
                                    ),
                                    modifier = Modifier
                                        // Only the floor of a tap target; the width above it
                                        // comes from the content.
                                        .widthIn(min = 48.dp)
                                        .heightIn(min = 48.dp)
                                        .padding(horizontal = if (saveButton) 6.dp else 0.dp, vertical = if (saveButton) 4.dp else 0.dp)
                                        .then(if (action.status) Modifier.clearAndSetSemantics {
                                            contentDescription = action.description
                                            liveRegion = LiveRegionMode.Polite
                                        } else Modifier.semantics { contentDescription = action.description }),
                                    contentPadding = PaddingValues(horizontal = if (action.icon != null) 4.dp else 14.dp),
                                ) {
                                    if (action.icon != null) {
                                        CalinoIcon(
                                            action.icon,
                                            tint = tint,
                                            modifier = Modifier.size(20.dp),
                                            contentDescription = null,
                                        )
                                    } else {
                                        AnimatedContent(
                                            targetState = action.label to action.leadingIcon,
                                            transitionSpec = { pillFaceTransition() },
                                            label = "pill action words",
                                        ) { (label, leadingIcon) ->
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (leadingIcon != null) {
                                                    CalinoIcon(leadingIcon, tint = tint, modifier = Modifier.padding(end = 8.dp).size(18.dp), contentDescription = null)
                                                }
                                                Text(
                                                    label,
                                                    color = labelTint,
                                                    style = CalinoTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Keep the same glass, backdrop, write trace and bottom anchor while the
    // action face grows into the question. No second pill or animation owner.
    var departingQuestion by remember { mutableStateOf(dismissConfirmationActive) }
    SideEffect { if (expanded) departingQuestion = dismissConfirmationActive }
    val showingQuestion = if (expanded) dismissConfirmationActive else departingQuestion
    val actionsForm: @Composable () -> Unit = {
        AnimatedContent(
            targetState = showingQuestion,
            transitionSpec = { pillFaceTransition() },
            contentAlignment = Alignment.BottomCenter,
            label = "unsaved changes pill",
        ) { asking ->
            if (asking) {
                UnsavedChangesPillContent(
                    onSave = { currentPrimary() },
                    onDiscard = onDiscardChanges,
                    onKeepEditing = onKeepEditing,
                    canSave = primaryEnabled,
                    interactive = dismissConfirmationActive && expanded && actionsLive,
                    modifier = Modifier.graphicsLayer { alpha = actionsAlpha },
                )
            } else Box(if (dismissConfirmationActive) Modifier.clearAndSetSemantics { } else Modifier) {
                normalActionsForm()
            }
        }
    }
    val questionCorner by androidx.compose.animation.core.animateDpAsState(
        if (dismissConfirmationActive && expanded) 24.dp else CalinoSpacing.ActionPillHeight / 2,
        CalinoMotion.standardSpatial(), label = "decision pill corner",
    )
    val pillShape = RoundedCornerShape(questionCorner)
    Layout(
        contents = listOf(addForm, actionsForm),
        modifier = modifier
            .graphicsLayer {
                scaleX = arrivalScale
                scaleY = arrivalScale
            }
            // A record saved from a modal is written while this pill is still
            // morphing back, so the trace runs on whatever shape is in the
            // lane rather than waiting for the root pill to take it over.
            .pillSaveTrace(saveTrace, questionCorner)
            .pillDeleteCountdown(
                progress = { maxOf(confirmationCountdown.value, holdCountdown.value) },
                active = deleteConfirmationActive || (deletePressed && deleteHoldToConfirm),
                color = CalinoColors.Rose,
            )
            .shadow(8.dp * CalinoColors.elevationAlpha, pillShape, clip = false)
            .clip(pillShape)
            // The same glass the root pill is made of. The lane records the
            // card behind it, so the pill stays translucent over a modal
            // exactly as it is over a root surface.
            .floatingPillSurface(
                backdrop = if (inPillLane) lane.backdrop else null,
                backdropOrigin = { lane.backdropOrigin },
                backdropBase = if (inPillLane) CalinoColors.Canvas else null,
            )
            .border(1.dp, CalinoColors.FloatBorder, pillShape),
    ) { (addMeasurables, actionMeasurables), constraints ->
        // The add shape is whatever its label measures -- the same label in
        // the same metrics the root pill wraps, so the two agree by
        // construction rather than by a number kept in step by hand.
        val add = addMeasurables.first().measure(Constraints(maxWidth = constraints.maxWidth))
        // Measure the animated face itself: intrinsic width bypasses its size animation.
        val requested = if (minExpandedWidth != Dp.Unspecified) minExpandedWidth.roundToPx() else 0
        val actions = actionMeasurables.first().measure(
            Constraints(
                minWidth = maxOf(requested, constraints.minWidth).coerceAtMost(constraints.maxWidth),
                maxWidth = constraints.maxWidth,
                maxHeight = constraints.maxHeight,
            ),
        )
        val reporting = lane.saveState != PillSaveState.Idle
        val collapsedWidth = if (anchorWidth > 0 && !reporting) anchorWidth else add.width
        val collapsedHeight = if (anchorHeight > 0 && !reporting) anchorHeight else add.height
        val width = androidx.compose.ui.util.lerp(collapsedWidth, actions.width, progress)
            .coerceIn(0, constraints.maxWidth)
        val height = androidx.compose.ui.util.lerp(collapsedHeight, actions.height, progress)
            .coerceIn(0, constraints.maxHeight)
        layout(width, height) {
            add.place((width - add.width) / 2, (height - add.height) / 2)
            actions.place((width - actions.width) / 2, (height - actions.height) / 2)
        }
    }
}

private class PillCountdownSnapshot(var progress: Float = 0f)

@Composable
private fun Modifier.pillDeleteCountdown(
    progress: () -> Float,
    active: Boolean,
    color: Color,
    strokeWidth: Dp = 3.dp,
    strength: Float = 1f,
): Modifier {
    val last = remember { PillCountdownSnapshot() }
    val alpha by animateFloatAsState(if (active) 1f else 0f, tween(CalinoMotion.ContentExitMillis), label = "pill delete ring fade")
    return drawWithContent {
        drawContent()
        // Timer ticks invalidate drawing only; rebuilding callback-bearing
        // action lists on every tick used to interrupt the confirmation fade.
        val shownProgress = if (active) progress().also { last.progress = it } else last.progress
        if (alpha > 0f && shownProgress > 0f) {
            drawPillEdge(
                color = color.copy(alpha = alpha * strength),
                start = .75f,
                sweep = shownProgress.coerceIn(0f, 1f),
                strokeWidthPx = strokeWidth.toPx(),
            )
        }
    }
}

private const val PillDeleteConfirmationMillis = 3_600
private const val PillDeleteHoldMillis = 900

/**
 * The destination preview revealed by an [AddPill] drag. Below the commit
 * threshold it stays outlined and muted; at the threshold it fills in, which is
 * the only cue that says "release now and you land here".
 */
@Composable
private fun SwipeDestinationChip(
    label: String,
    direction: Int,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val committed = progress >= 1f
    // Reaching the threshold used to flip the chip to solid ink, which read as
    // a different control appearing rather than the same one arming. It warms
    // to the accent instead, and animates rather than snapping.
    val background by animateColorAsState(
        if (committed) CalinoColors.Accent.copy(alpha = .16f) else CalinoColors.Panel,
        tween(CalinoMotion.FadeThroughMillis),
        label = "swipe destination fill",
    )
    val foreground by animateColorAsState(
        if (committed) CalinoColors.Accent else CalinoColors.Ink2,
        tween(CalinoMotion.FadeThroughMillis),
        label = "swipe destination tint",
    )
    val outline by animateColorAsState(
        CalinoColors.Accent.copy(alpha = if (committed) .38f else 0f),
        tween(CalinoMotion.FadeThroughMillis),
        label = "swipe destination outline",
    )
    val scale = .94f + .06f * progress
    Row(
        modifier
            .graphicsLayer {
                alpha = progress
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(CalinoShapes.Pill))
            .background(background)
            .border(1.dp, if (committed) outline else CalinoColors.Ink.copy(alpha = .12f), RoundedCornerShape(CalinoShapes.Pill))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (direction == -1) {
            CalinoIcon(CalinoIcon.Back, tint = foreground, modifier = Modifier.size(15.dp), contentDescription = null)
        }
        Text(label, color = foreground, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        if (direction == 1) {
            CalinoIcon(CalinoIcon.Forward, tint = foreground, modifier = Modifier.size(15.dp), contentDescription = null)
        }
    }
}

/** The hamburger that opens the root navigation sidebar from a screen header. */
@Composable
fun MenuButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val openNavigationLabel = stringResource(R.string.cal_open_navigation)
    Box(
        modifier
            // 44dp, not the 40dp this used to be: the UI requirements ask every
            // interactive control for a 44dp touch lane, and this one was under
            // it on every surface that has a header. The glyph is unchanged.
            .size(44.dp)
            .clip(RoundedCornerShape(CalinoShapes.Button))
            .calinoPressable(onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = openNavigationLabel },
        contentAlignment = Alignment.Center,
    ) {
        Icon(CalinoIcons.Menu, contentDescription = null, tint = CalinoColors.Ink2, modifier = Modifier.size(21.dp))
    }
}

@Composable
fun ZoomHandle(level: Int, caption: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val safeLevel = level.coerceIn(0, 2)
    val locale = LocalCalinoLocale
    val zoomDescription = stringResource(R.string.cal_change_calendar_zoom)
    val levelDescription = stringResource(R.string.cal_level_of_three, safeLevel + 1)
    val pressModifier = if (onClick != null) Modifier.calinoPressable(onClick = onClick) else Modifier
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .then(pressModifier)
            .semantics(mergeDescendants = true) {
                contentDescription = zoomDescription
                stateDescription = levelDescription
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(26.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(CalinoColors.Ink.copy(alpha = .14f)))
        Spacer(Modifier.width(10.dp))
        Text(caption.uppercase(locale), color = CalinoColors.Ink3, fontFamily = Mono, fontSize = 9.5.sp, lineHeight = 11.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.width(26.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(CalinoColors.Ink.copy(alpha = .14f)))
        Spacer(Modifier.width(10.dp))
        repeat(3) { index ->
            val active = index == safeLevel
            val width by animateDpAsState(if (active) 14.dp else 5.dp, tween(CalinoMotion.ContentEnterMillis), label = "zoom step width")
            Box(Modifier.width(width).height(5.dp).clip(RoundedCornerShape(3.dp)).background(if (active) CalinoColors.Accent else CalinoColors.Ink3.copy(alpha = .35f)))
            if (index < 2) Spacer(Modifier.width(3.dp))
        }
    }
}

@Composable
fun DetailRow(
    icon: CalinoIcon,
    label: String,
    value: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    /** Make phone numbers and email addresses in [value] tappable. Ignored when the whole row is already a button. */
    linkify: Boolean = false,
) {
    if (value.isNullOrBlank()) return
    val locale = LocalCalinoLocale
    val description = stringResource(R.string.cal_label_value, label, value)
    val pressModifier = if (onClick != null) Modifier.calinoPressable(onClick = onClick) else Modifier
    // Hoisted: a draw scope cannot read the palette's composition local.
    val hairline = CalinoColors.Line2
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .then(pressModifier)
            .drawBehind {
                val y = size.height - 1.dp.toPx()
                drawLine(hairline, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1.dp.toPx())
            }
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.width(26.dp).padding(top = 1.dp), contentAlignment = Alignment.TopStart) {
            CalinoIcon(icon, tint = CalinoColors.Ink3, modifier = Modifier.size(18.dp), contentDescription = null)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label.uppercase(locale), color = CalinoColors.Ink3, fontFamily = Mono, fontSize = 9.5.sp, lineHeight = 11.5.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
            val valueStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.5.sp, lineHeight = 21.75.sp)
            if (linkify && onClick == null) LinkedText(value, style = valueStyle, color = CalinoColors.Ink)
            else Text(value, color = CalinoColors.Ink, fontSize = 14.5.sp, lineHeight = 21.75.sp)
        }
    }
}

@Composable
fun DetailRows(rows: List<Triple<CalinoIcon, String, String>>, modifier: Modifier = Modifier) {
    Column(modifier) {
        rows.filter { it.third.isNotBlank() }.forEach { (icon, label, value) ->
            DetailRow(icon, label, value, Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun CalinoScrim(visible: Boolean, modifier: Modifier = Modifier, onDismiss: (() -> Unit)? = null) {
    val dismissLabel = stringResource(R.string.cal_dismiss)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(CalinoMotion.SurfaceFadeMillis)),
        exit = fadeOut(tween(CalinoMotion.ContentExitMillis)),
        modifier = modifier,
    ) {
        // No indication: a ripple on a window-sized scrim is a veil of its
        // own, washing everything behind the surface from the moment the
        // scrim is touched until the host is disposed.
        val interaction = remember { MutableInteractionSource() }
        Box(
            Modifier
                .fillMaxSize()
                .background(CalinoColors.Scrim)
                .then(
                    if (onDismiss != null) {
                        Modifier.clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Button,
                            onClick = onDismiss,
                        )
                    } else {
                        Modifier
                    },
                )
                .semantics { contentDescription = dismissLabel },
        )
    }
}

@Composable
fun CalinoSheet(visible: Boolean, onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val dismissSheetLabel = stringResource(R.string.cal_dismiss_sheet)
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(animationSpec = spring(dampingRatio = .85f, stiffness = 380f), initialOffsetY = { it }) + fadeIn(tween(CalinoMotion.ContentEnterMillis)),
        exit = slideOutVertically(animationSpec = spring(dampingRatio = .85f, stiffness = 380f), targetOffsetY = { it }) + fadeOut(tween(CalinoMotion.ContentExitMillis)),
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = CalinoShapes.Sheet, topEnd = CalinoShapes.Sheet),
            color = CalinoColors.Panel,
        ) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 30.dp)) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .heightIn(min = 44.dp)
                        .fillMaxWidth()
                        .semantics { contentDescription = dismissSheetLabel }
                        .clickable(role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(38.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(CalinoColors.Ink.copy(alpha = .16f)))
                }
                content()
            }
        }
    }
}

@Composable
fun CalinoIcon(icon: CalinoIcon, tint: Color = LocalContentColor.current, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Icon(
        imageVector = when (icon) {
            CalinoIcon.Back -> CalinoIcons.ChevronLeft
            CalinoIcon.Forward -> CalinoIcons.ChevronRight
            CalinoIcon.Down -> CalinoIcons.ChevronDown
            CalinoIcon.Plus -> CalinoIcons.Plus
            CalinoIcon.Search -> CalinoIcons.Search
            CalinoIcon.Calendar -> CalinoIcons.Calendar
            CalinoIcon.Repeat -> CalinoIcons.Repeat
            CalinoIcon.Check -> CalinoIcons.Check
            CalinoIcon.Cancelled -> CalinoIcons.Cancelled
            CalinoIcon.Pin -> CalinoIcons.Pin
            CalinoIcon.Note -> CalinoIcons.Note
            CalinoIcon.Users -> CalinoIcons.Users
            CalinoIcon.Edit -> CalinoIcons.Edit
            CalinoIcon.Trash -> CalinoIcons.Trash
            CalinoIcon.Bell -> CalinoIcons.Bell
            CalinoIcon.Filter -> CalinoIcons.Filter
            CalinoIcon.Clock -> CalinoIcons.Clock
            CalinoIcon.More -> CalinoIcons.More
            CalinoIcon.Globe -> CalinoIcons.Globe
            CalinoIcon.Paperclip -> CalinoIcons.Paperclip
        },
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier,
    )
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PreviewComponents() {
    var selected by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize().background(CalinoColors.Canvas).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EventChip("Design review", CalinoColors.Blue, variant = EventChipVariant.Tint)
        EventDots(listOf(CalinoColors.Rose, CalinoColors.Blue, CalinoColors.Green))
        AgendaRow("Design review", CalinoColors.Blue, "10:00 AM", "Studio", variant = AgendaRowVariant.Card)
        SegmentedControl(listOf("Open", "Scheduled", "Done"), selected, { selected = it })
        AddPill(
            label = "Add on Tuesday, May 19",
            canSwipe = { true },
            destinationLabel = { direction -> if (direction == 1) "Agenda" else "Month" },
        ) {}
    }
}
