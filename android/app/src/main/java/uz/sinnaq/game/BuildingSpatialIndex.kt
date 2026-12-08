package uz.sinnaq.game

import kotlin.math.floor

data class BuildingEntryPoint(\n    val buildingId: Int,\n    val approachX: Float,\n    val approachZ: Float,\n    val distanceMeters: Float\n)\n\ndata class BuildingBox(
    val id: Int,
    val minX: Float,
    val maxX: Float,
    val minZ: Float,
    val maxZ: Float,
    val polygon: FloatArray
)

class BuildingSpatialIndex(private val cellSize: Float = 64f) {
    private val cells = HashMap<Long, MutableList<BuildingBox>>()
    private val ids = HashSet<Int>()
    val size: Int get() = ids.size

    init { require(cellSize.isFinite() && cellSize > 0f) }

    fun clear() {
        cells.clear()
        ids.clear()
    }

    fun add(box: BuildingBox): Boolean {
        if (box.id < 0 || box.id in ids || !box.minX.isFinite() || !box.maxX.isFinite() ||
            !box.minZ.isFinite() || !box.maxZ.isFinite() || box.maxX < box.minX ||
            box.maxZ < box.minZ || box.polygon.size < 6 || box.polygon.size % 2 != 0) return false
        ids.add(box.id)
        val minCellX = floor(box.minX / cellSize).toInt()
        val maxCellX = floor(box.maxX / cellSize).toInt()
        val minCellZ = floor(box.minZ / cellSize).toInt()
        val maxCellZ = floor(box.maxZ / cellSize).toInt()
        for (cx in minCellX..maxCellX) for (cz in minCellZ..maxCellZ) {
            cells.getOrPut(key(cx, cz)) { ArrayList() }.add(box)
        }
        return true
    }

    fun candidates(x: Float, z: Float, radius: Float): List<BuildingBox> {
        if (!x.isFinite() || !z.isFinite() || !radius.isFinite() || radius < 0f) return emptyList()
        val minCellX = floor((x - radius) / cellSize).toInt()
        val maxCellX = floor((x + radius) / cellSize).toInt()
        val minCellZ = floor((z - radius) / cellSize).toInt()
        val maxCellZ = floor((z + radius) / cellSize).toInt()
        val seen = HashSet<Int>()
        val result = ArrayList<BuildingBox>()
        for (cx in minCellX..maxCellX) for (cz in minCellZ..maxCellZ) {
            for (box in cells[key(cx, cz)].orEmpty()) {
                if (seen.add(box.id)) result.add(box)
            }
        }
        return result
    }

    fun nearestEntry(x: Float, z: Float, maxDistance: Float): BuildingEntryPoint? {
        if (!x.isFinite() || !z.isFinite() || !maxDistance.isFinite() || maxDistance <= 0f) return null
        val limitSquared = maxDistance * maxDistance
        var best: BuildingEntryPoint? = null
        var bestSquared = limitSquared
        for (box in candidates(x, z, maxDistance)) {
            val polygon = box.polygon
            val centerX = (box.minX + box.maxX) * .5f
            val centerZ = (box.minZ + box.maxZ) * .5f
            for (i in polygon.indices step 2) {
                val next = (i + 2) % polygon.size
                val ax = polygon[i]
                val az = polygon[i + 1]
                val bx = polygon[next]
                val bz = polygon[next + 1]
                val dx = bx - ax
                val dz = bz - az
                val lengthSquared = dx * dx + dz * dz
                val t = if (lengthSquared <= 1e-8f) 0f else
                    (((x - ax) * dx + (z - az) * dz) / lengthSquared).coerceIn(0f, 1f)
                val edgeX = ax + dx * t
                val edgeZ = az + dz * t
                val distanceSquared = (x - edgeX) * (x - edgeX) + (z - edgeZ) * (z - edgeZ)
                if (distanceSquared < bestSquared) {
                    var outwardX = x - edgeX
                    var outwardZ = z - edgeZ
                    var length = kotlin.math.hypot(outwardX, outwardZ)
                    if (length < .001f) {
                        outwardX = edgeX - centerX
                        outwardZ = edgeZ - centerZ
                        length = kotlin.math.hypot(outwardX, outwardZ)
                    }
                    length = length.coerceAtLeast(.001f)
                    bestSquared = distanceSquared
                    best = BuildingEntryPoint(
                        box.id, edgeX + outwardX / length * 1.15f,
                        edgeZ + outwardZ / length * 1.15f,
                        kotlin.math.sqrt(distanceSquared)
                    )
                }
            }
        }
        return best
    }

    fun blocks(x: Float, z: Float, radius: Float): Boolean {
        for (box in candidates(x, z, radius)) {
            if (FootprintCollision.blocks(
                    x, z, radius, box.minX, box.maxX, box.minZ, box.maxZ, box.polygon
                )) return true
        }
        return false
    }

    private fun key(x: Int, z: Int): Long =
        (x.toLong() shl 32) xor (z.toLong() and 0xffffffffL)
}
