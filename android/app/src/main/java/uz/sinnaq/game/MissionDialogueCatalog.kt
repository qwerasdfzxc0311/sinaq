package uz.sinnaq.game

enum class MissionActionType { TALK, INVESTIGATE, DRIVE, COMBAT, RESCUE, PROTECT, CHOICE }

data class MissionDialogueLine(val speaker: String, val text: String)

object MissionDialogueCatalog {
    private val actions = listOf(
        MissionActionType.TALK, MissionActionType.INVESTIGATE, MissionActionType.TALK,
        MissionActionType.TALK, MissionActionType.INVESTIGATE, MissionActionType.INVESTIGATE,
        MissionActionType.DRIVE, MissionActionType.INVESTIGATE, MissionActionType.DRIVE,
        MissionActionType.TALK, MissionActionType.CHOICE, MissionActionType.TALK,
        MissionActionType.INVESTIGATE, MissionActionType.COMBAT, MissionActionType.CHOICE,
        MissionActionType.DRIVE, MissionActionType.INVESTIGATE, MissionActionType.INVESTIGATE,
        MissionActionType.COMBAT, MissionActionType.CHOICE, MissionActionType.RESCUE,
        MissionActionType.COMBAT, MissionActionType.RESCUE, MissionActionType.DRIVE,
        MissionActionType.TALK, MissionActionType.INVESTIGATE, MissionActionType.PROTECT,
        MissionActionType.DRIVE, MissionActionType.INVESTIGATE, MissionActionType.CHOICE
    )

