package uz.sinnaq.game

import org.junit.Assert.*
import org.junit.Test

class PolicePursuitMotionTest {
    @Test fun officerApproachesWithoutOvershootingPlayer() {
        val next=PolicePursuitMotion.approach(0f,0f,0f,10f,0f,1f,5f){_,_->false}
        assertEquals(5f,next.x,.001f)
        assertEquals(0f,next.z,.001f)
    }
    @Test fun officerStopsAtArrestDistance() {
        val next=PolicePursuitMotion.approach(0f,0f,0f,2f,0f,1f,8f){_,_->false}
        assertEquals(.4f,next.x,.001f)
    }
    @Test fun blockedDirectPathUsesClearDetour() {
        val next=PolicePursuitMotion.approach(0f,0f,0f,10f,0f,1f,4f){x,z->x>0f && kotlin.math.abs(z)<.2f}
        assertTrue(next.z!=0f)
    }
    @Test fun invalidOfficerCoordinatesReturnFinitePose() {
        val next=PolicePursuitMotion.approach(Float.NaN,0f,Float.NaN,10f,0f,1f,5f){_,_->false}
        assertTrue(next.x.isFinite())
        assertTrue(next.z.isFinite())
        assertTrue(next.heading.isFinite())
    }
    @Test fun lineOfSightDetectsInterveningBuilding() {
        assertFalse(PolicePursuitMotion.hasLineOfSight(0f,0f,10f,0f){x,_->x in 4f..6f})
        assertTrue(PolicePursuitMotion.hasLineOfSight(0f,0f,10f,0f){_,_->false})
    }
    @Test fun lineOfSightRejectsNonFiniteAndUnboundedQueries() {
        assertFalse(PolicePursuitMotion.hasLineOfSight(Float.NaN,0f,10f,0f){_,_->false})
        assertFalse(PolicePursuitMotion.hasLineOfSight(0f,0f,251f,0f){_,_->false})
        assertFalse(PolicePursuitMotion.hasLineOfSight(-Float.MAX_VALUE,0f,Float.MAX_VALUE,0f){_,_->false})
    }
    @Test fun dispatchUsesNearbyRoadOrSafeFallback() {
        val road=PolicePursuitMotion.dispatchPoint(0f,0f,listOf(RoadPoint(24f,0f),RoadPoint(8f,0f))){_,_->false}
        assertEquals(24f,road!!.x,.001f)
        val fallback=PolicePursuitMotion.dispatchPoint(0f,0f,emptyList()){x,z->x>0f && z>=0f}
        assertNotNull(fallback)
        assertFalse(fallback!!.x>0f && fallback.z>=0f)
    }
    @Test fun dispatchRejectsInvalidPlayerAndRoadCoordinates() {
        assertNull(PolicePursuitMotion.dispatchPoint(Float.NaN,0f,emptyList()){_,_->false})
        val point=PolicePursuitMotion.dispatchPoint(0f,0f,listOf(RoadPoint(Float.NaN,0f),RoadPoint(24f,0f))){_,_->false}
        assertEquals(24f,point!!.x,.001f)
    }
}
