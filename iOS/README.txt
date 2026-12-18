UNSERE ZEIT - iOS (SwiftUI + WidgetKit), iOS 17 oder neuer
===========================================================
Wichtig: iOS-Apps kann man nur mit Apple-Werkzeugen bauen und muss sie signieren.
Die APK-Variante für Android liegt separat bei.

WEG 1: Mit einem Mac
1. XcodeGen installieren:  brew install xcodegen
2. In diesem Ordner:      xcodegen generate
3. UnsereZeit.xcodeproj in Xcode öffnen, bei beiden Targets (UnsereZeit und UnsereZeitWidget)
   unter "Signing & Capabilities" dein Team wählen, App Group "group.de.unserezeit.app" aktiv lassen.
4. iPhone anschließen und Run drücken.

WEG 2: Ohne Mac (GitHub baut es)
1. Auf github.com neues Repository anlegen, alle Dateien (auch den Ordner ".github") hochladen.
2. Actions -> "iOS bauen" -> Run workflow -> Artifact "Unsere-Zeit-IPA" laden.
3. Die IPA ist unsigniert. Mit Sideloadly oder AltStore und deiner Apple-ID aufs iPhone signieren.
   Hinweis: Das Widget teilt Daten über eine "App Group". Das klappt zuverlässig nur mit einem
   bezahlten Apple-Developer-Konto (99 USD/Jahr). Mit kostenloser Apple-ID kann die App laufen,
   das Widget aber evtl. die Einstellungen nicht sehen.

BENUTZUNG
- Zahnrad oben rechts: Datum/Uhrzeit, Hintergrundbild, Weichzeichnen, Abdunkeln, Sättigung.
- Links/rechts wischen: Alles / Jahre / Monate / Wochen / Tage / Stunden / Minuten / Sekunden.
- Widget: Home-Screen lange drücken -> "+" -> "Unsere Zeit".
