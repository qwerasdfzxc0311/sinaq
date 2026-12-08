package uz.sinnaq.game

import kotlin.math.abs

class DistrictBoundaryIndex(private val districts: List<DistrictBoundary>) {
    private data class IndexedDistrict(
        val district: DistrictBoundary,
        val minX: Float,
        val maxX: Float,
        val minZ: Float,
        val maxZ: Float,
        val area: Double
    )

    private val indexed = districts.mapNotNull { district ->
        val points = district.polygons.flatten()
        if (points.size < 3) return@mapNotNull null
        val minX = points.minOf { it.x }
        val maxX = points.maxOf { it.x }
        val minZ = points.minOf { it.z }
        val maxZ = points.maxOf { it.z }
        val area = district.polygons.sumOf { ring ->
            if (ring.size < 3) 0.0 else abs(ring.indices.sumOf { index ->
                val a = ring[index]
                val b = ring[(index + 1) % ring.size]
                a.x.toDouble() * b.z.toDouble() - b.x.toDouble() * a.z.toDouble()
            }) * .5
        }
        IndexedDistrict(district, minX, maxX, minZ, maxZ, area)
    }

    val size: Int get() = indexed.size

    fun findAt(x: Float, z: Float): String? {
        if (!x.isFinite() || !z.isFinite()) return null
        // District polygons can overlap where a city is nested inside a district.
        // Choose the smallest containing administrative polygon, not whichever
        // feature happened to appear first in the GeoJSON file.
        return indexed.asSequence()
            .filter { x >= it.minX && x <= it.maxX && z >= it.minZ && z <= it.maxZ }
            .filter { entry -> entry.district.polygons.any { pointInRing(x, z, it) } }
            .minByOrNull { it.area }
            ?.district?.name
    }

    fun all(): List<DistrictBoundary> = indexed.map { it.district }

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
