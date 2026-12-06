package calino.malinov.ski.data.model

import java.text.Collator
import java.util.Locale

enum class ContactSort {
    DisplayName, FirstName, LastName, Organization;

    companion object {
        fun fromName(name: String?): ContactSort = entries.firstOrNull { it.name == name } ?: DisplayName
    }
}

fun groupContactsForSort(contacts: List<Contact>, sort: ContactSort, locale: Locale): List<Pair<String, List<Contact>>> {
    if (sort == ContactSort.DisplayName) return groupContactsByAlpha(contacts)
    val collator = Collator.getInstance(locale).apply { strength = Collator.SECONDARY }
    data class Row(val contact: Contact, val group: String, val primary: String, val secondary: String)
    val rows = contacts.map { contact ->
        val display = contact.derivedDisplayName()
        val given = contact.givenName.trim()
        val family = contact.familyName.trim()
        if (sort == ContactSort.Organization) {
            Row(contact, contact.organization.trim(), display, "")
        } else {
            val (first, second) = if (sort == ContactSort.FirstName) given to family else family to given
            val primary = first.ifBlank { second }.ifBlank { display }
            val codePoint = primary.codePoints().findFirst().orElse(0)
            val group = if (Character.isLetter(codePoint)) String(Character.toChars(codePoint)).uppercase(locale) else ""
            Row(contact, group, primary, second)
        }
    }.sortedWith(compareBy<Row> { it.group.isEmpty() }
        .thenBy(collator) { it.group }
        .thenBy(collator) { it.primary }
        .thenBy(collator) { it.secondary }
        .thenBy(collator) { it.contact.derivedDisplayName() }
        .thenBy { it.contact.id })
    return rows.groupBy { it.group.lowercase(locale) }.values.map { group ->
        group.first().group to group.map { it.contact }
    }
}
