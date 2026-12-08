package uz.sinnaq.game
import org.junit.Assert.assertEquals
import org.junit.Test
class GameSaveDataTest {
    @Test fun clampsInvalidProgressAndWorldCoordinates() {
        val safe=GameSaveData(playerX=Float.NaN,playerZ=900000f,missionIndex=99).sanitized()
        assertEquals(-43f,safe.playerX,0f)
        assertEquals(500000f,safe.playerZ,0f)
        assertEquals(2,safe.missionIndex)
    }
    @Test fun preservesValidProgress() {
        val safe=GameSaveData(playerX=-120f,playerZ=240f,missionIndex=1,inVehicle=true).sanitized()
        assertEquals(-120f,safe.playerX,0f)
        assertEquals(240f,safe.playerZ,0f)
        assertEquals(1,safe.missionIndex)
        assertEquals(true,safe.inVehicle)
    }
}
