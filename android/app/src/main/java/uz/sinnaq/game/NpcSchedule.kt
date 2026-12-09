package uz.sinnaq.game

/** Simple local-time routines for ambient NPCs; schedules are deterministic and offline. */
object NpcSchedule {
    fun isOutdoors(kind:String,hourOfDay:Double):Boolean {
        val hour=if(hourOfDay.isFinite()) {
            val wrapped=((hourOfDay%24.0)+24.0)%24.0
            wrapped
        } else 12.0
        return when(kind.lowercase()) {
            "school","kindergarten" -> hour>=7.0 && hour<18.0
            "shop","supermarket","marketplace" -> hour>=7.0 && hour<22.0
            "cafe","restaurant" -> hour>=8.0 || hour<1.0
            "house","residential" -> hour>=6.0 && hour<22.0
            else -> hour>=6.0 && hour<23.0
        }
    }
}