    private val script = listOf(
        listOf(
            MissionDialogueLine("Aydos", "Bes jıldan keyin Nókiske qayttım. Aǵam Temirden beri xabar joq."),
            MissionDialogueLine("Zarina", "Temir avtovokzalda telefon qaldırǵan. Sońǵı xabarında seniń atıń bar.")
        ),
        listOf(
            MissionDialogueLine("Qurban", "Bul qaǵazdaǵı belgiler eski jol kodına uqsaydı."),
            MissionDialogueLine("Aydos", "Hár bir belgi keyingi noqatqa aparadı. Izdi joǵaltpayıq.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Xo‘jayli jaǵındaǵı baylanıs adamı Temirdi kórgenin aytadı."),
            MissionDialogueLine("Aydos", "Men onıń sózine emes, dáliline isenemin.")
        ),
        listOf(
            MissionDialogueLine("Qurban", "Konvoy Chimboy jolında joǵalǵan. Sońǵı signal suw nasosı jaǵında."),
            MissionDialogueLine("Aydos", "Jol, suw hám joǵalǵan adamlar — bir izdiń bólekleri.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Nasos jurnalı ózgertilgen. Tún ortasında suw basqa tarmaqqa jiberilgen."),
            MissionDialogueLine("Aydos", "Jazıwdı saqlap al. Kim ózgertkenin anıqlaymız.")
        ),
        listOf(
            MissionDialogueLine("Arxivshi", "Qara dápterde Ustyurt koordinataları bar. Temir bul jerde iz qaldırǵan."),
            MissionDialogueLine("Aydos", "Dápterdi saqlaymız. Endi shólge jol.")
        ),
        listOf(
            MissionDialogueLine("Qurban", "Ustyurtqa jol uzaq. Janılǵı, suw hám radio baylanısın tekser."),
            MissionDialogueLine("Aydos", "Kólik tayar. Belgilengen noqatqa jetemiz.")
        ),
        listOf(
            MissionDialogueLine("Radio", "Stanciya signalı hár 17 minut sayın qaytalanadı. Kodta Temirdiń atı bar."),
            MissionDialogueLine("Aydos", "Demek, ol bul jerde bolǵan. Stanciyanı tekseremiz.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Túnde eki kólik seniń izine túsken. Qáwipsiz baǵdar menen qayt."),
            MissionDialogueLine("Aydos", "Olar meni kórdi. Endi men de olardı tanıyman.")
        ),
        listOf(
            MissionDialogueLine("Murat aqsaqal", "Bir guwa jergilikli adamlardı ayıplaydı, ekinshisi sırtqı topardı kórsetedi."),
            MissionDialogueLine("Zarina", "Eki guwa bir-birine qarsı. Qaysısın tekseremiz?")
        ),
        listOf(
            MissionDialogueLine("Aydos", "Bul tańlaw keyingi qádemlerdi ózgertedi. Hár eki tárepte de qáwip bar."),
            MissionDialogueLine("Murat aqsaqal", "Isenim sózben emes, ispen sınaladı.")
        ),
        listOf(
            MissionDialogueLine("Murat aqsaqal", "Mahalla seniń arqańda turadı. Biraq endi olarǵa qáwip kóbeydi."),
            MissionDialogueLine("Aydos", "Men olarǵa qáwipsiz jol ashıwım kerek.")
        ),
        listOf(
            MissionDialogueLine("Bazardaǵı satıwshı", "Bul jerde hújjet, karta hám adam atları satıladı. Qoymaǵa kirgenler qaytıp shıqpaydı."),
            MissionDialogueLine("Aydos", "Qoymaǵa barıp, satıwshınıń arqasındagı adamdı tabamız.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Qorǵawshılar bar. Dálildi alıw ushın olardı toqtatıw kerek."),
            MissionDialogueLine("Aydos", "Men qáwipti alam, biraq dálildi joǵaltpaymız.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Dálildi ashsaq, derek kózi qáwipke túsedi. Jasırsaq, xalıq bilmeydi."),
            MissionDialogueLine("Aydos", "Bul qarar pútkil Aral boyına tásir etedi.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Dálil járiyalandı. Endi hár bir adam onı tekseriwge múmkinshilik aladı."),
            MissionDialogueLine("Aydos", "Shınlıq ashıq bolıwı kerek, biraq derek kózin qorǵaymız.")
        ),
        listOf(
            MissionDialogueLine("Arxivshi", "Eski ólshemler suw kóleminiń qısqarıwın hám jańa kanal izlerin kórsetedi."),
            MissionDialogueLine("Aydos", "Ólshemlerdi házirgi jollar menen salıstıramız.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Izler ruxsatsız qazılǵan kanalǵa aparadı. Qáǵazda bul kanal joq."),
            MissionDialogueLine("Aydos", "Kim buyırǵan? Bul izdi aqırına shekem tekseremiz.")
        ),
        listOf(
            MissionDialogueLine("Qurban", "Shól jolında qarsı topar aldımızdı tosıp tur. Guwahtıń ornı belgili."),
            MissionDialogueLine("Aydos", "Joldı ashıń. Guwahtı tirі alıp shıǵıw kerek.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Ashıq jol adamlarǵa kórinedi, jasırın jol qısqa, biraq qáwipli."),
            MissionDialogueLine("Aydos", "Qaysı jol bolsa da, guwahtı qutqaramız.")
        ),
        listOf(
            MissionDialogueLine("Guwa", "Kóp adam kórgen jol menen keldim. Dálildi jasırıp bolmaydı."),
            MissionDialogueLine("Aydos", "Endi seni qáwipsiz jerge jetkeremiz.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Nókiste qáwip kúsheydi. Qarsı topar dálildi joq etiwge urınıp atır."),
            MissionDialogueLine("Aydos", "Qalanı qorǵaw — adamların qorǵaw.")
        ),
        listOf(
            MissionDialogueLine("Murat", "Mektep hám emxana jaǵında adamlar qalıp qoydı. Olardı qáwipsiz jerge jetker."),
            MissionDialogueLine("Aydos", "Birinshi balalar menen jaralanǵanlar.")
        ),
        listOf(
            MissionDialogueLine("Qurban", "Kópir jabılıw aldında. Kólik penen tez jetip, baǵdardı ash."),
            MissionDialogueLine("Aydos", "Bul jol ashıq bolsa, adamlar qutqarıladı.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Mo‘ynoq, Chimboy hám Xo‘jayli jaǵınan adamlar járdemge kelip atır."),
            MissionDialogueLine("Aydos", "Birlessek, hesh kim bizdi bólek-bólek jeńe almaydı.")
        ),
        listOf(
            MissionDialogueLine("Murat", "Hár tumannan kelgen dálillerdi birlestir. Qarama-qarsılıqlardı da jasırma."),
            MissionDialogueLine("Aydos", "Shınlıq tolıq bolıwı kerek. Hár bir derekti saqlaymız.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Sońǵı jinalısqa shekem topardı qorǵaw kerek. Qarsı topar qayta hújim etiwi múmkin."),
            MissionDialogueLine("Aydos", "Bul jerde hesh kimdi jalǵız qaldırmaymız.")
        ),
        listOf(
            MissionDialogueLine("Qurban", "Ustyurt shegarasına aparatuǵın jol belgileri joǵalǵan. GPS hám kartanı salıstır."),
            MissionDialogueLine("Aydos", "Sońǵı baǵdar belgili. Endi artqa jol joq.")
        ),
        listOf(
            MissionDialogueLine("Arman", "Temir meniń islerimdi ashpaqshı boldı. Men tek regiondı basqarıwǵa urındım."),
            MissionDialogueLine("Aydos", "Suw hám adamlar birewdiń múlki emes. Bul iske juwap beresiń.")
        ),
        listOf(
            MissionDialogueLine("Zarina", "Sońǵı qarar seniki. Qasos alıw ańsat, biraq regiondı qayta tiklew qıyın."),
            MissionDialogueLine("Aydos", "Keleshек bizdiń tańlawımızdan baslanadı.")
        )
    )

