package calino.malinov.ski

import calino.malinov.ski.data.caldav.CalDavAccountJson
import calino.malinov.ski.data.caldav.commitAccountBatch
import calino.malinov.ski.data.config.*
import calino.malinov.ski.data.model.CalDavAccount
import calino.malinov.ski.data.model.CalDavForm
import calino.malinov.ski.data.repository.CalDavAccountPersistence
import calino.malinov.ski.data.repository.CalDavAccountStore
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.util.Base64

class ConfigImportTest {
    private val raw = checkNotNull(javaClass.getResource("/config-webcrypto.json")).readText()
    private val master = " lås🔒 "
    private fun parse(text: String) = EncryptedConfig.parse(text.toByteArray())
    private fun entry() = JSONObject(raw).getJSONArray("accounts").getJSONObject(0)
    private fun document(vararg entries: JSONObject) =
        """{"version":1,"accounts":[${entries.joinToString()}]}"""

    @Test fun independentWebCryptoAndWebSetupEncodings() = runBlocking {
        val account = entry()
        for (field in listOf("url", "username", "password")) {
            val obj = account.getJSONObject(field)
            for (key in listOf("salt", "iv", "ciphertext")) {
                obj.put(key, Base64.getEncoder().encodeToString(Base64.getUrlDecoder().decode(obj.getString(key))))
            }
        }
        for (text in listOf(raw, document(account))) {
            val form = parse(text).unlock(master).single()
            assertEquals("https://dav.example.invalid/prefix", form.serverUrl)
            assertEquals("søren", form.username)
            assertEquals("päss🔑", form.password)
            assertEquals("Hjem", form.displayName)
        }
    }

    @Test fun authenticationAndDuplicateFailuresRejectEntireBatch() {
        val altered = entry()
        val field = altered.getJSONObject("password")
        val bytes = Base64.getUrlDecoder().decode(field.getString("ciphertext"))
        bytes[0] = (bytes[0].toInt() xor 1).toByte()
        field.put("ciphertext", Base64.getUrlEncoder().withoutPadding().encodeToString(bytes))
        assertThrows(ConfigFailure.Unlock::class.java) { runBlocking { parse(raw).unlock(master.trim()) } }
        assertThrows(ConfigFailure.Unlock::class.java) {
            runBlocking { parse(document(entry(), altered)).unlock(master) }
        }
        assertThrows(ConfigFailure.Duplicate::class.java) {
            runBlocking { parse(document(entry(), entry())).unlock(master) }
        }
    }

    @Test fun malformedPlainMixedUnsupportedAndExcessiveDocuments() {
        val wrongSalt = entry().apply { getJSONObject("url").put("salt", "-") }
        val wrongIv = entry().apply { getJSONObject("username").put("iv", "AAAA") }
        listOf(
            "{}", "[]", raw + "{}", "{version:1}", """{"version":1,"accounts":[]}""",
            raw.replaceFirst("{", """{"version":1,"""), JSONObject(raw).put("version", "1").toString(),
            JSONObject(raw).put("version", 2).toString(),
            JSONObject(raw).put("credentialMode", "plaintext").toString(), document(wrongSalt), document(wrongIv),
            document(entry(), JSONObject()), document(entry().put("username", "plain")),
            document(entry().put("password", "plain").put("url", "plain").put("username", "plain")),
            document(entry().put("name", " ")), document(entry().put("headers", JSONObject().put("X", entry().get("url")))),
            document(*Array(17) { entry() }), "[".repeat(5000) + "]".repeat(5000),
        ).forEach { assertThrows(ConfigFailure::class.java) { parse(it) } }
        assertThrows(ConfigFailure.Invalid::class.java) { EncryptedConfig.parse(byteArrayOf(-1)) }
    }

    @Test fun boundedStreamsAndParser() {
        assertEquals(MaxConfigBytes, ByteArray(MaxConfigBytes).inputStream().readConfig().size)
        val large = ByteArray(MaxConfigBytes + 1)
        assertThrows(ConfigFailure.TooLarge::class.java) { large.inputStream().readConfig() }
        assertThrows(ConfigFailure.TooLarge::class.java) { EncryptedConfig.parse(large) }
    }

    @Test fun onlyExplicitHttpsWithNoEmbeddedCredentialsOrQuery() {
        val base = "https://home.invalid:8443/path%20space/calino"
        val exact = "$base/calino.config.json"
        listOf(base, "$base/", exact).forEach { assertEquals(exact, configUrl(it).toString()) }
        assertEquals("https://home.invalid/calino.config.json", configUrl("https://home.invalid").toString())
        listOf("http://x", "host", "file:///x", "https:///x", "https://a:b@x", "https://@x",
            "https://x#abc", "https://x/?token=a", "https://x:99999", "https://bad\\@x",
        ).forEach { assertThrows(ConfigFailure.InvalidUrl::class.java) { configUrl(it) } }
    }

    @Test fun downloadHasNoSecretsCookiesRedirectsOrUnboundedTimeouts() {
        val url = "https://example.invalid/a/household.json"
        val request = configRequest(url)
        assertEquals(url, request.url.toString())
        assertEquals("GET", request.method)
        assertNull(request.body)
        assertEquals(setOf("Cache-Control", "X-Calino-Config-Fetch"), request.headers.names())
        assertEquals("no-store", request.cacheControl.toString())
        assertFalse(configClient.followRedirects)
        assertFalse(configClient.followSslRedirects)
        assertFalse(configClient.retryOnConnectionFailure)
        assertSame(okhttp3.CookieJar.NO_COOKIES, configClient.cookieJar)
        assertSame(okhttp3.Authenticator.NONE, configClient.authenticator)
        assertTrue(configClient.callTimeoutMillis in 1..15_000)
        assertTrue(configClient.connectTimeoutMillis in 1..5_000)
        assertTrue(configClient.readTimeoutMillis in 1..5_000)
    }

