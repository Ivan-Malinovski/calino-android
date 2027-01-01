package calino.malinov.ski.data.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay
import java.time.format.DateTimeFormatter

const val BirthdayCalendarId = "calino:birthdays"
fun isBirthdayId(id: String) = id.startsWith("$BirthdayCalendarId:")

data class BirthdaySettings(
    val calino: Boolean = false,
    val android: Boolean = false,
    val notify: Boolean = false,
    val time: LocalTime = LocalTime.of(9, 0),
    val visible: Boolean = true,
) {
    val enabled get() = calino || android
}

/** A date with a known day, never a placeholder birth year or a UTC instant. */
data class BirthdayDate(val day: MonthDay, val year: Int? = null) {
    // Match contactAge and daysUntilNextContactDate. MonthDay.atYear would clamp to Feb 28.
    fun inYear(target: Int): LocalDate? = when {
        year != null && target < year -> null
        day.isValidYear(target) -> day.atYear(target)
        else -> LocalDate.of(target, 3, 1)
    }

    companion object {
        private val compact = Regex("[0-9]{8}")
        private val full = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")
        private val partial = Regex("(?:--)?[0-9]{2}-?[0-9]{2}")

        fun parse(value: String?): BirthdayDate? {
            val text = value?.trim() ?: return null
            return runCatching {
                when {
                    partial.matches(text) -> {
                        val digits = text.replace("-", "")
                        BirthdayDate(MonthDay.of(digits.take(2).toInt(), digits.takeLast(2).toInt()))
                    }
                    compact.matches(text) -> from(LocalDate.parse(text, DateTimeFormatter.BASIC_ISO_DATE))
                    full.matches(text) -> from(LocalDate.parse(text))
                    else -> null
                }
            }.getOrNull()
        }

        fun from(date: LocalDate) = BirthdayDate(MonthDay.from(date), date.year.takeIf { it > 0 })
    }
}

data class DeviceBirthday(
    val contactId: Long,
    val name: String,
    val date: BirthdayDate,
    /** Optional sync identity of this birthday's raw contact, never a name-based join. */
    val sourceId: String? = null,
)

private val uuidPattern = Regex("[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}")
internal fun String.syncUuid() = lowercase().removePrefix("urn:uuid:").removeSuffix(".vcf")
    .takeIf(uuidPattern::matches)
