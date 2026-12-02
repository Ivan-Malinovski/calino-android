package calino.malinov.ski.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalinoDisplaySizeTest {
    @Test
    fun `unknown or missing names fall back to the default`() {
        assertEquals(CalinoDisplaySize.Default, CalinoDisplaySize.fromName(null))
        assertEquals(CalinoDisplaySize.Default, CalinoDisplaySize.fromName("Gigantic"))
    }

    @Test
    fun `stored names round trip`() {
        CalinoDisplaySize.entries.forEach { assertEquals(it, CalinoDisplaySize.fromName(it.name)) }
    }

    @Test
    fun `the default is a tenth below the system density and the steps keep a tap floor`() {
        assertEquals(0.9f, CalinoDisplaySize.Default.scale, 0f)
        assertTrue(CalinoDisplaySize.entries.all { it.scale in 0.7f..1f })
    }

    @Test
    fun `the old 90 percent is the new default and the old default is the 110 percent step`() {
        assertEquals(CalinoDisplaySize.Default, CalinoDisplaySize.fromName("Compact"))
        assertEquals(1f, CalinoDisplaySize.Larger.scale / CalinoDisplaySize.Default.scale / 1.1f, .001f)
    }
}
