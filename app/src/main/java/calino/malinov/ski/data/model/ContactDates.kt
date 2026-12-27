package calino.malinov.ski.data.model

import java.time.LocalDate

/** Date-only arithmetic; a vCard birthday has no timezone to convert. */
fun contactAge(birthday: LocalDate, today: LocalDate): Int {
    var age = today.year - birthday.year
    // Match the web's date-only semantics: a Feb 29 occurrence rolls to
    // March 1 in a non-leap year, without ever involving a timezone.
    val monthDayThisYear = LocalDate.of(today.year, birthday.month, 1).plusDays(birthday.dayOfMonth - 1L)
    if (today < monthDayThisYear) age--
    return age
}

fun daysUntilNextContactDate(date: LocalDate, today: LocalDate): Long {
    fun inYear(year: Int): LocalDate = LocalDate.of(year, date.month, 1).plusDays(date.dayOfMonth - 1L)
    val thisYear = inYear(today.year)
    val target = if (thisYear.isBefore(today)) inYear(today.year + 1) else thisYear
    return target.toEpochDay() - today.toEpochDay()
}

/** A vCard birthday without a year. A missing day is distinct from the first. */
data class PartialBirthday(val month: Int, val day: Int? = null) {
    init {
        require(month in 1..12)
        require(day == null || day in 1..java.time.Month.of(month).maxLength())
    }

    val input: String get() = month.toString().padStart(2, '0') +
        (day?.let { "-" + it.toString().padStart(2, '0') } ?: "")
    val wire: String get() = "--" + input.replace("-", "")

    /** Only the optional local reminder needs an actual calendar day. */
    fun reminderDate(today: LocalDate): LocalDate {
        val monthDay = java.time.MonthDay.of(month, day ?: 1)
        var year = today.year
        if (monthDay < java.time.MonthDay.from(today)) year++
        while (!monthDay.isValidYear(year)) year++
        return monthDay.atYear(year)
    }

    companion object {
        private val pattern = Regex("""(?:--)?([0-9]{2})(?:-?([0-9]{2}))?""")
        fun parse(text: String?): PartialBirthday? {
            val match = pattern.matchEntire(text?.trim() ?: return null) ?: return null
            return runCatching {
                PartialBirthday(match.groupValues[1].toInt(), match.groupValues[2].toIntOrNull())
            }.getOrNull()
        }
    }
}
