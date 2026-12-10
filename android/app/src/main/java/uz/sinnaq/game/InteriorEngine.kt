package uz.sinnaq.game

import kotlin.math.hypot

data class InteriorObject(
    val x:Float,val y:Float,val z:Float,
    val width:Float,val height:Float,val depth:Float,
    val yaw:Float=0f,
    val red:Float=.42f,val green:Float=.34f,val blue:Float=.24f,
    val category:String="furniture"
)

data class InteriorRoom(
    val name:String,
    val kind:String,
    val objects:List<InteriorObject>,
    val halfWidth:Float=6f,
    val halfDepth:Float=5f,
    val wallHeight:Float=3.2f,
    val layoutVariant:Int=0
)

object InteriorEngine {
    fun build(place:MissionPoi):InteriorRoom {
        val kind=place.kind.lowercase()
        val type=when {
            kind in setOf("shop","supermarket","convenience","marketplace","pharmacy","clothes","bakery") -> "shop"
            kind in setOf("restaurant","cafe","fast_food","food_court") -> "restaurant"
            kind in setOf("bank","atm","bureau_de_change") -> "bank"
            kind in setOf("hospital","clinic","doctors","dentist") -> "clinic"
            kind in setOf("school","college","university","kindergarten") -> "school"
            kind in setOf("police","fire_station") -> "public_service"
            kind in setOf("hotel","guest_house","hostel") -> "hotel"
            kind in setOf("museum","arts_centre","gallery","library") -> "culture"
            else -> "residential"
        }
        val objects=mutableListOf<InteriorObject>()
        val variant=(place.id.hashCode().ushr(1)%3).toInt()
        val shift=when(variant){0->-0.65f;1->0f;else->0.65f}
        fun box(x:Float,y:Float,z:Float,w:Float,h:Float,d:Float,r:Float,g:Float,b:Float,yaw:Float=0f,category:String="structure") {
            objects.add(InteriorObject(x,y,z,w,h,d,yaw,r,g,b,category))
        }
        val furniture24=listOf(
            Triple("sofa",2.5f to .85f,1.0f), Triple("armchair",.9f to .8f,.9f),
            Triple("bed",2.2f to .55f,1.7f), Triple("wardrobe",1.5f to 2.2f,.65f),
            Triple("bedside_table",.55f to .6f,.5f), Triple("dining_table",1.8f to .78f,1.1f),
            Triple("chair",.48f to .9f,.48f), Triple("kitchen_counter",2.0f to .95f,.65f),
            Triple("refrigerator",.8f to 1.9f,.75f), Triple("stove",.8f to .9f,.65f),
            Triple("sink",.8f to .9f,.6f), Triple("bookshelf",1.2f to 1.8f,.35f),
            Triple("display_shelf",1.0f to 1.6f,.4f), Triple("tv_stand",1.4f to .55f,.4f),
            Triple("television",1.0f to .65f,.12f), Triple("desk",1.4f to .78f,.7f),
            Triple("office_chair",.55f to .95f,.55f), Triple("rug",2.4f to .08f,1.7f),
            Triple("floor_lamp",.25f to 1.5f,.25f), Triple("plant_pot",.45f to .8f,.45f),
            Triple("wall_clock",.32f to .32f,.12f), Triple("mirror",.65f to 1.1f,.08f),
            Triple("shoe_rack",.9f to .75f,.3f), Triple("locker",.7f to 1.8f,.55f)
        )
        fun addFurniture24(type:String) {
            val allowed=when(type) {
                "shop" -> setOf("display_shelf","kitchen_counter","refrigerator","stove","sink","bookshelf","locker","desk","chair","rug","wall_clock","mirror")
                "restaurant" -> setOf("dining_table","chair","kitchen_counter","refrigerator","stove","sink","display_shelf","plant_pot","rug","floor_lamp","wall_clock","mirror")
                "bank" -> setOf("desk","office_chair","chair","locker","bookshelf","display_shelf","plant_pot","rug","wall_clock","mirror","tv_stand","television")
                "clinic" -> setOf("bed","desk","office_chair","locker","chair","sink","display_shelf","plant_pot","rug","wall_clock","mirror","shoe_rack")
                "school" -> setOf("desk","office_chair","chair","bookshelf","locker","display_shelf","plant_pot","rug","wall_clock","mirror","tv_stand","television")
                "public_service" -> setOf("desk","office_chair","chair","locker","bookshelf","display_shelf","plant_pot","rug","wall_clock","mirror","tv_stand","television")
                "hotel" -> setOf("bed","wardrobe","bedside_table","armchair","desk","office_chair","tv_stand","television","rug","floor_lamp","plant_pot","mirror")
                else -> setOf("sofa","armchair","bed","wardrobe","bedside_table","dining_table","chair","kitchen_counter","refrigerator","stove","sink","bookshelf","tv_stand","television","desk","office_chair","rug","floor_lamp","plant_pot","wall_clock","mirror","shoe_rack")
            }
            val selected=furniture24.filter { it.first in allowed }
            repeat(20) { index ->
                val (name,wh,depth)=selected[index%selected.size]
                val x:Float
                val z:Float
                if(index<12) {
                    x=if(index%2==0) -4.15f else 4.15f
                    z=-3.35f+(index/2)*1.28f
                } else {
                    val backX=listOf(-4.4f,-3.4f,-2.4f,-1.4f,1.4f,2.4f,3.4f,4.4f)
                    x=backX[index-12]
                    z=-4.05f
                }
                val (width,height)=wh
                val palette=when(name) {
                    "rug" -> Triple(.48f,.22f,.13f)
                    "plant_pot" -> Triple(.22f,.42f,.24f)
                    "television","mirror","wall_clock" -> Triple(.12f,.14f,.15f)
                    "bed","sofa","armchair" -> Triple(.52f,.38f,.27f)
                    "refrigerator","sink","stove" -> Triple(.62f,.65f,.62f)
                    else -> Triple(.38f,.29f,.19f)
                }
                box(x,height*.5f,z,width,height,depth,palette.first,palette.second,palette.third,category=name)
            }
        }
        box(0f,-.16f,0f,12f,.3f,10f,.31f,.29f,.25f)
        box(0f,1.6f,-5f,12f,3.2f,.24f,.68f,.61f,.48f)
        box(-6f,1.6f,0f,.24f,3.2f,10f,.58f,.52f,.42f)
        box(6f,1.6f,0f,.24f,3.2f,10f,.58f,.52f,.42f)
        box(-5.1f,1.6f,5f,1.8f,3.2f,.24f,.68f,.61f,.48f)
        box(5.1f,1.6f,5f,1.8f,3.2f,.24f,.68f,.61f,.48f)
        box(0f,2.9f,5f,2.4f,.6f,.24f,.68f,.61f,.48f)
        box(-5.7f,.18f,-4.65f,.55f,.18f,.35f,.25f,.23f,.19f)
        box(5.7f,.18f,-4.65f,.55f,.18f,.35f,.25f,.23f,.19f)

        when(type) {
            "shop" -> {
                box(-2.35f,.62f,2.6f,3.0f,1.15f,.8f,.42f,.25f,.12f)
                box(2.35f,.62f,2.6f,3.0f,1.15f,.8f,.42f,.25f,.12f)
                for(i in 0..2) box(-4.7f,.95f,-2.8f+i*1.65f+shift,.75f,1.8f,.55f,.35f,.25f,.15f)
                for(i in 0..2) box(4.7f,.95f,-2.8f+i*1.65f-shift,.75f,1.8f,.55f,.35f,.25f,.15f)
                box(-2.5f,1.35f,-4.35f,1.3f,2.5f,.35f,.26f,.34f,.32f)
            }
            "restaurant" -> {
                for(x in listOf(-2.7f+shift,2.7f-shift)) for(z in listOf(-2.1f,1.1f)) {
                    box(x,.55f,z,1.65f,.16f,1.25f,.38f,.22f,.12f)
                    box(x-1f,.42f,z,.38f,.8f,.38f,.22f,.16f,.11f)
                    box(x+1f,.42f,z,.38f,.8f,.38f,.22f,.16f,.11f)
                }
                box(0f,1.3f,-4.55f,3.8f,2.4f,.3f,.28f,.24f,.18f)
            }
            "bank" -> {
                box(-2.35f,.68f,2.5f,3.0f,1.3f,.75f,.34f,.35f,.32f)
                box(2.35f,.68f,2.5f,3.0f,1.3f,.75f,.34f,.35f,.32f)
                for(x in listOf(-1.45f,1.45f)) box(x,1.45f,2.1f,.08f,1.1f,.08f,.72f,.65f,.5f)
                box(0f,1.25f,-4.45f,5.5f,2.2f,.35f,.3f,.33f,.31f)
            }
            "clinic" -> {
                for(x in listOf(-3f,3f)) {
                    box(x,.32f,-1.4f,2.1f,.45f,3.4f,.78f,.76f,.68f)
                    box(x,.78f,-2.55f,2.1f,.16f,1.0f,.88f,.88f,.8f)
                    box(x,.65f,-3.35f,.18f,.9f,.18f,.55f,.55f,.52f)
                }
                box(4.8f,.75f,2.4f,1.2f,1.5f,.6f,.7f,.72f,.68f)
            }
            "school" -> {
                for(x in listOf(-3f,3f)) for(z in listOf(-2f,1f)) {
                    box(x,.55f,z,1.6f,.16f,.9f,.45f,.29f,.16f)
                    box(x,.95f,z-.42f,.42f,.9f,.4f,.22f,.17f,.12f)
                }
                box(0f,1.5f,-4.55f,4.8f,1.4f,.25f,.12f,.24f,.18f)
            }
            "public_service" -> {
                box(-2.15f,.62f,2.4f,2.8f,1.2f,.65f,.32f,.34f,.31f)
                box(2.15f,.62f,2.4f,2.8f,1.2f,.65f,.32f,.34f,.31f)
                box(-4.4f,.85f,-3.3f,1.0f,1.7f,1.0f,.28f,.3f,.29f)
                box(4.4f,.85f,-3.3f,1.0f,1.7f,1.0f,.28f,.3f,.29f)
            }
            "hotel" -> {
                for(x in listOf(-2.6f,2.6f)) {
                    box(x,.38f,-1.2f,2.4f,.55f,3.6f,.56f,.45f,.34f)
                    box(x,.78f,-2.35f,2.35f,.22f,1.0f,.86f,.84f,.77f)
                    box(x+1.5f,.48f,.9f,.7f,.85f,.7f,.3f,.22f,.14f)
                }
                box(0f,1.0f,-4.55f,3.2f,1.9f,.35f,.35f,.25f,.16f)
            }
            "culture" -> {
                for(x in listOf(-3f,3f)) {
                    box(x,.5f,-1.5f,1.8f,.9f,1.2f,.45f,.34f,.22f)
                    box(x,1.2f,-1.5f,1.3f,.08f,.85f,.8f,.67f,.42f)
                }
                box(0f,1.25f,-4.5f,4.5f,2.2f,.3f,.24f,.29f,.25f)
            }
            else -> {
                box(-2.6f+shift,.5f,1.2f,2.0f,.7f,1.3f,.36f,.25f,.17f)
                box(2.6f-shift,.5f,1.2f,2.0f,.7f,1.3f,.36f,.25f,.17f)
                box(-2.6f+shift,.48f,-2.2f,2.0f,.8f,1.0f,.48f,.36f,.24f)
                box(2.6f-shift,.48f,-2.2f,2.0f,.8f,1.0f,.48f,.36f,.24f)
                box(-4.5f,.8f,-3.6f,1.2f,1.6f,.8f,.32f,.24f,.16f)
                box(4.5f,.7f,1.0f,1.0f,1.4f,.8f,.3f,.25f,.19f)
            }
        }
        addFurniture24(type)
        return InteriorRoom(place.name.ifBlank { "Imarat ishki bólimi" },type,objects,layoutVariant=variant)
    }

