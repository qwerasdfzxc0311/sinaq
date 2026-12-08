package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RocketFlightDynamicsTest {
    private val vehicle=RocketVehicle(
        dryMassKg=12000.0,payloadMassKg=2000.0,initialFuelKg=8000.0,
        thrustNewtons=500000.0,specificImpulseSeconds=320.0,
        dragCoefficient=.35,referenceAreaM2=12.0
    )

    @Test fun verticalThrustLiftsRocketAndConsumesFuel() {
        val initial=RocketState(fuelKg=8000.0)
        val result=RocketFlightDynamics.step(vehicle,initial,1.0,0.0,.1)!!
        assertTrue(result.state.altitudeMeters>0.0)
        assertTrue(result.state.verticalVelocityMps>0.0)
        assertTrue(result.state.fuelKg<initial.fuelKg)
        assertEquals(RocketPhase.ASCENT,result.state.phase)
    }

    @Test fun zeroThrottleOnPadKeepsRocketReadyForLaunch() {
        val waiting=RocketFlightDynamics.step(vehicle,RocketState(fuelKg=8000.0),0.0,0.0,.1)!!
        assertEquals(RocketPhase.PAD,waiting.state.phase)
        assertEquals(0.0,waiting.state.altitudeMeters,0.0)
        assertEquals(0.0,waiting.state.verticalVelocityMps,0.0)
        val launched=RocketFlightDynamics.step(vehicle,waiting.state,1.0,0.0,.1)!!
        assertEquals(RocketPhase.ASCENT,launched.state.phase)
        assertTrue(launched.state.altitudeMeters>0.0)
    }

    @Test fun pitchAndThrottleAreBoundedAndFuelCannotBecomeNegative() {
        val result=RocketFlightDynamics.step(vehicle,RocketState(fuelKg=.001),2.0,180.0,.25)!!
        assertTrue(result.state.fuelKg>=0.0)
        assertTrue(result.state.fuelKg<=.001)
        assertTrue(result.thrustNewtons<=vehicle.thrustNewtons)
    }

    @Test fun engineStopsProvidingThrustWhenPropellantRunsOutMidFrame() {
        val lowFuel=RocketState(fuelKg=.001)
        val result=RocketFlightDynamics.step(vehicle,lowFuel,1.0,0.0,.25)!!
        assertEquals(0.0,result.state.fuelKg,1e-12)
        assertEquals(0.0,result.state.altitudeMeters,1e-9)
        assertEquals(RocketPhase.LANDED,result.state.phase)
        assertTrue(result.thrustNewtons<vehicle.thrustNewtons)
    }

    @Test fun oversizedFrameDeltaIsCappedToQuarterSecond() {
        val initial=RocketState(fuelKg=8000.0)
        val capped=RocketFlightDynamics.step(vehicle,initial,1.0,0.0,.25)!!
        val oversized=RocketFlightDynamics.step(vehicle,initial,1.0,0.0,5.0)!!
        assertEquals(capped.state.altitudeMeters,oversized.state.altitudeMeters,1e-9)
        assertEquals(capped.state.fuelKg,oversized.state.fuelKg,1e-9)
    }

    @Test fun invalidVehicleOrStateIsRejected() {
        assertNull(RocketFlightDynamics.step(vehicle.copy(dryMassKg=0.0),RocketState(fuelKg=8000.0),1.0,0.0,.1))
        assertNull(RocketFlightDynamics.step(vehicle,RocketState(fuelKg=Double.NaN),1.0,0.0,.1))
        assertNull(RocketFlightDynamics.step(vehicle,RocketState(fuelKg=8000.0),Double.NaN,0.0,.1))
    }

    @Test fun abortIsTerminalAndLandingCannotBeAborted() {
        val state=RocketState(fuelKg=0.0)
        assertEquals(RocketPhase.ABORTED,RocketFlightDynamics.abort(state).phase)
        val landed=state.copy(phase=RocketPhase.LANDED)
        assertEquals(RocketPhase.LANDED,RocketFlightDynamics.abort(landed).phase)
    }
}
