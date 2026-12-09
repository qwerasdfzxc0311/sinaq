package uz.sinnaq.game

import android.content.Context

object GameSettings {
    private const val PREFS = "sinnaq_game_settings"
    @Volatile var lookSensitivity: Float = 5.2f
        private set
    @Volatile var invertCameraY: Boolean = false
        private set
    @Volatile var vibrationEnabled: Boolean = true
        private set
    @Volatile var autoSaveEnabled: Boolean = true
        private set
    @Volatile var joystickSize: Float = 1f
        private set
    @Volatile var cameraDistance: Float = 10f
        private set
    @Volatile var graphicsQuality: Int = 1
        private set

    fun load(context: Context) {
        val p=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
        lookSensitivity=p.getFloat("look_sensitivity",5.2f).coerceIn(2f,10f)
        invertCameraY=p.getBoolean("invert_camera_y",false)
        vibrationEnabled=p.getBoolean("vibration",true)
        autoSaveEnabled=p.getBoolean("auto_save",true)
        joystickSize=p.getFloat("joystick_size",1f).coerceIn(.8f,1.3f)
        cameraDistance=p.getFloat("camera_distance",10f).coerceIn(7f,15f)
        graphicsQuality=p.getInt("graphics_quality",1).coerceIn(0,2)
    }
    private fun persist(context:Context, key:String, write:(android.content.SharedPreferences.Editor)->Unit) {
        val e=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit()
        write(e); e.apply()
    }
    fun adjustSensitivity(context:Context,delta:Float) {
        lookSensitivity=(lookSensitivity+delta).coerceIn(2f,10f)
        persist(context,"look_sensitivity"){it.putFloat("look_sensitivity",lookSensitivity)}
    }
    fun toggleInvertY(context:Context) {
        invertCameraY=!invertCameraY
        persist(context,"invert_camera_y"){it.putBoolean("invert_camera_y",invertCameraY)}
    }
    fun toggleVibration(context:Context) {
        vibrationEnabled=!vibrationEnabled
        persist(context,"vibration"){it.putBoolean("vibration",vibrationEnabled)}
    }
    fun toggleAutoSave(context:Context) {
        autoSaveEnabled=!autoSaveEnabled
        persist(context,"auto_save"){it.putBoolean("auto_save",autoSaveEnabled)}
    }
    fun adjustCameraDistance(context:Context,delta:Float) {
        cameraDistance=(cameraDistance+delta).coerceIn(7f,15f)
        persist(context,"camera_distance"){it.putFloat("camera_distance",cameraDistance)}
    }
    fun adjustJoystick(context:Context,delta:Float) {
        joystickSize=(joystickSize+delta).coerceIn(.8f,1.3f)
        persist(context,"joystick_size"){it.putFloat("joystick_size",joystickSize)}
    }
    fun cycleGraphicsQuality(context:Context) {
        graphicsQuality=(graphicsQuality+1)%3
        persist(context,"graphics_quality"){it.putInt("graphics_quality",graphicsQuality)}
    }
    fun graphicsQualityLabel():String = when(graphicsQuality) { 0 -> "LOW"; 1 -> "MEDIUM"; else -> "HIGH" }
}
