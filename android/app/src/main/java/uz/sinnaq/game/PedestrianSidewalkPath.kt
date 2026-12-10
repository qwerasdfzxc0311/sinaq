package uz.sinnaq.game

import kotlin.math.hypot

data class PedestrianSidewalkRoute(val points:List<RoadPoint>,val startIndex:Int)

/**
 * Builds a short, local sidewalk guide parallel to the nearest valid OSM road
 * segment. This is a local movement hint, not a claim that OSM contains mapped
 * sidewalks; the offset is a conservative approximation.
 */
object PedestrianSidewalkPath {
    fun build(
        roads:List<List<RoadPoint>>,
        origin:RoadPoint,
        side:Float=1f,
        sidewalkOffsetMeters:Float=2.4f,
        maxSnapMeters:Float=32f
    ):PedestrianSidewalkRoute? {
        if(!origin.x.isFinite()||!origin.z.isFinite()||
            !side.isFinite()||!sidewalkOffsetMeters.isFinite()||sidewalkOffsetMeters<=0f||sidewalkOffsetMeters>8f||
            !maxSnapMeters.isFinite()||maxSnapMeters<=0f
        ) return null
        var bestDistance=Float.POSITIVE_INFINITY
        var bestPath:List<RoadPoint>?=null
        var bestIndex=-1
        var bestProjection:RoadPoint?=null
        var bestNormalX=0f
        var bestNormalZ=0f
        for(path in roads) {
            if(path.size<2) continue
            for(i in 0 until path.lastIndex) {
                val a=path[i]; val b=path[i+1]
                if(!a.x.isFinite()||!a.z.isFinite()||!b.x.isFinite()||!b.z.isFinite()) continue
                val dx=b.x-a.x; val dz=b.z-a.z
                val lengthSquared=dx*dx+dz*dz
                if(!lengthSquared.isFinite()||lengthSquared<.25f||lengthSquared>1_440_000f) continue
                val t=(((origin.x-a.x)*dx+(origin.z-a.z)*dz)/lengthSquared).coerceIn(0f,1f)
                val projection=RoadPoint(a.x+dx*t,a.z+dz*t)
                val distance=hypot(origin.x-projection.x,origin.z-projection.z)
                if(distance<bestDistance) {
                    val length=kotlin.math.sqrt(lengthSquared)
                    bestDistance=distance
                    bestPath=path
                    bestIndex=i
                    bestProjection=projection
                    bestNormalX=(-dz/length)*if(side<0f)-1f else 1f
                    bestNormalZ=(dx/length)*if(side<0f)-1f else 1f
                }
            }
        }
        val path=bestPath?:return null
        val projection=bestProjection?:return null
        if(bestDistance>maxSnapMeters)return null
        val first=(bestIndex-2).coerceAtLeast(0)
        val last=(bestIndex+3).coerceAtMost(path.lastIndex)
        val result=ArrayList<RoadPoint>()
        for(i in first..bestIndex) {
            val p=path[i]
            result.add(RoadPoint(p.x+bestNormalX*sidewalkOffsetMeters,p.z+bestNormalZ*sidewalkOffsetMeters))
        }
        result.add(RoadPoint(projection.x+bestNormalX*sidewalkOffsetMeters,projection.z+bestNormalZ*sidewalkOffsetMeters))
        for(i in (bestIndex+1)..last) {
            val p=path[i]
            result.add(RoadPoint(p.x+bestNormalX*sidewalkOffsetMeters,p.z+bestNormalZ*sidewalkOffsetMeters))
        }
        val cleaned=result.fold(ArrayList<RoadPoint>()) { acc,p ->
            if(acc.isEmpty()||hypot(p.x-acc.last().x,p.z-acc.last().z)>.25f) acc.add(p)
            acc
        }
        val correctedStart=cleaned.indexOfFirst { hypot(it.x-(projection.x+bestNormalX*sidewalkOffsetMeters),it.z-(projection.z+bestNormalZ*sidewalkOffsetMeters))<.01f }
        if(cleaned.size<2||correctedStart<0)return null
        return PedestrianSidewalkRoute(cleaned,correctedStart)
    }
}
