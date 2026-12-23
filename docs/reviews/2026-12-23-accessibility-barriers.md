# Review — Accessibility barriers in both apps (D-44, D-46 to D-55)

Branch `fix/accessibility-barriers`, based on `main` (2fe1706). It removes the
barriers that a review of the source code found on 23.12.2026, and two more
that only showed up on a virtual Android device (D-54, D-55). The move to the
association's own libraries (D-45) is not part of it.

**Not ready to merge yet.** All automatic checks pass, but nobody has tried
out either app with a screen reader on a real device. See „Ergebnis“ at the
end.

## Scope

What people could not do before, and what is different now:

| Barrier | Android | iOS |
|---|---|---|
| TalkBack, Switch Access and Voice Access could not open news items, because the items had no action for them | `NewsListItem` keeps the action of the card | did not exist |
| Going back from an article closed the app | `MainScreen`, `AppNavigationState` (D-46) | did not exist |
| The list could only be refreshed by pulling it down | button „Aktualisieren“ (D-47) | the same |
| Stored news looked like fresh ones, and only screen readers learned that a refresh had failed | one visible message, which is also spoken: `NewsListStatus`, `StatusMessage` (D-24, D-47) | the same |
| With very large text, the fixed bars hid the options of the onboarding | `BrandScreen` (D-48) | `OnboardingView` (D-48) |
| „Überspringen“ and „Zurück“ only had 2.5:1 in dark mode | own color for words and symbols with 6.5:1: `BrandVariantColors` (D-49) | `BrandTheme.accent` (D-49) |
| „Extra groß“ made very large text smaller | did not exist, but above 200 % headings suddenly grew much larger: `TextGrowth` | `TextSizeConfiguration` adds steps to the size of the device (D-44) |
| The German texts were read with the voice of the device language | `GermanLanguage` (D-52) | to be checked on a device |
| The contrast setting of the device had no effect | `DeviceContrast` (D-53) | worked before |
| A link did nothing when the device had no app for it | `ExternalAddressLink` says so (D-51) | the same |
| The mail address and the phone number had to be copied by hand | `ContactRow` (D-51) | the same |
| „Erneut fragen“ did nothing after a refusal, because iOS shows its dialog only once | did not exist | the step leads to the system settings (FR-03) |
| People who use a keyboard could hardly see where they were (1.2:1), and could not scroll through a long article without a link | `FocusRing`, `keyboardStop` (D-54) | iOS draws its own ring; to be checked on a device |
| In dark mode, a light grey strip stayed behind the three buttons of the system | `SystemBarAppearance` (D-55) | did not exist |

Also new: Android has headings and names for its screens, which iOS had before,
and its options are radio buttons of one group. On both platforms, a screen
reader starts at the title of each new onboarding step, and addresses only
break between their parts.

Visible changes that are not barriers themselves: in the iOS settings, every
option is now a row of the system list with separators; the first onboarding
step has no „Zurück“ any more, because it did nothing there; the phone hours
stand in a line of their own.

No new permission, no new dependency, no new network call, no new stored
value.

One change is not about barriers: `make ios-run` and the other iOS targets of
the Makefile stopped on a Mac whose newest iOS has no simulator called
„iPhone 17“. iOS 27.1, for example, only contains the iPhone Duo. They now
look for a suitable one (`ios/scripts/find-simulator.sh`).

## Verification

Android — `./gradlew lintDebug test jacocoTestReport jacocoCoverageGate`,
run on this computer:

- **BUILD SUCCESSFUL**; 240 tests (143 before), 0 failures.
- Lint: 0 errors, 13 warnings. All of them are older than this branch:
  launcher icons, newer versions of dependencies, one unused color.
- Coverage gate: domain 93.8 % (≥ 90 %), core 80.2 % (≥ 70 %), overall
  29.7 % (≥ 20 % regression floor) — passed.
- The tests look at the screens the way a screen reader does
  (`AssistiveTechnologyNode`, `SimulatedScreenReader`).
