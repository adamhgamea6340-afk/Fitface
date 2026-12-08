# FitFace Studio redesign progress

## Baseline

- Source archive: `fitface-studio-ORIGINAL-baseline.zip`
- Baseline archive SHA-256: `a4f584c45cb46888e2130974464e6e3d6cb92224b2adbeee0f1f796bf2f9f34b`
- Package/application ID remains `dev.fitface.studio`.
- Version remains `0.3.2` / version code `32`.

## Stage 1 — visual foundation

Changed only these UI files:

- `core/ui/.../FitFaceTheme.kt`: refined teal/mint palette for dark and light modes, layered tinted surfaces, and softer larger shape tokens.
- `core/ui/.../FitFaceComponents.kt`: rounded button surfaces, selected glass-like chips, outlined icon actions, translucent status banners, lighter top bars, and a reusable `FitGlassCard` primitive.
- `feature/library/.../LibraryScreen.kt`: soft teal workspace wash and translucent catalogue/project cards.
- `feature/editor/.../EditorScreen.kt`: matching workspace wash; no editor state or workflow changes.
- `feature/editor/.../ControlCard.kt`: common editor control panels use the new translucent card treatment.

No files in `core/data`, `core/delivery`, `core/format`, or `core/model` were changed. No Bluetooth/RFCOMM, watch-face parsing, Room, project import/export, or install logic was changed. No package identity, signing configuration, or version was changed.

## Verification status

- Source comparison against the baseline: exactly five existing Kotlin UI files changed; no files deleted.
- Gradle tests were attempted with `./gradlew --offline :core:ui:testDebugUnitTest`, but the wrapper distribution was not cached and the environment could not reach `services.gradle.org`. Therefore this stage is **not build-verified**.
- The Android app still needs a real build and visual check on a phone, tablet, and Galaxy Fit3 workflow before calling the redesign complete.

## Remaining stages

1. Add app-level language and appearance preferences without changing existing data stores or device locale.
2. Add the redesigned Home and Settings destinations while retaining the full original Library and Editor flows.
3. Add Arabic resource translations and verify RTL across all existing screens.
4. Extend the editor's existing adaptive layout for medium and large tablets and landscape.
5. Run the full Gradle test/lint suite and perform device checks.

## Stage 2 — app shell and preferences foundation

Added:

- `app/.../AppPreferences.kt`: a dedicated Preferences DataStore file for the app-level theme choice (`system`, `light`, `dark`). Existing Room and feature-level preferences are unchanged.
- `app/.../HomeSettingsScreens.kt`: a new adaptive Home screen and a Preferences screen. The Home layout switches from a stacked layout on narrow screens to a two-column action layout at 700dp.
- `MainActivity.kt`: Home is now the entry destination; Settings and the existing Library are destinations in the existing Navigation 3 back stack. The projects shortcut opens the existing Library directly on its Projects page.
- `LibraryScreen.kt`: accepts an optional initial Projects page flag; all existing library operations and ViewModel flows remain the same.
- App language selection uses AppCompat's per-app locale API, with `en` and `ar` declared in `locale_config.xml`. AppCompat locale auto-storage is enabled for older Android versions. The Activity remains on the existing Compose UI stack.
- New Home/Preferences labels are translated in `values-ar`. Other feature-module resource translations are still pending; this stage does **not** claim complete Arabic coverage yet.

No changes were made to Bluetooth/RFCOMM, watch-face parsing, Room schemas, project archive format, editor operations, installation flow, application ID, signing configuration, or app version.

## Stage 2 verification status

- XML resource and manifest files parse successfully.
- `:app:compileDebugKotlin --offline` was attempted. The Gradle wrapper distribution is not cached and network access to `services.gradle.org` is unavailable, so Kotlin compilation and tests could not run here.
- Device verification of locale recreation, RTL, status/navigation bar contrast, theme persistence, and adaptive layouts remains pending.
