package uz.sinnaq.game

data class GraphicsProfile(
    val pedestrianDistanceMeters:Float,
    val trafficVehicleLimit:Int,
    val streetLampLimit:Int,
    val weatherParticleScale:Float,
    val nearCharacterDetail:Int,
    val midCharacterDetail:Int
)

object GraphicsProfiles {
    fun forQuality(level:Int):GraphicsProfile = when(level.coerceIn(0,2)) {
        0 -> GraphicsProfile(65f,2,4,.50f,0,0)
        1 -> GraphicsProfile(85f,3,7,.75f,1,0)
        else -> GraphicsProfile(105f,4,10,1f,2,1)
    }
}
