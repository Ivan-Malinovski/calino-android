package calino.malinov.ski.qa

import calino.malinov.ski.data.model.Contact
import calino.malinov.ski.data.model.ContactSort
import calino.malinov.ski.data.model.groupContactsByAlpha
import calino.malinov.ski.data.model.groupContactsForSort
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class ContactSortTest {
    private val alex = Contact("alex", "work", givenName = "Alex", familyName = "Rivera", displayName = "Alex Rivera", organization = "Studio")
    private val morgan = Contact("morgan", "work", givenName = "Morgan", familyName = "Lee", displayName = "Morgan Lee", organization = " studio ")
    private val group = Contact("group", "personal", displayName = "Cycling club")
    private val contacts = listOf(morgan, group, alex)

    @Test fun displayNameRemainsTheDefault() {
        assertEquals(ContactSort.DisplayName, ContactSort.fromName("unknown"))
        assertEquals(groupContactsByAlpha(contacts), groupContactsForSort(contacts, ContactSort.DisplayName, Locale.US))
    }

    @Test fun structuredNamesDetermineSectionsWithDisplayNameFallback() {
        assertEquals(listOf("A", "C", "M"), groupContactsForSort(contacts, ContactSort.FirstName, Locale.US).map { it.first })
        assertEquals(listOf("C", "L", "R"), groupContactsForSort(contacts, ContactSort.LastName, Locale.US).map { it.first })
        val onlyGiven = alex.copy(familyName = " ", displayName = "Different display")
        assertEquals("A", groupContactsForSort(listOf(onlyGiven), ContactSort.LastName, Locale.US).single().first)
    }

    @Test fun organizationGroupsCaseVariantsAndPutsMissingOrganizationsLast() {
        val groups = groupContactsForSort(contacts, ContactSort.Organization, Locale.US)
        assertEquals(listOf("Studio" to listOf(alex, morgan), "" to listOf(group)), groups)
    }
}
