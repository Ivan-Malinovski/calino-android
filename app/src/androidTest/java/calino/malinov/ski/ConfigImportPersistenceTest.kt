package calino.malinov.ski

import android.content.ContextWrapper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import calino.malinov.ski.data.caldav.KeystoreCredentialStore
import calino.malinov.ski.data.caldav.SharedPreferencesAccountPersistence
import calino.malinov.ski.data.caldav.accountPreferences
import calino.malinov.ski.data.model.CalDavForm
import calino.malinov.ski.data.repository.CalDavAccountStore
import calino.malinov.ski.state.accountId
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ConfigImportPersistenceTest {
    @Test fun atomicImportUsesRealKeystoreAndReloadsCredentials() {
        // A separate preference namespace; never change existing accounts.
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val suffix = UUID.randomUUID().toString()
        val prefix = "config_import_test_$suffix-"
        val names = mutableSetOf<String>()
        val context = object : ContextWrapper(target) {
            override fun getApplicationContext() = this
            override fun getSharedPreferences(name: String, mode: Int) =
                super.getSharedPreferences(prefix + name, mode).also { names += prefix + name }
        }
        val form = CalDavForm("https://import-$suffix.invalid", "test-user", "synthetic-password-$suffix", "Test")
        val id = accountId(form)
        val store = CalDavAccountStore(SharedPreferencesAccountPersistence(context))
        val credentials = KeystoreCredentialStore(context)
        val existing = store.accounts()
        try {
            store.importAccounts(listOf(form), credentials::seal)
            val reloaded = CalDavAccountStore(SharedPreferencesAccountPersistence(context))
            assertEquals(existing + store.accounts().last(), reloaded.accounts())
            assertEquals(form.password, KeystoreCredentialStore(context).load(id)?.password)
            assertEquals(form.username, KeystoreCredentialStore(context).load(id)?.username)
            assertFalse(context.accountPreferences().all.values.any { it.toString().contains(form.password) })
        } finally {
            store.removeAccount(id)
            credentials.clear(id)
        }
        try {
            assertEquals(existing, CalDavAccountStore(SharedPreferencesAccountPersistence(context)).accounts())
            assertNull(KeystoreCredentialStore(context).load(id))
        } finally {
            names.forEach { target.deleteSharedPreferences(it) }
        }
    }
}