    @Test fun actualTlsFetchRejectsRedirectUnauthorizedAndOversize() {
        val cert = HeldCertificate.Builder().addSubjectAlternativeName("localhost").build()
        val serverTls = HandshakeCertificates.Builder().heldCertificate(cert).build()
        val clientTls = HandshakeCertificates.Builder().addTrustedCertificate(cert.certificate).build()
        val client = configClient.newBuilder().sslSocketFactory(clientTls.sslSocketFactory(), clientTls.trustManager).build()
        MockWebServer().use { server ->
            server.useHttps(serverTls.sslSocketFactory(), false)
            server.start()
            val source = server.url("/calino/prefix").toString()
            assertThrows(ConfigFailure.Download::class.java) { runBlocking { fetchConfig(source) } }
            assertEquals(0, server.requestCount)
            server.enqueue(MockResponse().setBody(raw))
            assertEquals("Hjem", runBlocking { EncryptedConfig.parse(fetchConfig(source, client)).unlock(master) }.single().displayName)
            val request = server.takeRequest()
            assertEquals("/calino/prefix/calino.config.json", request.path)
            assertNull(request.getHeader("Authorization"))
            assertNull(request.getHeader("Cookie"))
            server.enqueue(MockResponse().setResponseCode(302).setHeader("Location", server.url("/steal")))
            assertThrows(ConfigFailure.Download::class.java) { runBlocking { fetchConfig(source, client) } }
            assertEquals(2, server.requestCount)
            server.enqueue(MockResponse().setResponseCode(401))
            assertThrows(ConfigFailure.Download::class.java) { runBlocking { fetchConfig(source, client) } }
            server.enqueue(MockResponse().setChunkedBody("x".repeat(MaxConfigBytes + 1), 1024))
            assertThrows(ConfigFailure.TooLarge::class.java) { runBlocking { fetchConfig(source, client) } }
            assertEquals(4, server.requestCount)
        }
    }

    @Test fun failedPreferenceCommitRestoresOldValuesAndRemovesNewKeys() {
        val original = mapOf("accounts" to "previous", "pass:existing" to "sealed")
        val changes = mapOf("accounts" to "updated", "pass:new" to "ciphertext", "user:new" to "new")
        for (throws in listOf(false, true)) {
            val memory = original.toMutableMap()
            var attempts = 0
            assertThrows(IllegalStateException::class.java) {
                commitAccountBatch(changes, memory::get) { values ->
                    attempts++
                    values.forEach { (key, value) ->
                        if (value == null) memory.remove(key) else memory[key] = value
                    }
                    if (throws && attempts == 1) error("write failed")
                    attempts > 1
                }
            }
            assertEquals(2, attempts)
            assertEquals(original, memory)
        }
    }

    private class Disk : CalDavAccountPersistence {
        var json = "[]"
        var writes = 0
        var fail = false
        override fun load() = CalDavAccountJson.decode(json)
        override fun save(accounts: List<CalDavAccount>) { json = CalDavAccountJson.encode(accounts) }
        override fun saveBatch(accounts: List<CalDavAccount>, sealedCredentials: Map<String, String>) {
            writes++
            if (fail) error("disk full")
            assertEquals(2, sealedCredentials.size)
            save(accounts)
        }
    }

    @Test fun oneCommitOnlyAfterAllCredentialsAndNoPublicationOnFailure() {
        val disk = Disk()
        val store = CalDavAccountStore(disk)
        val forms = listOf("one", "two").map { CalDavForm("https://dav.invalid", it, "sensitive", it) }
        val old = store.addAccount(forms.first().copy(serverUrl = "https://dav.invalid:443", username = "old"), emptyList())
        val notifications = mutableListOf<Int>()
        store.observe { notifications.add(it.size) }
        fun save(batch: List<CalDavForm>) = store.importAccounts(batch) { it.mapValues { "sealed" } }
        assertThrows(ConfigFailure.Duplicate::class.java) { save(forms + forms.first()) }
        assertThrows(ConfigFailure.Duplicate::class.java) { save(forms + forms.first().copy(username = "OLD")) }
        assertThrows(IllegalStateException::class.java) {
            store.importAccounts(forms) { it.mapValues { (id, _) -> if (id.endsWith("two")) error("key") else "sealed" } }
        }
        assertEquals(0, disk.writes)
        disk.fail = true
        assertThrows(IllegalStateException::class.java) { save(forms) }
        assertEquals(listOf(old), disk.load())
        assertEquals(listOf(old), store.accounts())
        assertEquals(listOf(1), notifications)
        disk.fail = false
        save(forms)
        assertEquals(2, disk.writes)
        assertEquals(listOf(1, 3), notifications)
        assertEquals(store.accounts(), CalDavAccountStore(disk).accounts())
        assertEquals(old, store.accounts().first())
        assertFalse(disk.json.contains("sensitive"))
        assertThrows(ConfigFailure.Duplicate::class.java) { save(forms) }
        assertEquals(2, disk.writes)
    }
}