- They also measure the ring of the keyboard in the pixels of all four
  screens and all four color variants (`KeyboardFocusTest`).
- Screenshots of the simulated device (Robolectric) at 100 %, 200 % and
  290 %, in dark mode and in high contrast were looked at.
- Found later, when the library was improved: the first repair for headings
  above 200 % (`AppTextDensity`) had no effect on the screen. A text only takes
  the scale from its surroundings and converts its size itself, and the tests
  had only asked the class. The sizes now stand in the text styles
  (`TextGrowth`), and a test measures the title on the screen.
- 34 planted bugs, one after the other: the tests noticed all of them.
- The release bundle was built and opened: it is not split by language, and
  the German texts of the libraries are in its base part (D-52).

Android — the development app on a virtual device with Android 17, whose
language is English, by finger, by keyboard and with a small screen reader
that was written for this check. It uses the same interface as TalkBack, but
it is not TalkBack:

- First start: going back between the steps, „Extra groß“, both refusals of
  the permission, the way to the system settings.
- „Extra groß“ at 200 % text of the device: settings, news list and article,
  the article also sideways.
- News from the real feed: opening, going back to the same place, refreshing
  with and without a connection, starting without a connection.
- Settings: mail without a mail app, phone, website, contrast of the device
  switched on and off while the app is open.
- The window reports German as its language on the English device. The
  screen reader received the names of the screens, headings, roles and
  states, and the messages about refreshing, about the refused permission
  and about the missing mail app.
- With keys only: every element of the first step, the news, an article and
  the settings can be reached, and the page keys lead to the end of an
  article. The ring is visible in all 29 pictures that were taken.
- The buttons of the system: 18.7:1 in dark mode and 21:1 in dark high
  contrast (3.6:1 before).
- The app did not crash.

Both apps — the CI on GitHub, run 51293947637 of 23.12.2026 for the commit
252b77f. Both jobs passed:

- Android: the same command as above, with the same results.
- iOS: compiled with Xcode 27.1, without a compiler warning in the app.
- 118 unit tests in 22 suites (101 before) and 28 UI tests (19 before) on the
  simulator of the iPhone 17, 0 failures, none skipped.
- Three of the UI tests are the accessibility audit that comes with Xcode
  (`AccessibilityAuditUITests`). It found no barrier in the onboarding, the
  news list, an article and the settings. It checks names, roles, the size of
  the touch targets and text that VoiceOver does not reach.

A second run for the same commit (51301554358, to build a version for
TestFlight) failed: 13 of the 118 unit tests of the iOS app gave up after five
seconds, because the simulator on GitHub was several times slower than in the
first run. The 28 UI tests passed again. The app was not the cause. The tests
now count how often they have looked, instead of watching the clock
(`StateWaiting`). On Linux, with a main thread as slow as on GitHub, the old
tests failed in the same place and the new ones passed.

The runs for the commit with that change (96bd4bf) passed all tests:
51310385520 (CI) and 51310384403 (TestFlight). The second one also signed the
app and started to upload it as build 27. It then waited 26 minutes for an
answer from Apple, until the time limit of the job ended it. Whether Apple
accepted the build is only visible in App Store Connect.

Later on 23.12.2026, the commits of this branch were replaced by ones with the
same files and shorter messages. The runs on GitHub name the old numbers:
252b77f is now 3db7ee5, and 96bd4bf is now af00619.

The run for the commit after them (51324110036, 9b9cf29) passed on Android. On
iOS, all 118 unit tests and 27 of the 28 UI tests passed. The audit of the news
list gave up after 25 seconds („Audit failed to complete in time“), because the
simulator had only just started and was still busy; in the run before, it took
less than three seconds. An audit that does not finish has checked nothing, so
the test now asks for it again, at most three times. A barrier that it finds
still fails the test at the first attempt. This change has not run on GitHub
yet.

