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
    fun `the default leaves the system density alone and the rest only shrink`() {
        assertEquals(1f, CalinoDisplaySize.Default.scale, 0f)
        assertTrue(CalinoDisplaySize.entries.all { it.scale in 0.7f..1f })
    }
}
