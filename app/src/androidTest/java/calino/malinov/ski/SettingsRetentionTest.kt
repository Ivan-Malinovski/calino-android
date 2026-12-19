package calino.malinov.ski

import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import calino.malinov.ski.CalinoTestActions.FixtureDate
import calino.malinov.ski.CalinoTestActions.WeekPager
import calino.malinov.ski.data.CalinoContainer
import calino.malinov.ski.data.model.NewJournal
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Settings state retention.
 *
 * Each test changes a preference, leaves the surface, and comes back -- the
 * round trip is the point. A preference that only holds while its own screen is
 * composed is the bug these exist to catch.
 *
 * Settings is a pager over its sections, so a section has to be opened by its
 * tab before its rows are reachable.
 */
@RunWith(AndroidJUnit4::class)
class SettingsRetentionTest : CalinoUiTest() {

    @Test fun everyAppearanceChoiceFitsAndDarkHoldsAcrossNavigation() {
        openSettingsSection(Display)
        compose.onNodeWithContentDescription("System theme preview").performScrollTo()
        // Pixels, not dp: Display size rescales density inside the app, so a
        // card's dp bounds and the root's would be in different units.
        val viewport = compose.onRoot().fetchSemanticsNode().boundsInRoot
        listOf("Light", "System", "Dark").forEach { name ->
            val choice = compose.onNodeWithContentDescription("$name theme preview")
            choice.assertIsDisplayed()
            val bounds = choice.fetchSemanticsNode().boundsInRoot
            assertTrue("$name appearance is clipped", bounds.left >= viewport.left && bounds.right <= viewport.right)
        }
        compose.onNodeWithContentDescription("Dark theme preview").performClick()
        compose.openRoute("Month")
        openSettingsSection(Display)
        compose.onNodeWithContentDescription("Dark theme preview").performScrollTo().assertIsSelected()
    }

