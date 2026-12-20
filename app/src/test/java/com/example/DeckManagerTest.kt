package com.example

import com.example.data.DeckManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeckManagerTest {
    @Test
    fun `draw multiple keeps cards unique across a deck boundary`() {
        val deck = DeckManager(listOf("one", "two", "three"))
        deck.draw()
        deck.draw()

        val lastCard = deck.drawMultiple(3)

        assertEquals(3, lastCard.size)
        assertEquals(3, lastCard.distinct().size)
    }

    @Test
    fun `draw multiple returns requested count when enough cards remain`() {
        val deck = DeckManager(listOf("one", "two", "three", "four"))

        val batch = deck.drawMultiple(3)

        assertEquals(3, batch.size)
        assertEquals(3, batch.distinct().size)
    }

    @Test
    fun `non positive batch size returns empty list`() {
        val deck = DeckManager(listOf("one", "two"))

        assertTrue(deck.drawMultiple(0).isEmpty())
        assertTrue(deck.drawMultiple(-1).isEmpty())
    }
}
