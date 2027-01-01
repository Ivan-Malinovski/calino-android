package calino.malinov.ski.data.config

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.URI
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resumeWithException

internal const val MaxConfigBytes = 256 * 1024

internal fun httpsAddress(value: String): HttpUrl? {
    if (value.length > 2048 || value.any { it.isWhitespace() || it.isISOControl() || it == '\\' }) return null
    val uri = runCatching { URI(value) }.getOrNull() ?: return null
    if (!uri.scheme.equals("https", true) || uri.host == null || uri.rawUserInfo != null ||
        uri.rawQuery != null || uri.rawFragment != null || uri.rawAuthority.endsWith(':')
    ) return null
    return value.toHttpUrlOrNull()?.takeIf { it.isHttps && !it.host.endsWith('.') }
}

internal fun configUrl(input: String): HttpUrl {
    val url = httpsAddress(input.trim()) ?: throw ConfigFailure.InvalidUrl
    if (url.pathSegments.last().endsWith(".json", ignoreCase = true)) return url
    return url.newBuilder().addPathSegment("calino.config.json").build()
}

internal fun InputStream.readConfig(): ByteArray {
    val bytes = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val n = read(buffer)
        if (n < 0) return bytes.toByteArray()
        if (n > MaxConfigBytes - bytes.size()) throw ConfigFailure.TooLarge
        bytes.write(buffer, 0, n)
    }
}

// Deliberately isolated from DAV credentials, certificates, cookies and caches.
internal val configClient by lazy {
    OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .retryOnConnectionFailure(false)
        .callTimeout(15, TimeUnit.SECONDS)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()
}

internal suspend fun fetchConfig(input: String, client: OkHttpClient? = null): ByteArray {
    // Validate before creating an HTTP client (and initializing platform TLS).
    val request = configRequest(input)
    // Also cover time queued for a dispatcher thread or a blocked DNS lookup.
    return withTimeoutOrNull(16_000) { download(request, client ?: configClient) } ?: throw ConfigFailure.Download
}

internal fun configRequest(input: String): Request =
    Request.Builder().url(configUrl(input))
        .header("X-Calino-Config-Fetch", "1")
        .header("Cache-Control", "no-store")
        .build()

private suspend fun download(request: Request, client: OkHttpClient): ByteArray =
    suspendCancellableCoroutine { result ->
        val call = client.newCall(request)
        result.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = result.resumeWithException(ConfigFailure.Download)

            override fun onResponse(call: Call, response: Response) {
                result.resumeWith(runCatching {
                    response.use {
                        if (it.code != 200) throw ConfigFailure.Download
                        val body = it.body ?: throw ConfigFailure.Download
                        if (body.contentLength() > MaxConfigBytes) throw ConfigFailure.TooLarge
                        body.byteStream().readConfig()
                    }
                })
            }
        })
    }
