package uz.sinnaq.game

import org.junit.Assert.*
import org.junit.Test

class PoliceSystemTest {
    @Test fun crimesRaiseWantedLevelAndStackHeat() {
        val first = PoliceSystem.reportCrime(PoliceState(), CrimeType.ASSAULT)
        assertEquals(0, first.wantedLevel)
        val second = PoliceSystem.reportCrime(first, CrimeType.VEHICLE_THEFT)
        assertEquals(3, second.wantedLevel)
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
        var result = PoliceTick(wanted, false, false)
        repeat(19) {
            result = PoliceSystem.tick(result.state, 1f, 0f, 30f, false)
        }
        assertFalse(result.state.pursuitActive)
        assertEquals(3, result.state.wantedLevel)
        assertEquals(60f, result.state.heat, 0.01f)
    }

    @Test fun arrestedPlayerCannotAccumulateNewWantedHeat() {
        val arrested = PoliceState(arrested = true)
        assertEquals(arrested, PoliceSystem.reportCrime(arrested, CrimeType.ATTACK_ON_OFFICER))
        val tick = PoliceSystem.tick(arrested, 1f, 0f, 0f, true)
        assertFalse(tick.arrestTriggered)
        assertFalse(tick.dispatchRequested)
    }
}


    @Test fun invalidHeatAndEscapeTimersAreSanitized() {
        val corrupted = PoliceState(
            heat = Float.NaN,
            wantedLevel = 5,
            pursuitActive = true,
            escapedSeconds = Float.POSITIVE_INFINITY
        )
        val reported = PoliceSystem.reportCrime(corrupted, CrimeType.ASSAULT)
        assertEquals(18f, reported.heat, .001f)
        assertEquals(0, reported.wantedLevel)
        assertFalse(reported.pursuitActive)

        val tick = PoliceSystem.tick(corrupted, Float.NaN, Float.NaN, Float.NaN, false)
        assertEquals(0f, tick.state.heat, .001f)
        assertEquals(0f, tick.state.escapedSeconds, .001f)
        assertEquals(0, tick.state.wantedLevel)
        assertFalse(tick.dispatchRequested)
    }

    @Test fun outOfRangeHeatIsClampedBeforeCrimeAndTick() {
        val corrupted = PoliceState(heat = 500f, escapedSeconds = -20f)
        val reported = PoliceSystem.reportCrime(corrupted, CrimeType.ASSAULT)
        assertEquals(100f, reported.heat, .001f)
        assertEquals(5, reported.wantedLevel)
        val tick = PoliceSystem.tick(corrupted, 0f, 0f, -1f, false)
        assertEquals(100f, tick.state.heat, .001f)
        assertEquals(5, tick.state.wantedLevel)
        assertFalse(tick.arrestTriggered)
    }

    @Test fun negativeOfficerDistanceCannotTriggerArrest() {
        val wanted = PoliceSystem.reportCrime(PoliceState(), CrimeType.ATTACK_ON_OFFICER)
        val tick = PoliceSystem.tick(wanted, .016f, 0f, -100f, true)
        assertFalse(tick.arrestTriggered)
        assertTrue(tick.state.pursuitActive)
    }
