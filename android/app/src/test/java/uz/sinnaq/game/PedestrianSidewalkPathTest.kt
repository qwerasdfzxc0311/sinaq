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
