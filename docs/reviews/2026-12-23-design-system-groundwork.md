# Review — Groundwork for the design system in both apps (D-56 to D-62)

Branch `feat/design-system-groundwork`, based on `fix/accessibility-barriers`
(e7d7c06). It is the first part of the move that the association decided on
23.12.2026 (D-45): both apps take their colors, their typeface, their text
sizes and, on Android, the ring for the keyboard from the association's own
libraries. The layout of the screens stays as it is. The screens follow one
by one in later branches.

**Not ready to merge yet.** All tests pass on GitHub, but nobody has tried out
either app with a screen reader on a real device. Nobody has looked at the iOS
app in this state yet, and it has not run on iOS 18, the oldest version that it
supports. The branch below this one has to be merged first. See „Ergebnis“ at
the end.

## Scope

| What | Android | iOS |
|---|---|---|
| The libraries, always in their newest state (D-56) | `android/scripts/update-library.sh` fetches `incl-android` and `design-system` and builds the library | Xcode loads `incl-ios`, `ios/scripts/update-library.sh` sets the newest commit |
| Minimum version (D-57) | Android 8 instead of Android 7 | iOS 18 instead of iOS 17; Xcode 26 or newer to build it |
| Colors, light and dark, with and without more contrast (D-58) | `AppearanceTheme` | `AppearanceThemeModifier`, `ScreenSurface` |
| The typeface Inter and the text sizes (D-59) | the text styles of the library, `GermanTypography` | the text styles of the library, `Text+Heading` |
| Long words get a hyphen instead of being torn apart (D-59) | in every text, only words that are longer than their line | still missing; the library can do it for headings by now |
| „du“ instead of „Sie“ (D-60) | `strings.xml` | `Localizable.xcstrings` |
| Real numbers for the test coverage, and Compose's new test rule (D-61) | `android/app/build.gradle.kts`, `RootScreenTest` | did not exist |
| Signing settings in a file (D-62) | did not exist | `ios/Configuration/Signing.xcconfig`, both workflows |

What people notice:

- Blue instead of magenta, and the typeface Inter with larger running text.
- The app says „du“.
- „Hoher Kontrast“ is described differently: „Mit kräftigeren Farben und
  Linien“ instead of „Flach, ohne Schatten, Verläufe und Effekte“. Its dark
  background is a very dark gray instead of pure black.
- Who has set more contrast on the device gets the stronger colors in
  „Normal“ as well.
- Android 7 and iOS 17 get no further updates of the app.

No new permission, no new network call of the app, no new stored value. The
only new dependencies are the association's own libraries.

## Verification

Android — `./gradlew lintDebug test jacocoTestReport jacocoCoverageGate`, run
on this computer in a fresh copy of the repository, after
`android/scripts/update-library.sh` had fetched and built the library
(`incl-android` 6af6b7ea8f89, `design-system` 038d557e4efb):

- **BUILD SUCCESSFUL**; 240 tests, 0 failures, none skipped.
- Lint: 0 errors, 7 warnings (13 before). All of them are older than this
  branch: newer versions of Gradle and of two dependencies, a text with a
  number, the permission for notifications, no app icon in a single color.
- Coverage gate, for the first time with real numbers in every layer: domain
  100.0 % and data 92.5 % (≥ 90 %), presentation 96.3 % and core 98.8 %
  (≥ 70 %), overall 96.1 % (≥ 80 %) — passed.
- The contrast of every pair of colors on the screens, in light and dark mode,
  with and without more contrast: words at least 7:1, symbols, lines and
  buttons at least 3:1 (`ScreenContrastTest`).
- Screenshots of the simulated device (Robolectric) at 100 %, 200 % and 290 %,
  also sideways, were looked at.
- 15 planted bugs in the look and the text sizes of the app: the tests noticed
  all of them.
- The release bundle was built as well.
- The library was built with Java 21, 25 and 27. The script that fetches it
  ran in 14 situations with dash, bash, BusyBox and the bash 3.2 of macOS, for
  example without a connection and with a library that does not build.

