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

    @Test fun keplerOrbitsRespectEccentricityAndOrbitalInclination() {
        val earth=SolarSystem.bodies().first { it.id=="earth" }
        val perihelionDay=((2.0*kotlin.math.PI-earth.phaseRadians)%(2.0*kotlin.math.PI))*earth.orbitalPeriodDays/(2.0*kotlin.math.PI)
        val perihelion=SolarSystem.position(earth,perihelionDay)
        val radius=kotlin.math.sqrt(perihelion.xAu*perihelion.xAu+perihelion.yAu*perihelion.yAu+perihelion.zAu*perihelion.zAu)
        assertEquals(earth.orbitRadiusAu*(1.0-earth.eccentricity),radius,.0002)
        val aphelionDay=((kotlin.math.PI-earth.phaseRadians+2.0*kotlin.math.PI)%(2.0*kotlin.math.PI))*earth.orbitalPeriodDays/(2.0*kotlin.math.PI)
        val aphelion=SolarSystem.position(earth,aphelionDay)
        val aphelionRadius=kotlin.math.sqrt(aphelion.xAu*aphelion.xAu+aphelion.yAu*aphelion.yAu+aphelion.zAu*aphelion.zAu)
        assertEquals(earth.orbitRadiusAu*(1.0+earth.eccentricity),aphelionRadius,.0002)
        val mercury=SolarSystem.bodies().first { it.id=="mercury" }
        val mercuryPosition=SolarSystem.position(mercury,mercury.orbitalPeriodDays*.25)
        assertTrue(kotlin.math.abs(mercuryPosition.yAu)>.001)
        assertEquals(8,SolarSystem.bodies().size)
    }

    @Test fun everyPlanetStaysInsideItsKeplerianRadialBounds() {
        SolarSystem.bodies().forEach { body ->
            listOf(0.0,.25,.5,.75).forEach { fraction ->
                val position=SolarSystem.position(body,body.orbitalPeriodDays*fraction)
                val radius=kotlin.math.sqrt(position.xAu*position.xAu+position.yAu*position.yAu+position.zAu*position.zAu)
                assertTrue(radius>=body.orbitRadiusAu*(1.0-body.eccentricity)-1e-8)
                assertTrue(radius<=body.orbitRadiusAu*(1.0+body.eccentricity)+1e-8)
                assertTrue(position.xAu.isFinite() && position.yAu.isFinite() && position.zAu.isFinite())
            }
        }
    }

    @Test fun keplerSolverConvergesAndRejectsInvalidEccentricity() {
        val eccentricity=.7
        val meanAnomaly=1.2
        val eccentricAnomaly=SolarSystem.solveEccentricAnomaly(meanAnomaly,eccentricity)!!
        assertEquals(meanAnomaly,eccentricAnomaly-eccentricity*kotlin.math.sin(eccentricAnomaly),1e-10)
        assertEquals(null,SolarSystem.solveEccentricAnomaly(1.0,1.0))
        val invalid=SolarSystem.position(SolarSystem.bodies().first().copy(orbitalPeriodDays=0.0),5.0)
        assertEquals(0.0,invalid.xAu,0.0)
    }

    @Test fun moonPhaseAndTravelTimesAreBoundedAndExplicit() {
        assertEquals(1.0,SolarSystem.moonIllumination(0.0),.0001)
        assertEquals(0.0,SolarSystem.moonIllumination(SolarSystem.SYNODIC_MONTH_DAYS/2.0),.0001)
        val mars=SolarSystem.travelEstimate("Mars",210.0)
        assertEquals(5040.0,mars.gameMinutes,.001)
        assertEquals(210.0,mars.gameDays,.001)
        assertTrue(SolarSystem.climate(100.0).averageTemperatureC.isFinite())
    }

    @Test fun weatherIsDeterministicForTheSameDayAndSixHourSlot() {
        assertEquals(SolarSystem.weather(100.0,6.0),SolarSystem.weather(100.0,6.0))
        assertTrue(SolarSystem.weather(100.0,6.0).visibilityKm>0.0)
        val full=SolarSystem.moonPosition(0.0)
        val later=SolarSystem.moonPosition(SolarSystem.MOON_ORBIT_DAYS/4.0)
        assertTrue(kotlin.math.sqrt((full.xAu-later.xAu)*(full.xAu-later.xAu)+(full.yAu-later.yAu)*(full.yAu-later.yAu)+(full.zAu-later.zAu)*(full.zAu-later.zAu))>0.0001)
    }

    @Test fun sunElevationChangesWithTimeOfDay() {
        val noon=SolarSystem.solarElevationFactor(172.0,12.0,42.46)
        val midnight=SolarSystem.solarElevationFactor(172.0,0.0,42.46)
        assertTrue(noon>midnight)
    }

    @Test fun sunriseSunsetAndMoonlightTransitionSmoothly() {
        val dawn=SolarLighting.evaluate(172.0,4.0,42.46,0.0)
        val sunrise=SolarLighting.evaluate(172.0,5.0,42.46,0.0)
        val noon=SolarLighting.evaluate(172.0,12.0,42.46,0.0)
        val dusk=SolarLighting.evaluate(172.0,19.0,42.46,0.0)
        val night=SolarLighting.evaluate(172.0,0.0,42.46,1.0)
        val moonlessNight=SolarLighting.evaluate(172.0,0.0,42.46,0.0)
        assertTrue(noon.daylight>sunrise.daylight)
        assertTrue(sunrise.daylight>dawn.daylight)
        assertTrue(dusk.twilight>noon.twilight)
        assertTrue(night.moonlight>0.0)
        assertTrue(night.ambient>moonlessNight.ambient)
        listOf(dawn,sunrise,noon,dusk,night).forEach {
            assertTrue(it.ambient in .055..1.0)
            assertTrue(it.skyRed.isFinite() && it.skyGreen.isFinite() && it.skyBlue.isFinite())
        }
    }
}
