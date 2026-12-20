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

    @Test
    fun `sound patterns have unique ids and valid beep settings`() {
        val patterns = PartyContent.soundPatterns.items
        assertEquals(patterns.size, patterns.map { it.id }.toSet().size)
        assertTrue(patterns.all { it.beepCount in 1..4 })
        assertTrue(patterns.all { !it.longBeep || it.beepCount == 1 })
    }

    @Test
    fun `planner never includes games above the current player count`() {
        val plan = PartyContent.createPartyPlan(
            PartyProfile(
                playerCount = 2,
                ageGroup = AgeGroup.ADULTS,
                familiarity = Familiarity.FRIENDS,
                availableMinutes = 60,
            )
        )
        assertTrue(plan.all { it.minPlayers <= 2 })
        assertTrue(plan.none { it.isAppendix })
        assertEquals(plan.size, plan.distinct().size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `party profile rejects more than twelve players`() {
        PartyProfile(13, AgeGroup.ADULTS, Familiarity.FRIENDS, 30)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `party profile rejects negative available time`() {
        PartyProfile(4, AgeGroup.ADULTS, Familiarity.FRIENDS, -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `content packs reject empty content`() {
        GameContentPack<String>("empty", "بستهٔ خالی", 1, emptyList())
    }
}
