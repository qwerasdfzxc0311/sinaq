package uz.sinnaq.game

import org.junit.Assert.*
import org.junit.Test

class PoliceVehicleMotionTest {
    @Test fun dispatchSelectsNearbyMappedRoad() {
        val far=listOf(RoadPoint(0f,0f),RoadPoint(0f,40f),RoadPoint(0f,80f))
        val near=listOf(RoadPoint(20f,0f),RoadPoint(30f,0f),RoadPoint(40f,0f))
        val result=PoliceVehicleMotion.dispatch(listOf(far,near),0f,0f)
        assertNotNull(result)
        assertSame(near,result!!.path)
        assertEquals(30f,result.x,.001f)
        assertEquals(-1,result.direction)
    }

    @Test fun dispatchRejectsRoadsOutsideServiceRadius() {
        val road=listOf(RoadPoint(100f,0f),RoadPoint(110f,0f),RoadPoint(120f,0f))
        assertNull(PoliceVehicleMotion.dispatch(listOf(road),0f,0f))
    }

    @Test fun cruiserMovesAlongRoadPolylineWithoutTeleporting() {
        val road=listOf(RoadPoint(20f,0f),RoadPoint(30f,0f),RoadPoint(40f,0f))
        val start=PoliceVehicleMotion.dispatch(listOf(road),0f,0f)!!
        val next=PoliceVehicleMotion.advance(start,5f)!!
        assertEquals(25f,next.x,.001f)
        assertEquals(0f,next.z,.001f)
    }

    @Test fun cruiserReversesAtOpenRoadEndpoint() {
        val road=listOf(RoadPoint(20f,0f),RoadPoint(30f,0f),RoadPoint(40f,0f))
        val start=PoliceVehicleState(road,1,0f,1,30f,0f,0f)
        val next=PoliceVehicleMotion.advance(start,15f)!!
        assertEquals(35f,next.x,.001f)
        assertEquals(-1,next.direction)
    }

    @Test fun invalidRoadCoordinatesAreSkipped() {
        val invalid=listOf(RoadPoint(Float.NaN,0f),RoadPoint(25f,0f),RoadPoint(35f,0f))
        val result=PoliceVehicleMotion.dispatch(listOf(invalid),0f,0f)
        assertNotNull(result)
        assertTrue(result!!.x.isFinite())
    }
}
