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
    val phaseRadians:Double=0.0,
    val eccentricity:Double=0.0,
    val inclinationDegrees:Double=0.0,
    val longitudeAscendingNodeDegrees:Double=0.0,
    val argumentPeriapsisDegrees:Double=0.0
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

data class SolarLightingState(
    val sunElevationRadians:Double,
    val daylight:Double,
    val twilight:Double,
    val moonlight:Double,
    val ambient:Double,
    val skyRed:Double,
    val skyGreen:Double,
    val skyBlue:Double
)

/** Smooth local sky and ambient-light response around sunrise, sunset and civil twilight. */
object SolarLighting {
    private fun smoothstep(edge0:Double,edge1:Double,value:Double):Double {
        val t=((value-edge0)/(edge1-edge0)).coerceIn(0.0,1.0)
        return t*t*(3.0-2.0*t)
    }

    fun evaluate(gameDay:Double,hourOfDay:Double,latitudeDegrees:Double,moonIllumination:Double):SolarLightingState {
        val day=if(gameDay.isFinite())gameDay else 0.0
        val hour=if(hourOfDay.isFinite())hourOfDay.coerceIn(0.0,24.0) else 12.0
        val latitude=if(latitudeDegrees.isFinite())latitudeDegrees.coerceIn(-90.0,90.0) else 0.0
        val declination=SolarSystem.EARTH_AXIAL_TILT_DEGREES*PI/180.0*
            cos(2.0*PI*(day-172.0)/SolarSystem.EARTH_YEAR_DAYS)
        val hourAngle=(hour-12.0)*PI/12.0
        val lat=latitude*PI/180.0
        val sinElevation=(sin(lat)*sin(declination)+cos(lat)*cos(declination)*cos(hourAngle)).coerceIn(-1.0,1.0)
        val elevation=kotlin.math.asin(sinElevation)
        val daylight=smoothstep(-0.105,0.12,sinElevation)
        val twilight=(1.0-smoothstep(0.0,0.34,kotlin.math.abs(sinElevation)))*
            (1.0-daylight*.72)
        val moon=if(moonIllumination.isFinite())moonIllumination.coerceIn(0.0,1.0) else 0.0
        val moonlight=moon*(1.0-daylight)*.42
        val ambient=(.075+.78*daylight+.105*twilight+moonlight).coerceIn(.055,1.0)
        val skyRed=(.008+.245*daylight+.105*twilight).coerceIn(0.0,.42)
        val skyGreen=(.012+.405*daylight+.055*twilight).coerceIn(0.0,.52)
        val skyBlue=(.035+.49*daylight+.035*twilight+moonlight*.12).coerceIn(0.0,.62)
        return SolarLightingState(elevation,daylight,twilight,moonlight,ambient,skyRed,skyGreen,skyBlue)
    }
}

