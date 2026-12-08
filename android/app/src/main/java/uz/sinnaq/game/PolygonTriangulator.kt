package uz.sinnaq.game

import kotlin.math.abs
import kotlin.math.hypot

object PolygonTriangulator {
    private const val EPSILON = 1e-5f

    fun triangulate(input: List<WorldProjection.LocalPoint>): List<Int> {
        val points = normalize(input)
        if (points.size < 3) return emptyList()
        val area = signedArea(points)
        if (!area.isFinite() || abs(area) <= EPSILON) return emptyList()
        val orientation = if (area > 0f) 1f else -1f
        val remaining = points.indices.toMutableList()
        val triangles = ArrayList<Int>((points.size - 2) * 3)
        var guard = points.size * points.size

        while (remaining.size > 3 && guard-- > 0) {
            var clipped = false
            for (i in remaining.indices) {
                val previous = remaining[(i - 1 + remaining.size) % remaining.size]
                val current = remaining[i]
                val next = remaining[(i + 1) % remaining.size]
                val a = points[previous]
                val b = points[current]
                val c = points[next]
                if (cross(a, b, c) * orientation <= EPSILON) continue
                var containsVertex = false
                for (candidate in remaining) {
                    if (candidate == previous || candidate == current || candidate == next) continue
                    if (insideTriangle(points[candidate], a, b, c, orientation)) {
                        containsVertex = true
                        break
                    }
                }
                if (containsVertex) continue
                triangles.add(previous)
                triangles.add(current)
                triangles.add(next)
                remaining.removeAt(i)
                clipped = true
                break
            }
            if (!clipped) {
                val collinearIndex = remaining.indices.firstOrNull { i ->
                    val a = points[remaining[(i - 1 + remaining.size) % remaining.size]]
                    val b = points[remaining[i]]
                    val c = points[remaining[(i + 1) % remaining.size]]
                    abs(cross(a, b, c)) <= EPSILON
                } ?: return emptyList()
                remaining.removeAt(collinearIndex)
            }
        }
        if (remaining.size != 3) return emptyList()
        triangles.addAll(remaining)
        return triangles
    }

    fun area(points: List<WorldProjection.LocalPoint>): Float {
        val normalized = normalize(points)
        return abs(signedArea(normalized))
    }

    private fun normalize(input: List<WorldProjection.LocalPoint>): List<WorldProjection.LocalPoint> {
        val points = ArrayList<WorldProjection.LocalPoint>(input.size)
        for (point in input) {
            if (!point.x.isFinite() || !point.z.isFinite()) return emptyList()
            val previous = points.lastOrNull()
            if (previous == null || hypot(point.x - previous.x, point.z - previous.z) > EPSILON) {
                points.add(point)
            }
        }
        if (points.size > 1 &&
            hypot(points.first().x - points.last().x, points.first().z - points.last().z) <= EPSILON) {
            points.removeAt(points.lastIndex)
        }
        return points
    }

    private fun signedArea(points: List<WorldProjection.LocalPoint>): Float {
        var sum = 0f
        for (i in points.indices) {
            val a = points[i]
            val b = points[(i + 1) % points.size]
            sum += a.x * b.z - b.x * a.z
        }
        return sum * .5f
    }

    private fun cross(
        a: WorldProjection.LocalPoint,
        b: WorldProjection.LocalPoint,
        c: WorldProjection.LocalPoint
    ): Float = (b.x - a.x) * (c.z - a.z) - (b.z - a.z) * (c.x - a.x)

    private fun insideTriangle(
        p: WorldProjection.LocalPoint,
        a: WorldProjection.LocalPoint,
        b: WorldProjection.LocalPoint,
        c: WorldProjection.LocalPoint,
        orientation: Float
    ): Boolean {
        val ab = cross(a, b, p) * orientation
        val bc = cross(b, c, p) * orientation
        val ca = cross(c, a, p) * orientation
        return ab >= -EPSILON && bc >= -EPSILON && ca >= -EPSILON
    }
}
