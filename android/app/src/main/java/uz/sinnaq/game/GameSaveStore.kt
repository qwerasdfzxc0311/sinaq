package uz.sinnaq.game

import android.content.Context

data class GameSaveData(
    val playerX:Float=-43f,
    val playerZ:Float=65f,
    val playerYaw:Float=0f,
    val cameraYaw:Float=0f,
    val missionIndex:Int=0,
    val inVehicle:Boolean=false
) {
    fun sanitized():GameSaveData = copy(
        playerX=playerX.takeIf{it.isFinite()}?.coerceIn(-500000f,500000f)?:-43f,
        playerZ=playerZ.takeIf{it.isFinite()}?.coerceIn(-500000f,500000f)?:65f,
        playerYaw=playerYaw.takeIf{it.isFinite()}?.coerceIn(-1000f,1000f)?:0f,
        cameraYaw=cameraYaw.takeIf{it.isFinite()}?.coerceIn(-1000f,1000f)?:0f,
        missionIndex=missionIndex.coerceIn(0,2)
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
            inVehicle=preferences.getBoolean("in_vehicle",false)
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
            .apply()
    }
}
