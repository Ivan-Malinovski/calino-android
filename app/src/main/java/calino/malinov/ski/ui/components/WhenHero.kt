package calino.malinov.ski.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import calino.malinov.ski.util.CalinoTimeFormat
import calino.malinov.ski.util.parseTypedDate
import calino.malinov.ski.util.parseTypedTime
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.design.CalinoTypography
import calino.malinov.ski.R
import calino.malinov.ski.state.LocalTimeFormat
import calino.malinov.ski.util.formatCalinoDuration
import calino.malinov.ski.util.LocalCalinoLocale
import calino.malinov.ski.util.localizedDateFormatter
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit


/**
 * The when-block, given the weight the thing it says deserves.
 *
 * An event is mostly its time, and a metadata row spelling "Time: 14:00 – 15:00"
 * in body text gives that the same voice as a reminder offset. Here the clock
 * face is the display numeral and everything around it -- the day, the span --
 * is the quiet part, which is also the reading order someone glancing at the
 * card actually wants.
 *
 * One composable serves the detail card and the editor, because two surfaces
 * that state the same fact in different type is exactly how the old date/time
 * row and the editor's start/end columns drifted apart.
 *
 * Every handler is nullable: a null one leaves that piece as plain text rather
 * than an inert button, so a read-only host shows no affordance it cannot
 * honour.
 */
@Composable
fun WhenHero(
    startDate: LocalDate,
    startTime: LocalTime?,
    endDate: LocalDate?,
    endTime: LocalTime?,
    accent: Color,
    // Stated rather than inferred from a null start time: an event being
    // written has no time yet and is not all-day, and inferring it left a new
    // event showing the all-day block with no way to give it a time.
    allDay: Boolean,
    modifier: Modifier = Modifier,
    onStartDate: (() -> Unit)? = null,
    onStartTime: (() -> Unit)? = null,
    onEndDate: (() -> Unit)? = null,
    onEndTime: (() -> Unit)? = null,
    onAllDay: (() -> Unit)? = null,
    /** Typed by hand after a long press on the start clock or day; null keeps them tap-only. */
    onStartTimeTyped: ((LocalTime) -> Unit)? = null,
    onStartDateTyped: ((LocalDate) -> Unit)? = null,
    onEndTimeTyped: ((LocalTime) -> Unit)? = null,
    onEndDateTyped: ((LocalDate) -> Unit)? = null,
    /**
     * Sliding sideways by quarter hours: minutes to move the start and the end.
     * A clock slides alone; the rule between them slides both.
     */
    onSlide: ((startMinutes: Int, endMinutes: Int) -> Unit)? = null,
    /** The length when the ends are in different zones and their wall times cannot be subtracted. */
    spanMinutes: Int? = null,
) {
    if (allDay) {
        AllDayHero(startDate, endDate, accent, modifier, onStartDate, onEndDate, onAllDay)
    } else {
        TimedHero(startDate, startTime, endDate, endTime, accent, modifier, onStartDate, onStartTime, onEndDate, onEndTime, onAllDay, spanMinutes,
            onStartTimeTyped, onStartDateTyped, onEndTimeTyped, onEndDateTyped, onSlide)
    }
}

