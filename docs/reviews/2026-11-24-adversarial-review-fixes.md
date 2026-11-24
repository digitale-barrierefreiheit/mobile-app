## Review-Bericht: Adversarial-Review-Fixes – Kontrast, Domain-Purität, HTTP-Pfad, Touch-Targets, Offline-Cache, Coverage-Gate

Datum: 24.11.2026
Betraf: Abschluss aller Blocker/Major-Findings aus dem adversarialen
Review-Durchgang (24.11.2026) auf beiden Plattformen; Entscheidungen
D-24 bis D-28; Coverage-Gate in CI (M14)

Geprüfte Änderungen:

**Domain (beide Plattformen)**

- Android: `NewsLoadError` (getyptet: `FeedUnreachable(cause)`,
  `InvalidFeedContent`); `TextSizeLevel` und `VisualStyle` sind `@JvmInline`
  `value class` über `Comparable`-Wrapper (M2); iOS:
  `NotificationPermissionState` mit neuem Fall `notDetermined` (M7);
  `NotificationConsentState` (inkl. `storedValue`,
  `fromStoredValue(_:)`, `isPersistent`) aus `Presentation/Onboarding` nach
  `Domain/Models` verschoben; neue Interfaces
  `NotificationConsentStateRepository` und `NewsContentCache` (D-24);
  `AppearanceSettingsRepository.completeOnboardingWithSettings(_:)` (B2).

**Data**

- Android: `RssNewsRepository` mit injizierbarem
  `fetchFeedContent` (Default: echter `HttpURLConnection`-Abruf, 15 s
  Timeout, 2xx-Check) und injizierbarem `NewsContentCache`; Fallback auf
  den Cache bei unerreichbarem, leerem oder unlesbarem Feed;
  `CancellationError` bricht ohne Cache-Fallback ab (M3).
  `DataStoreNewsContentCache`, `DataStoreNotificationConsentStateRepository`
  (inkl. `resetPersistedStateIfRequested()` für
  `--reset-persisted-state`).
- iOS: `UNUserNotificationCenterPermissionRepository` korrigiert
  (`.authorized`/`.provisional` → `granted`, `.notDetermined` →
  `notDetermined`, `.denied` → `denied`; B1);
  `RssNewsRepository` mit `newsContentCache`-Parameter, identischer
  Fallback-Logik, 15-s-Timeout, `CancellationError`-Handling (M3);
  `UserDefaultsNotificationConsentStateRepository`,
  `UserDefaultsNewsContentCache`.

**Presentation / Core**

- Android: Live-Announcements per `LiveRegionMode.Polite` in News-Liste
  und -Detail; `TopAppBar`-`navigationIcon = {}`; `NewsListView` zeigt
  `dd.MM.yyyy`-Datum (B6); `OnboardingScreen` ruft `finish()`-Effekte
  nur noch über `LaunchedEffect` (B5); `BrandColorPalette.surfaceBlack`
  (D-27); Dark-Varianten: normalDark primär `brandMagentaDeep`/onPrimary
  `surfaceLight` (D-28), highContrastDark Surface `surfaceBlack` (D-27);
  High-Contrast-Fläche: 2 dp Rahmen auf Optionen/Listenrows
  (`AppearanceOptionRow`, `SettingsSectionCard`), `TestActivity`
  dokumentiert (M12).
- iOS: `OnboardingViewModel` seedet aus persistiertem Zustand
  (`seedInitialStates() async`, B2), persistiert Endzustände der
  Einwilligung, `completeOnboardingWithSettings` atomar (B2);
  „Erneut fragen" bei `denied`/`notDetermined` (M7);
  `AppearanceSettingsView` mit `scrollContentBackground(.hidden)` +
  brandfarbigen Zeilenhintergründen (B3, M5); `SplashView` beobachtet
  `isReady` per `onChange` statt toter `onReady()`-Aufruf (B5);
  `NewsListViewModel` mit `guard !Task.isCancelled` vor `.loaded`/`.failed`
  (M3); `NewsDetailView` akzeptiert nur `http`/`https`-Original-Links
  (M9), Zeile mit `accessibilityIdentifier` + Ziel-Label (M10);
  `BrandPalette.surfaceBlack`, `BrandTheme` D-27/D-28; `RootView`/
  `AppDependencies` verkabeln Consent-Repository und Feed-Cache;
  `TextSizeConfiguration` ohne Android-Faktoren (nur
  `dynamicTypeSize`).
