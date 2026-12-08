package uz.sinnaq.game
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
class VehicleDynamicsTest {
    @Test fun throttleAcceleratesAndMovesForward() {
        val step=VehicleDynamics.step(VehicleState(0f,0f,0f),1f,0f,false,.05f)
        assertTrue(step.state.speed>0f)
        assertTrue(step.state.z<0f)
    }
    @Test fun brakeReducesForwardSpeed() {
        val step=VehicleDynamics.step(VehicleState(0f,0f,0f,12f),0f,0f,true,.05f)
        assertTrue(step.state.speed<12f)
        assertTrue(step.state.speed>=0f)
        assertTrue(step.braking)
    }
    @Test fun coastingAppliesDrag() {
        val step=VehicleDynamics.step(VehicleState(0f,0f,0f,10f),0f,0f,false,.05f)
        assertTrue(step.state.speed<10f)
        assertTrue(step.state.speed>0f)
    }
    @Test fun reverseSpeedIsBounded() {
        val step=VehicleDynamics.step(VehicleState(0f,0f,0f,-20f),-1f,0f,false,.05f)
        assertTrue(step.state.speed>=-8f)
    }
    @Test fun steeringChangesHeadingAtSpeed() {
        val straight=VehicleDynamics.step(VehicleState(0f,0f,0f,20f),1f,0f,false,.05f)
        val turn=VehicleDynamics.step(VehicleState(0f,0f,0f,20f),1f,1f,false,.05f)
        assertEquals(true,turn.state.yaw>straight.state.yaw)
        assertTrue(turn.state.x>0f)
    }
    @Test fun deltaTimeIsClamped() {
        val long=VehicleDynamics.step(VehicleState(0f,0f,0f),1f,0f,false,1f)
        val short=VehicleDynamics.step(VehicleState(0f,0f,0f),1f,0f,false,.05f)
        assertEquals(short.state.speed,long.state.speed,0f)
    }
}
