package uz.sinnaq.game

import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min

/**
 * Deterministic, bounded waypoint motion for ambient pedestrians.
 * Collision checks remain the renderer's responsibility.
 */
object PedestrianRouteMotion {
    data class Step(
        val x:Float,
        val z:Float,
        val heading:Float,
        val waypoint:Int,
        val direction:Int,
        val moved:Boolean
    )

    fun advance(
        path:List<RoadPoint>,
        x:Float,
        z:Float,
        heading:Float,
        waypoint:Int,
        direction:Int,
        speed:Float,
        deltaSeconds:Float
    ):Step {
        val safeDirection=if(direction<0)-1 else 1
        val safeWaypoint=if(path.isEmpty())0 else waypoint.coerceIn(0,path.lastIndex)
        val unchanged=Step(x,z,heading,safeWaypoint,safeDirection,false)
        if(path.size<2||!x.isFinite()||!z.isFinite()||!heading.isFinite()||
            !speed.isFinite()||speed<=0f||!deltaSeconds.isFinite()||deltaSeconds<=0f) return unchanged
        if(path.any{!it.x.isFinite()||!it.z.isFinite()}) return unchanged

        var nextDirection=safeDirection
        var nextWaypoint=safeWaypoint+nextDirection
        if(nextWaypoint !in path.indices) {
            nextDirection=-nextDirection
            nextWaypoint=safeWaypoint+nextDirection
        }
        if(nextWaypoint !in path.indices) return unchanged

        val target=path[nextWaypoint]
        val dx=target.x-x
        val dz=target.z-z
        val distance=hypot(dx,dz)
        if(!distance.isFinite()||distance<.001f) {
            return Step(x,z,heading,nextWaypoint,nextDirection,false)
        }
        if(distance<=.8f) {
            return Step(x,z,heading,nextWaypoint,nextDirection,false)
        }
        val dt=deltaSeconds.coerceAtMost(.75f)
        val step=min(distance,speed*dt)
        if(!step.isFinite()||step<=0f) return unchanged
        val nx=x+dx/distance*step
        val nz=z+dz/distance*step
        val newHeading=atan2(dx,-dz)
        if(!nx.isFinite()||!nz.isFinite()||!newHeading.isFinite()) return unchanged
        return Step(nx,nz,newHeading,safeWaypoint,nextDirection,true)
    }
}
