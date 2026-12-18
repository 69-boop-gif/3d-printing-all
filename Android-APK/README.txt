UNSERE ZEIT - Beziehungs-Zähler App mit Home-Screen-Widget
==========================================================

WEG 1: APK ohne Android Studio bauen lassen (GitHub, kostenlos)
1. Auf github.com einloggen (Konto kostenlos anlegen) -> "New repository" -> Name z.B. "unsere-zeit" -> Create.
2. "uploading an existing file" klicken und ALLEN Inhalt dieses Ordners hineinziehen
   (Der Build liegt im Hauptordner unter .github/workflows). Dann "Commit changes".
3. Oben auf "Actions" -> links "APK bauen" -> "Run workflow" (dauert ca. 3-5 Minuten).
4. Fertigen Lauf öffnen -> unten bei "Artifacts" -> "Unsere-Zeit-APK" herunterladen (ZIP).
5. ZIP entpacken, die .apk aufs Handy kopieren, antippen, "Unbekannte Quellen" erlauben, installieren.

WEG 2: Android Studio
Ordner öffnen -> warten bis Sync fertig -> Build > Build APK(s).

BENUTZUNG
- App öffnen: Zahnrad oben rechts -> Datum, Uhrzeit, Hintergrundbild, Weichzeichnen, Abdunkeln, Farbsättigung.
- Links/rechts wischen: Alles / nur Jahre / Monate / Wochen / Tage / Stunden / Minuten / Sekunden.
- Widget: Home-Screen lange drücken -> Widgets -> "Unsere Zeit".
  Jahre/Monate erscheinen nur, wenn es sie schon gibt. Die Sekunden laufen live im Widget mit
  (Zeile "Std : Min : Sek"); der Rest aktualisiert sich jede Minute.
