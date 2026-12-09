package uz.sinnaq.game

import android.content.Context

data class GameSaveData(
    val playerX:Float=-43f,
    val playerZ:Float=65f,
    val playerYaw:Float=0f,
    val cameraYaw:Float=0f,
    val missionIndex:Int=0,
    val inVehicle:Boolean=false,
    val vehicleX:Float=0f,
    val vehicleZ:Float=56.38f,
    val vehicleYaw:Float=0f,
    val vehicleSpeed:Float=0f,
    val playerHealth:Int=100,
    val storyFlags:Set<String> = emptySet(),
    val missionTargetX:Float=-280f,
    val missionTargetZ:Float=115f,
    val missionPoiId:String?=null,
    val campaignComplete:Boolean=false,
    val visitedMissionPoiIds:Set<String> = emptySet(),
    val worldTimeSeconds:Double=WorldClock.GAME_SECONDS_PER_DAY*100.0
) {
    fun sanitized():GameSaveData = copy(
        playerX=playerX.takeIf{it.isFinite()}?.coerceIn(-500000f,500000f)?:-43f,
        playerZ=playerZ.takeIf{it.isFinite()}?.coerceIn(-500000f,500000f)?:65f,
        playerYaw=playerYaw.takeIf{it.isFinite()}?.coerceIn(-1000f,1000f)?:0f,
        cameraYaw=cameraYaw.takeIf{it.isFinite()}?.coerceIn(-1000f,1000f)?:0f,
        missionIndex=missionIndex.coerceIn(0,29),
        vehicleX=vehicleX.takeIf{it.isFinite()}?.coerceIn(-500000f,500000f)?:0f,
        vehicleZ=vehicleZ.takeIf{it.isFinite()}?.coerceIn(-500000f,500000f)?:56.38f,
        vehicleYaw=vehicleYaw.takeIf{it.isFinite()}?.coerceIn(-1000f,1000f)?:0f,
        vehicleSpeed=vehicleSpeed.takeIf{it.isFinite()}?.coerceIn(-8f,42f)?:0f,
        playerHealth=playerHealth.coerceIn(0,100),
        storyFlags=storyFlags.asSequence().map{it.trim()}
            .filter{it.isNotEmpty() && it.length<=80 && it.all{ch->ch.isLetterOrDigit() || ch=='_' || ch=='-' || ch==':' || ch=='.'}}
            .distinct().sorted().take(64).toSet(),
        missionTargetX=missionTargetX.takeIf{it.isFinite()}?.coerceIn(-500000f,500000f)?:-280f,
        missionTargetZ=missionTargetZ.takeIf{it.isFinite()}?.coerceIn(-500000f,500000f)?:115f,
        missionPoiId=missionPoiId?.trim()?.takeIf{it.isNotEmpty() && it.length<=200 && it.none{ch->ch.isISOControl()}},
        visitedMissionPoiIds=visitedMissionPoiIds.asSequence().map{it.trim()}
            .filter{it.isNotEmpty() && it.length<=200 && it.none{ch->ch.isISOControl()}}
            .distinct().sorted().take(64).toSet(),
        worldTimeSeconds=worldTimeSeconds.takeIf{it.isFinite()}?.coerceIn(0.0,WorldClock.GAME_SECONDS_PER_DAY*36500.0)?:WorldClock.GAME_SECONDS_PER_DAY*100.0
    )
}

class GameSaveStore(context:Context) {
    private val preferences=context.applicationContext.getSharedPreferences("sinnaq_native_save",Context.MODE_PRIVATE)
    fun load():GameSaveData {
        if(preferences.getInt("schema",0)!=1)return GameSaveData()
        return GameSaveData(
            playerX=preferences.getFloat("player_x",-43f),
            playerZ=preferences.getFloat("player_z",65f),
            playerYaw=preferences.getFloat("player_yaw",0f),
            cameraYaw=preferences.getFloat("camera_yaw",0f),
            missionIndex=preferences.getInt("mission",0),
            inVehicle=preferences.getBoolean("in_vehicle",false),
            vehicleX=preferences.getFloat("vehicle_x",0f),
            vehicleZ=preferences.getFloat("vehicle_z",56.38f),
            vehicleYaw=preferences.getFloat("vehicle_yaw",0f),
            vehicleSpeed=preferences.getFloat("vehicle_speed",0f),
            playerHealth=preferences.getInt("player_health",100),
            storyFlags=preferences.getStringSet("story_flags",emptySet())?.toSet()?:emptySet(),
            missionTargetX=preferences.getFloat("mission_target_x",-280f),
            missionTargetZ=preferences.getFloat("mission_target_z",115f),
            missionPoiId=preferences.getString("mission_poi_id",null),
            campaignComplete=preferences.getBoolean("campaign_complete",false),
            visitedMissionPoiIds=preferences.getStringSet("visited_mission_pois",emptySet())?.toSet()?:emptySet(),
            worldTimeSeconds=java.lang.Double.longBitsToDouble(preferences.getLong("world_time_bits",java.lang.Double.doubleToRawLongBits(WorldClock.GAME_SECONDS_PER_DAY*100.0)))
        ).sanitized()
    }
    fun save(data:GameSaveData) {
        val safe=data.sanitized()
        preferences.edit()
            .putInt("schema",1)
            .putFloat("player_x",safe.playerX)
            .putFloat("player_z",safe.playerZ)
            .putFloat("player_yaw",safe.playerYaw)
            .putFloat("camera_yaw",safe.cameraYaw)
            .putInt("mission",safe.missionIndex)
            .putBoolean("in_vehicle",safe.inVehicle)
            .putFloat("vehicle_x",safe.vehicleX)
            .putFloat("vehicle_z",safe.vehicleZ)
            .putFloat("vehicle_yaw",safe.vehicleYaw)
            .putFloat("vehicle_speed",safe.vehicleSpeed)
            .putInt("player_health",safe.playerHealth)
            .putStringSet("story_flags",safe.storyFlags)
            .putFloat("mission_target_x",safe.missionTargetX)
            .putFloat("mission_target_z",safe.missionTargetZ)
            .putString("mission_poi_id",safe.missionPoiId)
            .putBoolean("campaign_complete",safe.campaignComplete)
            .putStringSet("visited_mission_pois",safe.visitedMissionPoiIds)
            .putLong("world_time_bits",java.lang.Double.doubleToRawLongBits(safe.worldTimeSeconds))
            .apply()
    }
}
