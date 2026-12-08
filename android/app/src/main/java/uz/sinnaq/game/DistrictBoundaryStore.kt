package uz.sinnaq.game

import android.content.Context
import org.json.JSONObject

data class DistrictBoundary(
    val id: String,
    val name: String,
    val polygons: List<List<WorldProjection.LocalPoint>>
)

class DistrictBoundaryStore(context: Context) {
    private val appContext = context.applicationContext

    fun load(): List<DistrictBoundary> {
        val text = appContext.assets.open("world/karakalpakstan-admin2.geojson")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(text)
        val features = root.optJSONArray("features") ?: error("District feature list missing")
        val result = ArrayList<DistrictBoundary>(features.length())
        for (i in 0 until features.length()) {
            val feature = features.getJSONObject(i)
            val properties = feature.getJSONObject("properties")
            val geometry = feature.getJSONObject("geometry")
            val type = geometry.getString("type")
            val coordinates = geometry.getJSONArray("coordinates")
            val rings = ArrayList<List<WorldProjection.LocalPoint>>()
            when (type) {
                "Polygon" -> {
                    if (coordinates.length() > 0) rings.add(readRing(coordinates.getJSONArray(0)))
                }
                "MultiPolygon" -> {
                    for (p in 0 until coordinates.length()) {
                        val polygon = coordinates.getJSONArray(p)
                        if (polygon.length() > 0) rings.add(readRing(polygon.getJSONArray(0)))
                    }
                }
                else -> error("Unsupported ADM2 geometry: $type")
            }
            val valid = rings.filter { it.size >= 3 }
            if (valid.isNotEmpty()) {
                result.add(DistrictBoundary(
                    properties.optString("shapeID", i.toString()),
                    properties.optString("displayName", properties.optString("shapeName", "District")),
                    valid
                ))
            }
        }
        require(result.size >= 14) { "ADM2 district layer is incomplete: \${result.size}" }
        return result
    }

    private fun readRing(coordinates: org.json.JSONArray): List<WorldProjection.LocalPoint> {
        val points = ArrayList<WorldProjection.LocalPoint>(coordinates.length())
        for (i in 0 until coordinates.length()) {
            val point = coordinates.getJSONArray(i)
            points.add(WorldProjection.toLocal(point.getDouble(0), point.getDouble(1)))
        }
        return PolygonTriangulator.normalize(points)
    }
}
