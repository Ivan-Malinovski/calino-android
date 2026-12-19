package calino.malinov.ski.platform.search

import android.app.SearchManager
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.BaseColumns
import android.text.format.DateFormat
import calino.malinov.ski.R
import calino.malinov.ski.data.CalinoContainer
import calino.malinov.ski.platform.assistant.AssistantCalendar
import calino.malinov.ski.platform.assistant.CalendarItem
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Calino's answers to the phone's own search (Samsung Finder and other
 * holders of the system GLOBAL_SEARCH permission).
 *
 * Read-only, on-device, and the same narrow view the assistant functions
 * get: events and tasks on visible calendars, never journals, contacts,
 * notes or fixture data. Ships disabled with its searchable alias; see
 * [PhoneSearchAccess] and docs/assistant-functions.md.
 */
class PhoneSearchProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor {
        val cursor = MatrixCursor(Columns)
        val context = context ?: return cursor
        // Disabling the component stops new binds, but a provider already
        // running in this process stays reachable until the process dies.
        if (!PhoneSearchAccess.isEnabled(context)) return cursor
        val query = uri.lastPathSegment
            ?.takeUnless { it == SearchManager.SUGGEST_URI_PATH_QUERY }
            ?: selectionArgs?.firstOrNull()
        if (query.isNullOrBlank()) return cursor

        val container = CalinoContainer.get(context)
        container.ensureCachedData()
        // Sample data is not the person's calendar.
        if (container.liveRepository == null) return cursor
        // Queries are synchronous. Give the in-flight local provider read a
        // bounded wait so a slow provider cannot block system search indefinitely.
        runBlocking { withTimeoutOrNull(3_000L) { container.awaitImportedCalendars() } }
        if (!PhoneSearchAccess.isEnabled(context)) return cursor
        val repository = container.liveRepository ?: return cursor
        val limit = uri.getQueryParameter(SearchManager.SUGGEST_PARAMETER_LIMIT)?.toIntOrNull()
            ?: AssistantCalendar.MaxSearchResults
        val clock24 = DateFormat.is24HourFormat(context)
        AssistantCalendar.search(repository.snapshot(), query, LocalDate.now())
            .take(limit)
            .forEachIndexed { index, item ->
                cursor.addRow(
                    arrayOf<Any>(
                        index.toLong(),
                        if (item.cancelled) context.getString(R.string.task_cancelled) + " · " + item.title else item.title,
                        item.subtitle(clock24, context.resources.configuration.locales[0], context.getString(R.string.sys_all_day)),
                        item.itemId,
                        if (item.kind == "task") R.drawable.ic_search_task else R.drawable.ic_search_event,
                    ),
                )
            }
        return cursor
    }

    override fun getType(uri: Uri): String = SearchManager.SUGGEST_MIME_TYPE
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    private companion object {
        val Columns = arrayOf(
            BaseColumns._ID,
            SearchManager.SUGGEST_COLUMN_TEXT_1,
            SearchManager.SUGGEST_COLUMN_TEXT_2,
            SearchManager.SUGGEST_COLUMN_INTENT_DATA,
            SearchManager.SUGGEST_COLUMN_ICON_1,
        )
    }
}

/** "Thu 24 Sep · 17:00 · Work": when, then which calendar. */
internal fun CalendarItem.subtitle(clock24: Boolean, locale: Locale = Locale.getDefault(), allDayLabel: String = "All day"): String {
    val day = date.format(DateTimeFormatter.ofPattern("EEE d MMM", locale))
    val timeFormat = DateTimeFormatter.ofPattern(if (clock24) "HH:mm" else "h:mm a", locale)
    val time = when {
        start != null -> start.toLocalTime().format(timeFormat)
        dueTime != null -> dueTime.format(timeFormat)
        allDay -> allDayLabel
        else -> null
    }
    return listOfNotNull(day, time, calendarName).joinToString(" · ")
}
