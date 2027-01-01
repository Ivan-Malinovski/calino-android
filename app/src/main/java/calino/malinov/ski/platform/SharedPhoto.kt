package calino.malinov.ski.platform

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Process
import android.provider.ContactsContract
import androidx.core.content.IntentCompat

private val providerName = Regex("[A-Za-z0-9._-]+")

/**
 * The four-argument check tests explicit URI grants only. An intent flag, MIME
 * type or our own READ_CONTACTS / READ_CALENDAR access proves nothing. Reject
 * contacts (including the legacy alias), encoded authorities and user prefixes
 * before touching a provider. Use the same parsed URI for the grant and read.
 */
internal fun Context.grantedImportUri(input: Uri): Uri? {
    val uri = Uri.parse(input.toString())
    val allowed = allowsImport(uri.scheme, uri.encodedAuthority) {
        checkUriPermission(uri, Process.myPid(), Process.myUid(), Intent.FLAG_GRANT_READ_URI_PERMISSION) ==
            PackageManager.PERMISSION_GRANTED
    }
    return uri.takeIf { allowed }
}

internal fun allowsImport(scheme: String?, authority: String?, hasReadGrant: () -> Boolean): Boolean {
    if (scheme != "content" || authority == null || !providerName.matches(authority)) return false
    return when (authority.lowercase()) {
        ContactsContract.AUTHORITY, "contacts", "com.android.providers.contacts" -> false
        else -> hasReadGrant()
    }
}

/** Each share requires a separate decision, even for repeated shares of the same URI. */
internal class SharedPhoto private constructor(val uri: Uri) {
    companion object {
        fun from(context: Context, intent: Intent): SharedPhoto? = runCatching {
            if (intent.type?.startsWith("image/", ignoreCase = true) != true) return null
            val stream = when (intent.action) {
                Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                Intent.ACTION_SEND_MULTIPLE ->
                    IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)?.firstOrNull()
                else -> return null
            } ?: return null
            context.grantedImportUri(stream)?.let(::SharedPhoto)
        }.getOrNull()
    }
}

/** Recheck immediately before the first read, including for picker results. */
internal fun Context.readImportPhoto(input: Uri): Pair<ByteArray, String>? = runCatching {
    val uri = grantedImportUri(input) ?: return null
    val bytes = contentResolver.openInputStream(uri)?.use(java.io.InputStream::readBytes) ?: return null
    bytes to (contentResolver.getType(uri) ?: "image/jpeg")
}.getOrNull()
