package uz.sinnaq.game
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
class HudOverlay(context: Context, private val input: GameInput) : View(context) {
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    private val density=resources.displayMetrics.density
    init { isClickable=true }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w=width.toFloat(); val h=height.toFloat(); val d=density
        paint.color=0xB0182425.toInt()
        canvas.drawRoundRect(RectF(18f*d,14f*d,250f*d,66f*d),12f*d,12f*d,paint)
        paint.color=0xFFFFFFFF.toInt(); paint.textSize=16f*d; paint.isFakeBoldText=true
        canvas.drawText("SINNAQ  ·  NÓKIS",30f*d,37f*d,paint)
        paint.textSize=11f*d; paint.isFakeBoldText=false; paint.color=0xFFD6E1D8.toInt()
        canvas.drawText(GameTelemetry.mission,30f*d,55f*d,paint)
        paint.color=0xB0182425.toInt()
        canvas.drawRoundRect(RectF(w-170f*d,14f*d,w-18f*d,66f*d),12f*d,12f*d,paint)
        paint.color=0xFFFFFFFF.toInt(); paint.textSize=14f*d; paint.isFakeBoldText=true
        canvas.drawText(if(GameTelemetry.inVehicle) "TRANSPORT" else "PIYADA",w-155f*d,37f*d,paint)
        paint.textSize=11f*d; paint.isFakeBoldText=false
        canvas.drawText("${GameTelemetry.speedKmh} km/soat",w-155f*d,55f*d,paint)
        val (mx,my)=input.joystick(); val cx=w*.18f; val cy=h*.78f; val radius=w*.105f
        paint.color=0x553A4B4B; canvas.drawCircle(cx,cy,radius,paint)
        paint.color=0x99DCE9DE.toInt(); canvas.drawCircle(cx+mx*radius*.72f,cy-my*radius*.72f,radius*.34f,paint)
        drawButton(canvas,w*.69f,h*.82f,34f*d,"SEKIR")
        drawButton(canvas,w*.88f,h*.82f,46f*d,"ÁMEL")
        drawButton(canvas,w*.88f,h*.58f,35f*d,"JÚGIR")
        paint.color=0xAA0E1718.toInt(); canvas.drawRoundRect(RectF(w*.40f,h-34f*d,w*.61f,h-10f*d),8f*d,8f*d,paint)
        paint.color=0xFFE0E8E2.toInt(); paint.textSize=9f*d
        canvas.drawText("KAMERA: OŃ TÁREPTI SÚYREŃ",w*.415f,h-18f*d,paint)
        postInvalidateOnAnimation()
    }
    private fun drawButton(canvas:Canvas,x:Float,y:Float,r:Float,label:String) {
        paint.color=0x88566A64.toInt(); canvas.drawCircle(x,y,r,paint)
        paint.color=0xFFEAF0E9.toInt(); paint.textSize=10f*density; paint.isFakeBoldText=true
        canvas.drawText(label,x-paint.measureText(label)/2f,y+4f*density,paint); paint.isFakeBoldText=false
    }
    override fun onTouchEvent(event:android.view.MotionEvent):Boolean = input.onTouchEvent(event,width,height)
}
object GameTelemetry {
    @Volatile var mission:String="Qaytish · Qalaǵa kiriw"
    @Volatile var inVehicle:Boolean=false
    @Volatile var speedKmh:Int=0
}
