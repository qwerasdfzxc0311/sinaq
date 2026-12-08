package uz.sinnaq.game

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class OrbitalPosition(val xAu:Double,val yAu:Double,val zAu:Double)
data class CelestialBody(
    val id:String,
    val name:String,
    val orbitRadiusAu:Double,
    val orbitalPeriodDays:Double,
    val radiusKm:Double,
    val phaseRadians:Double=0.0
)
data class ClimateState(
    val season:String,
    val averageTemperatureC:Double,
    val snowChance:Double,
    val rainChance:Double,
    val daylightFactor:Double
)
data class WeatherState(val label:String,val precipitation:Double,val visibilityKm:Double,val windSpeedMps:Double=0.0)
data class SpaceTravelEstimate(
    val destination:String,
    val nominalDays:Double,
    val gameMinutes:Double,
    val gameDays:Double
)

object WorldClock {
    const val REAL_SECONDS_PER_GAME_DAY=24.0*60.0
    const val GAME_SECONDS_PER_DAY=24.0*60.0*60.0
    const val GAME_SECONDS_PER_REAL_SECOND=GAME_SECONDS_PER_DAY/REAL_SECONDS_PER_GAME_DAY
    fun advance(gameSeconds:Double,realDeltaSeconds:Double):Double {
        val safe=if(realDeltaSeconds.isFinite()) realDeltaSeconds.coerceIn(0.0,.25) else 0.0
        val current=if(gameSeconds.isFinite() && gameSeconds>=0.0) gameSeconds else 0.0
        return current+safe*GAME_SECONDS_PER_REAL_SECOND
    }
    fun dayIndex(gameSeconds:Double):Long =
        (if(gameSeconds.isFinite() && gameSeconds>=0.0) gameSeconds else 0.0).div(GAME_SECONDS_PER_DAY).toLong()
    fun hourOfDay(gameSeconds:Double):Double =
        ((if(gameSeconds.isFinite() && gameSeconds>=0.0) gameSeconds else 0.0)%GAME_SECONDS_PER_DAY)/3600.0
    fun formattedTime(gameSeconds:Double):String {
        val h=hourOfDay(gameSeconds)
        val hours=h.toInt().coerceIn(0,23)
        val minutes=((h-hours)*60.0).toInt().coerceIn(0,59)
        return "%02d:%02d".format(hours,minutes)
    }
}

