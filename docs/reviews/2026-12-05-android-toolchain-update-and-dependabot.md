# Review — Newest stable SDKs (Android toolchain + iOS Xcode 27 runner) + Dependabot (D-39…D-41)

Branch `chore/android-latest-toolchain-and-dependabot`, based on `origin/main` (bb3e547).

## Scope

- `android/build.gradle.kts`: `org.jetbrains.kotlin.plugin.compose` 2.4.21 → 2.5.0.
- `android/app/build.gradle.kts`: Compose BOM 2026.11.01 → 2026.12.00; `kotlin-test-junit5` 2.4.21 → 2.5.0.
- `android/gradle/wrapper/gradle-wrapper.properties`: Gradle 9.9.2 → 9.9.3.
- `.github/workflows/{ci,dev-snapshot,release-distribution}.yml`: the `ios` jobs run on
  `xcode-27` instead of `macos-latest`, so the app is built with Xcode 27 / the iOS 27 SDK
  (clears Apple's ITMS-90725 warning; the `macos-26` image tops out at Xcode 26.6).
- `.github/dependabot.yml`: new — weekly Gradle (`/android`) + GitHub Actions (`/`) update pull requests.
- AGENTS.md: decisions D-39 (Android toolchain), D-40 (Dependabot), D-41 (iOS xcode-27 runner).

No source code, strings, resources, or store credentials are changed. No network
behavior or data flow changes (§10 unaffected — no third-party SDK, no new
endpoint; Dependabot runs on GitHub's infrastructure and only opens pull
requests).

## Verification (local, JBR 25 / OpenJDK 25.0.4)

`./gradlew lintDebug test jacocoTestReport jacocoCoverageGate`:

- **BUILD SUCCESSFUL** (Gradle 9.9.3, Kotlin 2.5.0, Compose BOM 2026.12.00).
- 130 tests, 0 failures, 0 errors, 0 skipped (29 test classes).
- Lint: 0 errors, 0 warnings (20 informational notes only).
- Coverage gate: domain 93.2 % (≥ 90 %), core 73.4 % (≥ 70 %), overall 23.1 %
  (≥ 20 % regression floor) — passed.
- Compiler output: only deprecation *warnings* (v1 `createAndroidComposeRule`,
  `AccessibilityEvent.obtain`, Robolectric `Application.application`, one
  `ExperimentalCoroutinesApi` opt-in note). No new errors.

Latest-stable sources checked 05.12.2026: Compose BOM `2026.12.00`
(Google Maven `<release>`), Kotlin `2.5.0` (Maven Central
`kotlin-gradle-plugin <release>`), Gradle `9.9.3`
(`services.gradle.org/versions/current`), AGP `9.5.2` newest stable
(`9.6.0-alpha08` is alpha only — not adopted per §"newest stable").

### iOS / Xcode 27

- Local toolchain: Xcode 27.2 (Build 27B52), `xcrun --sdk iphoneos
  --show-sdk-version` → 27.2, `iPhone 17` simulator available.
- Runner inventory (actions/runner-images `macos-26`): newest pre-installed
  Xcode is 26.6 (default); Xcode 27 is **not** on the standard image. The
  dedicated `xcode-27` image (GA since 2026-10-15, macOS 27 base) carries
  Xcode 27 + the iOS 27 SDK/simulator.
- Therefore the iOS jobs move to `runs-on: xcode-27` (D-41). The workflow
  YAML parses cleanly; the exact Xcode/SDK version in use is shown in the CI
  log of the first `xcode-27` run.

## Multi-perspective review

Rolle: Nutzer:in mit Sehbeeinträchtigung
Befunde:
  - [—] Keine Änderung an UI, Inhalt, Navigation oder Bedienung; keine neue
    Oberfläche. Kein Risiko für Bildschirmleser-Nutzung.
Ergebnis: bestanden

Rolle: Zugänglichkeits-Spezialist:in
Befunde:
  - [—] Keine Layout-, Kontrast- oder Fokusänderung; Compose-BOM-Bump ändert
    keine Token, Typografie oder Semantik der App. Der bestehende
    Accessibility-Testbestand (FontScale, Onboarding, AccessibilityUI) bleibt
    grün.
Ergebnis: bestanden

Rolle: Anforderungsingenieur:in
Befunde:
  - [Minor] Keine neue Funktionalität; die Änderung trägt keine FR. Sie
    erfüllt die Betriebsanforderung „neueste stabile SDK/Frameworks/Bibliotheken
    nutzen" (menschliche Entscheidung 05.12.2026) und wird durch D-39/D-40
    nachvollziehbar.
Ergebnis: bestanden

Rolle: Qualitätsingenieur:in
Befunde:
  - [Minor] Der v1-Compose-Testregel-Deprecation (BOM 2026.12.00) folgt in
    Compose 2.x das v2-API (`…junit4.v2.createAndroidComposeRule`) mit
    `StandardTestDispatcher`. Tests, die auf sofortige Ausführung angewiesen
    sind, bräuchten dann explizite Synchronisation. Aktuell grün; Migration als
    Folgeauftrag einplanen, nicht hier erzwingen.
Ergebnis: bestanden mit Bedenken

Rolle: Sicherheitsingenieur:in
Befunde:
  - [Minor] Dependabot öffnet automatisch PRs. Jede Version wird aber erst
    durch die volle CI-Pipeline (Build, Tests, Analyse, Coverage-Gate) und
    menschliche Freigabe (§12) eingeführt — keine ungeprüfte Abhängigkeit
    landet in `main`. Keine neuen Secrets, Endpunkte oder SDKs; §10 bleibt
    wahr.
Ergebnis: bestanden

Rolle: Architekt:in
Befunde:
  - [—] Keine Änderung an Schichtung, Seams oder Composition Root; nur
    Versionskoordinaten von Compiler-Plugin, BOM und Wrapper.
Ergebnis: bestanden

Rolle: Softwareentwickler:in
Befunde:
  - [—] Keine neuen Identifikatoren oder Kommentare; nur Versionsangaben.
    Namens- und Dokumentationskonventionen tangiert nicht.
Ergebnis: bestanden

Rolle: Site-Reliability-Engineer
Befunde:
  - [Minor] Gradle 9.9.3 ist ein Patch-Bump ohne Breaking Changes; die
    Wrapper-Eigenschaft zeigt auf den stabilen `bin`-Distribution. CI nutzt
    den selben `./gradlew`-Aufruf wie bisher. AGP/Kotlin/Compose-Bumps wurden
    lokal mit dem exakten CI-Befehl verifiziert.
  - [Minor] Die iOS-Jobs laufen jetzt auf dem `xcode-27`-Runner (GA seit
    2026-10-15, macOS-27-Basis, Xcode 27 als Default). Das ist der einzige
    GitHub-hosted-Weg zu Xcode 27 (`macos-latest` bleibt auf Xcode 26.x); die
    Job-Größe bleibt standard (kein xlarge). Der Simulator-Destination
    `iPhone 17` ist im iOS-27-Runner-Image vorhanden; der
    „downloadPlatform"-Schritt bleibt idempotent. Wird im CI-Log sichtbar,
    welche Xcode-Version gebaut hat.
Ergebnis: bestanden

Rolle: iOS-Spezialist:in
Befunde:
  - [Minor] Der Build erfolgt jetzt mit Xcode 27 / iOS 27 SDK (via
    `xcode-27`-Runner), was der lokalen Entwicklungsumgebung (Xcode 27.2)
    entspricht und die ITMS-90725-Warnung behebt. Deployment Target bleibt
    iOS 17.0 (bewusst niedrig gehalten, §4.3/D-04); ein höheres SDK ändert
    nichts am Deployment Target. Swift 6.4 / Xcode 27 wurden lokal mit
    Xcode 27.2 geprüft; der CI-Lauf auf dem `xcode-27`-Runner bestätigt es.
Ergebnis: bestanden

Rolle: Android-Spezialist:in
Befunde:
  - [Minor] `compileSdk`/`targetSdk` bleiben 37, weil 37 das neueste stabile
    Plattform-SDK ist; ein Bump auf ein alpha-SDK wäre gegen „neueste stabile
    SDK". AGP 9.5.2 bleibt, weil 9.6.0 alpha ist. Beide bewusst nicht erhöht.
Ergebnis: bestanden

Rolle: Cloud-Spezialist:in
Befunde:
  - [—] Keine Cloud-Änderung; Release 1 nutzt keine Cloud-Dienste. Die WIF-
    und Play/ASC-Uploads sind durch diese PRs nicht betroffen.
Ergebnis: bestanden

Rolle: UX-Designer:in
Befunde:
  - [—] Keine UI-/Textänderung.
Ergebnis: nicht zutreffend

Rolle: Psycholog:in
Befunde:
  - [—] Keine Änderung an Inhalt, Einwilligung oder Interaktion.
Ergebnis: nicht zutreffend

Rolle: Jurist:in
Befunde:
  - [—] Keine Daten, keine neue Netzwerkkommunikation, keine Impressums- oder
    Datenschutzrelevanz; Dependabot ist ein CI-Tool, kein Produktmerkmal.
Ergebnis: bestanden

## Ergebnis

bestanden (mit dem dokumentierten Folgeauftrag: Compose-Testregeln von v1 auf
das v2-API migrieren, sobald Compose 2.x es erfordert).

## Nachtrag (07.12.2026) — iOS-27-UI-Test-Fehler und Fix

Die ersten `xcode-27`-CI-Läufe (D-41) schlugen an zwei `NewsFlowUITests`-
Tests fehl (`testOpeningANewsItemShowsTheDetail`,
`testLinkedOriginalIsLabeledWithItsDestination`), während derselbe App-Code
am selben Tag auf iOS 26.5 grün war. Lokale Reproduktion auf dem iOS-27.2-
Simulator (07.12.2026) mit einem temporären Accessibility-Dump ergab: Das
iOS-27-SDK nummeriert das `XCUIElementType`-Enum neu und führt den neuen
Typ `XCUIElementTypeLink` ein — ein SwiftUI-`Link` wird auf iOS 27 als
Link-Element statt als Button in den Accessibility-Baum gelegt. Der Link
war im Dump unter seinem vollen Label („Original öffnen: …") sichtbar,
aber nicht über `application.buttons` auffindbar.

Fix (Commit `ded4c9d`): `NewsFlowUITests` sucht den Original-Link jetzt
über sein Label (`descendants(matching: .any)` + `label BEGINSWITH`),
typunabhängig; dokumentiert als D-43. Verifiziert lokal auf iOS 27.2
(3/3 grün) und iOS 26.5 (3/3 grün). Die App selbst ist nicht betroffen;
ihre Accessibility verbessert sich auf iOS 27 sogar (Link-Semantik für
VoiceOver).

Rolle: iOS-Spezialist:in (Nachtrag)
Befunde:
  - [Minor, behoben] `XCUIElementTypeLink` ist eine Accessibility-
    Verbesserung der Plattform (VoiceOver meldet den Elementtyp „Link"
    statt „Button"). Der UI-Test wurde an das geänderte Element-Mapping
    angepasst; die App-Labels bleiben unverändert.
Ergebnis: bestanden

Rolle: Qualitätsingenieur:in (Nachtrag)
Befunde:
  - [Major, behoben] Der Fehler war auf dem `xcode-27`-Runner
    deterministisch (beide iOS-Läufe fehlidentisch, App-Code grün auf
    iOS 26.5). Reproduziert, Ursache nachgewiesen (Accessibility-Dump),
    Fix auf beiden Runzeiten verifiziert; `NewsFlowUITests` ist
    wiederhergestellt.
Ergebnis: bestanden

Rolle: Zugänglichkeits-Spezialist:in (Nachtrag)
Befunde:
  - [—] Keine App-Änderung; das geänderte Element-Mapping betrifft nur
    den UI-Test. Die Label des Original-Links (Ziel-Host, „Original
    öffnen: …") und die „nicht verlinkt"-Notiz bleiben unverändert.
Ergebnis: bestanden
