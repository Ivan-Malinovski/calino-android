package calino.malinov.ski.widget

import calino.malinov.ski.design.CalinoThemes
import calino.malinov.ski.state.CalinoPreferenceStore
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetBackgroundOpacityTest {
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

            store.saveWidgetBackgroundOpacity(40)
            WidgetSettings.refresh(store)
            assertEquals(40, WidgetSettings.backgroundOpacity)

            store.saveWidgetBackgroundOpacity(DEFAULT_WIDGET_BACKGROUND_OPACITY)
            WidgetSettings.refresh(store)
            assertEquals(DEFAULT_WIDGET_BACKGROUND_OPACITY, WidgetSettings.backgroundOpacity)
        } finally {
            store.saveWidgetBackgroundOpacity(original)
            WidgetSettings.refresh(store)
        }
    }
}
