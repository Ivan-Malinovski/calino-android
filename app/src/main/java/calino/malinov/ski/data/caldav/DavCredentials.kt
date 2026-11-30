package calino.malinov.ski.data.caldav

import java.util.Base64

/**
 * What one account signs in with: Basic auth and, for a server behind mutual
 * TLS, the alias of a certificate installed on the device.
 *
 * The header is built over UTF-8 bytes per RFC 7617. This is deliberate: the
 * Calino web app had to bypass its DAV library's built-in Basic support because
 * that library encoded Latin-1 and threw outright on any character above
 * U+00FF, which quietly locked out every non-ASCII password.
 */
data class DavCredentials(
    val username: String,
    val password: String,
    /** Names a certificate in Android's credential storage; not a secret. */
    val clientCertificateAlias: String? = null,
) {

    fun basicAuthHeader(): String {
        val raw = "$username:$password".toByteArray(Charsets.UTF_8)
        // java.util.Base64 rather than android.util.Base64: available from API
        // 26, and it works unchanged in plain JVM unit tests, where the Android
        // stub would throw.
        return "Basic " + Base64.getEncoder().encodeToString(raw)
    }

    /** Keeps the password out of logs and crash reports. */
    override fun toString(): String = "DavCredentials(username=$username, password=***)"
}
