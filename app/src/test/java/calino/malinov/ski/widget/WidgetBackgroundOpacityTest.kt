package calino.malinov.ski.widget

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import calino.malinov.ski.design.CalinoThemes
import calino.malinov.ski.state.CalinoPreferenceStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetBackgroundOpacityTest {
    @Test
    fun `day heading backing is more opaque than the canvas only through 25 percent`() {
        for (opacity in 0..25) {
            assertTrue(checkNotNull(widgetDayHeadingBackingAlpha(opacity)) > opacity / 100f)
        }
        for (opacity in 26..100) {
            assertNull(widgetDayHeadingBackingAlpha(opacity))
        }
    }

    @Test
    fun `backed date text reaches 4 point 5 to 1 contrast over wallpaper in both themes`() {
        // A fully transparent widget exposes the backing to the widest range of wallpaper colors.
        val alpha = checkNotNull(widgetDayHeadingBackingAlpha(0))
        assertTrue(alpha < .78f)
        for (theme in listOf(CalinoThemes.PaperLight, CalinoThemes.PaperDark)) {
            for (wallpaper in listOf(Color.Black, Color.White)) {
                val fill = widgetPillFill(theme, alpha).compositeOver(wallpaper)
                val ink = theme.Ink.luminance()
                val background = fill.luminance()
                val ratio = (maxOf(ink, background) + .05f) / (minOf(ink, background) + .05f)
                assertTrue("${theme.id} over $wallpaper: $ratio", ratio >= 4.5f)
            }
        }
    }

    @Test
    fun `outline is optional and its alpha remains slightly higher than the canvas`() {
        for (opacity in 0 until 100) {
            assertTrue(widgetOutlineAlpha(opacity) > opacity / 100f)
        }
        assertEquals(1f, widgetOutlineAlpha(100), .00001f)
        assertEquals(20, WidgetOutlineShape.forScale(1f).radius)
        assertEquals(36, WidgetOutlineShape.forScale(7f / 4f).radius)

        val store = CalinoPreferenceStore.InMemory
        val original = store.loadWidgetOutline()
        try {
            store.saveWidgetOutline(false)
            WidgetSettings.refresh(store)
            assertFalse(WidgetSettings.showOutline)
            store.saveWidgetOutline(true)
            WidgetSettings.refresh(store)
            assertTrue(WidgetSettings.showOutline)
        } finally {
            store.saveWidgetOutline(original)
            WidgetSettings.refresh(store)
        }
    }

    @Test
    fun `canvas retains theme color but uses selected opacity`() {
        for (canvas in listOf(CalinoThemes.PaperLight.Canvas, CalinoThemes.PaperDark.Canvas)) {
            assertEquals(canvas, widgetCanvasColor(canvas, DEFAULT_WIDGET_BACKGROUND_OPACITY))
            assertEquals(canvas.copy(alpha = 0f), widgetCanvasColor(canvas, 0))
            assertEquals(canvas.copy(alpha = .4f), widgetCanvasColor(canvas, 40))
            assertEquals(canvas, widgetCanvasColor(canvas, 120))
        }
    }

    @Test
    fun `widget state refresh reads saved opacity and can return to default`() {
        val store = CalinoPreferenceStore.InMemory
        val original = store.loadWidgetBackgroundOpacity()
        try {
            WidgetSettings.refresh(store)
            assertEquals(original, WidgetSettings.backgroundOpacity)

            store.saveWidgetBackgroundOpacity(25)
            WidgetSettings.refresh(store)
            assertEquals(25, WidgetSettings.backgroundOpacity)
            assertTrue(CalinoWidgetColors.dayHeadingBacking(WidgetSettings.backgroundOpacity) != null)

            store.saveWidgetBackgroundOpacity(DEFAULT_WIDGET_BACKGROUND_OPACITY)
            WidgetSettings.refresh(store)
            assertEquals(DEFAULT_WIDGET_BACKGROUND_OPACITY, WidgetSettings.backgroundOpacity)
            assertNull(CalinoWidgetColors.dayHeadingBacking(WidgetSettings.backgroundOpacity))
        } finally {
            store.saveWidgetBackgroundOpacity(original)
            WidgetSettings.refresh(store)
        }
    }
}