@Composable
private fun TimedHero(
    startDate: LocalDate,
    startTime: LocalTime?,
    endDate: LocalDate?,
    endTime: LocalTime?,
    accent: Color,
    modifier: Modifier,
    onStartDate: (() -> Unit)?,
    onStartTime: (() -> Unit)?,
    onEndDate: (() -> Unit)?,
    onEndTime: (() -> Unit)?,
    onAllDay: (() -> Unit)?,
    span: Int?,
    onStartTimeTyped: ((LocalTime) -> Unit)?,
    onStartDateTyped: ((LocalDate) -> Unit)?,
    onEndTimeTyped: ((LocalTime) -> Unit)?,
    onEndDateTyped: ((LocalDate) -> Unit)?,
    onSlide: ((Int, Int) -> Unit)?,
) {
    val finish = endDate ?: startDate
    val context = LocalContext.current
    // Both faces are hung from the top rather than centred, so a day line that
    // wraps on one side cannot slide the numerals out of line with each other.
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        HeroClock(
            time = startTime,
            date = startDate,
            align = Alignment.Start,
            label = stringResource(R.string.cal_start),
            placeholder = stringResource(R.string.cal_add_time),
            onTime = onStartTime,
            onDate = onStartDate,
            onTimeTyped = onStartTimeTyped,
            onDateTyped = onStartDateTyped,
            onSlide = onSlide?.let { slide -> { minutes -> slide(minutes, 0) } },
            modifier = Modifier.weight(1f),
        )
        SpanRule(
            label = startTime?.let { from ->
                endTime?.let { formatCalinoDuration(context, span ?: spanMinutes(startDate, from, finish, it)) }
            } ?: "—",
            accent = accent,
            onAllDay = onAllDay,
            modifier = Modifier.quarterSwipe(startTime, onSlide?.takeIf { endTime != null }?.let { slide -> { minutes -> slide(minutes, minutes) } }),
        )
        HeroClock(
            time = endTime,
            date = finish,
            align = Alignment.End,
            label = stringResource(R.string.cal_end),
            onTime = onEndTime,
            onDate = onEndDate,
            onTimeTyped = onEndTimeTyped.takeIf { onEndTime != null },
            onDateTyped = onEndDateTyped.takeIf { onEndDate != null },
            onSlide = onSlide?.takeIf { onEndTime != null }?.let { slide -> { minutes -> slide(0, minutes) } },
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * The span in minutes, taking a midnight rollover into account: an end time
 * earlier than the start on the same day is tomorrow, not a negative duration.
 */
private fun spanMinutes(startDate: LocalDate, start: LocalTime, endDate: LocalDate, end: LocalTime): Int {
    val minutes = Duration.between(startDate.atTime(start), endDate.atTime(end)).toMinutes()
    return (if (minutes < 0) minutes + Duration.ofDays(1).toMinutes() else minutes).toInt()
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RowScope.HeroClock(
    time: LocalTime?,
    date: LocalDate?,
    align: Alignment.Horizontal,
    label: String,
    onTime: (() -> Unit)?,
    onDate: (() -> Unit)?,
    modifier: Modifier,
    placeholder: String = "—",
    onTimeTyped: ((LocalTime) -> Unit)? = null,
    onDateTyped: ((LocalDate) -> Unit)? = null,
    onSlide: ((Int) -> Unit)? = null,
) {
    val locale = LocalCalinoLocale
    val tour = calino.malinov.ski.state.LocalCalinoTour.current
    val dayFormat = localizedDateFormatter("EEE, d MMM")
    var typingTime by remember { mutableStateOf(false) }
    var typingDate by remember { mutableStateOf(false) }
    val format = LocalTimeFormat
    // The 12-hour clock's meridiem is not part of the numeral: at display size
    // it doubles the column's width and pulls the two faces out of alignment.
    val text = time?.let { format.format(it, locale) } ?: placeholder
    val timeDescription = stringResource(R.string.cal_time_value_description, label, text)
    val split = if (time == null) -1 else text.lastIndexOf(' ')
    val numerals = if (split > 0) text.take(split) else text
    val meridiem = if (split > 0) text.drop(split + 1) else null
    val clockStyle = CalinoTypography.displayLarge.copy(fontSize = 32.sp, lineHeight = 40.sp)
    Column(modifier, horizontalAlignment = align) {
        if (typingTime && onTimeTyped != null) {
            InlineEntry(
                style = clockStyle,
                placeholder = time?.let { format.format(it, locale) } ?: format.format(LocalTime.of(14, 0), locale),
                keyboardType = if (format == CalinoTimeFormat.TwentyFourHour) KeyboardType.Number else KeyboardType.Ascii,
                align = align,
                label = stringResource(R.string.cal_time_value_label, label),
                minHeight = 40.dp,
                commit = { typed -> parseTypedTime(typed, locale)?.also(onTimeTyped) != null },
                onClose = { typingTime = false },
            )
        } else {
            Row(
                Modifier
                    .heightIn(min = 44.dp)
                    .quarterSwipe(time, onSlide)
                    .onGloballyPositioned { if (align == Alignment.Start && time != null) tour.startClockCenter = it.boundsInRoot().center }
                    .pressable(onTime, onTimeTyped?.let { { typingTime = true } })
                    .semantics { contentDescription = timeDescription },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Measure the suffix first. The clock face can shrink to the
                // space left over, but an AM/PM marker must never be clipped.
                BasicText(
                    text = numerals,
                    modifier = Modifier.weight(1f, fill = false),
                    style = if (time == null) {
                        CalinoTypography.displayMedium.copy(color = CalinoColors.Ink3, lineHeight = 24.sp)
                    } else {
                        clockStyle.copy(color = CalinoColors.Ink)
                    },
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 14.sp,
                        maxFontSize = if (time == null) 22.sp else 32.sp,
                        stepSize = 1.sp,
                    ),
                    maxLines = if (time == null) 2 else 1,
                )
                meridiem?.let {
                    Text(
                        it,
                        style = CalinoTypography.labelSmall,
                        color = CalinoColors.Ink2,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                    )
                }
            }
        }
        if (typingDate && onDateTyped != null && date != null) {
            InlineEntry(
                style = CalinoTypography.labelSmall,
                placeholder = date.format(dayFormat).uppercase(locale),
                keyboardType = KeyboardType.Ascii,
                align = align,
                label = stringResource(R.string.cal_date_value_label, label),
                minHeight = 28.dp,
                commit = { typed -> parseTypedDate(typed, date)?.also(onDateTyped) != null },
                onClose = { typingDate = false },
            )
        } else date?.let {
            val dateDescription = stringResource(R.string.cal_date_value_description, label, it.format(dayFormat))
            Text(
                it.format(dayFormat).uppercase(locale),
                style = CalinoTypography.labelSmall,
                color = CalinoColors.Ink3,
                textAlign = if (align == Alignment.End) TextAlign.End else TextAlign.Start,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .pressable(onDate, onDateTyped?.let { { typingDate = true } })
                    .padding(top = 2.dp)
                    .semantics { contentDescription = dateDescription },
            )
        }
    }
}

/**
 * The bridge between the two anchors: a label over a hairline that spans the
 * gap the same way the event spans the day. It is also where the all-day
 * switch lives, so the timed and all-day heroes have the same silhouette and
 * the toggle never costs a metadata row of its own.
 */
@Composable
private fun SpanRule(
    label: String,
    accent: Color,
    onAllDay: (() -> Unit)?,
    modifier: Modifier = Modifier,
    action: String? = null,
    // Nudges the rule down against faces that are hung from the top. A row
    // that centres its anchors instead needs none, or the rule drifts below
    // them and lands on the block's bottom edge.
    topPadding: Dp = 12.dp,
) {
    val actionLabel = action ?: stringResource(R.string.cal_make_all_day)
    val durationDescription = stringResource(R.string.cal_duration_label, label)
    Column(
        modifier
            .width(72.dp)
            .then(if (onAllDay != null) Modifier.clickable(role = Role.Button, onClick = onAllDay) else Modifier)
            .semantics { contentDescription = if (onAllDay != null) actionLabel else durationDescription }
            .padding(top = topPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            style = CalinoTypography.bodySmall,
            color = CalinoColors.Ink2,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.fillMaxWidth().height(7.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 3.dp).height(1.dp).background(CalinoColors.Ink.copy(alpha = .18f)))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box(Modifier.size(7.dp).background(accent, CircleShape))
                Box(Modifier.size(7.dp).background(accent, CircleShape))
            }
        }
    }
}

