package uz.sinnaq.game
import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import org.json.JSONArray
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private data class TerrainChunk(val minX:Float,val minZ:Float,val spacing:Float,val heights:IntArray,val width:Int,val height:Int,val nodata:Int)
private data class Pedestrian(
    var x:Float,var z:Float,val originX:Float,val originZ:Float,val phase:Float,
    var heading:Float,var stateTimer:Float,val speed:Float,val kind:String,var panicSeconds:Float=0f,
    var lodAccumulator:Float=0f,var walkPath:List<RoadPoint> = emptyList(),
    var walkWaypoint:Int=0,var walkDirection:Int=1
)
private data class PoliceOfficer(var x:Float,var z:Float,var heading:Float,val phase:Float,val speed:Float)
private data class PoliceVehicle(var state:PoliceVehicleState,val speed:Float)
private data class Hostile(var x:Float,var z:Float,val phase:Float,var health:Int=100)
private data class StreetLamp(val x:Float,val z:Float,val yaw:Float)
private data class AmbientTrafficCar(val path:List<RoadPoint>,var segment:Int,var progress:Float,val speed:Float,var direction:Int,var x:Float,var z:Float,var yaw:Float)
private data class PendingRouteResult(val start:RoadPoint,val target:RoadPoint,val route:RoadRoute?)
private data class PendingWorldGeometry(
    val terrain:FloatBuffer,val roads:FloatBuffer,val buildings:FloatBuffer,
    val roofs:FloatBuffer,val facades:FloatBuffer,val water:FloatBuffer,
    val waterAreas:FloatBuffer,val districtBoundaries:FloatBuffer,
    val parsedChunks:Int,val failedChunks:Int,val loadMs:Float
)
private data class PendingChunkLoad(val ids:Set<String>,val sources:List<Pair<String,String?>>)
private data class PendingWorldBootstrap(
    val index:WorldChunkIndex,
    val districts:DistrictBoundaryIndex,
    val places:List<MissionPoi>,
    val chunks:PendingChunkLoad
)

class GameRenderer(private val context:Context,private val input:GameInput):GLSurfaceView.Renderer {
    private var program=0; private var positionAttribute=0; private var shadeAttribute=0; private var mvpUniform=0; private var colorUniform=0
    private var ambientLight=1f
    private var cubeVbo=0; private var sphereVbo=0; private var sphereVertexCount=0; private var terrainVbo=0; private var roadVbo=0
    private var buildingVbo=0; private var roofVbo=0; private var facadeVbo=0; private var waterVbo=0; private var weatherVbo=0; private var waterAreaVbo=0; private var districtBoundaryVbo=0; private var routeVbo=0
    private var terrainCount=0; private var roadCount=0; private var buildingCount=0; private var roofCount=0; private var facadeCount=0; private var waterCount=0; private var waterAreaCount=0; private var districtBoundaryCount=0; private var routeCount=0
    private val projection=FloatArray(16); private val view=FloatArray(16); private val viewProjection=FloatArray(16)
    private val model=FloatArray(16); private val mvp=FloatArray(16)
    private val saveStore=GameSaveStore(context)
    private val worldDataStore=WorldDataStore(context)
    private var worldChunkIndex:WorldChunkIndex?=null
    private var districtIndex:DistrictBoundaryIndex?=null
    private var lastDistrictAt=-10f
    private var loadedChunkIds:Set<String> = emptySet()
    private var lastStreamX=Float.NaN; private var lastStreamZ=Float.NaN; private var lastStreamCheck=-10f
    private var saveElapsed=0f
    private var worldTimeSeconds=WorldClock.GAME_SECONDS_PER_DAY*100.0
    private val terrainChunks=mutableListOf<TerrainChunk>(); private val buildingIndex=BuildingSpatialIndex()
    private val pedestrians=mutableListOf<Pedestrian>(); private val hostiles=mutableListOf<Hostile>(); private val roadGraph=RoadGraph(); private val roadPaths=mutableListOf<List<RoadPoint>>()
    private val ambientTraffic=mutableListOf<AmbientTrafficCar>(); private var lastTrafficRefresh=-10f
    private var policeState=PoliceState(); private val policeOfficers=mutableListOf<PoliceOfficer>()
    private var policeVehicle:PoliceVehicle?=null
    private var lastPoliceLosCheck=-10f; private var policeHasLineOfSight=false; private var arrestResetSeconds=0f
    private val streetLampCache=mutableListOf<StreetLamp>(); private var lastStreetLampRefresh=-10f
    private val weatherBuffer=ByteBuffer.allocateDirect(96*6*4).order(ByteOrder.nativeOrder()).asFloatBuffer()
    private var lastRouteAt=-10f
    private val routeExecutor=Executors.newSingleThreadExecutor { task -> Thread(task,"SINNAQ-RoadRoute").apply { isDaemon=true } }
    private val pendingRouteResult=AtomicReference<PendingRouteResult?>(null)
    @Volatile private var routeRequestPending=false
    private var player=MotionState(-43f,65f,0f); private var cameraYaw=0f; private var cameraPitch=.10f
    private var verticalVelocity=0f; private var verticalOffset=0f; private var grounded=true; private var inVehicle=false; private var playerCrouched=false; private var stamina=StaminaState(); private var sprinting=false
    private var vehicleX=0f; private var vehicleZ=56.38f; private var vehicleYaw=0f; private var vehicleSpeed=0f
    private var missionIndex=0; private var playerHealth=100; private var lastMeleeAt=-10f; private var lastPlayerDamageAt=-10f; private var elapsed=0f; private var lastFrameNanos=0L
    private var surfaceWidth=1; private var surfaceHeight=1
    private var fpsWindowSeconds=0f; private var fpsWindowFrames=0
    private val missionPois=mutableListOf<MissionPoi>(); private val visitedMissionPoiIds=mutableSetOf<String>()
    private var globalMissionPois:List<MissionPoi> = emptyList()
    @Volatile private var streamLoading=false
    @Volatile private var pendingChunkLoad:PendingChunkLoad?=null
    @Volatile private var pendingWorldBootstrap:PendingWorldBootstrap?=null
    @Volatile private var worldBootstrapLoading=false
    @Volatile private var worldBootstrapError:String?=null
    @Volatile private var worldBuildRunning=false
    @Volatile private var worldBuildError:String?=null
    @Volatile private var pendingWorldGeometry:PendingWorldGeometry?=null
    private var lastStreamTargetId:String?=null
    private val storyFlags=mutableSetOf<String>()
    private var missionTarget=WorldProjection.LocalPoint(-280f,115f)
    private var missionTargetId:String?=null
    private var choicePending=false; private var campaignComplete=false
    private var activeInterior:InteriorRoom?=null
    private var interiorReturnState:MotionState?=null
    private var interiorPlayerX=0f
    private var interiorPlayerZ=3.6f
    private var interiorPlayerYaw=0f
    private var missionRuntimeState=MissionRuntimeState()