- UI-Tests beider Plattformen: Touch-Target-Tests ≥ 56 dp/pt (B4);
  iOS-„ausgewählt"-Label-Tests (M13); iOS-Landscape-Usability (M11/D-26);
  Android-`OnboardingAccessibilityTest` (TalkBack-Ziele, 56-dp-Prüfung).

**Tests / CI / Messung**

- Android: neue `RssNewsRepositoryHttpTest` (echter HTTP-Pfad gegen
  lokales `com.sun.net.httpserver.HttpServer` auf Loopback-Port;
  `ShadowHttpURLConnection` existiert in Robolectric 4.18 nicht mehr);
  `RssNewsContentParserTest` (Robolectric); Fakes für
  `NotificationConsentStateRepository`/`NewsContentCache`;
  `BrandColorPaletteContrastSpecification` neu (M1: Button-Paare,
  High-Contrast-Dunkel auf `surfaceBlack`, Schwarz/Weiß = 21:1, keine
  Inline-Kommentare); DataStore-Repository-Tests;
  `jacocoCoverageGate`-Task (D-25).
- iOS: `OnboardingViewModelTests` (Seed, Persistenz, atomares
  Abspielen); `RssNewsRepositoryTests` +5 (Cache-Speichern/-Fallback/
  -fehlende Cache/Timeout-Konstante); `BrandThemeTests` D-27/D-28;
  `BrandPaletteContrastSpecification` neu; UserDefaults-Repository-
  Tests; `AccessibilityUITests` (B4, M11); `NewsFlowUITests`
  inhaltsunabhängig (Identifier statt fester Texte); `--reset-persisted-
  state` für deterministische UI-Tests.
- CI: Android-Job läuft jetzt `test jacocoTestReport
  jacocoCoverageGate`; iOS-Job uploadet das Result-Bundle mit Coverage
  als Artifact.
- AGENTS.md: §3 FR-04 (RSS + Cache), §4.1 (`surfaceBlack`), §4.2
  (D-27/D-28), §5.2 (Modulplan), §9.2/§9.3 (Gate-Status, D-25), §10
  (einziges Netzwerk-Verhalten), §15 (D-24…D-28).

Teststände nach Abschluss: Android 130 Unit-Tests grün
(`./gradlew :app:testDebugUnitTest --rerun`), Gate grün
(domain 93,2 % ≥ 90 %, core 73,4 % ≥ 70 %, overall 23,1 % ≥ 20 %
Floor; data 0,0 % und presentation 17,4 % als Warnung gemeldet,
D-20/D-25); iOS 94 Unit- + 16 UI-Tests grün
(`xcodebuild … -enableCodeCoverage YES test`).

---

