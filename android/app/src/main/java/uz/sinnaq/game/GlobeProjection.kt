package uz.sinnaq.game

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.atan2
import kotlin.math.asin

data class GlobePoint(val x:Double,val y:Double,val z:Double)
data class GeographicPoint(val latitude:Double,val longitude:Double,val altitudeKm:Double)

object GlobeProjection {
    const val EARTH_MEAN_RADIUS_KM=6371.0088
    fun toSphere(latitude:Double,longitude:Double,altitudeKm:Double=0.0):GlobePoint? {
        if(!latitude.isFinite() || !longitude.isFinite() || !altitudeKm.isFinite()) return null
        if(latitude !in -90.0..90.0 || longitude !in -180.0..180.0 || altitudeKm !in -1.0..100000.0) return null
        val lat=latitude*PI/180.0
        val lon=longitude*PI/180.0
        val radius=EARTH_MEAN_RADIUS_KM+altitudeKm
        return GlobePoint(
            radius*cos(lat)*cos(lon),
            radius*sin(lat),
            -radius*cos(lat)*sin(lon)
        )
    }
    fun toGeographic(point:GlobePoint):GeographicPoint? {
        if(!point.x.isFinite() || !point.y.isFinite() || !point.z.isFinite()) return null
        val radius=sqrt(point.x*point.x+point.y*point.y+point.z*point.z)
        if(radius<1.0) return null
        val latitude=asin((point.y/radius).coerceIn(-1.0,1.0))*180.0/PI
        val longitude=atan2(-point.z,point.x)*180.0/PI
        return GeographicPoint(latitude,longitude,radius-EARTH_MEAN_RADIUS_KM)
    }
    fun earthRotationRadians(gameSeconds:Double):Double {
        val safe=if(gameSeconds.isFinite() && gameSeconds>=0.0)gameSeconds else 0.0
        return 2.0*PI*(safe%WorldClock.GAME_SECONDS_PER_DAY)/WorldClock.GAME_SECONDS_PER_DAY
    }
    fun rotate(point:GlobePoint,rotationRadians:Double):GlobePoint {
        if(!rotationRadians.isFinite()) return point
        val c=cos(rotationRadians); val s=sin(rotationRadians)
        return GlobePoint(point.x*c-point.z*s,point.y,point.x*s+point.z*c)
    }
}
