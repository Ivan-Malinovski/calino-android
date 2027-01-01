package calino.malinov.ski.data.repository

import androidx.compose.runtime.mutableStateOf
import calino.malinov.ski.data.caldav.DavCredentials
import calino.malinov.ski.data.config.ConfigFailure
import calino.malinov.ski.data.model.CalDavAccount
import calino.malinov.ski.data.model.CalDavCalendar
import calino.malinov.ski.data.model.CalDavForm
import calino.malinov.ski.data.model.CalendarProtocol
import calino.malinov.ski.data.model.ContactAddressBook
import calino.malinov.ski.state.accountId
import calino.malinov.ski.state.defaultDisplayName
import calino.malinov.ski.state.normalizeServerUrl
import java.io.Closeable
import java.util.Locale
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Persistence for the account list.
 *
 * Passwords never travel through here -- they live in the credential store,
 * encrypted. This holds only what is safe to write as plain JSON: server URL,
 * username, display name, and the discovered collections with their enabled
 * flags.
 */
interface CalDavAccountPersistence {
    fun load(): List<CalDavAccount>
    fun save(accounts: List<CalDavAccount>)

    fun saveBatch(accounts: List<CalDavAccount>, sealedCredentials: Map<String, String>): Unit =
        error("Atomic account import unavailable")

    /** Keeps the store in-memory, as it was before accounts persisted. */
    object None : CalDavAccountPersistence {
        override fun load(): List<CalDavAccount> = emptyList()
        override fun save(accounts: List<CalDavAccount>) = Unit
    }
}

/**
 * Holder for connected CalDAV accounts, kept deliberately apart from
 * [CalinoRepository] so the frozen fixture contract stays untouched. It mirrors
 * that repository's `mutableStateOf` plus observer shape so the UI reads both
 * the same way.
 *
 * No password is ever stored here: only the URL, username, and discovered
 * collections. The password goes to the credential store, encrypted under an
 * Android Keystore key.
 */
