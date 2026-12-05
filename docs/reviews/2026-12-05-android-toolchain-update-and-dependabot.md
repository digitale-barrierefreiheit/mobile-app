# Review — Android toolchain to newest stable + Dependabot (D-39, D-40)

Branch `chore/android-latest-toolchain-and-dependabot`, based on `origin/main` (bb3e547).

## Scope

- `android/build.gradle.kts`: `org.jetbrains.kotlin.plugin.compose` 2.4.21 → 2.5.0.
- `android/app/build.gradle.kts`: Compose BOM 2026.11.01 → 2026.12.00; `kotlin-test-junit5` 2.4.21 → 2.5.0.
- `android/gradle/wrapper/gradle-wrapper.properties`: Gradle 9.9.2 → 9.9.3.
- `.github/dependabot.yml`: new — weekly Gradle (`/android`) + GitHub Actions (`/`) update pull requests.
- AGENTS.md: decisions D-39, D-40.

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
Ergebnis: bestanden

Rolle: iOS-Spezialist:in
Befunde:
  - [—] Keine iOS-Datei in diesem Pull Request; iOS-Werkzeuge bleiben, wie
    sie sind (ein späterer Pull Request behandelt Xcode 27, D folgt).
Ergebnis: nicht zutreffend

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