/**
 * A day, in the same register the clock faces use: the day of the month as the
 * numeral and the rest of the date in the quiet voice beside it.
 *
 * Setting the date in the title's own serif, one size larger than the title,
 * is what made the all-day card read as being about the day rather than about
 * the event. A numeral does not compete with a name.
 */
@Composable
private fun DayAnchor(
    date: LocalDate,
    label: String,
    onDate: (() -> Unit)?,
    modifier: Modifier = Modifier,
    // The closing anchor hugs the measure's right edge the way the closing
    // clock face does; left-aligned in its own half, it stopped short of the
    // edge every other element on the card lines up with.
    align: Alignment.Horizontal = Alignment.Start,
) {
    val locale = LocalCalinoLocale
    val allDayFormat = localizedDateFormatter("EEEE d MMMM")
    val shortMonthFormat = localizedDateFormatter("MMM")
    val dateDescription = stringResource(R.string.cal_date_value_description, label, date.format(allDayFormat))
    Row(
        modifier
            .then(if (onDate != null) Modifier.clickable(role = Role.Button, onClick = onDate) else Modifier)
            .semantics { contentDescription = dateDescription },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (align == Alignment.End) {
            Arrangement.spacedBy(11.dp, Alignment.End)
        } else {
            Arrangement.spacedBy(11.dp)
        },
    ) {
        Text(
            date.dayOfMonth.toString(),
            style = CalinoTypography.displayLarge.copy(fontSize = 32.sp, lineHeight = 40.sp),
            color = CalinoColors.Ink,
            maxLines = 1,
            softWrap = false,
        )
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            // Short forms, and no year: the same vocabulary the timed hero's
            // day line uses, and the only one that fits two anchors and a rule
            // inside the card's text measure without breaking a word in half.
            Text(
                date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).uppercase(locale),
                style = CalinoTypography.labelSmall,
                color = CalinoColors.Ink2,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                date.format(shortMonthFormat).uppercase(locale),
                style = CalinoTypography.labelSmall,
                color = CalinoColors.Ink3,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun AllDayHero(
    startDate: LocalDate,
    endDate: LocalDate?,
    accent: Color,
    modifier: Modifier,
    onStartDate: (() -> Unit)?,
    onEndDate: (() -> Unit)?,
    onAllDay: (() -> Unit)?,
) {
    val finish = endDate?.takeIf { it != startDate }
    val allDayActionLabel = stringResource(R.string.cal_all_day_give_it_time)
    if (finish != null) {
        // A span takes the timed hero's silhouette exactly -- anchor, rule,
        // anchor -- so the two cards read as one component in two states.
        val days = ChronoUnit.DAYS.between(startDate, finish).toInt() + 1
        Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            DayAnchor(startDate, stringResource(R.string.cal_start), onStartDate, Modifier.weight(1f))
            // Both day anchors lead with their numeral, so the rule needs its
            // own gutter; the timed row gets this for free from the end face
            // being right-aligned.
            SpanRule(
                pluralStringResource(R.plurals.cal_day_span_count, days, days),
                accent,
                onAllDay,
                modifier = Modifier.padding(horizontal = 12.dp),
                action = allDayActionLabel,
                topPadding = 0.dp,
            )
            DayAnchor(finish, stringResource(R.string.cal_end), onEndDate, Modifier.weight(1f), align = Alignment.End)
        }
    } else {
        // One day has nothing to put in a second column, so it does not pretend
        // to: the cluster stays left and the all-day tag rides the numeral's
        // own line rather than stacking another mono kicker under the title.
        Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            DayAnchor(startDate, stringResource(R.string.cal_start), onStartDate)
            if (onAllDay != null) {
                Row(
                    Modifier
                        .padding(start = 16.dp)
                        .heightIn(min = 44.dp)
                        .clickable(role = Role.Button, onClick = onAllDay)
                        .semantics { contentDescription = allDayActionLabel },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Box(Modifier.size(5.dp).background(accent, CircleShape))
                    Text(stringResource(R.string.cal_all_day_caps), style = CalinoTypography.labelSmall, color = CalinoColors.Ink3)
                }
            }
            // A single day still has to be extendable: without this the end
            // picker is only reachable on events that already span days.
            if (onEndDate != null) {
                val addEndLabel = stringResource(R.string.cal_add_end_date)
                Spacer(Modifier.weight(1f))
                Text(
                    addEndLabel,
                    style = CalinoTypography.labelSmall,
                    color = CalinoColors.Ink3,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(role = Role.Button, onClick = onEndDate)
                        .wrapContentHeight(Alignment.CenterVertically),
                )
            }
        }
    }
}

