package uz.sinnaq.game
import kotlin.math.hypot
import kotlin.math.min
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
class HudOverlay(context: Context, private val input: GameInput) : View(context) {
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    private val density=resources.displayMetrics.density
    private var settingsOpen=false
    init { isClickable=true }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w=width.toFloat(); val h=height.toFloat(); val d=density
        paint.color=0xB0182425.toInt()
        canvas.drawRoundRect(RectF(18f*d,14f*d,290f*d,108f*d),12f*d,12f*d,paint)
        paint.color=0xFFFFFFFF.toInt(); paint.textSize=16f*d; paint.isFakeBoldText=true
        canvas.drawText("SINNAQ  ·  NÓKIS",30f*d,37f*d,paint)
        paint.textSize=11f*d; paint.isFakeBoldText=false; paint.color=0xFFD6E1D8.toInt()
        canvas.drawText(GameTelemetry.mission,30f*d,55f*d,paint)
        paint.color=0xFFB8D6C5.toInt(); paint.textSize=9f*d
        val objectiveLength=paint.breakText(GameTelemetry.objective,true,235f*d,null)
        if(objectiveLength>0) canvas.drawText(GameTelemetry.objective.substring(0,objectiveLength),30f*d,69f*d,paint)
        paint.color=0xFFB8D6C5.toInt(); paint.textSize=9f*d
        canvas.drawText("${GameTelemetry.districtName} · ${GameTelemetry.clockLabel}",30f*d,82f*d,paint)
        paint.color=0xFF263332.toInt()
        canvas.drawRoundRect(RectF(30f*d,90f*d,230f*d,97f*d),4f*d,4f*d,paint)
        paint.color=if(GameTelemetry.health>60)0xFF57C98C.toInt() else if(GameTelemetry.health>25)0xFFFFC45C.toInt() else 0xFFE45C55.toInt()
        canvas.drawRoundRect(RectF(30f*d,90f*d,30f*d+200f*d*GameTelemetry.health/100f,97f*d),4f*d,4f*d,paint)
        paint.color=0xFFE5ECE6.toInt(); paint.textSize=8f*d
        canvas.drawText("HP ${GameTelemetry.health}",235f*d,97f*d,paint)
        paint.color=0xFF263332.toInt(); canvas.drawRoundRect(RectF(30f*d,101f*d,230f*d,106f*d),3f*d,3f*d,paint)
        paint.color=0xFF62B7E8.toInt(); canvas.drawRoundRect(RectF(30f*d,101f*d,30f*d+200f*d*(GameTelemetry.stamina/100f).coerceIn(0f,1f),106f*d),3f*d,3f*d,paint)
        drawButton(canvas,w*.51f,39f*d,27f*d,"SAQLAW")
        drawButton(canvas,w*.60f,39f*d,27f*d,"SET")
        if(GameTelemetry.notice.isNotEmpty()) { paint.color=0xFFE5ECE6.toInt(); paint.textSize=10f*d; canvas.drawText(GameTelemetry.notice,w*.43f,h-45f*d,paint) }
        paint.color=0xB0182425.toInt()
        canvas.drawRoundRect(RectF(w-170f*d,14f*d,w-18f*d,100f*d),12f*d,12f*d,paint)
        paint.color=0xFFFFFFFF.toInt(); paint.textSize=14f*d; paint.isFakeBoldText=true
        canvas.drawText(if(GameTelemetry.inVehicle) "TRANSPORT" else "PIYADA · ${GameTelemetry.stance}",w-155f*d,37f*d,paint)
        paint.textSize=11f*d; paint.isFakeBoldText=false
        canvas.drawText("${GameTelemetry.speedKmh} km/soat",w-155f*d,55f*d,paint)
        paint.color=0xFFB8D6C5.toInt(); paint.textSize=9f*d
        canvas.drawText("${GameTelemetry.clockLabel} · ${GameTelemetry.seasonLabel} · ${GameTelemetry.weatherLabel}",w-155f*d,74f*d,paint)
        paint.textSize=8f*d; canvas.drawText("${GameTelemetry.fps} FPS · ${GameTelemetry.heapMb} MB",w-155f*d,91f*d,paint)
        val (mx,my)=input.joystick(); val cx=w*.18f; val cy=h*.78f; val radius=w*.105f*GameSettings.joystickSize
        paint.color=0x553A4B4B; canvas.drawCircle(cx,cy,radius,paint)
        paint.color=0x99DCE9DE.toInt(); canvas.drawCircle(cx+mx*radius*.72f,cy-my*radius*.72f,radius*.34f,paint)
        drawMiniMap(canvas,w-82f*d,153f*d,58f*d)
        if(GameTelemetry.choicePrompt.isNotEmpty()) drawChoicePanel(canvas,w,h,d)
        if(GameTelemetry.dialogueVisible) drawDialoguePanel(canvas,w,h,d)
        else if(GameTelemetry.missionPrompt.isNotEmpty()) drawMissionPrompt(canvas,w,h,d)
        if(GameTelemetry.inVehicle) {
            drawButton(canvas,w*.69f,h*.82f,39f*d,"TORMOZ")
            drawButton(canvas,w*.88f,h*.82f,43f*d,"GAZ")
            drawButton(canvas,w*.69f,h*.58f,35f*d,"EL TORMOZ")
            drawButton(canvas,w*.88f,h*.58f,35f*d,"SHIǴIW")
        } else {
            drawButton(canvas,w*.69f,h*.82f,35f*d,"SEKIR")
            drawButton(canvas,w*.88f,h*.82f,43f*d,"ÁMEL")
            drawButton(canvas,w*.61f,h*.58f,34f*d,"EGIL")
            drawButton(canvas,w*.70f,h*.58f,35f*d,"UR")
            drawButton(canvas,w*.88f,h*.58f,38f*d,"JÚGIR")
        }
        paint.color=0xAA0E1718.toInt(); canvas.drawRoundRect(RectF(w*.38f,h-34f*d,w*.63f,h-10f*d),8f*d,8f*d,paint)
        paint.color=0xFFE0E8E2.toInt(); paint.textSize=9f*d
        canvas.drawText("KAMERA: OŃ JAQTA SÚYREŃ",w*.397f,h-18f*d,paint)
        if(settingsOpen) drawSettingsPanel(canvas,w,h,d)
        postInvalidateOnAnimation()
    }
    private fun drawDialoguePanel(canvas:Canvas,w:Float,h:Float,d:Float) {
        val left=w*.30f; val top=h*.56f; val right=w*.75f; val bottom=h*.77f
        paint.color=0xE51A2627.toInt()
        canvas.drawRoundRect(RectF(left,top,right,bottom),14f*d,14f*d,paint)
        paint.color=0xFF8DE0C2.toInt(); paint.textSize=12f*d; paint.isFakeBoldText=true
        canvas.drawText(GameTelemetry.dialogueSpeaker,left+16f*d,top+24f*d,paint)
        paint.color=0xFFF1F4EF.toInt(); paint.textSize=11f*d; paint.isFakeBoldText=false
        drawWrappedText(canvas,GameTelemetry.dialogueText,left+16f*d,top+47f*d,right-left-32f*d,15f*d,3)
        paint.color=0xFF9EB6AA.toInt(); paint.textSize=8f*d
        canvas.drawText("ÁMEL: DAWAM ETIW",left+16f*d,bottom-10f*d,paint)
    }
    private fun drawMissionPrompt(canvas:Canvas,w:Float,h:Float,d:Float) {
        val left=w*.31f; val top=h*.60f; val right=w*.70f; val bottom=h*.67f
        paint.color=0xD91A2627.toInt()
        canvas.drawRoundRect(RectF(left,top,right,bottom),10f*d,10f*d,paint)
        paint.color=0xFFFFFFFF.toInt(); paint.textSize=10f*d; paint.isFakeBoldText=true
        val count=paint.breakText(GameTelemetry.missionPrompt,true,right-left-24f*d,null)
        if(count>0) canvas.drawText(GameTelemetry.missionPrompt.substring(0,count),left+12f*d,top+22f*d,paint)
        paint.isFakeBoldText=false
    }
    private fun drawWrappedText(canvas:Canvas,text:String,x:Float,y:Float,maxWidth:Float,lineHeight:Float,maxLines:Int) {
        var start=0
        var line=0
        while(start<text.length && line<maxLines) {
            val count=paint.breakText(text,start,text.length,true,maxWidth,null).coerceAtLeast(1)
            var end=(start+count).coerceAtMost(text.length)
            if(end<text.length) {
                val space=text.lastIndexOf(' ',end)
                if(space>start) end=space
            }
            canvas.drawText(text.substring(start,end).trim(),x,y+line*lineHeight,paint)
            start=end
            while(start<text.length && text[start].isWhitespace()) start++
            line++
        }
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
        val targetDx=GameTelemetry.targetX-GameTelemetry.playerX
        val targetDz=GameTelemetry.targetZ-GameTelemetry.playerZ
        val targetDistance=hypot(targetDx,targetDz)
        if(targetDistance>1f) {
            val targetScale=min(radius/targetDistance,.14f*density)
            val tx=cx+targetDx*targetScale
            val ty=cy+targetDz*targetScale
            paint.color=0xFFE6C78E.toInt()
            paint.strokeWidth=2f*density
            paint.style=Paint.Style.STROKE
            canvas.drawLine(cx,cy,tx,ty,paint)
            paint.style=Paint.Style.FILL
            canvas.drawCircle(tx,ty,5f*density,paint)
        }
        paint.color=0xFFFFFFFF.toInt()
        canvas.drawCircle(cx,cy,4f*density,paint)
        canvas.restoreToCount(save)
        paint.color=0xFFE5ECE6.toInt()
        paint.textSize=9f*density
        canvas.drawText(GameTelemetry.routeMode,cx-10f*density,cy+radius+13f*density,paint)
    }
    private fun drawButton(canvas:Canvas,x:Float,y:Float,r:Float,label:String) {
        paint.color=0x88566A64.toInt(); canvas.drawCircle(x,y,r,paint)
        paint.color=0xFFEAF0E9.toInt(); paint.textSize=10f*density; paint.isFakeBoldText=true
        canvas.drawText(label,x-paint.measureText(label)/2f,y+4f*density,paint); paint.isFakeBoldText=false
    }
    private fun drawSettingsPanel(canvas:Canvas,w:Float,h:Float,d:Float) {
        paint.color=0xCC050A0B.toInt()
        canvas.drawRect(0f,0f,w,h,paint)
        val left=w*.29f; val top=h*.13f; val right=w*.71f; val bottom=h*.88f
        paint.color=0xF01A2828.toInt()
        canvas.drawRoundRect(RectF(left,top,right,bottom),18f*d,18f*d,paint)
        paint.color=0xFF8DE0C2.toInt(); paint.textSize=17f*d; paint.isFakeBoldText=true
        canvas.drawText("O'YIN SOZLAMALARI",left+22f*d,top+32f*d,paint)
        paint.isFakeBoldText=false; paint.textSize=11f*d; paint.color=0xFFEAF0E9.toInt()
        val rows=listOf(
            "Kamera sezgirligi: ${"%.1f".format(GameSettings.lookSensitivity)}   [ − / + ]",
            "Kamera Y teskari: ${if(GameSettings.invertCameraY) "ON" else "OFF"}",
            "Vibratsiya: ${if(GameSettings.vibrationEnabled) "ON" else "OFF"}",
            "Avto-saqlash: ${if(GameSettings.autoSaveEnabled) "ON" else "OFF"}",
            "Joystick o'lchami: ${"%.1f".format(GameSettings.joystickSize)}   [ − / + ]",
            "Kamera masofasi: ${"%.1f".format(GameSettings.cameraDistance)}   [ − / + ]"
        )
        rows.forEachIndexed { i,label ->
            val y=top+(75f+i*34f)*d
            paint.color=0xFF263A38.toInt()
            canvas.drawRoundRect(RectF(left+12f*d,y-19f*d,right-12f*d,y+8f*d),7f*d,7f*d,paint)
            paint.color=0xFFEAF0E9.toInt()
            canvas.drawText(label,left+23f*d,y,paint)
        }
        paint.color=0xFF8DE0C2.toInt(); paint.textSize=10f*d; paint.isFakeBoldText=true
        canvas.drawText("YOPISH",right-70f*d,bottom-16f*d,paint)
        paint.isFakeBoldText=false
    }
    override fun onTouchEvent(event:android.view.MotionEvent):Boolean {
        if(event.actionMasked!=android.view.MotionEvent.ACTION_DOWN) {
            if(settingsOpen) return true
            return input.onTouchEvent(event,width,height)
        }
        val x=event.x; val y=event.y; val w=width.toFloat(); val h=height.toFloat(); val d=density
        if(settingsOpen) {
            val top=h*.13f
            val row=((y-top-55f*d)/(34f*d)).toInt()
            when(row) {
                0 -> if(x<w*.50f) GameSettings.adjustSensitivity(context,-.4f) else GameSettings.adjustSensitivity(context,.4f)
                1 -> GameSettings.toggleInvertY(context)
                2 -> GameSettings.toggleVibration(context)
                3 -> GameSettings.toggleAutoSave(context)
                4 -> if(x<w*.50f) GameSettings.adjustJoystick(context,-.1f) else GameSettings.adjustJoystick(context,.1f)
                5 -> if(x<w*.50f) GameSettings.adjustCameraDistance(context,-.5f) else GameSettings.adjustCameraDistance(context,.5f)
                else -> settingsOpen=false
            }
            invalidate()
            return true
        }
        if(x>w*.565f && x<w*.635f && y<62f*d) {
            settingsOpen=true; invalidate(); return true
        }
        if(GameSettings.vibrationEnabled && x>w*.55f && y>h*.43f) performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
        return input.onTouchEvent(event,width,height)
    }
}
object GameTelemetry {
    @Volatile var mission:String="Qaytish · Qalaǵa kiriw"
    @Volatile var inVehicle:Boolean=false
    @Volatile var stance:String="TIK"
    @Volatile var clockLabel:String="00:00"
    @Volatile var seasonLabel:String="Qıs"
    @Volatile var weatherLabel:String="ASHIQ"
    @Volatile var stamina:Float=100f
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
    @Volatile var dialogueVisible:Boolean = false
    @Volatile var dialogueSpeaker:String = ""
    @Volatile var dialogueText:String = ""
    @Volatile var missionPrompt:String = ""
    @Volatile var missionPoiCount:Int = 0
    @Volatile var missionTargetDistrict:String = ""
    @Volatile var targetX:Float = 0f
    @Volatile var targetZ:Float = 0f
    @Volatile var routeDistanceMeters:Float = 0f
    @Volatile var routeMode:String = "DIR"
    @Volatile var fps:Int = 0
    @Volatile var heapMb:Int = 0
    @Volatile var frameTimeMs:Float = 0f
    @Volatile var maxFrameTimeMs:Float = 0f
    @Volatile var worldLoadMs:Float = 0f
    @Volatile var streamReadMs:Float = 0f
}
