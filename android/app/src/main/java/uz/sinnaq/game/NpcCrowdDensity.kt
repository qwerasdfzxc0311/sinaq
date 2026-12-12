package uz.sinnaq.game

/**
 * Deterministic ambient-crowd budget. Uses POI category and local game time so
 * population changes with street activity without random frame-to-frame churn.
 */
object NpcCrowdDensity {
    const val DEFAULT_MAX_POPULATION=180

    fun spawnStride(kind:String,hourOfDay:Double):Int {
        val hour=if(hourOfDay.isFinite()) ((hourOfDay%24.0)+24.0)%24.0 else 12.0
        val normalized=kind.lowercase()
        val active=NpcSchedule.isOutdoors(normalized,hour)
        return when(normalized) {
            "school","kindergarten" -> if(active) 68 else 190
            "shop","supermarket","marketplace" -> if(active) 72 else 165
            "cafe","restaurant" -> if(active) 82 else 175
            "house","residential" -> if(active) 118 else 205
            "park","tourism","attraction" -> if(active) 88 else 180
            else -> if(active) 112 else 190
        }
    }

    fun shouldSpawn(
        stableIndex:Int,
        kind:String,
        hourOfDay:Double,
        currentPopulation:Int,
        maxPopulation:Int=DEFAULT_MAX_POPULATION
    ):Boolean {
        if(stableIndex<0||currentPopulation<0||maxPopulation<=0||currentPopulation>=maxPopulation) return false
        val stride=spawnStride(kind,hourOfDay)
        // A deterministic phase avoids every category spawning on identical index boundaries.
        val phase=(kind.lowercase().hashCode().ushr(1)%stride)
        return (stableIndex+phase)%stride==0
    }
}
