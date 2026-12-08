package uz.sinnaq.game

import kotlin.math.cos
import kotlin.math.sin

data class VehicleExitPoint(val x:Float,val z:Float)

object VehicleExitPlanner {
    fun find(
        x:Float,
        z:Float,
        yaw:Float,
        isBlocked:(Float,Float,Float)->Boolean
    ):VehicleExitPoint? {
        if(!x.isFinite() || !z.isFinite() || !yaw.isFinite()) return null
        val forwardX=sin(yaw)
        val forwardZ=-cos(yaw)
        val rightX=cos(yaw)
        val rightZ=sin(yaw)
        val offsets=listOf(
            rightX*1.9f to rightZ*1.9f,
            -rightX*1.9f to -rightZ*1.9f,
            forwardX*2.8f to forwardZ*2.8f,
            -forwardX*2.8f to -forwardZ*2.8f,
            (rightX+forwardX)*1.8f to (rightZ+forwardZ)*1.8f,
            (-rightX+forwardX)*1.8f to (-rightZ+forwardZ)*1.8f,
            (rightX-forwardX)*1.8f to (rightZ-forwardZ)*1.8f,
            (-rightX-forwardX)*1.8f to (-rightZ-forwardZ)*1.8f
        )
        return offsets.asSequence()
            .map { VehicleExitPoint(x+it.first,z+it.second) }
            .firstOrNull { candidate ->
                candidate.x.isFinite() && candidate.z.isFinite() &&
                    !isBlocked(candidate.x,candidate.z,.68f)
            }
    }
}
