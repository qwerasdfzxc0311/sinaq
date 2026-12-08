package uz.sinnaq.game

import kotlin.math.max
import kotlin.math.min

enum class CrimeType(val heat: Float) {
    ASSAULT(18f),
    VEHICLE_THEFT(28f),
    PROPERTY_DAMAGE(12f),
    WEAPON_THREAT(42f),
    ATTACK_ON_OFFICER(65f)
}

data class PoliceState(
    val heat: Float = 0f,
    val wantedLevel: Int = 0,
    val pursuitActive: Boolean = false,
    val escapedSeconds: Float = 0f,
    val arrested: Boolean = false
)

data class PoliceTick(
    val state: PoliceState,
    val dispatchRequested: Boolean,
    val arrestTriggered: Boolean
)

/** Deterministic wanted/pursuit rules. World AI owns officer movement and line of sight. */
object PoliceSystem {
    fun reportCrime(state: PoliceState, crime: CrimeType): PoliceState {
        if (state.arrested) return state
        val heat = (state.heat + crime.heat).coerceIn(0f, 100f)
        return state.copy(
            heat = heat,
            wantedLevel = levelFor(heat),
            pursuitActive = state.pursuitActive || heat >= 20f,
            escapedSeconds = 0f
        )
    }

    fun tick(
        state: PoliceState,
        deltaSeconds: Float,
        playerSpeed: Float,
        nearestOfficerDistance: Float,
        hasLineOfSight: Boolean
    ): PoliceTick {
        if (state.arrested) return PoliceTick(state, false, false)
        val dt = deltaSeconds.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
        val speed = playerSpeed.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
        val distance = nearestOfficerDistance.takeIf { it.isFinite() } ?: Float.POSITIVE_INFINITY
        val visible = state.pursuitActive && hasLineOfSight
        val arrest = visible && distance <= 2.2f && speed <= 1.8f
        if (arrest) {
            val arrested = state.copy(heat = 0f, wantedLevel = 0, pursuitActive = false, arrested = true)
            return PoliceTick(arrested, false, true)
        }
        val escaped = when {
            hasLineOfSight -> 0f
            state.heat >= 20f || state.escapedSeconds > 0f -> state.escapedSeconds + dt
            else -> 0f
        }
        val escapedLongEnough = !hasLineOfSight && escaped >= 18f
        val heat = if (escapedLongEnough) max(0f, state.heat - 2.5f * dt) else state.heat
        val level = levelFor(heat)
        val pursuit = heat >= 20f && !escapedLongEnough
        val next = state.copy(
            heat = heat,
            wantedLevel = level,
            pursuitActive = pursuit,
            escapedSeconds = if (heat > 0f && !hasLineOfSight) escaped else 0f
        )
        return PoliceTick(next, !state.pursuitActive && pursuit, false)
    }

    private fun levelFor(heat: Float): Int = when {
        heat >= 90f -> 5
        heat >= 70f -> 4
        heat >= 45f -> 3
        heat >= 28f -> 2
        heat >= 20f -> 1
        else -> 0
    }
}
