# Review — Pull-to-refresh on the news list (D-42)

Branch `feat/news-pull-to-refresh`, based on `origin/main` (bb3e547).

## Scope

- `android/.../presentation/news/NewsListViewModel.kt`: `NewsListUiState`
  gains `isContentRefreshing` and `hasRefreshFailed`; new
  `refreshNewsArticles()` re-loads through the `NewsRepository` seam while
  the loaded articles stay visible; refreshes are ignored while a load or
  refresh is in flight or when no content is loaded.
- `android/.../presentation/news/NewsListView.kt`: the loaded branch renders
  a Material 3 `PullToRefreshBox` whose indicator follows
  `isContentRefreshing` (spinner visible until the refresh finishes); the
  pull gesture is disabled while a refresh runs; a refresh failure is
  announced to TalkBack (`announceToScreenReader`, same notification-state
  pattern as the existing load failure).
- `android/.../res/values/strings.xml`: `news_list_refresh_failed`
  („Die Nachrichten konnten nicht aktualisiert werden.“).
- `ios/.../Presentation/News/NewsListViewModel.swift`: `isRefreshing` and
  `hasRefreshFailed` plus `refreshNewsArticles()` with the same semantics.
- `ios/.../Presentation/News/NewsListView.swift`: native `.refreshable` on
  the news `List` (system progress indicator while in flight); a refresh
  failure is announced via `AccessibilityNotification.Announcement`.
- `ios/.../Resources/Localizable.xcstrings`: `news_list_refresh_failed`.
- Tests: Android `NewsListViewModelTest` (+6 refresh specs incl. in-flight
  via a `CompletableDeferred`-gated repository) and `NewsListScreenTest`
  (+1 real pull-gesture test via `performTouchInput`/`swipeDown`);
  iOS `NewsListViewModelTests` (+6 refresh specs, two test-local repository
  doubles, `loadDelay` on `FakeNewsRepository`).

Behavioral contract (both platforms): a refresh re-fetches through
`NewsRepository.loadNewsArticles()` — the same call as the initial load, so
the D-24 cache fallback applies unchanged; the loaded list is never removed
by a refresh; a failed refresh keeps the content and announces the failure;
a successful refresh replaces the content. No new network endpoint, no new
data stored, no new dependency.

## Verification

Android — `./gradlew lintDebug test jacocoTestReport jacocoCoverageGate`
(JBR 25, Gradle 9.9.2, BOM 2026.11.01 / material3 1.5.0 — the BOM of the
base branch; PR #23 moves it to 2026.12.00, which resolves the same
material3 1.5.0):

- **BUILD SUCCESSFUL**; 137 tests, 0 failures.
- Lint: 0 errors, 0 warnings.
- Coverage gate: domain 93.2 % (≥ 90 %), core 73.4 % (≥ 70 %), overall
  23.9 % (≥ 20 % regression floor) — passed.
- The pull-gesture screen test was re-run repeatedly (4 consecutive runs)
  without flakiness.

iOS — `xcodebuild … -destination 'platform=iOS Simulator,name=iPhone 17'
-enableCodeCoverage YES test` (Xcode 27.2, SDK 27.2, iOS 26.5 runtime):

- **TEST SUCCEEDED**: 101 unit tests (incl. 10 `NewsListViewModelTests`) +
  19 UI tests, 0 failures.

## Multi-perspective review

Rolle: Nutzer:in mit Sehbeeinträchtigung
Befunde:
  - [—] Der bekannte „nach unten ziehen“-Weg funktioniert jetzt auf beiden
    Plattformen; der Fortschrittsanzeiger bleibt sichtbar, bis die
    Aktualisierung fertig ist. Geladene Nachrichten verschwinden nie.
  - [Minor] Bei einer fehlgeschlagenen Aktualisierung hört man per
    Bildschirmleser „Die Nachrichten konnten nicht aktualisiert
    werden.“ — das Ergebnis ist auch ohne Blick auf das Display
    erkennbar. Erfolg schweigt (Standardverhalten beider Plattformen);
    die neue Liste steht dann zum Vorlesen bereit.
Ergebnis: bestanden

Rolle: Zugänglichkeits-Spezialist:in
Befunde:
  - [—] M3 `PullToRefreshBox` bringt den eigenen Indikatoren-Semantik-Baum
    mit; das native iOS-`.refreshable` wird von VoiceOver als
    Fortschritt angekündigt. Die Zustandsänderung (Fehler) wird zusätzlich
    über den etablierten Notification-State-Announcement-Weg (Android) bzw.
    `AccessibilityNotification.Announcement` (iOS) gemeldet — FR-07
    („Changes are announced“) erfüllt.
  - [Minor] Der Announce-Text ist eine neue UI-String, korrekt in die
    Translation-Ressourcen verlagert (keine Inline-Texte); Kontrast und
    Typografie ändern sich nicht.
Ergebnis: bestanden

Rolle: Anforderungsingenieur:in
Befunde:
  - [Minor] Erweiterung von FR-04 (Nachrichtenliste), getragen von D-42
    (menschliche Entscheidung 05.12.2026). Kein Verhalten außerhalb des
    FR-04-Umfangs: Ladezustand, Fehlerzustand, Retry und Detailnavigation
    bleiben unverändert. Alle neuen Zustände (In-Flight, Erfolg, Fehler,
    Ignorierung) haben je einen Test.
Ergebnis: bestanden