Android — the development app on two virtual devices, by finger and with keys:
Android 17 and Android 8, the oldest version that the app still supports. The
language of both is English.

On Android 17:

- First start: „Dunkel“, „Extra groß“, back in the onboarding, the refused
  permission for notifications with its message.
- News from the real feed: opening, going back to the same place, refreshing
  with and without a connection, starting without a connection.
- Settings: mail without a mail app, phone, website, contrast of the device
  switched on and off while the app is open.
- „Extra groß“ while the device is set to 200 % (together 290 %): news, article
  and settings fit into the width, the article also sideways, and nothing is
  cut off. The title „Nachrichten“ grows from 42.5 dp to 61.5 dp, by 1.447
  instead of 1.45.
- With keys only: every element of the first step, the news, an article and
  the settings can be reached, and the page keys lead to the end of an
  article. The ring is visible in all 22 pictures that were taken.
- The buttons of the system: 5.7:1 in light mode and 16.9:1 in dark mode, also
  with more contrast.

On Android 8, on a small screen (360 × 640 dp):

- First start with „Dunkel“ and „Extra groß“, all four steps, the news from
  the real feed, an article and back, the settings with „Hoher Kontrast“: the
  same look as on Android 17, with Inter, dark bars and visible buttons of the
  system.
- „Extra groß“ while the device is set to 200 % (together 290 %): every text
  fits into the width, and nothing is cut off.
