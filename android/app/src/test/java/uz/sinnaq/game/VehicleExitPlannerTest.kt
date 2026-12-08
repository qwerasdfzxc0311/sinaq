package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleExitPlannerTest {
    @Test fun findsFirstClearExitAroundVehicle() {
        val point=VehicleExitPlanner.find(10f,20f,0f) { x,_,_ -> x>10f }
        assertTrue(point!=null)
        assertTrue(point!!.x<10f)
        assertEquals(10f,point.x,.001f)
        assertEquals(18.1f,point.z,.001f)
    }

    @Test fun refusesExitWhenEveryCandidateIsBlocked() {
        assertNull(VehicleExitPlanner.find(0f,0f,0f) { _,_,_->true })
    }

    @Test fun rejectsInvalidVehiclePose() {
        assertNull(VehicleExitPlanner.find(Float.NaN,0f,0f) { _,_,_->false })
        assertNull(VehicleExitPlanner.find(0f,0f,Float.POSITIVE_INFINITY) { _,_,_->false })
    }
}
