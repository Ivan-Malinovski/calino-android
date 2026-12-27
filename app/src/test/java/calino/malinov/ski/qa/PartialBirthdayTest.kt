package calino.malinov.ski.qa

import calino.malinov.ski.data.caldav.VCardMapper
import calino.malinov.ski.data.caldav.VCardWriter
import calino.malinov.ski.data.model.NewContact
import calino.malinov.ski.data.model.PartialBirthday
import calino.malinov.ski.data.model.toNewContact
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class PartialBirthdayTest {
    private val writer = VCardWriter()
    private fun read(raw: String) = requireNotNull(VCardMapper().map(raw, "book", "account"))

    @Test fun changingNotesPreservesPartialBirthdaysAndClearingIsExplicit() {
        for (version in listOf("3.0", "4.0")) {
            for (wire in listOf("--0315", "--03", "--0229")) {
                val vcf = "BEGIN:VCARD\r\nVERSION:$version\r\nUID:1\r\nFN:Test\r\nBDAY:$wire\r\nEND:VCARD\r\n"
                val contact = read(vcf)
                assertNull(contact.birthday)
                assertEquals(vcf, wire, contact.partialBirthday?.wire)
                val updated = requireNotNull(writer.patch(vcf, contact.copy(note = "Other note")))
                assertEquals(updated, wire, read(updated).partialBirthday?.wire)
                val cleared = requireNotNull(writer.patch(updated, contact.copy(partialBirthday = null)))
                assertFalse(cleared, cleared.contains("BDAY"))
                val restored = requireNotNull(writer.patch(cleared, contact.toNewContact(), "1"))
                assertEquals(restored, wire, read(restored).partialBirthday?.wire)
            }
        }
    }

    @Test fun newBirthdayNeverInventsAYearOrDay() {
        for (input in listOf("03", "03-15", "02-29")) {
            val partial = requireNotNull(PartialBirthday.parse(input))
            val raw = writer.write(NewContact(displayName = "Test", partialBirthday = partial), "id")
            assertEquals(raw, input, read(raw).partialBirthday?.input)
            assertNull(read(raw).birthday)
        }
        val today = LocalDate.of(2026, 3, 10)
        assertEquals(LocalDate.of(2027, 3, 1), PartialBirthday(3).reminderDate(today))
        assertEquals(LocalDate.of(2028, 2, 29), PartialBirthday(2, 29).reminderDate(today))
        for (invalid in listOf("00", "13", "02-30", "04-31", "2026")) assertNull(PartialBirthday.parse(invalid))
    }
}
