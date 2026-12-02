package calino.malinov.ski.state

import calino.malinov.ski.data.repository.FixtureRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleCalendarChoiceTest {
    @Test fun aStoredAnswerWinsWhateverTheHistory() {
        assertEquals(SampleCalendarChoice.Skip, SampleCalendarChoice.fromStored("Skip", usedBefore = true))
        assertEquals(SampleCalendarChoice.Show, SampleCalendarChoice.fromStored("Show", usedBefore = false))
    }

    @Test fun aFreshInstallIsAsked() {
        assertEquals(SampleCalendarChoice.Unasked, SampleCalendarChoice.fromStored(null, usedBefore = false))
    }

    @Test fun anInstallThatAlreadyRanKeepsItsSamplesWithoutBeingAsked() {
        assertEquals(SampleCalendarChoice.Show, SampleCalendarChoice.fromStored(null, usedBefore = true))
    }

    @Test fun anUnknownStoredNameFallsBackLikeNoAnswer() {
        assertEquals(SampleCalendarChoice.Unasked, SampleCalendarChoice.fromStored("Maybe", usedBefore = false))
    }

    @Test fun theQuestionIsPendingOnlyOnAFreshInstallWithNoAccount() {
        assertTrue(sampleChoicePending(SampleCalendarChoice.Unasked, hasLiveData = false, frozenForTests = false))
        assertFalse(sampleChoicePending(SampleCalendarChoice.Show, hasLiveData = false, frozenForTests = false))
        assertFalse(sampleChoicePending(SampleCalendarChoice.Skip, hasLiveData = false, frozenForTests = false))
        assertFalse(sampleChoicePending(SampleCalendarChoice.Unasked, hasLiveData = true, frozenForTests = false))
        assertFalse(sampleChoicePending(SampleCalendarChoice.Unasked, hasLiveData = false, frozenForTests = true))
    }

    @Test fun startingEmptyHasNoRecordsButStillWorksAsASampleCalendar() {
        val repository = FixtureRepository(startEmpty = true)
        val snapshot = repository.snapshot()
        assertTrue(snapshot.events.isEmpty())
        assertTrue(snapshot.tasks.isEmpty())
        assertTrue(snapshot.journals.isEmpty())
    }

    @Test fun samplesCanBeSwitchedOffAndBackOn() {
        val repository = FixtureRepository()
        val full = repository.snapshot().events.size
        assertTrue(full > 0)

        repository.setSamplesShown(false)
        assertTrue(repository.snapshot().events.isEmpty())
        assertTrue(repository.snapshot().tasks.isEmpty())

        repository.setSamplesShown(true)
        assertEquals(full, repository.snapshot().events.size)
    }

    @Test fun theChoiceSurvivesTheInMemoryStore() {
        val store = CalinoPreferenceStore.InMemory
        val before = store.loadSampleChoice()
        store.saveSampleChoice(SampleCalendarChoice.Skip)
        assertEquals(SampleCalendarChoice.Skip, store.loadSampleChoice())
        store.saveSampleChoice(before)
    }
}