object SolarSystem {
    const val EARTH_YEAR_DAYS=365.256
    const val EARTH_AXIAL_TILT_DEGREES=23.439
    const val MOON_ORBIT_DAYS=27.321661
    private val bodies=listOf(
        CelestialBody("mercury","Merkuriy",.387098,87.969,2439.7),
        CelestialBody("venus","Venera",.723332,224.701,6051.8),
        CelestialBody("earth","Yer",1.0,EARTH_YEAR_DAYS,6371.0),
        CelestialBody("mars","Mars",1.523679,686.980,3389.5),
        CelestialBody("jupiter","Yupiter",5.2044,4332.59,69911.0),
        CelestialBody("saturn","Saturn",9.5826,10759.22,58232.0),
        CelestialBody("uranus","Uran",19.2184,30688.5,25362.0),
        CelestialBody("neptune","Neptun",30.11,60182.0,24622.0)
    )
    fun bodies():List<CelestialBody> = bodies
    fun position(body:CelestialBody,gameDay:Double):OrbitalPosition {
        val safeDay=if(gameDay.isFinite()) gameDay else 0.0
        val angle=2.0*PI*safeDay/body.orbitalPeriodDays+body.phaseRadians
        return OrbitalPosition(body.orbitRadiusAu*cos(angle),0.0,body.orbitRadiusAu*sin(angle))
    }
    fun moonPosition(gameDay:Double):OrbitalPosition {
        val day=if(gameDay.isFinite())gameDay else 0.0
        val earthAngle=2.0*PI*day/EARTH_YEAR_DAYS
        val moonAngle=2.0*PI*day/MOON_ORBIT_DAYS
        val radius=384400.0/149597870.7
        return OrbitalPosition(cos(earthAngle)+radius*cos(moonAngle),0.0,sin(earthAngle)+radius*sin(moonAngle))
    }
    fun moonIllumination(gameDay:Double):Double {
        val phase=2.0*PI*(if(gameDay.isFinite())gameDay else 0.0)/MOON_ORBIT_DAYS
        return (1.0+cos(phase))/2.0
    }
    fun solarElevationFactor(gameDay:Double,hourOfDay:Double,latitudeDegrees:Double):Double {
        val day=((if(gameDay.isFinite())gameDay else 0.0)%EARTH_YEAR_DAYS+EARTH_YEAR_DAYS)%EARTH_YEAR_DAYS
        val declination=EARTH_AXIAL_TILT_DEGREES*PI/180.0*cos(2.0*PI*(day-172.0)/EARTH_YEAR_DAYS)
        val hourAngle=(hourOfDay-12.0)*PI/12.0
        val latitude=latitudeDegrees*PI/180.0
        val altitude=sin(latitude)*sin(declination)+cos(latitude)*cos(declination)*cos(hourAngle)
        return altitude.coerceIn(0.0,1.0)
    }
    fun axialSeasonPhase(gameDay:Double,latitudeDegrees:Double):Double {
        val declination=EARTH_AXIAL_TILT_DEGREES*PI/180.0*cos(2.0*PI*(gameDay-172.0)/EARTH_YEAR_DAYS)
        return sin(latitudeDegrees*PI/180.0)*sin(declination)
    }
    fun climate(gameDay:Double,latitudeDegrees:Double=42.46):ClimateState {
        val phase=((if(gameDay.isFinite())gameDay else 0.0)%EARTH_YEAR_DAYS+EARTH_YEAR_DAYS)%EARTH_YEAR_DAYS
        val season=when(phase.toInt()) { in 80..171->"Jaz"; in 172..263->"Jazdan keyin"; in 264..354->"Gúz"; else->"Qıs" }
        val seasonal=cos(2.0*PI*(phase-200.0)/EARTH_YEAR_DAYS)
        val latitudePenalty=(kotlin.math.abs(latitudeDegrees)-35.0).coerceAtLeast(0.0)*.32
        val temperature=18.0+15.0*seasonal-latitudePenalty
        val snow=((2.0-temperature)/18.0).coerceIn(0.0,.85)
        val rain=(.16+(.10*cos(2.0*PI*(phase-100.0)/EARTH_YEAR_DAYS))).coerceIn(.03,.38)
        val daylight=(.65+.35*axialSeasonPhase(phase,latitudeDegrees)).coerceIn(.65,1.0)
        return ClimateState(season,temperature,snow,rain,daylight)
    }
    fun weather(gameDay:Double,hourOfDay:Double,latitudeDegrees:Double=42.46):WeatherState {
        val climate=climate(gameDay,latitudeDegrees)
        val safeDay=if(gameDay.isFinite())gameDay.toLong() else 0L
        val slot=if(hourOfDay.isFinite())(hourOfDay/6.0).toInt().coerceIn(0,3) else 0
        val signal=kotlin.math.abs(sin((safeDay*127.1+slot*311.7)*.017453292519943295))
        val snow=climate.averageTemperatureC<=1.5 && signal<climate.snowChance
        val rain=!snow && signal<climate.rainChance
        return when {
            snow -> WeatherState("QAR",.65,3.5,8.0)
            rain -> WeatherState("JAŃBIR",.8,6.0,12.0)
            signal>.94 -> WeatherState("BORAN",.35,1.5,20.0)
            else -> WeatherState("ASHIQ",0.0,25.0,4.0)
        }
    }
    fun travelEstimate(destination:String,nominalDays:Double):SpaceTravelEstimate {
        val safe=if(nominalDays.isFinite())nominalDays.coerceAtLeast(0.0) else 0.0
        return SpaceTravelEstimate(destination,safe,safe*24.0,safe)
    }
}