iOS — before that, without a Mac, with Swift 6.4.3 on Linux. SwiftUI, UIKit
and XCTest do not exist there, so hand-written stand-ins took their place:

- The 118 unit tests, 0 failures.
- 34 further checks of the screens against the stand-ins, which are not part
  of the repository: what VoiceOver would receive, and in which order.
- SwiftLint without SourceKit: 0 errors, 19 warnings (38 before).
- `project.pbxproj` was compared with the files: all 100 are listed once.
- 31 planted bugs: the tests noticed 30. The last one cannot be seen with the
  stand-ins: whether an announcement gets lost when the list appears.

The iOS targets of the Makefile — on Linux, with stand-ins for the commands of
Apple, the list of simulators of the Mac on GitHub and the versions of make
and sh that come with macOS (GNU Make 3.81, bash 3.2): 39 situations, for
example the simulators of Xcode 27.1, no iPhone 17, no simulator at all,
another simulator running or an Xcode that refuses the simulator. On
23.12.2026, `make ios-run` also started the app on a Mac.

**Not verified:**

- Any real device.
- TalkBack, VoiceOver, Switch Access and Voice Access themselves.
- The iOS app with a keyboard.

## Multi-perspective review

Rolle: Nutzer:in mit Sehbeeinträchtigung
Befunde:
  - [—] Nachrichten lassen sich mit TalkBack öffnen, und „Zurück“ führt
    wieder in die Liste. Vorher öffnete TalkBack nichts, und „Zurück“
    schloss die App.
  - [—] Mit sehr großer Schrift sind alle Fragen der Einrichtung lesbar und
    alle Knöpfe erreichbar. Die gewählte Schriftgröße bleibt im Bild.
  - [—] Es ist immer zu sehen und zu hören, ob die Nachrichten neu sind.
  - [—] Behoben: Mit einer Tastatur war kaum zu sehen, welches Element sie
    gerade erreicht hat. Jetzt umgibt es ein kräftiger Ring (D-54).
  - [Major] Niemand hat die Apps bisher mit einem Bildschirmleser auf einem
    echten Gerät bedient. Vorschlag: vor dem Zusammenführen ausprobieren,
    Liste am Ende dieses Berichts.
  - [Minor] Auf dem iPhone brechen sehr lange Wörter in der größten Schrift
    ohne Trennstrich um, zum Beispiel „Benachrichtigungen“. Die Trennung
    kommt mit dem Umstieg (D-45).
Ergebnis: bestanden mit Bedenken

Rolle: Zugänglichkeits-Spezialist:in
Befunde:
  - [—] WCAG 2.2 AA, vorher verletzt und jetzt nach Code und Tests erfüllt:
    1.3.1 Überschriften (Android), 1.4.3 Kontrast (2,5:1 → 6,5:1), 1.4.4
    und 1.4.10 große Schrift und Umbruch, 2.1.1 Aktualisieren ohne Geste,
    2.5.7 Alternative zum Ziehen, 3.1.1 Sprache (Android), 4.1.2 Name,
    Rolle, Wert (Android), 4.1.3 Statusmeldungen.
  - [—] Tastatur auf Android, vorher verletzt und jetzt erfüllt: 2.4.7 und
    1.4.11 sichtbarer Fokus (1,2:1 → mindestens 5,7:1 auf jedem Untergrund),
    2.1.1 lange Artikel ohne Link lesen.
  - [—] Die Prüfung, die Apple in Xcode mitliefert, findet in der
    Einrichtung, den Nachrichten und den Einstellungen der iOS-App keine
    Barriere.
  - [—] Auswahl: Radio-Buttons einer Gruppe (Android), Merkmal „ausgewählt“
    (iOS). Das Symbol ändert zusätzlich seine Form.
  - [—] Android meldet Änderungen über Live-Regionen statt über
    `announceForAccessibility` (D-50); iOS mit niedriger Priorität, damit
    VoiceOver ausreden kann.
  - [Major] Wie bei der ersten Rolle: Die Prüfung stützt sich auf Tests und
    Nachbildungen, nicht auf TalkBack und VoiceOver selbst.
  - [Minor] Auf Android wachsen die Symbole vor den Optionen nicht mit der
    Schrift. Die Wörter tragen die Information; die Lösung kommt mit den
    Bausteinen der Bibliothek (D-45).
  - [Minor] Solange ein Artikel offen ist, kann TalkBack den bereits
    gewählten Reiter „Nachrichten“ nicht drücken. Der Pfeil „Zurück“ und die
    Zurück-Geste führen zur Liste.
  - [Minor] Das Startbild ist auf beiden Plattformen immer weiß, auch im
    Dunkelmodus. Das kann kurz blenden. Es ist älter und braucht ein Logo
    für dunkle Flächen, also eine Entscheidung.
