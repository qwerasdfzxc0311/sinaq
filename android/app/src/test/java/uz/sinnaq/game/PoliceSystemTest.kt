package uz.sinnaq.game

import org.junit.Assert.*
import org.junit.Test

class PoliceSystemTest {
    @Test fun crimesRaiseWantedLevelAndStackHeat() {
        val first = PoliceSystem.reportCrime(PoliceState(), CrimeType.ASSAULT)
        assertEquals(0, first.wantedLevel)
        val second = PoliceSystem.reportCrime(first, CrimeType.VEHICLE_THEFT)
        assertEquals(2, second.wantedLevel)
        assertTrue(second.pursuitActive)
    }

    @Test fun lineOfSightAndCloseSlowPlayerCanBeArrested() {
        val wanted = PoliceSystem.reportCrime(PoliceState(), CrimeType.ATTACK_ON_OFFICER)
        val result = PoliceSystem.tick(wanted, .016f, 0f, 1.5f, true)
        assertTrue(result.arrestTriggered)
        assertTrue(result.state.arrested)
        assertEquals(0, result.state.wantedLevel)
    }

    @Test fun movingPlayerCannotBeArrestedByContactAlone() {
        val wanted = PoliceSystem.reportCrime(PoliceState(), CrimeType.ATTACK_ON_OFFICER)
        val result = PoliceSystem.tick(wanted, .016f, 12f, 1f, true)
        assertFalse(result.arrestTriggered)
        assertTrue(result.state.pursuitActive)
    }

    @Test fun breakingLineOfSightStartsEscapeWindow() {
        val wanted = PoliceSystem.reportCrime(PoliceState(), CrimeType.ATTACK_ON_OFFICER)
        val result = PoliceSystem.tick(wanted, 20f, 0f, 30f, false)
        assertFalse(result.state.pursuitActive)
        assertEquals(0, result.state.wantedLevel)
    }

    @Test fun arrestedPlayerCannotAccumulateNewWantedHeat() {
        val arrested = PoliceState(arrested = true)
        assertEquals(arrested, PoliceSystem.reportCrime(arrested, CrimeType.ATTACK_ON_OFFICER))
        val tick = PoliceSystem.tick(arrested, 1f, 0f, 0f, true)
        assertFalse(tick.arrestTriggered)
        assertFalse(tick.dispatchRequested)
    }
}
