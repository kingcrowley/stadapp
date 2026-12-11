package cc.stadapp.stad.core

import cc.stadapp.stad.core.NotifyAsk.Outcome
import org.junit.Assert.assertEquals
import org.junit.Test

class NotifyAskTest {

    @Test
    fun allowedIsGranted() {
        assertEquals(Outcome.Granted, NotifyAsk.outcome(granted = true, rationaleBefore = false, rationaleAfter = false))
        assertEquals(Outcome.Granted, NotifyAsk.outcome(granted = true, rationaleBefore = true, rationaleAfter = false))
    }

    @Test
    fun firstRefusalSetsTheRationaleFlag() {
        assertEquals(Outcome.Refused, NotifyAsk.outcome(granted = false, rationaleBefore = false, rationaleAfter = true))
    }

    @Test
    fun secondRefusalClearsItAgain() {
        assertEquals(Outcome.Refused, NotifyAsk.outcome(granted = false, rationaleBefore = true, rationaleAfter = false))
    }

    @Test
    fun backLeavesTheFlagUnsetAndIsNoAnswer() {
        assertEquals(Outcome.NoAnswer, NotifyAsk.outcome(granted = false, rationaleBefore = false, rationaleAfter = false))
    }

    @Test
    fun backAfterAnEarlierRefusalIsStillNoAnswer() {
        assertEquals(Outcome.NoAnswer, NotifyAsk.outcome(granted = false, rationaleBefore = true, rationaleAfter = true))
    }
}
