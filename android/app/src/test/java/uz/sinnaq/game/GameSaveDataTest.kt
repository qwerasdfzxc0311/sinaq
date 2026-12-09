package uz.sinnaq.game
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
class GameSaveDataTest {
    @Test fun worldClockIsSanitizedAndPreserved() {
        val safe=GameSaveData(worldTimeSeconds=Double.NaN).sanitized()
        assertEquals(WorldClock.GAME_SECONDS_PER_DAY*100.0,safe.worldTimeSeconds,0.0)
        val valid=GameSaveData(worldTimeSeconds=123456.0).sanitized()
        assertEquals(123456.0,valid.worldTimeSeconds,0.0)
    }

    @Test fun clampsInvalidProgressAndWorldCoordinates() {
        val safe=GameSaveData(playerX=Float.NaN,playerZ=900000f,missionIndex=99).sanitized()
        assertEquals(-43f,safe.playerX,0f); assertEquals(500000f,safe.playerZ,0f); assertEquals(29,safe.missionIndex)
    }
    @Test fun clampsPlayerHealthToValidRange() {
        val safe=GameSaveData(playerHealth=150).sanitized()
        assertEquals(100,safe.playerHealth)
    }
    @Test fun clampsVehicleSpeedToPhysicsRange() {
        val safe=GameSaveData(vehicleSpeed=90f).sanitized()
        assertEquals(42f,safe.vehicleSpeed,0f)
    }
    @Test fun preservesValidPlayerAndVehicleState() {
        val safe=GameSaveData(playerX=-120f,playerZ=240f,missionIndex=12,inVehicle=true,vehicleX=12f,vehicleZ=56f,vehicleYaw=.7f,vehicleSpeed=18f,storyFlags=setOf("trust_local","source_protected"),missionTargetX=123f,missionTargetZ=-456f,missionPoiId="poi-123",campaignComplete=true,visitedMissionPoiIds=setOf("chunk-a:poi-1","chunk-b:poi-2")).sanitized()
        assertEquals(-120f,safe.playerX,0f); assertEquals(240f,safe.playerZ,0f)
        assertEquals(12,safe.missionIndex); assertTrue(safe.inVehicle); assertTrue(safe.storyFlags.contains("trust_local"))
        assertEquals(123f,safe.missionTargetX,0f); assertEquals(-456f,safe.missionTargetZ,0f); assertEquals("poi-123",safe.missionPoiId); assertTrue(safe.campaignComplete); assertTrue(safe.visitedMissionPoiIds.contains("chunk-a:poi-1"))
        assertEquals(12f,safe.vehicleX,0f); assertEquals(56f,safe.vehicleZ,0f); assertEquals(.7f,safe.vehicleYaw,0f); assertEquals(18f,safe.vehicleSpeed,0f)
    }

    @Test fun removesMalformedAndOversizedSaveIdentifiers() {
        val flags=(0 until 90).map { "story_" + it }.toMutableSet().apply {
            add("bad flag with spaces")
            add("bad" + 0.toChar() + "control")
            add("x".repeat(81))
        }
        val visited=(0 until 90).map { "chunk-" + it + ":poi-1" }.toMutableSet().apply {
            add("bad" + 1.toChar() + "poi")
            add("x".repeat(201))
        }
        val safe=GameSaveData(
            storyFlags=flags,
            missionPoiId="  poi-1 ",
            visitedMissionPoiIds=visited
        ).sanitized()
        assertEquals(64,safe.storyFlags.size)
        assertTrue(safe.storyFlags.all{it.length<=80 && it.all{ch->ch.isLetterOrDigit() || ch=='_' || ch=='-' || ch==':' || ch=='.'}})
        assertEquals("poi-1",safe.missionPoiId)
        assertEquals(64,safe.visitedMissionPoiIds.size)
        assertTrue(safe.visitedMissionPoiIds.all{it.length<=200 && it.none{ch->ch.isISOControl()}})
    }

}