/**
 * Align with the metadata text when possible. On narrow cards, give the two
 * clocks up to 116dp each as well as the 72dp span before reserving gutters.
 */
internal fun Modifier.heroInset(): Modifier = layout { measurable, constraints ->
    val preferredInset = 40.dp.roundToPx()
    val inset = ((constraints.maxWidth - 304.dp.roundToPx()) / 2).coerceIn(0, preferredInset)
    val content = measurable.measure(constraints.offset(horizontal = -2 * inset))
    layout(content.width + 2 * inset, content.height) { content.placeRelative(inset, 0) }
}

/** The tint block a hero sits on, so the card and the editor share one shell. */
@Composable
fun HeroMasthead(
    tint: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(tint)
            // Starts on the metadata rows' text rather than their icon column:
            // 18dp of row inset, the 22dp icon and the 16dp gap after it. The
            // icons are a gutter, and a title hanging in it reads as indented
            // from the card rather than aligned to anything.
            .padding(horizontal = 16.dp)
            .heroInset()
            .padding(top = 4.dp, bottom = 8.dp),
    ) { content() }
}

/** A tap opens the picker; a long press, where typing is offered, types in place. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Modifier.pressable(onClick: (() -> Unit)?, onLongClick: (() -> Unit)?): Modifier = when {
    onClick == null -> this
    onLongClick == null -> clickable(role = Role.Button, onClick = onClick)
    else -> combinedClickable(role = Role.Button, onLongClickLabel = stringResource(R.string.cal_type), onLongClick = onLongClick, onClick = onClick)
}

/**
 * The clock or day, typed over in place and in the same type it is shown in.
 * Done or leaving the field keeps what reads as a time or date; anything else
 * quietly puts the old value back.
 */
