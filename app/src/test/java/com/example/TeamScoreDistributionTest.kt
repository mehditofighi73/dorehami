package com.example

import com.example.data.Player
import com.example.data.distributeTeamPoints
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TeamScoreDistributionTest {
    @Test
    fun `team reward is distributed evenly and preserves total points`() {
        val team = listOf(
            Player("a", "A", "🌹"),
            Player("b", "B", "🫖"),
            Player("c", "C", "🍉"),
        )

        val rewards = distributeTeamPoints(team, 10)

        assertEquals(10, rewards.values.sum())
        assertEquals(4, rewards["a"])
        assertEquals(3, rewards["b"])
        assertEquals(3, rewards["c"])
    }

    @Test
    fun `empty teams and non positive rewards produce no score changes`() {
        assertTrue(distributeTeamPoints(emptyList(), 10).isEmpty())
        assertTrue(distributeTeamPoints(listOf(Player("a", "A", "🌹")), 0).isEmpty())
    }
}
