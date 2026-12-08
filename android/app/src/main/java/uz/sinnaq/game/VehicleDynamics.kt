package uz.sinnaq.game

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.tan

data class VehicleState(val x:Float,val z:Float,val yaw:Float,val speed:Float=0f)
data class VehicleStep(val state:VehicleState,val braking:Boolean)

object VehicleDynamics {
    fun step(state:VehicleState,throttle:Float,steering:Float,brake:Boolean,deltaSeconds:Float):VehicleStep {
        val dt=deltaSeconds.coerceIn(0f,.05f)
        var speed=state.speed.coerceIn(-8f,42f)
        val pedal=throttle.coerceIn(-1f,1f)
        val steer=steering.coerceIn(-1f,1f)
        if(brake) {
            speed=approachZero(speed,14f*dt)
        } else if(pedal>0f) {
            speed+=pedal*7.5f*dt
        } else if(pedal<0f) {
            if(speed>1.2f) speed=approachZero(speed,10f*dt)
            else speed+=pedal*3.5f*dt
        } else {
            speed=approachZero(speed,1.1f*dt)
        }
        speed=speed.coerceIn(-8f,42f)
        val speedFactor=(abs(speed)/5f).coerceIn(0f,1f)
        val steeringAngle=steer*.52f
        val yawRate=(speed/2.65f)*tan(steeringAngle)
        val yaw=state.yaw+yawRate*dt
        val next=VehicleState(
            x=state.x+sin(yaw)*speed*dt,
            z=state.z-cos(yaw)*speed*dt,
            yaw=yaw,
            speed=speed
        )
        return VehicleStep(next,brake || (pedal<0f && state.speed>1.2f))
    }
    private fun approachZero(value:Float,amount:Float):Float =
        when { value>0f -> max(0f,value-amount); value<0f -> min(0f,value+amount); else -> 0f }
}
