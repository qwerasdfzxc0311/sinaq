package uz.sinnaq.game

import kotlin.math.hypot

data class MissionChoice(val id:String,val label:String,val flag:String,val outcome:String)
data class MissionStep(
    val id:String,val chapterIndex:Int,val chapterTitle:String,val title:String,
    val objective:String,val targetKinds:Set<String>,val choices:List<MissionChoice> = emptyList(),
    val actionType:MissionActionType = MissionActionType.TALK,
    val dialogue:List<MissionDialogueLine> = emptyList(),
    val preferredDistrict:String? = null
)
data class MissionPoi(val id:String,val name:String,val kind:String,val x:Float,val z:Float,val district:String? = null)

object NativeMissionCatalog {
    val chapters=listOf(
        "Qaytish","Yo‘qolgan izlar","Cho‘l yo‘llari","Ikki tomon","Qora bozor",
        "Orol siri","Qarama-qarshilik","Shahardagi urush","So‘nggi ittifoq","So‘nggi chegara"
    )
    private data class Definition(val title:String,val objective:String,val kinds:Set<String>,val choices:List<MissionChoice> = emptyList())
    private val districtRoute = listOf(
        listOf("Nukus shahri","Nukus shahri","Nukus shahri"),
        listOf("Xo‘jayli tumani","Taxiatosh tumani","Shumanay tumani"),
        listOf("Qorao‘zak tumani","Taxtako‘pir tumani","Qorao‘zak tumani"),
        listOf("Chimboy tumani","Chimboy tumani","Chimboy tumani"),
        listOf("Kegeyli tumani","Qanliko‘l tumani","Kegeyli tumani"),
        listOf("Mo‘ynoq tumani","Mo‘ynoq tumani","Mo‘ynoq tumani"),
        listOf("Qo‘ng‘irot tumani","Qo‘ng‘irot tumani","Qo‘ng‘irot tumani"),
        listOf("Nukus shahri","Nukus tumani","Nukus shahri"),
        listOf("Beruniy tumani","To‘rtko‘l tumani","Amudaryo tumani"),
        listOf("Bo‘zatov tumani","Ellikqal’a tumani","Qo‘ng‘irot tumani")
    )
    private val definitions=listOf(
        listOf(
            Definition("Qalaǵa kiriw","Nókiske qaytıń hám birinshi belgini tabıń",setOf("bus_station","taxi","platform")),
            Definition("Eskiden qalǵan xat","Xabardıń izinen júrip, xat saqlanǵan orındı tabıń",setOf("post_office","library","government")),
            Definition("Birinshi kelisim","Baylanıs adamı menen ushırasıń",setOf("cafe","restaurant","community_centre"))
        ),
        listOf(
            Definition("Bos qalǵan iz","Joǵalǵan adamnıń soñǵı belgisin tekseriń",setOf("school","kindergarten","university")),
            Definition("Jasırın baylanıs","Eski baylanıs tarmaǵınan maǵlıwmat alıń",setOf("post_office","bank","government")),
            Definition("Dálil","Dálildiń izbe-izligin saqlań",setOf("police","courthouse","clinic"))
        ),
        listOf(
            Definition("Shólge shıǵıw","Jolǵa shıǵıw ushın transport hám janılǵı tabıń",setOf("fuel","car_repair","taxi")),
            Definition("Jol boyındaǵı belgiler","Baǵdardıń keyingi belgisin tabıń",setOf("shelter","convenience","information")),
            Definition("Qayta jolǵa","Qáwipsiz qaytıw jolın belgileń",setOf("ferry_terminal","platform","parking"))
        ),
        listOf(
            Definition("Eki tárep","Eki topar arasındaǵı baylanıstı anıqlań",setOf("cafe","restaurant","community_centre")),
            Definition("Kimge isenew?","Maǵlıwmat deregin tańlań",setOf("marketplace","bank","government"),listOf(
                MissionChoice("trust_local","Jergilikli turǵınǵa iseniw","trust_local","Jergilikli turǵınlar menen baylanıs kúshlendi"),
                MissionChoice("trust_contact","Baylanıs adamına iseniw","trust_contact","Jasırın tarmaq penen baylanıs saqlandı")
            )),
            Definition("Aqıbet","Tańlawıńızdıń aqıbetin tekseriń",setOf("hospital","school","police"))
        ),
        listOf(
            Definition("Qara bazar izleri","Kúmánli sawda izlerin tabıń",setOf("marketplace","convenience","car_repair")),
            Definition("Dálel jıynaw","Qáwipsiz túrde maǵlıwmat jıynań",setOf("police","post_office","bank")),
            Definition("Ashıw yamasa qorǵaw","Dáleldi járiyalaw yamasa derekti qorǵawdı tańlań",setOf("government","courthouse","information"),listOf(
                MissionChoice("publish_evidence","Dáleldi ashıw","evidence_public","Dálel jámiyet aldında ashıldı"),
                MissionChoice("protect_source","Derek kózin qorǵaw","source_protected","Derek kózi qorǵalıp qaldı")
            ))
        ),
        listOf(
            Definition("Orolǵa jol","Orol jaǵına baylanıslı izdi tabıń",setOf("museum","park","information")),
            Definition("Eskiden qalǵan sır","Tarixiy maǵlıwmatlardı salıstırıń",setOf("museum","university","library")),
            Definition("Suw izi","Suwǵa baylanıslı maǵlıwmattı tekseriń",setOf("water","ferry_terminal","government"))
        ),
        listOf(
            Definition("Qarsılıq belgisi","Qarsı topar izlerin tabıń",setOf("police","fire_station","car_repair")),
            Definition("Qaysı jol?","Qáwipsizlik penen ashıqlıq arasında tańlaw jasań",setOf("courthouse","government","community_centre"),listOf(
                MissionChoice("public_route","Ashıq jol","public_route","Ashıq jol tańlandı"),
                MissionChoice("quiet_route","Jasırın jol","quiet_route","Jasırın jol tańlandı")
            )),
            Definition("Qorǵaw","Turǵınlardı qáwipsiz orınǵa jetkeriń",setOf("hospital","clinic","shelter"))
        ),
        listOf(
            Definition("Qaladaǵı qáwip","Qaladaǵı qáwipli jaǵdaydı tekseriń",setOf("police","fire_station","hospital")),
            Definition("Járdem","Járdem kerek bolǵan orındı tabıń",setOf("hospital","pharmacy","clinic")),
            Definition("Qaladan shıǵıw","Qáwipsiz baǵdardı ashıń",setOf("school","community_centre","parking"))
        ),
        listOf(
            Definition("Sońǵı baylanıs","Senimli toparlardı birlestiriń",setOf("townhall","community_centre","ngo")),
            Definition("Birlesken qarar","Kelisim ushın orındı tańlań",setOf("marketplace","restaurant","university")),
            Definition("Awızbirshilik","Birlesken is-háreketti tastıyıqlań",setOf("bank","government","library"))
        ),
        listOf(
            Definition("Shegaraǵa jol","Sońǵı baǵdardı tabıń",setOf("bus_station","taxi","ferry_terminal")),
            Definition("Sońǵı dálil","Sońǵı maǵlıwmattı tekseriń",setOf("museum","information","park")),
            Definition("Sońǵı shegara","Keleshек ushın aqırǵı qarardı qabıl etiń",setOf("townhall","government","community_centre"),listOf(
                MissionChoice("rebuild_together","Birge qayta qurıw","ending_unity","Birlesken keleshек tańlandı"),
                MissionChoice("protect_independence","Óz betinshelikti qorǵaw","ending_independence","Óz betinshelik tańlandı")
            ))
        )
    )
    val steps:List<MissionStep> = definitions.flatMapIndexed { chapterIndex,chapter ->
        chapter.mapIndexed { missionIndex,definition ->
            val globalIndex=chapterIndex*3+missionIndex
            MissionStep(
                "C${chapterIndex+1}-M${missionIndex+1}",chapterIndex,chapters[chapterIndex],
                definition.title,definition.objective,definition.kinds,definition.choices,
                MissionDialogueCatalog.action(globalIndex),
                MissionDialogueCatalog.lines(globalIndex, emptySet()),
                districtRoute[chapterIndex][missionIndex]
            )
        }
    }

    fun step(index:Int,storyFlags:Set<String> = emptySet()):MissionStep {
        val safeIndex=index.coerceIn(0,steps.lastIndex)
        return steps[safeIndex].copy(dialogue=MissionDialogueCatalog.lines(safeIndex,storyFlags))
    }

    fun resolveTarget(index:Int,pois:List<MissionPoi>,from:RoadPoint,visited:Set<String>):MissionPoi? {
        val step=step(index)
        val available=pois.filter{it.id !in visited}
        val districtPool=step.preferredDistrict?.let { district ->
            available.filter { it.district == district }
        }.orEmpty().ifEmpty { available }
        val typed=districtPool.filter{it.kind in step.targetKinds}
        val pool=if(typed.isNotEmpty())typed else districtPool
        val distant=pool.filter{hypot(it.x-from.x,it.z-from.z)>25f}
        return (if(distant.isNotEmpty())distant else pool).minByOrNull{hypot(it.x-from.x,it.z-from.z)}
    }
}
