package calino.malinov.ski.data.caldav

import calino.malinov.ski.data.jmap.JmapDiscovery
import calino.malinov.ski.data.jmap.ProtocolDiscovery
import calino.malinov.ski.data.model.CalDavAccount
import calino.malinov.ski.data.model.CalDavForm
import calino.malinov.ski.data.repository.CalDavAccountPersistence
import calino.malinov.ski.data.repository.CalDavAccountStore
import calino.malinov.ski.state.CalDavConnectResult
import java.security.cert.X509Certificate
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Mutual TLS against a real handshake: what is presented, to which requests, and what happens without it. */
class ClientCertificateTest {

    private val serverRoot = HeldCertificate.Builder().certificateAuthority(0).build()
    private val clientRoot = HeldCertificate.Builder().certificateAuthority(0).build()
    private val serverCertificate = HeldCertificate.Builder()
        .addSubjectAlternativeName("localhost")
        .signedBy(serverRoot)
        .build()
    private val serverTrust = HandshakeCertificates.Builder()
        .addTrustedCertificate(serverRoot.certificate)
        .build()

    private val server = MockWebServer()
    private val installed = mutableMapOf<String, HeldCertificate>()
    private var reads = 0

    private val http = DavHttp(
        client = OkHttpClient.Builder()
            .sslSocketFactory(serverTrust.sslSocketFactory(), serverTrust.trustManager)
            .build(),
        clientCertificates = { alias ->
            reads++
            installed[alias]?.let { ClientCertificate(it.keyPair.private, listOf(it.certificate)) }
        },
        serverTrust = { serverTrust.trustManager },
    )

    private val plain = DavCredentials("test-user", "test-pass")
    private val withCertificate = plain.copy(clientCertificateAlias = "work")

    @Before
    fun setUp() {
        val handshake = HandshakeCertificates.Builder()
            .heldCertificate(serverCertificate)
            .addTrustedCertificate(clientRoot.certificate)
            .build()
        server.useHttps(handshake.sslSocketFactory(), false)
        server.requestClientAuth()
        server.start()
        installed["work"] = clientCertificate()
    }

    @After
    fun tearDown() = server.shutdown()

    private fun clientCertificate() = HeldCertificate.Builder().signedBy(clientRoot).build()

    private fun url() = server.url("/dav/").toString()

    private fun presented(): X509Certificate? =
        server.takeRequest().handshake?.peerCertificates?.firstOrNull() as X509Certificate?

    private suspend fun propfind(credentials: DavCredentials?) {
        server.enqueue(MockResponse().setResponseCode(207))
        assertEquals(207, http.request("PROPFIND", url(), credentials).status)
    }

    @Test
    fun `only requests whose credentials name the certificate present it`() = runBlocking {
        propfind(withCertificate)
        assertEquals(installed.getValue("work").certificate, presented())

        // Same host straight afterwards: neither an anonymous request nor
        // another account may ride on the authenticated connection.
        propfind(null)
        assertNull(presented())
        propfind(plain)
        assertNull(presented())
    }

    @Test
    fun `a server that requires a certificate accepts the account that has one`() = runBlocking {
        server.requireClientAuth()

        propfind(withCertificate)

        assertEquals(installed.getValue("work").certificate, presented())
        assertTrue(runCatching { http.request("PROPFIND", url(), plain) }.isFailure)
    }

    @Test
    fun `a certificate that cannot be read fails the request instead of going without it`() = runBlocking {
        installed.clear()

        val error = runCatching { http.request("PROPFIND", url(), withCertificate) }.exceptionOrNull()

        assertEquals(CalDavErrorCode.Tls, (error as CalDavException).code)
        assertTrue(error.message.orEmpty().contains("work"))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `a replaced certificate is used once the old one is forgotten`() = runBlocking {
        propfind(withCertificate)
        val first = presented()
        propfind(withCertificate)
        presented()
        assertEquals(1, reads)

        installed["work"] = clientCertificate()
        http.forgetClientCertificates()
        propfind(withCertificate)

        val second = presented()
        assertEquals(installed.getValue("work").certificate, second)
        assertTrue(first != second)
    }

    @Test
    fun `a long-lived stream presents the certificate too`() = runBlocking {
        server.enqueue(MockResponse().setBody(": hello\n\n"))

        http.openStream(url(), withCertificate).use { assertEquals(200, it.status) }

        assertEquals(installed.getValue("work").certificate, presented())
    }

    @Test
    fun `adding an account reports a certificate that cannot be read`() = runBlocking {
        installed.clear()
        val discovery = ProtocolDiscovery(CalDavDiscovery(http), JmapDiscovery(http), http)

        val result = discovery.discover(
            CalDavForm(url(), "test-user", "test-pass", clientCertificateAlias = "work"),
        )

        val message = (result as CalDavConnectResult.Failed).message
        assertTrue(message, message.contains("could not be read"))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `the account keeps the alias and supplies it with the stored login`() {
        var saved = emptyList<CalDavAccount>()
        val persistence = object : CalDavAccountPersistence {
            override fun load() = saved
            override fun save(accounts: List<CalDavAccount>) {
                saved = CalDavAccountJson.decode(CalDavAccountJson.encode(accounts))
            }
        }
        val accounts = CalDavAccountStore(persistence)
        val account = accounts.addAccount(
            CalDavForm("https://dav.example.test/", "test-user", "test-pass", clientCertificateAlias = "work"),
            emptyList(),
        )
        val credentials = InMemoryCredentialStore().apply { save(account.id, plain) }

        assertEquals("work", saved.single().clientCertificateAlias)
        assertEquals("work", credentials.loadFor(saved.single())?.clientCertificateAlias)

        accounts.setClientCertificate(account.id, null)

        assertNull(saved.single().clientCertificateAlias)
        assertNull(credentials.loadFor(saved.single())?.clientCertificateAlias)
    }
}
