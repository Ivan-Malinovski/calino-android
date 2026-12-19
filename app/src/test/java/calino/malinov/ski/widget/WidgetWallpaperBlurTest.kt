package calino.malinov.ski.widget

import androidx.compose.ui.graphics.toArgb
import calino.malinov.ski.design.CalinoThemes
import calino.malinov.ski.state.CalinoPreferenceStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetWallpaperBlurTest {
    @Test
    fun `One UI Home can blur every intermediate agenda opacity`() {
        for (opacity in 1..99) {
            assertTrue(shouldUseWidgetWallpaperBlur(WidgetContent.Agenda, true, opacity) { true })
        }
        assertFalse(shouldUseWidgetWallpaperBlur(WidgetContent.Agenda, true, 50) { false })
    }

    @Test
    fun `intermediate opacity produces a translucent ARGB canvas in both themes`() {
        for (canvas in listOf(CalinoThemes.PaperLight.Canvas, CalinoThemes.PaperDark.Canvas)) {
            for (opacity in 1..99) {
                val alpha = widgetCanvasColor(canvas, opacity).toArgb() ushr 24
                assertTrue("Opacity $opacity produced alpha $alpha", alpha in 1..254)
            }
        }
    }

    @Test
    fun `disabled blur endpoints and tasks skip the launcher lookup`() {
        val unexpectedLookup: () -> Boolean = { error("Launcher lookup should be skipped") }

        assertFalse(shouldUseWidgetWallpaperBlur(WidgetContent.Agenda, false, 50, unexpectedLookup))
        assertFalse(shouldUseWidgetWallpaperBlur(WidgetContent.Agenda, true, 0, unexpectedLookup))
        assertFalse(shouldUseWidgetWallpaperBlur(WidgetContent.Agenda, true, 100, unexpectedLookup))
        assertFalse(shouldUseWidgetWallpaperBlur(WidgetContent.Tasks, true, 50, unexpectedLookup))
    }

    @Test
    fun `refresh mirrors both changes to the saved preference`() {
        val store = CalinoPreferenceStore.InMemory
        val original = store.loadWidgetWallpaperBlur()
        try {
            WidgetSettings.refresh(store)
            assertFalse(WidgetSettings.wallpaperBlurEnabled)

            for (enabled in listOf(true, false)) {
                store.saveWidgetWallpaperBlur(enabled)
                WidgetSettings.refresh(store)
                assertEquals(enabled, WidgetSettings.wallpaperBlurEnabled)
            }
        } finally {
            store.saveWidgetWallpaperBlur(original)
            WidgetSettings.refresh(store)
        }
    }
}
