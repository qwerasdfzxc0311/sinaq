package uz.sinnaq.game

import kotlin.math.floor

data class BuildingBox(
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
