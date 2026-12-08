package uz.sinnaq.game

import kotlin.math.abs

class DistrictBoundaryIndex(private val districts: List<DistrictBoundary>) {
    val size: Int get() = districts.size

    fun findAt(x: Float, z: Float): String? {
        if (!x.isFinite() || !z.isFinite()) return null
        return districts.firstOrNull { district ->
            district.polygons.any { pointInRing(x, z, it) }
        }?.name
    }

    fun all(): List<DistrictBoundary> = districts

    private fun pointInRing(x: Float, z: Float, ring: List<WorldProjection.LocalPoint>): Boolean {
        if (ring.size < 3) return false
        var inside = false
        var j = ring.lastIndex
        for (i in ring.indices) {
            val a = ring[i]
            val b = ring[j]
            if (onSegment(x, z, a.x, a.z, b.x, b.z)) return true
            val crosses = (a.z > z) != (b.z > z)
            if (crosses) {
                val intersectionX = (b.x - a.x) * (z - a.z) / (b.z - a.z) + a.x
                if (x < intersectionX) inside = !inside
            }
            j = i
        }
        return inside
    }

    private fun onSegment(px: Float, pz: Float, ax: Float, az: Float, bx: Float, bz: Float): Boolean {
        val cross = (px - ax) * (bz - az) - (pz - az) * (bx - ax)
        if (abs(cross) > .05f) return false
        val dot = (px - ax) * (bx - ax) + (pz - az) * (bz - az)
        if (dot < -.05f) return false
        val lengthSquared = (bx - ax) * (bx - ax) + (bz - az) * (bz - az)
        return dot <= lengthSquared + .05f
    }
}
