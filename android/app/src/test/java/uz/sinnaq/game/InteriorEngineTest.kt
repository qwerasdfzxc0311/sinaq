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
        assertTrue(shop.objects.size>=25)
        assertTrue(clinic.objects.size>=25)
        assertEquals(20,shop.objects.count { it.category!="structure" })
        assertEquals(20,clinic.objects.count { it.category!="structure" })
    }

    @Test fun residentialInteriorsHaveDeterministicPoiSpecificLayouts() {
        val firstPoi=MissionPoi("home-a","Residential building A","house",0f,0f)
        val secondPoi=MissionPoi("home-b","Residential building B","house",0f,0f)
        val first=InteriorEngine.build(firstPoi)
        val second=InteriorEngine.build(secondPoi)
        val repeated=InteriorEngine.build(firstPoi)
        assertTrue(first.layoutVariant != second.layoutVariant)
        assertEquals(first, repeated)
        assertTrue(first.objects != second.objects)
    }

    @Test fun everyBuildingTypeGetsTwentyFurniturePiecesAndAnOpenExitLane() {
        val kinds=listOf("house","supermarket","restaurant","bank","clinic","school","police","hotel","museum")
        kinds.forEachIndexed { index,kind ->
            val room=InteriorEngine.build(MissionPoi("type-$index","Test $kind",kind,0f,0f))
            assertEquals(kind,20,room.objects.count { it.category!="structure" })
            listOf(4.5f,3f,1.5f,0f,-1.5f,-2.5f).forEach { z ->
                assertTrue("Center aisle blocked for $kind at z=$z",InteriorEngine.canMove(0f,z,room))
            }
        }
    }

    @Test fun playerCanReachDoorButCannotLeaveRoomBounds() {
        val room=InteriorEngine.build(MissionPoi("hotel-1","Guest house","hotel",0f,0f))
        assertTrue(InteriorEngine.canMove(0f,4.5f,room))
        assertTrue(InteriorEngine.atExit(0f,4.35f,room))
        assertFalse(InteriorEngine.canMove(6f,0f,room))
        assertFalse(InteriorEngine.atExit(0f,0f,room))
        assertFalse(InteriorEngine.atExit(2f,4.35f,room))
        assertFalse(InteriorEngine.atExit(0f,6.5f,room))
        assertFalse(InteriorEngine.atExit(Float.NaN,4.35f,room))
        assertEquals(20,room.objects.count { it.category!="structure" })
        val furniture=room.objects.first { it.category!="structure" }
        assertFalse(InteriorEngine.canMove(furniture.x,furniture.z,room))
    }

    @Test fun invalidRoomDimensionsNeverAllowMovementOrExit() {
        val invalid=InteriorRoom(
            name="Invalid room",kind="test",objects=emptyList(),
            halfWidth=Float.NaN,halfDepth=5f
        )
        assertFalse(InteriorEngine.canMove(0f,0f,invalid))
        assertFalse(InteriorEngine.atExit(0f,4.35f,invalid))
    }

    @Test fun raisedBuiltInFixturesBlockMovementButFloorDoesNot() {
        val room=InteriorRoom(
            name="Fixture test",
            kind="test",
            objects=listOf(
                InteriorObject(0f,-.16f,0f,12f,.3f,10f,category="structure"),
                InteriorObject(2f,.7f,1f,1.5f,1.4f,.8f,category="structure")
            )
        )
        assertTrue(InteriorEngine.canMove(0f,0f,room))
        assertFalse(InteriorEngine.canMove(2f,1f,room))
        assertTrue(InteriorEngine.canMove(0f,1f,room))
    }
}
