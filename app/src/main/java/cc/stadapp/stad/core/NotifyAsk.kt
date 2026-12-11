package cc.stadapp.stad.core

/**
 * What the answer to Android's notification permission dialog meant. Android reports Back (or a
 * tap outside the dialog) as "not granted", the same as Don't allow, so Stad tells them apart by
 * whether Android's "show rationale" flag changed: a refusal sets it, and a second refusal (which
 * makes the refusal permanent) clears it again.
 */
object NotifyAsk {

    enum class Outcome {
        /** Allowed. */
        Granted,

        /** Don't allow: stop asking, as the user said no. */
        Refused,

        /** Dismissed with no answer, or Android didn't show the dialog at all. */
        NoAnswer,
    }

    /**
     * @param rationaleBefore Android's "show rationale" flag just before asking.
     * @param rationaleAfter the same flag once the answer came back.
     */
    fun outcome(granted: Boolean, rationaleBefore: Boolean, rationaleAfter: Boolean): Outcome = when {
        granted -> Outcome.Granted
        // A refusal always flips the flag; Back, or no dialog at all, leaves it as it was.
        rationaleBefore != rationaleAfter -> Outcome.Refused
        else -> Outcome.NoAnswer
    }
}
