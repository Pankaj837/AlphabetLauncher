# Alphabet Launcher

[![CI](https://github.com/Pankaj837/AlphabetLauncher/actions/workflows/ci.yml/badge.svg)](https://github.com/Pankaj837/AlphabetLauncher/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)

A minimal Android home screen with a vertical A–Z bar on the right edge. When
you drag a finger along the bar, the letters bend toward your finger in a
smooth curve, a bubble shows the current letter, and the screen switches to
every installed app starting with that letter. Built for the NovaFocus
Android Developer take-home assignment (Sept 2026).

Tested on a physical Samsung Galaxy F70e 5G.

**Try it without building:** every CI run builds a debug APK. Open the latest run on the
[Actions page](https://github.com/Pankaj837/AlphabetLauncher/actions/workflows/ci.yml), download the
`AlphabetLauncher-debug-apk` artifact (requires a GitHub login) and install it on an Android 8.0+ phone.

## Setup

1. Clone the repo and open the folder in Android Studio (a recent version
   that supports AGP 9.2.1 / Kotlin 2.3.21).
2. Let Gradle sync (single sync, no other steps).
3. In the SDK Manager, make sure **Android SDK Platform 37** is installed
   (the project compiles against API 37; `targetSdk` is 36). Android Studio
   offers to install it automatically if it is missing.
4. Run the `app` configuration on a physical Android phone (Android 8.0 /
   API 26 or newer). An emulator also works.

Gradle is pinned to 9.5.0 in `gradle/wrapper/gradle-wrapper.properties`.

## What's implemented

All 10 core requirements:

1. Home screen with a live clock and date (following the system 12/24-hour
   setting and time zone), and a favourites list.
2. A–Z bar pinned to the right edge, vertically centred, with a star at the
   top and a dot at the bottom. A `#` slot after Z holds apps whose names do
   not start with a Latin letter (digits, emoji, other scripts).
3. Real launchable-app list via `PackageManager` (name and icon), with a
   `<queries>` declaration so it works under Android 11+ package-visibility
   rules.
4. Curve animation: letters shift left based on their distance from the
   finger and follow it in real time.
5. Enlarged letter bubble next to the finger.
6. Filtered list while dragging: a header for the selected letter and every
   app starting with it, sorted A–Z, ignoring case and accents ("Évernote" is
   listed under E).
7. Clear "No apps" empty state for letters with no matches.
8. On release, the bar springs back to a straight line and the clock and
   favourites return.
9. Tapping an app in either list launches it.
10. The app list is loaded once in the `ViewModel` and cached, and reloaded
    only when an app is installed, updated or removed. The touch path never
    calls `PackageManager`.

Bonus items implemented:

- **Spring physics:** the bar overshoots slightly and settles on release.
- **Haptic feedback:** a light tick each time the selected letter changes.
- **Set as default launcher:** a second `CATEGORY_HOME` intent filter in the
  manifest.
- **Hide empty letters:** letters with no apps are dimmed (not removed, so the
  bar's spacing never jumps).
- **Light and dark theme:** follows the system setting, with Material You
  dynamic colours on Android 12+.
- **Unit tests:** `LetterUtilsTest` (touch-position-to-letter mapping, letter
  grouping and sorting) and `FavouritesTest` run as plain JVM tests (no
  emulator needed).
- **Live updates on app install/uninstall** (added after submission): the
  `ViewModel` listens for package broadcasts and reloads the list.

Bonus items **not** implemented: swipe-up search and long-press favourites with
persistence. I chose to finish and test the core first.

## How the curve animation works

All of it lives in `ui/AlphabetBar.kt`.

1. **Touch tracking.** `Modifier.pointerInput { detectDragGestures(...) }`
   reports the finger's raw Y position on every move. It is written straight
   into a plain `mutableStateOf<Float>` (`focusY`) with no animation in
   between, so the curve tracks the finger with zero lag.
2. **Per-letter offset.** `LetterUtils.centerForLetter` (plain Kotlin, no
   Android imports) gives each letter's resting Y position. Each letter's
   horizontal shift is a Gaussian falloff of its distance from the finger:
   `shiftX = -maxShift * exp(-distance² / (2·sigma²)) * engage`. That one
   formula turns 27 independent slots (A–Z and `#`) into a single smooth bulge
   pointing at the finger. Letters near the finger move furthest; distant ones barely
   move.
3. **Engage and release spring.** A separate `Animatable<Float>` (`engage`,
   from 0 to 1) is the only value that is actually animated. It springs to 1
   when the finger lands and springs back to 0 (with a bouncier spring spec,
   so it overshoots slightly) when the finger lifts. That single value
   multiplies the curve formula above, which produces the spring behaviour.
4. **Why it stays smooth.** The per-letter offsets and the bubble's fade read
   `focusY` and `engage.value` inside `Modifier.offset { }` and
   `graphicsLayer { }` lambdas. Those run in the layout and draw phases, so
   moving the finger does not recompose the bar. Only the placement of
   already-composed letters changes, even though every letter moves every
   frame. The bubble's letter is the only state that triggers recomposition,
   and it changes only when the selected letter changes.

`util/LetterUtils.kt` (touch-to-letter mapping, grouping and sorting) and
`util/Favourites.kt` have no Android or Compose dependencies, so they are
unit-tested with plain JUnit.

## Project structure

- `data/`: `AppInfo` model and `InstalledAppsRepository` (loads and caches
  launchable apps).
- `util/`: `LetterUtils` and `Favourites` (pure Kotlin logic, unit-tested).
- `ui/`: `AlphabetBar` (touch and animation), `HomeScreen`, `AppListScreen`,
  `LauncherScreen` (wires it together), `LauncherViewModel`, `AppIcon`.
- `ui/theme/`: colours, typography, light/dark theme.

## Libraries used

No animation, gesture or app-listing library was used. The curve, the
touch-to-letter mapping and the `PackageManager` query are written by hand in
`ui/AlphabetBar.kt`, `util/LetterUtils.kt` and
`data/InstalledAppsRepository.kt`.

| Library | Version | Why |
|---|---|---|
| `androidx.core:core-ktx` | 1.18.0 | `Drawable.toBitmap()` to render app icons in Compose. |
| `androidx.lifecycle:lifecycle-runtime-ktx` | 2.11.0 | `viewModelScope` for the one-time app-loading coroutine. |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | 2.11.0 | ViewModel integration with Compose. |
| `androidx.activity:activity-compose` | 1.13.0 | `ComponentActivity.setContent { }`. |
| `androidx.compose:compose-bom` | 2026.08.00 | Aligns all Compose library versions. |
| `androidx.compose.ui:ui`, `ui-graphics`, `ui-tooling-preview` | via BOM | Core Jetpack Compose. |
| `androidx.compose.material3:material3` | via BOM | `Text`, `Surface`, `MaterialTheme`, dynamic colour. |
| `androidx.compose.ui:ui-tooling`, `ui-test-manifest` | via BOM | Debug-only tooling. |
| `junit:junit` | 4.13.2 | Unit tests (`LetterUtilsTest`, `FavouritesTest`), test-only. |
| `androidx.test.ext:junit`, `androidx.compose.ui:ui-test-junit4` | 1.2.1 / via BOM | Instrumented-test scaffolding (no instrumented tests written yet), test-only. |

Build plugins: Android Gradle Plugin 9.2.1, and the Kotlin Compose compiler
plugin `org.jetbrains.kotlin.plugin.compose` 2.3.21. AGP 9 has built-in Kotlin
support, so the separate `kotlin-android` plugin is not used.

## AI tool usage

I used Claude (Anthropic) as a coding assistant on this project.

**What Claude did:** wrote the initial implementation from the assignment
PDF: the Gradle and Compose project structure, the `PackageManager` loading
and `<queries>` handling, the Compose UI, the curve animation (Gaussian
falloff plus spring release), haptics, and the unit tests. It also helped me
diagnose build errors.

**What I did:** set up Android Studio and the toolchain, built and ran the app
on a physical Samsung Galaxy F70e 5G, and tested it (slow and fast drags,
letters with no apps, release behaviour, launching apps). I worked through the
issues from the first real build: AGP 9's built-in Kotlin support (removing
the separate Kotlin Android plugin), the compileSdk 37 requirement of the
latest Compose libraries, a wrong import, and a bug where the bar's touch area
covered the whole screen and blocked taps.

**Understanding:** I have read through the code, including the animation
logic in `AlphabetBar.kt`, and can explain and modify it.

## Changes after submission

The submitted version is tagged [`submission`](https://github.com/Pankaj837/AlphabetLauncher/tree/submission).
Adding CI surfaced three issues, now fixed:

- **Letter selection was half a slot off.** `letterForTouch` rounded `touchY / slot`, but each letter is drawn at the
  centre of its slot, so touching the lower half of a letter (including its exact centre) selected the next one. It
  now uses `floor`, and a test checks that touching every letter's centre selects that letter.
- **One unit test could never pass.** `groupingIsCaseInsensitiveAndSortedWithinAGroup` built an app labelled "gmail"
  but expected "Gmail".
- **`./gradlew` failed on macOS and Linux** because the script was committed without its executable bit.

GitHub Actions now runs the unit tests and builds the APK on every push.

A later review of the whole code base found and fixed these:

- **Some apps could not be found at all.** Grouping kept only names starting with A–Z, so "Évernote", "2048" or any
  app named in Chinese, Cyrillic or with a leading emoji was on no letter. Accents and full-width letters are now folded
  to their base letter, everything else goes into a new `#` slot after Z, and sorting ignores accents as well as case.
- **New and uninstalled apps never showed up.** The list was loaded once per `ViewModel`, which for a home screen lives
  as long as the process. It now reloads (debounced) on package added/removed/changed broadcasts.
- **A package with two launcher activities showed only one**, and apps were started with `getLaunchIntentForPackage`,
  which only knows the first. Each launcher activity is now its own entry, started by its exact component; tapping an
  app that has gone away shows a message. The launcher no longer lists itself (it could appear as a favourite), and
  Samsung's phone, messages and camera apps are recognised as favourites.
- **The bar sat under the system bars on Android 15+**, where `targetSdk` 36 apps are always edge-to-edge: the star was
  under the status bar and the bottom of the bar under the navigation bar, and status bar icons could be invisible in
  dark mode. The app now opts in to edge-to-edge on every version and pads its content by the system insets.
- **Back on the home screen finished the launcher** on Android 8–11, so it reloaded every app. Back is now ignored when
  running as the home screen.
- **The clock ignored time zone changes and the 12-hour setting.** The formatter captured the time zone when it was
  first created; it is now rebuilt when the zone, locale or 12/24-hour setting changes.
- **The letter bubble was a pill, not a circle**: `size(56.dp)` was clamped to the 44dp-wide bar (`requiredSize` now).
- **Lifting the finger cut the list off instead of fading it out**, because the outgoing list read the letter after it
  had been cleared.
- **TalkBack read every app name twice** (icon description plus label) and announced the decorative star and dot.

## Known limitations

- The filtered list exists only while a finger is on the bar, as the brief
  describes (lifting the finger returns to the clock and favourites). To open
  an app from the filtered list, keep one finger on the bar and tap the app
  with another finger.
- The dot at the bottom of the bar is decorative and static.
- The A–Z bar is a drag gesture only. With TalkBack it cannot open the filtered
  list (the favourites still work).
- Sizing values (`44.dp` bar width, `11.sp` letters, `52.dp` maximum shift,
  sigma of 2.4 letter slots) were tuned by eye and can be adjusted at the top
  of `AlphabetBar.kt`.
- `isMinifyEnabled` is off for the release build to keep the build simple.