package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadGraphTest {
    @Test fun findsConnectedRoadRoute() {
        val graph=RoadGraph(snapMeters=2f,maxSnapMeters=20f)
        graph.build(listOf(
            listOf(RoadPoint(0f,0f),RoadPoint(10f,0f),RoadPoint(20f,0f)),
            listOf(RoadPoint(10f,0f),RoadPoint(10f,10f))
        ))
        val route=graph.findRoute(RoadPoint(1f,0f),RoadPoint(10f,9f))
        assertNotNull(route)
        assertTrue(route!!.distanceMeters>=18f)
        assertTrue(route.points.size>=3)
    }

    @Test fun doesNotInventDisconnectedRoadConnection() {
        val graph=RoadGraph(snapMeters=2f,maxSnapMeters=20f)
        graph.build(listOf(
            listOf(RoadPoint(0f,0f),RoadPoint(10f,0f)),
            listOf(RoadPoint(100f,100f),RoadPoint(110f,100f))
        ))
        assertNull(graph.findRoute(RoadPoint(1f,0f),RoadPoint(109f,100f)))
    }

    @Test fun handlesLargeConnectedRoadGrid() {
        val paths=ArrayList<List<RoadPoint>>()
        for(i in 0..29) {
            paths.add((0..29).map{RoadPoint(it*10f,i*10f)})
            paths.add((0..29).map{RoadPoint(i*10f,it*10f)})
        }
        val graph=RoadGraph(snapMeters=2f,maxSnapMeters=20f)
        assertTrue(graph.build(paths)>=900)
        val route=graph.findRoute(RoadPoint(1f,1f),RoadPoint(289f,289f))
        assertNotNull(route)
        assertTrue(route!!.distanceMeters in 570f..590f)
    }

    @Test fun snapsAcrossSpatialBucketBoundaries() {
        val graph=RoadGraph(snapMeters=1f,maxSnapMeters=12f)
        graph.build(listOf(listOf(RoadPoint(9.5f,0f),RoadPoint(19.5f,0f))))
        val route=graph.findRoute(RoadPoint(10.1f,0f),RoadPoint(19.1f,0f))
        assertNotNull(route)
        assertEquals(11f,route!!.distanceMeters,.01f)
    }

    @Test fun rejectsNonFiniteCoordinatesAndDistantSnaps() {
        val graph=RoadGraph(snapMeters=2f,maxSnapMeters=10f)
        graph.build(listOf(listOf(RoadPoint(0f,0f),RoadPoint(10f,0f))))
        assertNull(graph.findRoute(RoadPoint(Float.NaN,0f),RoadPoint(10f,0f)))
        assertNull(graph.findRoute(RoadPoint(0f,0f),RoadPoint(1000f,1000f)))
    }

    @Test fun rebuildClearsOldSpatialBuckets() {
        val graph=RoadGraph(snapMeters=2f,maxSnapMeters=20f)
        graph.build(listOf(listOf(RoadPoint(0f,0f),RoadPoint(10f,0f))))
        graph.build(listOf(listOf(RoadPoint(100f,100f),RoadPoint(110f,100f))))
        assertNull(graph.findRoute(RoadPoint(1f,0f),RoadPoint(109f,100f)))
        assertNotNull(graph.findRoute(RoadPoint(101f,100f),RoadPoint(109f,100f)))
    }
}
