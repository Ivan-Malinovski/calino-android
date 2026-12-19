package calino.malinov.ski

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import calino.malinov.ski.design.CalinoColors
import calino.malinov.ski.design.CalinoTheme
import calino.malinov.ski.ui.components.CalinoIcon
import calino.malinov.ski.ui.components.WhenHero
import calino.malinov.ski.ui.components.heroInset
import calino.malinov.ski.ui.surfaces.TaskRow
import calino.malinov.ski.ui.surfaces.TaskTextAction
import calino.malinov.ski.util.CalinoTimeFormat
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class CompactDetailLayoutTest {
    @get:Rule val compose = createComposeRule()

    @Test fun clockSuffixesAndUntimedPromptFitAtLargeFontScale() {
        val today = LocalDate.of(2026, 5, 18)
        val start = LocalTime.of(10, 45)
        val end = LocalTime.of(14, 45)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.3f)) {
                CalinoTheme {
                    // A 320dp phone after sheet margins and content padding.
                    Column(Modifier.width(264.dp)) {
                        WhenHero(today, start, today, end, CalinoColors.Accent, false, Modifier.heroInset())
                        WhenHero(today, null, today, null, CalinoColors.Accent, false, Modifier.heroInset())
                    }
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val locale = context.resources.configuration.locales[0]
        for (time in listOf(start, end)) {
            val value = CalinoTimeFormat.TwelveHour.format(time, locale)
            assertFits(value.substringBeforeLast(' '))
            assertFits(value.substringAfterLast(' '))
        }
        assertFits(context.getString(R.string.cal_add_time))
    }

    @Test fun taskDateAndActionsStayReadableAndIndependentlyTappable() {
        val clicks = mutableListOf<String>()
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.3f)) {
                CalinoTheme {
                    Column(Modifier.width(264.dp)) {
                        TaskRow(
                            CalinoIcon.Calendar, "Mon, 21 Dec", true, "Choose date",
                            onClick = { clicks.add("date") },
                            onClear = { clicks.add("clear") },
                            clearDescription = "Remove due date",
                        ) {
                            TaskTextAction("Add start", "Choose start") { clicks.add("start") }
                        }
                    }
                }
            }
        }
        for (label in listOf("Mon, 21 Dec", "Add start", "Remove due date")) {
            assertEquals(1, assertFits(label).lineCount)
            compose.onNodeWithText(label).performClick()
        }
        compose.runOnIdle { assertEquals(listOf("date", "start", "clear"), clicks) }
    }

    private fun assertFits(text: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(text, useUnmergedTree = true).assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        // Compose may lay out a paragraph at the parent's full width even
        // when the Text node wraps its contents. Check the actual lines.
        val result = layouts.single()
        assertFalse("Truncated $text", result.didOverflowHeight)
        assertEquals(text.length, result.getLineEnd(result.lineCount - 1))
        repeat(result.lineCount) { line ->
            assertFalse("Ellipsized $text", result.isLineEllipsized(line))
            assertFalse("Clipped $text", result.getLineLeft(line) < 0f || result.getLineRight(line) > result.size.width)
        }
        return result
    }
}
