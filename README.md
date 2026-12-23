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
Arbeitsanleitung: Ziele, Anforderungen (FR-01 … FR-07), Gestaltung,
Architektur- und Code-Stilregeln, Testanforderungen und das
14-Rollen-Review-Protokoll.

## Repository-Struktur

```
Makefile   Build- und Test-Schnittstelle (`make help`)
android/   natives Android-Projekt (Gradle, Compose)
ios/       natives iOS-Projekt (Xcode, SwiftUI)
assets/    Logo
docs/      News-Nachweise, Review-Berichte
```

## Was du brauchst

- **Android:** JDK ab Version 17, zum Beispiel das aus Android Studio, und
  das Android-SDK. Die App läuft ab Android 8.
- **iOS:** einen Mac mit Xcode ab Version 26. Die App läuft ab iOS 18.
- **Git und Internet:** Farben, Schrift und Bausteine kommen aus dem
  [Design-System](https://github.com/digitale-barrierefreiheit/design-system)
  des Vereins, über die Bibliotheken
  [`incl-android`](https://github.com/digitale-barrierefreiheit/incl-android)
  und [`incl-ios`](https://github.com/digitale-barrierefreiheit/incl-ios).

Beide Apps nehmen immer den neuesten Stand dieser Bibliotheken. Die Ziele
der Makefile holen ihn vor jedem Build. Ohne Verbindung bleibt der Stand,
der schon da ist.

- Öffnest du `android/` in Android Studio, dann rufe vorher einmal
  `make android-library` auf. Ohne die Bibliothek baut das Projekt nicht.
- `make ios-open` holt den neuesten Stand und öffnet das Projekt in Xcode.

## Build & Test

Die Makefile im Repository-Wurzelverzeichnis ist der zentrale Einstieg –
`make help` listet alle Ziele mit Beschreibung:

```sh
make build         # beide Plattformen bauen
make test          # Test-Suiten beider Plattformen
make ci            # exakt die CI-Befehle (Tests + Coverage)
make android-library # neueste InCL-Bibliothek für Android holen und bauen
make ios-library   # nächster iOS-Build nimmt die neueste InCL-Bibliothek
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
(Tablet), `IOS_DERIVED_DATA=<Pfad>`,
`ANDROID_AVD=<Name>`, `ANDROID_TABLET_AVD=<Name>`, `JAVA_HOME=<Pfad>`.
`make ci` führt dieselben
Befehle aus wie die CI in `.github/workflows/ci.yml`. Auf GitHub laufen
die Tests der iOS-App zusätzlich mit iOS 18, der ältesten Version, die sie
unterstützt.

Ohne `IOS_SIMULATOR` wählen die iOS-Ziele automatisch die neueste
installierte iOS-Generation (zum Beispiel 27) und darin das `iPhone 17`,
sonst das erste iPhone der Liste. Ein iPhone Duo nehmen sie nur, wenn es
kein anderes gibt: Seinen Bildschirm können VoiceOver und andere
Bedienungshilfen im Simulator noch nicht lesen. Für `make ios-run-tablet`
gilt dasselbe mit dem `iPad Pro 13-inch (M5)`. Die installierten
Simulatoren zeigt `xcrun simctl list devices available`. Ist kein passender
dabei oder lehnt Xcode ihn nach einem Update ab, hilft
`xcodebuild -downloadPlatform iOS`: Der Befehl installiert die iOS-Version,
die zum eigenen Xcode gehört.

Für die Tablet-Ansicht auf Android `make android-run-tablet` verwenden –
dies wählt automatisch ein AVD mit Tablet-Geräteprofil (höchstes
API-Level), z. B. `Pixel_Tablet_API_35`. Ein bestimmtes AVD lässt sich mit
`ANDROID_TABLET_AVD=<Name>` festlegen. Auf Apple-Silicon-Maschinen braucht
das AVD ein arm64-v8a-Systembild (ältere x86-Tablet-AVDs wie
`Nexus_10_API_29` starten dort nicht).

Ohne `ANDROID_AVD` wählt `make android-run` automatisch das verfügbare
Telefon-AVD mit dem höchsten API-Level (mindestens 26, das minSdk der
App). Läuft kein Emulator, meldet `make android-reset` nur, dass nichts zu
resetten ist – ein neu gestarteter Emulator ist ohnehin ein sauberer
Zustand.

### Die App auf dem eigenen iPhone

Für ein echtes iPhone muss Xcode die App signieren. Das geht nur mit dem
Entwicklungsteam des Vereins, weil die Kennung der App für dieses Team
registriert ist. Lege dafür die Datei
`ios/Configuration/SigningOverride.xcconfig` an, die git ignoriert:

```
DEVELOPMENT_TEAM = <Team-ID aus dem Apple-Developer-Konto>
```

Stelle das Team nicht im Projekt selbst ein, sonst landet es im nächsten
Commit.

## Branching-Modell & CI/CD

Neue Features werden in Feature-Branches entwickelt und erst über Pull
Requests in die beiden besonderen Branches übernommen:

| Branch | Pipeline | Was passiert |
|---|---|---|
| Feature-Branch / PR | `ci.yml` | Build, Tests, Code-Analyse (Android Lint, SwiftLint), Coverage-Gate |
| `dev` | `dev-snapshot.yml` | Checks + Android-Entwicklungs-APK (Artifact) + iOS-TestFlight-Build |
| `main` | `release-distribution.yml` | Checks + signiertes Release-AAB (Google Play) + App-Store-Build |

`main` ist der Release-Branch: keine direkten Pushes, Änderungen nur über
Pull Requests mit mindestens einer genehmigenden Review und grünen CI-Checks.
`dev` ist ebenfalls geschützt (nur über Pull Requests). Die iOS-Builds für
TestFlight bzw. App Store werden mit dem zugehörigen Apple-Zertifikat
signiert; die Store-Zugangsdaten (Apple-Zertifikate, App-Store-Connect-API-Key,
Play-Kredenziale) leben ausschließlich als Umgebungs-Secrets der GitHub-
Environments `dev` bzw. `main` und werden von den Workflows nur dort gelesen.
Details in `AGENTS.md` (§12, Entscheidungen D-29 … D-31).

Stand: Release 1 implementiert (FR-01 … FR-07), Test-Suiten grün.