@Composable
private fun InlineEntry(
    style: ComposeTextStyle,
    placeholder: String,
    keyboardType: KeyboardType,
    align: Alignment.Horizontal,
    label: String,
    minHeight: Dp,
    commit: (String) -> Boolean,
    onClose: () -> Unit,
) {
    var value by remember { mutableStateOf("") }
    var focused by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val finish = {
        if (value.isNotBlank()) commit(value)
        onClose()
    }
    val textAlign = if (align == Alignment.End) TextAlign.End else TextAlign.Start
    BasicTextField(
        value = value,
        onValueChange = { value = it },
        singleLine = true,
        textStyle = style.copy(color = CalinoColors.Ink, textAlign = textAlign),
        cursorBrush = SolidColor(CalinoColors.Accent),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { finish() }),
        modifier = Modifier
            .widthIn(min = 64.dp, max = 160.dp)
            .heightIn(min = minHeight)
            .focusRequester(focus)
            .onFocusChanged {
                if (focused && !it.isFocused) finish()
                focused = it.isFocused
            }
            .semantics { contentDescription = label },
        decorationBox = { inner ->
            Box(contentAlignment = if (align == Alignment.End) Alignment.BottomEnd else Alignment.BottomStart) {
                if (value.isEmpty()) {
                    Text(placeholder, style = style.copy(textAlign = textAlign), color = CalinoColors.Ink3.copy(alpha = .45f), maxLines = 1, softWrap = false)
                }
                inner()
            }
        },
    )
}

/** Drag distance per quarter hour when sliding a clock sideways. */
private val QuarterStep = 22.dp

/**
 * Sliding sideways moves [time] by quarter hours, live under the finger:
 * right is later, left earlier. The first step lands on the next quarter, so
 * 14:07 goes to 14:15 rather than 14:22. [onMove] gets the minutes moved.
 */
@Composable
private fun Modifier.quarterSwipe(time: LocalTime?, onMove: ((Int) -> Unit)?): Modifier {
    if (time == null || onMove == null) return this
    val haptics = LocalHapticFeedback.current
    val current by rememberUpdatedState(time)
    val move by rememberUpdatedState(onMove)
    val tour = calino.malinov.ski.state.LocalCalinoTour.current
    return pointerInput(Unit) {
        val stepPx = QuarterStep.toPx()
        var travel = 0f
        var at = current
        detectHorizontalDragGestures(onDragStart = { travel = 0f; at = current }) { change, dx ->
            // Consumed from the first pixel, so a card or page swipe behind never takes it.
            change.consume()
            travel += dx
            while (kotlin.math.abs(travel) >= stepPx) {
                val later = travel > 0
                travel -= if (later) stepPx else -stepPx
                val next = stepQuarter(at, later)
                move(quarterDelta(at, next))
                tour.report(calino.malinov.ski.state.TourEvent.ClockSlid)
                at = next
                haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
            }
        }
    }
}

internal fun stepQuarter(time: LocalTime, later: Boolean): LocalTime {
    val minutes = time.hour * 60 + time.minute
    val next = if (later) minutes / 15 * 15 + 15 else (minutes + 14) / 15 * 15 - 15
    return LocalTime.of(Math.floorMod(next, 24 * 60) / 60, Math.floorMod(next, 24 * 60) % 60)
}

/** Signed minutes from [from] to [to], the short way round midnight. */
private fun quarterDelta(from: LocalTime, to: LocalTime): Int {
    val raw = Math.floorMod(to.toSecondOfDay() / 60 - from.toSecondOfDay() / 60, 24 * 60)
    return if (raw > 12 * 60) raw - 24 * 60 else raw
}
