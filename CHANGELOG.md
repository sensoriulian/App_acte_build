# Istoric versiuni (Changelog)

Descarcă versiunile din [Releases](../../releases). Notele fiecărei versiuni sunt și în `docs/releases/`.

# v1.0.9

### Ce e nou în v1.0.9

### 🐛 Reparații
- **Text alb pe fundal închis:** titlurile („Expirări”, „Categorii”, numele categoriilor, „Cheltuieli”) apăreau negre pe fundalul închis. Acum sunt albe peste tot.
- **Bara de progres** se afișează imediat cu procentul corect. Înainte pornea de la 0%.

### 📄 Pagina proiectului
- README complet în română și engleză, cu lista tuturor funcțiilor și pași de instalare
- Capturi de ecran generate automat (Acasă, Categorii, Istoric, Acasă în engleză)

---
🔑 Semnat cu cheia permanentă — se instalează peste versiunile v1.0.3+ fără pierderea datelor.

# v1.0.8

### Ce e nou în v1.0.8

Versiune tehnică: **aceleași funcții ca v1.0.6**, fără schimbări vizibile.

- Pregătire pentru capturile de ecran automate (Paparazzi) din README
- Ecranele Categorii și Istoric reorganizate intern, ca să poată fi desenate fără telefon

> ⚠️ Are încă bug-ul cu titlurile negre pe fundal închis. Folosește **v1.0.9**.

---
🔑 Semnat cu cheia permanentă — se instalează peste versiunile v1.0.3+ fără pierderea datelor.

# v1.0.6

### Ce e nou în v1.0.6 — actualizare mare

### 🏠 Șabloane și categorii noi
- Categorie nouă **Casă**: Asigurare PAD, Asigurare locuință, Verificare centrală (ISCIR), Verificare instalație gaze, Revizie instalație gaze
- **Auto:** Revizie auto
- **Altele:** Garanție produs, Abonament

### 👤 Persoană / vehicul
- Câmp nou pe fiecare document (ex. „Andrei”, „Logan”), cu sugestii din ce ai introdus deja
- Filtru rapid pe ecranul Acasă

### 📷 Poze cu documentul
- Față / verso, din cameră sau din galerie
- Păstrate doar în aplicație, nu apar în galerie

### 💰 Costuri
- Suma plătită la salvare și la „Reînnoit”
- În **Categorii**: totalul pe anul curent și pe cel trecut, împărțit pe categorii
- Costul apare și în Istoric

### 🔔 Notificări
- Buton nou **„Mâine”** pe notificare, care amână alerta cu o zi

### 💾 Backup
- Backup-ul e acum **.zip** (documente + poze). Importul acceptă și fișierele .json vechi.
- **Backup automat săptămânal** într-un folder ales de tine (ex. sincronizat cu Drive)
- Memento dacă n-ai făcut backup de 30 de zile

### 📅 Calendar
- **Export .ics** cu datele de expirare, pentru Google Calendar

Baza de date se actualizează automat, iar documentele existente se păstrează.

> ⚠️ Are bug-ul cu titlurile negre pe fundal închis. Folosește **v1.0.9**.

---
🔑 Semnat cu cheia permanentă — se instalează peste versiunile v1.0.3+ fără pierderea datelor.

# v1.0.5

### Ce e nou în v1.0.5 — design nou

- **Carduri** cu fundal în culoarea urgenței și strălucire în jur
- Iconiță conturată în cerc și **ilustrație mare, ștearsă, în fundal** (mașină, card, act)
- Eticheta (Urgent / În curând / Sigur) și **timpul rămas mare** în dreapta sus
- **Procentul** de valabilitate deasupra barei de progres
- „Expiră pe: **15 Dec 2026**”, cu luna în litere
- Buton „Reînnoit” mai mic, jos în stânga
- **Fundal gradient** bleumarin și buton + mai mare, cu strălucire
- **Bară de navigare nouă**, cu linie cyan deasupra tab-ului activ

---
🔑 Semnat cu cheia permanentă — se instalează peste versiunile v1.0.3+ fără pierderea datelor.

# v1.0.3

### v1.0.3 — prima versiune stabilă

Prima versiune **semnată cu cheia permanentă**. De aici, toate versiunile se instalează una peste alta fără pierderea datelor.

### Funcții
- Carduri colorate după urgență (roșu ≤ 14 zile, portocaliu 15–45, verde > 45), cu bară de progres
- Filtre (Toate / Auto / Acte / Carduri / Altele) și căutare
- **Notificări în cascadă:** prima cu 1–12 săptămâni înainte (implicit 6), apoi la 7/14/30 de zile până la „Reînnoit”, plus cu 3 zile înainte și în ziua expirării. Rezistă la repornire și la economisirea bateriei.
- **Buton „Reînnoit”:** +6 luni / +1 / +2 / +5 / +10 ani sau dată din calendar. Termenul vechi trece în Istoric.
- **Scanare OCR offline** a datei de expirare (ML Kit)
- Șabloane: RCA, ITP, Rovinietă, CASCO, Trusă/Extinctor, CI, Permis, Pașaport, Card bancar
- Blocare cu amprentă / PIN
- Export / import JSON
- **Limbă:** Română / English / sistem

> Dacă ai instalat v1.0.1 sau v1.0.2, dezinstalează-le o dată înainte (erau semnate cu altă cheie).

# v1.0.2

### v1.0.2 — build de test ⚠️ nu instala

Același cod ca **v1.0.3**, dar semnat cu o **cheie temporară** (generat înainte de configurarea cheii permanente).

Nu se poate actualiza peste el. **Folosește v1.0.3 sau mai nou.**