Ergebnis: bestanden mit Bedenken

Rolle: Anforderungsingenieur:in
Befunde:
  - [—] Jede Änderung gehört zu FR-02 bis FR-05 oder FR-07 und zu einer
    Entscheidung (D-44, D-46 bis D-55). FR-02, FR-04, FR-05 und FR-07
    beschreiben das neue Verhalten.
  - [—] AC-02b, AC-04 und AC-05 haben jetzt Tests mit sehr großer Schrift
    und aus der Sicht eines Bildschirmlesers.
  - [Minor] §4.1 und D-28 nennen für `brandMagenta` auf Weiß 4,1:1. Richtig
    sind 4,5:1; 4,1:1 ist der Wert auf `surfaceDark`. Auch zwei andere Werte
    in §4.1 sind ungenau: `surfaceDark` mit Weiß hat 18,7:1 statt 17:1,
    `brandYellow` auf `surfaceDark` 14,5:1 statt 14,6:1. Die Regeln dazu
    bleiben richtig. Die Fehler sind älter und hier nur vermerkt.
Ergebnis: bestanden

Rolle: Qualitätsingenieur:in
Befunde:
  - [—] Behoben: Die UI-Tests der iOS-App waren mit diesem Stand noch nie
    gelaufen. Am 23.12.2026 liefen alle 28 auf GitHub und waren grün.
  - [—] Behoben: Ein Test konnte bei einem Fehler endlos warten statt
    fehlzuschlagen. `LoadGate` meldet das jetzt und lässt ihn weiterlaufen.
  - [—] Behoben: Auf einem langsamen Rechner von GitHub gaben Tests der
    iOS-App zu früh auf, weil sie auf die Uhr sahen. Jetzt zählen sie, wie
    oft sie nachgesehen haben (`StateWaiting`).
  - [—] Behoben: Auf einem Simulator, der gerade erst gestartet war, wurde
    die Prüfung der Barrierefreiheit von Xcode nicht fertig. Der Test fragt
    jetzt bis zu dreimal. Gefundene Barrieren zählen sofort als Fehler.
  - [—] Behoben: Es fehlte ein Test dafür, dass eine veraltete Antwort des
    Systems die Entscheidung im Dialog nicht überschreibt.
  - [—] Behoben: Überschriften wuchsen über 200 % weiterhin sprunghaft. Der
    Test hatte nur die eigene Berechnung geprüft und nicht den Text auf dem
    Bildschirm. Jetzt misst er den Titel in jeder Schriftgröße der App.
  - [—] Behoben: Auf dem virtuellen Gerät fehlte der Ring um einen Titel beim
    allerersten Tastendruck. Die Tests hatten vorher auf Tastatur
    umgestellt und konnten das nicht sehen. Jetzt prüfen sie diesen Ablauf.
  - [—] Behoben: Die UI-Tests blätterten mit Schwung und konnten am
    gesuchten Element vorbeirollen. Sie ziehen jetzt langsam.
  - [Minor] Einzelne Tests mit `UserDefaults` schlagen auf Linux selten
    fehl. Dort gehen beim gleichzeitigen Schreiben Werte verloren, auch
    ohne Code der App nachgewiesen. In den angesehenen CI-Läufen auf macOS
    waren diese Tests grün.
