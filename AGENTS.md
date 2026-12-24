# AGENTS.md — „Digitale Barrierefreiheit" App

This file is the **binding instruction manual for every AI agent** (and every human
contributor) working in this repository. Read it fully before writing any code.
When this file and your training-based instincts disagree, **this file wins**.

---

## 1. Purpose, audience, mission

**Product.** A fully native smartphone app named **„Digitale Barrierefreiheit"**
for the non-profit association *Digitale Barrierefreiheit e.V.*
(founded January 2025, Nuremberg, Germany, registered as VR 203143 at
Amtsgericht Nürnberg).

**Primary audience.** People with eye diseases or visual impairments and people
with problems steering input (motor, cognitive or combined disabilities) in the
German-speaking world. This audience defines every default.

**Secondary audience.** The general German-speaking public interested in digital
accessibility.

**Mission.** Inform about digital accessibility in German-speaking regions,
carry association news, and — by its own example — be the most usable and most
accessible app in its category. **Usability and accessibility outrank every
other quality, always, without exception.**

**Two sub-projects, one product.**

- `android/` — Kotlin + Jetpack Compose, Material Design 3.
- `ios/` — Swift + SwiftUI, Apple Human Interface Guidelines (HIG).

**Parity rule.** Both platforms must offer identical functionality, identical
settings semantics and identical content. Layout, interaction patterns and
idioms follow the respective vendor design system. No cross-platform
framework, no shared code project in Release 1.

**Association identity (use verbatim where needed).**
Digitale Barrierefreiheit e.V. · Postfach 4104, D-90021 Nürnberg ·
verein@digitale-barrierefreiheit.org · Tel. 0911 477 94 24-0 (freitags 12–16 Uhr)
· eingetragen im Vereinsregister des Amtsgerichts Nürnberg, Registernummer
VR 203143 · Sitz: Nürnberg · Vorstände: Thomas Emanuell Josef Worm, Markus
Wilfinger. Website: https://www.digitale-barrierefreiheit.org/

## 2. Non-negotiables

These rules have no exceptions. A change requires an explicit human decision
recorded in §15.

1. **Accessibility first.** WCAG 2.2 AA is the audit baseline. Full screen
   reader support (TalkBack / VoiceOver), full text scaling at every system
   level, minimum touch targets, first-class high-contrast mode, no
   information conveyed by color alone. A feature fails review if the
   accessibility gate (§11) fails.
2. **Corporate identity.** Only the colors, the typeface and the text styles
   of the association's design system may be used (§4, D-58). No ad-hoc
   colors, no shadows or gradients with „Hoher Kontrast", no decorative motion
   that fights the user's system preferences.
3. **German, simple.** Every user-facing string is written in plain, simple
   German (Einfache Sprache): short sentences, no jargon, no English loanwords
   in UI text. The app addresses people with „du" (D-60). All strings live in
   translation resources (Android
   `res/values/strings.xml`, iOS string catalog / `Localizable`), never inline
   in layout code.
4. **Documentation over comments.** Every declaration — module, class,
   interface, property, parameter, private and protected included — carries a
   doc comment explaining *what it is* and, where non-obvious, *why it
   exists*. **Inline comments are forbidden.** If the code needs an inline
   comment, refactor the code until the name tells the story.
5. **Small units, single responsibility.** Every module, class, function and
   property does exactly one thing at one abstraction level. Maximum
   indentation depth: 3. Maximum function length: ~40 lines. One public type
   per file.
6. **No abbreviations.** Identifiers use full domain words
   (`AppearanceSettings`, `TextSizeLevel`, `NotificationPermissionRepository`).
   No `cfg`, `ctx`, `vm`, `mgr`, `init`. The only accepted short forms are
   universally standardized ones: `URL`, `ID` (and only as `identifier`
   where a full word is clearer), `API`.
7. **Privacy by design.** Release 1 collects nothing, sends nothing, stores
   no personal data. See §10.
8. **Test-gated delivery.** No feature is finished without its tests,
   including accessibility tests. Coverage gates per §9.

## 3. Release 1 requirements (refined)

Requirements are traceable: each feature has acceptance criteria (AC). Tests
must name the requirement they cover — test class names carry the requirement
(e.g. `OnboardingAppearanceStepSpecification`), because inline comments are
forbidden (§2.4).

### FR-01 Splash screen
- Shows the logo while the app initializes; quick, no dead end.
- Android: official splash screen API (`androidx.core:core-splashscreen`) with
  the logo and a subtle indeterminate progress indication. Minimum display
  time follows Google's splash guidelines.
- iOS: launch screen (asset catalog) with the logo. **No fake progress
  indicator** — Apple HIG discourages non-functional progress displays, and
  content is local, so the screen never needs one.
- AC-01: on both platforms the next step (onboarding or main screen) is
  reachable within 3 seconds.
- AC-02: a failure in splash logic must never trap the user; the fallback is
  the next logical screen (onboarding or main).

### FR-02 Onboarding, phase 1: appearance preferences
- Shown on first start and **whenever `onboardingCompleted` is false**
  (covers interrupted onboarding and reinstallation).
- Three steps, exactly one decision per step, in this order:
  1. **Farbschema** — Hell / Dunkel / Systemstandard.
  2. **Textgröße** — Systemstandard / Klein / Normal / Groß / Sehr groß /
     Extra groß.
  3. **Gestaltung** — Normal (Kontrast wie am Gerät eingestellt) / Hoher
     Kontrast (mit kräftigeren Farben und Linien).
- Preselection: „Systemstandard" wherever the option exists; „Normal" for the
  design style.
- A live preview reflects each choice immediately.
- „Zurück" / „Weiter" navigation (the first step has no „Zurück", because it
  would do nothing there); prominent „Überspringen" at all times
  (finishes with the current values — accessibility: no forced gate,
  psychology: no pressure); „Fertig" persists settings and marks onboarding
  completed.
- AC-02a: skipping, completing, or force-quitting mid-onboarding all leave a
  consistent persisted state; the next start resumes correctly.
- AC-02b: every step is fully operable with VoiceOver/TalkBack alone and at
  the largest text size without clipping or overlap.

### FR-03 Onboarding, phase 2: push notifications
- One screen explaining the honest purpose (association news alerts; content
  arrives in a later release — say so, do not overpromise).
- The system permission dialog is triggered **only** after the user taps the
  primary „Erlauben" action.
- All outcomes are handled gracefully: allowed / denied / permanently denied
  („Niemals wieder" → explain how to change it in the system settings, with a
  direct link/button).
- The consent state is persisted.
- AC-03: refusing never blocks access to any feature; the main screen is
  reachable in one step from the consent screen.

### FR-04 News
- A list of news items, newest first: title, source, date, teaser.
- Detail screen: full text, source, date, link to the original article.
  Originals open **in the external browser** — never in an in-app WebView
  (screen-reader quality and security).
 - Content (D-21): fetched from the association's RSS feed
   `https://news.api.digitale-barrierefreiheit.org/rss`, in German, covering
   (a) the association and (b) digital accessibility in the German-speaking
   regions. Provenance is documented in `docs/news-sources.md`; content must
   not invent facts — summaries stay faithful to the cited sources. Items
   whose original is unresolvable are stored without a link; the detail
   screen shows a „nicht verlinkt“ note.
 - Offline cache (D-24): the last successfully fetched feed document is
   persisted on-device. When the feed is unreachable, or the fresh fetch is
   empty or unreadable, the cached document is used instead, so the list
   stays usable offline. The cache is never shown as fresher than it is:
   the list says in visible words, which screen readers also speak, that it
   shows the last known state.
 - Refreshing (D-42, D-47): with the button „Aktualisieren" or by pulling
   the list down. A gesture must never be the only way to do something.
 - Architecture: content is delivered through the `NewsRepository`
   interface, implemented in Release 1 by `RssNewsRepository` (plus
   `RssNewsContentParser`). Release 2 reuses the same seam for update
   state and push; presentation code must never learn which implementation
   is active.
- AC-04: the list and detail are fully readable with a screen reader at every
  text size; the external link is announced with its destination; items are
  stable across restarts.

