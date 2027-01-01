package calino.malinov.ski

import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.AssetFileDescriptor
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import calino.malinov.ski.data.ai.AiVisionSettings
import calino.malinov.ski.platform.SharedPhoto
import calino.malinov.ski.platform.readImportPhoto
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Only a wrapped synthetic provider and a recording stand-in for extraction. */
class SharedPhotoTest {
    @get:Rule val compose = createComposeRule()
    private val app = ApplicationProvider.getApplicationContext<Context>()
    private val safe = Uri.parse("content://example.photos/shared/1")
    private var grant: Uri? = null
    private var reads = 0
    private var extractions = 0
    private val provider = object : ContentProvider() {
        override fun onCreate() = true
        override fun getType(uri: Uri): String { reads++; return "image/png" }
        override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
            selectionArgs: Array<out String>?, sortOrder: String?): Nothing {
            reads++
            error("Unexpected query")
        }
        override fun openAssetFile(uri: Uri, mode: String): AssetFileDescriptor {
            reads++
            assertEquals(safe, uri)
            val (read, write) = ParcelFileDescriptor.createPipe()
            ParcelFileDescriptor.AutoCloseOutputStream(write).use { it.write(42) }
            return AssetFileDescriptor(read, 0, AssetFileDescriptor.UNKNOWN_LENGTH)
        }
        override fun insert(uri: Uri, values: ContentValues?): Nothing = error("No writes")
        override fun update(uri: Uri, values: ContentValues?, where: String?, args: Array<out String>?): Nothing =
            error("No writes")
        override fun delete(uri: Uri, where: String?, args: Array<out String>?): Nothing = error("No writes")
    }
    private val context = object : ContextWrapper(app) {
        override fun getContentResolver() = ContentResolver.wrap(provider)
        override fun checkPermission(permission: String, pid: Int, uid: Int) = PackageManager.PERMISSION_GRANTED
        override fun checkUriPermission(uri: Uri, pid: Int, uid: Int, modeFlags: Int): Int {
            assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, modeFlags)
            return if (uri == grant) PackageManager.PERMISSION_GRANTED else PackageManager.PERMISSION_DENIED
        }
    }

    private fun share(uri: Uri, multiple: Boolean = false) =
        Intent(if (multiple) Intent.ACTION_SEND_MULTIPLE else Intent.ACTION_SEND).apply {
            type = "image/png"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (multiple) putParcelableArrayListExtra(Intent.EXTRA_STREAM, arrayListOf(uri, safe))
            else putExtra(Intent.EXTRA_STREAM, uri)
        }

    private fun extract(photo: Pair<ByteArray, String>?) {
        photo?.let { image ->
            assertArrayEquals(byteArrayOf(42), image.first)
            extractions++
        }
    }

    @Test fun contactsAndForgedGrantsNeverReachProviderOrExtraction() {
        for (raw in listOf(
            "content://com.android.contacts/contacts/1/photo", "content://contacts/people/1/photo",
            "content://0@com.android.contacts/display_photo/1", "content://CONTACTS/data/1",
            "content://com.android.%63ontacts/contacts/1/photo", "content://10%40contacts/people/1/photo",
            "file:///private/image.png", "android.resource://example.photos/1", safe.toString(),
        )) {
            val uri = Uri.parse(raw)
            grant = uri.takeUnless { it == safe }
            for (multiple in listOf(false, true)) {
                val pending = SharedPhoto.from(context, share(uri, multiple))
                assertNull(raw, pending)
            }
            extract(context.readImportPhoto(uri)) // A picker result must pass the same check.
        }
        assertEquals(0, reads)
        assertEquals(0, extractions)
    }

    @Test fun shareRequiresConfirmationAndAStillValidGrantWhilePickerNeedsNoSecondPrompt() {
        grant = safe
        var pending by mutableStateOf(SharedPhoto.from(context, share(safe)))
        compose.setContent {
            pending?.let { photo ->
                val settings = AiVisionSettings(baseUrl = "https://ai.example/v1", hasApiKey = true)
                SharedPhotoConfirmation(context, photo, settings, consume = {
                    check(pending === it)
                    pending = null
                    true
                }, onPhoto = ::extract)
            }
        }
        compose.onNodeWithText(app.getString(R.string.host_photo_share_request, "ai.example")).assertExists()
        compose.onNodeWithText(app.getString(R.string.host_cancel)).performClick()
        compose.runOnIdle {
            assertNull(pending)
            assertEquals(0, reads)
            assertEquals(0, extractions)
            pending = SharedPhoto.from(context, share(safe, multiple = true))
            grant = null
        }
        compose.onNodeWithText(app.getString(R.string.host_photo_share_send)).performClick()
        compose.runOnIdle {
            assertEquals(0, reads)
            assertEquals(0, extractions)
            grant = safe
            pending = SharedPhoto.from(context, share(safe))
        }
        compose.onNodeWithText(app.getString(R.string.host_photo_share_send)).performClick()
        compose.runOnIdle {
            assertEquals(1, extractions)
            extract(context.readImportPhoto(safe))
            assertEquals(2, extractions)
        }
    }
}
