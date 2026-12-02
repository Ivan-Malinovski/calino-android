package calino.malinov.ski.qa

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import calino.malinov.ski.ui.home.insetConvexPolygon
import calino.malinov.ski.ui.home.monthArrowVertices
import calino.malinov.ski.ui.home.roundedPolygonCorners
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Week-crossing cards are drawn as a pennant with a sharp point. Their border
 * is stroked along an inset copy of the outline; that copy has to sit the same
 * distance from every edge, slopes included, or the border looks uneven there.
 */
class MonthArrowPathTest {
    private val rect = Rect(0f, 0f, 120f, 20f)

    private fun distanceToLine(p: Offset, a: Offset, b: Offset): Float {
        val dx = b.x - a.x
        val dy = b.y - a.y
        return abs((p.x - a.x) * dy - (p.y - a.y) * dx) / sqrt(dx * dx + dy * dy)
    }

    @Test
    fun `the inset outline is the same distance from every edge`() {
        val (vertices, _) = monthArrowVertices(rect, 8.4f, true, true, 6f, 6f)
        val inset = insetConvexPolygon(vertices, 1f)
        for (i in vertices.indices) {
            val a = vertices[i]
            val b = vertices[(i + 1) % vertices.size]
            assertEquals(1f, distanceToLine(inset[i], a, b), 0.001f)
            assertEquals(1f, distanceToLine(inset[(i + 1) % vertices.size], a, b), 0.001f)
        }
    }

    @Test
    fun `no inset leaves the outline alone`() {
        val (vertices, _) = monthArrowVertices(rect, 8.4f, false, true, 6f, 6f)
        assertEquals(vertices, insetConvexPolygon(vertices, 0f))
    }

    @Test
    fun `the point stays sharp while the body corners are rounded`() {
        val (vertices, radii) = monthArrowVertices(rect, 8.4f, false, true, 6f, 6f)
        val tip = vertices.indexOf(Offset(120f, 10f))
        val curves = roundedPolygonCorners(vertices, radii)
        assertEquals(vertices[tip], curves[tip].first)
        assertEquals(vertices[tip], curves[tip].second)
        assertTrue("left corner is rounded", curves[0].first != vertices[0])
    }

    @Test
    fun `a zero radius keeps a vertex sharp`() {
        val square = listOf(Offset(0f, 0f), Offset(10f, 0f), Offset(10f, 10f), Offset(0f, 10f))
        roundedPolygonCorners(square, listOf(0f, 0f, 0f, 0f)).forEachIndexed { i, (start, end) ->
            assertEquals(square[i], start)
            assertEquals(square[i], end)
        }
    }

    @Test
    fun `a radius never exceeds half an edge`() {
        val tri = listOf(Offset(0f, 0f), Offset(10f, 0f), Offset(0f, 10f))
        val (start, end) = roundedPolygonCorners(tri, listOf(100f, 100f, 100f))[0]
        assertEquals(5f, start.y, 0.001f)
        assertEquals(5f, end.x, 0.001f)
    }
}