### FR-05 Settings
- **Appearance** (the three settings from FR-02, same options, incl. all
  „Systemstandard" choices); changes apply immediately and persist.
- **App-Info block:** app name, version, association contact (email, phone).
  The mail address opens a new mail, and the phone number starts a call
  (D-51). When the device has no app for a link, the app says so and names
  the address.
- **Outbound links** (external browser):
  - „Verein & Rechtliches" → https://www.digitale-barrierefreiheit.org/
    (the association's imprint is in the site-wide footer).
  - „Wissenswertes" → https://www.digitale-barrierefreiheit.org/kb
  - „Mitglied werden" →
    https://www.digitale-barrierefreiheit.org/files/mitgliedsantrag.pdf
- AC-05: every settings change is perceivable without leaving the screen
  (live preview), is announced to the screen reader, and survives a restart.

### FR-06 Persistence
- Appearance settings, `onboardingCompleted` and notification consent state
  are stored locally only (Android: DataStore Preferences; iOS: `UserDefaults`
  behind a repository protocol). No other data is stored.

### FR-07 Accessibility guarantees (cross-cutting, every screen)
- Full screen reader support: meaningful labels, roles, reading order, and
  live announcements for every state change (selections, errors, results).
- Text scales at **all** system levels; the app's text-size options compose
  *on top of* the system scale, never against it.
- Touch targets: minimum 48 dp (Android) / 44 pt (iOS); the default target
  size for this app is **56 dp / 56 pt** because of the audience.
- „Hoher Kontrast": the stronger colors of the design system and visible
  borders, without shadows or gradients, for everybody who chooses it in the
  app or asks the device for more contrast (§4.2).
- The user's system settings are respected: Increase Contrast, Force Dark /
  dark mode, Reduce Motion, monochrome.
- No information is conveyed by color alone; every visual state has a
  non-color cue (label, icon, shape).
- Every screen can be used with a keyboard alone, and a ring shows which
  element the keyboard has reached (D-54).
- AC-07: a dedicated accessibility test suite exists on both platforms and is
  part of CI (see §9).

## 4. Design system (Corporate Identity)

**Source of truth:** the association's design system
(`https://github.com/digitale-barrierefreiheit/design-system`). It reaches the
apps through the association's own libraries (D-56): `incl-android` for
Compose and `incl-ios` for SwiftUI. Colors, typeface, text styles and the ring
for the keyboard come from there, always in their latest state (D-58). This
file does not repeat their values, because a copy would be wrong after the
next change. The logo of the app is `assets/logo.svg`.

What the app needs and the design system does not offer yet is told to the
design system as a need, never as a design (D-45). Until it has a solution,
the app keeps the components of the platforms, in the colors and text styles
of the design system.

### 4.1 Colors

The code names the role of a color, never its value:

| Role | Where the app uses it |
|---|---|
| `background` (iOS: the surface `.page`) | every screen; on Android also the window and the bars of the system (D-55) |
| `surfaceRaised` | cards and the rows of lists |
| `text`, `textMuted` | running text; dates, labels and descriptions |
| `heading` | headings and the titles of screens |
| `link` | links and buttons without a background |
| `action`, `onAction` | the main button and its words |
| `border`, `borderControl` | lines between rows and around cards; the borders that people with more contrast see |

On Android, the components of Material take the same colors: the library gives
every color role of Material a color of the design system.

On iOS, the system draws the lines between rows. SwiftUI hands it their color
only once, so a color that belongs to one look would stay in every other. The
lines therefore get a color that follows its window by itself
(`Color.lineBetweenRows`). `LookChangeTests` changes the look while rows and a
button are visible and checks their colors in pictures.

**Contrast gate:** every text has at least 7:1; every symbol, button shape and
border that people have to see has at least 3:1. These are the limits of the
design system, stricter than WCAG 2.2 AA. The thin lines between rows and around
cards (`border`) only divide a screen and may be weaker. With more contrast, the
design system makes them stronger as well. The contrast specification of the
screens (`ScreenContrastTest` on Android, `ScreenContrastTests` on iOS, see §9)
checks every other pair of colors that meets on a screen, in light and dark
mode, with and without more contrast. Whoever puts a color on another surface
adds this pair there. The specification also notices when a new state of a
library weakens a screen.

### 4.2 Looks

- **Light and dark:** as chosen in the app, or as set on the device
  („Systemstandard"). The dark background is not pure black, because light
  letters can blur on black.
- **Normal:** the usual colors. People who have asked their device for more
  contrast see the stronger ones here, too: on iOS with „Kontrast erhöhen", on
  Android 14 and later with any contrast above the standard (D-53).
- **Hoher Kontrast:** the stronger colors of the design system, whatever is set
  on the device, and borders around the parts of a list that people can press.
- A choice in the app only adds contrast. It never takes away what somebody
  has set on the device.
- One place per platform turns the settings into the look of the whole app:
  `AppearanceTheme` on Android, `appearanceTheme(_:)` on iOS. On iOS it also
  hands contrast and text size over to the window, so that the bars, menus and
  dialogs of the system follow.

### 4.3 Typography

- The typeface is **Inter** on both platforms, in the text styles of the
  libraries (D-59). Screens never set a font size of their own.
- Android: all sizes follow the text size of the device, **multiplied** by the
  choice in the app: Klein 0.85, Normal 1.0, Groß 1.15, „Sehr groß" 1.30,
  „Extra groß" 1.45. „Systemstandard" means 1.0 (the device decides). Like the
  device itself, the app lets headings grow less than running text (D-44).
  Above 200 %, which only device and app together reach, all texts grow
  evenly. The library takes care of that, as long as the app hands its text
  size over to it (`LargestTextTest`).
- iOS: all sizes follow Dynamic Type. The choice in the app **adds steps to the
  text size of the device** (D-44): Klein −1, Normal 0, Groß +1, „Sehr groß"
  +2, „Extra groß" +3, at most up to `.accessibility5`; „Systemstandard" means
  0 (the device decides).
- Long German words: on Android, a word that is longer than its line goes on
  after a hyphen, in every text and at every text size; all other words stay
  whole. The rules for dividing words come from the device; the emulator of
  Android 8 has none, so words break without a hyphen there. On iOS, such a
  word still breaks without a hyphen everywhere (D-59).
- Every component must reflow and remain usable from the smallest to the
  largest system text size (test requirement, §9). Bars that would leave
  hardly any room for the content scroll with it, the chosen text size stays
  in view, and web and mail addresses only break between their parts (D-48).

### 4.4 Components (parity, platform-native)

| Function | Android (Material 3) | iOS (HIG) |
|---|---|---|
| Main navigation | `NavigationBar` with two tabs (News, Settings) | `TabView` with two tabs |
| Top bar | own bar that grows with its text (D-48) | `NavigationStack` toolbar / large title |
| News item | `Card`, flat, with a thin line around it | `List` row, `List` sections |
| Selection (appearance) | rows with radio buttons of one group (`selectable`) | large tappable rows with the trait `isSelected` |
| Buttons | min height 40 dp; this app uses 56 dp default tap area | min 44 pt; this app uses 56 pt default |
| External link | `ACTION_VIEW` intent, announced; says when it cannot be opened | `openURL`, label = destination; says when it cannot be opened |

### 4.5 Motion

Default, short (150–250 ms) ease-out transitions; **fully disabled** when the
user enables Reduce Motion (Android configuration / iOS
`accessibilityReduceMotion`). No looping animations, no auto-scroll, no
parallax.

## 5. Architecture rules

### 5.1 Layering (both platforms, identical)

```
presentation  screens, view models / observable state, navigation
     |
     v
domain        models + repository interfaces. ZERO platform imports.
     ^
     |
data          repository implementations (persistence, content, permissions)
core          the look from the InCL library, small pure utilities (e.g. dates)
```

- **Dependency rule:** `presentation` depends on `domain` (and `core`);
  `data` depends on `domain`; `domain` depends on nothing outside the
  standard language runtime. `core` may use platform UI libraries. Any
  import violating this rule is a blocker in review.
- **Composition root:** exactly one per platform — `AppDependencies`
   (Android: `org.digitale_barrierefreiheit.mobile.app.presentation.app`, iOS:
  `App/AppDependencies.swift`). Manual dependency construction, **no DI
  framework** (decision D-06). Repositories are injected as interfaces, so
  every layer is testable in isolation. On Android, the root screen only knows
  them as `AppRepositories`, so a test can start the whole app without network
  and storage (D-61).
- **Navigation:** a single `AppNavigationState` state machine
  (`splash → onboarding → main`, `main` = news tab + settings tab).
  Screens render the state; they never decide navigation themselves.
- **State:** immutable value types only; unidirectional data flow — user
  intent in, new state out. No mutable singletons, no global state outside
  the composition root.
- **Swappable content:** `NewsRepository` is the seam. Release 1 implements
  it with static content; Release 2 implements it with an RSS feed.
  Presentation code must never learn which implementation is active.

### 5.2 Module map

Android package `org.digitale_barrierefreiheit.mobile.app` (identical shape on iOS,
folder `DigitaleBarrierefreiheit/`):

```
core/                    line breaks in addresses, dates; German as the language
                         of the window (Android); text sizes, light and dark
                         mode, settings of the device (iOS)
core/theming/            the look from the InCL library with the settings of the
                         person, text sizes, hyphens, focus ring, system bars
                         (Android)
domain/model/            AppearanceSettings, ColorSchemeMode, TextSizeLevel,
                         VisualStyle, NewsArticle, NewsContent,
                         NotificationPermissionState, NotificationConsentState,
                         NewsLoadError
domain/repository/       AppearanceSettingsRepository, NewsRepository,
                         NotificationPermissionRepository,
                         NotificationConsentStateRepository, NewsContentCache
                         (interfaces)
data/preferences/        DataStore / UserDefaults implementations (appearance,
                         consent state, feed cache)
data/rss/                RssNewsRepository, RssNewsContentParser (Release 1
                         news content, D-21)
data/notifications/      platform permission implementations
presentation/app/        AppNavigationState, AppDependencies, root screen
presentation/components/ shared building blocks: option rows, buttons, links that
                         say when they fail, status messages; screen frame and
                         stops for the keyboard (Android); the look of the app
                         and the surfaces of its screens (iOS)
presentation/splash/     splash screen (FR-01)
presentation/onboarding/ appearance steps (FR-02) + notification consent (FR-03)
presentation/news/       list + detail (FR-04)
presentation/settings/   appearance settings, app info, outbound links (FR-05)
```

### 5.3 Naming conventions (both platforms)

- **Identifier language: English.** UI string values: German. (decision D-05)
- Types: `PascalCase`, nouns or noun phrases expressing the domain
  (`AppearanceSettings`, `TextSizeLevel`).
- Functions/properties: `camelCase`, verb phrases for behavior
  (`markOnboardingAsCompleted`), `is/has` prefixes for booleans
  (`onboardingCompleted` is a state, not a behavior — keep state as noun).
- Files: one public type per file, file name = type name.
- Tests: `<Subject><Aspect>Test` (Android, JUnit 5) /
  `<Subject><Aspect>Tests` (iOS, Swift Testing).

## 6. Platform-specific rules

### 6.1 Android

- Kotlin, Jetpack Compose + Material 3.
- `minSdk 26` (Android 8, D-57), `compileSdk`/`targetSdk` 37 (decision D-04,
  raised to 37 per D-11).
- The InCL library lies in `android/libraries/repository`, which git ignores.
  `make android-library` puts its newest state there (D-56). Without it, the
  project does not build.
- Splash: `androidx.core:core-splashscreen` only — never a custom full-screen
  activity before the content. Follow Google's splash guidelines
  (minimum display time, handoff without a dead end).
- Notifications: `POST_NOTIFICATIONS` runtime permission (Android 13+);
  granted by default on older versions. Request only inside onboarding,
  exactly once per launch cycle; read state from the system on every start.
- Persistence: DataStore Preferences (no `SharedPreferences` in new code).
- Strings: `res/values/strings.xml` (German default locale). No hard-coded
  text in composables.
- TalkBack: set `contentDescription`, `semantics` (role, state, actions),
  `stateDescription` for custom states; verify reading order; use live
  regions for state changes, never `announceForAccessibility` (D-50).
- Theming: `AppearanceTheme` puts the whole app into `DbfTheme` of the InCL
  library. Screens take their colors from `DbfTheme.colors` or
  `MaterialTheme.colorScheme` and their text styles from
  `MaterialTheme.typography`; they never ask whether the app is dark. Only
  what goes beyond colors, such as a border, asks `DbfTheme.hasMoreContrast`.
- Icons: adaptive icons (`mipmap`), foreground within the safe zone; splash
  icon via `windowSplashScreenAnimatedIcon`.

### 6.2 iOS

- Swift, SwiftUI. Minimum deployment target **iOS 18.0** (D-57). The app needs
  Xcode 26 or newer, because the InCL library does.
- Xcode takes the InCL library from the `main` branch of `incl-ios`, but keeps
  the commit it has taken once. `make ios-library` lets the next build take
  the newest one (D-56).
- Signing: the settings stand in `ios/Configuration/Signing.xcconfig`, never on
  the command line of `xcodebuild` (D-62).
- Theming: `appearanceTheme(_:)` puts the whole app into the look of the InCL
  library. Screens take colors with `.foregroundStyle(.dbf(…))` and text
  styles with `.dbfTextStyle(…)` or, for headings, `Text.heading(…)`. Every
  screen in a navigation stack calls `screenSurface()`, and every list
  `raisedRows()`, because iOS paints its own colors there. Every tab calls
  `readableTabBar()`, because the names of the tabs that are not open only have
  2.9:1 before iOS 26.
- What is set on the device comes from the window scene
  (`DeviceAppearance`), because the window shows what the person has chosen in
  the app.
- Launch screen: asset catalog (`UILaunchScreen` with brand background +
  logo image). No programmatic splash, no progress indicator (FR-01).
  The system never makes the picture smaller, but cuts off what does not fit;
  `scale` in the asset catalog decides how large it is.
- Notifications: `UNUserNotificationCenter` authorization request; store the
  outcome; on permanent denial offer the system-settings link.
- Persistence: `UserDefaults` behind the repository protocol; no raw
  `@AppStorage` in screens (state flows through the repository-owned
  observable).
- VoiceOver: `accessibilityLabel`, `accessibilityValue`, `accessibilityHint`,
  correct traits, `accessibilityElement(children:)` grouping, announce state
  changes via `AccessibilityNotification.Announcement` with low priority, so
  that VoiceOver finishes what it is reading; only failures of an action
  interrupt it.
- Dynamic Type: only the text styles of the InCL library, which follow it
  (`@ScaledMetric` for custom sizes); test at `.xSmall` through
  `.accessibility5`.
- HIG: `TabView` for the two main sections, `NavigationStack` per tab,
  standard list metrics, safe areas respected, SF Symbols for UI icons.
- Reduce Motion: `accessibilityReduceMotion` disables transitions.

## 7. Accessibility checklist (per screen, both platforms)

Every screen ships only when all of these hold (verified in code review and
in the accessibility test suite):

1. **Structure:** every interactive element has a meaningful label;
   headings use real heading semantics; reading order matches visual order.
2. **Text:** all text uses scalable styles; at the largest system size no
   clipping, overlap or loss of content; labels never truncate.
3. **Contrast:** every pair of colors in use meets §4.1 (texts ≥ 7:1; symbols,
   button shapes and borders that people have to see ≥ 3:1) in light and dark
   mode, with and without more contrast.
4. **Targets:** all tap areas ≥ 48 dp / 44 pt, default 56 dp / 56 pt;
   adjacent targets never merge into one ambiguous element.
5. **State:** selection, focus and result are conveyed by label or icon,
   never by color alone; changes are announced.
6. **Orientation/size:** usable in portrait at all text sizes; no
   off-screen content without an alternative.
7. **System settings:** dark mode, increased contrast, reduced motion and
   monochrome are respected in addition to the app's own variants.
8. **No motion traps:** no auto-starting or looping motion; everything the
   user must see is reachable without timing.

## 8. Code style rules

- Doc comments on **every** declaration (KDoc `/** … */`, DocC `///`),
  including private and protected, including single-expression properties.
  Explain what it is; explain why only where the what does not already
  explain why.
- **Zero inline comments.** If an inline comment would be needed, the name
  or the shape of the code is wrong — fix the code.
- Maximum indentation depth 3; maximum function length ~40 lines; one
  public type per file.
- Finite states as enums; models as immutable value types
  (`data class` / `struct`, `val`/`let`); no global mutable state.
- No magic numbers — every literal has a named token or constant.
- Errors: explicit, typed, no swallowed exceptions; user-facing errors are
  announced and actionable (what happened, what to do).
- Kotlin: no `!!`; explicit null handling. Swift: no forced unwraps in
  production code.
- Dependency direction per §5.1 is enforced in review; an import from
  `domain` to any platform library is a blocker.

## 9. Testing

### 9.1 Strategy

| Level | Android | iOS | Covers |
|---|---|---|---|
| Unit / BDD specs | JUnit 5 (`useJUnitPlatform`), Turbine for `Flow` | Swift Testing | domain models, repositories, contrast rules, navigation state machine |
| UI component tests | Compose UI tests (Robolectric, JVM) | SwiftUI snapshot-free assertions in unit tests | screens render, labels present, selections work |
| UI flow tests | Robolectric / instrumented (onboarding, news, settings) | XCUITest | FR-01…FR-05 end-to-end flows, incl. skip and denial paths |
| Accessibility tests | TalkBack node assertions, font-scale sweep, high-contrast token check | VoiceOver trait/label assertions, Dynamic Type sweep `.xSmall`…`.accessibility5` | FR-07 on every screen |

BDD style: test methods are named as executable sentences
(`should preselect system defaults on first start`), organized per
requirement. Given–when–then lives in the method body structure, not in a
framework.

### 9.2 Coverage gates

 - `domain` and `data`: **≥ 90 %** line coverage.
 - `presentation`: **≥ 70 %**.
 - Overall: **≥ 80 %**.
 - A missing accessibility test for a new screen is a blocker.
 - Flaky tests are treated as failures, never disabled, never
   `repeat()`-ed into silence.
 - The Android task `jacocoCoverageGate` enforces all of these numbers, and
   ≥ 70 % for `core` (D-61). It also counts the tests that run on the
   simulated device (Robolectric), which it could not do before.
 - iOS: the workflows keep the result bundle of Xcode with its coverage as an
   artifact; no gate checks it yet.

### 9.3 Commands

- If several JDKs are installed, `JAVA_HOME` must point to a JDK ≥ 17
  (e.g. Android Studio's bundled JBR) before running the Gradle commands.
- Both apps need the InCL library first (D-56): `make android-library` and
  `make ios-library` fetch its newest state. The other targets of the Makefile
  do that by themselves.
 - Android: `cd android && ./gradlew test jacocoTestReport jacocoCoverageGate`
   (reports under `app/build/reports/jacoco/jacocoTestReport/`; the gate
   enforces the numbers of §9.2).
- iOS:
  `xcodebuild -project ios/DigitaleBarrierefreiheit.xcodeproj -scheme DigitaleBarrierefreiheit -destination 'platform=iOS Simulator,name=iPhone 17' -enableCodeCoverage YES test`
- `ci.yml` keeps what the Android build has downloaded for the next runs of the
  same branch (`actions/cache`), also when a run fails. Maven Central sometimes
  refuses the shared computers of GitHub because of too many requests (error
  429). The next run then only needs what is still missing. The workflows that
  build releases do not use these files and download everything anew.
- `ci.yml` also runs all tests of the iOS app on iOS 18.6 with Xcode 26.3
  (D-63), because the app looks and behaves differently before iOS 26.
- The workflows switch the system log off for the tests of the iOS app
  (`TEST_RUNNER_OS_ACTIVITY_MODE=disable`), and the UI tests hand this on to
  the app. Otherwise, every search for an element writes up to 1,800 lines,
  and the app waits until Xcode has read them. About 17 minutes after its
  start, the simulator of iOS 27 is busy with its wallpapers for some
  minutes. A search then took longer than the 30 seconds that it may take.
- For the same reason, a UI test waits with `timeout: .patience` for
  everything that has to appear.
- The UI tests keep pictures of the most important screens
  (`keepPicture(of:)`) in the test results `ios-test-results` and
  `ios-18-test-results` of `ci.yml`, for everybody who judges the look. They
  wait until nothing on the screen moves any more, because the system shows a
  row paler for a moment after a tap.

## 10. Security and privacy

 - **The only network traffic in Release 1 is one public GET of the
   association's RSS feed** (D-21, FR-04). No analytics, no crash reporting,
   no third-party SDKs. Any addition of a network call or third-party SDK
   requires a human decision in §15 and a security-engineer review pass.
 - **The InCL libraries are the association's own code** (D-56). They send,
   load and store nothing. The one for iOS depends on no other package, the
   one for Android only on libraries of Android. Whoever can write to the
   `main` branches of `incl-android`, `incl-ios` and `design-system` changes
   this app, so these branches need the same protection as the one here.
 - **No personal data is collected or stored.** The only stored values are
   the appearance settings, the onboarding flag, the notification consent
   state (FR-06) and the cached feed document (D-24), all on-device.
- **Notifications:** the single runtime permission. Requested with a true
  purpose statement; never re-prompted aggressively; permanent denial gets a
  dignified explanation plus a path to the system settings. Store only the
  consent outcome, never user identifiers.
- **External links:** always explicit, always labeled with the destination,
  always opening the external browser (Android `ACTION_VIEW`, iOS
  `openURL`). No deep links, no webviews, no redirects the user cannot see.
  The mail address and the phone number of the association open the mail or
  phone app in the same way (D-51); the app itself sends nothing.
- **Store compliance:** Google Play data-safety form and Apple App Store
  privacy labels must both state „no data collected" for Release 1. Keep the
  code honest: anything that would require a different label is a blocker.
- **Secrets:** none exist in Release 1; none may be introduced into the
  repo (no API keys, no internal URLs).

## 11. Multi-perspective review protocol

**Process.** Before any feature or PR is considered finished, the working
agent performs a review pass in **each** of the 14 roles below and produces
a structured report (saved to `docs/reviews/YYYY-MM-DD-<feature>.md` for
Release 1 features):

```
Rolle: …
Befunde:
  - [Blocker|Major|Minor] … (Stelle, warum, Vorschlag)
Ergebnis: bestanden / bestanden mit Bedenken / nicht bestanden
```

**Gate rules.**

- The roles **Nutzer:in**, **Zugänglichkeits-Spezialist:in** and
  **UX-Designer:in** must explicitly *bestanden* for anything to merge.
- Any `Blocker` from any role must be fixed and re-reviewed.
- `Major` findings need a documented justification (decision in §15) or a
  fix.
- The report is part of the commit history; no silent reviews.

**The 14 roles and their focus.**

1. **Nutzer:in mit Sehbeeinträchtigung** — experiences the flow as a
   low-vision / screen-reader user: „Could I do this with my eyes closed?"
2. **Zugänglichkeits-Spezialist:in** — WCAG 2.2 AA mapping,
   VoiceOver/TalkBack announcements, touch targets, high-contrast variant,
   focus management.
3. **Anforderungsingenieur:in** — traceability: every shipped behavior maps
   to an FR, every AC has a test; nothing shipped that was not required.
4. **Qualitätsingenieur:in** — coverage gates, edge cases (system settings
   change live, onboarding interrupted, storage full, permission denied),
   flakiness.
5. **Sicherheitsingenieur:in** — permissions, data flows, external links,
   store policies, supply chain (dependency versions).
6. **Architekt:in** — layering, dependency direction, single responsibility,
   seam design (will Release 2 fit without surgery?).
7. **Softwareentwickler:in** — naming, doc comments, no inline comments,
   nesting depth, function size, language rules.
8. **Site-Reliability-Engineer** — build & release pipeline, crash safety
   (no unhandled paths), store requirements (Play/App Store minimums),
   upgrade path for later releases.
9. **iOS-Spezialist:in** — HIG conformance, Dynamic Type, safe areas,
   VoiceOver API usage, launch screen, App Store asset correctness.
10. **Android-Spezialist:in** — Material 3, splash guidelines, TalkBack,
    minSdk coverage, adaptive icons, Play Console data-safety.
11. **Cloud-Spezialist:in** — Release 1: none applicable (no cloud);
    Release 2 readiness: where will RSS fetching live, what is the push
    path (FCM/APNs + provider), what does that add to the privacy labels?
12. **UX-Designer:in** — flow quality, German copy (simple language),
    consistency between the two platforms' features, visual CI fidelity.
13. **Psycholog:in** — cognitive load (one decision per screen), honest
    consent wording, no dark patterns, no guilt, clear reversibility.
14. **Jurist:in** — GDPR (no data — keep it true), imprint reachable via
    FR-05 links, BFSG context, consent wording for notifications, no
    unlawful data transfer by design.

## 12. Release and distribution

- **Versioning:** marketing version `1.0.0` (Android `versionName` +
  `versionCode 1`; iOS `MARKETING_VERSION 1.0.0` + `CURRENT_PROJECT_VERSION
  1`). Bump minor for new user-visible features, patch for fixes.
- **Bundle identifiers:** Android `org.digitale_barrierefreiheit.mobile.app`;
  iOS `org.digitale-barrierefreiheit.mobile.app` (decisions D-30 and D-33 —
  both IDs registered in their stores; Android package names follow Java
  identifier rules, so the Android ID uses underscores where the iOS bundle
  ID uses dashes).
- **Builds:** Release builds use the same code as Debug; no
  Debug-only feature flags that change behavior. R8/optimization stays
  off in Release 1 (app is small); enable after profiling.
- **Branching model and CI/CD pipelines** (decision D-29):
  - Feature branches: `ci.yml` checks quality — build, tests, code analysis
    (Android Lint, SwiftLint) and the coverage gate. The iOS app is tested
    twice, on the newest iOS and on iOS 18 (D-63).
  - `dev`: `dev-snapshot.yml` re-runs the checks and builds a testable
    snapshot — Android development APK (artifact) and iOS TestFlight
    build (signed with the distribution certificate, uploaded to App Store
    Connect via the `dev` environment secrets).
  - `main`: `release-distribution.yml` re-runs the checks and builds the
    distribution artifacts — signed release AAB (Play upload when the main
    environment carries the Play secrets) and the App Store build
    (upload to App Store Connect; the store release itself stays a manual
    step in App Store Connect).
  - Both special branches are protected: no direct pushes, changes only
    via pull requests, required status checks (`android`, `ios`); merges
    to `main` additionally require one approving review.
- **Store credentials** live exclusively as branch-environment secrets
  (decision D-31): the `dev` environment carries
  `DEVELOPMENT_CERTIFICATE_P12`, `DISTRIBUTION_CERTIFICATE_P12` and the
  App Store Connect API key secrets; the `main` environment carries
  `DISTRIBUTION_CERTIFICATE_P12`, the App Store Connect API key secrets and
  the Android upload keystore
  (`ANDROID_UPLOAD_KEYSTORE`, `ANDROID_UPLOAD_KEYSTORE_PASSWORD`,
  `ANDROID_UPLOAD_KEY_ALIAS`, `ANDROID_UPLOAD_KEY_PASSWORD`). The Google
  Play upload authenticates through Workload Identity Federation — no
  service-account key file is stored anywhere (decision D-35). File-based
  secrets are stored base64-encoded; the workflows decode them at runtime.
  A TestFlight build requires the distribution certificate (Apple
  requirement), which is why it exists in both environments; the App Store
  release build is produced from `main`. The workflows write the settings for
  signing into `ios/Configuration/SigningOverride.xcconfig`, which git ignores
  (D-62).
- **Store assets** (icons, screenshots, description in German) are prepared
  during the implementation phase per §4; the CI workflows must stay green
  for both platforms.
- **Review reports** for Release 1 live in `docs/reviews/`.

## 13. Roadmap (after Release 1)

- **Release 2:** real RSS news feed (`NewsRepository` implementation,
  network call, update state, offline fallback to last fetch), real push
  notifications (FCM / APNs + a small push provider — cloud-specialist and
  lawyer review of the new data flow required, privacy labels updated).
- **Backlog ideas:** association membership area, event calendar,
  accessibility self-check tool for websites, more news categories,
  multi-language (Austria/Switzerland spellings).
- Nothing from the roadmap may leak into Release 1 unless a decision in §15
  says so.

## 14. Repository layout

```
dbf-app/
├── AGENTS.md                      ← this file (binding for all agents)
├── README.md                      ← human entry point
├── Makefile                       ← build, test and run targets for both platforms
├── .gitignore
├── assets/
│   └── logo.svg                   ← logo of the app
├── docs/
│   ├── news-sources.md            ← provenance of the static Release 1 news
│   └── reviews/                   ← multi-perspective review reports
├── .github/workflows/
│   ├── ci.yml                     ← feature branches + PRs: build, test, analyze, coverage gate
│   ├── dev-snapshot.yml           ← dev: checks + Android dev APK + iOS TestFlight build
│   └── release-distribution.yml   ← main: checks + release AAB + App Store build
├── android/                       ← native Android sub-project (Kotlin/Compose)
│   ├── settings.gradle.kts, build.gradle.kts, gradle.properties, gradlew …
│   ├── app/                       ← single app module, package
│   │   └── src/{main,test,androidTest}/kotlin/org/digitale_barrierefreiheit/mobile/app/
│   ├── ci/                        ← play-client.js: Google Play Developer API client for
│   │                                the Workload-Identity-Federation release upload (D-35)
│   ├── scripts/                   ← update-library.sh: fetches and builds the newest InCL
│   │                                library (D-56)
│   └── libraries/                 ← what that script has fetched and built; ignored by git
└── ios/                           ← native iOS sub-project (Swift/SwiftUI)
    ├── DigitaleBarrierefreiheit.xcodeproj
    ├── DigitaleBarrierefreiheit/          ← App · Core · Domain · Data · Presentation · Resources
    ├── DigitaleBarrierefreiheitTests/
    ├── DigitaleBarrierefreiheitUITests/
    ├── Configuration/                     ← Signing.xcconfig: how the app is signed (D-62)
    ├── ci/                                ← asc-client.js: App Store Connect REST client
    │                                        for CI signing and build upload (D-32)
    └── scripts/                           ← find-simulator.sh: picks an installed simulator
                                             for the iOS targets of the Makefile;
                                             update-library.sh: lets the next build take the
                                             newest InCL library (D-56)
```

## 15. Decision log

| ID | Date | Decision | Rationale |
|---|---|---|---|
| D-01 | 2026-11-21 | Settings scope: appearance + app-info + outbound links to the association website (Verein & Rechtliches, Wissenswertes, Mitglied werden); **no in-app legal pages** | lawyer perspective: the imprint is reachable via a clearly labeled link to the official site; the website stays the single source of legal truth (human decision) |
| D-02 | 2026-11-21 | News originals open in the external browser, no in-app WebView | screen-reader quality, security, store simplicity |
| D-03 | 2026-11-21 | Bundle/package ID `de.digitalebarrierefreiheit.app`, app name „Digitale Barrierefreiheit" | no abbreviations, domain-structured, parity across platforms |
| D-04 | 2026-11-21 | Android `minSdk 24`, `compileSdk`/`targetSdk 35`; iOS minimum deployment 17.0 | audience reach vs. modern accessibility APIs |
| D-05 | 2026-11-21 | Code identifiers in English, all UI strings in German | industry standard, tooling compatibility; audience language stays German |
| D-06 | 2026-11-21 | Manual composition root (`AppDependencies`), no DI framework | small app surface, explicit dependency graph, trivially testable; Hilt's overhead not justified in Release 1 |
| D-07 | 2026-11-21 | Splash: Android shows subtle progress via official splash API; iOS launch screen without progress | Google's API supports it, Apple HIG discourages non-functional progress |
| D-08 | 2026-11-21 | Onboarding is always skippable („Überspringen") | accessibility: no forced gate; psychology: no pressure; state stays consistent |
| D-09 | 2026-11-21 | Test stack: Android JUnit 5 + Turbine + Robolectric + JaCoCo; iOS Swift Testing + XCUITest | modern, maintained, coverage tooling available |
| D-10 | 2026-11-21 | Static news content for Release 1 with documented provenance in `docs/news-sources.md` | requirement; RSS explicitly deferred to Release 2 |
| D-11 | 2026-11-21 | `compileSdk`/`targetSdk` raised from 35 to 37 (minSdk stays 24) | Material3 1.5.0 (Compose BOM 2026.11.01) requires compileSdk ≥ 37 per AAR metadata |
| D-12 | 2026-11-22 | Android splash screen installed via a 5-line Java interop bridge (`SplashBridge.install(activity)`) instead of calling `Activity.installSplashScreen()` from Kotlin | the toolchain (AGP 9.5.2 embedded Kotlin compiler, 2.3.x–2.4.x) fails to resolve Kotlin **companion extension functions** ("Unresolved reference 'installSplashScreen'"; reproducible with a minimal companion extension, verified across compiler versions), while the `@JvmStatic` static bridge on `SplashScreen` compiles fine from Java; keeps the official `core-splashscreen` API per FR-01 |
| D-13 | 2026-11-22 | Compose 1.13.0 API alignment: `Alignment` imported from `androidx.compose.ui` (moved out of `androidx.compose.ui.graphics`), centering via companion values (e.g. `Alignment.CenterHorizontally`) | verified against the resolved 1.13.0 artifacts (`Column`'s parameter type is `androidx.compose.ui.Alignment$Horizontal`) |
| D-14 | 2026-11-22 | DataStore Preferences 1.3.0: repository uses `PreferenceDataStoreFactory.create { file }` from `datastore-preferences-core` | the legacy `preferencesDataStoreFactory` object was removed in 1.3.0 (only the `Context.preferencesDataStore` delegate and the `core` factory remain); keeps the custom file path |
| D-15 | 2026-11-22 | iOS UI-test target configured with **only** `TEST_TARGET_NAME = DigitaleBarrierefreiheit` (no `TEST_HOST` / `USES_XCTRUNNER = NO`) | without `TEST_TARGET_NAME` the xcodebuild CLI test action fails with "No target application path specified"; `USES_XCTRUNNER = NO` injects the test bundle into the app's `PlugIns/` folder, where amfid kills the app on signature validation → "Restarting after unexpected exit"; separate-process XCUITest (the default) works |
| D-16 | 2026-11-22 | `Localizable.xcstrings` file reference uses `lastKnownFileType = json.xcstrings` | with `text.json` Xcode copied the catalog verbatim into the app bundle instead of compiling it into `de.lproj/Localizable.strings`, so `Text("app_name")` rendered the raw key and localization failed |
| D-17 | 2026-11-22 | Android coverage report generated by a `JavaExec` task running the JaCoCo CLI (`org.jacoco:org.jacoco.cli:0.8.16`, main class `org.jacoco.cli.internal.Main`) instead of the Gradle `JacocoReport` task type | in Gradle 9.9 the built-in JaCoCo plugin's classes are not visible to the project build script (classloader isolation → "Unresolved reference 'JacocoReport'"); the previous `jacocoTestReport` task was an empty aggregation, so no report was ever produced; CLI report lands at `app/build/reports/jacoco/jacocoTestReport/` (HTML + XML), the CI artifact path; AGP 9 (built-in Kotlin compiler) places Kotlin classes under `intermediates/built_in_kotlinc/` |
| D-18 | 2026-11-23 | iOS localization under Xcode 27.2/Swift 6.4: `String(localized:)` only accepts **literals** (or `String.LocalizationValue`, verified to do catalog lookup at runtime); dynamic keys use `String(localized: String.LocalizationValue(runtimeKey))`; formatted strings use `String(format: String(localized: "key"), args…)` with `%1$d`/`%@` placeholders; there is **no** `Text("key", args…)` format initializer — the formatted string is built first, then passed to `Text(_:)` | the new SDK removed the legacy String-based overloads: `String(localized: runtimeString)`, `String(localized: localizedName)`, `Text("key", arg)` and `#expect(cond, "…\(x)…")` (interpolated `Comment`) all fail to compile; verified via `swiftc -typecheck` probes and a runtime bundle-lookup probe; `LocalizationTests` pins the runtime lookup semantics in CI |
| D-19 | 2026-11-23 | Deterministic UI-test state reset via launch argument `--reset-persisted-state`, handled in `UserDefaultsAppearanceSettingsRepository.resetPersistedStateIfRequested()` (called from `AppDependencies.init()` before any state is loaded) | XCUITest state must be reset per test (FR-02 AC-02a flows); the argument is only settable by the test runner through `XCUIApplication.launchArguments`, so no user interaction can trigger the reset; the app's option rows additionally mirror the Android semantics (selection state appended to the accessibility label, `selected`/`isSelected` trait), because SwiftUI `.accessibilityValue` on buttons is not exposed to XCUITest (`accessibilityValue` reads nil) while labels are |
| D-20 | 2026-11-23 | Android coverage report (`jacocoTestReport`) measures **production classes only** (`intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes` + `intermediates/javac/debug`); the previous configuration also scanned the `debugUnitTest` tree, so test classes were reported as covered production code. Additionally: Robolectric test execution is **not captured** by the JaCoCo agent (the Robolectric sandbox classloader re-loads app classes and strips the agent's instrumentation — probed 23.11.2026: pure-JVM tests are captured, Robolectric tests are not, and `@Config(instrumentedPackages = [])` does not change this). Measured unit-test line coverage after the fix: domain 91.2 %, data 66.4 %, presentation 16.1 %, overall 30.6 % — the §9.2 gates (data/presentation/overall) are therefore **not verifiable** in the unit-test regime until the measurement is fixed (options: JaCoCo offline instrumentation for Robolectric, more pure-JVM tests, or an on-device coverage pipeline; decision required) | the previous report was inflated and misleading (test classes counted as production); the Robolectric+JaCoCo gap is structural in the current setup; §9.2 stays in force and the gap is documented per §11 in `docs/reviews/2026-11-23-simulator-workflows-onboarding-reflection-news-links.md` |
| D-21 | 2026-11-23 | News content (FR-04) is delivered from the association's RSS feed `https://news.api.digitale-barrierefreiheit.org/rss` (simple-news-feed server, owned by the association); the static `StaticNewsArticleProvider` is removed on both platforms. The 10 previously static entries were imported into the feed via the feed server's API on 23.11.2026; entries with an unresolvable original (B5, see `docs/news-sources.md`) are stored **without a link** and the app shows the „nicht verlinkt“ note. An unreachable, unreadable or empty feed maps to a typed `NewsLoadError` (list offers a retry); the list row teaser is derived from the feed body. The app sends no data — it only fetches the public feed; §10 stays true (no personal data, no analytics, no third-party SDK) | human decision (task instruction, 23.11.2026): the live feed is the single source of truth, so the association can publish news without an app update; provenance stays documented in `docs/news-sources.md` |
| D-22 | 2026-11-23 | During onboarding, the in-memory appearance **draft** is the theme source of truth for the whole app UI (not only a preview card); after onboarding, the persisted settings are. Implemented in `RootView` (iOS) / `OnboardingScreen` (Android) via a phase-dependent theme resolution (FR-02, FR-05) | live reaction makes every selection immediately perceivable across the full UI (AC-05 generalized); the separate preview card and its strings were removed as redundant |
 | D-23 | 2026-11-23 | iOS `BrandThemeModifier` additionally applies `.preferredColorScheme(...)` (root-level, derived from the same settings as the theme tokens), so the window background, status bar and system chrome follow the app's theme — no iOS screen paints its own background. The decision lives as the testable `BrandTheme.windowColorScheme(for:systemColorScheme:)` static in Core (theme-variant logic stays in one type), pinned by `BrandThemeTests` (FR-02, FR-07, D-22) | bug fix: with D-22 the onboarding draft switched the themed content (light text) while the window stayed on the system scheme (light background), because only the SwiftUI environment `colorScheme` was overridden, not the window appearance; the same latent gap existed on the main screens for any theme/system mismatch (e.g. „Hell" on a dark-mode device); Android is unaffected — Material 3 `Scaffold` paints the mapped `background` token |
 | D-24 | 2026-11-24 | Offline feed cache (FR-04): the last successfully fetched feed document is persisted on-device (Android: `DataStoreNewsContentCache`, iOS: `UserDefaultsNewsContentCache`) behind the `NewsContentCache` domain interface. When the feed is unreachable, or the fresh fetch is empty or unreadable, the cached document is used and the list notes that it shows the last known state; the cache is seeded after every successful fetch | review finding M4: without a cache the news list is empty offline; with it the app stays usable offline and honest about staleness; §10 stays true (cached content is the association's own feed document, no personal data) |
 | D-25 | 2026-11-24 | Android CI coverage gate `jacocoCoverageGate`: enforces `domain ≥ 90 %`, `core ≥ 70 %` and an overall regression floor `≥ 20 %`; reports the §9.2 targets for `data`, `presentation` and overall as warnings without failing the build. iOS: the xcodebuild result bundle (with coverage) is uploaded as a CI artifact | review finding M14 + D-20: in the unit-test regime only pure-JVM test execution is captured by JaCoCo, while data/presentation are dominated by Robolectric tests, so the full §9.2 targets are not measurable today; the gate enforces what CI can actually measure to prevent silent regressions, §9.2 stays the goal until the measurement regime is fixed (decision required: offline instrumentation or on-device coverage) |
 | D-26 | 2026-11-24 | Landscape orientation stays enabled on both platforms; usability in landscape is verified by `AccessibilityUITests` (iOS) and the Compose layout tests (Android) | review finding M16: disabling landscape would be a UX regression for users who rotate their device; accessibility in both orientations is tested instead |
 | D-27 | 2026-11-24 | `surfaceBlack` (`#000000`) added as a brand token; the high-contrast dark variant uses it as surface on both platforms | review finding M18: the high-contrast dark surface `surfaceDark` (`#151210`) is a warm near-black; pure black gives the strongest possible background (white on it 21:1) for the low-vision audience of the high-contrast variant; token added to §4.1 and pinned by the contrast specification |
 | D-28 | 2026-11-24 | The normal dark variant uses `brandMagentaDeep` as primary accent with `surfaceLight` on it (both platforms), not `brandMagenta` | review finding M19: white on `brandMagenta` is 4.1:1, below the 4.5:1 gate for button content; white on `brandMagentaDeep` reaches 7.4:1 while keeping the brand hue; the pair is pinned by the contrast specification |
 | D-29 | 2026-11-25 | Branching model with three CI pipelines: feature branches run `ci.yml` (build, tests, code analysis, coverage gate); `dev` runs `dev-snapshot.yml` (checks + Android development APK + iOS TestFlight build); `main` runs `release-distribution.yml` (checks + signed release AAB + App Store build). Both `dev` and `main` are protected: no direct pushes, PR-only, required status checks (`android`, `ios`); merges to `main` require one approving review. Store-credential steps activate conditionally only when the corresponding environment secrets are present | human decision (25.11.2026): release integrity — store artifacts are always built from verified code; conditional credential steps keep the pipelines green before all store credentials exist |
 | D-30 | 2026-11-25 | iOS bundle identifier changed from `de.digitalebarrierefreiheit.app` to `org.digitale-barrierefreiheit.mobile.app` (supersedes D-03 for iOS); Android keeps `de.digitalebarrierefreiheit.app` | the App Store Connect app is registered under `org.digitale-barrierefreiheit.mobile.app` (human decision, 25.11.2026); automatic provisioning in CI can only create profiles for the registered ID |
 | D-31 | 2026-11-25 | Store credentials are branch-environment secrets: environment `dev` carries `DEVELOPMENT_CERTIFICATE_P12`, `DISTRIBUTION_CERTIFICATE_P12` and the App Store Connect API key secrets; environment `main` carries `DISTRIBUTION_CERTIFICATE_P12`, the App Store Connect API key secrets and (once created) the Android upload keystore + Google Play service-account secrets. File-based secrets are stored base64-encoded and decoded at runtime | the TestFlight build on `dev` requires the distribution certificate (Apple requirement: App Store Connect only accepts distribution-signed builds), so it lives in both environments; a development-signed TestFlight upload is not possible, hence `DEVELOPMENT_CERTIFICATE_P12` in `dev` stays available for development-profile exports without ever reaching App Store Connect; `DISTRIBUTION_CERTIFICATE_P12` never leaves the two branch environments |
  | D-32 | 2026-11-25 | iOS CI signing uses **manual signing** plus App Store Connect REST API uploads: `ios/ci/asc-client.js` (zero-dependency Node.js) resolves the app, finds or creates the App Store provisioning profile, installs it into the Xcode provisioning profiles directory, and uploads the exported IPA via `POST /v1/builds` + the presigned upload URL, polling until the build finishes processing; the workflows archive with `CODE_SIGN_STYLE=Manual` + the environment keychain distribution certificate and export with `uploadToAppStore=false` | automatic signing (`-allowProvisioningUpdates`) requires an Apple ID account inside Xcode, which headless GitHub runners cannot provide (failed with „No Accounts"/„No profiles" on 25.11.2026); the REST API works with only the existing admin API key (no new credentials, no third-party tooling, §10 stays true — the only network calls are to Apple's App Store Connect API) |
  | D-33 | 2026-11-25 | Android namespace and application ID changed from `de.digitalebarrierefreiheit.app` to `org.digitale_barrierefreiheit.mobile.app` (Kotlin/Java package `org.digitale_barrierefreiheit.mobile.app`, source tree `org/digitale_barrierefreiheit/mobile/app/`); supersedes D-03 for Android. The association's domain is `digitale-barrierefreiheit.org`, so the old country-prefixed `de.digitalebarrierefreiheit` namespace no longer appears in any identifier on either platform | human decision (25.11.2026): brand consistency — both platforms now use the domain-derived identifier; Android package names follow Java identifier rules, so the Android ID uses underscores (AAPT rejects dashes) while the iOS bundle ID keeps the dashes from the domain; the Google Play app must be registered under `org.digitale_barrierefreiheit.mobile.app` before the first AAB upload |
 | D-34 | 2026-12-03 | Distribution signing on GitHub-hosted runners (iOS jobs of `dev-snapshot` and `release-distribution`) imports the certificates into a dedicated throwaway keychain with the key partition list `apple-tool:,apple:,codesign:` and a 2-hour unlock timeout, and verifies the identities with `security find-identity` before archiving | three consecutive archive runs (03.12.2026, main and dev) failed identically: the build finished in ~20 s, then the final app-level `codesign --force --sign …` invocation with the imported Apple Distribution identity hung silently until the 45-minute job timeout; on the macOS 26 arm64 runner images `codesign` blocks on a keychain-access prompt that never appears when the key's partition list lacks the `codesign:` entry (ad-hoc test signing in the same runs worked); the dedicated unlocked keychain with the full partition list is the established CI pattern and removes the prompt path entirely |
  | D-35 | 2026-12-03 | The Android release upload runs through Workload Identity Federation: the `release-distribution` workflow fetches the GitHub OIDC token (`id-token: write`), and the zero-dependency `android/ci/play-client.js` exchanges it via the Security Token Service for a short-lived access token (GCP project `chrome-sensor-516611-e0`, pool `github-actions`, provider `github-actions-dbf-app`, restricted to this repository by an attribute condition) and uploads the AAB through the Play Developer API v3 to the internal track as an in-progress release with German release notes; no service-account key file is stored anywhere (supersedes the service-account part of D-31); the version code is passed from CI as the run number (`-PciVersionCode`) because Play requires strictly increasing version codes | human decision (03.12.2026): federated identity instead of a JSON service-account secret — the credential's lifetime is a one-hour token instead of a long-lived key, and the Play authorization itself stays on the Play Console side (service account added as an app user there) |
   | D-36 | 2026-12-03 | The WIF token flow of D-35 is two-hop: the provider `github-actions-dbf-app` maps `google.subject=assertion.sub` plus the `repository`/`repository_owner` attributes, restricted by the attribute condition `attribute.repository == 'digitale-barrierefreiheit/mobile-app'`; the STS exchange (scope `cloud-platform`) yields a token of the federation principal, from which `play-client.js` generates the upload token via `iamcredentials.generateAccessToken` for the service account `dbf-googleplay-ci@chrome-sensor-516611-e0.iam.gserviceaccount.com` (scope `androidpublisher`, 3600 s); the pool is bound to that service account with `roles/iam.workloadIdentityUser` (member `principalSet://iam.googleapis.com/projects/527145143196/locations/global/workloadIdentityPools/github-actions/*`); the pipeline requests the GitHub OIDC token with `audience=projects/527145143196/locations/global/workloadIdentityPools/github-actions/providers/github-actions-dbf-app` | the one-hop design of D-35 is impossible as specified: `google.access_token_impersonation` is not a mappable provider attribute (IAM API reference), and a federation principal has no e-mail address, so it cannot be registered as a user in the Google Play Console — the Play Developer API only accepts app users (Google accounts or service accounts); two-hop via the IAM Credentials API is the documented standard (identical flow as `google-github-actions/auth`); GitHub's default token audience is the repository owner URL, which GCP rejects without `allowedAudiences`, so the pipeline must request the provider resource name explicitly |
  | D-37 | 2026-12-04 | The internal-track release uploaded by `release-distribution` uses the status `completed` instead of the `inProgress` status named in D-35; the Play API rejects `inProgress` releases without a staged-rollout fraction (`userFraction`, 0 < fraction < 1) with `400: IN_PROGRESS release must have fraction`, and a fraction below 100 % would keep the build from part of the internal testers | main release run 47438209479 (04.12.2026) failed exactly that way after the tracks endpoint and release-note schema were aligned (PR #16–#19); `completed` is the standard state for an internal-track release — the build is immediately available to all internal testers, which is the purpose of the track; each pipeline run still creates a fresh release with a strictly increasing version code, so nothing is re-released by accident |
  | D-38 | 2026-12-05 | The iOS build number is no longer stamped from the workflow's own `run_number` (as introduced in PR #18); both pipelines that share the one App Store Connect app (`dev-snapshot` and `release-distribution`) now determine the build number from App Store Connect itself: the new `asc-client.js next-build-number` subcommand queries `GET /v1/builds`, takes the highest existing build number and returns it plus one, and the workflows stamp that value into `CURRENT_PROJECT_VERSION` at archive time and pass it to `upload-build`. Additionally, `waitForBuildCompletion` now matches builds by the `version` attribute of the `/v1/builds` resource; it previously compared `cfBundleVersion`, which only exists on the `buildUploads` creation payload, so the processing poll could never find the uploaded build and always ran until the timeout | the `run_number` counters of the two workflows run independently (on 05.12.2026 `release-distribution` was at run 18 while `dev-snapshot` was at run 4), so the next `dev` run would have stamped build number 5 for an app whose highest build was 18 and failed with `409 ENTITY_ERROR.ATTRIBUTE.INVALID.DUPLICATE`; querying the shared app for its actual highest build number is the only counter that is unique for both pipelines; the attribute fix was verified against a live `GET /v1/builds` response (the build object carries the build number in `version`) |
  | D-39 | 2026-12-05 | The Android toolchain is raised to the newest stable versions: Kotlin 2.4.21 → 2.5.0 (the `org.jetbrains.kotlin.plugin.compose` compiler plugin and the `kotlin-test-junit5` test dependency are pinned to the same Kotlin version), Compose BOM 2026.11.01 → 2026.12.00, and the Gradle wrapper 9.9.2 → 9.9.3. AGP stays at 9.5.2 (the newest stable; 9.6.0 is still `alpha`) and `compileSdk`/`targetSdk` stay at 37 (the newest stable platform) | human decision (05.12.2026): always run the newest stable SDK, frameworks and libraries; verified locally with the full CI command (`lintDebug test jacocoTestReport jacocoCoverageGate`, JBR 25) — build succeeds, 130 tests pass, 0 lint errors/warnings, coverage gate passes (domain 93.2 %, core 73.4 %, overall 23.1 %). Compose BOM 2026.12.00 deprecates the v1 Compose test rule (`createAndroidComposeRule`) in favor of the v2 API — tracked as a follow-up migration, not a blocker |
  | D-40 | 2026-12-05 | Dependabot is configured (`.github/dependabot.yml`) to open weekly pull requests for (a) the Gradle ecosystem under `/android` (dependency and plugin versions) and (b) GitHub Actions under `/`. There is no SPM ecosystem to track (the iOS app uses no `Package.resolved` packages) and the CI Node scripts (`asc-client.js`, `play-client.js`) are dependency-free, so no further ecosystems are configured | human decision (05.12.2026): keep dependencies and CI actions current with the newest stable versions automatically; Dependabot only opens pull requests, and each one must pass the full CI pipeline and human review before it can merge, so the §12 human-in-the-loop is preserved |
   | D-41 | 2026-12-05 | The iOS CI jobs (the `ios` jobs in `ci.yml`, `dev-snapshot.yml` and `release-distribution.yml`) run on GitHub's dedicated `xcode-27` runner image instead of `macos-latest`, so the app is built with Xcode 27 and the iOS 27 SDK. This clears Apple's ITMS-90725 warning (the app was built with the iOS 26.5 SDK) and satisfies the requirement that, from April 2027, apps must be built with the latest SDK. The `xcode-27` image (GA since 2026-10-15) is based on macOS 27 with Xcode 27 as the default and ships the iOS 27 SDK and simulator runtime | human decision (05.12.2026): always build with the newest SDK; `macos-latest` (`macos-26`) does not include Xcode 27 — under GitHub's one-major-Xcode-per-image model its newest Xcode stays 26.x, so `setup-xcode`/`xcode-select` cannot reach 27; the dedicated `xcode-27` image is the only way to obtain Xcode 27 on a GitHub-hosted runner, and it is GA and standard-size (no `xlarge`, no third-party action, no large download). When a newer major Xcode ships this label must be bumped (e.g. `xcode-28`); the CI log shows the Xcode version in use |
  | D-42 | 2026-12-05 | Pull-to-refresh on the news list on both platforms (FR-04 extension): Android uses the Material 3 `PullToRefreshBox` in `NewsListView` with the indicator driven by the view model state (`NewsListUiState.isContentRefreshing`), so it stays visible until the refresh finishes independent of the gesture; iOS uses the native `.refreshable` on the news `List`. A refresh re-loads through the `NewsRepository` seam (fresh feed with the D-24 cache fallback) while the loaded list stays visible; a failed refresh keeps the content and reports `hasRefreshFailed`, which both platforms announce to the screen reader („Die Nachrichten konnten nicht aktualisiert werden.“). Refreshes are ignored while the initial load or another refresh is in flight or when no content is loaded; the gesture is disabled while a refresh runs. | human decision (05.12.2026): the news list needs the platform-native reload behavior — pulling down at the top refreshes the content and shows a progress indicator while it runs; a refresh never removes the loaded content, and the outcome is perceivable by a screen reader user (FR-07) |
   | D-43 | 2026-12-07 | The iOS UI test `NewsFlowUITests` locates the news detail's original link by its accessibility label (`descendants(matching: .any)` + `label BEGINSWITH`) instead of by element type: the iOS 27 SDK renumbered the `XCUIElementType` enum and exposes a SwiftUI `Link` as the new `XCUIElementTypeLink` instead of as a button, so the former `application.buttons` query found nothing on iOS 27 simulators (demonstrated by an accessibility dump, 07.12.2026, iOS 27.2, iPhone 17 simulator) | both detail tests failed in the first `xcode-27` CI runs (D-41) while the identical app code stayed green on iOS 26.5; the dump showed the link present in the accessibility tree with its full label („Original öffnen: …") as element type `XCUIElementTypeLink`, while e.g. tab-bar buttons are `XCUIElementTypeButton`; the label-based lookup works on both runtimes and stays stable against future element-type re-mappings; the app's own accessibility improves on iOS 27 (the link gets link semantics for VoiceOver) |
| D-44 | 2026-12-23 | The settings for light and dark mode and for the text size stay on both platforms, and the app stores them itself. The chosen text size **adds to the text size of the device** on both: Android multiplies the scale of the device and lets headings grow less than running text, as the device does; iOS counts steps of `DynamicTypeSize` from the size of the device (Klein −1, Normal 0, Groß +1, „Sehr groß" +2, „Extra groß" +3), at most up to the largest size. This replaces the fixed iOS sizes of §4.3 | human decision (23.12.2026): both settings are wanted on both platforms, and the systems have no place where an app could store its own text size. With the fixed iOS sizes, a person who had set very large text on the iPhone got *smaller* text by choosing „Extra groß" |
| D-45 | 2026-12-23 | The app moves to the association's own libraries (`incl-android`, `incl-ios`) and to its design system, always in their latest state without a fixed version; the app code follows their changes. The minimum versions become Android 8 (API 26) and iOS 18. A third area „Verein" takes the contact, the links to the website and the membership form. The navigation uses the symbols `news`, `association` and `settings` of the design system, and headings are hyphenated automatically. What the app needs and the design system does not have yet (list rows, the frame of an app with its bars, refreshing, an animated loading indicator) is told to the design system as a need, never as a design; until then the app keeps the components of the platforms | human decisions (23.12.2026) for the work that follows; the accessibility fixes of this date (D-46 to D-53) do not depend on them and still support Android 7 and iOS 17 |
| D-46 | 2026-12-23 | Going back on Android leads from an open article to the list and from a step of the onboarding to the one before; the app only closes from its first screen. The news list keeps its position while an article is open. iOS needed no change: `NavigationStack` leads back to the list and keeps its position, and the onboarding has the button „Zurück" | accessibility work approved on 23.12.2026: going back from an article closed the whole app. For many people the back gesture or button is the only way back that they know, and a screen reader starts from the top again after a restart |
| D-47 | 2026-12-23 | The news list can be refreshed without a gesture, with the button „Aktualisieren" beside the title (refines D-42; pulling stays). One message above the news says in visible and spoken words what is happening: they load, could not be loaded, are being refreshed, have been refreshed, or are the last known ones (D-24). When a person has asked for the refresh, the message about the progress stays for at least 500 ms. On iOS, the button stands above the list instead of in the bar when the device uses an accessibility text size | accessibility work approved on 23.12.2026: people who use a screen reader, a switch or their voice can hardly pull a list down. Without a connection an attempt fails after a few milliseconds; a message that vanishes at once can neither be seen nor heard, and the button would seem to do nothing. The letters in a bar of iOS hardly grow with the text size |
| D-48 | 2026-12-23 | Very large text: bars that would leave hardly any room for the content scroll with it (Android: when the window is lower than 480 dp, measured in the size of its text; iOS: in the onboarding with an accessibility text size or a compact height). Android has its own top bar instead of `TopAppBar`, whose title and action move below each other. After choosing a text size, the chosen option is scrolled back into view. The corners of the main buttons keep a radius of 28 instead of becoming rounder as the button grows. Web and mail addresses only break between their parts, through invisible characters that screen readers do not receive | accessibility work approved on 23.12.2026 (AC-02b, §7.2): the fixed bars hid the options of the onboarding, the bar of Material squeezed its title until two letters fitted on a line, round button ends cut off letters, and addresses were torn apart inside of words |
| D-49 | 2026-12-23 | Words, symbols and links that stand directly on a dark surface use `brandMagentaBright` (6.5:1 on `surfaceDark`, at least 4.8:1 on the rows of dark iOS lists). Filled buttons keep `brandMagentaDeep` with white on it (refines D-28). Both platforms carry it as a token of the theme. On Android, every color role of Material now gets a color of the palette | accessibility work approved on 23.12.2026: `brandMagentaDeep` only reaches 2.5:1 on `surfaceDark`, so „Überspringen" and „Zurück" were hardly readable in dark mode. Roles without a color of the palette showed the lavender tones of Material, against §2.2 |
| D-50 | 2026-12-23 | Android announces changes through live regions: the visible message itself is what the screen reader speaks. `announceForAccessibility` is not used any more. iOS announces with low priority, so that VoiceOver finishes what it is reading; only the failure of an action interrupts it | accessibility work approved on 23.12.2026: Android has deprecated announcements without a visible element since version 16, because they behave differently in each assistive technology; with a live region everybody gets the same information |
| D-51 | 2026-12-23 | The mail address and the phone number in the settings can be pressed: they open a new mail to the association or start a call. When a device has no app for an address, every link that leaves the app says so next to itself and names the address. The number is written with a hyphen before the extension (0911 477 94 24-0) | accessibility work approved on 23.12.2026: people had to remember or copy the address by hand, and a link that silently does nothing leaves them alone. An en dash between numbers means „bis" in German. The app itself still sends nothing, so §10 stays true |
| D-52 | 2026-12-23 | German is the language of the Android window on every device; a device that uses the German of Austria or Switzerland keeps it. The app bundle is not split by language | accessibility work approved on 23.12.2026: screen readers take the voice from the language of the window, so a device set to English read the German texts with an English voice. With a split, Google Play would leave out the German texts of the libraries on such a device |
| D-53 | 2026-12-23 | On Android 14 and later, the app uses the high-contrast variant as soon as the contrast of the device is above the standard, also when the setting changes while the app is open | accessibility work approved on 23.12.2026: §4.2 and §7.7 require it, iOS already did it, and Android ignored the setting |
| D-54 | 2026-12-23 | On Android, a ring of two lines surrounds the element that the keyboard has reached: a dark line with a yellow one around it, in the dark variants a yellow line with a dark one around it. This is the look that the association has decided for its design system, in colors of the palette of this app. The keyboard also stops at the title of each onboarding step and at the text of an article, from where the page keys scroll. Elements without a shape of their own reach a little into the margins, so the ring does not cover letters. iOS draws a ring of its own | accessibility work approved on 23.12.2026: the tint of Material only differs by 1.2:1 from the background, so people who use a keyboard could not see where they were (WCAG 2.2, 2.4.7 and 1.4.11), and a long article without a link could not be read to its end without a finger (2.1.1). Both only became visible on a virtual device |
| D-55 | 2026-12-23 | On Android, the window takes the color of the screen. Since Android 15, the bar with the three buttons of the system has the color of the window, as long as the app does not choose another one | accessibility work approved on 23.12.2026: with „Dunkel“, a light grey strip stayed below the dark screen. It can dazzle people who are sensitive to light, and the buttons of the system only had 3.6:1. These buttons are the way for people who find gestures hard |
| D-56 | 2026-12-23 | How the libraries of D-45 reach the app. **Android:** `android/scripts/update-library.sh` fetches the `main` branches of `incl-android` and `design-system` from GitHub and builds the library into `android/libraries/repository`; git ignores this folder. **iOS:** Xcode takes `incl-ios` from its `main` branch, and `ios/scripts/update-library.sh` writes the newest commit into the file `Package.resolved`, which git ignores as well. The Makefile and the workflows run this before every build. Without a connection, the app keeps the library it already has | human decision (23.12.2026): always the latest state, no fixed commit. The libraries have no release yet, so no package registry offers them. The log of every build names the commits, so a build that breaks can be traced to a change there. The price: code of three more repositories decides what this app does, and the Android library is built in the same job that signs the release and sends it to Google Play. Their `main` branches are not protected yet (open, see §10) |
| D-57 | 2026-12-23 | The minimum versions are now Android 8 (API 26) and iOS 18, as decided in D-45 (supersedes the ones of D-04). What only Android 7 needed is gone: the desugaring of Java, the launcher icons as PNG files and a special case for the language of the window. The iOS app needs Xcode 26 or newer | human decision (23.12.2026): the libraries need these versions |
| D-58 | 2026-12-23 | Both apps show the look of the design system. Its colors replace the palette of this app with its variants (supersedes D-27, D-28 and D-49). „Hoher Kontrast“ now shows the stronger colors that the design system has for everybody who wants more contrast, and „Normal“ leaves the contrast to the device; the app describes them as „Mit kräftigeren Farben und Linien“ and „Kontrast wie am Gerät eingestellt“. The dark background of „Hoher Kontrast“ is no longer pure black. The layout of the screens stays for now. D-53 to D-55 still hold, with the ring and the colors of the library | human decision (23.12.2026) to move to the design system (D-45). Its reason against pure black: light letters can blur there. The old description of „Hoher Kontrast“ („Flach, ohne Schatten, Verläufe und Effekte“) no longer said what changes, because no look has such effects any more |
| D-59 | 2026-12-23 | The typeface is Inter, in the text styles of the libraries (replaces the typefaces of the systems in §4.3). On Android, a word that is longer than its line goes on after a hyphen, in every text and at every text size, and no other word is divided (replaces the rule of D-44's time that running text is only divided from a scale of 1.75). On iOS, such words still break without a hyphen | the design system only allows automatic hyphens in headings of apps (its D-017). The app goes further for words that do not fit into a line at all, because Android would tear them apart between any two letters and without a hyphen („Benachrichti“ and „gungen“). The need is told to the design system. For iOS, the library is working on headings with hyphens; the app takes them with the next step |
| D-60 | 2026-12-23 | The app addresses people with „du“ instead of „Sie“, on both platforms and in every text. `AppTextsTest` (Android) and `AppTextsTests` (iOS) check it | human decision (23.12.2026) with the move to the design system: the association says „du“ everywhere, so the app and the website speak with one voice |
| D-61 | 2026-12-23 | The coverage gate for Android measures and enforces the numbers of §9.2 (supersedes D-25 and solves the problem of D-20). JaCoCo now also counts classes whose origin it does not know; those are all classes that Robolectric loads. The interface tests use the new test rule of Compose (`junit4.v2`), which was still open since D-39 | D-25 asked for this. The first real measurement showed that the root screen had no test; `RootScreenTest` now starts the whole app with stand-ins for the repositories. With the old test rule, parts of the library behaved differently from a device, such as its navigation |
| D-62 | 2026-12-23 | The signing settings of the iOS app stand in `ios/Configuration/Signing.xcconfig`. For TestFlight and the App Store, the workflows write theirs into `ios/Configuration/SigningOverride.xcconfig` beside it, which git ignores. Whoever tries the app on their own iPhone can name their developer team there. Only the build number stays on the command line of `xcodebuild` (refines D-32) | settings on the command line apply to every target, so they would also reach the resources of the InCL library. These cannot be signed with the profile of the app, and the archive would fail |
| D-63 | 2026-12-23 | All tests of the iOS app also run on iOS 18.6: a second iOS job in `ci.yml` builds the app with Xcode 26.3 on GitHub's runner `macos-15`. Everything that is released is still built and tested on `xcode-27` (D-41) | human decision (23.12.2026): the app supports iOS 18 and newer (D-57), but `xcode-27` has no simulator older than iOS 27, and the app looks and behaves differently before iOS 26, for example in the tab bar (§4.1). `macos-15` comes with iOS 18.6 and Xcode 26.3, so nothing has to be downloaded; the tests of InCL iOS run there as well. When GitHub retires this runner, the job needs another one with iOS 18 |

<!-- END OF AGENTS.md -->











