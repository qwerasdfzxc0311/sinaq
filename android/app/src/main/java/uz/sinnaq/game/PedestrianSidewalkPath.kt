package uz.sinnaq.game

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot

data class PedestrianSidewalkRoute(val points:List<RoadPoint>,val startIndex:Int)

/**
 * Builds short local guides from OSM road centerlines. These are approximate
 * offsets, not verified mapped sidewalks. The spatial index is built once per
 * loaded world batch so spawning many pedestrians does not rescan every road.
 */
object PedestrianSidewalkPath {
    private data class Segment(val path:List<RoadPoint>,val index:Int,val a:RoadPoint,val b:RoadPoint)
    private const val CELL_METERS=64f

    class Index(roads:List<List<RoadPoint>>) {
        private val buckets=HashMap<Long,MutableList<Segment>>()
        private val all=ArrayList<Segment>()

        init {
            for(path in roads) {
                if(path.size<2)continue
                for(i in 0 until path.lastIndex) {
                    val a=path[i]; val b=path[i+1]
                    if(!valid(a)||!valid(b))continue
                    val dx=b.x-a.x; val dz=b.z-a.z
                    val lengthSquared=dx*dx+dz*dz
                    if(!lengthSquared.isFinite()||lengthSquared<.25f||lengthSquared>62_500f)continue
                    val segment=Segment(path,i,a,b)
                    all.add(segment)
                    val minX=floor(minOf(a.x,b.x)/CELL_METERS).toInt()
                    val maxX=floor(maxOf(a.x,b.x)/CELL_METERS).toInt()
                    val minZ=floor(minOf(a.z,b.z)/CELL_METERS).toInt()
                    val maxZ=floor(maxOf(a.z,b.z)/CELL_METERS).toInt()
                    for(x in minX..maxX)for(z in minZ..maxZ) {
                        buckets.getOrPut(key(x,z)){ArrayList()}.add(segment)
                    }
                }
            }
        }

