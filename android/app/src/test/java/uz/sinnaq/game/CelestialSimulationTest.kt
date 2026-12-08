package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CelestialSimulationTest {
    @Test fun fourQuarterSecondFramesAdvanceOneGameMinute() {
        var elapsed=0.0
        repeat(4) { elapsed=WorldClock.advance(elapsed,.25) }
        assertEquals(60.0,elapsed,.0001)
    }

    @Test fun oneGameDayTakesTwentyFourRealMinutes() {
        var elapsed=0.0
        repeat(5760) { elapsed=WorldClock.advance(elapsed,.25) }
        assertEquals(86400.0,elapsed,.01)
        assertEquals(1L,WorldClock.dayIndex(elapsed))
        assertEquals("06:00",WorldClock.formattedTime(21600.0))
    }

    @Test fun clockBoundsBadDeltaAndFormatsAcrossMidnight() {
        assertEquals(15.0,WorldClock.advance(0.0,.25),.0001)
        assertEquals("00:00",WorldClock.formattedTime(86400.0))
        assertEquals(20.0,WorldClock.advance(20.0,Double.NaN),.0001)
    }

    @Test fun allMajorPlanetsHaveStableCircularOrbitalPositions() {
        val earth=SolarSystem.bodies().first { it.id=="earth" }
        val start=SolarSystem.position(earth,0.0)
        val quarter=SolarSystem.position(earth,earth.orbitalPeriodDays/4.0)
        assertEquals(1.0,kotlin.math.hypot(start.xAu,start.zAu),.0001)
        assertEquals(1.0,kotlin.math.hypot(quarter.xAu,quarter.zAu),.0001)
        assertEquals(8,SolarSystem.bodies().size)
    }

    @Test fun moonPhaseAndTravelTimesAreBoundedAndExplicit() {
        assertEquals(1.0,SolarSystem.moonIllumination(0.0),.0001)
        assertEquals(0.0,SolarSystem.moonIllumination(SolarSystem.MOON_ORBIT_DAYS/2.0),.0001)
        val mars=SolarSystem.travelEstimate("Mars",210.0)
        assertEquals(5040.0,mars.gameMinutes,.001)
        assertEquals(210.0,mars.gameDays,.001)
        assertTrue(SolarSystem.climate(100.0).averageTemperatureC.isFinite())
    }

    @Test fun weatherIsDeterministicForTheSameDayAndSixHourSlot() {
        assertEquals(SolarSystem.weather(100.0,6.0),SolarSystem.weather(100.0,6.0))
        assertTrue(SolarSystem.weather(100.0,6.0).visibilityKm>0.0)
    }

    @Test fun sunElevationChangesWithTimeOfDay() {
        val noon=SolarSystem.solarElevationFactor(172.0,12.0,42.46)
        val midnight=SolarSystem.solarElevationFactor(172.0,0.0,42.46)
        assertTrue(noon>midnight)
    }
}
