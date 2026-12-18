# Solis Launcher

A distraction-free Android home screen. Black, white and grey only, one monospace font
(JetBrains Mono), no icons, a plain A–Z app list, and friction between you and your impulses.

- Kotlin + Jetpack Compose (Material3), Coroutines/Flow, DataStore Preferences
- MVI: `UI -> LauncherViewModel -> DataStoreManager / AppRepository / system services`
- minSdk 29 (Android 10), targetSdk/compileSdk 36 (Android 16, required by Google Play for new apps)
- Free: every feature is available to everyone, no purchases or accounts

## Build

Open the folder in Android Studio (Ladybug or newer) or run:

```
./gradlew :app:assembleDebug     # APK in app/build/outputs/apk/debug
./gradlew :app:testDebugUnitTest # pure-Kotlin rules: app list, search, home layout, curfew, quotes, time away
./gradlew :app:bundleRelease     # signed AAB for Google Play (needs keystore.properties, below)
```

### Release signing

The release build is signed only when a `keystore.properties` file sits in the project root
(it is git-ignored, and so are `*.jks` / `*.keystore`). It holds four lines:

```
storeFile=C:/path/to/upload-keystore.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Never commit the keystore or this file. Without it, `bundleRelease` still builds, unsigned.

Install, press Home, and pick Solis (or use the in-app "set as default" prompt).

## Using it

| Where | Gesture | Result |
|---|---|---|
| Home | tap an item | opens it (up to 7 items; starts with phone, messages, notes, calendar, camera) |
| Home | long-press an item | move up / down, remove from home, app options |
| Home | swipe up | app list: search field plus every app A to Z under letter headings |
| Home | swipe down | notification shade |
| Home | hold empty space | settings |
| Home | double-tap empty space | screen off (opt-in in settings; needs the accessibility service) |
| Home | tap clock / date | alarms / calendar (long-press clock also opens settings) |
| Home | tap quote | next quote (otherwise rotates every 6 hours) |
| Home | tap "~ moment" / "⚡ pause" / "◷ away" | breathing and reflection / impulse pause / time away |
| App list | type | ranked search (name start, then word start, then anywhere); Go opens the top match |
| App list | drag along the letters on the right | scrub through the list, with a big letter preview |
| App list | pull down at the top | back to home |
| App list | long-press app | add to / remove from home, app info, uninstall, vault, launch delay |
| Anywhere | back | clears search, closes any screen; never leaves the launcher |

## Project layout

```
app/src/main/java/com/solis/launcher/
  MainActivity.kt              Renders state, forwards actions, performs Activity effects
  SolisApp.kt                  Application + manual dependency container
  domain/                      Pure Kotlin: models, AppFilter, CurfewPolicy, QuoteRotation,
                               AwayTime (streaks), SelfCare (breathing, prompts, reflections)
  data/DataStoreManager.kt     All persistence: prefs, vault, quotes, metrics, focus session
  data/AppRepository.kt        Installed launchable apps (LauncherApps)
  data/QuoteBank.kt            Default harsh truths
  system/IntentResolver.kt     OEM-agnostic phone/messages/notes/calendar/camera/alarm
  system/FocusAccessibilityService.kt  Lock screen + expand shade, nothing else
  system/PackageChangeReceiver.kt      Dynamic receiver for add/remove/change
  system/LauncherRoleHelper.kt RoleManager.ROLE_HOME handshake
  system/LockscreenQuoteWriter.kt      Renders the quote onto the lock wallpaper
  system/UsageAccess.kt        On-device "last on screen" times for flagged apps
  ui/LauncherContract.kt       UiState / Action / Effect
  ui/LauncherViewModel.kt      The state machine
  ui/SolisRoot.kt              Screen switcher + dialog host
  ui/home, ui/drawer, ui/moment, ui/away, ui/dialogs, ui/settings, ui/theme
```

## Features (all free)

1. **App vault**: hidden apps leave the A–Z list and sit behind a collapsed "vault" row at its end.
2. **Curfew**: the app list is closed between two configured times (wraps past midnight).
   Home and the five essentials keep working.
3. **Your own truths**: custom quote editor, plus optional lock-screen wallpaper sync.
4. **Launch delay**: flagged apps wait 5–30 s behind a countdown. Backing out counts as a dodge.
5. **Focus sessions**: close the app list for 25, 50 or 90 minutes from settings. Home shows the
   time left; the essentials keep working. "end early" in settings stops it.
6. **A moment**: one minute of box breathing (a square traced 4 s per side, four rounds) and one
   reflection prompt a day. Answers are kept on the phone as private notes to self.
7. **Time away**: with usage access granted, Solis shows how long you've stayed out of each
   flagged app, an encouraging line that grows with the streak, the next milestone (1 h, 6 h,
   1 d, 3 d, 7 d…) and your personal best. Home shows the shortest current streak, and the
   launch countdown reminds you what opening the app costs.

## Google Play

The store listing text, screenshots, graphics and every App content answer are in `play/`.
The privacy policy is `PRIVACY.md` (linked from settings > about).

- **PACKAGE_USAGE_STATS**: only used on-device for the time-away feature. Mentioned in the
  privacy policy; usage access is granted by the user in system settings.
- **QUERY_ALL_PACKAGES**: fill the permissions declaration form, core use case "launcher".
- **Accessibility**: Solis shows a prominent disclosure before opening accessibility settings.
  You must also complete the Accessibility API declaration in the Play Console and include a
  short video of the lock/shade features. The service config sets `canRetrieveWindowContent="false"`.

## Font

JetBrains Mono (no-ligature build, Light/Regular/Medium/Bold) is bundled under the SIL Open
Font License; the license text is in `app/src/main/assets/licenses/`. To swap it, replace the
four files in `app/src/main/res/font/` and keep the names.

## Notes on the spec

- Android has no `GLOBAL_ACTION_EXPAND_NOTIFICATIONS`; the real constant is
  `GLOBAL_ACTION_NOTIFICATIONS`, used here. Without the service, Solis tries the status bar
  service as a fallback, which works on most OEM builds.
- `ACTION_CREATE_NOTE` is API 34+, so it is referenced by string to keep minSdk 29.
- `Intent.ACTION_DELETE` needs `REQUEST_DELETE_PACKAGES`, which is declared.
- The activity also has a `LAUNCHER` filter so Solis can be opened from the old launcher before
  being made the default. Solis hides itself from its own drawer.
- Work profile apps are not listed in v1.

## CI

`.github/workflows/android.yml` runs the unit tests and builds a debug APK on every push to
`main`. The APK is attached to the workflow run as `solis-launcher-debug-apk`.
