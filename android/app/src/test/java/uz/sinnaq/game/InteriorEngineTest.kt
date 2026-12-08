package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class InteriorEngineTest {
    @Test fun createsShopAndClinicInteriorsFromRealPoiKinds() {
        val shop=InteriorEngine.build(MissionPoi("shop-1","Nukus market","supermarket",0f,0f))
        val clinic=InteriorEngine.build(MissionPoi("clinic-1","City clinic","clinic",0f,0f))
        assertEquals("shop",shop.kind)
        assertEquals("clinic",clinic.kind)
        assertTrue(shop.objects.size>=12)
        assertTrue(clinic.objects.size>=12)
    }

    @Test fun playerCanReachDoorButCannotLeaveRoomBounds() {
        val room=InteriorEngine.build(MissionPoi("hotel-1","Guest house","hotel",0f,0f))
        assertTrue(InteriorEngine.canMove(0f,4.5f,room))
        assertTrue(InteriorEngine.atExit(0f,4.35f,room))
        assertFalse(InteriorEngine.canMove(6f,0f,room))
        assertFalse(InteriorEngine.atExit(0f,0f,room))
    }
}
