package uz.sinnaq.game
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.cos
data class MotionState(val x: Float, val z: Float, val yaw: Float = 0f)
object PlayerMotion {
    fun movementSpeed(sprinting:Boolean,crouched:Boolean):Float = when {
        crouched -> 1.55f
        sprinting -> 7.2f
        else -> 3.6f
    }

    fun awarenessDistance(crouched:Boolean):Float = if(crouched) 18f else 34f
    fun step(state: MotionState, moveX: Float, moveY: Float, heading: Float, speedMetersPerSecond: Float, deltaSeconds: Float): MotionState {
        val dt = deltaSeconds.coerceIn(0f, 0.05f)
        var mx = moveX.coerceIn(-1f, 1f)
        var my = moveY.coerceIn(-1f, 1f)
        val magnitude = hypot(mx, my)
        if (magnitude < 0.08f || dt <= 0f) return state
        if (magnitude > 1f) { mx /= magnitude; my /= magnitude }
        val dx = sin(heading) * my + cos(heading) * mx
        val dz = -cos(heading) * my + sin(heading) * mx
        val distance = speedMetersPerSecond.coerceAtLeast(0f) * dt
        return MotionState(state.x + dx * distance, state.z + dz * distance, atan2(dx, -dz))
    }
}