    fun action(index: Int): MissionActionType = actions.getOrElse(index) { MissionActionType.TALK }

    fun lines(index: Int, storyFlags: Set<String>): List<MissionDialogueLine> = when (index) {
        11 -> if ("trust_local" in storyFlags) {
            listOf(
                MissionDialogueLine("Murat aqsaqal", "Mahalla seniń arqańda turadı. Biraq endi olarǵa qáwip kóbeydi."),
                MissionDialogueLine("Aydos", "Men olarǵa qáwipsiz jol ashıwım kerek.")
            )
        } else {
            listOf(
                MissionDialogueLine("Zarina", "Tergowshi dálil berdi. Biraq onıń baslıǵı bul iske aralasıp ketken bolıwı múmkin."),
                MissionDialogueLine("Aydos", "Dálildi qayta tekseremiz. Hesh kimge soqqır isenbeymiz.")
            )
        }
        15 -> if ("publish_evidence" in storyFlags) {
            listOf(
                MissionDialogueLine("Zarina", "Dálil járiyalandı. Endi hár bir adam onı tekseriwge múmkinshilik aladı."),
                MissionDialogueLine("Aydos", "Shınlıq ashıq bolıwı kerek, biraq derek kózin qorǵaymız.")
            )
        } else {
            listOf(
                MissionDialogueLine("Murat", "Derek kózi qorǵaldı. Onıń atın ashpaymız."),
                MissionDialogueLine("Aydos", "Dálildi saqlaymız. Waqtı kelgende onı tekseriwge beremiz.")
            )
        }
        20 -> if ("public_route" in storyFlags) {
            listOf(
                MissionDialogueLine("Guwa", "Kóp adam kórgen jol menen keldim. Dálildi jasırıp bolmaydı."),
                MissionDialogueLine("Aydos", "Endi seni qáwipsiz jerge jetkeremiz.")
            )
        } else {
            listOf(
                MissionDialogueLine("Guwa", "Jasırın jol meni qutqardı. Biraq endi meniń artımnan kelip atır."),
                MissionDialogueLine("Aydos", "Qorıqpa. Men seni qorǵayman.")
            )
        }
        29 -> if ("trust_local" in storyFlags && "publish_evidence" in storyFlags) {
            listOf(
                MissionDialogueLine("Zarina", "Jergilikli adamlar hám ashıq dáliller bir jerge jıynaldı. Endi aqırǵı qarar qaldı."),
                MissionDialogueLine("Aydos", "Keleshекti qasos emes, birlesken is penen quramız.")
            )
        } else {
            listOf(
                MissionDialogueLine("Zarina", "Sońǵı qarar seniki. Qáwipsizlik penen ádillik arasındaǵı teńlikti saqla."),
                MissionDialogueLine("Aydos", "Bul jerdiń keleshегi bizdiń tańlawımızdan baslanadı.")
            )
        }
        else -> script.getOrElse(index) { emptyList() }
    }
}
