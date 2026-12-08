package uz.sinnaq.game

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class RocketPhase { PAD, ASCENT, COAST, LOW_ORBIT, LANDED, ABORTED }

data class RocketVehicle(
    val dryMassKg:Double,
    val payloadMassKg:Double,
    val initialFuelKg:Double,
    val thrustNewtons:Double,
    val specificImpulseSeconds:Double,
    val dragCoefficient:Double,
    val referenceAreaM2:Double
) {
    fun isValid():Boolean =
        dryMassKg.isFinite() && payloadMassKg.isFinite() && initialFuelKg.isFinite() &&
        thrustNewtons.isFinite() && specificImpulseSeconds.isFinite() &&
        dragCoefficient.isFinite() && referenceAreaM2.isFinite() &&
        dryMassKg>0.0 && payloadMassKg>=0.0 && initialFuelKg>=0.0 &&
        thrustNewtons>0.0 && specificImpulseSeconds>0.0 &&
        dragCoefficient>=0.0 && referenceAreaM2>=0.0
}
data class RocketState(
    val altitudeMeters:Double=0.0,
    val verticalVelocityMps:Double=0.0,
    val downrangeMeters:Double=0.0,
    val horizontalVelocityMps:Double=0.0,
    val fuelKg:Double,
    val phase:RocketPhase=RocketPhase.PAD
)
data class RocketStepResult(val state:RocketState,val thrustNewtons:Double,val gravityMps2:Double,val dragMps2:Double)

object RocketFlightDynamics {
    private const val G0=9.80665
    private val earth=OrbitalMechanics.bodies.first { it.id=="earth" }
    fun step(
        vehicle:RocketVehicle,
        state:RocketState,
        throttle:Double,
        pitchFromVerticalDegrees:Double,
        deltaSeconds:Double
    ):RocketStepResult? {
        if(!vehicle.isValid()) return null
        if(!state.altitudeMeters.isFinite() || !state.verticalVelocityMps.isFinite() ||
            !state.downrangeMeters.isFinite() || !state.horizontalVelocityMps.isFinite() ||
            !state.fuelKg.isFinite() || state.fuelKg<0.0) return null
        if(!throttle.isFinite() || !pitchFromVerticalDegrees.isFinite() || !deltaSeconds.isFinite()) return null
        if(state.phase==RocketPhase.LANDED || state.phase==RocketPhase.ABORTED) return RocketStepResult(state,0.0,0.0,0.0)
        val dt=deltaSeconds.coerceIn(0.0,.25)
        val safeThrottle=throttle.coerceIn(0.0,1.0)
        val pitch=pitchFromVerticalDegrees.coerceIn(0.0,90.0)*PI/180.0
        val fuel=minOf(state.fuelKg,vehicle.initialFuelKg)
        val mass=vehicle.dryMassKg+vehicle.payloadMassKg+fuel
        val requestedThrust=if(fuel>0.0)safeThrottle*vehicle.thrustNewtons else 0.0
        val massFlow=requestedThrust/(vehicle.specificImpulseSeconds*G0)
        val burned=(massFlow*dt).coerceAtMost(fuel)
        val nextFuel=(fuel-burned).coerceAtLeast(0.0)
        val gravity=OrbitalMechanics.gravityAtAltitude(earth,(state.altitudeMeters.coerceAtLeast(0.0))/1000.0) ?: return null
        val speed=kotlin.math.hypot(state.verticalVelocityMps,state.horizontalVelocityMps)
        val drag=OrbitalMechanics.dragAccelerationMps2(
            earth,state.altitudeMeters.coerceAtLeast(0.0)/1000.0,speed,
            vehicle.dragCoefficient,vehicle.referenceAreaM2,mass
        ) ?: return null
        val verticalDrag=if(speed>0.0)drag*state.verticalVelocityMps/speed else 0.0
        val horizontalDrag=if(speed>0.0)drag*state.horizontalVelocityMps/speed else 0.0
        val thrust=requestedThrust
        val verticalAcceleration=thrust*cos(pitch)/mass-gravity-verticalDrag
        val horizontalAcceleration=thrust*sin(pitch)/mass-horizontalDrag
        val nextVerticalVelocity=state.verticalVelocityMps+verticalAcceleration*dt
        val nextHorizontalVelocity=state.horizontalVelocityMps+horizontalAcceleration*dt
        val nextAltitude=state.altitudeMeters+(state.verticalVelocityMps+nextVerticalVelocity)*.5*dt
        val nextRange=state.downrangeMeters+(state.horizontalVelocityMps+nextHorizontalVelocity)*.5*dt
        if(nextAltitude<=0.0 && nextVerticalVelocity<0.0) {
            val landed=state.copy(altitudeMeters=0.0,verticalVelocityMps=0.0,downrangeMeters=nextRange,horizontalVelocityMps=0.0,fuelKg=nextFuel,phase=RocketPhase.LANDED)
            return RocketStepResult(landed,thrust,gravity,drag)
        }
        val altitude=nextAltitude.coerceAtLeast(0.0)
        val orbitalSpeed=OrbitalMechanics.circularOrbitSpeedMps(earth,altitude/1000.0) ?: 0.0
        val nextPhase=when {
            altitude>=80000.0 && nextHorizontalVelocity>=orbitalSpeed*.90 -> RocketPhase.LOW_ORBIT
            thrust<=0.0 -> RocketPhase.COAST
            else -> RocketPhase.ASCENT
        }
        val next=RocketState(altitude,nextVerticalVelocity,nextRange,nextHorizontalVelocity,nextFuel,nextPhase)
        return RocketStepResult(next,thrust,gravity,drag)
    }
    fun abort(state:RocketState):RocketState =
        if(state.phase==RocketPhase.LANDED)state else state.copy(phase=RocketPhase.ABORTED)
}
