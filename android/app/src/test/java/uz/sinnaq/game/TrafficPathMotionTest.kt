package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TrafficPathMotionTest {
    private val path=listOf(RoadPoint(0f,0f),RoadPoint(10f,0f),RoadPoint(20f,0f))

    @Test fun reversesAtOpenEndWithoutTeleportingToFirstVertex() {
        val next=TrafficPathMotion.advance(path,1,9f,1,3f)
        assertNotNull(next)
        assertEquals(1,next!!.segment)
        assertEquals(-1,next.direction)
        assertEquals(2f,next.progress,.001f)
        assertEquals(18f,next.x,.001f)
        assertEquals(0f,next.z,.001f)
    }

    @Test fun reversesAtStartAndContinuesAlongSameWay() {
        val next=TrafficPathMotion.advance(path,1,9f,-1,3f)
        assertNotNull(next)
        assertEquals(0,next!!.segment)
        assertEquals(1,next.direction)
        assertEquals(2f,next.progress,.001f)
        assertEquals(2f,next.x,.001f)
    }

    @Test fun advancesAcrossSeveralSegmentsWithBoundedDistance() {
        val next=TrafficPathMotion.advance(path,0,0f,1,15f)
        assertNotNull(next)
        assertEquals(1,next!!.segment)
        assertEquals(5f,next.progress,.001f)
        assertEquals(15f,next.x,.001f)
    }

    @Test fun rejectsInvalidOrTooShortPaths() {
        assertNull(TrafficPathMotion.advance(emptyList(),0,0f,1,1f))
        assertNull(TrafficPathMotion.advance(listOf(RoadPoint(0f,0f),RoadPoint(Float.NaN,1f)),0,0f,1,1f))
    }
}
