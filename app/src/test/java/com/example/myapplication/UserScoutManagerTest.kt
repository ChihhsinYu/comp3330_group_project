package com.example.myapplication

import com.example.myapplication.domain.ScoutBadge
import org.junit.Assert.assertEquals
import org.junit.Test

class UserScoutManagerTest {

    @Test
    fun scoutBadge_minPointsThresholds() {
        assertEquals("Explorer at 0 pts", ScoutBadge.EXPLORER, ScoutBadge.entries.first { 0 >= it.minPoints })
        assertEquals(50, ScoutBadge.PATHFINDER.minPoints)
        assertEquals(150, ScoutBadge.CHAMPION.minPoints)
    }
}
