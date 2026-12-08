package uz.sinnaq.game

data class StaminaState(val value:Float=100f)
data class StaminaResult(val state:StaminaState,val sprinting:Boolean)

object StaminaSystem {
    fun step(
        state:StaminaState,
        sprintRequested:Boolean,
        crouched:Boolean,
        moving:Boolean,
        deltaSeconds:Float
    ):StaminaResult {
        val current=state.value.takeIf { it.isFinite() }?.coerceIn(0f,100f) ?: 0f
        val dt=deltaSeconds.takeIf { it.isFinite() }?.coerceIn(0f,.25f) ?: 0f
        val sprinting=sprintRequested && moving && !crouched && current>0.1f
        val next=when {
            sprinting -> (current-24f*dt).coerceAtLeast(0f)
            crouched -> (current+18f*dt).coerceAtMost(100f)
            moving -> (current+11f*dt).coerceAtMost(100f)
            else -> (current+16f*dt).coerceAtMost(100f)
        }
        return StaminaResult(StaminaState(next),sprinting)
    }
}
