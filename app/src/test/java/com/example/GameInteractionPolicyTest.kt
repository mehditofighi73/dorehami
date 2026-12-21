package com.example

import com.example.data.Player
import com.example.data.distributeTeamPoints
import com.example.data.selectRandomStarter
import com.example.data.shouldReplaceCurrentCardAfterGeneration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameInteractionPolicyTest {
    @Test
    fun `starter selection is empty when there are no players`() {
        assertNull(selectRandomStarter(emptyList()))
    }

    @Test
    fun `starter selection always chooses a player from the active roster`() {
        val players = listOf(
            Player("a", "A", "🌹"),
            Player("b", "B", "🫖"),
            Player("c", "C", "🍉"),
        )

        repeat(100) {
            val selected = selectRandomStarter(players)
            assertTrue(selected != null && selected in players)
        }
    }

    @Test
    fun `new Gemini card replaces the visible card only while waiting`() {
        assertTrue(shouldReplaceCurrentCardAfterGeneration(4, 3, isWaitingForNextCard = true))
        assertTrue(!shouldReplaceCurrentCardAfterGeneration(4, 4, isWaitingForNextCard = true))
        assertTrue(!shouldReplaceCurrentCardAfterGeneration(4, 3, isWaitingForNextCard = false))
        assertTrue(!shouldReplaceCurrentCardAfterGeneration(2, 3, isWaitingForNextCard = true))
    }

    @Test
    fun `team rewards are distributed without multiplying the total`() {
        val team = listOf(
            Player("a", "A", "🌹"),
            Player("b", "B", "🫖"),
            Player("c", "C", "🍉"),
        )

        val rewards = distributeTeamPoints(team, 10)

        assertEquals(mapOf("a" to 4, "b" to 3, "c" to 3), rewards)
        assertEquals(10, rewards.values.sum())
    }

    @Test
    fun `team reward distribution ignores duplicate members and empty teams`() {
        val a = Player("a", "A", "🌹")
        val b = Player("b", "B", "🫖")

        assertEquals(mapOf("a" to 2, "b" to 1), distributeTeamPoints(listOf(a, a, b), 3))
        assertTrue(distributeTeamPoints(emptyList(), 3).isEmpty())
        assertTrue(distributeTeamPoints(listOf(a), 0).isEmpty())
    }
}
