package com.example

import com.example.data.AgeGroup
import com.example.data.Familiarity
import com.example.data.GameId
import com.example.data.GameContentPack
import com.example.data.PartyContent
import com.example.data.PartyProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PartyContentTest {
    @Test
    fun `memory pack contains pairs`() {
        val cards = PartyContent.memoryCards.items.flatMap { listOf(it, it) }
        assertEquals(16, cards.size)
        assertEquals(8, cards.toSet().size)
    }

    @Test
    fun `daily challenge index stays in range for negative and positive dates`() {
        assertEquals(4, PartyContent.dailyChallengeIndex(-1, 5))
        assertEquals(4, PartyContent.dailyChallengeIndex(9, 5))
    }

    @Test
    fun `family plan filters taarof and respects available time`() {
        val plan = PartyContent.createPartyPlan(
            PartyProfile(
                playerCount = 4,
                ageGroup = AgeGroup.FAMILY,
                familiarity = Familiarity.FRIENDS,
                availableMinutes = 15,
            )
        )
        assertFalse(GameId.TAAROF_BATTLE in plan)
        assertTrue(plan.sumOf { it.durationMinutes } <= 15)
    }

    @Test
    fun `party planner returns no game when none fits the available time`() {
        val plan = PartyContent.createPartyPlan(
            PartyProfile(
                playerCount = 4,
                ageGroup = AgeGroup.ADULTS,
                familiarity = Familiarity.FRIENDS,
                availableMinutes = 1,
            )
        )
        assertTrue(plan.isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `content packs reject empty content`() {
        GameContentPack<String>("empty", "بستهٔ خالی", 1, emptyList())
    }
}
