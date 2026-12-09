package uz.sinnaq.game

import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

data class PoliceOfficerPose(val x:Float,val z:Float,val heading:Float)

object PolicePursuitMotion {
    fun approach(
        x:Float,z:Float,heading:Float,targetX:Float,targetZ:Float,
        deltaSeconds:Float,speed:Float,blocked:(Float,Float)->Boolean
    ):PoliceOfficerPose {
        if (!x.isFinite() || !z.isFinite() || !targetX.isFinite() || !targetZ.isFinite()) {
            return PoliceOfficerPose(
                x.takeIf { it.isFinite() } ?: 0f,
                z.takeIf { it.isFinite() } ?: 0f,
                heading.takeIf { it.isFinite() } ?: 0f
            )
        }
        val dx=targetX-x; val dz=targetZ-z
        val distance=hypot(dx,dz)
        if (!distance.isFinite()) return PoliceOfficerPose(x,z,heading.takeIf { it.isFinite() } ?: 0f)
        val facing=if(distance>.001f) atan2(dx,-dz) else heading.takeIf { it.isFinite() } ?: 0f
        if(distance<=1.6f) return PoliceOfficerPose(x,z,facing)
        val dt=deltaSeconds.takeIf{it.isFinite()}?.coerceIn(0f,1f)?:0f
        val step=min(distance-1.6f,(speed.takeIf{it.isFinite()}?:0f).coerceIn(0f,12f)*dt)
        if(step<=0f)return PoliceOfficerPose(x,z,facing)
        val ux=dx/distance; val uz=dz/distance
        val candidates=listOf(
            ux to uz,
            (ux*cos(.65f)-uz*sin(.65f)) to (ux*sin(.65f)+uz*cos(.65f)),
            (ux*cos(-.65f)-uz*sin(-.65f)) to (ux*sin(-.65f)+uz*cos(-.65f)),
            (ux*cos(1.2f)-uz*sin(1.2f)) to (ux*sin(1.2f)+uz*cos(1.2f)),
            (ux*cos(-1.2f)-uz*sin(-1.2f)) to (ux*sin(-1.2f)+uz*cos(-1.2f))
        )
        val next=candidates.asSequence().map{(vx,vz)->(x+vx*step) to (z+vz*step)}
            .filter{!blocked(it.first,it.second)}
            .minByOrNull{hypot(targetX-it.first,targetZ-it.second)}
            ?: return PoliceOfficerPose(x,z,facing)
        return PoliceOfficerPose(next.first,next.second,atan2(targetX-next.first,-(targetZ-next.second)))
    }

    fun hasLineOfSight(fromX:Float,fromZ:Float,toX:Float,toZ:Float,blocked:(Float,Float)->Boolean):Boolean {
        if (!fromX.isFinite() || !fromZ.isFinite() || !toX.isFinite() || !toZ.isFinite()) return false
        val dx=toX-fromX; val dz=toZ-fromZ
        val distance=hypot(dx,dz)
        // Police visibility is a local gameplay query. Reject remote/overflowing inputs
        // instead of allowing an unbounded per-frame collision-sampling loop.
        if(!distance.isFinite() || distance>250f)return false
        val samples=ceil(distance/2.5f).toInt().coerceAtLeast(1)
        for(i in 1 until samples) {
            val t=i.toFloat()/samples
            if(blocked(fromX+dx*t,fromZ+dz*t))return false
        }
        return true
    }

    fun dispatchPoint(playerX:Float,playerZ:Float,roadPoints:List<RoadPoint>,blocked:(Float,Float)->Boolean):RoadPoint? {
        if (!playerX.isFinite() || !playerZ.isFinite()) return null
        val roadSpawn=roadPoints.asSequence().filter{point->
            if (!point.x.isFinite() || !point.z.isFinite()) return@filter false
            val distance=hypot(point.x-playerX,point.z-playerZ)
            distance in 18f..60f && !blocked(point.x,point.z)
        }.minByOrNull{kotlin.math.abs(hypot(it.x-playerX,it.z-playerZ)-28f)}
        if(roadSpawn!=null)return roadSpawn
        for(radius in listOf(24f,32f,40f)) {
            for(index in 0 until 16) {
                val angle=index*(Math.PI.toFloat()/8f)
                val x=playerX+cos(angle)*radius
                val z=playerZ+sin(angle)*radius
                if(!blocked(x,z))return RoadPoint(x,z)
            }
        }
        return null
    }
}
