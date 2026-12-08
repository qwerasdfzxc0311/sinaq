package uz.sinnaq.game
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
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
        canvas.drawRoundRect(RectF(18f*d,14f*d,270f*d,96f*d),12f*d,12f*d,paint)
        paint.color=0xFFFFFFFF.toInt(); paint.textSize=16f*d; paint.isFakeBoldText=true
        canvas.drawText("SINNAQ  ·  NÓKIS",30f*d,37f*d,paint)
        paint.textSize=11f*d; paint.isFakeBoldText=false; paint.color=0xFFD6E1D8.toInt()
        canvas.drawText(GameTelemetry.mission,30f*d,55f*d,paint)
        paint.color=0xFFB8D6C5.toInt(); paint.textSize=10f*d
        canvas.drawText(GameTelemetry.districtName,30f*d,69f*d,paint)
        paint.color=0xFF263332.toInt()
        canvas.drawRoundRect(RectF(30f*d,77f*d,230f*d,84f*d),4f*d,4f*d,paint)
        paint.color=if(GameTelemetry.health>60)0xFF57C98C.toInt() else if(GameTelemetry.health>25)0xFFFFC45C.toInt() else 0xFFE45C55.toInt()
        canvas.drawRoundRect(RectF(30f*d,77f*d,30f*d+200f*d*GameTelemetry.health/100f,84f*d),4f*d,4f*d,paint)
        paint.color=0xFFE5ECE6.toInt(); paint.textSize=8f*d
        canvas.drawText("HP ${GameTelemetry.health}",235f*d,84f*d,paint)
        drawButton(canvas,w*.51f,39f*d,27f*d,"SAQLAW")
        if(GameTelemetry.notice.isNotEmpty()) { paint.color=0xFFE5ECE6.toInt(); paint.textSize=10f*d; canvas.drawText(GameTelemetry.notice,w*.43f,h-45f*d,paint) }
        paint.color=0xB0182425.toInt()
        canvas.drawRoundRect(RectF(w-170f*d,14f*d,w-18f*d,66f*d),12f*d,12f*d,paint)
        paint.color=0xFFFFFFFF.toInt(); paint.textSize=14f*d; paint.isFakeBoldText=true
        canvas.drawText(if(GameTelemetry.inVehicle) "TRANSPORT" else "PIYADA",w-155f*d,37f*d,paint)
        paint.textSize=11f*d; paint.isFakeBoldText=false
        canvas.drawText("${GameTelemetry.speedKmh} km/soat",w-155f*d,55f*d,paint)
        val (mx,my)=input.joystick(); val cx=w*.18f; val cy=h*.78f; val radius=w*.105f
        paint.color=0x553A4B4B; canvas.drawCircle(cx,cy,radius,paint)
        paint.color=0x99DCE9DE.toInt(); canvas.drawCircle(cx+mx*radius*.72f,cy-my*radius*.72f,radius*.34f,paint)
        drawMiniMap(canvas,w-82f*d,153f*d,58f*d)
        if(GameTelemetry.choicePrompt.isNotEmpty()) drawChoicePanel(canvas,w,h,d)
        drawButton(canvas,w*.69f,h*.82f,34f*d,if(GameTelemetry.inVehicle) "TORMOZ" else "SEKIR")
        drawButton(canvas,w*.88f,h*.82f,46f*d,"ÁMEL")
        drawButton(canvas,w*.70f,h*.58f,35f*d,"UR")
        drawButton(canvas,w*.88f,h*.58f,35f*d,"JÚGIR")
        paint.color=0xAA0E1718.toInt(); canvas.drawRoundRect(RectF(w*.40f,h-34f*d,w*.61f,h-10f*d),8f*d,8f*d,paint)
        paint.color=0xFFE0E8E2.toInt(); paint.textSize=9f*d
        canvas.drawText("KAMERA: OŃ TÁREPTI SÚYREŃ",w*.415f,h-18f*d,paint)
        postInvalidateOnAnimation()
    }
    private fun drawChoicePanel(canvas:Canvas,w:Float,h:Float,d:Float) {
        paint.color=0xE51A2627.toInt()
        canvas.drawRoundRect(RectF(w*.25f,h*.27f,w*.75f,h*.48f),14f*d,14f*d,paint)
        paint.color=0xFFFFFFFF.toInt(); paint.textSize=14f*d; paint.isFakeBoldText=true
        canvas.drawText(GameTelemetry.choicePrompt,w*.29f,h*.32f,paint)
        paint.textSize=11f*d; paint.isFakeBoldText=false
        canvas.drawText("UR: ${GameTelemetry.choiceA}",w*.29f,h*.38f,paint)
        canvas.drawText("ÁMEL: ${GameTelemetry.choiceB}",w*.29f,h*.44f,paint)
    }
    private fun drawMiniMap(canvas:Canvas,cx:Float,cy:Float,radius:Float) {
        val save=canvas.save()
        val clip=Path().apply { addCircle(cx,cy,radius,Path.Direction.CW) }
        canvas.clipPath(clip)
        paint.color=0xDD101A1B.toInt()
        canvas.drawCircle(cx,cy,radius,paint)
        paint.color=0x557E9A8E
        paint.strokeWidth=1f*density
        canvas.drawLine(cx-radius,cy,cx+radius,cy,paint)
        canvas.drawLine(cx,cy-radius,cx,cy+radius,paint)
        val scale=.14f*density
        val route=GameTelemetry.routePoints
        if(route.size>1) {
            val path=Path()
            route.forEachIndexed { index,p ->
                val x=cx+(p.x-GameTelemetry.playerX)*scale
                val y=cy+(p.z-GameTelemetry.playerZ)*scale
                if(index==0) path.moveTo(x,y) else path.lineTo(x,y)
            }
            paint.color=0xFF55E4C0.toInt()
            paint.strokeWidth=3f*density
            paint.style=Paint.Style.STROKE
            canvas.drawPath(path,paint)
            paint.style=Paint.Style.FILL
        }
        paint.color=0xFFFFFFFF.toInt()
        canvas.drawCircle(cx,cy,4f*density,paint)
        canvas.restoreToCount(save)
        paint.color=0xFFE5ECE6.toInt()
        paint.textSize=9f*density
        canvas.drawText("GPS",cx-9f*density,cy+radius+13f*density,paint)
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
    @Volatile var playerX:Float=0f
    @Volatile var playerZ:Float=0f
    @Volatile var routePoints:List<RoadPoint> = emptyList()
    @Volatile var notice:String = ""
    @Volatile var worldLoaded:Boolean = false
    @Volatile var loadedRoads:Int = 0
    @Volatile var loadedBuildings:Int = 0
    @Volatile var health:Int = 100
    @Volatile var objective:String = ""
    @Volatile var choicePrompt:String = ""
    @Volatile var choiceA:String = ""
    @Volatile var choiceB:String = ""
    @Volatile var availableWorldChunks:Int = 0
    @Volatile var loadedWorldChunks:Int = 0
    @Volatile var failedWorldChunks:Int = 0
    @Volatile var districtName:String = "Qoraqalpog‘iston"
    @Volatile var districtCount:Int = 0
}
