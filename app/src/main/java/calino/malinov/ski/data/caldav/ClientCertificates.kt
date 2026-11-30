package calino.malinov.ski.data.caldav

import java.net.Socket
import java.security.KeyStore
import java.security.Principal
import java.security.PrivateKey
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLEngine
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509ExtendedKeyManager
import javax.net.ssl.X509TrustManager
import okhttp3.OkHttpClient

/** A private key and the certificate chain that vouches for it, leaf first. */
class ClientCertificate(val privateKey: PrivateKey, val chain: List<X509Certificate>)

/**
 * The client certificates installed on this device, looked up by the alias the
 * person chose. An interface so mutual TLS can be exercised on the JVM, where
 * Android's `KeyChain` does not exist.
 */
fun interface ClientCertificateSource {
    /** Blocks, so never call it on the main thread. Null when the certificate is gone or access was withdrawn. */
    fun load(alias: String): ClientCertificate?
}

/**
 * A client that answers a server's certificate request with [certificate].
 *
 * Server verification is unchanged: [serverTrust] is the platform's trust
 * manager, so the app's network security config (user-installed authorities
 * included) applies exactly as it does without a client certificate. The new
 * socket factory also keeps this client's connections apart from every other
 * client's in the shared pool.
 */
internal fun OkHttpClient.presenting(
    certificate: ClientCertificate,
    serverTrust: X509TrustManager,
): OkHttpClient {
    val context = SSLContext.getInstance("TLS")
    context.init(arrayOf(SingleCertificateKeyManager(certificate)), arrayOf(serverTrust), null)
    return newBuilder().sslSocketFactory(context.socketFactory, serverTrust).build()
}

internal fun platformTrustManager(): X509TrustManager {
    val factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
    factory.init(null as KeyStore?)
    return factory.trustManagers.filterIsInstance<X509TrustManager>().first()
}

/** Offers the one certificate the person chose, whatever issuers the server hints at. */
private class SingleCertificateKeyManager(
    private val certificate: ClientCertificate,
) : X509ExtendedKeyManager() {
    override fun chooseClientAlias(keyType: Array<out String>?, issuers: Array<out Principal>?, socket: Socket?): String =
        Alias

    override fun chooseEngineClientAlias(keyType: Array<out String>?, issuers: Array<out Principal>?, engine: SSLEngine?): String =
        Alias

    override fun getClientAliases(keyType: String?, issuers: Array<out Principal>?): Array<String> = arrayOf(Alias)

    override fun getCertificateChain(alias: String?): Array<X509Certificate>? =
        if (alias == Alias) certificate.chain.toTypedArray() else null

    override fun getPrivateKey(alias: String?): PrivateKey? =
        if (alias == Alias) certificate.privateKey else null

    override fun chooseServerAlias(keyType: String?, issuers: Array<out Principal>?, socket: Socket?): String? = null

    override fun getServerAliases(keyType: String?, issuers: Array<out Principal>?): Array<String>? = null

    private companion object {
        const val Alias = "client"
    }
}