object SolarSystem {
    const val EARTH_YEAR_DAYS=365.256
    const val EARTH_AXIAL_TILT_DEGREES=23.439
    const val MOON_ORBIT_DAYS=27.321661
    const val SYNODIC_MONTH_DAYS=29.53059
    private val bodies=listOf(
        CelestialBody("mercury","Merkuriy",.387098,87.969,2439.7,174.796*Math.PI/180.0,.2056,7.005,48.331,29.124),
        CelestialBody("venus","Venera",.723332,224.701,6051.8,50.115*PI/180.0,.0068,3.3947,76.68,54.884),
        CelestialBody("earth","Yer",1.0,EARTH_YEAR_DAYS,6371.0,357.517*PI/180.0,.0167,0.00005,-11.26064,114.20783),
        CelestialBody("mars","Mars",1.523679,686.980,3389.5,19.373*PI/180.0,.0934,1.850,49.558,286.502),
        CelestialBody("jupiter","Yupiter",5.2044,4332.59,69911.0,20.02*PI/180.0,.0489,1.303,100.464,273.867),
        CelestialBody("saturn","Saturn",9.5826,10759.22,58232.0,317.02*PI/180.0,.0565,2.489,113.665,339.392),
        CelestialBody("uranus","Uran",19.2184,30688.5,25362.0,142.2386*PI/180.0,.0463,.773,74.006,96.998),
        CelestialBody("neptune","Neptun",30.11,60182.0,24622.0,256.228*PI/180.0,.0095,1.770,131.784,273.187)
    )
    fun bodies():List<CelestialBody> = bodies
    /**
     * Keplerian two-body approximation in heliocentric ecliptic coordinates.
     * Elements are approximate J2000 values; perturbations and light-time are not modeled.
     */
    fun solveEccentricAnomaly(meanAnomalyRadians:Double,eccentricity:Double):Double? {
        if(!meanAnomalyRadians.isFinite() || !eccentricity.isFinite() || eccentricity !in 0.0..<1.0) return null
        val mean=((meanAnomalyRadians%(2.0*PI))+2.0*PI)%(2.0*PI)
        var eccentric=if(eccentricity<.8) mean else PI
        repeat(16) {
            val correction=(eccentric-eccentricity*sin(eccentric)-mean)/(1.0-eccentricity*cos(eccentric))
            eccentric-=correction
            if(kotlin.math.abs(correction)<1e-13) return eccentric
        }
        return eccentric
    }

    fun position(body:CelestialBody,gameDay:Double):OrbitalPosition {
        val elements=listOf(body.orbitRadiusAu,body.orbitalPeriodDays,body.phaseRadians,body.eccentricity,
            body.inclinationDegrees,body.longitudeAscendingNodeDegrees,body.argumentPeriapsisDegrees)
        if(elements.any { !it.isFinite() } || body.orbitRadiusAu<=0.0 || body.orbitalPeriodDays<=0.0 ||
            body.eccentricity !in 0.0..<1.0) return OrbitalPosition(0.0,0.0,0.0)
        val day=if(gameDay.isFinite())gameDay else 0.0
        val mean=body.phaseRadians+2.0*PI*day/body.orbitalPeriodDays
        val eccentricAnomaly=solveEccentricAnomaly(mean,body.eccentricity) ?: return OrbitalPosition(0.0,0.0,0.0)
        val a=body.orbitRadiusAu
        val xOrb=a*(cos(eccentricAnomaly)-body.eccentricity)
        val yOrb=a*sqrt(1.0-body.eccentricity*body.eccentricity)*sin(eccentricAnomaly)
        val argument=body.argumentPeriapsisDegrees*PI/180.0
        val node=body.longitudeAscendingNodeDegrees*PI/180.0
        val inclination=body.inclinationDegrees*PI/180.0
        val xPeri=cos(argument)*xOrb-sin(argument)*yOrb
        val yPeri=sin(argument)*xOrb+cos(argument)*yOrb
        val x=cos(node)*xPeri-sin(node)*cos(inclination)*yPeri
        val y=sin(inclination)*yPeri
        val z=sin(node)*xPeri+cos(node)*cos(inclination)*yPeri
        return OrbitalPosition(x,y,z)
    }

    fun moonPosition(gameDay:Double):OrbitalPosition {
        val day=if(gameDay.isFinite())gameDay else 0.0
        val earth=position(bodies.first { it.id=="earth" },day)
        val moonElements=CelestialBody(
            "moon","Ay",384400.0/149597870.7,MOON_ORBIT_DAYS,1737.4,
            115.3654*PI/180.0,.0549,5.145,125.08,318.15
        )
        val relative=position(moonElements,day)
        return OrbitalPosition(earth.xAu+relative.xAu,earth.yAu+relative.yAu,earth.zAu+relative.zAu)
    }

    fun moonIllumination(gameDay:Double):Double {
        val phase=2.0*PI*(if(gameDay.isFinite())gameDay else 0.0)/SYNODIC_MONTH_DAYS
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
