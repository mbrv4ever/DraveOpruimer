# DraveOpruimer

**NL** — Een kleine, gratis Android-app voor (oude) telefoons. Hij laat zien welke gewone apps stiekem op de achtergrond kunnen draaien en ruimt ze met één tik op. Zo wordt je telefoon sneller en gaat de batterij langer mee.

**EN** — A small, free Android app for (older) phones. It shows which regular apps may be running in the background and cleans them up with one tap, so your phone gets faster and the battery lasts longer.

[![Uitlegvideo / explainer video](https://dravenlock.nl/video/DraveOpruimer.jpg)](https://dravenlock.nl/video/DraveOpruimer.mp4)

▶ **[Bekijk de uitlegvideo / watch the explainer video (Dutch)](https://dravenlock.nl/video/DraveOpruimer.mp4)**

## Wat doet hij? / What does it do?
- Lijst van alle niet-systeem-apps die niet gestopt zijn / list of all non-system apps that are not stopped
- **Rode rand** = die app draait nu een dienst / **red border** = that app is running a service right now
- Grote knop **"Ruim alles op"** / big **"Clean up all"** button
- Per app een **Stop**-knop naar "Gedwongen stoppen" / a **Stop** button per app that opens "Force stop"
- Systeem-apps blijven altijd met rust / system apps are always left alone
- Groot, duidelijk, Nederlands en Engels / big, clear, Dutch and English
- Werkt vanaf Android 5, 66 KB, geen internet nodig, geen reclame / works from Android 5, 66 KB, no internet needed, no ads

## Installeren / Install
1. Download `DraveOpruimer-0.1.0.apk` bij [Releases](../../releases).
2. Tik erop en sta "onbekende apps" toe / tap it and allow "unknown apps".
3. Open de app, tik op **Geef toegang** en zet DraveOpruimer aan bij *Gebruikstoegang* / tap **Allow access** and enable DraveOpruimer under *Usage access*.

Zie ook de snelgids (PDF) bij de release / see the quick guide (PDF) in the release.

## Bouwen / Build
Java, Android Gradle Plugin 8.7.3, compileSdk 34, minSdk 21. Zet je eigen sleutel in `sleutel/sleutel.properties` (niet meegeleverd) en draai `gradle assembleRelease`.

## Doneren / Donate
Donationware — [paypal.me/roger076](https://paypal.me/roger076) · service@dravenlock.nl · [dravenlock.nl](https://dravenlock.nl)

Licentie / License: GPL-3.0 — © Dravenlock
