package uz.sinnaq.game
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
class PlayerMotionTest {
    @Test fun forwardMovementUsesNorthAxisAtZeroHeading() {
        val next=PlayerMotion.step(MotionState(0f,0f),0f,1f,0f,4f,.05f)
        assertEquals(0f,next.x,.001f); assertTrue(next.z<0f)
        assertEquals(-.2f,next.z,.001f)
    }
    @Test fun diagonalMovementIsNormalized() {
        val next=PlayerMotion.step(MotionState(0f,0f),1f,1f,0f,4f,.05f)
        assertEquals(.1414f,next.x,.002f); assertEquals(-.1414f,next.z,.002f)
    }
    @Test fun frameDeltaIsClamped() {
        val next=PlayerMotion.step(MotionState(0f,0f),0f,1f,0f,4f,1f)
        assertEquals(-.2f,next.z,.001f)
    }
}
