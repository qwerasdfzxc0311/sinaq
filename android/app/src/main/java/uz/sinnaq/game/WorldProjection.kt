package uz.sinnaq.game
import kotlin.math.cos
import kotlin.math.PI
object WorldProjection {
    const val ORIGIN_LON = 59.6166
    const val ORIGIN_LAT = 42.4619
    private const val METERS_PER_DEGREE = 111320.0
    data class LocalPoint(val x: Float, val z: Float)
    fun toLocal(longitude: Double, latitude: Double): LocalPoint {
        val x = (longitude - ORIGIN_LON) * METERS_PER_DEGREE * cos(ORIGIN_LAT * PI / 180.0)
        val z = -(latitude - ORIGIN_LAT) * METERS_PER_DEGREE
        return LocalPoint(x.toFloat(), z.toFloat())
    }
}
