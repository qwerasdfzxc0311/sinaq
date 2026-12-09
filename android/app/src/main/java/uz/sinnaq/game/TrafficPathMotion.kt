package uz.sinnaq.game

import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min

data class TrafficPathState(
    val segment:Int,
    val progress:Float,
    val direction:Int,
    val x:Float,
    val z:Float,
    val yaw:Float
)

/** Advances ambient cars along an open OSM way and reverses at its endpoints. */
object TrafficPathMotion {
    fun advance(
        path:List<RoadPoint>,
        segment:Int,
        progress:Float,
        direction:Int,
        distance:Float
    ):TrafficPathState? {
        if(path.size<2)return null
        var dir=if(direction<0)-1 else 1
        var index=segment.coerceIn(if(dir>0)0 else 1,if(dir>0)path.lastIndex-1 else path.lastIndex)
        var travelled=progress.coerceAtLeast(0f)
        var remaining=distance.coerceAtLeast(0f)
        if(!path[index].x.isFinite()||!path[index].z.isFinite())return null
        var x=path[index].x
        var z=path[index].z
        var yaw=0f
        var guard=0
        while(remaining>1e-4f && guard++<128) {
            val next=index+dir
            if(next !in path.indices) {
                dir=-dir
                continue
            }
            val a=path[index]
            val b=path[next]
            if(!a.x.isFinite()||!a.z.isFinite()||!b.x.isFinite()||!b.z.isFinite())return null
            val length=hypot(b.x-a.x,b.z-a.z).coerceAtLeast(.001f)
            travelled=travelled.coerceIn(0f,length)
            val available=length-travelled
            val step=min(remaining,available)
            travelled+=step
            remaining-=step
            val t=(travelled/length).coerceIn(0f,1f)
            x=a.x+(b.x-a.x)*t
            z=a.z+(b.z-a.z)*t
            yaw=atan2(b.x-a.x,b.z-a.z)
            if(travelled>=length-1e-4f) {
                index=next
                travelled=0f
                if(index==0 || index==path.lastIndex)dir=-dir
            }
            if(step<=1e-5f && remaining>1e-4f)break
        }
        return TrafficPathState(index,travelled,dir,x,z,yaw)
    }
}
