package uz.sinnaq.game
import kotlin.math.hypot
import kotlin.math.min
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.atan2
import kotlin.math.PI
import android.view.View
class HudOverlay(context: Context, private val input: GameInput) : View(context) {
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    private val density=resources.displayMetrics.density
    private var settingsOpen=false
    private var spacePanelOpen=false
    private var spacePanelMode=0
    private var globeRotation=atan2(GlobeProjection.toSphere(WorldProjection.ORIGIN_LAT,WorldProjection.ORIGIN_LON)!!.x,GlobeProjection.toSphere(WorldProjection.ORIGIN_LAT,WorldProjection.ORIGIN_LON)!!.z)
    private var lastGlobeTouchX=0f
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
        drawButton(canvas,w*.70f,39f*d,27f*d,"KOINOT")
        if(GameTelemetry.notice.isNotEmpty()) { paint.color=0xFFE5ECE6.toInt(); paint.textSize=10f*d; canvas.drawText(GameTelemetry.notice,w*.43f,h-45f*d,paint) }
        paint.color=0xB0182425.toInt()
        canvas.drawRoundRect(RectF(w-170f*d,14f*d,w-18f*d,112f*d),12f*d,12f*d,paint)
        paint.color=0xFFFFFFFF.toInt(); paint.textSize=14f*d; paint.isFakeBoldText=true
        canvas.drawText(if(GameTelemetry.inVehicle) "TRANSPORT" else "PIYADA · ${GameTelemetry.stance}",w-155f*d,37f*d,paint)
        paint.textSize=11f*d; paint.isFakeBoldText=false
        canvas.drawText("${GameTelemetry.speedKmh} km/soat",w-155f*d,55f*d,paint)
        paint.color=0xFFB8D6C5.toInt(); paint.textSize=9f*d
        canvas.drawText("${GameTelemetry.clockLabel} · ${GameTelemetry.seasonLabel} · ${GameTelemetry.weatherLabel}",w-155f*d,74f*d,paint)
        paint.textSize=9f*d
        val wanted=GameTelemetry.wantedLevel
        paint.color=if(wanted>0)0xFFFFB36B.toInt() else 0xFFB8D6C5.toInt()
        canvas.drawText(if(wanted>0)"POLIS: ${"★".repeat(wanted.coerceIn(1,5))}" else "POLIS: TINISH",w-155f*d,91f*d,paint)
        paint.color=0xFFE5ECE6.toInt(); paint.textSize=8f*d
        canvas.drawText("${GameTelemetry.fps} FPS · ${GameTelemetry.heapMb} MB",w-155f*d,106f*d,paint)
        val (mx,my)=input.joystick(); val cx=w*.18f; val cy=h*.78f; val radius=w*.105f*GameSettings.joystickSize
        paint.color=0x553A4B4B; canvas.drawCircle(cx,cy,radius,paint)
        paint.color=0x99DCE9DE.toInt(); canvas.drawCircle(cx+mx*radius*.72f,cy-my*radius*.72f,radius*.34f,paint)
        drawMiniMap(canvas,w-82f*d,153f*d,58f*d)
        if(!settingsOpen && !spacePanelOpen) drawWeatherEffects(canvas,w,h,d)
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
        if(settingsOpen) drawSettingsPanel(canvas,w,h,d) else if(spacePanelOpen) drawSpacePanel(canvas,w,h,d)
        if(!settingsOpen && !spacePanelOpen) postInvalidateOnAnimation()
    }
    private fun drawWeatherEffects(canvas:Canvas,w:Float,h:Float,d:Float) {
        val weather=GameTelemetry.weatherLabel
        if(weather!="QAR" && weather!="JAŃBIR" && weather!="BORAN") return
        val phase=GameTelemetry.weatherAnimationSeconds
        val count=if(weather=="QAR")34 else if(weather=="JAŃBIR")52 else 24
        paint.style=Paint.Style.STROKE
        for(i in 0 until count) {
            val seed=i.toFloat()
            val x=((seed*97f+phase*(if(weather=="QAR")18f else 95f))%w)
            val y=((seed*53f+phase*(if(weather=="QAR")42f else 310f))%h)
            when(weather) {
                "QAR" -> {
                    paint.style=Paint.Style.FILL; paint.color=0xBFEAF5FF.toInt()
                    canvas.drawCircle(x,y,(1.0f+(i%3)*.45f)*d,paint)
                }
                "JAŃBIR" -> {
                    paint.style=Paint.Style.STROKE; paint.strokeWidth=1.2f*d; paint.color=0x997CC6E8.toInt()
                    canvas.drawLine(x,y,x-3f*d,y+10f*d,paint)
                }
                else -> {
                    paint.style=Paint.Style.STROKE; paint.strokeWidth=1.4f*d; paint.color=0x667B8A8C.toInt()
                    canvas.drawLine(x,y,x-8f*d,y+1.5f*d,paint)
                }
            }
        }
        paint.style=Paint.Style.FILL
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
    private fun drawSpacePanel(canvas:Canvas,w:Float,h:Float,d:Float) {
        if(spacePanelMode==1) { drawGlobePanel(canvas,w,h,d); return }
        paint.color=0xE8050A14.toInt(); canvas.drawRect(0f,0f,w,h,paint)
        val left=w*.09f; val right=w*.91f; val top=h*.08f; val bottom=h*.92f
        paint.color=0xF0192638.toInt(); canvas.drawRoundRect(RectF(left,top,right,bottom),18f*d,18f*d,paint)
        paint.color=0xFFE8F1FF.toInt(); paint.textSize=17f*d; paint.isFakeBoldText=true
        canvas.drawText("QUYOSH SISTEMASI",left+20f*d,top+31f*d,paint)
        paint.textSize=10f*d; canvas.drawText("YER",right-42f*d,top+31f*d,paint)
        paint.textSize=9f*d; paint.isFakeBoldText=false; paint.color=0xFF9FB6D1.toInt()
        canvas.drawText("Sxematik orbital ko'rinish · 1 sutka = 24 daqiqa · bosib yopish",left+20f*d,top+48f*d,paint)
        val cx=w*.5f; val cy=h*.43f; val maxR=min(w*.34f,h*.29f).toDouble()
        paint.style=Paint.Style.STROKE; paint.strokeWidth=1f*d; paint.color=0x553D6387
        SolarSystem.bodies().forEach { body ->
            val radius=(kotlin.math.ln(1.0+body.orbitRadiusAu)/kotlin.math.ln(31.11)*maxR).toFloat()
            canvas.drawCircle(cx,cy,radius,paint)
        }
        paint.style=Paint.Style.FILL
        paint.color=0xFFFFC857.toInt(); canvas.drawCircle(cx,cy,6f*d,paint)
        val day=GameTelemetry.orbitDay
        SolarSystem.bodies().forEach { body ->
            val pos=SolarSystem.position(body,day)
            val scale=(maxR/kotlin.math.ln(31.11)).toFloat()
            val actualRadius=kotlin.math.sqrt(pos.xAu*pos.xAu+pos.yAu*pos.yAu+pos.zAu*pos.zAu)
            val radius=(kotlin.math.ln(1.0+actualRadius)*scale).toFloat()
            val angle=kotlin.math.atan2(pos.zAu,pos.xAu).toFloat()
            val px=cx+kotlin.math.cos(angle)*radius
            val py=cy+kotlin.math.sin(angle)*radius-pos.yAu.toFloat()*scale*.35f
            paint.color=when(body.id) {
                "mercury"->0xFFB9B2A8.toInt(); "venus"->0xFFE4B36C.toInt()
                "earth"->0xFF48A9E8.toInt(); "mars"->0xFFCB684D.toInt()
                "jupiter"->0xFFD5B18C.toInt(); "saturn"->0xFFE7D49A.toInt()
                "uranus"->0xFF82D6D0.toInt(); else->0xFF5686DA.toInt()
            }
            canvas.drawCircle(px,py,if(body.id=="earth")4f*d else 3f*d,paint)
            if(body.id=="earth") {
                paint.color=0xFFB7E8FF.toInt(); paint.textSize=8f*d
                canvas.drawText("Yer",px+5f*d,py-4f*d,paint)
            }
        }
        paint.color=0xFFEAF0F9.toInt(); paint.textSize=9f*d
        val names=listOf("Merkuriy","Venera","Yer","Mars","Yupiter","Saturn","Uran","Neptun")
        names.forEachIndexed { index,name ->
            val col=index%2; val row=index/2
            val x=left+22f*d+col*(right-left)*.49f
            val y=top+((h*.60f)+row*18f*d)
            paint.color=0xFFB8D6E8.toInt(); canvas.drawCircle(x,y-3f*d,3f*d,paint)
            paint.color=0xFFEAF0F9.toInt(); canvas.drawText(name,x+9f*d,y,paint)
        }
        paint.color=0xFFFFD98B.toInt(); paint.textSize=9f*d
        canvas.drawText("Ay fazası: ${(GameTelemetry.moonIllumination*100f).toInt()}%   ·   Ay: 3 kún   ·   Mars: 210 kún   ·   Yupiter: 5 jıl",left+20f*d,bottom-18f*d,paint)
    }
    private fun drawGlobePanel(canvas:Canvas,w:Float,h:Float,d:Float) {
        paint.color=0xE8050A14.toInt(); canvas.drawRect(0f,0f,w,h,paint)
        val left=w*.09f; val right=w*.91f; val top=h*.08f; val bottom=h*.92f
        paint.color=0xF0192638.toInt(); canvas.drawRoundRect(RectF(left,top,right,bottom),18f*d,18f*d,paint)
        paint.color=0xFFE8F1FF.toInt(); paint.textSize=17f*d; paint.isFakeBoldText=true
        canvas.drawText("YER GLOBUSI",left+20f*d,top+31f*d,paint)
        paint.textSize=10f*d; canvas.drawText("QUYOSH",right-65f*d,top+31f*d,paint)
        paint.textSize=9f*d; paint.isFakeBoldText=false; paint.color=0xFF9FB6D1.toInt()
        canvas.drawText("Sferik koordinatalar · sudrab aylantiriń · batafsil xarita: Qoraqalpog'iston",left+20f*d,top+48f*d,paint)
        val cx=w*.5f; val cy=h*.49f; val radius=min(w*.27f,h*.32f)
        paint.shader=RadialGradient(cx-radius*.28f,cy-radius*.32f,radius*1.45f,intArrayOf(0xFF397CA2.toInt(),0xFF143451.toInt(),0xFF071725.toInt()),null,Shader.TileMode.CLAMP)
        canvas.drawCircle(cx,cy,radius,paint)
        paint.shader=null
        val path=Path()
        paint.style=Paint.Style.STROKE; paint.strokeWidth=1f*d; paint.color=0x6689B9D4
        val latitudes=listOf(-60.0,-30.0,0.0,30.0,60.0)
        latitudes.forEach { lat ->
            path.reset(); var drawing=false
            for(lon in -180..180 step 8) {
                val point=GlobeProjection.toSphere(lat,lon.toDouble())!!
                val rotated=GlobeProjection.rotate(point,globeRotation)
                if(rotated.z>0.0) {
                    val px=cx+(rotated.x/GlobeProjection.EARTH_MEAN_RADIUS_KM*radius).toFloat()
                    val py=cy-(rotated.y/GlobeProjection.EARTH_MEAN_RADIUS_KM*radius).toFloat()
                    if(!drawing) { path.moveTo(px,py); drawing=true } else path.lineTo(px,py)
                } else drawing=false
            }
            canvas.drawPath(path,paint)
        }
        for(lon in -150..180 step 30) {
            path.reset(); var drawing=false
            for(lat in -88..88 step 4) {
                val point=GlobeProjection.toSphere(lat.toDouble(),lon.toDouble())!!
                val rotated=GlobeProjection.rotate(point,globeRotation)
                if(rotated.z>0.0) {
                    val px=cx+(rotated.x/GlobeProjection.EARTH_MEAN_RADIUS_KM*radius).toFloat()
                    val py=cy-(rotated.y/GlobeProjection.EARTH_MEAN_RADIUS_KM*radius).toFloat()
                    if(!drawing) { path.moveTo(px,py); drawing=true } else path.lineTo(px,py)
                } else drawing=false
            }
            canvas.drawPath(path,paint)
        }
        paint.style=Paint.Style.FILL
        val qp=GlobeProjection.toSphere(WorldProjection.ORIGIN_LAT,WorldProjection.ORIGIN_LON)!!
        val qpr=GlobeProjection.rotate(qp,globeRotation)
        if(qpr.z>0.0) {
            val qx=cx+(qpr.x/GlobeProjection.EARTH_MEAN_RADIUS_KM*radius).toFloat()
            val qy=cy-(qpr.y/GlobeProjection.EARTH_MEAN_RADIUS_KM*radius).toFloat()
            paint.color=0xFFFFD66B.toInt(); canvas.drawCircle(qx,qy,5f*d,paint)
            paint.color=0xFFFFE7A5.toInt(); paint.textSize=9f*d
            canvas.drawText("Qoraqalpog'iston",qx+8f*d,qy-7f*d,paint)
        }
        paint.color=0xFFEAF0F9.toInt(); paint.textSize=9f*d
        canvas.drawText("Yer aylanishi: ${GameTelemetry.clockLabel}   ·   1 sutka = 24 daqiqa",left+20f*d,bottom-35f*d,paint)
        paint.color=0xFFFFD98B.toInt()
        canvas.drawText("Boshqa qit'alarning batafsil xarita ma'lumotlari hali ulanmagan",left+20f*d,bottom-18f*d,paint)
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
            "Kamera masofasi: ${"%.1f".format(GameSettings.cameraDistance)}   [ − / + ]",
            "Grafika sifati: ${GameSettings.graphicsQualityLabel()}   [ CHANGE ]"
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
        if(spacePanelOpen && event.actionMasked==android.view.MotionEvent.ACTION_MOVE && spacePanelMode==1) {
            val current=event.x; globeRotation+=(current-lastGlobeTouchX)/width.toFloat()*2f*PI.toFloat(); lastGlobeTouchX=current; invalidate(); return true
        }
        if(event.actionMasked!=android.view.MotionEvent.ACTION_DOWN) {
            if(spacePanelOpen || settingsOpen) return true
            return input.onTouchEvent(event,width,height)
        }
        val x=event.x; val y=event.y; val w=width.toFloat(); val h=height.toFloat(); val d=density
        if(spacePanelOpen) {
            if(y<h*.20f && x>w*.68f) { spacePanelMode=1-spacePanelMode; lastGlobeTouchX=x; invalidate(); return true }
            spacePanelOpen=false; invalidate(); return true
        }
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
                6 -> GameSettings.cycleGraphicsQuality(context)
                else -> settingsOpen=false
            }
            invalidate()
            return true
        }
        if(x>w*.565f && x<w*.635f && y<62f*d) {
            settingsOpen=true; spacePanelOpen=false; invalidate(); return true
        }
        if(x>w*.665f && x<w*.735f && y<62f*d) {
            spacePanelOpen=true; spacePanelMode=0; invalidate(); return true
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
    @Volatile var orbitDay:Double=0.0
    @Volatile var moonIllumination:Float=0f
    @Volatile var weatherAnimationSeconds:Float=0f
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
    @Volatile var wantedLevel:Int = 0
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
