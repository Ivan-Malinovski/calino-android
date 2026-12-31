package calino.malinov.ski.platform

import android.Manifest
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract.CommonDataKinds.Event
import android.provider.ContactsContract.Data
import android.provider.ContactsContract.RawContacts
import androidx.core.content.ContextCompat
import calino.malinov.ski.data.model.BirthdayDate
import calino.malinov.ski.data.model.DeviceBirthday
import calino.malinov.ski.data.model.syncUuid

object AndroidBirthdays {
    fun permitted(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    /** Null means temporarily unavailable. Only a successful, empty cursor proves
     * deletion. SecurityException is a separate, permanent loss of consent. */
    internal fun read(
        resolver: ContentResolver,
        matchBooks: Boolean,
        allowed: () -> Boolean,
    ): List<DeviceBirthday>? {
        if (!allowed()) return emptyList()
        return try {
            val projection = mutableListOf(Data.CONTACT_ID, Data.DISPLAY_NAME_PRIMARY, Event.START_DATE)
            if (matchBooks) projection += Data.RAW_CONTACT_ID
            val rows = mutableListOf<Pair<DeviceBirthday, Long?>>()
            resolver.query(
                Data.CONTENT_URI, projection.toTypedArray(),
                "${Data.MIMETYPE} = ? AND ${Event.TYPE} = ?",
                arrayOf(Event.CONTENT_ITEM_TYPE, Event.TYPE_BIRTHDAY.toString()), null,
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val date = BirthdayDate.parse(cursor.getString(2)) ?: continue
                    val id = cursor.getLong(0).takeIf { it > 0 } ?: continue
                    val raw = if (matchBooks) cursor.getLong(3) else null
                    rows += DeviceBirthday(id, cursor.getString(1).orEmpty(), date) to raw
                }
            } ?: return null
            // RawContacts.SOURCE_ID is the sync adapter's contact ID. Look up only
            // birthday-bearing rows, in batches below SQLite's parameter limit.
            val ids = mutableMapOf<Long, String>()
            rows.mapNotNull { it.second }.distinct().chunked(500).forEach { batch ->
                if (!allowed()) return emptyList()
                resolver.query(
                    RawContacts.CONTENT_URI, arrayOf(RawContacts._ID, RawContacts.SOURCE_ID),
                    "${RawContacts._ID} IN (${batch.joinToString { "?" }})",
                    batch.map(Long::toString).toTypedArray(), null,
                )?.use { cursor ->
                    while (cursor.moveToNext()) {
                        cursor.getString(1)?.syncUuid()?.let { ids[cursor.getLong(0)] = it }
                    }
                } ?: return null
            }
            if (!allowed()) emptyList() else rows.map { (row, raw) -> row.copy(sourceId = ids[raw]) }
        } catch (denied: SecurityException) {
            throw denied
        } catch (_: RuntimeException) {
            null
        }
    }
}
