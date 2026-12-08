# Expirări

Aplicație Android **100% offline** pentru urmărirea datelor de expirare ale documentelor importante: acte auto (RCA, ITP, rovinietă, CASCO), acte personale (carte de identitate, permis, pașaport) și carduri bancare.

*An offline Android app that tracks expiry dates for car documents, IDs and bank cards. Available in Romanian and English (switchable in Settings).*

## Funcții

- **Temă dark „fintech wallet”**: carduri colorate după urgență (roșu ≤ 14 zile, portocaliu 15–45 zile, verde > 45 zile) și bară de progres
- **Filtre rapide** (Toate / Auto / Acte / Carduri / Altele) și căutare după nume, număr sau bancă
- **Notificări în cascadă**: prima alertă cu 1–12 săptămâni înainte (implicit 6), repetare la 7/14/30 de zile până apeși „Reînnoit”, plus alerte cu 3 zile înainte și în ziua expirării. Folosesc AlarmManager exact, WorkManager și repornire automată după boot.
- **Buton „Reînnoit”**: +6 luni / +1 / +2 / +5 / +10 ani sau dată din calendar. Termenul vechi trece în **Istoric**.
- **Scanare OCR offline** (CameraX + ML Kit on-device): detectează data de expirare de pe CI, permis, talon sau card
- **Șabloane rapide** cu durate implicite (RCA +1 an, CI +10 ani, card +4 ani…)
- **Blocare cu amprentă / PIN**
- **Backup JSON** manual (export/import), fără cloud
- **Limbă**: Română / English / limba sistemului

## Instalare

1. Deschide [Releases](../../releases) și descarcă ultimul fișier `Expirari-v1.0.X.apk`
2. Deschide-l pe telefon și permite instalarea din surse necunoscute
3. La prima pornire, permite notificările. În **Setări → Notificări** verifică dacă toate cele trei rânduri sunt verzi (notificări, alarme exacte, baterie nerestricționată).

## Build

Fiecare push pe `main` compilează automat APK-ul prin GitHub Actions (`.github/workflows/build.yml`) și îl publică în Releases.

Tehnologii: Kotlin, Jetpack Compose (Material 3), Room, WorkManager, AlarmManager, CameraX, ML Kit Text Recognition, AndroidX Biometric. minSdk 26 (Android 8.0), targetSdk 35.