class CalDavAccountStore(
    private val persistence: CalDavAccountPersistence = CalDavAccountPersistence.None,
) {
    private val state = mutableStateOf<List<CalDavAccount>>(persistence.load())
    private val listeners = CopyOnWriteArrayList<(List<CalDavAccount>) -> Unit>()

    fun accounts(): List<CalDavAccount> = state.value

    fun observe(listener: (List<CalDavAccount>) -> Unit): Closeable {
        listeners += listener
        listener(accounts())
        return Closeable { listeners.remove(listener) }
    }

    /**
     * Adds the account, or replaces one already connected to the same server and
     * username, so reconnecting corrects a selection rather than duplicating it.
     */
    fun addAccount(
        form: CalDavForm,
        calendars: List<CalDavCalendar>,
        addressBooks: List<ContactAddressBook> = emptyList(),
    ): CalDavAccount {
        val account = CalDavAccount(
            id = accountId(form),
            displayName = defaultDisplayName(form),
            serverUrl = normalizeServerUrl(form.serverUrl) ?: form.serverUrl.trim(),
            username = form.username.trim(),
            // The account form lists discovered collections before any resource read.
            calendars = calendars.map { it.copy(ctag = null, syncToken = null) },
            addressBooks = addressBooks.map { it.copy(ctag = null, syncToken = null) },
            protocol = form.protocol,
            clientCertificateAlias = form.clientCertificateAlias,
        )
        update { existing ->
            val without = existing.filterNot { it.id == account.id }
            without + account
        }
        return account
    }

    fun setCalendarEnabled(accountId: String, calendarId: String, enabled: Boolean) {
        update { accounts ->
            accounts.map { account ->
                if (account.id != accountId) {
                    account
                } else {
                    account.copy(
                        calendars = account.calendars.map { calendar ->
                            if (calendar.id == calendarId) calendar.copy(enabled = enabled) else calendar
                        },
                    )
                }
            }
        }
    }

    fun updateCalendarPresentation(
        accountId: String,
        calendarId: String,
        visible: Boolean? = null,
        showTasksInViews: Boolean? = null,
        name: String? = null,
        color: Long? = null,
    ) {
        update { accounts ->
            accounts.map { account ->
                if (account.id != accountId) account else account.copy(
                    calendars = account.calendars.map { calendar ->
                        if (calendar.id != calendarId) calendar else calendar.copy(
                            visible = visible ?: calendar.visible,
                            showTasksInViews = showTasksInViews ?: calendar.showTasksInViews,
                            name = name ?: calendar.name,
                            color = color ?: calendar.color,
                        )
                    },
                )
            }
        }
    }

    /**
     * Sets the visibility of many calendars in one stored write. Toggling them
     * one at a time would persist, notify and (through the caller) start a sync
     * for each; [visibility] maps an account id to the calendars to set.
     */
    fun updateCalendarsVisibility(visibility: Map<String, Map<String, Boolean>>) {
        if (visibility.isEmpty()) return
        update { accounts ->
            accounts.map { account ->
                val wanted = visibility[account.id] ?: return@map account
                account.copy(
                    calendars = account.calendars.map { calendar ->
                        wanted[calendar.id]?.let { calendar.copy(visible = it) } ?: calendar
                    },
                )
            }
        }
    }

    /**
     * Moves an account to the other protocol. The collections are dropped, not
     * migrated: a DAV href and a JMAP synthetic href differ, and a sync token is
     * not a state string, so reusing either across protocols would be nonsense.
     * The next discovery lists them afresh.
     */
    fun setProtocol(accountId: String, protocol: CalendarProtocol) {
        update { accounts ->
            accounts.map { account ->
                if (account.id != accountId || account.protocol == protocol) account
                else account.copy(protocol = protocol, calendars = emptyList(), addressBooks = account.addressBooks)
            }
        }
    }

    fun setClientCertificate(accountId: String, alias: String?) {
        update { accounts ->
            accounts.map { account ->
                if (account.id == accountId) account.copy(clientCertificateAlias = alias) else account
            }
        }
    }

    /** Replaces an account's collections after a rediscovery. */
    fun replaceCalendars(accountId: String, calendars: List<CalDavCalendar>) {
        update { accounts ->
            accounts.map { account ->
                if (account.id == accountId) account.copy(calendars = calendars) else account
            }
        }
    }

    fun replaceScheduling(accountId: String, addresses: Set<String>, autoSchedule: Boolean) {
        update { accounts ->
            accounts.map { account ->
                if (account.id == accountId) account.copy(
                    calendarUserAddresses = addresses,
                    autoSchedule = autoSchedule,
                ) else account
            }
        }
    }

    fun setAddressBookEnabled(accountId: String, addressBookId: String, enabled: Boolean) {
        update { accounts ->
            accounts.map { account ->
                if (account.id != accountId) account else account.copy(
                    addressBooks = account.addressBooks.map { book ->
                        if (book.id == addressBookId) book.copy(enabled = enabled) else book
                    },
                )
            }
        }
    }

    fun replaceAddressBooks(accountId: String, addressBooks: List<ContactAddressBook>) {
        update { accounts ->
            accounts.map { account -> if (account.id == accountId) account.copy(addressBooks = addressBooks) else account }
        }
    }

    fun removeAccount(accountId: String) {
        update { accounts -> accounts.filterNot { it.id == accountId } }
    }

    internal fun importAccounts(
        forms: List<CalDavForm>,
        seal: (Map<String, DavCredentials>) -> Map<String, String>,
    ) {
        require(forms.isNotEmpty())
        val additions = forms.map {
            CalDavAccount(accountId(it), it.displayName, it.serverUrl, it.username, emptyList())
        }
        val ids = additions.map { it.id }.toSet()
        val canonicalIds = additions.map(::importIdentity).toSet()
        if (ids.size != forms.size || canonicalIds.size != forms.size) throw ConfigFailure.Duplicate
        val credentials = seal(forms.associate { accountId(it) to it.credentials() })
        // Recheck after encryption. A concurrent sync may have refreshed the
        // existing collection lists, or a manual connection may have won.
        synchronized(this) {
            val current = accounts()
            if (current.any { it.id in ids || importIdentity(it) in canonicalIds }) throw ConfigFailure.Duplicate
            val next = current + additions
            persistence.saveBatch(next, credentials)
            state.value = next
            listeners.forEach { it(next) }
        }
    }

    private fun importIdentity(account: CalDavAccount): String {
        val normalized = account.serverUrl.toHttpUrlOrNull()?.toString() ?: account.serverUrl
        return normalized.trimEnd('/').lowercase(Locale.US) + "|" + account.username.trim().lowercase(Locale.US)
    }

    @Synchronized
    private fun update(transform: (List<CalDavAccount>) -> List<CalDavAccount>) {
        state.value = transform(state.value)
        persistence.save(state.value)
        listeners.forEach { it(state.value) }
    }
}
