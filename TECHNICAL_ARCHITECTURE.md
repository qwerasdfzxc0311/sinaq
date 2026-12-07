# TECHNICAL_ARCHITECTURE.md

## Loyiha arxitekturi

SINNAQ o'yini **modullaraysh** lozimga solingan. Barcha tizimlar yagona o'yin holati va umumiy ma'lumotlar orqali ishlaydi.

### 1. Asosiy tizimler

| Modul | Tavsifi | Asosiy vazifalar |
|-------|---------|-----------------|
| **World Engine** | Hudud xaritasi, terran, og'ol kartalari | Geografik xaarita, LOD, world streaming, terrain optimization |
| **Character Engine** | O'yinchi va NPC harakati, animatsiya | Personaj boshqaruvi, javob, animatsiya siklolari |
| **Vehicle Engine** | Transportlar, mashina fizikasi | Avtomobil boshqaruvi, transport fizika, ijrosh, sakrash |
| **NPC Engine** | Aholi va dunyo tizi | Ko'chmagan odamlarga qarshi, AI harakatlar, muloqot |
| **Combat Engine** | Jang va harakatlar | Dushman AI, qidruv tizimlari, qurolli to'qnashuvlar |
| **Mission Engine** | Missiyalar va voqea | Missiya vaqti, tanlovlar, keyingi voqealar |
| **Cinematic Engine** | Kinematika va video | Intro sahnalar, kamera harakati, subtitr, ovoz |
| **Audio Engine** | musiqa va ses | Musiqa, ses effektlar, atmoda tovushlar |
| **Save System** | Saqlash va qayta tiklash | Oyin holati, pul, inventar, transportlar |
| **UI System** | Interfeys va boshqaruv | Mini-xarita, GPS, menyu, tugmalar |
| **Mobile Controller** | Telefon boshqaruvi | Sensorli joystick, ekran tugmalari, FPS sozlamalari |

### 2. Texnologiya

- **3D Engine**: Three.js/WebGL
- **Loyihanjahon**: GitHub Pages
- **Mobil**: Samsung Android telefonlari
- **Fizika**: O'zimiz yozilgan va trepple physics amalga oshirilishi mumkin
- **Streaming**: World streaming, dynamic loading, LOD (Level of Detail)

### 3. Ma'lumotlar strukturi

```json
{
  "gameState": {
    "player": { ... },
    "world": { ... },
    "missions": [ ... ],
    "inventory": { ... },
    "vehicles": [ ... ]
  }
}
```

### 4. Qurilma optimizatsiyasi

- **Desktop**: Past, o'rta, yuqori grafikka o'rnatish
- **Mobile**: Faqat past va o'rta rejimlar, FPS cheklovi
- **Sensor**: Joystick va kamera uchun qo'llanma
- **Xotira**: Chunki texture va modelarni optimallashtirish

### 5. Commit va deploy strategy

1. Har bir modul branch-da ishlab chiqiladi
2. Test natijalari TEST_REPORT.mdga yoziladi
3. Baqarilgandan keyin main branch push
4. GitHub Actions orqali GitHub Pages build