package calino.malinov.ski

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.junit.Assert.assertTrue
import org.junit.Test

class JournalKeyboardTest : CalinoUiTest() {
    @Test fun existingNoteCaretStaysAboveKeyboard() {
        compose.openRoute("Journal")
        compose.onNodeWithContentDescription("Open journal entry Lunch with Mom").performScrollTo()
            .performTouchInput { click(percentOffset(.5f, .15f)) }
        compose.onNodeWithContentDescription("Edit journal entry").performClick()
        enterLongNote()
    }

    @Test fun newNoteCaretStaysAboveKeyboard() {
        compose.openRoute("Journal")
        compose.onNodeWithContentDescription("New entry. Swipe up for views").performClick()
        enterLongNote()
    }

    private fun keyboardTop(): Int {
        var top = -1
        compose.activityRule.scenario.onActivity { activity ->
            val decor = activity.window.decorView
            val insets = ViewCompat.getRootWindowInsets(decor)
            if (insets?.isVisible(WindowInsetsCompat.Type.ime()) == true) {
                top = decor.height - insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            }
        }
        return top
    }

    private fun enterLongNote() {
        val field = compose.onNodeWithContentDescription("Journal body")
        field.performScrollTo().performTouchInput { click(center) }
        compose.waitUntil(10_000) { keyboardTop() > 0 }
        val text = (1..18).joinToString("\n") { "Journal line " + it }
        field.performTextReplacement(text)
        field.performTextInput(" end")
        field.assertTextContains("Journal line 18 end", substring = true)
        assertCaretVisible(field, text.length + 4)

        // Picking a line earlier in the note must work in the other direction
        // too, without losing the text or leaving the cursor behind the IME.
        field.performTextInputSelection(TextRange(0))
        assertCaretVisible(field, 0)
        field.performTextInputSelection(TextRange(text.length + 4))
        assertCaretVisible(field, text.length + 4)
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        compose.waitUntil(10_000) { keyboardTop() < 0 }
        field.assertTextContains("Journal line 18 end", substring = true)
        compose.onNodeWithContentDescription("Save journal entry").performClick()
        awaitNoDescribed("Save journal entry")
    }

    private fun assertCaretVisible(field: SemanticsNodeInteraction, offset: Int) {
        compose.waitForIdle()
        // The text field grows in the form; the selected line should actually
        // land inside the clipped visible viewport, and above the IME.
        val layouts = mutableListOf<TextLayoutResult>()
        field.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val node = field.fetchSemanticsNode()
        val layout = layouts.single()
        val cursor = layout.getCursorRect(offset)
        val cursorBottom = node.positionInWindow.y + cursor.bottom
        val cursorTop = node.positionInWindow.y + cursor.top
        val visible = node.boundsInWindow
        assertTrue("cursor=[$cursorTop,$cursorBottom], field=$visible, IME top=${keyboardTop()}",
            cursorTop >= visible.top - 2 && cursorBottom <= visible.bottom + 2 && cursorBottom <= keyboardTop() + 2)
        val save = compose.onNodeWithContentDescription("Save journal entry").fetchSemanticsNode().boundsInWindow
        if (save.top > 0 && save.bottom <= keyboardTop() + 2) {
            assertTrue("cursor bottom=$cursorBottom, floating action=$save", cursorBottom <= save.top + 2)
        }
    }
}
