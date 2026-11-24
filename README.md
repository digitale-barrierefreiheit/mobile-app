# Digitale Barrierefreiheit – App

Native Smartphone-App des Vereins **Digitale Barrierefreiheit e.V.** –
Android (Kotlin + Jetpack Compose) und iOS (Swift + SwiftUI), mit
identischem Funktionsumfang (Parität) und plattformspezifischem Design
(Material Design 3 bzw. Apple HIG).

## Für wen

Vor allem Menschen mit Sehbeeinträchtigungen, Augenerkrankungen und
Problemen bei der Bedienung digitaler Geräte. Barrierefreiheit und
Benutzbarkeit stehen an erster Stelle – vor jeder anderen Eigenschaft.

## Das Wichtigste für Entwickler:innen und KI-Agenten

**Lese zuerst [`AGENTS.md`](AGENTS.md).** Das ist die verbindliche
Arbeitsanleitung: Ziele, Anforderungen (FR-01 … FR-07), Design-Tokens,
Architektur- und Code-Stilregeln, Testanforderungen und das
14-Rollen-Review-Protokoll.

## Repository-Struktur

```
Makefile   Build- und Test-Schnittstelle (`make help`)
android/   natives Android-Projekt (Gradle, Compose)
ios/       natives iOS-Projekt (Xcode, SwiftUI)
assets/    Logo (Quelle der Corporate Identity)
docs/      News-Nachweise, Review-Berichte
```

## Build & Test

Die Makefile im Repository-Wurzelverzeichnis ist der zentrale Einstieg –
`make help` listet alle Ziele mit Beschreibung:

```sh
make build         # beide Plattformen bauen
make test          # Test-Suiten beider Plattformen
make ci            # exakt die CI-Befehle (Tests + Coverage)
make ios-run       # App im iOS-Telefon-Simulator starten (manuelle Prüfung)
make ios-run-tablet# App im iOS-Tablet-Simulator starten (iPad, manuelle Prüfung)
make ios-reset     # App vom iOS-Simulator entfernen (Onboarding neu testen)
make android-run   # App im Android-Telefon-Emulator starten (manuelle Prüfung)
make android-run-tablet # App im Android-Tablet-Emulator starten (manuelle Prüfung)
make android-reset # App vom Android-Emulator entfernen (Onboarding neu testen)
make clean         # Build-Produkte entfernen
```

Ziele lassen sich nach Plattform trennen (`android-build`, `ios-test`, …).
Bis Xcode 26 öffnet `make ios-run` bzw. `ios-run-tablet` das Fenster des
Simulators; ab Xcode 27 liegt das Fenster in der App „Device Hub“
(das separate `Simulator.app` gibt es dort nicht mehr). Sind mehrere
Simulatoren gleichzeitig gestartet, zeigt das Fenster ggf. ein anderes
Gerät – dann das gewünschte Gerät in der Geräteauswahl links wählen.

Optionen: `IOS_SIMULATOR=<Name>` (Telefon), `IOS_TABLET_SIMULATOR=<Name>`
(Tablet, Standard: `iPad Pro 13-inch (M5)`), `IOS_DERIVED_DATA=<Pfad>`,
`ANDROID_AVD=<Name>`, `ANDROID_TABLET_AVD=<Name>`, `JAVA_HOME=<Pfad>`.
`make ci` führt dieselben
Befehle aus wie die CI in `.github/workflows/ci.yml`.

Für die Tablet-Ansicht auf Android `make android-run-tablet` verwenden –
dies wählt automatisch ein AVD mit Tablet-Geräteprofil (höchstes
API-Level), z. B. `Pixel_Tablet_API_35`. Ein bestimmtes AVD lässt sich mit
`ANDROID_TABLET_AVD=<Name>` festlegen. Auf Apple-Silicon-Maschinen braucht
das AVD ein arm64-v8a-Systembild (ältere x86-Tablet-AVDs wie
`Nexus_10_API_29` starten dort nicht).

Ohne `ANDROID_AVD` wählt `make android-run` automatisch das verfügbare
Telefon-AVD mit dem höchsten API-Level (mindestens 24, das minSdk der
App). Läuft kein Emulator, meldet `make android-reset` nur, dass nichts zu
resetten ist – ein neu gestarteter Emulator ist ohnehin ein sauberer
Zustand.

Stand: Release 1 implementiert (FR-01 … FR-07), Test-Suiten grün.
