package calino.malinov.ski.platform

import org.junit.Assert.*
import org.junit.Test

class SharedPhotoGrantTest {
    @Test fun reservedAndNonCanonicalAuthoritiesNeverReachGrantLookup() {
        for (authority in listOf(null, "", "contacts", "CONTACTS", "com.android.contacts",
            "com.android.providers.contacts", "0@com.android.contacts", "user@contacts",
            "com.android.%63ontacts", "0%40contacts", "contacts:123", "contacts\\other",
        )) {
            assertFalse(authority, allowsImport("content", authority) { error("unexpected lookup") })
        }
        assertFalse(allowsImport("file", "photos") { true })
        assertFalse(allowsImport("android.resource", "photos") { true })
    }

    @Test fun everyOtherProviderRequiresAnExplicitGrantForTheStream() {
        for (authority in listOf("com.android.calendar", "example.photos", "com.android.providers.media.documents")) {
            assertFalse(allowsImport("content", authority) { false })
            assertTrue(allowsImport("content", authority) { true })
        }
    }
}
