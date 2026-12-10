package uz.sinnaq.game

/**
 * Distance-based simulation cadence for ambient pedestrians.
 *
 * Rendering remains independent: visible NPCs can still be drawn every frame,
 * while their decision/movement logic runs less often as they move away.
 */
object NpcUpdateCadence {
    fun intervalSeconds(distanceMeters:Float):Float {
        if (!distanceMeters.isFinite() || distanceMeters < 0f) return 1.2f
        return when {
            distanceMeters <= 28f -> 0.10f
            distanceMeters <= 65f -> 0.28f
            distanceMeters <= 120f -> 0.65f
            else -> 1.2f
        }
    }

    /** Returns a bounded simulation delta, preserving accumulated elapsed time. */
    fun consumeElapsed(accumulatedSeconds:Float, frameDeltaSeconds:Float, intervalSeconds:Float):Pair<Float,Float> {
        val accumulated=(if(accumulatedSeconds.isFinite()) accumulatedSeconds else 0f)
            .coerceIn(0f,1.5f)
        val frame=(if(frameDeltaSeconds.isFinite()) frameDeltaSeconds else 0f)
            .coerceIn(0f,0.25f)
        val interval=if(intervalSeconds.isFinite()) intervalSeconds.coerceIn(.05f,1.2f) else 1.2f
        val total=(accumulated+frame).coerceAtMost(1.5f)
        if(total<interval) return 0f to total
        val step=total.coerceAtMost(.75f)
        return step to (total-step)
    }
}
