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

    @Test fun zeroThrottleOnPadDoesNotCreateFreeFlight() {
        val result=RocketFlightDynamics.step(vehicle,RocketState(fuelKg=8000.0),0.0,0.0,.1)!!
        assertEquals(RocketPhase.LANDED,result.state.phase)
        assertEquals(0.0,result.state.altitudeMeters,0.0)
    }

    @Test fun pitchAndThrottleAreBoundedAndFuelCannotBecomeNegative() {
        val result=RocketFlightDynamics.step(vehicle,RocketState(fuelKg=.001),2.0,180.0,.25)!!
        assertTrue(result.state.fuelKg>=0.0)
        assertTrue(result.state.fuelKg<=.001)
        assertTrue(result.thrustNewtons<=vehicle.thrustNewtons)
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
