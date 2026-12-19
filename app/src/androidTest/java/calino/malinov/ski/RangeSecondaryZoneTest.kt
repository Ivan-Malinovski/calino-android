package calino.malinov.ski

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import calino.malinov.ski.design.CalinoTheme
import calino.malinov.ski.state.CalinoPreferences
import calino.malinov.ski.state.LocalCalinoPreferences
import calino.malinov.ski.ui.range.RangePagerTag
import calino.malinov.ski.ui.range.RangeScreen
import calino.malinov.ski.util.CalinoRangeMode
import calino.malinov.ski.util.CalinoTimeFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

class RangeSecondaryZoneTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(CalinoResetRule()).around(compose)

    @Test fun oneDayRailFollowsPagingAcrossAnOffsetChange() = checkPaging(CalinoRangeMode.OneDay)

    @Test fun threeDayRailUsesTheFirstDateEvenWhenTheOffsetChangesMidRange() =
        checkPaging(CalinoRangeMode.ThreeDay)

    private fun checkPaging(mode: CalinoRangeMode) {
        val device = ZoneId.systemDefault()
        val clock = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
        fun noon(day: LocalDate, zone: ZoneId) =
            day.atTime(12, 0).atZone(device).withZoneSameInstant(zone).format(clock)

        // US clocks advance March 8. Use UTC as the other clock if the
        // emulator also follows US daylight time. Never change its zone.
        val march7 = LocalDate.of(2026, 3, 7)
        val other = listOf(ZoneId.of("America/New_York"), ZoneId.of("UTC")).first {
            noon(march7, it) != noon(march7.plusDays(3), it)
        }
        val first = (0L..2L).map { march7.plusDays(it) }.first {
            noon(it, other) != noon(it.plusDays(1), other)
        }
        val preferences = CalinoPreferences(
            rangeMode = mode, secondaryZoneId = other.id, timeFormat = CalinoTimeFormat.TwentyFourHour,
        )
        compose.setContent {
            CalinoTheme {
                CompositionLocalProvider(LocalCalinoPreferences provides preferences) {
                    RangeScreen(
                        events = emptyList(), tasks = emptyList(), initialDate = first,
                        onOpenMenu = {}, onDateChanged = {}, onFirstVisibleDayChanged = {},
                        onEventClick = { _, _ -> }, onEventAction = { _, _ -> }, onEventDrop = { _, _ -> },
                        onEventTimeDrop = { _, _ -> }, onEventResize = { _, _ -> }, onCreateEventAt = {},
                        onTaskClick = {}, onTaskAction = { _, _ -> }, onTaskDone = { _, _ -> },
                        onAddWeekTask = { _, _, _ -> false }, onWeekTaskDetails = { _, _, _ -> },
                        onTaskSchedule = { _, _, _ -> }, onTaskWeek = { _, _, _ -> },
                        taskIsWritable = { false }, onWeekPopoverVisibilityChange = {},
                    )
                }
            }
        }
        fun assertRail(day: LocalDate) {
            compose.waitForIdle()
            compose.onNodeWithTag("range-secondary-hour-12").assertIsDisplayed().assertTextEquals(noon(day, other))
        }
        assertRail(first)
        compose.onNodeWithTag(RangePagerTag).performTouchInput { swipeLeft() }
        assertRail(first.plusDays(mode.dayCount.toLong()))
        compose.onNodeWithTag(RangePagerTag).performTouchInput { swipeRight() }
        assertRail(first)
    }
}