    fun canMove(x:Float,z:Float,room:InteriorRoom):Boolean {
        if (!x.isFinite() || !z.isFinite() ||
            !room.halfWidth.isFinite() || !room.halfDepth.isFinite() ||
            room.halfWidth <= 1f || room.halfDepth <= .3f
        ) return false
        if (x !in (-room.halfWidth+1f)..(room.halfWidth-1f) ||
            z !in (-room.halfDepth+1f)..(room.halfDepth-.3f)
        ) return false
        return room.objects.none { item ->
            // Ignore the floor slab; solid furniture and raised fixtures must block movement.
            item.y.isFinite() && item.x.isFinite() && item.z.isFinite() &&
                item.width.isFinite() && item.depth.isFinite() &&
                item.y > .3f && item.width > 0f && item.depth > 0f &&
                kotlin.math.abs(x-item.x)<item.width*.5f+.38f &&
                kotlin.math.abs(z-item.z)<item.depth*.5f+.38f
        }
    }

    /** Exit activation is restricted to the doorway corridor, not the whole front wall. */
    fun atExit(x:Float,z:Float,room:InteriorRoom):Boolean {
        if (!x.isFinite() || !z.isFinite() ||
            !room.halfWidth.isFinite() || !room.halfDepth.isFinite() ||
            room.halfWidth <= 1f || room.halfDepth <= .3f
        ) return false
        return kotlin.math.abs(x) <= 1.2f &&
            z >= room.halfDepth-1.3f && z <= room.halfDepth+.65f
    }
}
