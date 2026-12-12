package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class PedestrianRouteMotionTest {
    private val path=listOf(RoadPoint(0f,0f),RoadPoint(10f,0f),RoadPoint(10f,10f))

    @Test fun advancesAlongWaypointWithoutOvershoot() {
        val step=PedestrianRouteMotion.advance(path,8f,0f,0f,0,1,2f,1f)
        assertTrue(step.moved)
        assertEquals(9.5f,step.x,.001f)
        assertEquals(0f,step.z,.001f)
        assertEquals(1,step.direction)
    }

    @Test fun reversesAtEndOfPath() {
        val step=PedestrianRouteMotion.advance(path,10f,9f,0f,2,1,1f,.5f)
        assertTrue(step.moved)
        assertEquals(-1,step.direction)
        assertTrue(step.z<9f)
    }

    @Test fun capsCatchUpAfterLongFrame() {
        val step=PedestrianRouteMotion.advance(path,0f,0f,0f,0,1,4f,20f)
        assertTrue(step.moved)
        assertEquals(3f,hypot(step.x,step.z),.001f)
    }

    @Test fun rejectsInvalidTimeSpeedAndCoordinates() {
        val badTime=PedestrianRouteMotion.advance(path,0f,0f,0f,0,1,1f,Float.NaN)
        val badSpeed=PedestrianRouteMotion.advance(path,0f,0f,0f,0,1,Float.POSITIVE_INFINITY,.2f)
        val badPoint=PedestrianRouteMotion.advance(
            listOf(RoadPoint(0f,0f),RoadPoint(Float.NaN,1f)),0f,0f,0f,0,1,1f,.2f
        )
        assertFalse(badTime.moved)
        assertFalse(badSpeed.moved)
        assertFalse(badPoint.moved)
        assertEquals(0f,badTime.x,.001f)
    }

    @Test fun emptyAndSinglePointRoutesDoNotMove() {
        assertFalse(PedestrianRouteMotion.advance(emptyList(),0f,0f,0f,0,1,1f,.2f).moved)
        assertFalse(PedestrianRouteMotion.advance(listOf(RoadPoint(0f,0f)),0f,0f,0f,0,1,1f,.2f).moved)
    }
}
