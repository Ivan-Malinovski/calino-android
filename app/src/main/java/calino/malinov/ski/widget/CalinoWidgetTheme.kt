package calino.malinov.ski.widget

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.glance.color.ColorProvider as dayNightColor
import androidx.glance.unit.ColorProvider
import calino.malinov.ski.design.CalinoPalette
import calino.malinov.ski.design.CalinoThemes

internal fun widgetCanvasColor(canvas: Color, opacity: Int): Color =
    canvas.copy(alpha = canvas.alpha * (opacity.coerceIn(0, 100) / 100f))

internal fun widgetOutlineAlpha(opacity: Int): Float =
    .18f + .82f * (opacity.coerceIn(0, 100) / 100f)

internal fun widgetDayHeadingBackingAlpha(opacity: Int): Float? =
    if (opacity <= 25) .70f else null

private const val PillInkPercent = .08f

internal fun widgetPillFill(theme: CalinoPalette, alpha: Float): Color =
    theme.Ink.copy(alpha = PillInkPercent).compositeOver(theme.Canvas).copy(alpha = alpha)

/**
 * The widget's colours.
 *
 * Glance runs in the launcher's process and cannot see the app's Compose theme
 * or its composition locals, so the palette has to be restated here as
 * explicit day/night pairs -- but the values are *read* from [CalinoThemes]
 * rather than retyped, so a palette edit reaches the widget with no second
 * place to remember. (Glance's resource-id colour overload would be the other
 * route, but it is `RestrictTo` its own library group.)
 *
 * The static loading and preview layouts in `res/layout/` cannot reach Kotlin
 * at all, so they restate the few tokens they need in `values/colors.xml` and
 * `values-night/colors.xml`, each with the palette field named beside it.
 *
 * Day/night follows the system rather than the app's theme preference: the
 * widget sits on the launcher's wallpaper, not on Calino's canvas, and a light
 * widget on a dark home screen reads as a bug. Honouring the in-app choice
 * would need a durable flag the launcher's process can read, which is not worth
 * the file.
 *
 * `Ink3` therefore keeps light's 2.7:1 value: correcting it only here would
 * make the widget disagree with every other surface. That is TODO item 16's to
 * fix, across all of them at once.
 */
internal object CalinoWidgetColors {

    private val light = CalinoThemes.PaperLight
    private val dark = CalinoThemes.PaperDark

    private fun pair(day: Color, night: Color): ColorProvider = dayNightColor(day, night)

    /** Tint only the canvas; text, markers, and cards keep their original contrast. */
    fun canvas(opacity: Int): ColorProvider =
        pair(widgetCanvasColor(light.Canvas, opacity), widgetCanvasColor(dark.Canvas, opacity))
    val ink = pair(light.Ink, dark.Ink)
    val ink2 = pair(light.Ink2, dark.Ink2)
    val ink3 = pair(light.Ink3, dark.Ink3)
    val accent = pair(light.Accent, dark.Accent)

    fun dayHeadingBacking(opacity: Int): ColorProvider? {
        val alpha = widgetDayHeadingBackingAlpha(opacity) ?: return null
        return pair(widgetPillFill(light, alpha), widgetPillFill(dark, alpha))
    }

    // A restrained tint of the theme's ink, with a higher alpha than its canvas.
    fun outline(opacity: Int, night: Boolean): Color {
        val theme = if (night) dark else light
        val inkAlpha = if (night) .20f else .14f
        return theme.Ink.copy(alpha = inkAlpha).compositeOver(theme.Canvas)
            .copy(alpha = widgetOutlineAlpha(opacity))
    }

    /**
     * The floating header and footer pills' fill.
     *
     * Translucent, like the app's own pill, so rows scroll visibly beneath it.
     * Only the ink-over-canvas colour is flattened first (for the same reason
     * [line] is); the alpha is then applied once on top of that. There is no
     * blur: a widget is a `RemoteViews` hierarchy and cannot sample or blur what
     * is behind it, so the translucency is kept modest to keep the label legible
     * over a passing title.
     */
    val pill = pair(
        widgetPillFill(light, PillAlpha),
        widgetPillFill(dark, PillAlpha),
    )

    /**
     * The rule between ledger rows.
     *
     * Composited onto the canvas rather than left translucent: Glance hands the
     * colour to a `RemoteViews` background, and a 9%-alpha fill over the
     * launcher's wallpaper is a different colour than the same fill over the
     * widget's own paper. Flattening it here keeps the hairline the one the
     * palette designed.
     */
    val line = pair(
        light.Line.compositeOver(light.Canvas),
        dark.Line.compositeOver(dark.Canvas),
    )

    /**
     * A record's own colour, made fit for the theme it lands in.
     *
     * A calendar colour is data -- whatever the server chose -- and one picked
     * against a white calendar sinks into a dark widget. [CalinoPalette.forEvent]
     * is the same correction every calendar surface applies, so the widget's
     * colours are the app's colours rather than a second, brighter set.
     */
    fun record(value: Long): ColorProvider =
        pair(light.forEvent(Color(value)), dark.forEvent(Color(value)))

    /**
     * A card's fill: [value] laid over the canvas at a whisper.
     *
     * Glance cannot blend two colours, so the mix happens here, through the
     * palette's own [CalinoPalette.tint] -- which means dark mixes harder
     * (`eventTintScale`) exactly as it does in the app, instead of producing a
     * tint that vanishes into ink.
     */
    fun recordTint(value: Long): ColorProvider = pair(
        light.tint(Color(value), CardTintPercent),
        dark.tint(Color(value), CardTintPercent),
    )

    /** How much of the pill's fill is opaque; the rest lets rows show through. */
    private const val PillAlpha = .78f

    /** How far a card's fill is pushed toward its record's colour. */
    private const val CardTintPercent = .13f
}
