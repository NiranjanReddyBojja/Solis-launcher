# Play Console: App content answers

Answers for **Policy and programs > App content**, matching what the 1.0.0 build does.
Checked against the merged release manifest: the only permissions are QUERY_ALL_PACKAGES,
REQUEST_DELETE_PACKAGES, SET_WALLPAPER, PACKAGE_USAGE_STATS, EXPAND_STATUS_BAR. No INTERNET.

## Privacy policy

`https://github.com/NiranjanReddyBojja/Solis-launcher/blob/main/PRIVACY.md`
(The file must be on the `main` branch for this link to work. It is in this branch's root.)

## Ads

Does your app contain ads? **No.**

## App access

**All functionality is available without special access** (no login, no account).

## Content rating (IARC questionnaire)

- Category: **All other app types** (utility / productivity / personalization)
- Violence, sexuality, language, controlled substances, gambling: **No** to every question
- Does the app let users interact or exchange content? **No**
- Does the app share the user's location with other users? **No**
- Does the app allow purchases of digital goods? **No**
- Expected result: Everyone / PEGI 3

## Target audience and content

- Target age groups: **18 and over** (simplest; the app is not designed for children)
- Could the store listing unintentionally appeal to children? **No**

## News app

**No.**

## Government app

**No.**

## Financial features

**My app doesn't provide any financial features.**

## Health

**My app does not have any health features.** (Box breathing is a general relaxation exercise,
not a health or medical feature. If Play's list shows "Meditation / mindfulness" under wellness,
it is fine to tick that one instead; it carries no extra requirements.)

## Data safety

- Does your app collect or share any of the required user data types? **No.**
  (Collected means sent off the device. Solis has no internet permission; everything stays local.)
- Is all of the user data collected by your app encrypted in transit? Not shown once you answer No.
- Do you provide a way for users to request that their data is deleted? Not shown once you
  answer No. (Uninstalling or clearing storage deletes all local data.)
- Result on the listing: "No data collected", "No data shared with third parties".

## Sensitive permissions and APIs

### QUERY_ALL_PACKAGES (Permissions declaration form)

- Core use: **Launcher / home screen app** (permitted use: "device search / launcher").
- Description to paste:
  > Solis is a home screen (launcher) app. Its core function is to show the user every app
  > installed on the phone in an A to Z list and let them open, search, hide or uninstall them.
  > This requires visibility of all installed launchable apps. The list is only displayed on
  > the device and is never transmitted.

### Accessibility API (AccessibilityService declaration)

- Is the app an accessibility tool (IsAccessibilityTool)? **No.**
- Feature that uses the API: **Lock the screen and open the notification shade on the user's
  request** (double-tap on home, or "Burn It & Sleep Device" on the pause screen; swipe down on
  home for the notification shade).
- Description to paste:
  > Solis uses the AccessibilityService API for two user-initiated actions only:
  > GLOBAL_ACTION_LOCK_SCREEN (the user double-taps the home screen, or finishes the pause
  > exercise, to put the phone to sleep) and GLOBAL_ACTION_NOTIFICATIONS (the user swipes down on
  > the home screen). The service does not retrieve window content
  > (canRetrieveWindowContent=false), ignores all accessibility events, and collects or shares no
  > data. Before the user is sent to accessibility settings, the app shows a full-screen
  > disclosure explaining exactly this and asks for consent.
- Prominent disclosure: in the app (screenshot `play/screenshots/07-disclosure.png`).
- **Video**: Google asks for a short video (YouTube link, unlisted is fine) showing the
  disclosure and the feature. Record it on your phone: open Solis, double-tap empty space on
  home, show the "one permission." screen, tap "open accessibility settings", turn on Solis
  Focus, go back, double-tap home, screen sleeps. About 30 seconds.

### PACKAGE_USAGE_STATS (usage access)

Play does not have a declaration form for this one, but reviewers check the listing and privacy
policy mention it. Both do. It is optional and granted by the user in Android settings.

## Advertising ID

Does your app use advertising ID? **No.** (No ads or analytics SDKs; the merged manifest has no
AD_ID permission.)
