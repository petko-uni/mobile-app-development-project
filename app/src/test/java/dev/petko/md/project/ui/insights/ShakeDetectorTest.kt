package dev.petko.md.project.ui.insights

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShakeDetectorTest {
    @Test
    fun detectsMovementAboveGravityBaseline() {
        val detector = ShakeDetector()

        assertFalse(detector.onAcceleration(0f, 0f, 9.81f, 0L))
        assertTrue(detector.onAcceleration(4f, 0f, 9.81f, 100L))
    }

    @Test
    fun ignoresStationaryGravityAndSmallMovements() {
        val detector = ShakeDetector()

        assertFalse(detector.onAcceleration(0f, 0f, 9.81f, 0L))
        assertFalse(detector.onAcceleration(0f, 0f, 9.81f, 100L))
        assertFalse(detector.onAcceleration(1f, 0f, 9.81f, 200L))
    }

    @Test
    fun rateLimitsRepeatedShakeEvents() {
        val detector = ShakeDetector()
        detector.onAcceleration(0f, 0f, 9.81f, 0L)

        assertTrue(detector.onAcceleration(4f, 0f, 9.81f, 100L))
        assertFalse(detector.onAcceleration(-4f, 0f, 9.81f, 500L))
        assertTrue(detector.onAcceleration(4f, 0f, 9.81f, 1_700L))
    }
}
