package calino.malinov.ski.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.security.KeyChain
import android.security.KeyChainException
import androidx.core.content.ContextCompat
import calino.malinov.ski.data.caldav.ClientCertificate
import calino.malinov.ski.data.caldav.ClientCertificateSource

/**
 * Client certificates from Android's credential storage.
 *
 * Access to an alias is granted by the person in the system chooser and
 * outlives the process; the private key itself never leaves the platform.
 */
class KeyChainClientCertificates(context: Context) : ClientCertificateSource {

    private val context = context.applicationContext

    /**
     * Calls [listener] on the main thread when credentials are installed or
     * removed, or this app's access to one changes. A key already read keeps
     * working in a running process, so the caller has to let go of it. Lasts as
     * long as the process.
     */
    fun watch(listener: () -> Unit) {
        val filter = IntentFilter(KeyChain.ACTION_KEYCHAIN_CHANGED).apply {
            addAction(KeyChain.ACTION_KEY_ACCESS_CHANGED)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = listener()
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun load(alias: String): ClientCertificate? = try {
        val key = KeyChain.getPrivateKey(context, alias)
        val chain = KeyChain.getCertificateChain(context, alias)
        if (key == null || chain.isNullOrEmpty()) null else ClientCertificate(key, chain.toList())
    } catch (_: KeyChainException) {
        null
    } catch (_: InterruptedException) {
        Thread.currentThread().interrupt()
        null
    }
}
