package uz.sinnaq.game

data class WorldChunkMeta(
    val id: String,
    val file: String,
    val minX: Float,
    val minZ: Float,
    val maxX: Float,
    val maxZ: Float
) {
    fun distanceSquared(x: Float, z: Float): Float {
        val dx = when {
            x < minX -> minX - x
            x > maxX -> x - maxX
            else -> 0f
        }
        val dz = when {
            z < minZ -> minZ - z
            z > maxZ -> z - maxZ
            else -> 0f
        }
        return dx * dx + dz * dz
    }
}

class WorldChunkIndex(chunks: List<WorldChunkMeta>) {
    private val byId = chunks.associateBy { it.id }
    val size: Int get() = byId.size

    fun get(id: String): WorldChunkMeta? = byId[id]

    fun nearby(x: Float, z: Float, radiusMeters: Float, maxChunks: Int = 16): List<WorldChunkMeta> {
        if (!x.isFinite() || !z.isFinite() || !radiusMeters.isFinite() || radiusMeters < 0f || maxChunks <= 0) {
            return emptyList()
        }
        val radiusSquared = radiusMeters * radiusMeters
        return byId.values.asSequence()
            .map { it to it.distanceSquared(x, z) }
            .filter { it.second <= radiusSquared }
            .sortedWith(compareBy<Pair<WorldChunkMeta, Float>> { it.second }.thenBy { it.first.id })
            .take(maxChunks)
            .map { it.first }
            .toList()
    }

    fun nearestDistanceSquared(x: Float, z: Float): Float =
        byId.values.minOfOrNull { it.distanceSquared(x, z) } ?: Float.POSITIVE_INFINITY
}
