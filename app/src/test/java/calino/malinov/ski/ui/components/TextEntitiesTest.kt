package calino.malinov.ski.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextEntitiesTest {
    private fun phones(text: String) = findTextEntities(text).filter { it.kind == TextEntityKind.Phone }
    private fun shown(text: String) = findTextEntities(text).map { text.substring(it.start, it.end) }

    @Test
    fun recognisesInternationalNumbersInAnyGrouping() {
        assertEquals(listOf("tel:+4512345678"), phones("Call +45 12 34 56 78 tomorrow").map { it.uri })
        assertEquals(listOf("tel:+15551234567"), phones("Office: +1 (555) 123-4567").map { it.uri })
        assertEquals(listOf("tel:+4512345678"), phones("Ring 0045 12 34 56 78").map { it.uri })
        assertEquals(listOf("tel:+442079460958"), phones("+44.20.7946.0958").map { it.uri })
        assertEquals(listOf("tel:+4512345678"), phones("+45 (0) 12 34 56 78").map { it.uri })
        assertEquals(listOf("tel:+4512345678"), phones("+4512345678").map { it.uri })
    }

    @Test
    fun recognisesGroupedNationalNumbers() {
        assertEquals(listOf("tel:12345678"), phones("Phone 12 34 56 78").map { it.uri })
        assertEquals(listOf("tel:5551234567"), phones("555-123-4567").map { it.uri })
        assertEquals(listOf("tel:02079460958"), phones("(020) 7946 0958").map { it.uri })
    }

    @Test
    fun theSpanCoversTheNumberButNotTheSentencePunctuationAroundIt() {
        assertEquals(listOf("+45 12 34 56 78"), shown("Ring +45 12 34 56 78."))
        assertEquals(listOf("+45 12 34 56 78"), shown("(ring +45 12 34 56 78)"))
        assertEquals(listOf("12 34 56 78"), shown("Phone 12 34 56 78, then text"))
    }

    @Test
    fun leavesDatesTimesAmountsAndIdentifiersAlone() {
        listOf(
            "2026-12-02",
            "2 December 2026 at 10:30",
            "02/12/2026",
            "02.12.2026",
            "Order 12345678",
            "20261202",
            "1.234.567",
            "192.168.1.1",
            "v1.2.3.4",
            "#12 34 56 78",
            "3 400 000",
            "+45",
            "+1 2",
            "12 34 56 78kr",
            "12 34 56 78%",
        ).forEach { assertEquals("should not link: $it", emptyList<TextEntity>(), phones(it)) }
    }

    @Test
    fun aNewlineNeverJoinsTwoNumbersIntoOne() {
        val text = "12 34 56 78\n87 65 43 21"
        assertEquals(listOf("12 34 56 78", "87 65 43 21"), shown(text))
    }

    @Test
    fun recognisesEmailAddresses() {
        assertEquals(listOf("ivan@example.com"), shown("Mail ivan@example.com."))
        assertEquals(listOf("mailto:ivan@example.com"), findTextEntities("ivan@example.com").map { it.uri })
        assertEquals(listOf("ivan.m+tag@sub.example.co.uk"), shown("<ivan.m+tag@sub.example.co.uk>"))
        assertEquals(emptyList<String>(), shown("no@tld"))
        assertEquals(emptyList<String>(), shown("a..b@example.com"))
        assertEquals(emptyList<String>(), shown("@handle and mid@ word"))
    }

    @Test
    fun anAddressMadeOfDigitsIsNotAlsoAPhoneNumber() {
        val entities = findTextEntities("write 12 34 56 78 or 12345678@example.com")
        assertEquals(listOf(TextEntityKind.Phone, TextEntityKind.Email), entities.map { it.kind })
    }

    @Test
    fun looksLikeEmailMeansTheWholeValue() {
        assertTrue(looksLikeEmail("ivan@example.com"))
        assertTrue(looksLikeEmail("  ivan@example.com "))
        assertFalse(looksLikeEmail("Ivan <ivan@example.com>"))
        assertFalse(looksLikeEmail("urn:uuid:1234"))
        assertFalse(looksLikeEmail(""))
    }
}
