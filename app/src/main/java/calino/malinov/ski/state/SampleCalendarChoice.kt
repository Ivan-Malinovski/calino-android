package calino.malinov.ski.state

/**
 * Whether the calendar shown before any account is connected carries sample
 * events. A brand-new install is [Unasked] and is asked once, before anything
 * else is offered; the answer is [Show] or [Skip] and can be changed in
 * Settings while no account is connected.
 *
 * An install that was already in use when the question arrived is [Show]: it
 * has seen the sample calendar for a while and was never asked.
 */
enum class SampleCalendarChoice {
    Unasked,
    Show,
    Skip;

    companion object {
        fun fromStored(name: String?, usedBefore: Boolean): SampleCalendarChoice =
            entries.firstOrNull { it.name == name } ?: if (usedBefore) Show else Unasked
    }
}

/**
 * True when the first-run question should be on screen. It is asked only with
 * no account connected (an account brings its own data), never in the
 * frozen-clock test builds, and never again once answered.
 */
fun sampleChoicePending(choice: SampleCalendarChoice, hasLiveData: Boolean, frozenForTests: Boolean): Boolean =
    choice == SampleCalendarChoice.Unasked && !hasLiveData && !frozenForTests