- Long words first broke without a hyphen („Barrierefreihe“ and „it“). The
  emulator of Android 8 has no rules for dividing words; in the
  [sources of Android 8](https://android.googlesource.com/platform/build/+/refs/tags/android-8.0.0_r1/target/product/generic_no_telephony.mk),
  they belong to the build for phones. After the German rules had been added
  to the device, the app divided the word correctly („Barrierefrei-heit“).

The app did not crash on either device. The check with 290 % on Android 17 used
the final code. The other checks on the devices ran before the last change to
the text sizes, which only concerns texts above 200 %.

Both apps — the CI on GitHub, run 51428898130 of 23.12.2026 for the commit
5d8dc85. Both jobs passed:

- Android: the same command as above, with the same versions of the library
  and of the design system.
- iOS: compiled with Xcode 27.1 and `incl-ios` 35ce036, without a compiler
  warning in the app.
- 120 unit tests in 27 suites (118 in 22 before) and 29 UI tests (28 before)
  on the simulator of the iPhone 17 with iOS 27, 0 failures, none skipped.
- Three of the UI tests are the accessibility audit that comes with Xcode
  (`AccessibilityAuditUITests`). It finds no barrier in the new look of the
  onboarding, the news list, an article and the settings either.
- The new UI test chooses „Hoher Kontrast“ and looks at pictures of the row
  before and after that: the strong border appears at once
  (`testHighContrastShowsBordersAroundTheRows`).

The first run of this branch (51408530346, 69c4317) could not build the iOS
app: a function for headings (`Text+Heading`) did not say that it belongs to
the main thread. The stand-ins on Linux had hidden that; they now report the
same error. In the second run (51416693023, 4796a40), all 28 UI tests and 119
of the 120 unit tests passed. The last one read the contrast of a screen before
the screen had taken it over from its window. It now waits for that, and fails
if it never happens (`AppLook`).

iOS — before that, without a Mac, with Swift 6.4.3 on Linux. SwiftUI, UIKit
and XCTest do not exist there, so hand-written stand-ins took their place. The
colors, surfaces and text styles are the real ones of the library (`incl-ios`
ccb31f8); its typeface and its settings for the window are stand-ins as well:

- The app and its tests compile. All 120 unit tests in 27 suites pass, and 37
  further checks of the screens that are not part of the repository.
- The contrast of every pair of colors on the screens, in light and dark mode,
  with and without more contrast: words at least 7:1, symbols and lines at
  least 3:1 (`ScreenContrastTests`).
- 61 planted bugs: the tests noticed 59. One of the other two only repeats
  what the window does anyway, the other cannot be seen with the stand-ins:
  whether an announcement gets lost when the list appears.
- `project.pbxproj` was compared with the files and the package after each
  iOS commit: all files are listed once.
- `ios/scripts/update-library.sh` ran in 8 situations, each with dash, bash and
  the bash 3.2 of macOS and with two versions of awk. The Makefile ran with
  GNU Make 3.81, which comes with macOS.
- Both release workflows were only read and checked as YAML. They have not run
  since the signing settings moved (D-62).

**Not verified:**

- How the iOS app looks now. The tests operate it on the simulator, but nobody
  has looked at its screens yet.
- The iOS app on iOS 18 to 26. The Mac on GitHub that tests it only has iOS 27.
  What the app does itself before iOS 26 (`readableTabBar`) has only run with
  the stand-ins on Linux.
- Signing the iOS app for TestFlight and for the App Store.
- Any real device.
- TalkBack, VoiceOver, Switch Access and Voice Access themselves.

## Multi-perspective review

Rolle: Nutzer:in mit Sehbeeinträchtigung
Befunde:
  - [—] Alle Texte der App haben jetzt mindestens 7:1 Kontrast, alle
    Symbole, Linien und Knöpfe mindestens 3:1. Vorher galt für Texte 4,5:1.
  - [—] Wer am Gerät mehr Kontrast eingestellt hat, bekommt die kräftigeren
    Farben, ohne in der App danach zu suchen. Die Wahl in der App kommt nur
    dazu und nimmt nie etwas weg.
  - [—] Der Fließtext ist auf beiden Plattformen etwas größer als vorher.
  - [—] Auf Android geht ein Wort, das nicht in die Zeile passt, nach einem
    Trennstrich weiter („Barriere-freiheit“). Alle anderen Wörter bleiben
    ganz.
  - [Major] Niemand hat die Apps in diesem Stand mit einem Bildschirmleser
    auf einem echten Gerät bedient. Vorschlag: vor dem Zusammenführen
    ausprobieren, Liste am Ende dieses Berichts.
  - [Minor] Auf dem iPhone brechen sehr lange Wörter in großer Schrift
    weiterhin ohne Trennstrich um. Die Bibliothek kann Überschriften
    inzwischen trennen; die App übernimmt das im nächsten Schritt (D-59).
Ergebnis: bestanden mit Bedenken

Rolle: Zugänglichkeits-Spezialist:in
Befunde:
  - [—] WCAG 2.2, 1.4.3 und 1.4.6: Text mit 7:1 erfüllt auch die Stufe AAA.
    `ScreenContrastTest` und `ScreenContrastTests` prüfen jedes Farbpaar,
    das auf einem Bildschirm zusammentrifft, hell und dunkel, mit und ohne
    mehr Kontrast.
  - [—] Behoben: Vor iOS 26 zeigt das System den Reiter, der nicht offen
    ist, in einem blassen Grau mit 2,9:1 (1.4.3). Das war älter und fiel erst
    hier auf. Jetzt nimmt die App eine Farbe des Designsystems mit
    mindestens 7:1 (`readableTabBar`).
  - [—] „Hoher Kontrast“ wirkt in der laufenden iOS-App sofort: Ein Test
    wählt ihn in den Einstellungen und sucht danach auf einem Bild des
    Bildschirms den kräftigen Rahmen um die Zeile.
  - [—] Die Prüfung, die Apple in Xcode mitliefert, findet auch im neuen
    Aussehen der iOS-App keine Barriere.
  - [—] 1.4.4 und 1.4.10: Bei 200 % und 290 % Schriftgröße passt auf Android
    alles in die Breite, hoch und quer.
  - [—] Rollen, Namen und Zustände sind unverändert. Die Tests von Phase 1
    laufen weiter; was sie erwarten, hat sich nur beim „du“ und bei den
    Farben geändert.
  - [Major] Wie bei der ersten Rolle: Die Prüfung stützt sich auf Tests,
    virtuelle Geräte und den Simulator, nicht auf TalkBack und VoiceOver.
  - [Minor] „Klein“ macht den Text kleiner, als er am Gerät eingestellt ist.
    Das Designsystem lässt nur größeren Text zu (dort D-089). Die Wahl ist
    älter und bleibt, bis der Verein entscheidet.
Ergebnis: bestanden mit Bedenken

Rolle: Anforderungsingenieur:in
Befunde:
  - [—] Jede Änderung gehört zu D-45 oder zu einer der neuen Entscheidungen
    D-56 bis D-62. FR-02, FR-07 und §4 beschreiben das neue Aussehen.
  - [—] Neue Regeln haben Tests: das „du“ (`AppTextsTest`,
    `AppTextsTests`), die Trennung langer Wörter (`LongWordsTest`), der
    Kontrast aller Bildschirme und der Weg vom Start bis zu den Nachrichten
    (`RootScreenTest`).
  - [Minor] Die Trennung geht auf Android weiter, als das Designsystem
    erlaubt: Es nennt nur Überschriften (dort D-017). D-59 begründet das,
    und der Bedarf steht in der Liste des Designsystems. Der Verein sollte
    es bestätigen.
Ergebnis: bestanden

Rolle: Qualitätsingenieur:in
Befunde:
  - [—] Behoben: Die Zahlen aus §9.2 wurden auf Android nie wirklich
    gemessen (D-20, D-25). JaCoCo ließ alles aus, was Robolectric lädt.
    Jetzt zählt es, und der Build scheitert unter den Zielen.
  - [—] Behoben: Der Bildschirm, der alles zusammenhält (`RootScreen`), hatte
    keinen Test. Das fiel erst mit der echten Messung auf.
  - [—] Die Tests bemerken, wenn ein neuer Stand der Bibliothek die Farben
    eines Bildschirms schwächt oder Wörter wieder auseinanderreißt.
  - [—] Behoben: Die iOS-App dieses Branches war noch nie mit Xcode gebaut
    worden. Am 23.12.2026 hat GitHub sie gebaut und alle Tests ausgeführt.
    Dabei fielen ein Fehler in der App auf (`Text+Heading`) und ein Test, der
    den Bildschirm zu früh prüfte (`AppLook`). Beides ist behoben.
  - [Major] Die Tests der iOS-App laufen auf GitHub nur mit iOS 27.
    Unterstützt wird sie ab iOS 18. Vorschlag: dieselben Tests zusätzlich
    mit iOS 18 ausführen, wie es die Bibliothek schon tut.
  - [Minor] Weil immer der neueste Stand der Bibliotheken gilt, kann ein
    Build scheitern, ohne dass sich in der App etwas geändert hat. Das ist
    so entschieden (D-45, D-56). Das Protokoll jedes Builds nennt die
    Stände, mit denen er gebaut wurde.
Ergebnis: bestanden mit Bedenken

Rolle: Sicherheitsingenieur:in
Befunde:
  - [—] Die Bibliotheken senden, laden und speichern nichts und brauchen
    keine Berechtigung. Die für iOS hängt von keinem weiteren Paket ab, die
    für Android nur von Compose und Kotlin.
  - [Major] Wer in den Zweig `main` von `incl-android`, `incl-ios` oder
    `design-system` schreiben darf, ändert ab jetzt auch diese App. Keiner
    der drei ist auf GitHub geschützt, `main` dieser App schon. Der Build
    der Android-Bibliothek läuft zudem in dem Job, der die App signiert und
    zu Google Play schickt. D-56 und §10 begründen und nennen das.
    Vorschlag: die drei Zweige so schützen wie den dieser App, bevor die
    nächste Version erscheint. Als weiterer Schritt kann ein eigener Job
    ohne Schlüssel die Bibliothek bauen.
  - [—] Keine Geheimnisse im Repository. Die Datei mit den Angaben zum
    Signieren entsteht erst im Ablauf, und git ignoriert sie (D-62).
Ergebnis: bestanden mit Bedenken

Rolle: Architekt:in
Befunde:
  - [—] Nur eine Stelle je Plattform macht aus den Einstellungen das
    Aussehen (`AppearanceTheme`, `AppearanceThemeModifier`). Die Bildschirme
    kennen nur noch Rollen wie „Überschrift“ oder „Link“, keine Farbwerte.
  - [—] Beide Apps haben keine eigene Farbpalette und keine eigenen
    Schriftgrößen mehr. Beides steht nur noch im Designsystem.
  - [—] Behoben: Über 200 % Schriftgröße wuchsen Überschriften auf Android
    sprunghaft. Das verhindert jetzt die Bibliothek. `LargestTextTest` misst
    es auf dem Bildschirm.
  - [—] `RootScreen` verlangt eine Schnittstelle (`AppRepositories`) statt
    der echten Ablagen. So lässt sich die ganze App ohne Netz und Speicher
    prüfen.
Ergebnis: bestanden

Rolle: Softwareentwickler:in
Befunde:
  - [—] Doku-Kommentare auf allen neuen Deklarationen, keine neuen
    Inline-Kommentare, Funktionen unter 40 Zeilen, ganze Wörter als Namen.
  - [—] Beide Skripte laufen mit dash, bash und der bash 3.2 von macOS. Sie
    sagen, was fehlt, wenn etwas fehlt.
  - [Minor] Einige Bausteine heißen noch nach der alten Marke
    (`BrandButton`, `BrandTopAppBar`). Sie verschwinden mit den nächsten
    Schritten des Umstiegs.
Ergebnis: bestanden

Rolle: Site-Reliability-Engineer
Befunde:
  - [—] Jeder Ablauf und jedes Ziel der Makefile holt die Bibliothek vor dem
    Build. Ohne Verbindung bleibt die vorhandene. Fehlt sie ganz, sagt der
    Build, welcher Befehl hilft.
  - [—] Die Angaben zum Signieren stehen nicht mehr in der Befehlszeile von
    `xcodebuild`, weil sie dort auch die Bibliothek träfen (D-62).
  - [Minor] Ob die geänderten Abläufe für TestFlight und den App Store
    signieren, zeigt erst der nächste Lauf. Vorschlag: `dev-snapshot` von
    Hand starten, bevor der Branch zusammengeführt wird.
  - [Minor] Android 7 und iOS 17 bekommen keine neuen Versionen mehr. Die
    alte Version bleibt dort installiert und nutzbar.
Ergebnis: bestanden

Rolle: iOS-Spezialist:in
Befunde:
  - [—] Leisten, Listen, Rückweg und Dialoge bleiben die des Systems und
    folgen der Wahl in der App, weil sie am Fenster ankommt.
  - [—] Die Schriftgröße kommt zur Einstellung des Geräts dazu (D-44). Die
    App liest diese Einstellung jetzt an der Szene ab, weil das Fenster nach
    einer Wahl in der App den eigenen Wert zeigt (`DeviceAppearance`).
  - [—] Behoben: Das war nur mit Nachbildungen geprüft. Jetzt läuft die App
    im Simulator (iPhone 17 mit iOS 27), und ihre Tests bedienen sie dort.
  - [Major] Angesehen hat sie dort noch niemand, und auf iOS 18 ist sie in
    diesem Stand noch nie gelaufen. Dort färbt die App die Reiter selbst
    (`readableTabBar`). Vorschlag: `make ios-run` auf einem Mac und Tests mit
    iOS 18 auf GitHub.
  - [Minor] Im hellen Aussehen sind Seite und Zeilen einer Liste beide weiß.
    Linien trennen sie. Wie Zeilen aussehen sollen, ist dem Designsystem
    als Bedarf gemeldet.
Ergebnis: bestanden mit Bedenken

Rolle: Android-Spezialist:in
Befunde:
  - [—] Alle Farbrollen von Material kommen aus dem Designsystem, auch in
    Karten und Leisten.
  - [—] Android 8 und Android 17 zeigen dasselbe Aussehen. Umwege für
    Android 7 sind entfernt.
  - [—] Die Regeln für die Silbentrennung kommen vom Gerät. Dem Emulator für
    Android 8 fehlen sie, dort brechen lange Wörter ohne Trennstrich um. Mit
    den deutschen Regeln trennt die App auch dort richtig.
  - [Minor] Dem App-Symbol fehlt weiterhin die einfarbige Ebene für
    Themen-Symbole. Symbol und Startbild kommen in einem späteren Schritt.
Ergebnis: bestanden

Rolle: Cloud-Spezialist:in
Befunde:
  - [—] Keine Änderung. Release 1 nutzt keine Cloud-Dienste.
Ergebnis: bestanden

Rolle: UX-Designer:in
Befunde:
  - [—] Beide Apps nutzen dieselben Farben, dieselbe Schrift und dieselben
    Wörter. Aufbau und Wege bleiben, sodass sich niemand neu zurechtfinden
    muss.
  - [—] „Normal“ und „Hoher Kontrast“ sagen jetzt, was sie bewirken: „Kontrast
    wie am Gerät eingestellt“ und „Mit kräftigeren Farben und Linien“.
  - [—] Die Nachrichten auf Android haben eckige Karten mit einer dünnen
    Linie, wie im Designsystem.
  - [Minor] Startbild und App-Symbol zeigen noch das alte Logo mit Magenta.
    Das Designsystem hat ein neues in Blau, Gelb und Grau, auch als fertiges
    App-Symbol. Vorschlag: beides ersetzen, bevor die nächste Version
    erscheint.
  - [Minor] Zeilen, obere Leiste, Aktualisieren und Ladeanzeige sind noch die
    der Systeme. Das ist so entschieden, bis das Designsystem eigene hat.
Ergebnis: bestanden

Rolle: Psycholog:in
Befunde:
  - [—] Das „du“ passt zur Website des Vereins. Es bleibt bei einer Frage pro
    Schritt, und niemand muss etwas neu einstellen.
  - [Minor] Nach dem Update sieht die App anders aus. Das kann Menschen
    verunsichern, die sich an Farben orientieren. Vorschlag: in den Texten
    der Stores sagen, dass nur das Aussehen neu ist und alles an seinem
    Platz bleibt.
Ergebnis: bestanden

Rolle: Jurist:in
Befunde:
  - [—] Keine neuen Daten, keine neue Einwilligung, kein neuer Empfänger. Die
    Bibliotheken gehören dem Verein.
  - [—] Die Lizenzen von Inter (SIL OFL) und der Symbole liegen der App auf
    Android bei, im gebauten Paket nachgesehen. Auf iOS bringt die
    Bibliothek sie mit; dort ist das noch nachzusehen.
  - [Minor] Die App hat keine Seite, die diese Lizenzen nennt. Das ist älter
    und wäre ein guter Platz in der App-Info.
Ergebnis: bestanden

## Ergebnis

bestanden mit Bedenken — keine Blocker. Nach §11 darf der Branch noch nicht
zusammengeführt werden, weil die Rollen Nutzer:in und
Zugänglichkeits-Spezialist:in Bedenken haben. Davor ist zu tun:

1. **`fix/accessibility-barriers` zusammenführen.** Dieser Branch baut darauf
   auf.
2. **Alle Tests auf GitHub ausführen**, besonders die der iOS-App: erledigt
   am 23.12.2026, alles grün.
3. **Die iOS-App ansehen:** auf einem Mac mit `make ios-run`, hell und dunkel,
   mit und ohne „Hoher Kontrast“.
4. **Die iOS-App auch mit iOS 18 testen**, der ältesten Version, die sie
   unterstützt.
5. **Den Ablauf `dev-snapshot` von Hand starten:** Kommt die iOS-App signiert
   bei TestFlight an (D-62)?
6. **Android mit TalkBack und iPhone mit VoiceOver ausprobieren:** dieselbe
   Liste wie im Bericht zu Phase 1
   (`2026-12-23-accessibility-barriers.md`), dazu
   - auf dem iPhone „Dunkel“, „Hoher Kontrast“ und „Extra groß“ wählen:
     Ändern sich auch die Leisten sofort mit?
   - danach „Systemstandard“ wählen und das Gerät auf dunkel stellen: Folgt
     die App?
   - am iPhone „Kontrast erhöhen“ einschalten: Werden die Farben kräftiger?
7. **Die Zweige `main` der drei anderen Repositorys schützen.**

Danach sind die Ergebnisse hier einzutragen.