Ergebnis: bestanden

Rolle: Sicherheitsingenieur:in
Befunde:
  - [—] Behoben: Android hätte aus dem Feed auch Telefonnummern oder
    Mail-Adressen als „Original“ geöffnet. Jetzt gelten nur noch Adressen
    mit `http` und `https`, wie auf iOS (§10).
  - [—] Mail und Telefon öffnen nur feste Adressen des Vereins und nur nach
    einem Druck. Android zeigt die Nummer an (`ACTION_DIAL`), ruft aber
    nicht selbst an.
  - [—] Keine neue Berechtigung, keine neue Abhängigkeit, kein neuer
    Netzwerkaufruf.
Ergebnis: bestanden

Rolle: Architekt:in
Befunde:
  - [—] Ob Nachrichten nur der letzte bekannte Stand sind, sagt jetzt das
    Domänenmodell `NewsContent`. Die Darstellung kennt weiterhin nur
    `NewsRepository` und nicht die Umsetzung dahinter.
  - [—] Ein einziger Status (`NewsListStatus`) ersetzt mehrere Schalter, die
    sich widersprechen konnten.
  - [—] Die gemeinsamen Bausteine liegen in `presentation/components`. Der
    Umstieg auf die Bibliotheken kann sie einzeln ersetzen.
Ergebnis: bestanden

Rolle: Softwareentwickler:in
Befunde:
  - [—] Doku-Kommentare auf allen neuen Deklarationen, keine neuen
    Inline-Kommentare, Funktionen unter 40 Zeilen, ganze Wörter als Namen.
  - [Minor] `NewsFlowUITests` enthält einen älteren Inline-Kommentar.
  - [Minor] Die Android-Tests nutzen noch die veraltete Compose-Testregel
    (D-39). Der Wechsel gehört zum Umstieg.
Ergebnis: bestanden

Rolle: Site-Reliability-Engineer
Befunde:
  - [—] Gelöst: Am 21.12.2026 hatte GitHub die Prüfungen wegen der Zahlungen
    nicht gestartet. Seit dem 23.12.2026 laufen sie wieder.
  - [—] Die Abläufe in `.github/workflows/` sind unverändert. Das App-Bundle
    enthält jetzt immer die deutschen Texte der Bibliotheken (D-52), was im
    gebauten Bundle nachgesehen wurde.
  - [—] Gelöst: `make ios-run` brauchte einen Simulator mit dem Namen
    „iPhone 17“ in der neuesten iOS-Version. Jetzt sucht es einen passenden.
  - [Minor] Der Ablauf für TestFlight zeigt nicht, was Apple antwortet. Er
    wartet bis zu 45 Minuten, obwohl der ganze Job nur 45 Minuten dauern
    darf. Vorschlag: den Stand des Uploads abfragen (`buildUploads`).
Ergebnis: bestanden

Rolle: iOS-Spezialist:in
Befunde:
  - [—] `NavigationStack`, `List`, `Form` und die Leisten bleiben die des
    Systems. Die Schrift folgt den Stufen von Dynamic Type.
  - [—] Ab den Bedienungshilfen-Größen steht „Aktualisieren“ über der Liste,
    weil Text in Leisten von iOS kaum wächst.
  - [Minor] Auf dem iPhone zu prüfen: Liest VoiceOver die App deutsch vor,
    wenn das Gerät eine andere Sprache nutzt? Sagt es nach einer Wahl
    zweimal „ausgewählt“?
  - [Minor] Älter und unverändert: Die App zeigt nach dem Startbild noch
    eine eigene Startansicht, obwohl §6.2 das ausschließt.
Ergebnis: bestanden