    @Test fun searchOpensTheMatchingReminderSetting() {
        compose.openRoute("Settings")
        compose.onNodeWithTag("Search settings").assertDoesNotExist()
        compose.onNodeWithContentDescription("Search settings").performClick()
        compose.onNodeWithTag("Search settings").performTextInput("default reminder")
        compose.onNodeWithContentDescription("Open Default reminder in Reminders settings")
            .performClick()
        compose.onNodeWithContentDescription("Reminders settings").assertIsSelected()
        compose.onNodeWithContentDescription("Default reminder: None")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test fun searchTakesFocusAndFindsTheTourLanguageAndSamples() {
        compose.openRoute("Settings")
        compose.onNodeWithContentDescription("Search settings").performClick()
        val field = compose.onNodeWithTag("Search settings").assertIsFocused()
        field.performTextInput("tour")
        compose.onNodeWithContentDescription("Open Replay the tour in Advanced settings").assertIsDisplayed()
        field.performTextReplacement("language")
        val language = compose.onNodeWithContentDescription("Open Language in Display settings")
        if (android.os.Build.VERSION.SDK_INT >= 33) language.assertIsDisplayed() else language.assertDoesNotExist()
        field.performTextReplacement("demo")
        compose.onNodeWithContentDescription("Open Sample events in Calendars & sync settings").performClick()
        compose.onNodeWithContentDescription("Sample events toggle").assertIsDisplayed()
    }

    @Test fun sampleResetCanBeCancelledAndOnlyAsksWhenEdited() {
        val samples = CalinoContainer.get(compose.activity.applicationContext).fixtureRepository
        openSettingsSection("Calendars & sync")
        val toggle = compose.onNodeWithContentDescription("Sample events toggle")
        toggle.performScrollTo().assertIsOn().performClick()
        toggle.assertIsOff()
        compose.runOnIdle {
            runBlocking { samples.addJournal(NewJournal(FixtureDate, "Keep this", "Demo entry")) }
        }
        toggle.performClick()
        compose.onNodeWithText("Cancel").performClick()
        toggle.assertIsOff()
        assertTrue(samples.snapshot().journals.any { it.title == "Keep this" })
        toggle.performClick()
        compose.onNodeWithText("Reset demo").performClick()
        toggle.assertIsOn()
        assertFalse(samples.snapshot().journals.any { it.title == "Keep this" })
    }

    @Test fun aToggleHoldsAcrossNavigation() {
        openSettingsSection(Display)
        val weekNumbers = { compose.onNodeWithContentDescription("Show week numbers toggle") }
        // Week numbers default to on, so switching it off is the change that
        // has to survive -- and the direction a preference is easiest to lose.
        weekNumbers().performScrollTo().assertIsOn()
        weekNumbers().performClick()
        compose.waitForIdle()
        weekNumbers().assertIsOff()

        compose.openRoute("Month")
        compose.waitForIdle()
        openSettingsSection(Display)

        weekNumbers().performScrollTo().assertIsOff()
    }

    @Test fun aSegmentedChoiceHoldsAcrossNavigation() {
        openSettingsSection(Display)
        compose.onNodeWithContentDescription("First day of week: Sunday").performScrollTo().performClick()
        compose.waitForIdle()

        compose.openRoute("Month")
        compose.waitForIdle()
        openSettingsSection(Display)

        compose.onNodeWithContentDescription("First day of week: Sunday").performScrollTo().assertIsSelected()
    }

    /** A second selection interrupts the indicator spring without delaying state. */
    @Test fun aSegmentedChoiceCanReverseWhileMoving() {
        openSettingsSection(Display)
        compose.onNodeWithContentDescription("First day of week: Sunday").performScrollTo().performClick()
        compose.onNodeWithContentDescription("First day of week: Monday").performClick()
        compose.waitForIdle()

        compose.onNodeWithContentDescription("First day of week: Monday").assertIsSelected()
    }

    @Test fun aGridToggleHoldsAcrossNavigation() {
        openSettingsSection("Events & tasks")
        val hideCompleted = { compose.onNodeWithContentDescription("Hide completed or cancelled tasks toggle") }
        hideCompleted().performScrollTo().assertIsOff()
        hideCompleted().performClick()
        compose.waitForIdle()

        compose.openRoute("Tasks")
        compose.waitForIdle()
        openSettingsSection("Events & tasks")

        hideCompleted().performScrollTo().assertIsOn()
    }

    /**
     * The week start is not merely stored -- it re-keys the week pager. With
     * Sunday first, 17 May joins the week holding the fixture date, which it
     * does not when the week starts on Monday.
     */
    @Test fun theWeekStartChangesTheWeekStrip() {
        openSettingsSection(Display)
        compose.onNodeWithContentDescription("First day of week: Sunday").performScrollTo().performClick()
        compose.waitForIdle()

        compose.openRoute("Month")
        compose.waitForIdle()

        compose.dayCellIn(WeekPager, FixtureDate.minusDays(1)).assertIsDisplayed()
        compose.assertDaySelected(WeekPager, FixtureDate)
    }

    /** Turning the Journal surface off removes its navigation row. */
    @Test fun disablingJournalRemovesItsDestination() {
        openSettingsSection(Display)
        compose.onNodeWithContentDescription("Journal toggle").performScrollTo().performClick()
        compose.waitForIdle()

        compose.onNodeWithContentDescription("Open navigation").performClick()
        compose.waitForIdle()

        assertFalse("Journal row should be gone", compose.hasDescribedNode("Journal"))
    }

    /** ...and turning it back on restores it, rather than needing a relaunch. */
    @Test fun reenablingJournalRestoresItsDestination() {
        openSettingsSection(Display)
        val journal = { compose.onNodeWithContentDescription("Journal toggle") }
        journal().performScrollTo().performClick()
        compose.waitForIdle()
        journal().performClick()
        compose.waitForIdle()

        compose.openRoute("Journal")
        compose.waitForIdle()

        compose.onNodeWithContentDescription("Open journal entry A clear Monday").assertIsDisplayed()
    }

    private fun openSettingsSection(section: String) {
        compose.openRoute("Settings")
        compose.waitForIdle()
        compose.onNodeWithContentDescription("$section settings").performScrollTo().performClick()
        compose.waitForIdle()
    }

    private companion object {
        const val Display = "Display"
    }
}
