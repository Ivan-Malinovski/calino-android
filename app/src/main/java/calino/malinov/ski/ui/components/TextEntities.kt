package calino.malinov.ski.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Phone numbers and email addresses found inside free text.
 *
 * Event descriptions, task notes, journal entries, attendee lists and contact
 * notes are text that other people (or other clients) wrote, so a number or an
 * address in them is only text until we recognise it. Detection is local and
 * pure: nothing is sent anywhere, and a match only ever becomes a `tel:` or
 * `mailto:` link that hands off to the person's dialer or mail app.
 *
 * The detector favours missing a number over inventing one. A false link is a
 * visible, tappable mistake in the middle of a sentence; a missed number is
 * still readable and copyable.
 */
enum class TextEntityKind { Phone, Email }

/** One recognised span: [start] inclusive, [end] exclusive, and the URI it opens. */
data class TextEntity(val start: Int, val end: Int, val kind: TextEntityKind, val uri: String)

/** Every phone number and email address in [text], in order and never overlapping. */
fun findTextEntities(text: String): List<TextEntity> {
    val emails = findEmails(text)
    return (emails + scanPhoneNumbers(text, skip = emails)).sortedBy(TextEntity::start)
}

/** Just the phone numbers, for callers (Markdown) whose parser already links addresses. */
fun findPhoneNumbers(text: String): List<TextEntity> = scanPhoneNumbers(text, skip = emptyList())

private val EmailPattern = Regex(
    "(?<![\\p{L}\\p{N}_.%+\\-@])" +
        "[\\p{L}\\p{N}._%+\\-]+@(?:[\\p{L}\\p{N}](?:[\\p{L}\\p{N}\\-]*[\\p{L}\\p{N}])?\\.)+\\p{L}{2,}" +
        "(?![\\p{L}\\p{N}_@])",
)

/** True when [value] is, as a whole, one email address. */
internal fun looksLikeEmail(value: String): Boolean =
    value.trim().let { it.isNotEmpty() && findEmails(it).singleOrNull()?.let { m -> m.start == 0 && m.end == it.length } == true }

private fun findEmails(text: String): List<TextEntity> =
    EmailPattern.findAll(text).mapNotNull { match ->
        // A run of dots is punctuation, not part of a local part or a domain.
        val value = match.value
        if (value.contains("..") || value.startsWith('.') || value.substringBefore('@').endsWith('.')) return@mapNotNull null
        TextEntity(match.range.first, match.range.last + 1, TextEntityKind.Email, "mailto:$value")
    }.toList()

/*
 * A candidate is a digit run, optionally led by "+" or "00" and optionally
 * grouped with spaces, hyphens, dots and parentheses. It may not touch a
 * letter, digit, or one of the characters that make surrounding text a date,
 * time, price, path, handle or identifier. Newlines never join groups, so two
 * lines of numbers stay two candidates.
 */
private val PhoneCandidate = Regex(
    "(?<![\\p{L}\\p{N}_+@/\\\\:#$€£.\\-])" +
        "(?:\\+|00)?\\(?\\d(?:[\\d ()\\u00A0\\u202F.\\-]*[\\d)])?" +
        "(?![\\p{L}\\p{N}_%@]|[:/,.]\\d)",
)

private val DateLike = listOf(
    Regex("^\\d{4}[-. ]\\d{1,2}[-. ]\\d{1,2}$"),
    Regex("^\\d{1,2}[-./ ]\\d{1,2}[-./ ]\\d{2,4}$"),
)

private const val MinNationalDigits = 8
private const val MaxNationalDigits = 11
private const val MinInternationalDigits = 7
private const val MaxInternationalDigits = 15

private fun scanPhoneNumbers(text: String, skip: List<TextEntity>): List<TextEntity> =
    PhoneCandidate.findAll(text).mapNotNull { match ->
        val start = match.range.first
        val value = withoutStrayClosingParens(match.value)
        val end = start + value.length
        if (skip.any { start < it.end && it.start < end }) return@mapNotNull null
        val dial = phoneDialString(value) ?: return@mapNotNull null
        TextEntity(start, end, TextEntityKind.Phone, "tel:$dial")
    }.toList()

/** "(ring +45 12 34 56 78)": the closing bracket belongs to the sentence, not to the number. */
private fun withoutStrayClosingParens(value: String): String {
    var result = value
    while (result.endsWith(')') && result.count { it == ')' } > result.count { it == '(' }) {
        result = result.dropLast(1)
    }
    return result
}

/**
 * The string to dial for [candidate], or null when it is not convincingly a
 * phone number.
 *
 * Two shapes are accepted:
 *  * international: a leading `+` or `00`, then 7-15 digits in any grouping;
 *  * national: no prefix, but visibly grouped (so a bare `12345678`, which is
 *    just as likely an order number or a date, is left alone) and 8-11 digits,
 *    with dots *not* treated as grouping because `1.234.567` is an amount.
 */
internal fun phoneDialString(candidate: String): String? {
    val trimmed = candidate.trim().trimEnd('-', '.', ' ')
    if (trimmed.isEmpty()) return null
    if (trimmed.count { it == '(' } != trimmed.count { it == ')' }) return null
    if (DateLike.any { it.matches(trimmed) }) return null

    val international = trimmed.startsWith("+") || trimmed.startsWith("00")
    if (international) {
        // "+45 (0) 12 34 56 78": the bracketed trunk zero is dropped when dialled from abroad.
        val digits = trimmed.replace(TrunkZero, "").filter(Char::isDigit)
        val subscriber = if (trimmed.startsWith("+")) digits else digits.removePrefix("00")
        if (subscriber.length !in MinInternationalDigits..MaxInternationalDigits) return null
        return "+$subscriber"
    }
    val digits = trimmed.filter(Char::isDigit)
    if (digits.length !in MinNationalDigits..MaxNationalDigits) return null
    if (trimmed.contains('.')) return null
    val grouped = trimmed.any { it == ' ' || it == '\u00A0' || it == '\u202F' || it == '-' || it == '(' }
    return if (grouped) digits else null
}

private val TrunkZero = Regex("\\(0\\)")

/** The dialer for `tel:`, the mail composer for `mailto:`, anything else a plain VIEW. */
internal fun linkIntent(uri: String): Intent {
    val action = when {
        uri.startsWith("tel:", ignoreCase = true) -> Intent.ACTION_DIAL
        uri.startsWith("mailto:", ignoreCase = true) -> Intent.ACTION_SENDTO
        else -> Intent.ACTION_VIEW
    }
    return Intent(action, Uri.parse(uri))
}

/**
 * Hands [uri] to whichever app handles it, or safely does nothing. `tel:` goes
 * to the dialer (ACTION_DIAL needs no permission and never places the call by
 * itself), `mailto:` to a mail composer.
 */
internal fun openLink(context: Context, uri: String): Boolean {
    val intent = linkIntent(uri)
    if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