Rolle: Android-Spezialist:in
Befunde:
  - [—] Die Rollen von Material haben alle eine Farbe der Palette. Vorher
    erschienen an manchen Stellen die Lavendeltöne von Material (§2.2).
  - [—] Zurück-Geste über `BackHandler`, Kontrast über `UiModeManager` ab
    Android 14, Sprache über die Konfiguration des Fensters.
  - [—] Den Ring zeichnen die Bausteine von Material selbst, über die dafür
    vorgesehene Einstellung (`RippleThemeConfiguration`).
  - [Minor] Dem App-Symbol fehlt weiterhin die einfarbige Ebene für
    Themen-Symbole. Das ist älter und keine Barriere.
Ergebnis: bestanden

Rolle: Cloud-Spezialist:in
Befunde:
  - [—] Keine Änderung. Release 1 nutzt keine Cloud-Dienste.
Ergebnis: bestanden

Rolle: UX-Designer:in
Befunde:
  - [—] Beide Apps verhalten sich gleich und sagen dasselbe, jede mit den
    Mitteln ihrer Plattform.
  - [—] Behoben: „Benachrichtigungen wurden dauerhaft abgelehnt“ stimmte auf
    Android nicht, wenn jemand den Dialog nur geschlossen hatte. Jetzt steht
    dort wie auf iOS: „Benachrichtigungen sind nicht erlaubt.“
  - [—] Behoben: Beim zweiten Druck auf „Aktualisieren“ rollte auf iOS die
    Meldung aus dem Bild.
  - [—] Der Ring sieht aus wie im Designsystem des Vereins beschlossen.
    Menschen, die mit dem Finger bedienen, sehen ihn nicht.
  - [Minor] In den iOS-Einstellungen ist jede Option jetzt eine eigene Zeile
    mit Trennlinie. Das ist sichtbar anders und auf einem Gerät anzusehen.
Ergebnis: bestanden

Rolle: Psycholog:in
Befunde:
  - [—] Meldungen nennen das Ergebnis und einen Weg weiter, ohne Schuld
    zuzuweisen. „Die Nachrichten werden aktualisiert“ bleibt mindestens
    eine halbe Sekunde stehen, damit der Knopf nicht wirkungslos scheint.
  - [—] Die Einrichtung stellt weiterhin eine Frage pro Schritt und lässt
    sich jederzeit überspringen.
Ergebnis: bestanden

Rolle: Jurist:in
Befunde:
  - [—] Keine neuen Daten, keine neue Einwilligung. Die App sendet weiterhin
    nichts; Mail und Anruf entstehen erst in der jeweiligen App (D-51).
  - [—] Die Kontaktdaten des Vereins sind jetzt ohne Abtippen erreichbar.
Ergebnis: bestanden

## Ergebnis

bestanden mit Bedenken — keine Blocker. Nach §11 darf der Branch noch nicht
zusammengeführt werden, weil die Rollen Nutzer:in und
Zugänglichkeits-Spezialist:in Bedenken haben. Davor ist zu tun:

1. **Alle Tests auf GitHub ausführen**, auch die 28 UI-Tests der iOS-App:
   erledigt am 23.12.2026, alles grün.
2. **Android mit TalkBack ausprobieren:** eine Nachricht öffnen und mit der
   Zurück-Geste in die Liste zurückkehren; aktualisieren, einmal ohne Netz;
   die Einrichtung mit der größten Schrift durchgehen.
3. **iPhone mit VoiceOver ausprobieren:** dasselbe, dazu
   - das iPhone auf eine andere Sprache stellen: Liest VoiceOver deutsch?
   - weit nach unten blättern und „Aktualisieren“ drücken: Ist die Meldung
     zu sehen?
   - in den Einstellungen eine Schriftgröße wählen: Bleibt sie im Bild, und
     sagt VoiceOver „ausgewählt“ nur einmal?
   - ohne VoiceOver, mit einer Tastatur: Ist immer zu sehen, wo man ist, und
     lässt sich ein langer Artikel bis zum Ende lesen?

Danach sind die Ergebnisse hier einzutragen.
