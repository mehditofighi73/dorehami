package com.example

import com.example.data.Player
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
}
