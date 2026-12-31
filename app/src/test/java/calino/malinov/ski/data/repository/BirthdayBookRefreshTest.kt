package calino.malinov.ski.data.repository

import calino.malinov.ski.data.caldav.*
import calino.malinov.ski.data.model.BirthdaySettings
import calino.malinov.ski.data.model.CalDavForm
import calino.malinov.ski.data.model.ContactAddressBook
import calino.malinov.ski.data.model.toNewContact
import calino.malinov.ski.notify.birthdayFirings
import calino.malinov.ski.notify.birthdayNotification
import calino.malinov.ski.widget.WidgetAgendaBuilder
import java.net.SocketTimeoutException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BirthdayBookRefreshTest {
    @get:Rule val folder = TemporaryFolder()
    private val today = LocalDate.of(2026, 5, 18)
    private val credentials = DavCredentials("synthetic", "synthetic")
    private val book = DiscoveredAddressBook("https://example.invalid/book/", "Contacts")
    private val calendar = DiscoveredCalendar("https://example.invalid/cal/", "Work", 1, false, setOf("VEVENT"))
    private val card = CardResource("one.vcf", "etag",
        "BEGIN:VCARD\r\nVERSION:4.0\r\nUID:one\r\nFN:Pat\r\nBDAY:19900518\r\nEND:VCARD")
    private val entry = CachedAddressBook(book.url, Instant.EPOCH, listOf(card))
    private val cache = object : CalendarCache by CalendarCache.None {
        var cachedBook: CachedAddressBook? = entry
        override fun load(calendarUrl: String) = CachedCalendar(
            calendarUrl, Instant.EPOCH, today.minusMonths(1), today.plusMonths(1), emptyList(),
        )
        override fun loadAddressBook(addressBookUrl: String) = cachedBook?.takeIf { it.addressBookUrl == addressBookUrl }
        override fun evictAddressBooksExcept(addressBookUrls: Set<String>) {
            if (book.url !in addressBookUrls) cachedBook = null
        }
        override fun saveCompleteAddressBook(entry: CachedAddressBook): Boolean {
            cachedBook = entry
            return true
        }
    }
    private val calendars = object : CalendarFetching by CalDavFetcher() {
        override suspend fun fetchIncremental(
            calendar: DiscoveredCalendar, credentials: DavCredentials, cachedResources: List<CalendarResource>?,
            windowStart: LocalDate, windowEnd: LocalDate, storedCursor: CollectionCursor?,
        ) = IncrementalFetchResult(FetchResult(), CollectionCursor(), CalendarFetchMode.Full)
    }
    private val zone = ZoneOffset.UTC
    private val early = today.atStartOfDay().toInstant(zone)
    private val settings = BirthdaySettings(calino = true, notify = true)
    private val overlay = BirthdayOverlay(settings, emptyList(), today.year, "Birthdays")

    @Test fun disablingLastPopulatedBookWithEmptyCalendarHidesNamesBeforeRediscovery() = runTest {
        val accounts = CalDavAccountStore()
        val account = accounts.addAccount(
            CalDavForm("https://example.invalid/", "synthetic"), listOf(calendar.toCalDavCalendar()),
            listOf(ContactAddressBook(book.url)),
        )
        val primary = CalDavRepository(calendars, backgroundScope, cache, today = { today })
        val connections = CalDavConnectionManager(
            accounts, InMemoryCredentialStore().apply { save(account.id, credentials) },
            primary, CalDavDiscovery(), scope = backgroundScope,
        )
        connections.restoreFromCache()
        fun currentOverlay() = overlay.copy(enabledBooks = accounts.enabledBirthdayBooks())
        val repository = ImportingRepository(primary, birthdays = currentOverlay())
        val handle = accounts.observeBirthdayBooks { repository.setBirthdays(currentOverlay()) }
        try {
            val retained = repository.snapshot()
            val plan = birthdayFirings(retained, settings, early, zone)
            val due = plan.single { it.displayDate == today }
            assertEquals("🎂 Pat", WidgetAgendaBuilder.build(retained, today).days.first().rows.single().title)
            val rediscovery = async {
                delay(10_000)
                val latest = accounts.accounts().single()
                accounts.replaceAddressBooks(latest.id, mergeDiscoveredAddressBooks(latest, listOf(book)))
                connections.onCalendarsToggled()
                primary.synchronize()
            }
            testScheduler.runCurrent()
            accounts.setAddressBookEnabled(account.id, book.url, false)
            connections.onCalendarsToggled()

            // The empty calendar cache does not replace the previous primary publication.
            assertFalse(rediscovery.isCompleted)
            assertTrue(primary.snapshot().addressBooks.single().enabled)
            assertEquals("Pat", primary.snapshot().contacts.single().displayName)
            assertNull(cache.cachedBook)
            val enabled = accounts.enabledBirthdayBooks()
            val current = repository.snapshot()
            assertTrue(WidgetAgendaBuilder.build(current, today).empty)
            assertTrue(WidgetAgendaBuilder.build(retained.forBirthdayDisplay(settings, false, enabled), today).empty)
            assertTrue(birthdayFirings(current, settings, due.at, zone, plan).isEmpty())
            assertNull(birthdayNotification(due, retained, settings, false, true, due.at, zone, enabledBooks = enabled))
            assertTrue(rediscovery.await() is RepositorySyncResult.Success)
            assertFalse(accounts.accounts().single().addressBooks.single().enabled)
            assertTrue(WidgetAgendaBuilder.build(repository.snapshot(), today).empty)
        } finally {
            handle.close()
            repository.close()
        }
    }

    private fun reports(requests: MutableList<String>, vararg statuses: Int): CardDavFetcher {
        val recovered = """<multistatus xmlns="DAV:" xmlns:c="urn:ietf:params:xml:ns:carddav">
            <response><href>/book/one.vcf</href><propstat><prop><getetag>next</getetag>
            <c:address-data>${card.vcf.replace("FN:Pat", "FN:Kim")}</c:address-data>
            </prop><status>HTTP/1.1 200 OK</status></propstat></response></multistatus>"""
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            requests += "${request.method} ${request.url}"
            val status = statuses.getOrNull(requests.lastIndex) ?: 500
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(status).message("REPORT")
                .body((if (status == 207) recovered else "").toResponseBody()).build()
        }.build()
        return CardDavFetcher(DavHttp(client))
    }

    @Test fun forbiddenThenRateLimitedCannotRestoreCachedBirthdays() = deniedThenRateLimited(403)

    @Test fun goneThenRateLimitedCannotRestoreCachedBirthdays() = deniedThenRateLimited(410)

    private fun deniedThenRateLimited(status: Int) = runTest {
        val requests = mutableListOf<String>()
        val fetcher = reports(requests, status, 429, 429, 207, 429)
        val root = folder.newFolder()
        assertTrue(FileCalendarCache(root).saveCompleteAddressBook(entry))
        var commits = 0
        val source = CardDavSource(book, credentials, "account")
        fun open(current: CardDavSource = source) = CalDavRepository(
            calendars, backgroundScope, FileCalendarCache(root), today = { today }, cardFetcher = fetcher,
        ).apply {
            setAddressBookCursorListener { _, _, _ -> commits++ }
            setSources(listOf(CalDavSource(calendar, credentials, "account")),
                listOf(current), refreshAfterSourceChange = false)
        }
        var repository = open()
        fun view() = overlay.applyTo(repository.snapshot())
        val plan = birthdayFirings(view(), settings, early, zone)
        val due = plan.single { it.displayDate == today }
        fun assertHidden() {
            val snapshot = view()
            assertTrue(snapshot.contacts.isEmpty())
            assertTrue(WidgetAgendaBuilder.build(snapshot, today).empty)
            assertTrue(birthdayFirings(snapshot, settings, due.at, zone, plan).isEmpty())
            assertNull(birthdayNotification(due, snapshot, settings, false, true, due.at, zone))
            assertEquals(0, commits)
        }
        assertEquals("🎂 Pat", WidgetAgendaBuilder.build(view(), today).days.first().rows.single().title)
        val denied = repository.synchronize() as RepositorySyncResult.Success
        assertFalse(denied.retryNeeded)
        assertHidden()
        assertTrue((repository.synchronize() as RepositorySyncResult.Success).retryNeeded)
        assertHidden()

        // Raw vCards and ETags remain available to queued writes. A card update
        // based on an earlier snapshot must not restore book visibility.
        val disk = FileCalendarCache(root)
        assertEquals(entry.resources, disk.loadAddressBook(book.url)?.resources)
        disk.saveAddressBook(entry)
        // Even fresh discovery with a matching ctag must make a real book read.
        repository = open(source.copy(
            addressBook = book.copy(ctag = "same"),
            committedCursor = CollectionCursor("same", "token"), metadataFresh = true,
        ))
        assertHidden()
        assertTrue((repository.synchronize() as RepositorySyncResult.Success).retryNeeded)
        assertHidden()

        val complete = repository.synchronize() as RepositorySyncResult.Success
        assertTrue(complete.warnings.isEmpty())
        assertEquals(1, commits)
        assertEquals("🎂 Kim", WidgetAgendaBuilder.build(view(), today).days.first().rows.single().title)
        repository = open()
        assertEquals("Kim", view().contacts.single().displayName)
        assertTrue((repository.synchronize() as RepositorySyncResult.Success).retryNeeded)
        assertEquals(List(5) { "REPORT ${book.url}" }, requests)
        assertEquals(plan, birthdayFirings(view(), settings, due.at, zone, plan))
        assertEquals("🎂 Kim", birthdayNotification(due, view(), settings, false, true, due.at, zone)?.title)
    }

    @Test fun forbiddenBookHidesPendingNoteEditThroughColdRestore() = pendingNoteEditAfterDenial(403)

    @Test fun goneBookHidesPendingNoteEditThroughColdRestore() = pendingNoteEditAfterDenial(410)

    private fun pendingNoteEditAfterDenial(status: Int) = runTest {
        val requests = mutableListOf<String>()
        val fetcher = reports(requests, status, 429, 429, 207)
        val root = folder.newFolder()
        val queueFile = folder.root.resolve("pending.json")
        assertTrue(FileCalendarCache(root).saveCompleteAddressBook(entry))
        fun repository(queue: FilePendingChangeStore) = CalDavRepository(
            calendars, backgroundScope, FileCalendarCache(root), today = { today }, cardFetcher = fetcher,
            pendingStore = queue, networkAvailable = { false },
        )
        fun CalDavRepository.open() = setSources(
            listOf(CalDavSource(calendar, credentials, "account")), listOf(CardDavSource(book, credentials, "account")),
            refreshAfterSourceChange = false,
        )
        val queue = FilePendingChangeStore(queueFile)
        val warm = repository(queue).apply { open() }
        val pat = warm.snapshot().contacts.single()
        assertTrue(warm.updateContact(pat.id, pat.toNewContact().copy(note = "offline")) is WriteResult.Queued)
        val pending = queue.markRetry(
            queue.snapshot().single().id, PendingChangeFailure("offline", retryAfterSeconds = 86_400),
        )
        assertEquals(PendingChangeType.UPDATE, pending.type)
        assertEquals(card.vcf, pending.baseData)
        assertEquals(card.etag, pending.etag)
        val initial = overlay.applyTo(warm.snapshot())
        val plan = birthdayFirings(initial, settings, early, zone)
        val due = plan.single { it.displayDate == today }
        assertEquals("🎂 Pat", birthdayNotification(due, initial, settings, false, true, due.at, zone)?.title)

        fun assertHidden(publication: CalinoSnapshot) {
            val view = overlay.applyTo(publication)
            assertTrue(WidgetAgendaBuilder.build(view, today).empty)
            assertNull(birthdayNotification(due, view, settings, false, true, due.at, zone))
            assertTrue(birthdayFirings(view, settings, due.at, zone, plan).isEmpty())
            assertTrue(view.contacts.isEmpty())
        }
        repeat(2) {
            assertTrue(warm.synchronize() is RepositorySyncResult.Success)
            assertHidden(warm.snapshot())
        }

        val cold = repository(FilePendingChangeStore(queueFile))
        val publications = mutableListOf<CalinoSnapshot>()
        cold.observe { if (it.addressBooks.isNotEmpty()) publications += it }.use { cold.open() }
        assertTrue(publications.isNotEmpty())
        publications.forEach(::assertHidden)
        assertTrue(cold.synchronize() is RepositorySyncResult.Success)
        assertHidden(cold.snapshot())
        assertEquals(entry.resources, FileCalendarCache(root).loadAddressBook(book.url)?.resources)
        assertEquals(listOf(pending), FilePendingChangeStore(queueFile).snapshot())

        assertTrue((cold.synchronize() as RepositorySyncResult.Success).warnings.isEmpty())
        assertEquals(List(4) { "REPORT ${book.url}" }, requests)
        assertEquals("offline", cold.snapshot().contacts.single().note)
        assertEquals(plan, birthdayFirings(overlay.applyTo(cold.snapshot()), settings, due.at, zone, plan))
        assertEquals(listOf(pending), FilePendingChangeStore(queueFile).snapshot())
    }

    @Test fun failedBookOnlyRefreshCannotKeepTheDeniedSnapshotVisible() = runTest {
        val requests = mutableListOf<String>()
        val repository = CalDavRepository(
            calendars, backgroundScope, cache, today = { today }, cardFetcher = reports(requests, 403, 429),
        )
        repository.setSources(emptyList(), listOf(CardDavSource(book, credentials, "account")),
            refreshAfterSourceChange = false)
        assertEquals("Pat", repository.snapshot().contacts.single().displayName)
        repeat(2) {
            assertTrue(repository.synchronize() is RepositorySyncResult.Failed)
            assertTrue(repository.snapshot().contacts.isEmpty())
        }
        assertEquals(List(2) { "REPORT ${book.url}" }, requests)
    }

    @Test fun partialReadCannotLiftDenialOrHideAnotherAccountsBook() = runTest {
        val accounts = listOf("denied", "allowed")
        val contacts = object : ContactFetching by CardDavFetcher() {
            var first = true
            override suspend fun fetchIncremental(
                book: DiscoveredAddressBook, credentials: DavCredentials, cachedResources: List<CardResource>?,
                storedCursor: CollectionCursor?,
            ): IncrementalCardFetchResult {
                if (credentials.username == "allowed") throw SocketTimeoutException()
                if (first) {
                    first = false
                    throw calDavErrorForStatus(403, book.url)
                }
                return IncrementalCardFetchResult(
                    CardFetchResult(listOf(card), listOf(CardFetchFailure("two.vcf", "missing data"))),
                    CollectionCursor(), CardFetchMode.Full,
                )
            }
        }
        val queue = FilePendingChangeStore(folder.root.resolve("pending.json"))
        val repository = CalDavRepository(
            calendars, backgroundScope, cache, today = { today }, cardFetcher = contacts,
            pendingStore = queue, networkAvailable = { false },
        )
        repository.setSources(listOf(CalDavSource(calendar, credentials, "account")),
            accounts.map { CardDavSource(book, DavCredentials(it, "synthetic"), it) }, refreshAfterSourceChange = false)
        assertEquals(accounts, repository.snapshot().contacts.map { it.accountId })
        // Both accounts have the same book URL and UID. The denied edit must
        // not replace the readable copy, and a pending CREATE stays private too.
        val pat = repository.snapshot().contacts.first()
        assertTrue(repository.updateContact(pat.id, pat.toNewContact().copy(note = "offline")) is WriteResult.Queued)
        assertTrue(repository.addContact(pat.toNewContact().copy(displayName = "Local")) is WriteResult.Queued)
        queue.snapshot().forEach { queue.markRetry(it.id, PendingChangeFailure("offline", retryAfterSeconds = 86_400)) }
        repeat(2) {
            assertTrue((repository.synchronize() as RepositorySyncResult.Success).retryNeeded)
            assertEquals("allowed", repository.snapshot().contacts.single().accountId)
        }
        assertEquals(2, queue.retrying().size)
    }

    @Test fun calendarSuccessAndCardDavReport429KeepDueBirthdayUntilBookRecovers() = runTest {
        val requests = mutableListOf<String>()
        val repository = CalDavRepository(
            calendars, backgroundScope, cache, today = { today }, cardFetcher = reports(requests, 429, 207),
        )
        var commits = 0
        repository.setAddressBookCursorListener { _, _, _ -> commits++ }
        repository.setSources(listOf(CalDavSource(calendar, credentials, "account")),
            listOf(CardDavSource(book, credentials, "account")), refreshAfterSourceChange = false)
        fun view() = overlay.applyTo(repository.snapshot())
        val plan = birthdayFirings(view(), settings, early, zone)
        val due = plan.single { it.displayDate == today }
        val partial = repository.synchronize() as RepositorySyncResult.Success
        assertEquals(listOf("REPORT ${book.url}"), requests)
        assertTrue(partial.retryNeeded)
        assertTrue(partial.warnings.single().contains("429"))
        assertEquals(0, commits)
        assertEquals(entry, cache.cachedBook)
        assertEquals("Pat", view().contacts.single().displayName)
        assertEquals("🎂 Pat", WidgetAgendaBuilder.build(view(), today).days.first().rows.single().title)
        assertEquals(plan, birthdayFirings(view(), settings, due.at, zone, plan))
        assertEquals("🎂 Pat", birthdayNotification(due, view(), settings, false, true, due.at, zone)?.title)

        val complete = repository.synchronize() as RepositorySyncResult.Success
        assertEquals(List(2) { "REPORT ${book.url}" }, requests)
        assertFalse(complete.retryNeeded)
        assertTrue(complete.warnings.isEmpty())
        assertEquals(1, commits)
        assertEquals("next", cache.cachedBook?.resources?.single()?.etag)
        assertEquals(plan, birthdayFirings(view(), settings, due.at, zone, plan))
        assertEquals("🎂 Kim", birthdayNotification(due, view(), settings, false, true, due.at, zone)?.title)
    }

    @Test fun calendarSuccessAndBookTimeoutKeepLastCompleteBirthdayUntilAuthoritativeRemoval() = runTest {
        var unavailable = true
        val contacts = object : ContactFetching by CardDavFetcher() {
            override suspend fun fetchIncremental(
                book: DiscoveredAddressBook, credentials: DavCredentials, cachedResources: List<CardResource>?,
                storedCursor: CollectionCursor?,
            ): IncrementalCardFetchResult {
                if (unavailable) throw SocketTimeoutException()
                return IncrementalCardFetchResult(CardFetchResult(), CollectionCursor(), CardFetchMode.Full)
            }
        }
        val repository = CalDavRepository(calendars, backgroundScope, cache, today = { today }, cardFetcher = contacts)
        var commits = 0
        repository.setAddressBookCursorListener { _, _, _ -> commits++ }
        repository.setSources(listOf(CalDavSource(calendar, credentials, "account")),
            listOf(CardDavSource(book, credentials, "account")), refreshAfterSourceChange = false)
        fun view() = overlay.applyTo(repository.snapshot())
        val plan = birthdayFirings(view(), settings, early, zone)
        val slot = plan.first()
        val partial = repository.synchronize() as RepositorySyncResult.Success
        assertTrue(partial.retryNeeded)
        assertTrue(partial.warnings.isNotEmpty())
        assertEquals(0, commits)
        assertEquals(plan, birthdayFirings(view(), settings, slot.at, zone, plan))
        assertEquals("🎂 Pat", birthdayNotification(slot, view(), settings, false, true, slot.at, zone)?.title)
        unavailable = false
        val complete = repository.synchronize() as RepositorySyncResult.Success
        assertFalse(complete.retryNeeded)
        assertEquals(1, commits)
        assertTrue(birthdayFirings(view(), settings, slot.at, zone, plan).isEmpty())
    }
}