Rolle: Qualitätsingenieur:in
Befunde:
  - [Minor] Edge Cases getestet: Refresh während Initial-Ladung, zweiter
    Refresh während eines laufenden, Refresh ohne Inhalt, Fehler bei
    vorhandenem Inhalt, In-Flight-Zustand (Android über
    `CompletableDeferred`-Gate, iOS über `loadDelay`). Der Robolectric-
    Gesten-Test lief in 4 aufeinanderfolgenden Läufen stabil; bei
    Auffliegen von Flakiness wäre er eine Blockade, kein Kandidat für
    `repeat()` (§9.2).
  - [Minor] iOS-Tests: `loadCount`-Assertions erst nach Zustandsstabilität
    (MainActor-Semantik: eingequeute Tasks laufen erst beim nächsten
    await) — deterministisch, keine Race-Window-Assertions.
Ergebnis: bestanden

Rolle: Sicherheitsingenieur:in
Befunde:
  - [—] Keine neue Netzwerkkommunikation: der Refresh ruft dieselbe
    `NewsRepository`-Seam auf wie das Initial-Load (ein öffentlicher GET
    des Vereins-Feeds, D-21) mit derselben D-24-Cache-Fallback-Logik.
    Keine neuen Daten, keine neuen Berechtigungen, keine neuen
    Dependencies; §10 bleibt wahr.
Ergebnis: bestanden

Rolle: Architekt:in
Befunde:
  - [—] Schichtung unberührt: `presentation` nutzt weiterhin nur die
    `domain`-Seam; `data`/`domain`/`core` sind nicht angefasst. Der
    View-Model-State bleibt ein unveränderlicher Werttyp, Datenfluss
    einrichtig (Geste → Intent `refreshNewsArticles()` → neuer State).
    Release 2 (Push/Update-State) ändert nichts an dieser Naht.
Ergebnis: bestanden

Rolle: Softwareentwickler:in
Befunde:
  - [—] Doku-Kommentare auf allen neuen Deklarationen, keine Inline-
    Kommentare, volle Domänenwörter (`isContentRefreshing`,
    `refreshNewsArticles`, `hasRefreshFailed`), Einrückungstiefe ≤ 3,
    Funktionslängen im Rahmen. Die Announcement-Logik ist aus
    `NewsListView` in die private Helper-Funktion `announceToScreenReader`
    ausgegliedert (Doppelte LaunchedEffect-Blöcke entkoppelt).
Ergebnis: bestanden

Rolle: Site-Reliability-Engineer
Befunde:
  - [—] Keine Build- oder Pipeline-Änderung; `PullToRefreshBox` kommt aus
    dem bereits gebündelten material3 (kein neues Artefakt). Release-Builds
    nutzen denselben Code wie Debug; keine Debug-Flag-Abhängigkeit.
Ergebnis: bestanden

Rolle: iOS-Spezialist:in
Befunde:
  - [—] `.refreshable` ist das HIG-idiomatische Pull-to-Refresh für
    `List`; der System-Indikator läuft, solange die Action in Flight ist —
    exakt das gewünschte Verhalten ohne eigene Animation. Die
    Announcement-API (`AccessibilityNotification.Announcement`) ist die
    dafür vorgesehene, und die xcstrings-Ergänzung folgt dem
    Bestandsformat (manual/translated). Dynamic Type und Safe Areas sind
    nicht betroffen.
Ergebnis: bestanden

Rolle: Android-Spezialist:in
Befunde:
  - [—] `PullToRefreshBox` ist das Material-3-Komponenten-Standard für
    Pull-to-Refresh (material3 1.5.0); der Indikator wird über den
    View-Model-State gesteuert, nicht über die Geste, daher bleibt er bis
    zum Abschluss sichtbar. TalkBack-Announcement über denselben
    Notification-State-Event-Weg wie der existierende Fehlerfall;
    `minSdk`-Decke (24) tangiert nicht, adaptive Icons unberührt.
Ergebnis: bestanden

Rolle: Cloud-Spezialist:in
Befunde:
  - [—] Keine Cloud-Änderung; Release 1 nutzt keine Cloud-Dienste. Der
    Refresh nutzt die bestehende Feed-Seam; Release-2-Push bleibt davon
    unabhängig.
Ergebnis: bestanden

Rolle: UX-Designer:in
Befunde:
  - [—] Plattform-natives Verhalten auf beiden Seiten (Material-3-Box
    bzw. List-`.refreshable`), kein Eigenbau. Der neue deutsche
    Fehler-Text folgt dem einfachen-Sprache-Stil und der bestehenden
    Wortwahl („Die Nachrichten konnten nicht …“).
Ergebnis: bestanden

Rolle: Psycholog:in
Befunde:
  - [—] Keine Dark Patterns: Der Refresh ist optional, entfernt nie
    Inhalte, erzeugt keinen Druck und verspricht nichts, was das Feed
    nicht liefert. Das ehrliche Fehler-Feedback nennt das Ergebnis ohne
    Schuldzuweisung.
Ergebnis: bestanden

Rolle: Jurist:in
Befunde:
  - [—] Keine neue Datenverarbeitung, keine neue Einwilligung, keine
    Impressums-Relevanz; der Refresh lädt nur den bestehenden öffentlichen
    Vereins-Feed (D-21). GDPR-Lage unverändert („no data collected“ bleibt
    wahr).
Ergebnis: bestanden

## Ergebnis

bestanden — alle 14 Rollen ohne Blocker; die dokumentierten Minor-Befunde
(Gesten-Test-Stabilität beobachten, MainActor-Assertions) sind durch die
durchgeführten Verifikation abgedeckt.
