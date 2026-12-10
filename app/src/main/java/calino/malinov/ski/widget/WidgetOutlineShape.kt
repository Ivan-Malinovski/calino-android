package calino.malinov.ski.widget

import calino.malinov.ski.R
import kotlin.math.abs

/**
 * RemoteViews can tint a stroke drawable, but cannot change its corner radius.
 * Match the nearest resource to the launcher's scaled radius, and use that
 * same radius for the canvas so One UI shrinkage cannot clip the stroke.
 */
internal enum class WidgetOutlineShape(val radius: Int, val drawable: Int) {
    Radius20(20, R.drawable.widget_outline_20),
    Radius28(28, R.drawable.widget_outline_28),
    Radius36(36, R.drawable.widget_outline_36),
    Radius44(44, R.drawable.widget_outline_44),
    Radius50(50, R.drawable.widget_outline_50),
    ;

    companion object {
        fun forScale(scale: Float): WidgetOutlineShape =
            entries.minBy { abs(it.radius - 20f * scale) }
    }
}
