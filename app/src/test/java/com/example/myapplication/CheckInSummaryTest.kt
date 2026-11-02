package com.example.myapplication

import com.example.myapplication.data.repository.CheckInSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckInSummaryTest {

    @Test
    fun checkInSummary_defaultValues() {
        val summary = CheckInSummary()
        assertEquals(0, summary.count)
        assertEquals(false, summary.entranceOk)
        assertEquals(false, summary.bathroomOk)
        assertEquals(false, summary.liftOk)
    }

    @Test
    fun checkInSummary_majorityAccessible() {
        val summary = CheckInSummary(
            count = 10,
            entranceOk = true,
            bathroomOk = true,
            liftOk = true,
            latestTimestamp = 1700000000000L
        )
        assertEquals(10, summary.count)
        assertTrue(summary.entranceOk)
        assertTrue(summary.bathroomOk)
        assertTrue(summary.liftOk)
    }
}
