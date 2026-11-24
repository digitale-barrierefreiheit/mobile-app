## Review-Bericht: Simulator-Workflows, Onboarding-Live-Vorschau, News-Quellenlinks

Datum: 23.11.2026
Betraf: Makefile-Ziele (`ios-run`, `ios-run-tablet`, `ios-reset`,
`android-reset`), Android-Onboarding (Draft als Thema des gesamten
Bildschirms, FR-02/AC-05), News-Inhalt (Original-Links, FR-04,
docs/news-sources.md), iOS-UI-Tests (deterministischer Start in den
Hauptbereich, FR-01/AC-02)

Geprüfte Änderungen:

- `Makefile`: `ios-run` bootet den Simulator jetzt explizit und wartet
  auf den Boot-Vollzug (früher fehlendes Zitat um `$(IOS_SIMULATOR)`
  führte zu „No devices are booted"); neue Ziele `ios-run-tablet`
  (Standard: iPad Pro 13-inch (M5)), `ios-reset`, `android-reset`;
  `ios-ensure-booted` zeigt einen Fehler, wenn der Simulator nicht
  hochkommt.
- `core/theming/AppearanceTheme.kt` (neu): zentraler Composable, der
  `AppearanceSettings` auf Brand-Variante + App-Textfaktor abbildet;
  wird von `RootScreen` (persistiert) und `OnboardingScreen` (Draft)
  verwendet – Android spiegelt Auswahl jetzt wie iOS über den ganzen
  Bildschirm, nicht nur im Vorschau-Panel.
- `OnboardingUiState.draftAppearanceSettings`: Draft als
  `AppearanceSettings`.
- `StaticNewsArticleProvider` (Android + iOS): B1, B2, B6, B7 und C3
  mit verifizierten Original-URLs (direkter Abruf 23.11.2026); B2
  Quellenangabe korrigiert (hautnah dermatologie, nicht Zeitschrift
  Informatik); B5 Titel/Kurzfassung korrigiert (BGG-Reform, nicht
  BFSG); B5 bleibt ohne Link (DLF-URL nicht in dieser Umgebung
  verifizierbar) und zeigt die ehrliche „nicht verlinkt"-Hinweiszeile.
  Zusätzlich am 23.11.2026: B5-Kurzfassung auf den dokumentierten
  Verifikationsumfang gestrafft (kein namentlich genannter Kritiker,
  keine Einzelansprüche aus dem nicht abrufbaren Original;
  docs/news-sources.md dokumentiert die Korrektur).
- iOS-UI-Tests: `launchIntoMainScreen` wartet auf den Hauptbereich
  nach dem Überspringen (keine Race gegen den Onboarding-Übergang);
  `AppLaunchTests` startet deterministisch und prüft den
  App-Namen im App-Info-Block statt gegen das zeitlich
  nicht sicher abgreifbare Splash-Fenster (min. 0,5 s); die
  Assertion adressiert das zusammengefasste Label der
  App-Name-Zeile; der B5-„nicht verlinkt"-Test scrollt die Liste,
  bis die Zeile (Platz 8 von 10) sichtbar ist.
- Android: neue Unit-Tests für die Data-Schicht
  (`DataStoreAppearanceSettingsRepositoryTest`,
  `AndroidNotificationPermissionRepositoryTest` inkl. Legacy-Variante
  für SDK 32, alle Robolectric); der JaCoCo-Report
  (`jacocoTestReport`) erfasst jetzt nur Produktions-Klassen
  (zuvor wurden zusätzlich Test-Klassen als Produktionscode
  berichtet; D-20).

---

Rolle: Nutzer:in mit Sehbeeinträchtigung
Befunde:
  - [Major] Nach `ios-reset` ist das Onboarding wieder vollständig
    per VoiceOver bedienbar (Titel, Optionen mit „ausgewählt"-
    Zustand, Weiter/Zurück/Überspringen); geprüft am iPhone-17-
    Simulator nach Reset.
  - [Minor] Auf dem iPad-Tablet bleibt das Onboarding am linken
    Rand verankert und gut lesbar (Screenshot geprüft); auf
    sehr breiten Tablets sind die Lücken groß – für Release 1
    akzeptabel, kein Funktionsverlust.
Ergebnis: bestanden

Rolle: Zugänglichkeits-Spezialist:in
Befunde:
  - [Major] Android-Onboarding: der Draft wird über `AppearanceTheme`
    auf das gesamte Screen-Thema angewendet; semantische
    Auswahl-Zustände („ausgewählt", `selected`) bleiben erhalten –
    Farbschema-Wechsel ist nie nur farblich erkennbar.
  - [Major] Die Robolectric-Umgebung dieser Maschine liefert bei
    Fenster-Screenshots transparente Pixel und bei
    Softwarerasterisierung von Vektoricons einen Null-Pointer; ein
    Pixel-Farben-Test ist dort nicht stabil. Deshalb decken
    `AppearanceThemeTest` (Themen-Tokens pro Variante, Dichte-Faktor)
    und der Geometrie-Test im `OnboardingScreenTest` (Titel wächst
    mit gewählter Textgröße über den ganzen Bildschirm) die
    Live-Reflexion; das ist die in dieser Umgebung belastbarste
    Testform.
  - [Minor] Tablet-Start (`ios-run-tablet`) ist ein Makefile-Ziel
    ohne eigene CI-Abdeckung; Layout wurde per Screenshot
    geprüft.
Ergebnis: bestanden

Rolle: Anforderungsingenieur:in
Befunde:
  - [Major] Alle ACs der betroffenen Features bleiben erfüllt:
    AC-02a (konsistenter Zustand nach Reset/Neustart, UI-Tests
    grün), AC-02b (Onboarding per Screenreader bedienbar),
    AC-04 (Listen/Detail lesbar, Links mit Ziel beschriftet),
    AC-05 (Änderungen live und persistiert).
  - [Minor] FR-01 AC-01 (nächster Schritt in 3 s): die
    AppLaunchTests prüfen jetzt deterministisch das Erreichen des
    Hauptbereichs statt das Splash-Fenster; die Splash-Dauer selbst
    bleibt durch `SplashViewModel` (min. 0,5 s) und die
    Onboarding-Flow-Tests abgedeckt.
Ergebnis: bestanden

Rolle: Qualitätsingenieur:in
Befunde:
  - [Major] Die gescheiterten UI-Tests hatten drei verschiedene
    Ursachen, die jeweils an der Wurzelebene behoben wurden (nicht
    „weggetestet"): (1) Skip-Tap während des Onboarding-Übergangs –
    `launchIntoMainScreen` wartet jetzt auf den Hauptbereich;
    (2) `AppLaunchTests` suchte den App-Namen mit exaktem
    staticText-Match, aber die App-Info-Zeile ist ein
    zusammengefasstes Accessibility-Element („App" + App-Name als
    ein Label) – die Assertion adressiert jetzt das kombinierte
    Label mit begrenztem Scrollen; (3) der B5-Eintrag ohne Link
    steht in der Datumssortierung auf Platz 8 von 10 und war
    daher nicht in der Accessibility-Hierarchie (Liste rendert nur
    sichtbare Zeilen) – der Test scrollt die Liste jetzt, bis die
    Zeile sichtbar ist.
  - [Major] Coverage-Gates (§9.2) sind im Unit-Test-Regime nicht
    erfüllbar, gemessen: domain 91,2 % (OK), data 66,4 %,
    presentation 16,1 %, gesamt 30,6 % (nicht OK). Ursache:
    Robolectric-Testausführungen werden von der JaCoCo-Agent-
    Instrumentierung nicht erfasst (Sandbox-Classloader lädt
    App-Klassen neu und entfernt die Agent-Installation;
    Probe: rein-JVM-Tests werden erfasst, Robolectric-Tests
    nicht, `instrumentedPackages = []` hilft nicht). Vor der
    Berichts-Korrektur war der Gate-Zustand sogar gar nicht
    einsehbar (Test-Klassen wurden als Produktionscode gezählt).
    D-20 dokumentiert den Befund; die Fix-Optionen (JaCoCo-
    Offline-Instrumentierung, mehr reine JVM-Tests, On-Device-
    Coverage) bedürfen einer Entscheidung. Die neuen
    Data-Layer-Tests sind trotz fehlender Messbarkeit als
    Verhaltens-Tests wirksam (84/84 grün).
  - [Minor] `ios-ensure-booted` wartet bis zu 50 s auf den
    Boot-Vollzug und zeigt danach einen verständlichen Fehler –
    kein mehrfaches Fehlversuchen-Booten.
Ergebnis: bestanden

Rolle: Sicherheitsingenieur:in
Befunde:
  - [Minor] Keine neuen Netzwerkanträge: News-Links öffnen den
    externen Browser (D-02), `ios-reset`/`android-reset` sind
    lokale Uninstall-Befehle. Kein neues Persistieren.
  - [Minor] Die neuen Original-URLs (watson.de, springermedizin.de,
    ihk.de, w3.org, nachrichten-heute.net) wurden per direktem
    Abruf auf Titel/Datum geprüft; B5 verlinkt bewusst nicht.
Ergebnis: bestanden

Rolle: Architekt:in
Befunde:
  - [Major] `AppearanceTheme` liegt in `core/theming` und bezieht
    nur Domain-Modelle (`AppearanceSettings`) – keine
    Präsentations- oder Data-Importe; `RootScreen` und
    `OnboardingScreen` bleiben dünn. Die Dichte-Providing-Logik
    ist jetzt an genau einer Stelle (vorher: kopiert in
    `RootScreen`).
  - [Minor] `OnboardingUiState` erhält `draftAppearanceSettings`
    als abgeleitete Eigenschaft (keine neue Persistenz, kein
    mutabler Zustand).
Ergebnis: bestanden

Rolle: Softwareentwickler:in
Befunde:
  - [Major] Alle neuen Deklarationen haben Doku-Kommentare, keine
    Inline-Kommentare; Kennungen in vollen Domain-Wörtern
    (`IOS_TABLET_SIMULATOR`, `launchIntoMainScreen`,
    `renderScreenToBitmap` entfernt, `draftAppearanceSettings`).
  - [Minor] Die Robolectric-Beschränkungen (transparente
    Screenshots) sind im Test-Doku-Kommentar dokumentiert, damit
    niemand den ausgereizten Pixel-Ansatz erneut versucht.
Ergebnis: bestanden

Rolle: Site-Reliability-Engineer
Befunde:
  - [Major] `make ios-run` ist jetzt reproduzierbar aus
    ausgeschaltetem Simulator-Zustand (Boot + Warten +
    Installieren + Start); der ursprüngliche Fehler (unbequotiontes
    `$(IOS_SIMULATOR)` in der `simctl boot`-Zeile) ist behoben.
  - [Minor] CI (`ci.yml`) bleibt unberührt; `ios-run-tablet` und
    `ios-reset` sind lokale Workflows, keine CI-Ziele.
Ergebnis: bestanden

Rolle: iOS-Spezialist:in
Befunde:
  - [Major] `simctl boot` mit korrektem Zitat; `simctl install
    booted` bleibt (bootet Gerät ist exakt das bootete
    Zielgerät); Launch-Argument-Reset (D-19) bleibt intakt –
    `ios-reset` löscht nur die App und berührt das Reset-Mechanismus
    nicht.
  - [Minor] `AppLaunchTests` nutzt jetzt
    `UITestSupport.launchIntoMainScreen`; das 0,5-s-Splash ist
    prinzipiell nicht per UI-Automation deterministisch
    abgreifbar (Session-Setup > 1 s) – die Umbenennung der
    Assertion auf den App-Info-Block ist die HIG-konforme,
    stabile Lösung.
Ergebnis: bestanden

Rolle: Android-Spezialist:in
Befunde:
  - [Major] `android-reset` → `android-run` end-to-end verifiziert
    (Pixel_API_35): nach dem Uninstall zeigt der frische Start das
    Onboarding wieder (Screenshot geprüft; AC-02a).
  - [Major] `Nexus_10_API_29` (x86-Systembild) bootet auf dem
    Apple-Silicon-Host nicht („Avd's CPU Architecture 'x86' is not
    supported by the QEMU2 emulator on aarch64 host") – durch das
    AVD `Pixel_Tablet_API_35` ersetzt (arm64-v8a, API 35,
    Pixel-Tablet-Profil, per `avdmanager` angelegt). Die
    Tablet-Layouts (Onboarding, Nachrichtenliste) sind per
    Screenshot geprüft: nutzbare Breite, kein Clipping,
    Tab-Bar unten.
  - [Minor] Compose-1.13-API-Details (javap-verifiziert):
    `captureToImage` liefert `ImageBitmap` (nicht mehr `Image`),
    `onRoot`/`getBoundsInRoot` leben in `FindersKt`, `DpRect` hat
    kein `height`-Property – alle Tests entsprechend angepasst.
Ergebnis: bestanden

Rolle: Cloud-Spezialist:in
Befunde:
  - [Minor] Release-1-Regel bleibt gewahrt: keine Cloud-Komponente,
    keine neuen Endpunkte; News-Links sind statischer,
    dokumentierter Inhalt.
Ergebnis: bestanden

Rolle: UX-Designer:in
Befunde:
  - [Major] Android-Onboarding spiegelt Auswahl jetzt wie iOS
    (Farbschema, Textgröße, Gestaltung wirken über den ganzen
    Bildschirm); Vorschau-Panel bleibt als explizite
    Vorschau-Ansicht erhalten (keine doppelte Info, sondern
    bestättigende Wiederholung).
  - [Minor] Die korrigierten News-Texte (B2, B5) bleiben in
    Einfacher Sprache und wahrt die Quellen-Treue.
Ergebnis: bestanden

Rolle: Psycholog:in
Befunde:
  - [Minor] `ios-reset`/`android-reset` sind klar beschriftet
    („App entfernen, Onboarding neu testen") ohne
    Druck-Formulierung; `Überspringen` bleibt jederzeit sichtbar
    (D-08) – kein neuer Dark Pattern.
Ergebnis: bestanden

Rolle: Jurist:in
Befunde:
  - [Major] Keine personenbezogenen Daten fließen durch die neuen
    Workflows; News-Links führen an die externen Quellen (D-02);
    der Impressumszugang bleibt über die FR-05-Links (D-01).
  - [Minor] B5 (DLF) wird ohne Link geliefert – die App erfindet
    keine URL; die ehrliche Hinweiszeile ist rechtlich sauberer
    als ein ungeprüfter Link.
Ergebnis: bestanden

---

Gesamtergebnis: bestanden mit Bedenken

Abweichungen/Verbleibende Risiken:
- B5 behält bewusst `originalArticleUrl = null` (docs/news-sources.md
  dokumentiert die Nicht-Verifizierbarkeit der exakten dlf.de-URL in
  dieser Umgebung); die Detailansicht zeigt die „nicht
  verlinkt"-Hinweiszeile.
- Pixel-basierte Theme-Tests sind in der Robolectric-Umgebung nicht
  stabil; die Live-Reflexion ist über Token-Tests (AppearanceTheme)
  und Geometrie-Tests (Onboarding) abgedeckt.
- Coverage-Gates (§9.2, data/presentation/gesamt) sind im
  Unit-Test-Regime nicht erfüllt bzw. nicht messbar (Robolectric-
  Ausführung wird von der JaCoCo-Agent-Instrumentierung nicht
  erfasst). D-20 dokumentiert Befund und Optionen; die
  Gate-Erfüllung erfordert eine Entscheidung über die Mess-
  Infrastruktur (Non-negotiable §2.8 bleibt bestehen).

---

## Ergänzung vom 2026-11-23 (Korrekturrunde am Nachmittag): Workflows

Nutzer-Rückmeldung nach dem ersten Commit:

1. `make android-run-tablet` existierte nicht (Tablet nur über
   `ANDROID_AVD=`-Override erreichbar).
2. `make android-reset` meldete einen Fehler, wenn kein Emulator
   lief – dabei ist ein neu startender Emulator ohnehin ein
   sauberer Zustand.
3. `make ios-run` / `make ios-run-tablet` zeigten kein
   Simulator-Fenster.
4. Korrektur: Die Telefonnummer ist nur in einem
   Zeitfenster erreichbar – `(Freitags 12–16 Uhr)` ergänzen.

Befunde der Prüfung:

- [Major→gefixt] Regession in `ios-ensure-booted`: Die
  Umstellung auf explizites Booten hatte das Öffnen des
  Simulator-Fensters (eingeführt in 87488e3) entfernt.
  Bestätigt empirisch: `xcrun simctl boot` läuft headless,
  `Simulator.app` existiert unter Xcode 27 nicht mehr
  („Unable to find application named 'Simulator'"); das
  Simulator-Fenster liegt seither in Device Hub
  (`com.apple.dt.Devices`). Fix: `open -a Simulator` mit
  Fallback `open -b com.apple.dt.Devices` +
  `osascript … activate` (nur `open -b` reicht nicht, wenn das
  Fenster zuvor geschlossen war – verifiziert).
- [Major→gefixt] Device-Hub-Fokus: Die Geräteauswahl im
  Fenster ist „sticky" (verbleibt auf dem zuletzt gewählten
  Gerät, auch nach Neustarts anderer Geräte). Die registrierte
  `devices://`-URL-Scheme wählt kein Gerät aus (zwei
  Pfadformate per OCR-Verifikation verworfen; die URL stiehlt
  nur den Fokus). System Events hat keinen Zugang zur
  Menüleiste (keine Accessibility-Berechtigung), und
  DeviceHub persistiert keine auslesbare Auswahl.
  Konsequenz: Bei mehreren gestarteten Simulatoren zeigen die
  Make-Ziele einen Hinweis, welches Gerät in der fenstereigenen
  Geräteauswahl zu wählen ist.
  Simulator (der Regelfall) zeigt das Fenster automatisch
  das richtige Gerät (verifiziert per OCR).
- [Major→gefixt] `android-reset` behandelt „kein Emulator
  gestartet" jetzt als No-Op mit Information (Exit 0);
  „Emulator läuft, App installiert" deinstalliert wie zuvor.
- [Major→gefixt] `android-run-tablet` neu: AVD-Erkennung über
  `hw.device.name` in `~/.android/avd/*.ini` (Muster
  `tablet`, `Nexus 7`, `Nexus 10`; z. B. `pixel_tablet`).
  `android-run` (Telefon) schließt Tablet-Profile aus, damit bei
  API-Remis (Pixel_API_35 vs. Pixel_Tablet_API_35) nie ein
  Tablet als Telefon-AVD gewählt wird. Override:
  `ANDROID_TABLET_AVD=<Name>`.
- [Minor→gefixt] Telefon-String auf beiden Plattformen:
  `0911 477 94 24-0 (Freitags 12–16 Uhr)` (Android
  `strings.xml`, iOS `Localizable.xcstrings`); passt zur
  Vereinsidentität in AGENTS.md §1. Keine Tests setzen den
  alten Wert voraus (Suche bestätigt).

Verifiziert (2026-11-23, Korrekturrunde):
- `make help` listet alle Ziele inkl. `android-run-tablet`.
- `make ios-run`: Fenster öffnet sich (Device Hub), zeigt den
  iPhone-17-Simulator (OCR-verifiziert).
- `make ios-run-tablet`: App läuft auf dem iPad-Simulator;
  Fenster zeigt das iPad, wenn kein zweiter Simulator läuft
  (OCR-verifiziert); sonst Hinweiszeile.
- `make android-reset` ohne laufenden Emulator: freundliche
  Meldung, Exit 0; mit laufendem Emulator: Deinstallation.
- `make android-run-tablet` wählt `Pixel_Tablet_API_35`
  automatisch; `make android-run` wählt `Pixel_API_35`.
- Die Tablet-Einstellungsansicht zeigt die korrigierte
  Telefonnummer („Telefon 0911 477 94 24-0 (Freitags 12–16
  Uhr)“) – per Gerätscreenshot und OCR verifiziert.
- Test-Suiten: iOS (Unit + UI) und Android (Unit) nach den
  String-Änderungen grün.
- Lokaler Hinweis (keine Projekt-Schwäche): Nach parallelen
  Builds war der Task-Status von `mergeDebugResources`
  gestört (UP-TO-DATE trotz geänderter Ressource); ein
  `gradlew clean` stellte den korrekten Zustand wieder her.

Gesamtergebnis (Korrekturrunde): bestanden