package calino.malinov.ski.data.config

import calino.malinov.ski.data.model.CalDavForm
import calino.malinov.ski.state.accountId
import com.google.gson.Strictness
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.security.GeneralSecurityException
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

internal sealed class ConfigFailure : Exception() {
    object InvalidUrl : ConfigFailure()
    object Download : ConfigFailure()
    object TooLarge : ConfigFailure()
    object Invalid : ConfigFailure()
    object Version : ConfigFailure()
    object Headers : ConfigFailure()
    object Unlock : ConfigFailure()
    object Account : ConfigFailure()
    object Duplicate : ConfigFailure()
}

private fun valid(condition: Boolean) {
    if (!condition) throw ConfigFailure.Invalid
}

// Android's JSONObject accepts comments, unquoted strings and duplicate keys.
// Bound nesting even in ignored extensions and keep JSON numbers distinct from strings.
private fun JsonReader.value(depth: Int = 0): Any? {
    valid(depth <= 24)
    return when (peek()) {
        JsonToken.BEGIN_OBJECT -> {
            beginObject()
            val fields = mutableMapOf<String, Any?>()
            while (hasNext()) {
                val key = nextName()
                valid(key !in fields)
                fields[key] = value(depth + 1)
            }
            endObject()
            fields
        }
        JsonToken.BEGIN_ARRAY -> {
            beginArray()
            val list = mutableListOf<Any?>()
            while (hasNext()) list.add(value(depth + 1))
            endArray()
            list
        }
        JsonToken.STRING -> nextString()
        JsonToken.NUMBER -> nextString().toIntOrNull()
        JsonToken.BOOLEAN -> nextBoolean()
        JsonToken.NULL -> { nextNull(); null }
        else -> throw ConfigFailure.Invalid
    }
}

private fun Any?.fields() = this as? Map<*, *> ?: throw ConfigFailure.Invalid
private fun Any?.string() = this as? String ?: throw ConfigFailure.Invalid

private fun Any?.bytes(): ByteArray {
    // Web setup emits padded Base64, the command-line generator unpadded Base64URL.
    val text = string()
    valid(!(text.any { it == '-' || it == '_' } && text.any { it == '+' || it == '/' }))
    val encoded = text.replace('-', '+').replace('_', '/')
    valid(encoded.length <= 5500)
    val bytes = Base64.getDecoder().decode(encoded)
    val canonical = Base64.getEncoder().encodeToString(bytes)
    valid(encoded == canonical || encoded == canonical.trimEnd('='))
    return bytes
}

private class Field(raw: Any?) {
    private val salt = raw.fields()["salt"].bytes()
    private val iv = raw.fields()["iv"].bytes()
    private val ciphertext = raw.fields()["ciphertext"].bytes()

    init {
        valid(salt.size == 16 && iv.size == 12 && ciphertext.size in 17..4112)
    }

    suspend fun unlock(master: String): String {
        currentCoroutineContext().ensureActive()
        val spec = PBEKeySpec(master.toCharArray(), salt, 600_000, 256)
        try {
            val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            val aes = Cipher.getInstance("AES/GCM/NoPadding")
            aes.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
            return aes.doFinal(ciphertext).decodeToString(throwOnInvalidSequence = true)
        } catch (_: GeneralSecurityException) {
            throw ConfigFailure.Unlock
        } catch (_: java.nio.charset.CharacterCodingException) {
            throw ConfigFailure.Invalid
        } finally {
            spec.clearPassword()
        }
    }
}

private fun String.safeLabel(limit: Int) = length <= limit && isNotBlank() &&
    none { it.isISOControl() || it in '\u202a'..'\u202e' || it in '\u2066'..'\u2069' }

private class Entry(fields: Map<*, *>) {
    val name = fields["name"].string().trim()
    val url = Field(fields["url"])
    val username = Field(fields["username"])
    val password = Field(fields["password"])

    init {
        valid(name.safeLabel(160))
        if ("headers" in fields && fields["headers"].fields().isNotEmpty()) throw ConfigFailure.Headers
    }
}

internal class EncryptedConfig private constructor(private val entries: List<Entry>) {
    val count get() = entries.size

    suspend fun unlock(master: String): List<CalDavForm> {
        if (master.isEmpty() || master.length > 1024) throw ConfigFailure.Unlock
        val forms = entries.map {
            val server = httpsAddress(it.url.unlock(master)) ?: throw ConfigFailure.Account
            val user = it.username.unlock(master)
            val password = it.password.unlock(master)
            if (!user.safeLabel(512) || user != user.trim() || ':' in user || password.isBlank()) {
                throw ConfigFailure.Account
            }
            CalDavForm(server.toString().trimEnd('/'), user, password, it.name)
        }
        if (forms.distinctBy(::accountId).size != count) throw ConfigFailure.Duplicate
        return forms
    }

    companion object {
        fun parse(bytes: ByteArray): EncryptedConfig {
            if (bytes.size > MaxConfigBytes) throw ConfigFailure.TooLarge
            try {
                val reader = JsonReader(bytes.decodeToString(throwOnInvalidSequence = true).reader())
                reader.strictness = Strictness.STRICT
                val root = reader.value().fields()
                valid(reader.peek() == JsonToken.END_DOCUMENT)
                if (root["version"] != 1) throw ConfigFailure.Version
                valid("credentialMode" !in root)
                val accounts = root["accounts"] as? List<*> ?: throw ConfigFailure.Invalid
                valid(accounts.size in 1..16)
                return EncryptedConfig(accounts.map { Entry(it.fields()) })
            } catch (failure: ConfigFailure) {
                throw failure
            } catch (_: Exception) {
                throw ConfigFailure.Invalid
            }
        }
    }
}
