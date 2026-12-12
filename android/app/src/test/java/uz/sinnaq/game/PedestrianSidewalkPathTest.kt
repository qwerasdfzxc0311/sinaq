package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PedestrianSidewalkPathTest {
    private val road=listOf(RoadPoint(0f,0f),RoadPoint(100f,0f),RoadPoint(200f,0f))

    @Test fun createsParallelSidewalkOffsetNearOrigin() {
        val route=PedestrianSidewalkPath.build(listOf(road),RoadPoint(60f,5f),1f)
        assertNotNull(route)
        val value=route!!
        assertEquals(2.4f,value.points[value.startIndex].z,.001f)
        assertEquals(60f,value.points[value.startIndex].x,.001f)
        assertTrue(value.points.size>=2)
    }

    @Test fun oppositeSideUsesOppositeOffset() {
        val route=PedestrianSidewalkPath.build(listOf(road),RoadPoint(60f,-5f),-1f)
        assertNotNull(route)
        assertEquals(-2.4f,route!!.points[route.startIndex].z,.001f)
    }

    @Test fun rejectsRoadsOutsideSnapRadius() {
        assertNull(PedestrianSidewalkPath.build(listOf(road),RoadPoint(60f,80f),1f))
    }

    @Test fun rejectsInvalidOriginAndOffset() {
        assertNull(PedestrianSidewalkPath.build(listOf(road),RoadPoint(Float.NaN,0f)))
        assertNull(PedestrianSidewalkPath.build(listOf(road),RoadPoint(60f,5f),1f,Float.NaN))
        assertNull(PedestrianSidewalkPath.build(listOf(road),RoadPoint(60f,5f),Float.NaN))
    }

    @Test fun spatialIndexCanServeManyNearbyPedestrians() {
        val index=PedestrianSidewalkPath.Index(listOf(road))
        val first=index.build(RoadPoint(40f,4f),1f)
        val second=index.build(RoadPoint(80f,4f),-1f)
        assertNotNull(first)
        assertNotNull(second)
        assertEquals(2.4f,first!!.points[first.startIndex].z,.001f)
        assertEquals(-2.4f,second!!.points[second.startIndex].z,.001f)
    }

    @Test fun bentRoadProducesFiniteContinuousWaypoints() {
        val bend=listOf(RoadPoint(0f,0f),RoadPoint(20f,0f),RoadPoint(20f,20f))
        val route=PedestrianSidewalkPath.Index(listOf(bend)).build(RoadPoint(20f,8f))
        assertNotNull(route)
        val points=route!!.points
        assertTrue(points.size>=3)
        for(point in points) {
            assertTrue(point.x.isFinite())
            assertTrue(point.z.isFinite())
        }
        for(i in 1 until points.size) {
            val dx=points[i].x-points[i-1].x
            val dz=points[i].z-points[i-1].z
            assertTrue(kotlin.math.hypot(dx,dz)<40f)
        }
    }

    @Test fun bendUsesAngleAwareMiterOnBothSides() {
        val bend=listOf(RoadPoint(0f,0f),RoadPoint(20f,0f),RoadPoint(20f,20f))
        val left=PedestrianSidewalkPath.Index(listOf(bend)).build(RoadPoint(20f,8f),1f)
        val right=PedestrianSidewalkPath.Index(listOf(bend)).build(RoadPoint(20f,8f),-1f)
        assertNotNull(left)
        assertNotNull(right)
        val leftCorner=left!!.points.minByOrNull {
            kotlin.math.hypot(it.x-17.6f,it.z-2.4f)
        }!!
        val rightCorner=right!!.points.minByOrNull {
            kotlin.math.hypot(it.x-22.4f,it.z+2.4f)
        }!!
        assertEquals(17.6f,leftCorner.x,.03f)
        assertEquals(2.4f,leftCorner.z,.03f)
        assertEquals(22.4f,rightCorner.x,.03f)
        assertEquals(-2.4f,rightCorner.z,.03f)
    }

    @Test fun ignoresOverlongSegmentsInsteadOfCreatingHugeWalks() {
        val longRoad=listOf(RoadPoint(0f,0f),RoadPoint(500f,0f))
        assertNull(PedestrianSidewalkPath.build(listOf(longRoad),RoadPoint(250f,2f)))
    }

    @Test fun ignoresInvalidAndDegenerateRoadSegments() {
        val invalid=listOf(
            listOf(RoadPoint(Float.NaN,0f),RoadPoint(10f,0f)),
            listOf(RoadPoint(0f,0f),RoadPoint(0f,0f))
        )
        assertNull(PedestrianSidewalkPath.build(invalid,RoadPoint(1f,1f)))
    }
}
