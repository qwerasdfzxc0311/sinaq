package uz.sinnaq.game

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.zip.ZipFile
import kotlin.math.abs

class WorldDataStore(context: Context) : AutoCloseable {
    private val appContext = context.applicationContext
    private val lock = Any()
    private var archive: ZipFile? = null
    private var placeIndexCache: List<MissionPoi>? = null
    lateinit var index: WorldChunkIndex
        private set
    var generatedAt: String = ""
        private set

    @Synchronized
    fun open(): WorldChunkIndex {
        if (archive != null) return index
        val manifestText = appContext.assets.open("world/manifest.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val manifest = JSONObject(manifestText)
        check(manifest.optString("status") == "ready") { "Bundled regional manifest is not ready" }
        generatedAt = manifest.optString("generatedAt", "")
        val expectedHash = appContext.assets.open("world/WORLD_BUNDLE_SHA256.txt")
            .bufferedReader(Charsets.US_ASCII).use { it.readText().trim().lowercase(Locale.US) }
        require(expectedHash.matches(Regex("[0-9a-f]{64}"))) { "Invalid world bundle SHA-256 asset" }

        val folder = File(appContext.filesDir, "sinnaq-world")
        check(folder.exists() || folder.mkdirs()) { "Cannot create private world-data directory" }
        val target = File(folder, "world-data.zip")
        val storedHash = File(folder, "world-data.sha256")
            .takeIf { it.isFile }?.readText(Charsets.US_ASCII)?.trim()?.lowercase(Locale.US)
        if (!target.isFile || storedHash != expectedHash || sha256(target) != expectedHash) {
            val temporary = File(folder, "world-data.zip.tmp")
            appContext.assets.open("world/world-data.zip").use { input ->
                FileOutputStream(temporary).use { output -> input.copyTo(output, 64 * 1024) }
            }
            check(sha256(temporary) == expectedHash) { "World-data archive checksum mismatch" }
            if (target.exists() && !target.delete()) throw IllegalStateException("Cannot replace old world bundle")
            check(temporary.renameTo(target)) { "Cannot install world-data archive" }
            FileOutputStream(File(folder, "world-data.sha256")).bufferedWriter(Charsets.US_ASCII).use {
                it.write(expectedHash)
            }
        }

        val chunks = manifest.optJSONArray("chunks") ?: error("Manifest chunk list missing")
        val metadata = ArrayList<WorldChunkMeta>(chunks.length())
        for (i in 0 until chunks.length()) {
            val item = chunks.getJSONObject(i)
            val bounds = item.getJSONArray("bounds")
            require(bounds.length() == 4) { "Invalid bounds for chunk ${item.optString("id")}" }
            val minX = bounds.getDouble(0).toFloat()
            val minZ = bounds.getDouble(1).toFloat()
            val maxX = bounds.getDouble(2).toFloat()
            val maxZ = bounds.getDouble(3).toFloat()
            require(minX.isFinite() && minZ.isFinite() && maxX > minX && maxZ > minZ) {
                "Invalid extent for chunk ${item.optString("id")}"
            }
            val file = item.getString("file")
            require(file.startsWith("chunks/") && !file.split('/').contains("..")) {
                "Unsafe archive path for chunk ${item.optString("id")}"
            }
            metadata.add(WorldChunkMeta(item.getString("id"), file, minX, minZ, maxX, maxZ))
        }
        index = WorldChunkIndex(metadata)
        archive = ZipFile(target)
        return index
    }

    fun readChunk(meta: WorldChunkMeta): String = synchronized(lock) {
        val zip = archive ?: error("WorldDataStore is not open")
        val entry = zip.getEntry(meta.file) ?: error("Missing bundled chunk: ${meta.file}")
        require(!entry.isDirectory && entry.size in 1..32_000_000L) { "Invalid chunk entry: ${meta.file}" }
        zip.getInputStream(entry).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    fun readPlaceIndex(): List<MissionPoi> = synchronized(lock) {
        placeIndexCache?.let { return@synchronized it }
        val zip = archive ?: error("WorldDataStore is not open")
        val entry = zip.getEntry("places-index.json") ?: return@synchronized emptyList()
        require(!entry.isDirectory && entry.size in 1..24_000_000L) { "Invalid global place index asset" }
        val root = zip.getInputStream(entry).bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
        val source = root.optJSONArray("places") ?: error("Global place index has no places array")
        require(source.length() <= 50_000) { "Global place index exceeds the supported feature limit" }
        val result = ArrayList<MissionPoi>(source.length())
        val seen = HashSet<String>(source.length())
        for (i in 0 until source.length()) {
            val item = source.optJSONObject(i) ?: continue
            val coordinates = item.optJSONArray("coordinates") ?: continue
            if (coordinates.length() < 2) continue
            val lon = coordinates.optDouble(0, Double.NaN)
            val lat = coordinates.optDouble(1, Double.NaN)
            if (!lon.isFinite() || !lat.isFinite()) continue
            val point = WorldProjection.toLocal(lon, lat)
            if (!point.x.isFinite() || !point.z.isFinite() ||
                abs(point.x) > 500_000f || abs(point.z) > 500_000f) continue
            val chunkId = item.optString("chunkId", "")
            val featureId = item.optString("id", i.toString())
            val id = if (chunkId.isBlank()) featureId else "$chunkId:$featureId"
            if (!seen.add(id)) continue
            val kind = item.optString("kind", "place")
            val name = item.optString("name", "").ifBlank { kind }
            result.add(MissionPoi(id, name, kind, point.x, point.z))
        }
        placeIndexCache = result
        result
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    @Synchronized
    override fun close() {
        archive?.close()
        archive = null
        placeIndexCache = null
    }
}
