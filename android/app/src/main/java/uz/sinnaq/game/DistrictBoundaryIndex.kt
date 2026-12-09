package uz.sinnaq.game

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.hypot

class DistrictBoundaryIndex(private val districts: List<DistrictBoundary>) {
    private data class LookupRing(
        val points:List<WorldProjection.LocalPoint>,
        val minX:Float,val maxX:Float,val minZ:Float,val maxZ:Float
    )
    private data class IndexedDistrict(
        val district: DistrictBoundary,
        val minX: Float,
        val maxX: Float,
        val minZ: Float,
        val maxZ: Float,
        val area: Double,
        val lookupRings:List<LookupRing>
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
        val lookupRings=district.polygons.mapNotNull { ring ->
            if(ring.size<3)null else {
                // A bounded coarse ring accelerates the thousands of POI lookups
                // performed at startup. Near its boundary we fall back to the
                // complete source ring, preserving accurate edge classification.
                val stride=ceil(ring.size/512.0).toInt().coerceAtLeast(1)
                val coarse=if(stride==1) ring else ring.filterIndexed { index,_ -> index%stride==0 }
                val lookup=if(coarse.size>=3)coarse else ring
                LookupRing(lookup,lookup.minOf{it.x},lookup.maxOf{it.x},lookup.minOf{it.z},lookup.maxOf{it.z})
            }
        }
        IndexedDistrict(district, minX, maxX, minZ, maxZ, area,lookupRings)
    }

    val size: Int get() = indexed.size

    fun findAt(x: Float, z: Float): String? {
        if (!x.isFinite() || !z.isFinite()) return null
        // District polygons can overlap where a city is nested inside a district.
        // Choose the smallest containing administrative polygon, not whichever
        // feature happened to appear first in the GeoJSON file.
        return indexed.asSequence()
            .filter { x >= it.minX && x <= it.maxX && z >= it.minZ && z <= it.maxZ }
            .filter { entry ->
                entry.lookupRings.any { ring ->
                    if(x<ring.minX||x>ring.maxX||z<ring.minZ||z>ring.maxZ)return@any false
                    val coarseInside=pointInRing(x,z,ring.points)
                    val nearBoundary=distanceToRing(x,z,ring.points)<=2500f
                    if(nearBoundary) entry.district.polygons.any { pointInRing(x,z,it) } else coarseInside
                }
            }
            .minByOrNull { it.area }
            ?.district?.name
    }

    fun all(): List<DistrictBoundary> = indexed.map { it.district }

    private fun distanceToRing(x:Float,z:Float,ring:List<WorldProjection.LocalPoint>):Float {
        var best=Float.POSITIVE_INFINITY
        for(i in ring.indices) {
            val a=ring[i]; val b=ring[(i+1)%ring.size]
            val dx=b.x-a.x; val dz=b.z-a.z
            val lengthSquared=dx*dx+dz*dz
            val t=if(lengthSquared<=1e-8f)0f else (((x-a.x)*dx+(z-a.z)*dz)/lengthSquared).coerceIn(0f,1f)
            val ex=a.x+dx*t; val ez=a.z+dz*t
            best=minOf(best,hypot(x-ex,z-ez))
        }
        return best
    }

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
