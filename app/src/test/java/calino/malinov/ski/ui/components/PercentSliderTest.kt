package calino.malinov.ski.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class PercentSliderTest {
    @Test
    fun `fractional Material ticks read as exact ten percent stops`() {
        assertEquals(30, snapSliderPercent(29.999998f))
        assertEquals(60, snapSliderPercent(59.999996f))
        for (stop in 0..100 step 10) {
            assertEquals(stop, snapSliderPercent(stop.toFloat()))
            assertEquals(stop, snapSliderPercent(Math.nextDown(stop.toFloat())))
            assertEquals(stop, snapSliderPercent(Math.nextUp(stop.toFloat())))
        }
    }
}
