# Wrenchcode_ Audio Sync v0.01 — experimentele broncode

Doel: media-audio van één gekozen Android-app omleiden naar Bluetooth en 0–5000 ms vertragen. Geen permanente systeemwijzigingen, geen opslag van geluid. Standaard 2000 ms. Java, Android 11+, Shizuku v13. Geen backend. De gekozen UID en media-usage beperken de proef; apps met gedeelde UID kunnen dezelfde route gebruiken.

## APK bouwen (Windows)
1. Installeer Android Studio via https://developer.android.com/studio.
2. Open SDK Manager en installeer Android SDK Platform 35 en Android SDK Build-Tools 35.0.0. Accepteer licenties. Gebruik JDK 17 of de meegeleverde compatibele JBR.
3. Pak de ZIP uit. Open PowerShell in deze projectmap.
4. Voer `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\Build-APK.ps1` uit. Dit geldt alleen voor het gestarte PowerShell-proces. Het script downloadt Gradle 8.9 vanaf de officiële server en controleert de SHA256. Gradle haalt Android Gradle Plugin en Shizuku-dependencies op.
5. De debug-APK staat bij succesvolle build in `app\build\outputs\apk\debug\app-debug.apk`. Je kunt de projectmap ook in Android Studio openen (Gradle 8.9 als lokale distributie instellen indien nodig).
6. Installeer op je eigen toestel, eventueel met `adb install -r app\build\outputs\apk\debug\app-debug.apk`.

## Toesteltest
- Installeer Shizuku via https://shizuku.rikka.app/ en start het via draadloze foutopsporing of ADB volgens https://shizuku.rikka.app/guide/setup/ .
- Verbind een Bluetooth-hoofdtelefoon/luidspreker. Begin met laag volume. Open Audio Sync, verbind Shizuku en geef toestemming. Kies eerst een gewone mediaspeler zonder beschermde content.
- Start de route en speel een testvideo af. Controleer of het oorspronkelijke geluid verdwijnt en er uitsluitend vertraagd geluid klinkt. Stel bij in stappen van 10 ms. De totale vertraging omvat ook Android/Bluetooth-latency.
- Stop bij echo, stilte, verkeerde uitvoer of hapering. STOP verwijdert de route; bij problemen stop de Shizuku-service en herstart zo nodig de telefoon. Kopieer diagnose uit de app. Sluit de app niet via terug terwijl je test; wissel via Home. Android kan het proces op de achtergrond alsnog stoppen.

## Grenzen / teststatus
- De broncode gebruikt reflectie op niet-publieke AudioPolicy API's in een Shizuku UserService. Shellrechten, verborgen API's, Context/attribution, OEM-routing en Android-versie kunnen de route blokkeren. Shizuku is geen garantie op MODIFY_AUDIO_ROUTING. Geen DRM- of capture-policy-omzeiling. Netflix/Chrome en andere apps kunnen niet werken.
- Alleen een geselecteerde media-app, niet automatisch alle apps. Bluetooth-voorkeur is geen harde routegarantie. Stop bij routewisseling; een kort geluid op een andere uitgang is niet uitgesloten. Geen gesprekken of microfoonopname beoogd.
- Geen foreground service, notificatiebediening, overlay, automatische start of Bluetooth-profielen in deze versie. Activity heartbeat stopt de route na circa 12 seconden zonder verbinding; bij beëindiging van het proces hoort Android de policy op te ruimen. Dat gedrag is niet op hardware getest.
- De PCM-buffer is met javac getest voor stereo-impulsen op 0, 10, 2000, 5000 ms. De Android-app zelf is NIET gecompileerd of op hardware getest: deze omgeving heeft geen Android SDK/Gradle. Build- en runtime-fouten zijn mogelijk. Dit is een experimenteel ontwikkelproject, geen gegarandeerd werkende APK.
- Verander de delay tijdens stilte: plotselinge bufferwijzigingen kunnen hoorbare sprongen veroorzaken.

## Bronnen
- https://github.com/RikkaApps/Shizuku-API
- https://android.googlesource.com/platform/frameworks/base/+/master/media/java/android/media/audiopolicy/AudioMixingRule.java
- https://github.com/timschneeb/RootlessJamesDSP (referentie voor beperkingen; geen code uit dat project overgenomen)

## APK bouwen via GitHub Actions (zonder Android Studio)
1. Maak een private repository met naam `wrenchcode-audio-sync` op https://github.com/new .
2. Plaats de uitgepakte projectbestanden in de hoofdmap van de repository, inclusief `.github/workflows/build-apk.yml` en `.gitignore`. Upload niet de ZIP zelf. Gebruik GitHub Desktop of Git. Bij webupload kan de verborgen map ontbreken; maak dan het workflowbestand via Add file > Create new file en plak de volledige YAML.
3. Commit de bestanden. Open Actions > Build Android APK. De workflow start bij een push; indien nodig selecteer Run workflow op de standaardbranch. Zorg dat Actions toegestaan zijn.
4. Open een geslaagde run en download onder Artifacts `Wrenchcode-AudioSync-APK`. Pak de artifact-ZIP uit; deze bevat de debug-APK en een SHA256-controlebestand.
5. Installeer de APK op je toestel en volg de toesteltest hierboven.

De cloudworkflow voert eerst de Java-buffertest uit en compileert vervolgens met JDK 17, Gradle 8.9 en Android SDK 35. De workflow is voorbereid, maar nog niet uitgevoerd op GitHub. Debug-APK's zijn voor tests, niet voor publicatie; elke schone runner kan een andere debug-sleutel gebruiken, zodat bij updates mogelijk eerst de oude APK verwijderd moet worden. Voor betrouwbare updates is later een vaste ondertekeningssleutel nodig. Bewaar die nooit in de repository. GitHub Actions kan afhankelijk van je account en gebruikslimieten kosten veroorzaken.
