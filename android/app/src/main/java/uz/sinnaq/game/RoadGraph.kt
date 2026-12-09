package uz.sinnaq.game

import java.util.PriorityQueue
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt

data class RoadPoint(val x:Float,val z:Float)
data class RoadRoute(val points:List<RoadPoint>,val distanceMeters:Float)

/**
 * Offline road graph for GPS/mission routing.
 *
 * Nodes are spatially bucketed so snapping a player or mission target does not
 * scan every vertex in the complete regional road network.
 */
class RoadGraph(private val snapMeters:Float=9f,private val maxSnapMeters:Float=180f) {
    private data class Node(val key:String,val x:Float,val z:Float)
    private data class Edge(val to:String,val cost:Float)
    private data class QueueEntry(val key:String,val score:Float)

    private val nodes=HashMap<String,Node>()
    private val edges=HashMap<String,MutableList<Edge>>()
    private val searchRadius=maxSnapMeters.coerceAtLeast(1f)
    private val buckets=HashMap<Long,MutableList<Node>>()

    @Synchronized fun build(paths:List<List<RoadPoint>>):Int {
        nodes.clear(); edges.clear(); buckets.clear()
        for(path in paths) for(i in 1 until path.size) {
            val a=path[i-1]; val b=path[i]
            if(!a.x.isFinite()||!a.z.isFinite()||!b.x.isFinite()||!b.z.isFinite())continue
            val length=hypot(b.x-a.x,b.z-a.z)
            if(length<.5f||length>1200f) continue
            val na=addNode(a); val nb=addNode(b)
            if(na.key==nb.key) continue
            edges.getValue(na.key).add(Edge(nb.key,length))
            edges.getValue(nb.key).add(Edge(na.key,length))
        }
        return nodes.size
    }

    private fun key(p:RoadPoint) = "${(p.x/snapMeters.coerceAtLeast(.5f)).roundToInt()}:${(p.z/snapMeters.coerceAtLeast(.5f)).roundToInt()}"
    private fun bucketCoordinate(value:Float)=floor(value/searchRadius).toInt()
    private fun bucketKey(x:Int,z:Int)=(x.toLong() shl 32) xor (z.toLong() and 0xffffffffL)

    private fun addNode(p:RoadPoint):Node {
        val k=key(p)
        return nodes.getOrPut(k) {
            Node(k,p.x,p.z).also {
                edges[k]= mutableListOf()
                val bucket=bucketKey(bucketCoordinate(p.x),bucketCoordinate(p.z))
                buckets.getOrPut(bucket){mutableListOf()}.add(it)
            }
        }
    }

    private fun nearest(p:RoadPoint):Pair<Node,Float>? {
        if(!p.x.isFinite()||!p.z.isFinite())return null
        val bx=bucketCoordinate(p.x); val bz=bucketCoordinate(p.z)
        val radius=ceil(maxSnapMeters.coerceAtLeast(0f)/searchRadius).toInt()+1
        var best:Node?=null
        var bestDistance=Float.POSITIVE_INFINITY
        for(dx in -radius..radius) for(dz in -radius..radius) {
            val candidates=buckets[bucketKey(bx+dx,bz+dz)].orEmpty()
            for(node in candidates) {
                val distance=hypot(node.x-p.x,node.z-p.z)
                if(distance<bestDistance || (distance==bestDistance && node.key<(best?.key?: "\uFFFF"))) {
                    bestDistance=distance
                    best=node
                }
            }
        }
        val node=best?:return null
        return if(bestDistance<=maxSnapMeters.coerceAtLeast(0f)) node to bestDistance else null
    }

    @Synchronized fun findRoute(start:RoadPoint,end:RoadPoint):RoadRoute? {
        if(nodes.isEmpty())return null
        val from=nearest(start)?:return null
        val to=nearest(end)?:return null
        val open=PriorityQueue<QueueEntry>(compareBy{it.score})
        val distance=HashMap<String,Float>()
        val previous=HashMap<String,String>()
        val closed=HashSet<String>()
        fun heuristic(key:String):Float {
            val n=nodes.getValue(key)
            return hypot(n.x-to.first.x,n.z-to.first.z)
        }
        distance[from.first.key]=0f
        open.add(QueueEntry(from.first.key,heuristic(from.first.key)))
        while(open.isNotEmpty()) {
            val current=open.poll() ?: break
            if(!closed.add(current.key))continue
            if(current.key==to.first.key)break
            val base=distance[current.key]?:continue
            for(edge in edges[current.key].orEmpty()) {
                if(edge.to in closed)continue
                val candidate=base+edge.cost
                if(candidate >= (distance[edge.to]?:Float.POSITIVE_INFINITY))continue
                distance[edge.to]=candidate
                previous[edge.to]=current.key
                open.add(QueueEntry(edge.to,candidate+heuristic(edge.to)))
            }
        }
        val total=distance[to.first.key]?:return null
        val reversed=ArrayList<RoadPoint>()
        var cursor:String?=to.first.key
        while(cursor!=null) {
            val node=nodes[cursor]?:return null
            reversed.add(RoadPoint(node.x,node.z))
            if(cursor==from.first.key)break
            cursor=previous[cursor]
        }
        if(reversed.lastOrNull()?.let{it.x==from.first.x&&it.z==from.first.z}!=true)return null
        reversed.reverse()
        return RoadRoute(reversed,total+from.second+to.second)
    }
}