    override fun onSurfaceCreated(gl:javax.microedition.khronos.opengles.GL10?,config:javax.microedition.khronos.egl.EGLConfig?) {
        val vertex="""attribute vec3 aPosition; attribute float aShade; uniform mat4 uMvp; varying float vShade; void main(){gl_Position=uMvp*vec4(aPosition,1.0);vShade=aShade;}"""
        val fragment="""precision mediump float; uniform vec4 uColor; varying float vShade; void main(){gl_FragColor=vec4(uColor.rgb*vShade,uColor.a);}"""
        program=createProgram(vertex,fragment)
        positionAttribute=GLES20.glGetAttribLocation(program,"aPosition")
        shadeAttribute=GLES20.glGetAttribLocation(program,"aShade")
        mvpUniform=GLES20.glGetUniformLocation(program,"uMvp")
        colorUniform=GLES20.glGetUniformLocation(program,"uColor")
        val saved=saveStore.load()
        worldTimeSeconds=saved.worldTimeSeconds
        player=MotionState(saved.playerX,saved.playerZ,saved.playerYaw); cameraYaw=saved.cameraYaw; missionIndex=saved.missionIndex; inVehicle=saved.inVehicle; playerHealth=saved.playerHealth; storyFlags.addAll(saved.storyFlags); visitedMissionPoiIds.addAll(saved.visitedMissionPoiIds)
        missionTarget=WorldProjection.LocalPoint(saved.missionTargetX,saved.missionTargetZ); missionTargetId=saved.missionPoiId; campaignComplete=saved.campaignComplete
        vehicleX=saved.vehicleX; vehicleZ=saved.vehicleZ; vehicleYaw=saved.vehicleYaw; vehicleSpeed=saved.vehicleSpeed
        if(inVehicle){vehicleX=player.x;vehicleZ=player.z;vehicleYaw=player.yaw}
        terrainVbo=0; roadVbo=0; buildingVbo=0; roofVbo=0; facadeVbo=0; waterVbo=0; waterAreaVbo=0; districtBoundaryVbo=0; routeVbo=0; weatherVbo=0
        cubeVbo=uploadBuffer(makeBuffer(cubeVertices()),GLES20.GL_STATIC_DRAW)
        val sphere=sphereVertices(); sphereVertexCount=sphere.size/4; sphereVbo=uploadBuffer(makeBuffer(sphere),GLES20.GL_STATIC_DRAW)
        val weatherIds=IntArray(1); GLES20.glGenBuffers(1,weatherIds,0); weatherVbo=weatherIds[0]
        startWorldBootstrap()
        GLES20.glEnable(GLES20.GL_DEPTH_TEST); GLES20.glDisable(GLES20.GL_CULL_FACE)
        lastFrameNanos=System.nanoTime()
    }
    override fun onSurfaceChanged(gl:javax.microedition.khronos.opengles.GL10?,width:Int,height:Int) {
        surfaceWidth=max(1,width); surfaceHeight=max(1,height)
        GLES20.glViewport(0,0,surfaceWidth,surfaceHeight)
        Matrix.perspectiveM(projection,0,58f,surfaceWidth.toFloat()/surfaceHeight,.1f,9000f)
    }
    override fun onDrawFrame(gl:javax.microedition.khronos.opengles.GL10?) {
        val now=System.nanoTime()
        val rawFrameMs=if(lastFrameNanos>0L)(now-lastFrameNanos)/1_000_000f else 0f
        GameTelemetry.frameTimeMs=rawFrameMs
        if(rawFrameMs>GameTelemetry.maxFrameTimeMs)GameTelemetry.maxFrameTimeMs=rawFrameMs
        val dt=(rawFrameMs/1000f).coerceIn(0f,.05f)
        fpsWindowSeconds+=rawFrameMs/1000f; fpsWindowFrames++
        if(fpsWindowSeconds>=1f) {
            GameTelemetry.fps=(fpsWindowFrames/fpsWindowSeconds).toInt()
            val runtime=Runtime.getRuntime()
            GameTelemetry.heapMb=((runtime.totalMemory()-runtime.freeMemory())/(1024L*1024L)).toInt()
            fpsWindowSeconds=0f; fpsWindowFrames=0
        }
        lastFrameNanos=now
        applyPendingWorldGeometry()
        if(worldBuildRunning) {
            GLES20.glClearColor(.58f,.69f,.73f,1f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
            return
        }
        val buildError=worldBuildError
        if(buildError!=null) {
            GameTelemetry.notice="WORLD BUILD: $buildError"
            worldBuildError=null
        }
        elapsed+=dt; worldTimeSeconds=WorldClock.advance(worldTimeSeconds,dt.toDouble()); updateGame(dt)
        val gameDay=WorldClock.dayIndex(worldTimeSeconds).toDouble()
        val gameHour=WorldClock.hourOfDay(worldTimeSeconds)
        val moonIllumination=SolarSystem.moonIllumination(gameDay)
        val lighting=SolarLighting.evaluate(gameDay,gameHour,42.46,moonIllumination)
        val climate=SolarSystem.climate(gameDay,42.46)
        val weather=SolarSystem.weather(gameDay,gameHour,42.46)
        GameTelemetry.weatherAnimationSeconds=elapsed
        GameTelemetry.clockLabel=WorldClock.formattedTime(worldTimeSeconds)
        GameTelemetry.orbitDay=gameDay
        GameTelemetry.moonIllumination=SolarSystem.moonIllumination(gameDay).toFloat()
        GameTelemetry.seasonLabel=climate.season
        GameTelemetry.weatherLabel=weather.label
        ambientLight=lighting.ambient.toFloat()
        val cloudFactor=if(weather.label=="JAŃBIR") .82f else if(weather.label=="QAR") .90f else if(weather.label=="SHAŃ") .76f else 1f
        GLES20.glClearColor(
            (lighting.skyRed*cloudFactor).toFloat(),
            (lighting.skyGreen*cloudFactor).toFloat(),
            (lighting.skyBlue*cloudFactor).toFloat(),
            1f
        )
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        val groundY=terrainAt(player.x,player.z)
        val playerY=groundY+verticalOffset
        val distance=if(inVehicle) GameSettings.cameraDistance+6f else GameSettings.cameraDistance
        val camX=player.x-sin(cameraYaw)*distance; val camZ=player.z+cos(cameraYaw)*distance
        val camY=playerY+4.2f+cameraPitch*5f
        Matrix.setLookAtM(view,0,camX,camY,camZ,player.x,playerY+1f,player.z,0f,1f,0f)
        Matrix.multiplyMM(viewProjection,0,projection,0,view,0)
        val interior=activeInterior
        if(interior!=null) {
            val cameraX=interiorPlayerX-sin(cameraYaw)*4.2f
            val cameraZ=interiorPlayerZ+cos(cameraYaw)*4.2f
            Matrix.setLookAtM(view,0,cameraX,2.65f+cameraPitch*2.2f,cameraZ,interiorPlayerX,1.05f,interiorPlayerZ,0f,1f,0f)
            Matrix.multiplyMM(viewProjection,0,projection,0,view,0)
            for(item in interior.objects) drawBox(item.x,item.y,item.z,item.width,item.height,item.depth,item.yaw,item.red,item.green,item.blue)
            drawHumanoid(interiorPlayerX,.0f,interiorPlayerZ,interiorPlayerYaw,0f,false,false,false,.68f,.50f,.38f,.16f,.34f,.72f,.12f,.14f,.16f,2)
            return
        }
        drawStatic(terrainVbo,terrainCount,GLES20.GL_TRIANGLES,.31f,.39f,.27f,1f)
        drawStatic(roadVbo,roadCount,GLES20.GL_TRIANGLES,.24f,.25f,.24f,1f)
        drawStatic(routeVbo,routeCount,GLES20.GL_LINES,.10f,.92f,.72f,1f)
        val target=missionTarget
        drawBox(target.x,terrainAt(target.x,target.z)+2.2f,target.z,.55f,4.4f,.55f,0f,.12f,.88f,.70f)
        drawStatic(buildingVbo,buildingCount,GLES20.GL_TRIANGLES,.62f,.53f,.40f,1f)
        drawStatic(roofVbo,roofCount,GLES20.GL_TRIANGLES,.78f,.69f,.54f,1f)
        drawStatic(facadeVbo,facadeCount,GLES20.GL_TRIANGLES,.10f,.19f,.23f,1f)
        drawStatic(waterAreaVbo,waterAreaCount,GLES20.GL_TRIANGLES,.14f,.40f,.55f,.92f)
        drawStatic(districtBoundaryVbo,districtBoundaryCount,GLES20.GL_LINES,.95f,.77f,.36f,1f)
        drawStatic(waterVbo,waterCount,GLES20.GL_LINES,.20f,.55f,.72f,1f)
        drawStreetLights(1f-lighting.daylight.toFloat())
        drawWeatherEffects(weather)
        if(!inVehicle) {
            val movement=input.joystick()
            drawPlayer(player.x,playerY,player.z,player.yaw,playerCrouched,hypot(movement.first,movement.second)>.08f,sprinting)
        }
        drawVehicle(if(inVehicle)player.x else vehicleX,if(inVehicle)player.z else vehicleZ,if(inVehicle)player.yaw else vehicleYaw,1f-lighting.daylight.toFloat())
        for(car in ambientTraffic) drawVehicle(car.x,car.z,car.yaw,1f-lighting.daylight.toFloat())
        drawPedestrians()
        drawHostiles()
        drawPoliceOfficers()
        drawPoliceVehicle()
    }

    private fun updateGame(dt:Float) {
        val frame=input.consume()
        if(policeState.arrested) {
            updatePolice(dt,0f)
            GameTelemetry.health=playerHealth; GameTelemetry.inVehicle=inVehicle
            GameTelemetry.playerX=player.x; GameTelemetry.playerZ=player.z; GameTelemetry.speedKmh=0
            return
        }
        playerCrouched=!inVehicle && frame.crouch
        val staminaResult=StaminaSystem.step(stamina,frame.sprint,playerCrouched,hypot(frame.moveX,frame.moveY)>.08f && !inVehicle,dt)
        stamina=staminaResult.state; sprinting=staminaResult.sprinting
        GameTelemetry.stamina=stamina.value
        GameTelemetry.stance=if(inVehicle) "TRANSPORT" else if(playerCrouched) "YASHIRIN" else if(sprinting) "JÚGIRIW" else "TIK"
        saveElapsed+=dt
        if(frame.save) saveNow()
        if(saveElapsed>=15f && GameSettings.autoSaveEnabled) { saveNow(); saveElapsed=0f }
        cameraYaw+=frame.lookX; cameraPitch=(cameraPitch+frame.lookY).coerceIn(-.25f,.75f)
        if(activeInterior!=null) {
            updateInterior(dt,frame)
            return
        }
        var choiceHandled=false
        if(choicePending) {
            if(frame.attack) { chooseMissionChoice(0); choiceHandled=true }
            else if(frame.interact) { chooseMissionChoice(1); choiceHandled=true }
        }
        if(!choiceHandled&&!choicePending&&frame.attack) {
            if(inVehicle) GameTelemetry.notice="Avtomobil ishinde urıw múmkin emes." else performMeleeAttack()
        }
        if(!choiceHandled&&!choicePending&&frame.interact) {
            val activeStep=NativeMissionCatalog.step(missionIndex,storyFlags)
            val atMissionTarget=!campaignComplete&&hypot(player.x-missionTarget.x,player.z-missionTarget.z)<12f
            if(atMissionTarget && (activeStep.actionType!=MissionActionType.DRIVE || inVehicle)) {
                if(inVehicle && activeStep.actionType!=MissionActionType.DRIVE) {
                    if(exitVehicleSafely()) handleMissionInteraction(activeStep)
                } else handleMissionInteraction(activeStep)
            } else if(inVehicle) {
                exitVehicleSafely()
            } else {
                val nearbyPoi=globalMissionPois.asSequence()
                    .filter { isEnterablePoi(it) }
                    .minByOrNull { hypot(it.x-player.x,it.z-player.z) }
                val poiDistance=nearbyPoi?.let { hypot(it.x-player.x,it.z-player.z) } ?: Float.POSITIVE_INFINITY
                val vehicleDistance=hypot(player.x-vehicleX,player.z-vehicleZ)
                val buildingEntry=buildingIndex.nearestEntry(player.x,player.z,12f)
                val buildingDistance=buildingEntry?.distanceMeters ?: Float.POSITIVE_INFINITY
                when {
                    nearbyPoi!=null && poiDistance<10f && poiDistance<=vehicleDistance -> enterInterior(nearbyPoi)
                    buildingEntry!=null && buildingDistance<8f && buildingDistance<vehicleDistance && buildingDistance<poiDistance -> {
                        val genericBuilding=MissionPoi(
                            "footprint-${buildingEntry.buildingId}",
                            "Imarat",
                            "house",
                            buildingEntry.approachX,
                            buildingEntry.approachZ
                        )
                        enterInterior(genericBuilding)
                    }
                    vehicleDistance<20f -> { inVehicle=true; vehicleSpeed=0f; player=player.copy(x=vehicleX,z=vehicleZ) }
                    nearbyPoi!=null && poiDistance<10f -> enterInterior(nearbyPoi)
                    else -> {
                        val nearby=pedestrians.minByOrNull{hypot(it.x-player.x,it.z-player.z)}
                        if(nearby!=null&&hypot(nearby.x-player.x,nearby.z-player.z)<5f) GameTelemetry.notice=dialogueFor(nearby)
                        else GameTelemetry.notice="Imarat esigi jaqınına keliń."
                    }
                }
            }
        }
        var displaySpeed=0f
        if(inVehicle) {
            val driveInput=when { frame.accelerate && !frame.brake -> max(frame.moveY,.88f); frame.brake && !frame.accelerate -> min(frame.moveY,-.92f); frame.accelerate && frame.brake -> 0f; else -> frame.moveY }
            val dynamics=VehicleDynamics.step(VehicleState(player.x,player.z,player.yaw,vehicleSpeed),driveInput,frame.moveX,frame.jump||frame.handbrake,dt)
            val candidate=MotionState(dynamics.state.x,dynamics.state.z,dynamics.state.yaw)
            val trafficImpact=ambientTraffic.any{hypot(candidate.x-it.x,candidate.z-it.z)<2.8f}
            if(!isBlocked(candidate.x,candidate.z) && !trafficImpact) { player=candidate; vehicleSpeed=dynamics.state.speed }
            else vehicleSpeed=dynamics.state.speed*.28f
            vehicleX=player.x; vehicleZ=player.z; vehicleYaw=player.yaw
            displaySpeed=vehicleSpeed
        } else {
            val footSpeed=PlayerMotion.movementSpeed(sprinting,playerCrouched)
            val candidate=PlayerMotion.step(player,frame.moveX,frame.moveY,cameraYaw,footSpeed,dt)
            val trafficImpact=ambientTraffic.any{hypot(candidate.x-it.x,candidate.z-it.z)<1.25f}
            if(!isBlocked(candidate.x,candidate.z) && !trafficImpact) player=candidate
            displaySpeed=if(hypot(frame.moveX,frame.moveY)<.05f)0f else footSpeed*min(1f,hypot(frame.moveX,frame.moveY))
        }
        applyPendingWorldBootstrap()
        applyPendingChunkLoad()
        if(worldBuildRunning)return
        maybeStreamWorld()
        if(elapsed-lastDistrictAt>.5f) {
            GameTelemetry.districtName=districtIndex?.findAt(player.x,player.z) ?: "Qoraqalpog‘iston"
            lastDistrictAt=elapsed
        }
        updateTraffic(dt)
        updatePedestrians(dt)
        updateHostiles(dt)
        updatePolice(dt,displaySpeed)
        if(!inVehicle) {
            if(frame.jump&&grounded) { verticalVelocity=6.2f; grounded=false }
            if(!grounded) {
                verticalOffset=(verticalOffset+verticalVelocity*dt).coerceAtLeast(0f)
                verticalVelocity-=16f*dt
                if(verticalOffset<=0f&&verticalVelocity<0f) { verticalOffset=0f; verticalVelocity=0f; grounded=true }
            }
        } else { verticalVelocity=0f; verticalOffset=0f; grounded=true }
        val step=NativeMissionCatalog.step(missionIndex,storyFlags)
        val missionDistance=hypot(player.x-missionTarget.x,player.z-missionTarget.z)
        GameTelemetry.mission="${step.chapterIndex+1}/10 · ${step.title}"
        GameTelemetry.objective=if(GameTelemetry.missionTargetDistrict.isNotBlank()) "${step.objective} · ${GameTelemetry.missionTargetDistrict}" else step.objective
        GameTelemetry.missionPrompt=if(!campaignComplete&&!choicePending&&missionDistance<12f) {
            when(step.actionType) {
                MissionActionType.DRIVE -> if(inVehicle) "ÁMEL: tapsırmanı tastıyıqlań" else "Kólikke miniń"
                MissionActionType.COMBAT, MissionActionType.PROTECT -> if(hostiles.isEmpty()) "ÁMEL: dawam etiń" else "UR: qarsılaslardı jeńiń"
                else -> "ÁMEL: sóylesiwdi yamasa tekseriwdi baslań"
            }
        } else ""
        applyPendingRoute()
        if(elapsed-lastRouteAt>2f) updateRoute()
        if(playerHealth<=0) { playerHealth=100; player=MotionState(-43f,65f,0f); inVehicle=false; vehicleSpeed=0f; GameTelemetry.notice="Qayta tiklendi · Nókis" }
        GameTelemetry.health=playerHealth
        GameTelemetry.inVehicle=inVehicle
        GameTelemetry.playerX=player.x; GameTelemetry.playerZ=player.z
        GameTelemetry.speedKmh=(kotlin.math.abs(displaySpeed)*3.6f).toInt()
    }

    private fun isEnterablePoi(poi:MissionPoi):Boolean {
        val kind=poi.kind.lowercase()
        return kind in setOf("house","residential","apartments","detached","yes","building","shop","supermarket","convenience","marketplace","pharmacy","clothes","bakery","restaurant","cafe","fast_food","bank","atm","hospital","clinic","doctors","dentist","school","college","university","kindergarten","police","fire_station","hotel","guest_house","hostel","museum","arts_centre","gallery","library")
    }
    private fun enterInterior(poi:MissionPoi) {
        interiorReturnState=player
        activeInterior=InteriorEngine.build(poi)
        interiorPlayerX=0f; interiorPlayerZ=3.6f; interiorPlayerYaw=0f
        inVehicle=false; vehicleSpeed=0f
        GameTelemetry.inVehicle=false
        GameTelemetry.notice="${poi.name}: imarat ishine kirdińiz · Esikke barıp ÁMEL basıń"
    }
    private fun exitVehicleSafely():Boolean {
        val exit=VehicleExitPlanner.find(player.x,player.z,player.yaw) { x,z,radius ->
            isPointBlocked(x,z,radius)
        }
        if(exit==null) {
            GameTelemetry.notice="Kólikten shıǵıw ushın qáwipsiz orın joq"
            return false
        }
        inVehicle=false
        vehicleX=player.x; vehicleZ=player.z; vehicleYaw=player.yaw; vehicleSpeed=0f
        player=player.copy(x=exit.x,z=exit.z)
        GameTelemetry.notice="Kólikten qáwipsiz shıǵıldı"
        return true
    }

    private fun updateInterior(dt:Float,frame:InputFrame) {
        val room=activeInterior ?: return
        if(frame.interact && InteriorEngine.atExit(interiorPlayerX,interiorPlayerZ,room)) {
            activeInterior=null
            player=interiorReturnState ?: player
            interiorReturnState=null
            GameTelemetry.notice="Imarattan shıqtıńız"
            return
        }
        val speed=if(frame.crouch)1.3f else if(sprinting)3.4f else 2.2f
        val next=PlayerMotion.step(MotionState(interiorPlayerX,interiorPlayerZ,player.yaw),frame.moveX,frame.moveY,cameraYaw,speed,dt)
        if(InteriorEngine.canMove(next.x,next.z,room)) {
            interiorPlayerX=next.x; interiorPlayerZ=next.z; interiorPlayerYaw=next.yaw
        }
        if(frame.jump) GameTelemetry.notice="Imarat ishinde sekiriw"
        if(frame.attack) GameTelemetry.notice="Bul jerde urıw háreketi qollanılmaydı"
        GameTelemetry.missionPrompt=if(InteriorEngine.atExit(interiorPlayerX,interiorPlayerZ,room)) "Esik aldında: ÁMEL basıp sırtqa shıǵıń" else ""
    }

    fun saveNow() {
        saveStore.save(GameSaveData(player.x,player.z,player.yaw,cameraYaw,missionIndex,inVehicle,vehicleX,vehicleZ,vehicleYaw,vehicleSpeed,playerHealth,storyFlags,missionTarget.x,missionTarget.z,missionTargetId,campaignComplete,visitedMissionPoiIds,worldTimeSeconds))
        GameTelemetry.notice="SAQLANDI"
    }

    /** Starts CPU-only parsing/mesh preparation; all GLES work is deferred to the render thread. */
    private fun loadRegionalWorld(preloaded:PendingChunkLoad?=null) {
        if(worldBuildRunning)return
        deleteWorldBuffers()
        GameTelemetry.worldLoaded=false
        worldBuildRunning=true
        worldBuildError=null
        Thread({
            try {
                pendingWorldGeometry=prepareRegionalWorld(preloaded)
            } catch(error:Exception) {
                worldBuildError=error.message?:error.javaClass.simpleName
            } finally {
                worldBuildRunning=false
            }
        },"SINNAQ-WorldMeshBuild").apply { isDaemon=true; start() }
    }

    private fun applyPendingWorldGeometry() {
        val build=pendingWorldGeometry ?: return
        pendingWorldGeometry=null
        terrainVbo=uploadBuffer(build.terrain,GLES20.GL_STATIC_DRAW)
        roadVbo=uploadBuffer(build.roads,GLES20.GL_STATIC_DRAW)
        buildingVbo=uploadBuffer(build.buildings,GLES20.GL_STATIC_DRAW)
        roofVbo=uploadBuffer(build.roofs,GLES20.GL_STATIC_DRAW)
        facadeVbo=uploadBuffer(build.facades,GLES20.GL_STATIC_DRAW)
        waterVbo=uploadBuffer(build.water,GLES20.GL_STATIC_DRAW)
        waterAreaVbo=uploadBuffer(build.waterAreas,GLES20.GL_STATIC_DRAW)
        districtBoundaryVbo=uploadBuffer(build.districtBoundaries,GLES20.GL_STATIC_DRAW)
        terrainCount=build.terrain.capacity()/3
        roadCount=build.roads.capacity()/3
        buildingCount=build.buildings.capacity()/3
        roofCount=build.roofs.capacity()/3
        facadeCount=build.facades.capacity()/3
        waterCount=build.water.capacity()/3
        waterAreaCount=build.waterAreas.capacity()/3
        districtBoundaryCount=build.districtBoundaries.capacity()/3
        routeVbo=0; routeCount=0
        GameTelemetry.loadedRoads=roadPaths.size
        GameTelemetry.loadedBuildings=buildingIndex.size
        GameTelemetry.loadedWorldChunks=build.parsedChunks
        GameTelemetry.failedWorldChunks=build.failedChunks
        GameTelemetry.worldLoadMs=build.loadMs
        GameTelemetry.worldLoaded=build.parsedChunks>0
        if(build.parsedChunks==0)GameTelemetry.notice="World data failed to load"
        updateRoute()
    }

    /** CPU-only world parsing and mesh generation. Never call GLES from this worker. */
    private fun prepareRegionalWorld(preloaded:PendingChunkLoad?=null):PendingWorldGeometry {

        val worldLoadStarted=System.nanoTime()
        GameTelemetry.worldLoaded=false
        GameTelemetry.loadedWorldChunks=0; GameTelemetry.failedWorldChunks=0
        terrainChunks.clear(); buildingIndex.clear(); pedestrians.clear(); hostiles.clear(); missionPois.clear()
        val terrainVertices=mutableListOf<Float>(); val roadVertices=mutableListOf<Float>(); roadPaths.clear()
        val buildingVertices=mutableListOf<Float>(); val roofVertices=mutableListOf<Float>(); val facadeVertices=mutableListOf<Float>(); val waterVertices=mutableListOf<Float>(); val waterAreaVertices=mutableListOf<Float>()
        val chunkSources:List<Pair<String,String?>> = try {
            val index=worldDataStore.open()
            worldChunkIndex=index
            ensureDistrictIndex()
            if(globalMissionPois.isEmpty()) {
                // Avoid point-in-polygon work for every global POI at world build.
                // Resolve district names only for active targets and the player.
                globalMissionPois=worldDataStore.readPlaceIndex()
            }
            if(globalMissionPois.isNotEmpty()) missionPois.addAll(globalMissionPois)
            val playerChunks=index.nearby(player.x,player.z,1800f,maxChunks=10)
            val targetChunks=if(missionTargetId!=null) index.nearby(missionTarget.x,missionTarget.z,260f,maxChunks=2) else emptyList()
            val nearby=(playerChunks+targetChunks).distinctBy{it.id}.take(12)
            loadedChunkIds=nearby.map { it.id }.toSet()
            lastStreamTargetId=missionTargetId
            lastStreamX=player.x; lastStreamZ=player.z
            GameTelemetry.availableWorldChunks=index.size
            GameTelemetry.loadedWorldChunks=nearby.size
            check(nearby.isNotEmpty()) { "No regional world chunks near the saved player position" }
            if(preloaded!=null && preloaded.ids==loadedChunkIds) preloaded.sources
            else nearby.map { it.file to worldDataStore.readChunk(it) }
        } catch(error:Exception) {
            loadedChunkIds=emptySet()
            lastStreamX=player.x; lastStreamZ=player.z
            GameTelemetry.notice="REGIONAL DATA: ${error.message ?: "unavailable"}"
            listOf("world/chunk--1_0.json","world/chunk--1_-1.json","world/chunk-0_0.json","world/chunk-0_-1.json")
                .map { it to null }
        }
        var parsedChunkCount=0; var failedChunkCount=0
        for((asset,bundledText) in chunkSources) {
            try {
                val text=bundledText ?: context.assets.open(asset).bufferedReader().use{it.readText()}
                val chunk=JSONObject(text); val bounds=chunk.getJSONArray("bounds")
                val minX=bounds.getDouble(0).toFloat(); val minZ=bounds.getDouble(1).toFloat()
                val terrain=chunk.optJSONObject("terrain")
                if(terrain!=null) {
                    val width=terrain.optInt("width",26); val height=terrain.optInt("height",26)
                    val values=terrain.optJSONArray("heights")?:JSONArray()
                    val heights=IntArray(values.length()){values.optInt(it,terrain.optInt("nodata",-32768))}
                    val tile=TerrainChunk(minX,minZ,terrain.optDouble("spacingMeters",80.0).toFloat(),heights,width,height,terrain.optInt("nodata",-32768))
                    terrainChunks.add(tile); addTerrainMesh(terrainVertices,tile)
                }
                val roads=chunk.optJSONArray("roads")?:JSONArray()
                for(i in 0 until roads.length()) {
                    val item=roads.optJSONObject(i)?:continue; val coords=item.optJSONArray("coordinates")?:continue
                    val width=roadWidth(item.optJSONObject("tags")?:JSONObject())
                    val path=ArrayList<RoadPoint>(coords.length())
                    for(j in 0 until coords.length()) {
                        val point=coordinate(coords.optJSONArray(j)?:continue)
                        path.add(RoadPoint(point.x,point.z))
                    }
                    if(path.size>=2) roadPaths.add(path)
                    for(j in 1 until path.size) {
                        val a=path[j-1]; val b=path[j]
                        addRoadRibbon(roadVertices,a.x,a.z,b.x,b.z,width)
                    }
                }
                // Build one spatial index per loaded chunk batch; reuse it for all POI pedestrians.
                val sidewalkIndex=PedestrianSidewalkPath.Index(roadPaths)
                val waterways=chunk.optJSONArray("waterways")?:JSONArray()
                for(i in 0 until waterways.length()) {
                    val item=waterways.optJSONObject(i)?:continue; val coords=item.optJSONArray("coordinates")?:continue
                    for(j in 1 until coords.length()) {
                        val a=coordinate(coords.optJSONArray(j-1)?:continue); val b=coordinate(coords.optJSONArray(j)?:continue)
                        addVertex(waterVertices,a.x,terrainAt(a.x,a.z)+.20f,a.z); addVertex(waterVertices,b.x,terrainAt(b.x,b.z)+.20f,b.z)
                    }
                }
                val waterAreas=chunk.optJSONArray("waterAreas")?:JSONArray()
                for(i in 0 until waterAreas.length()) {
                    val item=waterAreas.optJSONObject(i)?:continue
                    val coords=item.optJSONArray("coordinates")?:continue
                    val polygon=ArrayList<WorldProjection.LocalPoint>(coords.length())
                    for(j in 0 until coords.length()) polygon.add(coordinate(coords.optJSONArray(j)?:continue))
                    val ring=PolygonTriangulator.normalize(polygon)
                    val triangles=PolygonTriangulator.triangulate(ring)
                    if(triangles.isEmpty() || ring.size<3) continue
                    val centerX=ring.map{it.x}.average().toFloat()
                    val centerZ=ring.map{it.z}.average().toFloat()
                    val waterY=terrainAt(centerX,centerZ)+.20f
                    for(k in triangles.indices step 3) {
                        val a=ring[triangles[k]]; val b=ring[triangles[k+1]]; val c=ring[triangles[k+2]]
                        addTriangle(waterAreaVertices,a.x,waterY,a.z,b.x,waterY,b.z,c.x,waterY,c.z)
                    }
                }
                val buildings=chunk.optJSONArray("buildings")?:JSONArray()
                for(i in 0 until buildings.length()) {
                    val item=buildings.optJSONObject(i)?:continue; val coords=item.optJSONArray("coordinates")?:continue
                    if(coords.length()<4) continue
                    val polygon=ArrayList<WorldProjection.LocalPoint>(coords.length())
                    var minBX=Float.POSITIVE_INFINITY; var maxBX=Float.NEGATIVE_INFINITY
                    var minBZ=Float.POSITIVE_INFINITY; var maxBZ=Float.NEGATIVE_INFINITY
                    for(j in 0 until coords.length()) {
                        val point=coordinate(coords.optJSONArray(j)?:continue); polygon.add(point)
                        minBX=min(minBX,point.x); maxBX=max(maxBX,point.x); minBZ=min(minBZ,point.z); maxBZ=max(maxBZ,point.z)
                    }
                    if(polygon.size<4) continue
                    val centerX=(minBX+maxBX)*.5f; val centerZ=(minBZ+maxBZ)*.5f
                    val tags=item.optJSONObject("tags")?:JSONObject()
                    val levels=tags.optString("building:levels","").toFloatOrNull()
                    val height=(levels?.times(3f)?: (3.4f+(item.optString("id").hashCode().absoluteValue%4)*.75f)).coerceIn(2.8f,36f)
                    addBuilding(buildingVertices,roofVertices,facadeVertices,polygon,terrainAt(centerX,centerZ)+.10f,height)
                    val footprint=PolygonTriangulator.normalize(polygon)
                    val flat=FloatArray(footprint.size*2)
                    footprint.forEachIndexed{index,p->flat[index*2]=p.x;flat[index*2+1]=p.z}
                    buildingIndex.add(BuildingBox(buildingIndex.size,minBX,maxBX,minBZ,maxBZ,flat))
                }
                val places=chunk.optJSONArray("places")?:JSONArray()
                for(i in 0 until places.length()) {
                    val item=places.optJSONObject(i)?:continue; val coords=item.optJSONArray("coordinates")?:continue
                    if(coords.length()<2) continue
                    val point=WorldProjection.toLocal(coords.optDouble(0),coords.optDouble(1))
                    if(point.x in minX..(minX+2000f)&&point.z in minZ..(minZ+2000f)) {
                        val id="$asset:${item.optString("id",i.toString())}"
                        val kind=item.optString("kind","")
                        if(globalMissionPois.isEmpty()) missionPois.add(MissionPoi(id,item.optString("name",kind),kind,point.x,point.z))
                        if(i%95==0 && point.x in (minX+40f)..(minX+1960f)&&point.z in (minZ+40f)..(minZ+1960f)) {
                            val sidewalk=sidewalkIndex.build(
                                RoadPoint(point.x,point.z),if(i%2==0)1f else -1f
                            )
                            val spawn=sidewalk?.points?.getOrNull(sidewalk.startIndex)
                            val spawnX=spawn?.x ?: point.x+(i%5)*1.4f
                            val spawnZ=spawn?.z ?: point.z+(i%7)*1.1f
                            pedestrians.add(Pedestrian(
                                spawnX,spawnZ,point.x,point.z,i*.37f,(i%8)*PI.toFloat()/4f,
                                0f,.35f+(i%4)*.12f,kind,
                                walkPath=sidewalk?.points.orEmpty(),
                                walkWaypoint=sidewalk?.startIndex ?: 0,
                                walkDirection=if(i%2==0)1 else -1
                            ))
                        }
                    }
                }
                parsedChunkCount++
            } catch(error:Exception) {
                failedChunkCount++
                GameTelemetry.notice="Chunk load failed: $asset"
            }
        }
        roadGraph.build(roadPaths)
        if(globalMissionPois.isNotEmpty()) {
            val savedTarget=missionTargetId?.let { id -> missionPois.firstOrNull { it.id==id } }
            if(missionTargetId!=null && savedTarget==null) missionTargetId=null
            if(savedTarget!=null) {
                missionTarget=WorldProjection.LocalPoint(savedTarget.x,savedTarget.z)
                GameTelemetry.targetX=savedTarget.x; GameTelemetry.targetZ=savedTarget.z
                GameTelemetry.routeDistanceMeters=hypot(savedTarget.x-player.x,savedTarget.z-player.z)
                GameTelemetry.routeMode="DIR"
                GameTelemetry.missionTargetDistrict=savedTarget.district ?: ""
            }
            GameTelemetry.missionPoiCount=missionPois.size
        }
        if(missionTargetId==null) resolveMissionTarget()
        spawnHostiles()
        val districtBoundaryVertices=buildDistrictBoundaryVertices()
        return PendingWorldGeometry(
            makeBuffer(terrainVertices),makeBuffer(roadVertices),makeBuffer(buildingVertices),
            makeBuffer(roofVertices),makeBuffer(facadeVertices),makeBuffer(waterVertices),
            makeBuffer(waterAreaVertices),makeBuffer(districtBoundaryVertices),parsedChunkCount,
            failedChunkCount,(System.nanoTime()-worldLoadStarted)/1_000_000f
        )
    }

    private fun resolveMissionTarget() {
        if(missionTargetId!=null)return
        val selected=NativeMissionCatalog.resolveTarget(missionIndex,missionPois,RoadPoint(player.x,player.z),visitedMissionPoiIds)
        if(selected!=null) {
            missionTarget=WorldProjection.LocalPoint(selected.x,selected.z)
            missionTargetId=selected.id
            GameTelemetry.targetX=selected.x; GameTelemetry.targetZ=selected.z
            GameTelemetry.routeDistanceMeters=hypot(selected.x-player.x,selected.z-player.z)
            GameTelemetry.routeMode="DIR"
            GameTelemetry.missionPoiCount=missionPois.size
            GameTelemetry.missionTargetDistrict=selected.district ?: districtIndex?.findAt(selected.x,selected.z) ?: "District data unavailable"
            visitedMissionPoiIds.add(selected.id)
            GameTelemetry.notice=NativeMissionCatalog.step(missionIndex).objective
        } else {
            missionTarget=WorldProjection.LocalPoint(-280f,115f)
            missionTargetId=null
        }
    }
    private fun handleMissionInteraction(step:MissionStep) {
        when(val result=MissionProgressController.interact(step,missionRuntimeState,inVehicle,hostiles.size)) {
            is MissionInteractionResult.Blocked -> GameTelemetry.notice=result.message
            is MissionInteractionResult.Dialogue -> {
                GameTelemetry.dialogueVisible=true
                GameTelemetry.dialogueSpeaker=result.line.speaker
                GameTelemetry.dialogueText=result.line.text
                GameTelemetry.notice=""
            }
            is MissionInteractionResult.Choice -> {
                choicePending=true
                GameTelemetry.dialogueVisible=false
                GameTelemetry.choicePrompt="Tanlaw: ${step.title}"
                GameTelemetry.choiceA=result.choices.firstOrNull()?.label ?: "A"
                GameTelemetry.choiceB=result.choices.getOrNull(1)?.label ?: "Dawam etiw"
            }
            MissionInteractionResult.Complete -> {
                GameTelemetry.dialogueVisible=false
                if(step.actionType==MissionActionType.INVESTIGATE) storyFlags.add("evidence_${step.id}")
                advanceMission()
            }
        }
    }

    private fun advanceMission() {
        missionRuntimeState=MissionRuntimeState()
        GameTelemetry.dialogueVisible=false
        GameTelemetry.dialogueSpeaker=""
        GameTelemetry.dialogueText=""
        GameTelemetry.missionPrompt=""
        if(missionIndex<NativeMissionCatalog.steps.lastIndex) {
            missionIndex++
            missionTargetId=null
            choicePending=false
            GameTelemetry.choicePrompt=""; GameTelemetry.choiceA=""; GameTelemetry.choiceB=""
            resolveMissionTarget()
            spawnHostiles()
            updateRoute()
            saveNow()
        } else {
            campaignComplete=true
            choicePending=false
            GameTelemetry.choicePrompt=""; GameTelemetry.choiceA=""; GameTelemetry.choiceB=""
            val ending=if("ending_unity" in storyFlags) "Birlesken keleshek tańlandı" else "Óz betinshelikti qorǵaw jolı tańlandı"
            GameTelemetry.mission="10/10 · Sońǵı shegara"
            GameTelemetry.objective=ending
            GameTelemetry.notice="Sońǵı shegara · kampaniya tamamlandı · $ending"
            saveNow()
        }
    }
    private fun chooseMissionChoice(index:Int) {
        val choice=NativeMissionCatalog.step(missionIndex,storyFlags).choices.getOrNull(index)?:return
        storyFlags.add(choice.flag)
        advanceMission()
        if(campaignComplete) GameTelemetry.notice="${choice.outcome} · ${GameTelemetry.objective}"
        else GameTelemetry.notice=choice.outcome
    }

    private fun ensureDistrictIndex() {
        if(districtIndex!=null)return
        try {
            districtIndex=DistrictBoundaryIndex(DistrictBoundaryStore(context).load())
            GameTelemetry.districtCount=districtIndex?.size ?: 0
        } catch(error:Exception) {
            GameTelemetry.districtCount=0
            GameTelemetry.notice="ADM2 boundary data unavailable"
        }
    }

    private fun buildDistrictBoundaryVertices():MutableList<Float> {
        ensureDistrictIndex()
        if(districtIndex==null)return mutableListOf()
        val out=mutableListOf<Float>()
        val tiles=terrainChunks.toList()
        for(district in districtIndex?.all().orEmpty()) for(ring in district.polygons) {
            for(i in ring.indices) {
                val a=ring[i]; val b=ring[(i+1)%ring.size]
                val dx=b.x-a.x; val dz=b.z-a.z
                val length=hypot(dx,dz)
                if(length<1f)continue
                val minX=min(a.x,b.x); val maxX=max(a.x,b.x)
                val minZ=min(a.z,b.z); val maxZ=max(a.z,b.z)
                val intersects=tiles.any { tile ->
                    val tileMaxX=tile.minX+(tile.width-1)*tile.spacing
                    val tileMaxZ=tile.minZ+(tile.height-1)*tile.spacing
                    maxX>=tile.minX && minX<=tileMaxX && maxZ>=tile.minZ && minZ<=tileMaxZ
                }
                if(!intersects)continue
                val steps=(length/40f).toInt().coerceIn(1,2000)
                for(step in 0 until steps) {
                    val t0=step.toFloat()/steps
                    val t1=(step+1).toFloat()/steps
                    val x0=a.x+dx*t0; val z0=a.z+dz*t0
                    val x1=a.x+dx*t1; val z1=a.z+dz*t1
                    val mx=(x0+x1)*.5f; val mz=(z0+z1)*.5f
                    if(tiles.none { tile ->
                        val tileMaxX=tile.minX+(tile.width-1)*tile.spacing
                        val tileMaxZ=tile.minZ+(tile.height-1)*tile.spacing
                        mx in tile.minX..tileMaxX && mz in tile.minZ..tileMaxZ
                    })continue
                    val y=terrainAt(mx,mz)+.48f
                    addVertex(out,x0,y,z0); addVertex(out,x1,y,z1)
                }
            }
        }
        return out
    }

    private fun maybeStreamWorld() {
        val index=worldChunkIndex ?: return
        if(elapsed-lastStreamCheck<1f)return
        lastStreamCheck=elapsed
        if(!lastStreamX.isFinite()||!lastStreamZ.isFinite()) {
            lastStreamX=player.x; lastStreamZ=player.z
            lastStreamTargetId=missionTargetId
            return
        }
        val playerMoved=hypot(player.x-lastStreamX,player.z-lastStreamZ)>=700f
        val targetChanged=missionTargetId!=lastStreamTargetId
        if(!playerMoved&&!targetChanged)return
        if(streamLoading||pendingChunkLoad!=null)return
        val playerChunks=index.nearby(player.x,player.z,1800f,maxChunks=10)
        val targetChunks=if(missionTargetId!=null) index.nearby(missionTarget.x,missionTarget.z,260f,maxChunks=2) else emptyList()
        val desired=(playerChunks+targetChunks).distinctBy{it.id}.take(12)
        if(desired.isEmpty()) {
            lastStreamX=player.x; lastStreamZ=player.z
            lastStreamTargetId=missionTargetId
            return
        }
        val desiredIds=desired.map{it.id}.toSet()
        if(desiredIds==loadedChunkIds) {
            lastStreamX=player.x; lastStreamZ=player.z
            lastStreamTargetId=missionTargetId
            return
        }
        streamLoading=true
        val snapshot=desired.toList()
        Thread({
            val readStarted=System.nanoTime()
            val sources=snapshot.map { chunk ->
                chunk.file to runCatching { worldDataStore.readChunk(chunk) }.getOrNull()
            }
            GameTelemetry.streamReadMs=(System.nanoTime()-readStarted)/1_000_000f
            pendingChunkLoad=PendingChunkLoad(desiredIds,sources)
            streamLoading=false
        },"SINNAQ-WorldChunkRead").apply { isDaemon=true; start() }
    }

    private fun startWorldBootstrap() {
        if(worldBootstrapLoading || GameTelemetry.worldLoaded)return
        worldBootstrapLoading=true
        worldBootstrapError=null
        GameTelemetry.notice="Qaraqalpaqstan dúnyası júklenip atır..."
        Thread({
            try {
                val index=worldDataStore.open()
                val districts=DistrictBoundaryIndex(DistrictBoundaryStore(context).load())
                // Keep the global POI catalog raw during startup. District lookup is
                // performed only for the selected mission target and current player.
                val places=worldDataStore.readPlaceIndex()
                val playerChunks=index.nearby(player.x,player.z,1800f,maxChunks=10)
                val targetChunks=if(missionTargetId!=null) index.nearby(missionTarget.x,missionTarget.z,260f,maxChunks=2) else emptyList()
                val nearby=(playerChunks+targetChunks).distinctBy{it.id}.take(12)
                check(nearby.isNotEmpty()) { "No regional world chunks near the saved player position" }
                val ids=nearby.map{it.id}.toSet()
                val sources=nearby.map { it.file to worldDataStore.readChunk(it) }
                pendingWorldBootstrap=PendingWorldBootstrap(index,districts,places,PendingChunkLoad(ids,sources))
            } catch(error:Exception) {
                worldBootstrapError=error.message ?: error.javaClass.simpleName
            } finally {
                worldBootstrapLoading=false
            }
        },"SINNAQ-WorldBootstrap").apply { isDaemon=true; start() }
    }

    private fun applyPendingWorldBootstrap() {
        val pending=pendingWorldBootstrap
        if(pending!=null) {
            pendingWorldBootstrap=null
            worldChunkIndex=pending.index
            districtIndex=pending.districts
            globalMissionPois=pending.places
            GameTelemetry.availableWorldChunks=pending.index.size
            GameTelemetry.districtCount=pending.districts.size
            GameTelemetry.missionPoiCount=pending.places.size
            pendingChunkLoad=pending.chunks
            lastStreamTargetId=missionTargetId
            lastStreamX=player.x; lastStreamZ=player.z
            GameTelemetry.notice="Offline Qaraqalpaqstan map data ready"
        } else {
            val failure=worldBootstrapError
            if(failure!=null && !GameTelemetry.worldLoaded) {
                GameTelemetry.notice="WORLD DATA: $failure"
                worldBootstrapError=null
            }
        }
    }

    private fun applyPendingChunkLoad() {
        val pending=pendingChunkLoad ?: return
        val index=worldChunkIndex ?: return
        val playerChunks=index.nearby(player.x,player.z,1800f,maxChunks=10)
        val targetChunks=if(missionTargetId!=null) index.nearby(missionTarget.x,missionTarget.z,260f,maxChunks=2) else emptyList()
        val currentIds=(playerChunks+targetChunks).distinctBy{it.id}.take(12).map{it.id}.toSet()
        if(currentIds!=pending.ids) {
            pendingChunkLoad=null
            return
        }
        pendingChunkLoad=null
        loadRegionalWorld(pending)
    }

    private fun deleteWorldBuffers() {
        val ids=intArrayOf(terrainVbo,roadVbo,buildingVbo,roofVbo,facadeVbo,waterVbo,waterAreaVbo,districtBoundaryVbo,routeVbo)
            .filter{it>0}.toIntArray()
        if(ids.isNotEmpty())GLES20.glDeleteBuffers(ids.size,ids,0)
        terrainVbo=0;roadVbo=0;buildingVbo=0;roofVbo=0;facadeVbo=0;waterVbo=0;waterAreaVbo=0;districtBoundaryVbo=0;routeVbo=0
        terrainCount=0;roadCount=0;buildingCount=0;roofCount=0;facadeCount=0;waterCount=0;waterAreaCount=0;districtBoundaryCount=0;routeCount=0
    }

    /** Request pathfinding away from the OpenGL render thread. */
    private fun updateRoute() {
        if(routeRequestPending)return
        val start=RoadPoint(player.x,player.z)
        val target=RoadPoint(missionTarget.x,missionTarget.z)
        routeRequestPending=true
        lastRouteAt=elapsed
        routeExecutor.execute {
            try {
                val route=roadGraph.findRoute(start,target)
                pendingRouteResult.set(PendingRouteResult(start,target,route))
            } catch(_:Throwable) {
                pendingRouteResult.set(PendingRouteResult(start,target,null))
            } finally {
                routeRequestPending=false
            }
        }
    }

    /** GPU buffer mutation stays on the GL thread; stale background results are discarded. */
    private fun applyPendingRoute() {
        val result=pendingRouteResult.getAndSet(null)?:return
        val targetNow=missionTarget
        val playerMoved=hypot(player.x-result.start.x,player.z-result.start.z)>18f
        val targetChanged=hypot(targetNow.x-result.target.x,targetNow.z-result.target.z)>1f
        if(playerMoved||targetChanged) {
            lastRouteAt=-10f
            return
        }
        val route=result.route
        val vertices=mutableListOf<Float>()
        if(route!=null) for(i in 1 until route.points.size) {
            val a=route.points[i-1]; val b=route.points[i]
            addVertex(vertices,a.x,terrainAt(a.x,a.z)+.42f,a.z)
            addVertex(vertices,b.x,terrainAt(b.x,b.z)+.42f,b.z)
        }
        val routeData=makeBuffer(vertices)
        routeCount=vertices.size/3
        if(routeCount>0) {
            if(routeVbo==0) routeVbo=uploadBuffer(routeData,GLES20.GL_DYNAMIC_DRAW)
            else {
                GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,routeVbo)
                GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER,routeData.capacity()*4,routeData,GLES20.GL_DYNAMIC_DRAW)
                GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,0)
            }
        }
        GameTelemetry.targetX=result.target.x
        GameTelemetry.targetZ=result.target.z
        GameTelemetry.routeDistanceMeters=route?.distanceMeters?:hypot(result.target.x-player.x,result.target.z-player.z)
        GameTelemetry.routeMode=if(route!=null) "ROAD" else "DIR"
        GameTelemetry.routePoints=route?.points?:emptyList()
    }

    private fun coordinate(value:JSONArray)=WorldProjection.toLocal(value.optDouble(0),value.optDouble(1))
    private fun terrainAt(x:Float,z:Float):Float {
        val tile=terrainChunks.firstOrNull{x>=it.minX&&x<=it.minX+(it.width-1)*it.spacing&&z>=it.minZ&&z<=it.minZ+(it.height-1)*it.spacing}?:return 0f
        val gx=((x-tile.minX)/tile.spacing).coerceIn(0f,(tile.width-1).toFloat())
        val gz=((z-tile.minZ)/tile.spacing).coerceIn(0f,(tile.height-1).toFloat())
        val x0=floor(gx).toInt(); val z0=floor(gz).toInt(); val x1=min(x0+1,tile.width-1); val z1=min(z0+1,tile.height-1)
        fun sample(c:Int,r:Int):Float { val v=tile.heights.getOrElse(r*tile.width+c){tile.nodata}; return if(v==tile.nodata)76f else v.toFloat() }
        val tx=gx-x0; val tz=gz-z0
        val a=sample(x0,z0)*(1f-tx)+sample(x1,z0)*tx; val b=sample(x0,z1)*(1f-tx)+sample(x1,z1)*tx
        return ((a*(1f-tz)+b*tz)-76f)*.35f
    }
    private fun addTerrainMesh(out:MutableList<Float>,tile:TerrainChunk) {
        for(row in 0 until tile.height-1) for(col in 0 until tile.width-1) {
            val x0=tile.minX+col*tile.spacing; val x1=x0+tile.spacing
            val z0=tile.minZ+row*tile.spacing; val z1=z0+tile.spacing
            val y00=terrainAtTile(tile,col,row); val y10=terrainAtTile(tile,col+1,row)
            val y01=terrainAtTile(tile,col,row+1); val y11=terrainAtTile(tile,col+1,row+1)
            addTriangle(out,x0,y00,z0,x1,y10,z0,x1,y11,z1); addTriangle(out,x0,y00,z0,x1,y11,z1,x0,y01,z1)
        }
    }
    private fun terrainAtTile(t:TerrainChunk,c:Int,r:Int):Float {
        val v=t.heights.getOrElse(r*t.width+c){t.nodata}; return if(v==t.nodata)0f else (v-76f)*.35f
    }
    private fun roadWidth(tags:JSONObject):Float {
        val declared=tags.optString("width","").replace("m","").toFloatOrNull()
        if(declared!=null) return declared.coerceIn(2.5f,18f)
        return when(tags.optString("highway")){"motorway","trunk"->11f;"primary"->8f;"secondary","tertiary"->6f;else->4f}
    }
    private fun addRoadRibbon(out:MutableList<Float>,ax:Float,az:Float,bx:Float,bz:Float,width:Float) {
        val dx=bx-ax; val dz=bz-az; val len=hypot(dx,dz); if(len<.5f||len>1200f)return
        val px=-dz/len*width*.5f; val pz=dx/len*width*.5f
        val ya=terrainAt(ax,az)+.12f; val yb=terrainAt(bx,bz)+.12f
        addTriangle(out,ax+px,ya,az+pz,ax-px,ya,az-pz,bx-px,yb,bz-pz)
        addTriangle(out,ax+px,ya,az+pz,bx-px,yb,bz-pz,bx+px,yb,bz+pz)
    }
    private fun addBuilding(walls:MutableList<Float>,roofs:MutableList<Float>,windows:MutableList<Float>,
                            polygon:List<WorldProjection.LocalPoint>,base:Float,height:Float) {
        val ring=PolygonTriangulator.normalize(polygon); if(ring.size<3)return
        val cx=ring.map{it.x}.average().toFloat(); val cz=ring.map{it.z}.average().toFloat()
        val footprintWidth=ring.maxOf{it.x}-ring.minOf{it.x}
        val footprintDepth=ring.maxOf{it.z}-ring.minOf{it.z}
        var entranceA=ring[0]; var entranceB=ring[1]; var longestEdge=0f
        for(i in ring.indices) {
            val a=ring[i]; val b=ring[(i+1)%ring.size]
            val edgeLength=hypot(b.x-a.x,b.z-a.z)
            if(edgeLength>longestEdge) { longestEdge=edgeLength; entranceA=a; entranceB=b }
            addTriangle(walls,a.x,base,a.z,b.x,base,b.z,b.x,base+height,b.z)
            addTriangle(walls,a.x,base,a.z,b.x,base+height,b.z,a.x,base+height,a.z)
            addFacadeWindows(windows,a,b,cx,cz,base,height)
        }
        if(longestEdge>=2.8f && height>=2.5f) addFacadeDoor(windows,entranceA,entranceB,cx,cz,base)
        val roofTriangles=PolygonTriangulator.triangulate(ring)
        for(i in roofTriangles.indices step 3) {
            val a=ring[roofTriangles[i]]; val b=ring[roofTriangles[i+1]]; val c=ring[roofTriangles[i+2]]
            addTriangle(roofs,a.x,base+height,a.z,b.x,base+height,b.z,c.x,base+height,c.z)
        }
        // Larger multi-storey footprints receive a small rooftop utility housing for skyline variation.
        if(height>=7.5f && footprintWidth>=6f && footprintDepth>=6f)
            addRoofUtilityBox(roofs,cx,base+height,cz,1.15f,.55f,.92f)
    }

    private fun addRoofUtilityBox(out:MutableList<Float>,x:Float,base:Float,z:Float,width:Float,height:Float,depth:Float) {
        val x0=x-width*.5f; val x1=x+width*.5f
        val z0=z-depth*.5f; val z1=z+depth*.5f
        val y0=base; val y1=base+height
        addTriangle(out,x0,y0,z0,x1,y0,z0,x1,y1,z0); addTriangle(out,x0,y0,z0,x1,y1,z0,x0,y1,z0)
        addTriangle(out,x1,y0,z1,x0,y0,z1,x0,y1,z1); addTriangle(out,x1,y0,z1,x0,y1,z1,x1,y1,z1)
        addTriangle(out,x0,y0,z1,x0,y0,z0,x0,y1,z0); addTriangle(out,x0,y0,z1,x0,y1,z0,x0,y1,z1)
        addTriangle(out,x1,y0,z0,x1,y0,z1,x1,y1,z1); addTriangle(out,x1,y0,z0,x1,y1,z1,x1,y1,z0)
        addTriangle(out,x0,y1,z0,x1,y1,z0,x1,y1,z1); addTriangle(out,x0,y1,z0,x1,y1,z1,x0,y1,z1)
    }

    private fun addFacadeDoor(out:MutableList<Float>,a:WorldProjection.LocalPoint,b:WorldProjection.LocalPoint,
                              centerX:Float,centerZ:Float,base:Float) {
        val dx=b.x-a.x; val dz=b.z-a.z; val length=hypot(dx,dz)
        if(length<2.8f)return
        val ux=dx/length; val uz=dz/length
        val midX=(a.x+b.x)*.5f; val midZ=(a.z+b.z)*.5f
        val nx0=midX-centerX; val nz0=midZ-centerZ; val normalLength=max(.001f,hypot(nx0,nz0))
        val nx=nx0/normalLength*.055f; val nz=nz0/normalLength*.055f
        val halfWidth=.46f
        val leftX=midX-ux*halfWidth+nx; val leftZ=midZ-uz*halfWidth+nz
        val rightX=midX+ux*halfWidth+nx; val rightZ=midZ+uz*halfWidth+nz
        val top=base+2.12f
        addTriangle(out,leftX,base+.04f,leftZ,rightX,base+.04f,rightZ,rightX,top,rightZ)
        addTriangle(out,leftX,base+.04f,leftZ,rightX,top,rightZ,leftX,top,leftZ)
        // A narrow transom gives the entrance a readable upper panel at street scale.
        val panelY=base+1.82f
        addTriangle(out,leftX,panelY,leftZ,rightX,panelY,rightZ,rightX,panelY+.035f,rightZ)
        addTriangle(out,leftX,panelY,leftZ,rightX,panelY+.035f,rightZ,leftX,panelY+.035f,leftZ)
    }
    private fun addFacadeWindows(out:MutableList<Float>,a:WorldProjection.LocalPoint,b:WorldProjection.LocalPoint,
                                 centerX:Float,centerZ:Float,base:Float,height:Float) {
        val dx=b.x-a.x; val dz=b.z-a.z; val length=hypot(dx,dz)
        if(length<5f||height<5.2f)return
        val columns=floor(length/4f).toInt().coerceIn(1,4)
        val rows=floor((height-1.8f)/2.8f).toInt().coerceIn(1,6)
        val ux=dx/length; val uz=dz/length
        val midX=(a.x+b.x)*.5f; val midZ=(a.z+b.z)*.5f
        val nx0=midX-centerX; val nz0=midZ-centerZ; val normalLength=max(.001f,hypot(nx0,nz0))
        val nx=nx0/normalLength*.035f; val nz=nz0/normalLength*.035f
        val halfWidth=min(.58f,length/columns*.22f); val halfHeight=.43f
        for(row in 0 until rows) for(column in 0 until columns) {
            val along=length*(column+.5f)/columns
            val px=a.x+ux*along+nx; val pz=a.z+uz*along+nz
            val y=base+1.45f+row*2.65f
            if(y+halfHeight>base+height-.25f)continue
            val lx=px-ux*halfWidth; val lz=pz-uz*halfWidth
            val rx=px+ux*halfWidth; val rz=pz+uz*halfWidth
            addTriangle(out,lx,y-halfHeight,lz,rx,y-halfHeight,rz,rx,y+halfHeight,rz)
            addTriangle(out,lx,y-halfHeight,lz,rx,y+halfHeight,rz,lx,y+halfHeight,lz)
        }
    }
    private fun addTriangle(o:MutableList<Float>,ax:Float,ay:Float,az:Float,bx:Float,by:Float,bz:Float,cx:Float,cy:Float,cz:Float) {
        addVertex(o,ax,ay,az); addVertex(o,bx,by,bz); addVertex(o,cx,cy,cz)
    }
    private fun addVertex(o:MutableList<Float>,x:Float,y:Float,z:Float){o.add(x);o.add(y);o.add(z)}

    private fun drawStatic(vbo:Int,count:Int,mode:Int,r:Float,g:Float,b:Float,a:Float) {
        if(count==0||vbo==0)return
        GLES20.glUseProgram(program); GLES20.glUniformMatrix4fv(mvpUniform,1,false,viewProjection,0)
        GLES20.glUniform4f(colorUniform,r*ambientLight,g*ambientLight,b*ambientLight,a); GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,vbo)
        GLES20.glEnableVertexAttribArray(positionAttribute)
        GLES20.glVertexAttribPointer(positionAttribute,3,GLES20.GL_FLOAT,false,0,0)
        GLES20.glDisableVertexAttribArray(shadeAttribute); GLES20.glVertexAttrib1f(shadeAttribute,1f)
        GLES20.glDrawArrays(mode,0,count); GLES20.glDisableVertexAttribArray(positionAttribute)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,0)
    }
    private fun drawHumanoid(
        x:Float,y:Float,z:Float,yaw:Float,phase:Float,moving:Boolean,sprinting:Boolean,crouched:Boolean,
        skinR:Float,skinG:Float,skinB:Float,shirtR:Float,shirtG:Float,shirtB:Float,
        pantsR:Float,pantsG:Float,pantsB:Float,quality:Int
    ) {
        val gait=if(sprinting)10.5f else 6.2f
        val stride=if(moving)sin(elapsed*gait+phase)*(if(sprinting).48f else .30f) else sin(elapsed*1.6f+phase)*.012f
        val bob=if(moving)abs(sin(elapsed*gait*2f+phase))*(if(sprinting).045f else .022f) else sin(elapsed*1.8f+phase)*.008f
        val bodyScale=if(crouched).78f else 1f
        fun part(lx:Float,ly:Float,lz:Float,sx:Float,sy:Float,sz:Float,red:Float,green:Float,blue:Float,pitch:Float=0f,extraYaw:Float=0f,round:Boolean=false) {
            val wx=x+cos(yaw)*lx+sin(yaw)*lz
            val wz=z-sin(yaw)*lx+cos(yaw)*lz
            if(round) drawEllipsoid(wx,y+ly*bodyScale+bob,wz,sx,sy*bodyScale,sz,yaw+extraYaw,red,green,blue)
            else drawBox(wx,y+ly*bodyScale+bob,wz,sx,sy*bodyScale,sz,yaw+extraYaw,red,green,blue,pitch)
        }
        if(quality<=0) {
            part(0f,.91f,0f,.43f,.90f,.29f,shirtR,shirtG,shirtB)
            part(0f,1.52f,0f,.27f,.30f,.25f,skinR,skinG,skinB)
            part(-.12f,.30f,0f,.15f,.52f,.18f,pantsR,pantsG,pantsB,-stride)
            part(.12f,.30f,0f,.15f,.52f,.18f,pantsR,pantsG,pantsB,stride)
            return
        }
        // Torso, pelvis and neck use separate proportions so clothing reads as a body, not one block.
        part(0f,1.02f,0f,.43f,.58f,.27f,shirtR,shirtG,shirtB,pitch=if(sprinting).035f else 0f)
        part(0f,.66f,0f,.35f,.25f,.25f,pantsR,pantsG,pantsB)
        part(0f,1.35f,0f,.12f,.13f,.13f,skinR,skinG,skinB,round=true)
        part(0f,1.56f,0f,.25f,.31f,.24f,skinR,skinG,skinB,round=true)
        // Hair and facial landmarks are intentionally simple, with a consistent forward-facing profile.
        part(0f,1.72f,.012f,.26f,.085f,.25f,.12f,.085f,.055f,round=true)
        if(quality>=2) {
            part(-.065f,1.59f,-.124f,.035f,.025f,.018f,.055f,.045f,.035f)
            part(.065f,1.59f,-.124f,.035f,.025f,.018f,.055f,.045f,.035f)
            part(0f,1.54f,-.139f,.035f,.045f,.025f,skinR*.88f,skinG*.84f,skinB*.80f)
            part(-.137f,1.57f,0f,.035f,.075f,.065f,skinR,skinG,skinB)
            part(.137f,1.57f,0f,.035f,.075f,.065f,skinR,skinG,skinB)
        }
        val armSwing=if(moving)stride*.82f else 0f
        part(-.29f,1.14f,0f,.14f,.36f,.15f,shirtR*.92f,shirtG*.92f,shirtB*.92f,pitch=armSwing)
        part(.29f,1.14f,0f,.14f,.36f,.15f,shirtR*.92f,shirtG*.92f,shirtB*.92f,pitch=-armSwing)
        part(-.30f,.88f,-armSwing*.07f,.115f,.30f,.12f,skinR,skinG,skinB,pitch=armSwing*.55f,round=true)
        part(.30f,.88f,armSwing*.07f,.115f,.30f,.12f,skinR,skinG,skinB,pitch=-armSwing*.55f,round=true)
        part(-.125f,.31f,0f,.15f,.49f,.17f,pantsR,pantsG,pantsB,pitch=-stride)
        part(.125f,.31f,0f,.15f,.49f,.17f,pantsR,pantsG,pantsB,pitch=stride)
        part(-.125f,.075f,-.055f,.17f,.13f,.29f,.075f,.07f,.065f,pitch=-stride*.35f)
        part(.125f,.075f,-.055f,.17f,.13f,.29f,.075f,.07f,.065f,pitch=stride*.35f)
    }

    private fun drawPlayer(x:Float,y:Float,z:Float,yaw:Float,crouched:Boolean,moving:Boolean,sprinting:Boolean) {
        drawHumanoid(x,y,z,yaw,0f,moving,sprinting,crouched,.70f,.52f,.42f,.13f,.31f,.36f,.13f,.15f,.17f,2)
    }
    private fun drawVehicle(x:Float,z:Float,yaw:Float,nightFactor:Float=0f) {
        val y=terrainAt(x,z)
        drawBox(x,y+.65f,z,2.1f,.75f,4.1f,yaw,.18f,.24f,.25f)
        drawBox(x,y+1.15f,z-.25f,1.65f,.8f,1.85f,yaw,.48f,.55f,.54f)
        for(side in listOf(-1f,1f)) for(front in listOf(-1f,1f)) {
            val lx=x+cos(yaw)*side*1f+sin(yaw)*front*1.35f
            val lz=z-sin(yaw)*side*1f+cos(yaw)*front*1.35f
            drawBox(lx,y+.35f,lz,.48f,.48f,.75f,yaw,.06f,.07f,.07f)
        }
        val glow=nightFactor.coerceIn(0f,1f)
        for(side in listOf(-1f,1f)) {
            val frontX=x+cos(yaw)*side*.68f-sin(yaw)*1.88f
            val frontZ=z-sin(yaw)*side*.68f-cos(yaw)*1.88f
            val rearX=x+cos(yaw)*side*.68f+sin(yaw)*1.88f
            val rearZ=z-sin(yaw)*side*.68f+cos(yaw)*1.88f
            if(glow>.05f) drawBox(frontX,y+.79f,frontZ,.25f,.12f,.08f,yaw,.98f*glow,.86f*glow,.58f*glow,emissive=true)
            drawBox(rearX,y+.78f,rearZ,.22f,.12f,.08f,yaw,.48f,.035f,.025f)
        }
    }
    private fun spawnHostiles() {
        hostiles.clear()
        val action=NativeMissionCatalog.step(missionIndex,storyFlags).actionType
        if(action!=MissionActionType.COMBAT && action!=MissionActionType.PROTECT) return
        val center=missionTarget
        val roadPoints=roadPaths.flatMap { it }
        val spawnPoints=HostileSpawnPlanner.plan(
            target=RoadPoint(center.x,center.z),
            roadPoints=roadPoints,
            isBlocked={ x,z -> isPointBlocked(x,z,1f) }
        )
        spawnPoints.forEachIndexed{index,p->hostiles.add(Hostile(p.x,p.z,index*.91f))}
        if(hostiles.isEmpty()) GameTelemetry.notice="Qarsılaslar ushın qáwipsiz orın tabılmadı"
    }
    private fun performMeleeAttack() {
        player=player.copy(yaw=cameraYaw)
        if(!CombatEngine.cooldownReady(elapsed,lastMeleeAt))return
        lastMeleeAt=elapsed
        val target=hostiles.filter{it.health>0&&CombatEngine.canMeleeHit(player.x,player.z,player.yaw,it.x,it.z)}
            .minByOrNull{hypot(it.x-player.x,it.z-player.z)}
        if(target!=null) {
            target.health=CombatEngine.applyDamage(target.health,35)
            GameTelemetry.notice=if(target.health==0)"Qarsılas jeńildi" else "Qarsılasqa zıyan jetti · ${target.health} HP"
            return
        }
        val civilian=pedestrians.filter{CombatEngine.canMeleeHit(player.x,player.z,player.yaw,it.x,it.z)}
            .minByOrNull{hypot(it.x-player.x,it.z-player.z)}
        if(civilian==null) GameTelemetry.notice="Urıw jetpedi · jaqınlaw yamasa nısanaǵa burılıń"
        else {
            val dx=civilian.x-player.x; val dz=civilian.z-player.z
            civilian.heading=atan2(dx,-dz); civilian.panicSeconds=10f
            policeState=PoliceSystem.reportCrime(policeState,CrimeType.ASSAULT)
            GameTelemetry.notice="Puqaraga hújim · polis xabardar etildi"
        }
    }
    private fun updateHostiles(dt:Float) {
        for(enemy in hostiles) {
            if(enemy.health<=0)continue
            val dx=player.x-enemy.x; val dz=player.z-enemy.z
            val distance=hypot(dx,dz)
            if(distance<PlayerMotion.awarenessDistance(playerCrouched)) {
                enemy.x+=dx/max(distance,.001f)*1.35f*dt
                enemy.z+=dz/max(distance,.001f)*1.35f*dt
            } else {
                enemy.x+=sin(elapsed*.7f+enemy.phase)*.28f*dt
                enemy.z+=cos(elapsed*.7f+enemy.phase)*.28f*dt
            }
            if(isPointBlocked(enemy.x,enemy.z,.45f)) { enemy.x-=dx/max(distance,.001f)*1.8f*dt; enemy.z-=dz/max(distance,.001f)*1.8f*dt }
            if(distance<1.75f && CombatEngine.damageWindowReady(elapsed,lastPlayerDamageAt)) {
                playerHealth=(playerHealth-8).coerceAtLeast(0)
                lastPlayerDamageAt=elapsed
                GameTelemetry.notice="Qarsılas hujımı · HP: $playerHealth"
            }
        }
        hostiles.removeAll{it.health<=0}
    }
    private fun updatePolice(dt:Float,playerSpeed:Float) {
        if(policeState.arrested) {
            arrestResetSeconds-=dt
            if(arrestResetSeconds<=0f) {
                val station=globalMissionPois.asSequence().filter{it.kind.equals("police",true)}
                    .minByOrNull{hypot(it.x-player.x,it.z-player.z)}
                val respawn=station?.let{MotionState(it.x,it.z,0f)} ?: MotionState(-43f,65f,0f)
                player=respawn; inVehicle=false; vehicleSpeed=0f; vehicleX=player.x; vehicleZ=player.z
                policeState=PoliceState(); policeOfficers.clear(); policeVehicle=null
                GameTelemetry.notice="Polis bóliminde azat etildi"
            }
            GameTelemetry.wantedLevel=0
            return
        }
        if(policeState.pursuitActive && policeOfficers.isEmpty() && policeVehicle==null) {
            policeVehicle=PoliceVehicleMotion.dispatch(roadPaths,player.x,player.z)?.let {
                PoliceVehicle(it,12.5f+policeState.wantedLevel*.8f)
            }
            val roadPoints=roadPaths.asSequence().flatMap{it.asSequence()}.toList()
            val count=if(policeState.wantedLevel>=4)2 else 1
            repeat(count) { index ->
                val point=PolicePursuitMotion.dispatchPoint(player.x,player.z,roadPoints) { x,z ->
                    isPointBlocked(x,z,.7f) || policeOfficers.any{hypot(it.x-x,it.z-z)<8f}
                } ?: return@repeat
                policeOfficers.add(PoliceOfficer(point.x,point.z,atan2(player.x-point.x,-(player.z-point.z)),elapsed+index,5.1f+index*.35f))
            }
            GameTelemetry.notice=if(policeVehicle!=null)"POLIS: ekip hám patrul avtomobili jiberildi" else "POLIS: piyadalar toparı jiberildi"
        }
        policeVehicle?.let { unit ->
            val moved=PoliceVehicleMotion.advance(unit.state,unit.speed*dt)
            if(moved==null) policeVehicle=null else unit.state=moved
        }
        for(officer in policeOfficers) {
            val next=PolicePursuitMotion.approach(officer.x,officer.z,officer.heading,player.x,player.z,dt,officer.speed) { x,z ->
                isPointBlocked(x,z,.55f)
            }
            officer.x=next.x; officer.z=next.z; officer.heading=next.heading
        }
        val nearest=policeOfficers.minByOrNull{hypot(it.x-player.x,it.z-player.z)}
        val footDistance=nearest?.let{hypot(it.x-player.x,it.z-player.z)} ?: Float.POSITIVE_INFINITY
        val carDistance=policeVehicle?.let{hypot(it.state.x-player.x,it.state.z-player.z)} ?: Float.POSITIVE_INFINITY
        val carIsNearest=carDistance<footDistance
        if(elapsed-lastPoliceLosCheck>=.25f) {
            policeHasLineOfSight=when {
                carIsNearest -> policeVehicle?.state?.let{car->
                    PolicePursuitMotion.hasLineOfSight(car.x,car.z,player.x,player.z){x,z->isPointBlocked(x,z,.22f)}
                } ?: false
                nearest!=null -> PolicePursuitMotion.hasLineOfSight(nearest.x,nearest.z,player.x,player.z){x,z->isPointBlocked(x,z,.22f)}
                else -> false
            }
            lastPoliceLosCheck=elapsed
        }
        val nearestDistance=min(footDistance,carDistance)
        val result=PoliceSystem.tick(policeState,dt,playerSpeed,nearestDistance,policeHasLineOfSight)
        policeState=result.state
        if(result.arrestTriggered) {
            arrestResetSeconds=4f
            GameTelemetry.notice="QOLǴA TÚSTIŃIZ · Polis bólimine jetkeriledi"
        } else if(!policeState.pursuitActive) {
            policeOfficers.clear()
            policeVehicle=null
        }
        GameTelemetry.wantedLevel=policeState.wantedLevel
    }
    private fun drawPoliceOfficers() {
        for(officer in policeOfficers) {
            if(hypot(officer.x-player.x,officer.z-player.z)>150f)continue
            val y=terrainAt(officer.x,officer.z)
            drawHumanoid(officer.x,y,officer.z,officer.heading,officer.phase,true,false,false,
                .66f,.49f,.38f,.08f,.20f,.48f,.08f,.10f,.16f,2)
            drawBox(officer.x,y+1.91f,officer.z,.34f,.10f,.31f,officer.heading,.06f,.12f,.27f)
        }
    }
    private fun drawPoliceVehicle() {
        val unit=policeVehicle?:return
        if(hypot(unit.state.x-player.x,unit.state.z-player.z)>190f)return
        val x=unit.state.x; val z=unit.state.z; val yaw=unit.state.yaw
        val y=terrainAt(x,z)
        drawVehicle(x,z,yaw,1f-lighting.daylight.toFloat())
        drawBox(x,y+1.61f,z-.15f,.74f,.12f,.42f,yaw,.035f,.045f,.055f)
        val pulse=if((elapsed*5f).toInt()%2==0)1f else .18f
        drawBox(x-.23f,y+1.72f,z-.15f,.28f,.12f,.18f,yaw,pulse,.035f,.025f,emissive=true)
        drawBox(x+.23f,y+1.72f,z-.15f,.28f,.12f,.18f,yaw,.025f,.12f,pulse,emissive=true)
    }

    private fun updateTraffic(dt:Float) {
        if(elapsed-lastTrafficRefresh>12f || (ambientTraffic.isEmpty() && lastTrafficRefresh<0f)) {
            ambientTraffic.clear()
            val candidates=roadPaths.asSequence()
                .filter{it.size>=3}
                .map{road -> road to road.minOf{hypot(it.x-player.x,it.z-player.z)}}
                .filter{(road,distance)->distance<115f && road.zipWithNext().sumOf{hypot((it.second.x-it.first.x).toDouble(),(it.second.z-it.first.z).toDouble())}>95.0}
                .sortedBy{it.second}
                .take(GraphicsProfiles.forQuality(GameSettings.graphicsQuality).trafficVehicleLimit)
                .toList()
            for((index,item) in candidates.withIndex()) {
                val road=item.first
                val direction=if(index%2==0)1 else -1
                val nearest=road.indices.minByOrNull{hypot(road[it].x-player.x,road[it].z-player.z)}?:continue
                val segment=if(direction>0)nearest.coerceIn(0,road.lastIndex-1) else nearest.coerceIn(1,road.lastIndex)
                val start=road[segment]
                val end=road[segment+direction]
                val yaw=atan2(end.x-start.x,end.z-start.z)
                ambientTraffic.add(AmbientTrafficCar(road,segment,0f,4.0f+index*.85f,direction,start.x,start.z,yaw))
            }
            lastTrafficRefresh=elapsed
        }
        for(car in ambientTraffic) {
            val next=TrafficPathMotion.advance(car.path,car.segment,car.progress,car.direction,car.speed*dt) ?: continue
            car.segment=next.segment
            car.progress=next.progress
            car.direction=next.direction
            car.x=next.x
            car.z=next.z
            car.yaw=next.yaw
        }
        ambientTraffic.removeAll{hypot(it.x-player.x,it.z-player.z)>180f}
    }

    private fun updatePedestrians(dt:Float) {
        val hour=WorldClock.hourOfDay(worldTimeSeconds)
        for(npc in pedestrians) {
            val distanceToPlayer=hypot(npc.x-player.x,npc.z-player.z)
            val interval=NpcUpdateCadence.intervalSeconds(distanceToPlayer)
            val (stepDelta,remainder)=NpcUpdateCadence.consumeElapsed(npc.lodAccumulator,dt,interval)
            npc.lodAccumulator=remainder
            if(stepDelta<interval) continue
            // Cap catch-up to avoid a large teleport after a long pause or dropped frames.
            val simDt=stepDelta.coerceAtMost(.75f)
            if(npc.panicSeconds>0f) {
                npc.panicSeconds=(npc.panicSeconds-simDt).coerceAtLeast(0f)
                val dx=npc.x-player.x; val dz=npc.z-player.z
                val distance=max(hypot(dx,dz),.001f)
                val nx=npc.x+dx/distance*npc.speed*2.1f*simDt
                val nz=npc.z+dz/distance*npc.speed*2.1f*simDt
                if(!isPointBlocked(nx,nz,.35f) && ambientTraffic.none{hypot(nx-it.x,nz-it.z)<2f}) {
                    npc.x=nx; npc.z=nz; npc.heading=atan2(dx,-dz)
                }
                continue
            }
            if(!NpcSchedule.isOutdoors(npc.kind,hour)) {
                // At closing time, ambient pedestrians return to their source POI and rest.
                val dx=npc.originX-npc.x; val dz=npc.originZ-npc.z
                val distance=hypot(dx,dz)
                if(distance>1.1f) {
                    val step=min(distance,npc.speed*.72f*simDt)
                    val nx=npc.x+dx/distance*step; val nz=npc.z+dz/distance*step
                    if(!isPointBlocked(nx,nz,.35f) && ambientTraffic.none{hypot(nx-it.x,nz-it.z)<2.0f}) {
                        npc.x=nx; npc.z=nz; npc.heading=atan2(dx,-dz)
                    }
                } else {
                    // Rebuild a fresh local route on the next outdoor schedule.
                    npc.walkPath=emptyList()
                    npc.walkWaypoint=0
                }
                npc.stateTimer=0f
                continue
            }
            if(npc.walkPath.size>=2) {
                if(npc.walkWaypoint !in npc.walkPath.indices) {
                    npc.walkWaypoint=npc.walkWaypoint.coerceIn(0,npc.walkPath.lastIndex)
                    npc.walkDirection=if(npc.walkWaypoint==0)1 else -1
                }
                var nextWaypoint=npc.walkWaypoint+if(npc.walkDirection<0)-1 else 1
                if(nextWaypoint !in npc.walkPath.indices) {
                    npc.walkDirection=-npc.walkDirection
                    nextWaypoint=npc.walkWaypoint+npc.walkDirection
                }
                val target=npc.walkPath[nextWaypoint]
                val dx=target.x-npc.x; val dz=target.z-npc.z
                val distance=hypot(dx,dz)
                if(distance<.8f) {
                    npc.walkWaypoint=nextWaypoint
                } else {
                    val step=min(distance,npc.speed*simDt)
                    val nx=npc.x+dx/distance*step
                    val nz=npc.z+dz/distance*step
                    if(!isPointBlocked(nx,nz,.35f) && ambientTraffic.none{hypot(nx-it.x,nz-it.z)<2.0f}) {
                        npc.x=nx; npc.z=nz; npc.heading=atan2(dx,-dz)
                    } else {
                        // Keep the NPC safe if the approximate sidewalk is blocked.
                        npc.walkPath=emptyList()
                        npc.heading+=2.25f
                    }
                }
                continue
            }
            npc.stateTimer+=simDt
            if(npc.stateTimer>2.4f+(npc.phase%1.7f)) {
                npc.heading+=sin(npc.phase+npc.stateTimer)*1.15f
                npc.stateTimer=0f
            }
            val nx=npc.x+sin(npc.heading)*npc.speed*simDt
            val nz=npc.z-cos(npc.heading)*npc.speed*simDt
            val fromHome=hypot(nx-npc.originX,nz-npc.originZ)
            if(fromHome>13f||isPointBlocked(nx,nz,.35f)||ambientTraffic.any{hypot(nx-it.x,nz-it.z)<2.0f}) npc.heading+=2.25f
            else { npc.x=nx; npc.z=nz }
        }
    }
    private fun dialogueFor(npc:Pedestrian):String = when(npc.kind) {
        "school","kindergarten" -> "Jolawshı: Mektep jaǵında abaylap júriń."
        "shop","supermarket","marketplace" -> "Jolawshı: Bazardıń jaǵındaǵı kóshelerdi jaqsı bilesiz be?"
        "cafe","restaurant" -> "Jolawshı: Qaladaǵı eski kóshelerdi izlep júrmin."
        else -> "Jolawshı: Nókiste adamnan jol sorawǵa boladı."
    }
    private fun drawPedestrians() {
        val hour=WorldClock.hourOfDay(worldTimeSeconds)
        for(npc in pedestrians) {
            val distance=hypot(npc.x-player.x,npc.z-player.z)
            val profile=GraphicsProfiles.forQuality(GameSettings.graphicsQuality)
            val drawDistance=profile.pedestrianDistanceMeters
            if(distance>drawDistance) continue
            if(!NpcSchedule.isOutdoors(npc.kind,hour) && distance>15f) continue
            val palette=when(npc.kind) {
                "school","kindergarten" -> floatArrayOf(.66f,.49f,.38f,.22f,.30f,.48f,.12f,.16f,.22f)
                "shop","supermarket","marketplace" -> floatArrayOf(.62f,.44f,.33f,.36f,.24f,.13f,.17f,.18f,.20f)
                "cafe","restaurant" -> floatArrayOf(.72f,.54f,.43f,.28f,.20f,.16f,.20f,.19f,.17f)
                else -> {
                    val variant=(npc.phase.toInt().absoluteValue%4)
                    when(variant) {
                        0 -> floatArrayOf(.70f,.52f,.40f,.16f,.29f,.22f,.15f,.16f,.19f)
                        1 -> floatArrayOf(.57f,.39f,.29f,.31f,.18f,.16f,.22f,.22f,.24f)
                        2 -> floatArrayOf(.76f,.59f,.47f,.18f,.23f,.34f,.16f,.18f,.20f)
                        else -> floatArrayOf(.64f,.46f,.35f,.42f,.34f,.16f,.18f,.16f,.14f)
                    }
                }
            }
            val resting=!NpcSchedule.isOutdoors(npc.kind,hour) && hypot(npc.x-npc.originX,npc.z-npc.originZ)<=1.1f
            drawHumanoid(npc.x,terrainAt(npc.x,npc.z),npc.z,npc.heading,npc.phase,!resting,false,false,
                palette[0],palette[1],palette[2],palette[3],palette[4],palette[5],palette[6],palette[7],palette[8],
                when { distance<24f -> profile.nearCharacterDetail; distance<52f -> profile.midCharacterDetail; else -> 0 })
        }
    }
    private fun drawHostiles() {
        for(enemy in hostiles) {
            val facing=atan2(player.x-enemy.x,-(player.z-enemy.z))
            drawHumanoid(enemy.x,terrainAt(enemy.x,enemy.z),enemy.z,facing,enemy.phase,true,false,false,
                .66f,.48f,.37f,.48f,.12f,.10f,.12f,.13f,.14f,2)
        }
    }
    /**
     * Low-cost local street lamps are placed along the actual loaded road paths.
     * Only nearby lamps are cached; emissive lamp heads are a visual cue, not a fake
     * claim of real-time shadowed light propagation.
     */
    private fun drawStreetLights(nightFactor:Float) {
        if(nightFactor<.08f || roadPaths.isEmpty()) return
        if(elapsed-lastStreetLampRefresh>=2f || streetLampCache.isEmpty()) {
            streetLampCache.clear()
            val candidates=ArrayList<StreetLamp>()
            for(path in roadPaths) {
                if(path.size<2) continue
                var distanceToNext=18f
                for(i in 1 until path.size) {
                    val a=path[i-1]; val b=path[i]
                    val dx=b.x-a.x; val dz=b.z-a.z
                    val length=hypot(dx,dz)
                    if(length<.1f) continue
                    var along=distanceToNext
                    while(along<length && candidates.size<48) {
                        val x=a.x+dx*(along/length); val z=a.z+dz*(along/length)
                        val distance=hypot(x-player.x,z-player.z)
                        if(distance<82f) {
                            val side=if(((x.toInt() xor z.toInt()) and 1)==0)1f else -1f
                            val offset=side*4.2f
                            candidates.add(StreetLamp(x+(-dz/length)*offset,z+(dx/length)*offset,atan2(dx,dz)))
                        }
                        along+=36f
                    }
                    distanceToNext=(distanceToNext-length%36f+36f)%36f
                }
                if(candidates.size>=48) break
            }
            candidates.sortBy { hypot(it.x-player.x,it.z-player.z) }
            streetLampCache.addAll(candidates.take(GraphicsProfiles.forQuality(GameSettings.graphicsQuality).streetLampLimit))
            lastStreetLampRefresh=elapsed
        }
        val glow=nightFactor.coerceIn(0f,1f)
        for(lamp in streetLampCache) {
            val ground=terrainAt(lamp.x,lamp.z)
            drawBox(lamp.x,ground+2.7f,lamp.z,.10f,5.4f,.10f,lamp.yaw,.20f,.19f,.17f)
            drawBox(lamp.x,ground+5.35f,lamp.z,.58f,.13f,.22f,lamp.yaw,.22f,.21f,.18f)
            drawBox(lamp.x,ground+5.23f,lamp.z,.34f,.12f,.16f,lamp.yaw,.95f*glow,.69f*glow,.32f*glow,emissive=true)
        }
    }

    /** Render deterministic, camera-local precipitation in one dynamic GL draw call. */
    private fun drawWeatherEffects(weather:WeatherState) {
        val kind=weather.label
        val baseCount=when(kind) { "JAŃBIR"->84; "QAR"->54; "BORAN"->64; else->0 }
        val particleCount=(baseCount*weather.precipitation.toFloat().coerceIn(0f,1f)*GraphicsProfiles.forQuality(GameSettings.graphicsQuality).weatherParticleScale).toInt()
        if(particleCount==0 || weatherVbo==0) return
        val ground=terrainAt(player.x,player.z)
        val wind=weather.windSpeedMps.toFloat().coerceIn(0f,25f)
        val windX=sin(elapsed*.17f)*wind*.018f
        val windZ=cos(elapsed*.13f)*wind*.018f
        weatherBuffer.clear()
        var vertexCount=0
        for(i in 0 until particleCount) {
            val seed=i.toFloat()+1f
            fun noise(multiplier:Float):Float {
                val value=sin(seed*multiplier)*43758.5453f
                return value-kotlin.math.floor(value)
            }
            val x=player.x+(noise(12.9898f)-.5f)*58f
            val z=player.z+(noise(78.233f)-.5f)*58f
            val phase=(elapsed*(if(kind=="JAŃBIR")18f else if(kind=="QAR")3.4f else 5.2f)+noise(37.719f)*14f)%14f
            val y=ground+1.5f+phase
            val driftX=windX+(if(kind=="BORAN") .20f else .035f)
            val driftZ=windZ+(if(kind=="BORAN") -.11f else .012f)
            val fall=if(kind=="JAŃBIR") .72f else if(kind=="QAR") .20f else .10f
            weatherBuffer.put(x); weatherBuffer.put(y); weatherBuffer.put(z)
            weatherBuffer.put(x+driftX); weatherBuffer.put(y-fall); weatherBuffer.put(z+driftZ)
            vertexCount+=2
        }
        weatherBuffer.position(0)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,weatherVbo)
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER,vertexCount*3*4,weatherBuffer,GLES20.GL_DYNAMIC_DRAW)
        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(mvpUniform,1,false,viewProjection,0)
        val color=when(kind) {
            "JAŃBIR" -> floatArrayOf(.64f,.73f,.82f,.56f)
            "QAR" -> floatArrayOf(.92f,.95f,1f,.86f)
            else -> floatArrayOf(.72f,.62f,.43f,.48f)
        }
        GLES20.glUniform4f(colorUniform,color[0]*ambientLight,color[1]*ambientLight,color[2]*ambientLight,color[3])
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA,GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glEnableVertexAttribArray(positionAttribute)
        GLES20.glVertexAttribPointer(positionAttribute,3,GLES20.GL_FLOAT,false,0,0)
        GLES20.glDisableVertexAttribArray(shadeAttribute)
        GLES20.glVertexAttrib1f(shadeAttribute,1f)
        GLES20.glDrawArrays(GLES20.GL_LINES,0,vertexCount)
        GLES20.glDisableVertexAttribArray(positionAttribute)
        GLES20.glDisable(GLES20.GL_BLEND)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,0)
    }

    private fun sphereVertices():FloatArray {
        val values=ArrayList<Float>(10*14*6*4)
        val latitudeSegments=10
        val longitudeSegments=14
        fun vertex(latitude:Float,longitude:Float) {
            val y=cos(latitude)
            val ring=sin(latitude)
            val x=ring*cos(longitude)
            val z=ring*sin(longitude)
            values.add(x); values.add(y); values.add(z)
            values.add(.72f+.28f*((y+1f)*.5f))
        }
        for(lat in 0 until latitudeSegments) for(lon in 0 until longitudeSegments) {
            val lat0=PI.toFloat()*lat/latitudeSegments
            val lat1=PI.toFloat()*(lat+1)/latitudeSegments
            val lon0=2f*PI.toFloat()*lon/longitudeSegments
            val lon1=2f*PI.toFloat()*(lon+1)/longitudeSegments
            vertex(lat0,lon0); vertex(lat1,lon0); vertex(lat1,lon1)
            vertex(lat0,lon0); vertex(lat1,lon1); vertex(lat0,lon1)
        }
        return values.toFloatArray()
    }

    private fun drawEllipsoid(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,yaw:Float,r:Float,g:Float,b:Float) {
        if(sphereVbo==0 || sphereVertexCount==0) return
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z)
        Matrix.rotateM(model,0,yaw*180f/PI.toFloat(),0f,1f,0f)
        Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(mvp,0,viewProjection,0,model,0)
        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(mvpUniform,1,false,mvp,0)
        GLES20.glUniform4f(colorUniform,r*ambientLight,g*ambientLight,b*ambientLight,1f)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,sphereVbo)
        GLES20.glEnableVertexAttribArray(positionAttribute)
        GLES20.glVertexAttribPointer(positionAttribute,3,GLES20.GL_FLOAT,false,16,0)
        GLES20.glEnableVertexAttribArray(shadeAttribute)
        GLES20.glVertexAttribPointer(shadeAttribute,1,GLES20.GL_FLOAT,false,16,12)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,sphereVertexCount)
        GLES20.glDisableVertexAttribArray(positionAttribute); GLES20.glDisableVertexAttribArray(shadeAttribute)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,0)
    }

    private fun drawBox(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,yaw:Float,r:Float,g:Float,b:Float,pitch:Float=0f,emissive:Boolean=false) {
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z)
        Matrix.rotateM(model,0,yaw*180f/PI.toFloat(),0f,1f,0f)
        if(pitch!=0f) Matrix.rotateM(model,0,pitch*180f/PI.toFloat(),1f,0f,0f)
        Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(mvp,0,viewProjection,0,model,0)
        GLES20.glUseProgram(program); GLES20.glUniformMatrix4fv(mvpUniform,1,false,mvp,0); val lightFactor=if(emissive)1f else ambientLight; GLES20.glUniform4f(colorUniform,r*lightFactor,g*lightFactor,b*lightFactor,1f)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,cubeVbo)
        GLES20.glEnableVertexAttribArray(positionAttribute)
        GLES20.glVertexAttribPointer(positionAttribute,3,GLES20.GL_FLOAT,false,16,0)
        GLES20.glEnableVertexAttribArray(shadeAttribute)
        GLES20.glVertexAttribPointer(shadeAttribute,1,GLES20.GL_FLOAT,false,16,12)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36)
        GLES20.glDisableVertexAttribArray(positionAttribute); GLES20.glDisableVertexAttribArray(shadeAttribute)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,0)
    }
    private fun isBlocked(x:Float,z:Float):Boolean = isPointBlocked(x,z,if(inVehicle)1.6f else .8f)
    private fun isPointBlocked(x:Float,z:Float,radius:Float):Boolean = buildingIndex.blocks(x,z,radius)
    private fun uploadBuffer(buffer:FloatBuffer,usage:Int):Int {
        if(buffer.capacity()==0)return 0
        val ids=IntArray(1)
        GLES20.glGenBuffers(1,ids,0)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,ids[0])
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER,buffer.capacity()*4,buffer,usage)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,0)
        return ids[0]
    }
    private fun makeBuffer(values:List<Float>):FloatBuffer {
        val raw=ByteBuffer.allocateDirect(values.size*4).order(ByteOrder.nativeOrder()); val result=raw.asFloatBuffer()
        for(v in values)result.put(v); result.position(0); return result
    }
    private fun makeBuffer(values:FloatArray):FloatBuffer {
        val raw=ByteBuffer.allocateDirect(values.size*4).order(ByteOrder.nativeOrder()); val result=raw.asFloatBuffer()
        result.put(values); result.position(0); return result
    }
    private fun cubeVertices():FloatArray {
        val p=floatArrayOf(-.5f,-.5f,-.5f,.5f,-.5f,-.5f,.5f,.5f,-.5f,-.5f,.5f,-.5f,-.5f,-.5f,.5f,.5f,-.5f,.5f,.5f,.5f,.5f,-.5f,.5f,.5f)
        val f=intArrayOf(0,1,2,0,2,3,5,4,7,5,7,6,4,0,3,4,3,7,1,5,6,1,6,2,3,2,6,3,6,7,4,5,1,4,1,0)
        val faceShade=floatArrayOf(.72f,.92f,.78f,.88f,1.18f,.55f)
        val out=FloatArray(144); var k=0
        for(i in f.indices){
            val vertex=f[i]
            out[k++]=p[vertex*3];out[k++]=p[vertex*3+1];out[k++]=p[vertex*3+2]
            out[k++]=faceShade[i/6]
        }
        return out
    }
    private fun createProgram(vs:String,fs:String):Int {
        fun compile(type:Int,source:String):Int {
            val shader=GLES20.glCreateShader(type); GLES20.glShaderSource(shader,source); GLES20.glCompileShader(shader)
            val status=IntArray(1); GLES20.glGetShaderiv(shader,GLES20.GL_COMPILE_STATUS,status,0)
            if(status[0]==0){val error=GLES20.glGetShaderInfoLog(shader);GLES20.glDeleteShader(shader);throw IllegalStateException("Shader compile failed: $error")}
            return shader
        }
        val vertex=compile(GLES20.GL_VERTEX_SHADER,vs); val fragment=compile(GLES20.GL_FRAGMENT_SHADER,fs)
        val result=GLES20.glCreateProgram(); GLES20.glAttachShader(result,vertex); GLES20.glAttachShader(result,fragment); GLES20.glLinkProgram(result)
        val status=IntArray(1); GLES20.glGetProgramiv(result,GLES20.GL_LINK_STATUS,status,0)
        GLES20.glDeleteShader(vertex); GLES20.glDeleteShader(fragment)
        if(status[0]==0)throw IllegalStateException("Shader link failed: ${GLES20.glGetProgramInfoLog(result)}")
        return result
    }
}
