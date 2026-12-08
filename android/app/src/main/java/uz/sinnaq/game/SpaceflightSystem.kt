package uz.sinnaq.game

enum class FlightPhase { GROUNDED, ASCENT, LOW_ORBIT, TRANSIT, APPROACH, LANDED, ABORTED }

data class SpaceDestination(
    val id:String,
    val name:String,
    val nominalTransitDays:Double,
    val referenceDistanceKm:Double=0.0
)
data class SpaceflightState(
    val destination:SpaceDestination,
    val phase:FlightPhase,
    val elapsedGameSeconds:Double,
    val totalGameSeconds:Double,
    val launchSiteLatitude:Double,
    val launchSiteLongitude:Double
) {
    val progress:Double get() = if(totalGameSeconds<=0.0)1.0 else (elapsedGameSeconds/totalGameSeconds).coerceIn(0.0,1.0)
}

object SpaceflightSystem {
    val destinations=listOf(
        SpaceDestination("iss","Xalıqaralı Ǵarıs stanciyası",.5,408.0),
        SpaceDestination("moon","Ay",3.0,384400.0),
        SpaceDestination("venus","Venera",150.0),
        SpaceDestination("mars","Mars",210.0),
        SpaceDestination("jupiter","Yupiter",1825.0),
        SpaceDestination("saturn","Saturn",2555.0),
        SpaceDestination("uranus","Uran",5475.0),
        SpaceDestination("neptune","Neptun",7300.0)
    )
    fun start(
        destinationId:String,
        gameSeconds:Double,
        launchLatitude:Double=42.46,
        launchLongitude:Double=59.62,
        launchWeather:WeatherState,
        launchSystemReady:Boolean
    ):SpaceflightState? {
        if(!launchSystemReady || !gameSeconds.isFinite() || gameSeconds<0.0) return null
        if(!launchLatitude.isFinite() || launchLatitude !in -90.0..90.0 || !launchLongitude.isFinite() || launchLongitude !in -180.0..180.0) return null
        if(!launchWeather.precipitation.isFinite() || !launchWeather.visibilityKm.isFinite() || !launchWeather.windSpeedMps.isFinite()) return null
        if(launchWeather.precipitation>.55 || launchWeather.visibilityKm<2.0 || launchWeather.windSpeedMps>15.0) return null
        val destination=destinations.firstOrNull { it.id==destinationId } ?: return null
        val duration=destination.nominalTransitDays*WorldClock.GAME_SECONDS_PER_DAY
        return SpaceflightState(destination,FlightPhase.ASCENT,0.0,duration,launchLatitude,launchLongitude)
    }
    fun advance(state:SpaceflightState,deltaGameSeconds:Double):SpaceflightState {
        if(state.phase==FlightPhase.LANDED || state.phase==FlightPhase.ABORTED) return state
        val delta=if(deltaGameSeconds.isFinite())deltaGameSeconds.coerceIn(0.0,900.0) else 0.0
        val next=(state.elapsedGameSeconds+delta).coerceAtMost(state.totalGameSeconds)
        val fraction=if(state.totalGameSeconds<=0.0)1.0 else next/state.totalGameSeconds
        val phase=when {
            fraction<.015 -> FlightPhase.ASCENT
            fraction<.08 -> FlightPhase.LOW_ORBIT
            fraction<.96 -> FlightPhase.TRANSIT
            fraction<1.0 -> FlightPhase.APPROACH
            else -> FlightPhase.LANDED
        }
        return state.copy(phase=phase,elapsedGameSeconds=next)
    }
    fun abort(state:SpaceflightState):SpaceflightState =
        if(state.phase==FlightPhase.LANDED)state else state.copy(phase=FlightPhase.ABORTED)
}
