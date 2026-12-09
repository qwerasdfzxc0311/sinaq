package uz.sinnaq.game

import kotlin.math.hypot

data class PoliceVehicleState(
    val path:List<RoadPoint>,
    val segment:Int,
    val progress:Float,
    val direction:Int,
    val x:Float,
    val z:Float,
    val yaw:Float
)

/** Selects a nearby mapped road and advances a police cruiser along its OSM polyline. */
object PoliceVehicleMotion {
    fun dispatch(paths:List<List<RoadPoint>>,playerX:Float,playerZ:Float):PoliceVehicleState? {
        data class Candidate(val path:List<RoadPoint>,val index:Int,val distance:Float)
        val candidate=paths.asSequence().filter{path->path.size>=3}
            .mapNotNull{path->
                var nearestIndex=-1
                var nearestDistance=Float.POSITIVE_INFINITY
                for(index in path.indices) {
                    val point=path[index]
                    if(!point.x.isFinite()||!point.z.isFinite())continue
                    val distance=hypot(point.x-playerX,point.z-playerZ)
                    if(distance<nearestDistance){nearestDistance=distance;nearestIndex=index}
                }
                if(nearestIndex<0 || nearestDistance !in 18f..85f) null
                else Candidate(path,nearestIndex,nearestDistance)
            }.minByOrNull{it.distance} ?: return null
        val index=candidate.index
        val neighbours=listOf(index-1,index+1).filter{it in candidate.path.indices}
            .filter{candidate.path[it].x.isFinite()&&candidate.path[it].z.isFinite()}
        if(neighbours.isEmpty())return null
        // Start one road vertex beyond the closest point, then drive back toward it.
        val spawnIndex=neighbours.maxByOrNull{neighbour->
            hypot(candidate.path[neighbour].x-playerX,candidate.path[neighbour].z-playerZ)
        } ?: return null
        val direction=if(spawnIndex<index)1 else -1
        val segment=spawnIndex
        val start=candidate.path[segment]
        val end=candidate.path[segment+direction]
        return PoliceVehicleState(
            candidate.path,segment,0f,direction,start.x,start.z,
            kotlin.math.atan2(end.x-start.x,end.z-start.z)
        )
    }

    fun advance(state:PoliceVehicleState,distanceMeters:Float):PoliceVehicleState? {
        val next=TrafficPathMotion.advance(
            state.path,state.segment,state.progress,state.direction,distanceMeters
        ) ?: return null
        return PoliceVehicleState(
            state.path,next.segment,next.progress,next.direction,next.x,next.z,next.yaw
        )
    }
}
