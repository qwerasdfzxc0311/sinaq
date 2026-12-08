package uz.sinnaq.game

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sqrt

data class GravityBody(
    val id:String,
    val name:String,
    val gravitationalParameterM3S2:Double,
    val meanRadiusKm:Double,
    val seaLevelDensityKgM3:Double=0.0,
    val atmosphereScaleHeightKm:Double=0.0
)

object OrbitalMechanics {
    private const val G0=9.80665
    val bodies=listOf(
        GravityBody("earth","Yer",3.986004418e14,6371.0088,1.225,8.5),
        GravityBody("moon","Ay",4.9048695e12,1737.4,0.0,0.0),
        GravityBody("mars","Mars",4.282837e13,3389.5,.020,.0111*1000.0),
        GravityBody("venus","Venera",3.24859e14,6051.8,65.0,15.9),
        GravityBody("jupiter","Yupiter",1.26686534e17,69911.0,0.0,0.0),
        GravityBody("saturn","Saturn",3.7931187e16,58232.0,0.0,0.0),
        GravityBody("uranus","Uran",5.793939e15,25362.0,0.0,0.0),
        GravityBody("neptune","Neptun",6.836529e15,24622.0,0.0,0.0)
    )
    fun gravityAtAltitude(body:GravityBody,altitudeKm:Double):Double? {
        if(!altitudeKm.isFinite() || altitudeKm<0.0 || body.meanRadiusKm<=0.0 || body.gravitationalParameterM3S2<=0.0) return null
        val radius=(body.meanRadiusKm+altitudeKm)*1000.0
        return body.gravitationalParameterM3S2/(radius*radius)
    }
    fun circularOrbitSpeedMps(body:GravityBody,altitudeKm:Double):Double? {
        if(!altitudeKm.isFinite() || altitudeKm<0.0 || body.meanRadiusKm<=0.0 || body.gravitationalParameterM3S2<=0.0) return null
        val radius=(body.meanRadiusKm+altitudeKm)*1000.0
        return sqrt(body.gravitationalParameterM3S2/radius)
    }
    fun escapeVelocityMps(body:GravityBody,altitudeKm:Double):Double? {
        val circular=circularOrbitSpeedMps(body,altitudeKm) ?: return null
        return circular*sqrt(2.0)
    }
    fun orbitalPeriodSeconds(body:GravityBody,altitudeKm:Double):Double? {
        if(!altitudeKm.isFinite() || altitudeKm<0.0 || body.meanRadiusKm<=0.0 || body.gravitationalParameterM3S2<=0.0) return null
        val radius=(body.meanRadiusKm+altitudeKm)*1000.0
        return 2.0*PI*sqrt(radius*radius*radius/body.gravitationalParameterM3S2)
    }
    fun atmosphericDensity(body:GravityBody,altitudeKm:Double):Double {
        if(!altitudeKm.isFinite() || altitudeKm<0.0 || body.seaLevelDensityKgM3<=0.0 || body.atmosphereScaleHeightKm<=0.0) return 0.0
        return body.seaLevelDensityKgM3*exp(-altitudeKm/body.atmosphereScaleHeightKm)
    }
    fun dragAccelerationMps2(
        body:GravityBody,
        altitudeKm:Double,
        velocityMps:Double,
        dragCoefficient:Double,
        referenceAreaM2:Double,
        massKg:Double
    ):Double? {
        if(!velocityMps.isFinite() || !dragCoefficient.isFinite() || !referenceAreaM2.isFinite() || !massKg.isFinite()) return null
        if(dragCoefficient<0.0 || referenceAreaM2<0.0 || massKg<=0.0) return null
        val density=atmosphericDensity(body,altitudeKm)
        return .5*density*velocityMps*velocityMps*dragCoefficient*referenceAreaM2/massKg
    }
    fun idealDeltaVelocityMps(initialMassKg:Double,finalMassKg:Double,specificImpulseSeconds:Double):Double? {
        if(!initialMassKg.isFinite() || !finalMassKg.isFinite() || !specificImpulseSeconds.isFinite()) return null
        if(initialMassKg<=finalMassKg || finalMassKg<=0.0 || specificImpulseSeconds<=0.0) return null
        return specificImpulseSeconds*G0*kotlin.math.ln(initialMassKg/finalMassKg)
    }
}
