package calino.malinov.ski

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import calino.malinov.ski.state.SharedPreferencesPreferenceStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Turning a sample calendar off has to outlive the process: it used to be
 * composition state, so Personal, Work and Travel came back on every launch.
 * Against the real `SharedPreferences` for the same reason as the projected
 * calendar test -- the string-set round trip is the thing worth asserting.
 */
@RunWith(AndroidJUnit4::class)
class HiddenSampleCalendarPreferenceTest {

    private val store = SharedPreferencesPreferenceStore(ApplicationProvider.getApplicationContext())

    @Before fun clear() {
        store.saveHiddenSampleCalendars(emptySet())
        store.saveHiddenSampleTaskCalendars(emptySet())
    }

    @After fun tidy() = clear()

    @Test fun everySampleCalendarIsShownByDefault() {
        assertEquals(emptySet<String>(), store.loadHiddenSampleCalendars())
        assertEquals(emptySet<String>(), store.loadHiddenSampleTaskCalendars())
    }

    @Test fun hidingSurvivesAReload() {
        store.saveHiddenSampleCalendars(setOf("personal", "travel"))
        store.saveHiddenSampleTaskCalendars(setOf("work"))

        val reloaded = SharedPreferencesPreferenceStore(ApplicationProvider.getApplicationContext())
        assertEquals(setOf("personal", "travel"), reloaded.loadHiddenSampleCalendars())
        assertEquals(setOf("work"), reloaded.loadHiddenSampleTaskCalendars())
    }

    @Test fun showingACalendarAgainForgetsIt() {
        store.saveHiddenSampleCalendars(setOf("personal", "work"))
        store.saveHiddenSampleCalendars(store.loadHiddenSampleCalendars() - "personal")
        assertEquals(setOf("work"), store.loadHiddenSampleCalendars())
    }
}