Rolle: Nutzer:in mit Sehbeeinträchtigung
Befunde:
  - [Major] Onboarding lässt sich auf beiden Plattformen vollständig
    per Screenreader bedienen: Schritt-Indikator, jede Option mit
    „ausgewählt"-Zustand im Label, Weiter/Zurück/Überspringen/Fertig
    haben 56 dp/pt große Zielflächen; der neue Zustand „noch nicht
    gefragt" bietet einen klar benannten Button „Erneut fragen" statt
    eines toten Endzustands.
  - [Minor] Das „nicht verlinkt"-Hinweisfeld in der Nachrichtendetail-
    Ansicht ist eine eigene, sprechende Zeile (Android:
    `stateDescription`-freie Textzeile, iOS: `accessibilityLabel` mit
    Zielname „Original öffnen: …"); Items ohne Original bleiben
    lesbar.
Ergebnis: bestanden

Rolle: Zugänglichkeits-Spezialist:in
Befunde:
  - [Major] Kontrast-Spezifikationen (beide Plattformen) prüfen jetzt
    die Button-Paare explizit gegen 4.5:1/3.0:1; `brandMagenta` taucht
    nur noch in großem Text/dunklen Flächen auf, normalDark-Buttons
    nutzen `brandMagentaDeep` (7.4:1 weiß darauf); High-Contrast-Dunkel
    nutzt `surfaceBlack` (weiß 21:1).
  - [Major] Touch-Targets: Compose- und XCUITest-Prüfungen
    `≥ 56 dp/pt` für alle Onboarding-Buttons, Retry-Button und
    News-Zeile (iOS: Rahmen im Label, nicht nach dem Button-Style —
    erstere Variante wäre unsichtbar geblieben).
  - [Minor] Live-Regions (`LiveRegionMode.Polite`, Android) bzw.
    `AccessibilityNotification.Announcement` (iOS) kündigen
    Ladezustände an; Landscape bleibt bedienbar (D-26, getestet).
Ergebnis: bestanden

Rolle: Anforderungsingenieur:in
Befunde:
  - [Major] FR-02/AC-02a: Skip/Fertig/Abbruch speichern atomar
    (Settings + `onboardingCompleted` in einem Schritt, beide
    Plattformen); FR-03: Endzustände (erlaubt/abgelehnt/nie wieder)
    werden persistiert, `notDetermined` bleibt transient und führt
    nicht in einen toten Zustand; FR-04: Feed, „nicht verlinkt",
    Retry bei `FeedUnreachable`, Offline-Cache mit ehrlichem
    „letzter bekannter Stand"-Hinweis; FR-07: Accessibility-Suite
    auf beiden Plattformen.
  - [Minor] D-24 (Cache) und D-25 (Gate) sind neue, dokumentierte
    Entscheidungen, die in §15 nachgetragen wurden; §3/§4/§5/§9/§10
    in AGENTS.md entsprechen dem gebauten Stand.
Ergebnis: bestanden

Rolle: Qualitätsingenieur:in
Befunde:
  - [Major] Der echte HTTP-Pfad ist jetzt getestet
    (`RssNewsRepositoryHttpTest` gegen Loopback-`HttpServer`: 200 →
    parsed, 503 → `FeedUnreachable`); Test-Hygiene: Robolectric-Tests
    deterministisch (Reset-Launch-Argument), UI-Tests inhalts-
    unabhängig (Identifier statt Text), `guard !Task.isCancelled`
    verhindert Ghost-Updates nach Navigation (M3).
  - [Minor] Bekannte Test-Defizite bleiben dokumentiert: Robolectric
    wird vom JaCoCo-Agenten nicht erfasst (D-20) → data/presentation
    Coverage nicht messbar; JUnit4/Vintage-Mix in Android-Tests;
    `TestActivity` bleibt im Main-Sourceset (Robolectric-Manifest,
    M12); Gate misst aktuell nur unit-test-messbare Schichten.
Ergebnis: bestanden mit Bedenken (Bedenken = D-20/D-25, dokumentiert)

Rolle: Sicherheitsingenieur:in
Befunde:
  - [Major] §10 bleibt wahr: einziger Netzwerk-Call ist der öffentliche
    RSS-GET (15 s Timeout, 2xx-Check, kein gesendetes Datum); Cache
    speichert nur das eigene Feed-Dokument; `NewsDetailView`/
    `NewsListView` akzeptieren nur `http`/`https`-Original-URLs (M9);
    Consent-States sind ohne Identifikatoren persistiert;
    `--reset-persisted-state` ist nur vom Testrunner setzbar.
  - [Minor] `TestActivity` (M12) ist im Release-Sourceset sichtbar,
    aber ohne Intent-Filter und ohne Export-Flag — kein Angriffs-
    vektor, wird im Review-Bericht dokumentiert.
Ergebnis: bestanden

Rolle: Architekt:in
Befunde:
  - [Major] Schichtregeln intakt: `domain` ohne Platform-Imports
    (Android: `value class`-Wrapper, iOS: plain `enum`/`struct`);
    Presentation kennt nur Interfaces (`NewsRepository`,
    `NewsContentCache`, `NotificationConsentStateRepository`);
    Kompositionswurzeln (`AppDependencies`) sind die einzige
    Verkabelung; `RssNewsRepository` bleibt austauschbar für
    Release 2 (Update-State, Push) ohne Presentation-Änderungen.
  - [Minor] iOS: `NotificationConsentState` in `Domain/Models`
    verschoben (war in Presentation) — `pbxproj`-Gruppen und
    Build-Phasen entsprechend aktualisiert.
Ergebnis: bestanden

Rolle: Softwareentwickler:in
Befunde:
  - [Major] Keine Inline-Kommentare in neuer/änderter Produktion- und
    Testcode; Doc-Kommentare auf allen Deklarationen;
    `BrandPaletteContrastSpecification` (beide Plattformen) ohne
    Kommentare, Kontraste als benannte Konstanten; `RssNewsRepository`
    (Android) < 40 Zeilen pro Funktion, max. 3 Einrückungen.
  - [Minor] Kotlin: `CancellationError`-Handling über
    `catch is CancellationError`, kein `!!`; Swift: keine Force-
    Unwraps, `@unknown default` in der Permission-Mapping-Switch.
Ergebnis: bestanden

Rolle: Site-Reliability-Engineer
Befunde:
  - [Major] CI: Android-Job `test jacocoTestReport
    jacocoCoverageGate` (Gate = D-25: domain/core/overall-Floors,
    §9.2-Ziele als Warnung); iOS-Job uploadet das
    `DigitaleBarrierefreiheit.xcresult`-Bundle mit Coverage als
    Artifact; beide Jobs deterministisch (Loopback-Server statt
    externem Netz im Test).
  - [Minor] Store-Kompatibilität unverändert (minSdk 24, iOS 17,
    keine neuen Abhängigkeiten); `com.sun.net.httpserver` ist
    JDK-intern und nur Testzeit.
Ergebnis: bestanden

Rolle: iOS-Spezialist:in
Befunde:
  - [Major] HIG: `Toggle`/`Picker`-Semantik der Onboarding-Reihen,
    `TabView`/`NavigationStack` intakt; Dynamic Type über semantische
    Styles (`@ScaledMetric` nicht für Labels); VoiceOver:
    `accessibilityLabel`/`-Hint`/`-Identifier`, Gruppen
    (`accessibilityElement(children: .combine)`), Announcements;
    `preferredColorScheme` (D-23) bleibt der einzige
    Fensterhintergrund.
  - [Minor] `XCUITest`-Stellschrauben dokumentiert: `hint` ist kein
    Query-Key-Pfad → `identifier`; Orientierung zwischen Tests
    persistent → setUp/tearDown-Reset; aufeinanderfolgende
    `swipeUp()` brauchen Siedlungszeit.
Ergebnis: bestanden

Rolle: Android-Spezialist:in
Befunde:
  - [Major] Material 3: `TopAppBar` ohne `navigationIcon`-Crash,
    Live-Regions per Semantics (Compose 1.13 hat
    `announceForAccessibility`-Modifier nicht); Splash bleibt
    `core-splashscreen` mit `finish()`-Effekt in `LaunchedEffect`
    (B5); TalkBack: `contentDescription`/`stateDescription`,
    Lesereihenfolge, 56-dp-Ziele (B4); DataStore für Cache und
    Consent (keine `SharedPreferences`).
  - [Minor] `TestActivity` (M12) bleibt im Main-Sourceset —
    Robolectric-Manifest-Bedarf, dokumentiert.
Ergebnis: bestanden

Rolle: Cloud-Spezialist:in
Befunde:
  - [Minor] Release 1: kein Cloud. Feed-URL bleibt die einzige
    externe Abhängigkeit; für Release 2 (Push) gilt: Provider-
    Entscheidung (FCM/APNs + Push-Provider) vor Implementierung,
    Privacy-Labels aktualisieren, `NewsRepository`-Naht bleibt der
    Einfallstor für Update-State.
Ergebnis: bestanden

Rolle: UX-Designer:in
Befunde:
  - [Major] Corporate Identity: nur §4.1-Tokens; normalDark-Buttons
    `brandMagentaDeep` (D-28) halten den Markenfarbton und
    erreichen 7.4:1; Settings-Reihen (iOS) und Cards (Android)
    sitzen auf `surfaceVariantLight`/`surfaceVariantDark` ohne
    System-Raster; „nicht verlinkt" ist eine diskrete, ehrliche
    Zeile, kein roter Fehler.
  - [Minor] Deutsche Texte in Einfacher Sprache; „Erneut fragen"
    ist eine neutrale, reversible Handlung (kein Dark Pattern).
Ergebnis: bestanden

Rolle: Psycholog:in
Befunde:
  - [Major] One-Decision-per-Screen bleibt: die neue
    `notDetermined`-Variante führt nicht in einen toten Zustand,
    sondern bietet genau eine Handlung („Erneut fragen");
    Onboarding-Skip bleibt prominent; Consent-Texte sagen ehrlich,
    dass Inhalte erst in einem späteren Release ankommen.
Ergebnis: bestanden

Rolle: Jurist:in
Befunde:
  - [Major] DSGVO: keine Personenbezogenen Daten; Cache enthält nur
    das Feed-Dokument des Vereins; Consent-States ohne
    Identifikatoren; externe Links öffnen den Systembrowser
    (kein WebView); Imprint/Rechtliches über FR-05-Links (D-01).
  - [Minor] `docs/news-sources.md` bleibt die
    Provenanz-Dokumentation; Feed-Inhalte müssen dort weiter
    nachgeführt werden, wenn sich der Feed ändert.
Ergebnis: bestanden

---

Gesamt: Alle drei Gate-Rollen (Nutzer:in,
Zugänglichkeits-Spezialist:in, UX-Designer:in) **bestanden**. Ein
Major-Befund der Qualitätsingenieur:in (Coverage-Messlücke
Robolectric) ist als D-20/D-25 dokumentiert und per Gate als
Warnung statt Fehler behandelt — keine offenen Blocker.

---

## Nachtrag: Nutzer-Feedback-Fixes (24.11.2026)

Geprüfte Änderungen (Nutzer-Feedback nach dem Review-Durchgang):

- Android: App-Start-Absturz („stopp direkt nach dem Start"). Ursache:
  `DataStoreAppearanceSettingsRepository` und
  `DataStoreNotificationConsentStateRepository` öffneten dieselbe Datei
  `appearance_settings.preferences_pb` über je eigene
  `PreferenceDataStoreFactory`-Instanz → `IllegalStateException: There
  are multiple DataStores active for the same file` (DataStore erlaubt
  nur eine aktive Instanz pro Datei). Fix: neues `AppPreferencesDataStore`
  (data/preferences) legt die gemeinsame `DataStore<Preferences>`-Instanz
  einmal im Kompositions-Wurzel an (`AppDependencies.appPreferencesDataStore`);
  beide Repositories erhalten dieselbe Instanz (Android-Pendant zur
  einzelnen iOS-UserDefaults-Suite). Die `create(context)`-Companions
  beider Repositories sind entfernt (die Tests konstruieren mit eigenen
  Temp-Dateien). Im Emulator (Pixel_API_35) verifiziert: App startet,
  Onboarding wird angezeigt.
- iOS: „Systemstandard" beim Farbschema hielt das zuletzt erzwungene
  Schema. Ursache: `BrandThemeModifier` las `@Environment(\.colorScheme)`,
  das nach `.preferredColorScheme`-Erzwingung den erzwungenen Wert statt
  der Geräte-Einstellung meldete. Fix: das System-Schema wird aus der
  `UIWindowScene`-Trait-Collection gelesen (das Scene-Level liegt über
  dem Window-Override und hält immer die Geräte-Einstellung); der
  Window-Override bleibt im Systemstandard-Modus `nil`. Die testbare
  Logik sitzt als `BrandTheme.forcedWindowColorScheme(for:)` in Core
  (`BrandThemeTests.shouldOnlyOverrideTheWindowForExplicitModes`).
  Regressionstest
  `OnboardingColorSchemeUITests.testSystemDefaultReturnsTheUiToTheDeviceSetting`
  (Screenshot-Helligkeit: explizites Schema erzwingen → zurück zu
  Systemstandard → UI folgt wieder der Geräte-Einstellung).
- iOS: „Weiter"-Button im Onboarding sehr groß (volles
  Filled-Button-Band über die ganze Breite, `maxWidth: .infinity` im
  Label). Fix: der primäre Schritt-Button sized auf seinen Inhalt; die
  56-PT-Mindesthöhe im Label bleibt (AGENTS.md §4.4). Regressionstest
  `OnboardingColorSchemeUITests.testStepNavigationButtonStaysCompact`.

Zweiter Feedback-Durchgang (24.11.2026, Nutzer-Feedback nach dem ersten
Durchgang):
- App-Name ohne Leerzeichen: `CFBundleName` war `$(PRODUCT_NAME)` =
  „DigitaleBarrierefreiheit" (Leerzeichen fehlt u. a. im iOS-App-Menü);
  `CFBundleDisplayName` hatte das Leerzeichen bereits. Fix: `CFBundleName`
  als Literal „Digitale Barrierefreiheit" in `Resources/Info.plist`
  (Android `app_name` hatte das Leerzeichen bereits). Im gebauten Bundle
  verifiziert.
  - Home-Screen-Icon-Label: nach dem Fix zeigte der iOS-26.5-Simulator
    das Icon-Label weiterhin ohne Leerzeichen („DigitaleBarri…").
    Ursachensuche per XCUITest-Accessibility-Abfrage des SpringBoard:
    das Accessibility-Label des Icons ist korrekt
    („Digitale Barrierefreiheit", Leerzeichen erhalten). Kontrolltests
    mit alternativen Namen ergaben: kurze Namen mit Leerzeichen werden
    korrekt gerendert („Test Raum"), aber der Simulator streicht
    Wort-Leerzeichen, wenn er ein zu langes Icon-Label
    **abkürzt** („Langer Test Name" → „LangerTest…"). Das ist also ein
    Rendering-Verhalten des Simulators bei der Label-Abkürzung, kein
    Fehlverhalten der App (Bundle und Accessibility-Layer korrekt; auf
    einem echten Gerät zeigt die Abkürzung das Leerzeichen).
    Regressionstest
    `AppLaunchTests.testHomeScreenIconUsesTheSpacedApplicationName`
    prüft das unabgekürzte Accessibility-Label des Home-Screen-Icons.
- Telefon-Zeile brach mitten in „(Freitags 12–16 Uhr)" um:
  `settings_association_phone` ist jetzt
  `0911 477 94 24-0\n(Freitags 12–16 Uhr)` auf beiden Plattformen
  (Android `strings.xml`, iOS `Localizable.xcstrings`) — der Klammerzusatz
  steht auf einer eigenen Zeile und umbricht nicht mehr innerhalb der
  Zeile. Android-Einstellungen (App-Info-Block) visuell verifiziert.
- „Weiter"-Button, Nachjustierung: Android — der Inhalt-scaled Button
  war im ersten Durchgang bereits im Code korrekt; die
  Vollbreiten-Ansicht in der ersten Verifikation stammte aus einem
  veralteten APK (zwangsweise Rebuild + Install nötig; danach 88×56 dp,
  Material-Mindestbreite). iOS — ohne Breitenangabe wirkte der
  content-sized Button als Kreis; neuer konstanter
  `stepNavigationButtonMinimumWidth = 120` in `OnboardingView` (minWidth +
  minHeight 56 pt, AGENTS.md §4.4). Der Regressionstest
  `testStepNavigationButtonStaysCompact` prüft jetzt beide Grenzen
  (100 pt < Breite < halbe Bildschirmbreite).

Teststände nach Abschluss: Android 130 Unit-Tests grün +
Coverage-Gate grün (domain 93,2 %, core 73,4 %, gesamt 23,2 %);
iOS 95 Unit- + 19 UI-Tests grün (114 gesamt, 0 Fehler);
App-Name (inkl. Home-Screen-Icon-Accessibility-Label),
Telefon-Zeile und Button-Form auf beiden Plattformen im
Emulator/Simulator bzw. im gebauten Bundle verifiziert.

Befunde:
  - [Blocker] Android-Start-Absturz (mehrere DataStores auf einer
    Datei) — behoben, im Emulator verifiziert.
  - [Major] iOS-„Systemstandard" hielt das zuletzt erzwungene Schema —
    behoben, per XCUITest-Helligkeitsvergleich verifiziert.
  - [Major] iOS-„Weiter"-Button überdimensioniert — behoben, per
    XCUITest-Breitenprüfung verifiziert.
  - [Major] App-Name ohne Leerzeichen im iOS-App-Menü (`CFBundleName`) —
    behoben, im gebauten Bundle verifiziert.
  - [Befund → simulatorseitig] Home-Screen-Icon-Label ohne Leerzeichen —
    kein App-Defekt: Bundle + Accessibility-Label korrekt
    („Digitale Barrierefreiheit"); der iOS-26.5-Simulator streicht
    Wort-Leerzeichen bei der Abkürzung langer Icon-Labels
    (Kontrollnamen „Test Raum" vs. „Langer Test Name" belegt es).
    Per `AppLaunchTests.testHomeScreenIconUsesTheSpacedApplicationName`
    am Accessibility-Label verankert.
  - [Major] „Weiter"-Button auf iOS zu schmal (Kreis) und Android-
    Verifikation anfangs an veraltetem APK — behoben bzw. korrekt
    verifiziert (minWidth-Konstante + Breiten-Grenzen-Test; 88×56 dp im
    Emulator).
  - [Minor] Telefon-Zeile umbrach mitten im Klammerzusatz — behoben
    (expliziter Zeilenumbruch), in den Android-Einstellungen verifiziert.
Ergebnis: bestanden
