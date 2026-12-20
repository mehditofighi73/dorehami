package com.example.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class PenaltyWheelMathTest {
    @Test
    fun `fixed top pointer selects the correct slice at zero rotation`() {
        assertEquals(9, penaltySliceIndex(rotationDegrees = 0f, sliceCount = 12))
    }

    @Test
    fun `slice selection follows wheel rotation`() {
        assertEquals(6, penaltySliceIndex(rotationDegrees = 90f, sliceCount = 12))
        assertEquals(0, penaltySliceIndex(rotationDegrees = 270f, sliceCount = 12))
    }

    @Test
    fun `slice selection normalizes full rotations`() {
        assertEquals(6, penaltySliceIndex(rotationDegrees = 450f, sliceCount = 12))
    }
}
