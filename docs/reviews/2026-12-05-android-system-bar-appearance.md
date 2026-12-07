# Review: System bars follow the resolved theme variant (FR-07)

Date: 2026-12-05
Scope: Android — status and navigation bar appearance now follows the app's
resolved light/dark (and high-contrast) variant instead of the static light
activity theme. Store-review feedback: on a dark device/app setting the
navigation bar background was light, making its buttons invisible (light icons
on a light background).

## Change

- `core/theming/SystemBarAppearance.kt` (new): a pure, JVM-testable resolver
  `systemBarAppearance(settings, systemDarkTheme)` that derives the icon
  appearance (contrast with the variant) and the background ARGB (the variant
  surface), plus a thin `SystemBarAppearance` composable that applies it to the
  hosting window via `WindowInsetsControllerCompat` and sets the opaque bar
  background on Android < 15 (ignored on 15+, where edge-to-edge is enforced).
- `core/theming/AppearanceTheme.kt`: applies `SystemBarAppearance` with the
  same settings that drive the theme, so the bars track the persisted settings
  (FR-05) and the onboarding draft (FR-02, D-22) — the single place where
  appearance settings become a theme.
- Tests: `SystemBarAppearanceTest` (pure JVM, drives the `core` coverage floor)
  and window assertions in `AppearanceThemeTest` (Robolectric Compose).

## Roles

Rolle: Nutzer:in mit Sehbeeinträchtigung
Befunde:
  - [ok] In dark and light the navigation bar buttons now contrast with the bar
    background, so they are visible with eyes closed or with a screen reader.
Ergebnis: bestanden

Rolle: Zugänglichkeits-Spezialist:in
Befunde:
  - [ok] Icon color is chosen to contrast the surface (light icons on a dark
    surface, dark icons on a light surface); on Android < 15 the bar background
    itself matches the surface, so the pair always satisfies the 3.0:1 UI
    component gate.
  - [ok] Android 15+ (forced edge-to-edge) keeps the transparent bars and only
    the icon appearance is driven, which is the correct behavior there.
Ergebnis: bestanden

Rolle: Anforderungsingenieur:in
Befunde:
  - [ok] Maps to FR-07, AGENTS.md §4.2 (theme variants) and §7 (accessibility
    checklist); nothing shipped beyond the requirement.
Ergebnis: bestanden

Rolle: Qualitätsingenieur:in
Befunde:
  - [ok] Unit tests cover dark, light, system-default and high-contrast-dark;
    a Robolectric test asserts the window flags actually change.
  - [ok] Edge cases handled: no hosting activity (composable returns early),
    Android < 15 vs ≥ 15 (version-guarded background setters).
  - [ok] Coverage gate stays green (core 72.0 % ≥ 70 % floor) because the
    resolver is pure and JVM-tested (D-20/D-25).
Ergebnis: bestanden

Rolle: Sicherheitsingenieur:in
Befunde:
  - [ok] No new network traffic, permissions or data; only window appearance
    flags are set. §10 stays true.
Ergebnis: bestanden

Rolle: Architekt:in
Befunde:
  - [ok] The decision logic is a pure `core` function (no platform imports in
    the resolver); the platform window application is a thin wrapper. Layering
    is respected (no `core` → `presentation` import).
Ergebnis: bestanden

Rolle: Softwareentwickler:in
Befunde:
  - [ok] Doc comments on every declaration, no inline comments, full
    identifier names, indentation depth ≤ 3.
  - [Minor] The bar background setters are deprecated on Android 15+; they are
    only called on Android < 15 and carry a targeted `@Suppress("DEPRECATION")`
    (not an inline comment).
Ergebnis: bestanden

Rolle: Site-Reliability-Engineer
Befunde:
  - [ok] No build/release pipeline change; no new unhandled path (null window is
    guarded); store minimums unaffected.
Ergebnis: bestanden

Rolle: iOS-Spezialist:in
Befunde:
  - [ok] Not applicable — Android-only change; iOS system bars already follow
    the theme via `BrandThemeModifier`/`preferredColorScheme` (D-23).
Ergebnis: bestanden

Rolle: Android-Spezialist:in
Befunde:
  - [ok] Uses `WindowInsetsControllerCompat` (correct compat API for
    minSdk 24), reads the window via `LocalActivity` (lint-clean).
  - [ok] Lint passes with 0 errors; the deprecation of `createAndroidComposeRule`
    and `navigationBarColor` in tests are pre-existing/expected warnings.
Ergebnis: bestanden

Rolle: Cloud-Spezialist:in
Befunde:
  - [ok] Not applicable — no cloud in Release 1.
Ergebnis: bestanden

Rolle: UX-Designer:in
Befunde:
  - [ok] The system bars now match the app background in all variants, so the
    screen is visually coherent in light, dark and high-contrast.
Ergebnis: bestanden

Rolle: Psycholog:in
Befunde:
  - [ok] No change to cognitive load, consent or flow; purely a visual fix.
Ergebnis: bestanden

Rolle: Jurist:in
Befunde:
  - [ok] No data collected or transmitted; no new consent wording; imprint and
    links unaffected.
Ergebnis: bestanden

## Gate

Required *bestanden* from Nutzer:in, Zugänglichkeits-Spezialist:in and
UX-Designer:in: all three bestanden. No Blockers. One Minor (deprecation
suppression, justified). Overall: **bestanden**.
