# Solis Launcher privacy policy

Last updated: 18 December 2026

Solis Launcher ("Solis", "the app") is a home screen app for Android. This policy explains what
the app does with information on your phone. The short version: **Solis collects nothing and
shares nothing. Everything it keeps stays on your phone.**

## What Solis stores, and where

Solis keeps a few settings and notes in the app's private storage on your device:

- your home screen list, hidden apps (the vault), apps you flagged for a launch delay;
- curfew times, focus session end time, quotes you wrote, and on/off switches;
- simple counters such as "impulses dodged" and your best time away from flagged apps;
- answers you type into the daily reflection prompt and the "pause" screen.

This data never leaves your phone. Solis has no internet permission, no account, no ads, no
analytics and no crash reporting. Uninstalling Solis, or clearing its storage in Android settings,
deletes all of it.

## Permissions and why Solis needs them

| Permission | What Solis uses it for |
|---|---|
| See all installed apps (`QUERY_ALL_PACKAGES`) | A launcher has to list your apps so you can open them. The list is only shown to you. |
| Usage access (`PACKAGE_USAGE_STATS`), optional | Only if you grant it in Android settings: Solis reads when apps you flagged were last on screen, to show how long you have stayed away from them. This is read and shown on the device only. |
| Accessibility service "Solis Focus", optional | Only if you turn it on: Solis uses it for two actions you trigger yourself, putting the screen to sleep and opening the notification shade. It cannot see, read or record what is on your screen (`canRetrieveWindowContent` is off) and it ignores the events Android sends it. |
| Set wallpaper (`SET_WALLPAPER`), optional | Only if you turn on lock-screen quotes: Solis draws your quote onto the lock-screen wallpaper. |
| Expand status bar (`EXPAND_STATUS_BAR`) | Swipe down on home opens the notification shade. |
| Request uninstall (`REQUEST_DELETE_PACKAGES`) | "uninstall" in an app's menu opens Android's own uninstall prompt. |

## Children

Solis is not directed at children and does not knowingly collect any information from anyone.

## Changes

If this policy changes, the new version will be published at this address with a new date.

## Contact

Questions about this policy: open an issue at
https://github.com/NiranjanReddyBojja/Solis-launcher/issues
