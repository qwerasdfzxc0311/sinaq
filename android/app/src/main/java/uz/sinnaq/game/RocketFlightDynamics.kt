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
        val requestedThrust=if(fuel>0.0 && dt>0.0)safeThrottle*vehicle.thrustNewtons else 0.0
        val massFlow=if(requestedThrust>0.0)requestedThrust/(vehicle.specificImpulseSeconds*G0) else 0.0
        val burnDuration=if(massFlow>0.0)minOf(dt,fuel/massFlow) else 0.0
        val burned=(massFlow*burnDuration).coerceIn(0.0,fuel)
        val remainingFuel=(fuel-burned).coerceAtLeast(0.0)
        var current=state.copy(fuelKg=fuel)
        var elapsedThrust=0.0
        var lastGravity=0.0
        var lastDrag=0.0

        fun integrate(segmentSeconds:Double,segmentThrust:Double,segmentMass:Double):Boolean {
            if(segmentSeconds<=0.0) return true
            val altitudeKm=current.altitudeMeters.coerceAtLeast(0.0)/1000.0
            val gravity=OrbitalMechanics.gravityAtAltitude(earth,altitudeKm) ?: return false
            val speed=kotlin.math.hypot(current.verticalVelocityMps,current.horizontalVelocityMps)
            val drag=OrbitalMechanics.dragAccelerationMps2(
                earth,altitudeKm,speed,vehicle.dragCoefficient,vehicle.referenceAreaM2,segmentMass
            ) ?: return false
            val verticalDrag=if(speed>0.0)drag*current.verticalVelocityMps/speed else 0.0
            val horizontalDrag=if(speed>0.0)drag*current.horizontalVelocityMps/speed else 0.0
            val verticalAcceleration=segmentThrust*cos(pitch)/segmentMass-gravity-verticalDrag
            val horizontalAcceleration=segmentThrust*sin(pitch)/segmentMass-horizontalDrag
            val nextVertical=current.verticalVelocityMps+verticalAcceleration*segmentSeconds
            val nextHorizontal=current.horizontalVelocityMps+horizontalAcceleration*segmentSeconds
            val nextAltitude=current.altitudeMeters+(current.verticalVelocityMps+nextVertical)*.5*segmentSeconds
            val nextRange=current.downrangeMeters+(current.horizontalVelocityMps+nextHorizontal)*.5*segmentSeconds
            lastGravity=gravity
            lastDrag=drag
            current=if(current.phase==RocketPhase.PAD && current.altitudeMeters<=0.0 && nextAltitude<=0.0 && nextVertical<=0.0) {
                current.copy(
                    altitudeMeters=0.0,verticalVelocityMps=0.0,downrangeMeters=current.downrangeMeters,
                    horizontalVelocityMps=0.0,phase=RocketPhase.PAD
                )
            } else if(nextAltitude<=0.0 && nextVertical<0.0) {
                current.copy(
                    altitudeMeters=0.0,verticalVelocityMps=0.0,downrangeMeters=nextRange,
                    horizontalVelocityMps=0.0,phase=RocketPhase.LANDED
                )
            } else {
                current.copy(
                    altitudeMeters=nextAltitude.coerceAtLeast(0.0),
                    verticalVelocityMps=nextVertical,
                    downrangeMeters=nextRange,
                    horizontalVelocityMps=nextHorizontal
                )
            }
            return true
        }

        if(burnDuration>0.0) {
            val averageMass=vehicle.dryMassKg+vehicle.payloadMassKg+(fuel+remainingFuel)*.5
            if(!integrate(burnDuration,requestedThrust,averageMass)) return null
            elapsedThrust=requestedThrust*burnDuration
            current=current.copy(fuelKg=remainingFuel)
        }
        val coastDuration=(dt-burnDuration).coerceAtLeast(0.0)
        if(coastDuration>0.0 && current.phase!=RocketPhase.LANDED) {
            val dryMass=vehicle.dryMassKg+vehicle.payloadMassKg+remainingFuel
            if(!integrate(coastDuration,0.0,dryMass)) return null
        }
        if(dt==0.0) return RocketStepResult(current,0.0,0.0,0.0)

        val orbitalSpeed=OrbitalMechanics.circularOrbitSpeedMps(earth,current.altitudeMeters/1000.0) ?: 0.0
        val averageThrust=elapsedThrust/dt
        val nextPhase=when {
            current.phase==RocketPhase.LANDED -> RocketPhase.LANDED
            current.phase==RocketPhase.PAD && current.altitudeMeters<=0.0 -> RocketPhase.PAD
            current.altitudeMeters>=80000.0 && current.horizontalVelocityMps>=orbitalSpeed*.90 -> RocketPhase.LOW_ORBIT
            averageThrust<=0.0 -> RocketPhase.COAST
            else -> RocketPhase.ASCENT
        }
        current=current.copy(phase=nextPhase,fuelKg=remainingFuel)
        return RocketStepResult(current,averageThrust,lastGravity,lastDrag)
    }
    fun abort(state:RocketState):RocketState =
        if(state.phase==RocketPhase.LANDED)state else state.copy(phase=RocketPhase.ABORTED)
}
