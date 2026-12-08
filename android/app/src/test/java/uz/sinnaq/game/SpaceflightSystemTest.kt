package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class SpaceflightSystemTest {
    private val clear=WeatherState("ASHIQ",0.0,25.0)

    @Test fun unsafeLaunchConditionsPreventLiftoff() {
        assertNull(SpaceflightSystem.start("moon",0.0,launchWeather=WeatherState("JAŃBIR",.8,6.0),launchSystemReady=true))
        assertNull(SpaceflightSystem.start("moon",0.0,launchWeather=WeatherState("SHAŃ",0.0,1.0),launchSystemReady=true))
        assertNull(SpaceflightSystem.start("moon",0.0,launchWeather=clear,launchSystemReady=false))
        assertNull(SpaceflightSystem.start("unknown",0.0,launchWeather=clear,launchSystemReady=true))
        assertNull(SpaceflightSystem.start("moon",0.0,launchWeather=WeatherState("BORAN",.35,1.5,20.0),launchSystemReady=true))
        assertNull(SpaceflightSystem.start("moon",0.0,launchLatitude=91.0,launchWeather=clear,launchSystemReady=true))
    }

    @Test fun moonFlightUsesThreeGameDaysAndCompletesInStages() {
        var flight=SpaceflightSystem.start("moon",0.0,launchWeather=clear,launchSystemReady=true)!!
        assertEquals(FlightPhase.ASCENT,flight.phase)
        assertEquals(3.0,flight.totalGameSeconds/WorldClock.GAME_SECONDS_PER_DAY,.0001)
        while(flight.phase==FlightPhase.ASCENT) flight=SpaceflightSystem.advance(flight,900.0)
        assertEquals(FlightPhase.LOW_ORBIT,flight.phase)
        while(flight.phase==FlightPhase.LOW_ORBIT) flight=SpaceflightSystem.advance(flight,900.0)
        assertEquals(FlightPhase.TRANSIT,flight.phase)
        while(flight.phase!=FlightPhase.LANDED) flight=SpaceflightSystem.advance(flight,900.0)
        assertEquals(FlightPhase.LANDED,flight.phase)
        assertEquals(1.0,flight.progress,.0001)
    }

    @Test fun deltaIsBoundedAndTerminalStatesDoNotChange() {
        val flight=SpaceflightSystem.start("iss",0.0,launchWeather=clear,launchSystemReady=true)!!
        val bounded=SpaceflightSystem.advance(flight,100000.0)
        assertEquals(900.0,bounded.elapsedGameSeconds,.0001)
        val aborted=SpaceflightSystem.abort(flight)
        assertEquals(FlightPhase.ABORTED,aborted.phase)
        assertSame(aborted,SpaceflightSystem.advance(aborted,300.0))
    }
}
