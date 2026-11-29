package dev.petko.md.project.ui.insights

import kotlin.math.sqrt

internal class ShakeDetector(
    private val threshold: Float = 3.0f,
    private val cooldownMs: Long = 1_500L,
    private val gravitySmoothing: Float = 0.8f
) {
    private var gravityX = 0f
    private var gravityY = 0f
    private var gravityZ = 0f
    private var initialized = false
    private var lastShakeTime: Long? = null

    fun onAcceleration(x: Float, y: Float, z: Float, timestampMs: Long): Boolean {
        if (!initialized) {
            gravityX = x
            gravityY = y
            gravityZ = z
            initialized = true
            return false
        }

        val linearX = x - gravityX
        val linearY = y - gravityY
        val linearZ = z - gravityZ
        gravityX = gravityX * gravitySmoothing + x * (1f - gravitySmoothing)
        gravityY = gravityY * gravitySmoothing + y * (1f - gravitySmoothing)
        gravityZ = gravityZ * gravitySmoothing + z * (1f - gravitySmoothing)

        val linearAcceleration = sqrt(linearX * linearX + linearY * linearY + linearZ * linearZ)
        if (
            linearAcceleration < threshold ||
            lastShakeTime?.let { timestampMs - it < cooldownMs } == true
        ) {
            return false
        }

        lastShakeTime = timestampMs
        return true
    }
}
