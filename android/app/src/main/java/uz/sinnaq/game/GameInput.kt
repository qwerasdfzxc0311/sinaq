package uz.sinnaq.game
import android.view.MotionEvent
import kotlin.math.hypot
data class InputFrame(val moveX: Float, val moveY: Float, val lookX: Float, val lookY: Float, val jump: Boolean, val interact: Boolean, val sprint: Boolean, val save: Boolean, val attack: Boolean, val accelerate: Boolean, val brake: Boolean, val handbrake: Boolean, val crouch: Boolean)
class GameInput {
    private var movePointer = MotionEvent.INVALID_POINTER_ID
    private var lookPointer = MotionEvent.INVALID_POINTER_ID
    private var sprintPointer = MotionEvent.INVALID_POINTER_ID
    private var acceleratePointer = MotionEvent.INVALID_POINTER_ID
    private var brakePointer = MotionEvent.INVALID_POINTER_ID
    private var handbrakePointer = MotionEvent.INVALID_POINTER_ID
    private var crouchPointer = MotionEvent.INVALID_POINTER_ID
    private var moveX = 0f; private var moveY = 0f
    private var lookX = 0f; private var lookY = 0f
    private var jumpQueued = false; private var interactQueued = false; private var sprintHeld = false; private var saveQueued = false; private var attackQueued = false
    private var accelerateHeld = false; private var brakeHeld = false; private var handbrakeHeld = false
    private var crouchHeld = false
    private var lastLookX = 0f; private var lastLookY = 0f

    @Synchronized fun onTouchEvent(event: MotionEvent, width: Int, height: Int): Boolean {
        if (width <= 0 || height <= 0) return true
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val index = event.actionIndex
                val id = event.getPointerId(index)
                val x = event.getX(index); val y = event.getY(index)
                when {
                    x > width * 0.42f && x < width * 0.60f && y < height * 0.16f -> saveQueued = true
                    x < width * 0.42f && y > height * 0.43f && movePointer == MotionEvent.INVALID_POINTER_ID -> {
                        movePointer = id; updateMove(x,y,width,height)
                    }
                    GameTelemetry.inVehicle && x > width * 0.80f && y > height * 0.70f -> {
                        acceleratePointer=id; accelerateHeld=true
                    }
                    GameTelemetry.inVehicle && x > width * 0.56f && x <= width * 0.80f && y > height * 0.70f -> {
                        brakePointer=id; brakeHeld=true
                    }
                    GameTelemetry.inVehicle && x > width * 0.65f && x <= width * 0.80f && y > height * 0.47f && y <= height * 0.70f -> {
                        handbrakePointer=id; handbrakeHeld=true
                    }
                    GameTelemetry.inVehicle && x > width * 0.80f && y > height * 0.47f && y <= height * 0.70f -> interactQueued=true
                    !GameTelemetry.inVehicle && x > width * 0.80f && y > height * 0.70f -> interactQueued = true
                    !GameTelemetry.inVehicle && x > width * 0.56f && x <= width * 0.65f && y > height * 0.47f && y <= height * 0.70f -> { crouchPointer=id; crouchHeld=true }
                    !GameTelemetry.inVehicle && x > width * 0.56f && x <= width * 0.80f && y > height * 0.70f -> jumpQueued = true
                    !GameTelemetry.inVehicle && x > width * 0.65f && x <= width * 0.80f && y > height * 0.47f && y <= height * 0.70f -> attackQueued = true
                    !GameTelemetry.inVehicle && x > width * 0.80f && y > height * 0.47f && y <= height * 0.70f -> {
                        sprintPointer = id; sprintHeld = true
                    }
                    lookPointer == MotionEvent.INVALID_POINTER_ID -> {
                        lookPointer = id; lastLookX = x; lastLookY = y
                    }
                }
            }
            MotionEvent.ACTION_MOVE -> for (i in 0 until event.pointerCount) {
                val id = event.getPointerId(i); val x = event.getX(i); val y = event.getY(i)
                if (id == movePointer) updateMove(x,y,width,height)
                if (id == lookPointer) {
                    lookX += (x-lastLookX)/width.toFloat()*GameSettings.lookSensitivity
                    lookY += (y-lastLookY)/height.toFloat()*GameSettings.lookSensitivity*(if(GameSettings.invertCameraY) -1f else 1f)
                    lastLookX=x; lastLookY=y
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val index = if (event.actionMasked == MotionEvent.ACTION_CANCEL) 0 else event.actionIndex
                val id = if (event.pointerCount > 0) event.getPointerId(index) else MotionEvent.INVALID_POINTER_ID
                if (id == movePointer || event.actionMasked == MotionEvent.ACTION_CANCEL) { movePointer=MotionEvent.INVALID_POINTER_ID; moveX=0f; moveY=0f }
                if (id == lookPointer || event.actionMasked == MotionEvent.ACTION_CANCEL) lookPointer=MotionEvent.INVALID_POINTER_ID
                if (id == sprintPointer || event.actionMasked == MotionEvent.ACTION_CANCEL) { sprintPointer=MotionEvent.INVALID_POINTER_ID; sprintHeld=false }
                if (id == acceleratePointer || event.actionMasked == MotionEvent.ACTION_CANCEL) { acceleratePointer=MotionEvent.INVALID_POINTER_ID; accelerateHeld=false }
                if (id == brakePointer || event.actionMasked == MotionEvent.ACTION_CANCEL) { brakePointer=MotionEvent.INVALID_POINTER_ID; brakeHeld=false }
                if (id == handbrakePointer || event.actionMasked == MotionEvent.ACTION_CANCEL) { handbrakePointer=MotionEvent.INVALID_POINTER_ID; handbrakeHeld=false }
                if (id == crouchPointer || event.actionMasked == MotionEvent.ACTION_CANCEL) { crouchPointer=MotionEvent.INVALID_POINTER_ID; crouchHeld=false }
            }
        }
        return true
    }

    private fun updateMove(x: Float, y: Float, width: Int, height: Int) {
        val cx=width*.18f; val cy=height*.78f; val radius=width*.105f*GameSettings.joystickSize
        var dx=(x-cx)/radius; var dy=(cy-y)/radius
        val length=hypot(dx,dy)
        if (length>1f) { dx/=length; dy/=length }
        moveX=dx; moveY=dy
    }
    @Synchronized fun consume(): InputFrame {
        val frame=InputFrame(moveX,moveY,lookX,lookY,jumpQueued,interactQueued,sprintHeld,saveQueued,attackQueued,accelerateHeld,brakeHeld,handbrakeHeld,crouchHeld)
        lookX=0f; lookY=0f; jumpQueued=false; interactQueued=false; saveQueued=false; attackQueued=false
        return frame
    }
    @Synchronized fun joystick(): Pair<Float,Float> = moveX to moveY
}
