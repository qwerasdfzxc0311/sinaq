package uz.sinnaq.game

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object HostileSpawnPlanner {
    fun plan(
        target: RoadPoint,
        roadPoints: List<RoadPoint>,
        isBlocked: (Float, Float) -> Boolean,
        count: Int = 3
    ): List<RoadPoint> {
        if (count <= 0) return emptyList()
        val result = ArrayList<RoadPoint>(count)
        fun add(point: RoadPoint) {
            if (result.size >= count || !point.x.isFinite() || !point.z.isFinite()) return
            if (hypot(point.x - target.x, point.z - target.z) !in 22f..95f) return
            if (isBlocked(point.x, point.z)) return
            if (result.none { hypot(it.x - point.x, it.z - point.z) < 18f }) result.add(point)
        }

        roadPoints.asSequence()
            .filter { hypot(it.x - target.x, it.z - target.z) in 22f..95f }
            .sortedBy { hypot(it.x - target.x, it.z - target.z) }
            .forEach(::add)

        // OSM road coverage can be sparse around remote settlements. Use a
        // deterministic open-ground fallback so a combat mission does not
        // silently become a dialogue-only mission when no road vertex exists.
        val radii = floatArrayOf(26f, 38f, 52f, 68f, 84f)
        for (radius in radii) {
            for (index in 0 until 16) {
                if (result.size >= count) return result
                val angle = (2.0 * Math.PI * index / 16.0).toFloat()
                add(RoadPoint(
                    target.x + sin(angle) * radius,
                    target.z - cos(angle) * radius
                ))
            }
        }
        return result
    }
}
