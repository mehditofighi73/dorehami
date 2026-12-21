package com.example

import com.example.data.GameId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavigationStackTest {
    @Test
    fun backReturnsThroughActualNavigationHistory() {
        val stack = AppNavigationStack()

        stack.push(AppScreen.Rules(GameId.GOL_YA_POOCH))
        stack.push(AppScreen.Playing(GameId.GOL_YA_POOCH))
        stack.push(AppScreen.PenaltyWheel("loser-1"))

        assertEquals(AppScreen.Playing(GameId.GOL_YA_POOCH), stack.pop())
        assertEquals(AppScreen.Rules(GameId.GOL_YA_POOCH), stack.pop())
        assertEquals(AppScreen.Home, stack.pop())
    }

    @Test
    fun pushingCurrentDestinationDoesNotCreateDuplicateHistory() {
        val stack = AppNavigationStack(listOf(AppScreen.Home, AppScreen.Players))

        stack.push(AppScreen.Players)

        assertEquals(2, stack.snapshot().size)
        assertEquals(AppScreen.Players, stack.current)
    }

    @Test
    fun emptyRestoredHistoryFallsBackToHome() {
        val stack = AppNavigationStack(emptyList())

        assertEquals(AppScreen.Home, stack.current)
        assertTrue(stack.snapshot().isNotEmpty())
    }

    @Test
    fun penaltyWheelKeepsItsOriginatingScreenInHistory() {
        val stack = AppNavigationStack(
            listOf(
                AppScreen.Home,
                AppScreen.Rules(GameId.HAFT_SANG),
                AppScreen.Playing(GameId.HAFT_SANG),
                AppScreen.PenaltyWheel("player-2"),
            )
        )

        assertEquals(AppScreen.Playing(GameId.HAFT_SANG), stack.pop())
    }
}