        fun build(
            origin:RoadPoint,
            side:Float=1f,
            sidewalkOffsetMeters:Float=2.4f,
            maxSnapMeters:Float=32f
        ):PedestrianSidewalkRoute? {
            if(!valid(origin)||!side.isFinite()||!sidewalkOffsetMeters.isFinite()||
                sidewalkOffsetMeters<=0f||sidewalkOffsetMeters>8f||
                !maxSnapMeters.isFinite()||maxSnapMeters<=0f||all.isEmpty())return null
            val bx=floor(origin.x/CELL_METERS).toInt()
            val bz=floor(origin.z/CELL_METERS).toInt()
            val radius=ceil(maxSnapMeters/CELL_METERS).toInt()+1
            var best:Segment?=null
            var bestProjection:RoadPoint?=null
            var bestDistance=Float.POSITIVE_INFINITY
            val seen=HashSet<Segment>()
            for(x in bx-radius..bx+radius)for(z in bz-radius..bz+radius) {
                for(segment in buckets[key(x,z)].orEmpty()) {
                    if(!seen.add(segment))continue
                    val dx=segment.b.x-segment.a.x
                    val dz=segment.b.z-segment.a.z
                    val lengthSquared=dx*dx+dz*dz
                    val t=(((origin.x-segment.a.x)*dx+(origin.z-segment.a.z)*dz)/lengthSquared).coerceIn(0f,1f)
                    val projection=RoadPoint(segment.a.x+dx*t,segment.a.z+dz*t)
                    val distance=hypot(origin.x-projection.x,origin.z-projection.z)
                    if(distance<bestDistance) {
                        best=segment; bestProjection=projection; bestDistance=distance
                    }
                }
            }
            val selected=best?:return null
            val projection=bestProjection?:return null
            if(bestDistance>maxSnapMeters)return null
            val path=selected.path
            val first=(selected.index-2).coerceAtLeast(0)
            val last=(selected.index+3).coerceAtMost(path.lastIndex)
            val source=ArrayList<RoadPoint>()
            for(i in first..last)source.add(path[i])
            if(source.size<2)return null
            val offset=ArrayList<RoadPoint>(source.size)
            for(i in source.indices) {
                val current=source[i]
                val incoming=if(i>0) {
                    val p=source[i-1]
                    val dx=current.x-p.x; val dz=current.z-p.z
                    val length=hypot(dx,dz)
                    if(!length.isFinite()||length<.001f)return null
                    RoadPoint(dx/length,dz/length)
                } else null
                val outgoing=if(i<source.lastIndex) {
                    val n=source[i+1]
                    val dx=n.x-current.x; val dz=n.z-current.z
                    val length=hypot(dx,dz)
                    if(!length.isFinite()||length<.001f)return null
                    RoadPoint(dx/length,dz/length)
                } else null
                val before=incoming?:outgoing?:return null
                val after=outgoing?:incoming?:return null
                var n1x=-before.z; var n1z=before.x
                var n2x=-after.z; var n2z=after.x
                if(side<0f) {
                    n1x=-n1x; n1z=-n1z
                    n2x=-n2x; n2z=-n2z
                }
                var mx=n1x+n2x
                var mz=n1z+n2z
                var miterLength=hypot(mx,mz)
                if(!miterLength.isFinite()||miterLength<.001f) {
                    mx=n2x; mz=n2z; miterLength=1f
                }
                mx/=miterLength; mz/=miterLength
                // True angle-aware miter: compensate against the outgoing normal,
                // while capping acute/reversing bends to avoid large lateral spikes.
                val denominator=(mx*n2x+mz*n2z).coerceAtLeast(.55f)
                val miter=(sidewalkOffsetMeters/denominator)
                    .coerceIn(sidewalkOffsetMeters,sidewalkOffsetMeters*1.8f)
                offset.add(RoadPoint(current.x+mx*miter,current.z+mz*miter))
            }
            val projectionSegmentT=(((projection.x-selected.a.x)*(selected.b.x-selected.a.x)+
                (projection.z-selected.a.z)*(selected.b.z-selected.a.z))/
                ((selected.b.x-selected.a.x)*(selected.b.x-selected.a.x)+(selected.b.z-selected.a.z)*(selected.b.z-selected.a.z))).coerceIn(0f,1f)
            val segmentOffset=offset.getOrNull(selected.index-first)?:return null
            val nextOffset=offset.getOrNull(selected.index-first+1)?:return null
            val projectedOffset=RoadPoint(
                segmentOffset.x+(nextOffset.x-segmentOffset.x)*projectionSegmentT,
                segmentOffset.z+(nextOffset.z-segmentOffset.z)*projectionSegmentT
            )
            val route=ArrayList<RoadPoint>()
            for(i in 0..(selected.index-first))route.add(offset[i])
            route.add(projectedOffset)
            for(i in (selected.index-first+1) until offset.size)route.add(offset[i])
            val cleaned=route.fold(ArrayList<RoadPoint>()){acc,p->
                if(acc.isEmpty()||hypot(p.x-acc.last().x,p.z-acc.last().z)>.25f)acc.add(p)
                acc
            }
            val start=cleaned.indexOfFirst{hypot(it.x-projectedOffset.x,it.z-projectedOffset.z)<.01f}
            if(cleaned.size<2||start<0)return null
            return PedestrianSidewalkRoute(cleaned,start)
        }

        private fun key(x:Int,z:Int)=(x.toLong() shl 32) xor (z.toLong() and 0xffffffffL)
    }

    fun build(
        roads:List<List<RoadPoint>>,
        origin:RoadPoint,
        side:Float=1f,
        sidewalkOffsetMeters:Float=2.4f,
        maxSnapMeters:Float=32f
    ):PedestrianSidewalkRoute? =
        Index(roads).build(origin,side,sidewalkOffsetMeters,maxSnapMeters)

    private fun valid(point:RoadPoint)=point.x.isFinite()&&point.z.isFinite()
}
