package uz.sinnaq.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StaminaSystemTest {
    @Test fun sprintConsumesStaminaAndEventuallyStops() {
        val first=StaminaSystem.step(StaminaState(100f),true,false,true,1f)
        assertTrue(first.sprinting)
        assertEquals(94f,first.state.value,.001f)
        val empty=StaminaSystem.step(StaminaState(.05f),true,false,true,.05f)
        assertFalse(empty.sprinting)
    }

    @Test fun staminaRecoversWhileWalkingOrCrouched() {
        val walking=StaminaSystem.step(StaminaState(50f),false,false,true,1f)
        val crouched=StaminaSystem.step(StaminaState(50f),true,true,true,1f)
        assertEquals(52.75f,walking.state.value,.001f)
        assertEquals(54.5f,crouched.state.value,.001f)
        assertFalse(crouched.sprinting)
    }

    @Test fun invalidValuesAndLargeDeltaAreBounded() {
        val invalid=StaminaSystem.step(StaminaState(Float.NaN),true,false,true,Float.NaN)
        assertEquals(0f,invalid.state.value,.001f)
        assertFalse(invalid.sprinting)
        val capped=StaminaSystem.step(StaminaState(99f),false,false,false,100f)
        assertEquals(100f,capped.state.value,.001f)
    }
}
