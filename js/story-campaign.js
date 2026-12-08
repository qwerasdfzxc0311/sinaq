export const CAMPAIGN = [
  {
    id: 'chapter-01', title: 'QAYTISH', description: 'Nókiske qaytqan qaharman óz qalasındaǵı ózgerislerdiń sebebin anıqlaydı.',
    missions: [
      {id:'01-01',title:'QAYTQAN IZ',desc:'Nókiske qaytıp kelgen qaharman eski tanısı Aydostı izlep tabıwı kerek.',objective:'Aydos penen ushırasıw ornına bar',dialog:'Aydos: «Qala ózgerdi. Biraq joǵalǵan izlerdi tabıwǵa ele múmkinshilik bar.»',targetClass:'settlement',reward:12000},
      {id:'01-02',title:'ESKI BAZAR',desc:'Eski bazardaǵı sawdagar júk mashinasınıń qaysı tárepke ketkenin kórgen.',objective:'Eski bazar aymaǵındaǵı guwaǵa jet',dialog:'Guwa: «Júk mashinası tún ortasında batısqa qaray ketti. Nomerin tolıq kóre almadım.»',targetClass:'market',reward:14000},
      {id:'01-03',title:'BIRINSHI DÁLIL',desc:'Júk jolı haqqındaǵı xabardı salıstırıp, birinshi dálildi al.',objective:'Transport noqatındaǵı belgini tekser',dialog:'Aydos: «Bul ápiwayı júk emes. Qáǵazlarda eki túrli jol kórsetilgen.»',targetClass:'transport',reward:16000}
    ]
  },
  {
    id: 'chapter-02', title: 'JOǴALǴAN IZLER', description: 'Qaharman joǵalǵan adamlar hám ózgertilgen júk hújjetleri arasindaǵı baylanıstı izleydu.',
    missions: [
      {id:'02-01',title:'JOǴALǴAN TELEFON',desc:'Guwa qaldırǵan telefon izine tús. Baylanıs noqatın tekser.',objective:'Baylanıs xızmeti jaqınındaǵı noqatqa bar',dialog:'Texnik: «Telefon sońǵı ret qala shetindegi stanciyaǵa qosılǵan.»',targetClass:'service',reward:15000},
      {id:'02-02',title:'JOL HÚJJETI',desc:'Júk marshrutı ózgertilgen beketti izlep tap.',objective:'Transport beketine jet',dialog:'Beket xızmetkeri: «Bul marshrut sistemaǵa túspegen. Qáǵaz túrinde ǵana berilgen.»',targetClass:'transport',reward:17000},
      {id:'02-03',title:'QUM ASTINDAǴI BELGI',desc:'Qala sırtındaǵı belginiń ekinshi nusqasın tap.',objective:'Qala sırtındaǵı belgili orınǵa bar',dialog:'Aydos: «Eki hújjet bir-birine sáykes kelmeydi. Endi bizge guwanıń ózi kerek.»',targetClass:'landmark',reward:19000}
    ]
  },
  {
    id: 'chapter-03', title: 'SHÓL JOLLARI', description: 'Izler Ustyurt tárepindegi uzaq jolǵa alıp baradı. Shólde janılǵı hám baylanıs máseleleri payda boladı.',
    missions: [
      {id:'03-01',title:'USTYURT BAǴDARI',desc:'Shól jolına shıǵıwdan aldın transport hám janılǵı noqatın tekser.',objective:'Janılǵı yamasa jol xızmeti noqatına jet',dialog:'Mexanik: «Bul jolda tezlik emes, tayarlıq adamdı aman alıp qaladı.»',targetClass:'transport',reward:18000},
      {id:'03-02',title:'BÚZILǴAN BEKET',desc:'Baylanıs uzilgen beketke jetip, qaldırılǵan belgini al.',objective:'Shól baǵdarındaǵı xızmet noqatına bar',dialog:'Radio: «Signal qayta payda boldı. Biraq bizdiń aldımızda basqa mashina bar.»',targetClass:'service',reward:20000},
      {id:'03-03',title:'QAYTIP KELGEN JÚK',desc:'Júk mashinasınıń izine túsip, qáwipsiz aralıqtan baqıla.',objective:'Jol boyındaǵı belgili orınǵa jet',dialog:'Aydos: «Házir urıs emes, dálil kerek. Mashinanıń izinen shıǵıp ketpe.»',targetClass:'settlement',preferFar:true,reward:22000}
    ]
  },
  {
    id: 'chapter-04', title: 'EKI TÁREP', description: 'Qaharman bir-birine qarsı eki topar menen sóylesip, kimge iseniwdi ózi sheshedi.',
    missions: [
      {id:'04-01',title:'BIRINSHI XABAR',desc:'Bir táreptiń usınısın tıńla hám onıń aytqan ornın tekser.',objective:'Guwa menen ushırasıw ornına bar',dialog:'Guwa: «Men tek kórgenimdi aytaman. Qalǵanın ózińiz salıstırıń.»',targetClass:'service',reward:20000},
      {id:'04-02',title:'EKINSHI XABAR',desc:'Ekinshi táreptiń dálilin alıp, eki xabardı salıstır.',objective:'Ekinshi ushırasıw noqatına jet',dialog:'Xızmetker: «Bir adamdı ayıplaw ańsat. Biraq hújjetti tekseriw kerek.»',targetClass:'landmark',reward:22000},
      {id:'04-03',title:'TANDAW',desc:'Guwaǵa járdem beriw yamasa dálildi aldın ala tekseriw haqqında sheshim qabıl et.',objective:'Kelisim noqatına bar hám sheshim qabıl et',dialog:'Aydos: «Bul sheshim keyingi adamlarǵa da tásir etedi. Qaysı jol menen baramız?»',targetClass:'settlement',choices:[
        {id:'protect_witness',label:'Guwani qorǵaw',response:'Aydos: «Guwanı qáwipsiz jerge alıp ketemiz.»',effects:{trust:2,evidence:1,heat:0}},
        {id:'verify_first',label:'Dálildi aldın tekseriw',response:'Aydos: «Aldın faktlerdi tastıyıqlaymız. Hesh kimge ádilsiz ayıp taǵılmasın.»',effects:{trust:1,evidence:2,heat:0}},
        {id:'confront_now',label:'Qarsı tárep penen sóylesiw',response:'Aydos: «Tuwrı sóylesemiz, biraq qáwip joqarılaydı.»',effects:{trust:0,evidence:1,heat:2}}
      ],reward:26000}
    ]
  },
  {
    id: 'chapter-05', title: 'QARA BAZAR', description: 'Jasırın sawda jolı ashıladı. Qaharman dálildi joǵaltpay, qáwipsiz jıynawı kerek.',
    missions: [
      {id:'05-01',title:'BAZARDAǴI IZ',desc:'Jasırın sawdaǵa qatnası bar noqatlardı salıstır.',objective:'Sawda noqatındaǵı belgige bar',dialog:'Sawdagar: «Men tek júkti qabılladım. Kim jiberгенin bilmeymen.»',targetClass:'market',reward:22000},
      {id:'05-02',title:'JASIRIN SAQLAW ORNI',desc:'Júk saqlanǵan orınǵa jetip, qaldırılǵan qáǵazdı al.',objective:'Saqlaw ornı bolıwı múmkin noqatqa bar',dialog:'Aydos: «Qáǵazdı ózgertpe. Onıń qaydan kelgenin saqlap qalıw kerek.»',targetClass:'service',reward:24000},
      {id:'05-03',title:'DÁLIL TIZBEGI',desc:'Tabılǵan hújjetlerdi bir-birine baylanıstır.',objective:'Dálil tapsırıw noqatına jet',dialog:'Analitik: «Bir hújjet jetpeydi. Waqıtı, ornı hám derek kózi birge tekseriledi.»',targetClass:'landmark',reward:28000}
    ]
  },
  {
    id: 'chapter-06', title: 'ORAL SIRI', description: 'Izler Mo‘ynoq hám qurǵaǵan Aral jaǵına qaray alıp baradı. Tariyxiy orınlar hám ekologiyalıq izler ashıladı.',
    missions: [
      {id:'06-01',title:'MO‘YNAQ JOLI',desc:'Aral jaǵına qaray jolǵa shıq. Marshrut hám hawa jaǵdayın tekser.',objective:'Aral tárepindegi jaqın orınǵa bar',dialog:'Aydos: «Bul jerdiń tariyxın bilmey turıp, bul jerdegi sırdı túsiniw qıyın.»',targetClass:'settlement',preferFar:true,nameHints:['mo‘ynoq','moynaq','muynak','moynoq'],reward:30000},
      {id:'06-02',title:'ESKI PORT',desc:'Eski port hám balıqshılıq tariyxına baylanıslı belgini izde.',objective:'Aral jaǵındaǵı belgili orınǵa jet',dialog:'Jergilikli turǵın: «Suw shegingende, kóp adamnıń izi de joǵaldı. Biraq estelikler qaldı.»',targetClass:'landmark',preferFar:true,reward:32000},
      {id:'06-03',title:'QURǴAǴAN TEŃIZ JAǴASI',desc:'Qurǵaǵan teńiz tabanındaǵı qáwipsiz baqlaw noqatına bar. Bathymetry joq jerdi oylap tapпа.',objective:'Aral boyındaǵı haqıyqıy geografiyalıq noqatqa jet',dialog:'Radio: «Bul jerdegi izlerdi tek koordinata hám derek menen tastıyıqlaymız. Belgisiz jerdi kartaǵa qosпа.»',targetClass:'landmark',preferFar:true,reward:35000}
    ]
  },
  {
    id: 'chapter-07', title: 'QARAMA-QARSILIQ', description: 'Qarsılas toparlar arasındaǵı kelispewshilik ashıq qarsılıqqa aylanadı. Qaharman adamlarǵa zıyan jetkizbewge háreket etedi.',
    missions: [
      {id:'07-01',title:'TOPAR IZINEN',desc:'Qarsılas toparǵa baylanıslı transport izlerin tekser.',objective:'Transport izine baylanıslı noqatqa jet',dialog:'Aydos: «Qáwipsizlikti saqla. Bizge tirik guwa hám tastıyıqlanǵan dálil kerek.»',targetClass:'transport',reward:30000},
      {id:'07-02',title:'TÁSIRLI GUWA',desc:'Guwaǵa qáwipsiz jerde ushırasıp, xabarın jazıp al.',objective:'Guwa menen ushırasıw ornına bar',dialog:'Guwa: «Men kórgenimniń bári osı. Qalǵanın tekseriw sizlerdiń isińiz.»',targetClass:'service',reward:32000},
      {id:'07-03',title:'QARSILIQ',desc:'Qarsılas toparlar arasındaǵı kelisim ornına jetip, jaǵdaydı tınıshlandır.',objective:'Kelisim noqatına bar',dialog:'Aydos: «Bir qáte sheshim pútkil aymaqqa zıyan keltiriwi múmkin.»',targetClass:'settlement',reward:36000}
    ]
  },
  {
    id: 'chapter-08', title: 'SHAHARDAǴI QARSILIQ', description: 'Nókistegi qáwip kúsheyedi. Qutqarıw, xabar beriw hám infrastrukturanı qorǵaw birinshi orınǵa shıǵadı.',
    missions: [
      {id:'08-01',title:'NÓKIS QÁWIPSIZLIGI',desc:'Qalaǵa qaytıp, qáwipsiz noqatlar arasında jol ash.',objective:'Qala xızmet noqatına jet',dialog:'Dispecher: «Adamlarǵa járdem kerek. Birinshi náwbette qáwipsiz jol ashıń.»',targetClass:'service',reward:35000},
      {id:'08-02',title:'RADIO XABARI',desc:'Baylanıs noqatınan xabar alıp, qutqarıw toparına jetkiz.',objective:'Baylanıs noqatına bar',dialog:'Dispecher: «Xabar alındı. Qutqarıw toparı jolǵa shıqtı.»',targetClass:'transport',reward:38000},
      {id:'08-03',title:'QUTQARIW',desc:'Qáwipli aymaqta qalǵan adamlardı qáwipsiz noqatqa jetkeriwge járdemles.',objective:'Qutqarıw ushın belgilengen orınǵa bar',dialog:'Aydos: «Búgin jeńis san menen ólshenbeydi. Adamlar aman qalıwı kerek.»',targetClass:'landmark',reward:42000}
    ]
  },
  {
    id: 'chapter-09', title: 'SOŃǴI ODAQ', description: 'Aldınǵı dáliller birlesken háreketke jol ashadi. Qaharman aqırǵı kelisimdi dúziwge tırısadı.',
    missions: [
      {id:'09-01',title:'DOSLIQ SHÁRTI',desc:'Búrınǵı guwalar menen qayta ushırasıp, birlesken sheshim usın.',objective:'Kelisim ushın belgilengen noqatqa jet',dialog:'Guwa: «Eger dáliller ashıq bolsa, men de járdem beremen.»',targetClass:'settlement',reward:40000},
      {id:'09-02',title:'JOLDI ASHIW',desc:'Birlesken topar ushın qáwipsiz transport jolın tekser.',objective:'Transport marshrutındaǵı noqatqa bar',dialog:'Mexanik: «Jol ashıq. Biraq hár bir burılısta xabar berip turıń.»',targetClass:'transport',reward:42000},
      {id:'09-03',title:'BIRLESKEN ÁMEL',desc:'Dálillerdi bir orayǵa jıynap, keyingi qádemdi belgile.',objective:'Birlesken topar menen ushırasıw ornına jet',dialog:'Aydos: «Endi aqırǵı sheshimge tayarmız. Hár kim óz juwapkershiligin biliwi kerek.»',targetClass:'service',choices:[
        {id:'public_review',label:'Ashıq tekseriwdi qollaw',response:'Topar: «Barlıq dálil ǵárezsiz tekseriwge beriledi.»',effects:{trust:2,evidence:2,heat:0}},
        {id:'quiet_transfer',label:'Dálildi qáwipsiz tapsırıw',response:'Topar: «Dálil qorǵalǵan arna arqalı tapsırıladı.»',effects:{trust:2,evidence:1,heat:0}},
        {id:'direct_action',label:'Tez háreket etiw',response:'Topar: «Tez sheshim qabıl etemiz, biraq qáwip joqarı.»',effects:{trust:0,evidence:0,heat:2}}
      ],reward:48000}
    ]
  },
  {
    id: 'chapter-10', title: 'SOŃǴI SHEGARA', description: 'Aqırǵı dálil hám qaharmannıń sheshimi Qaraqalpaqstan ushın jańa basqıshtı belgileydi.',
    missions: [
      {id:'10-01',title:'SHEGARA ALDINDA',desc:'Aqırǵı jolǵa shıǵıp, dálil tapsırılatın noqatqa jet.',objective:'Aqırǵı marshrut noqatına bar',dialog:'Aydos: «Biz bul jerge ańsat kelmedik. Endi hár bir qádemdi tastıyıqlaw kerek.»',targetClass:'transport',preferFar:true,reward:50000},
      {id:'10-02',title:'SOŃǴI DÁLIL',desc:'Barlıq jıynalǵan maǵlıwmatlardı salıstırıp, aqırǵı dálildi tastıyıqla.',objective:'Aqırǵı tekseriw noqatına jet',dialog:'Analitik: «Dáliller bir-birine sáykes. Endi sheshimniń juwapkershiligi sizde.»',targetClass:'landmark',preferFar:true,reward:55000},
      {id:'10-03',title:'SOŃǴI SHESHIM',desc:'Qaraqalpaqstan keleshegi haqqında aqırǵı sheshimdi qabıl et.',objective:'Sońǵı ushırasıw ornına bar hám aqırǵı sheshimdi qabıl et',dialog:'Aydos: «Bul shegara tek geografiyalıq sızıq emes. Bul — biz qorǵawǵa tiyisli bolǵan úyimiz.»',targetClass:'settlement',preferFar:true,choices:[
        {id:'evidence_public',label:'Dálildi ashıq tekseriwge beriw',response:'Aqırı: Dáliller ashıq tekseriwge berildi. Qáwipsizlik hám juwapkershilik birinshi orında qaldı.',effects:{trust:2,evidence:3,heat:0},ending:'open_review'},
        {id:'evidence_protected',label:'Dálildi qorǵalǵan komissiyaǵa tapsırıw',response:'Aqırı: Dáliller qorǵalǵan komissiyaǵa tapsırıldı. Guwalar qáwipsizligi saqlandı.',effects:{trust:3,evidence:2,heat:0},ending:'protected_justice'},
        {id:'walk_away',label:'Qarsılıqtı toqtatıp, jańa ómir baslaw',response:'Aqırı: Qarsılıq toqtadı, biraq barlıq sorawlar ashıq qaldı. Qaharman jańa jol tańladı.',effects:{trust:1,evidence:0,heat:0},ending:'quiet_future'}
      ],reward:100000}
    ]
  }
];

export const CAMPAIGN_MISSION_COUNT = CAMPAIGN.reduce((sum, chapter) => sum + chapter.missions.length, 0);
