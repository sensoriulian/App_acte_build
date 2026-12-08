# Expirări

**Aplicație Android 100% offline care îți amintește la timp de expirarea documentelor importante**: RCA, ITP, rovinietă, buletin, permis, pașaport, carduri bancare, asigurări de locuință, verificări ISCIR și altele.

Fără cont, fără server, fără reclame. Datele rămân în telefon.

[⬇️ Descarcă ultima versiune (APK)](../../releases/latest) · [📝 Ce e nou în fiecare versiune](CHANGELOG.md)

<p align="center">
  <img src="docs/screenshots/home_1_acasa.png" width="230" alt="Ecranul principal" />
  <img src="docs/screenshots/categories_2_categorii.png" width="230" alt="Categorii și cheltuieli" />
  <img src="docs/screenshots/history_3_istoric.png" width="230" alt="Istoric" />
</p>

---

## Funcții

### Carduri colorate după urgență
| Culoare | Timp rămas | Etichetă |
|---|---|---|
| 🔴 Roșu | ≤ 14 zile sau expirat | Urgent / Expirat |
| 🟠 Portocaliu | 15–45 zile | În curând |
| 🟢 Verde | peste 45 zile | Sigur |

Fiecare card arată cât timp a rămas (în zile, săptămâni sau luni), o bară de progres cu procentul de valabilitate rămasă și data exactă a expirării.

### Notificări care nu se pierd
- **Prima alertă** cu 1–12 săptămâni înainte de expirare (implicit 6), reglabilă pentru fiecare document
- **Repetare** la 7, 14 sau 30 de zile, până apeși **„Reînnoit”**
- **Alerte suplimentare** cu 3 zile înainte și în ziua expirării
- Butonul **„Mâine”** din notificare amână alerta cu o zi
- Rezistă la repornirea telefonului, la modul Doze și la economisirea bateriei (AlarmManager exact + WorkManager + BootReceiver)

### Reînnoire dintr-o atingere
Butonul **„Reînnoit”** oferă +6 luni, +1, +2, +5 sau +10 ani, ori o dată aleasă din calendar, plus câmp opțional pentru cost. Termenul vechi trece în **Istoric**, iar alertele se reprogramează automat.

### Scanare OCR offline
Fotografiezi documentul și aplicația găsește singură data expirării (ML Kit, fără internet). Recunoaște formatele `12.03.2030`, `12/03/2030`, `12-03-2030`, `12.03.30`, `2030-03-12`, `08/29` (carduri) și `15 IAN/JAN 2031`. Dacă pe document sunt mai multe date, o alege pe cea mai îndepărtată.

### Șabloane rapide
| Categorie | Șabloane |
|---|---|
| 🚗 Auto | RCA, ITP, Rovinietă, CASCO, Trusă medicală / Extinctor, Revizie auto |
| 🪪 Acte | Carte de identitate, Permis de conducere, Pașaport |
| 💳 Carduri | Card bancar |
| 🏠 Casă | Asigurare PAD, Asigurare locuință, Verificare centrală (ISCIR), Verificare / Revizie instalație gaze |
| 📄 Altele | Garanție produs, Abonament |

### Și în plus
- **Persoană / vehicul** pe fiecare document (ex. „Andrei”, „Logan”), cu filtru rapid
- **Poze cu documentul** (față / verso), păstrate doar în aplicație, nu în galerie
- **Cheltuieli**: costul fiecărei reînnoiri și totalul pe an, pe categorii
- **Backup**: export / import manual (.zip cu documente și poze) și **backup automat săptămânal** într-un folder ales de tine (de exemplu unul sincronizat cu Drive)
- **Memento** dacă n-ai mai făcut backup de 30 de zile
- **Export în calendar** (.ics) pentru Google Calendar sau orice altă aplicație de calendar
- **Blocare cu amprentă / PIN**
- **Limbă**: Română / English / limba sistemului, din Setări

---

## Instalare

1. Deschide [Releases](../../releases/latest) și descarcă fișierul `Expirari-v1.0.X.apk`
2. Deschide-l pe telefon și permite instalarea din această sursă
3. La prima pornire, permite notificările
4. În **Setări → Notificări** apasă pe rândurile galbene până devin toate verzi (notificări, alarme exacte, baterie nerestricționată), apoi apasă **„Trimite notificare de test”**

Versiunile noi se instalează direct peste cea veche, iar datele se păstrează.

Cerințe: Android 8.0 sau mai nou.

---

## English

**Expirări** ("Expiries") is a fully offline Android app that reminds you before your documents expire: car insurance, roadworthiness test, road vignette, ID card, driving licence, passport, bank cards, home insurance and more.

- Colour-coded cards (red / amber / green) with a progress bar and time left
- Recurring reminders (first one 1–12 weeks before, then every 7/14/30 days) until you tap **Renewed**, plus alerts 3 days before and on the day. A **Tomorrow** button snoozes a reminder by one day.
- One-tap renewal (+6 months … +10 years) with history and cost tracking
- Offline OCR scan of the expiry date (ML Kit on-device)
- Owner / vehicle tag, document photos, yearly expenses
- Manual and weekly automatic backup (.zip), calendar export (.ics)
- Fingerprint / PIN lock
- Romanian and English UI, switchable in Settings

<p align="center">
  <img src="docs/screenshots/homeEnglish_4_home_english.png" width="230" alt="Home screen in English" />
</p>

---

## Pentru dezvoltatori

| Componentă | Tehnologie |
|---|---|
| UI | Kotlin, Jetpack Compose, Material 3 |
| Date | Room (SQLite local), migrări de schemă |
| Alerte | AlarmManager (`setExactAndAllowWhileIdle`), WorkManager, BootReceiver |
| OCR | CameraX + ML Kit Text Recognition (bundled, offline) |
| Securitate | AndroidX Biometric |
| Backup | Storage Access Framework, ZIP, iCalendar |

- **Build automat:** fiecare push pe `main` rulează testele, compilează APK-ul semnat și îl publică în Releases (`.github/workflows/build.yml`)
- **Capturi de ecran:** generate automat cu [Paparazzi](https://github.com/cashapp/paparazzi), fără telefon (`.github/workflows/screenshots.yml`), și salvate în `docs/screenshots/`
- **Semnare:** cheia se află doar în GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`), nu în cod

minSdk 26 · targetSdk 35 · Licență: MIT
