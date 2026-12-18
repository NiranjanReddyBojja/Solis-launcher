# Publishing Solis 1.0.0 on Google Play

## What is ready

| Item | Where |
|---|---|
| Signed app bundle (upload this) | `C:\Users\bojja\solis-release\solis-1.0.0.aab` (also rebuilt by `./gradlew :app:bundleRelease`) |
| Store text | `play/listing.md` |
| Every App content answer, data safety, permission declarations | `play/policy-answers.md` |
| 8 phone screenshots, 1080 x 2400 | `play/screenshots/` |
| App icon 512 x 512, feature graphic 1024 x 500 | `play/graphics/` |
| Accessibility disclosure screenshot for the declaration | `play/declaration/` |
| Privacy policy | `PRIVACY.md` (must be on `main` for its public link to work) |

Package name `com.solis.launcher`, version 1.0.0 (code 1), minSdk 29, targetSdk 36.
Upload key certificate SHA-256:
`AC:A3:5C:5A:27:98:10:31:8D:C4:A7:0E:37:24:A6:B1:BD:AE:24:6D:FA:14:64:22:91:28:DC:5F:B8:91:1A:59`

## The upload key: keep it safe

- Keystore and its password file: `C:\Users\bojja\solis-signing\` (`solis-upload.jks`, `keystore.properties`)
- Backup copy: `E:\solis-signing-backup\`
- Copy that folder somewhere off this PC too (a USB stick or a password manager's file vault).
  Play App Signing keeps the real app signing key at Google, so a lost upload key can be reset
  through Play support, but it takes days.
- Never commit these files. `.gitignore` already blocks `*.jks`, `*.keystore` and `keystore.properties`.

## Steps in Play Console (only you can do these)

1. **Developer account.** Go to https://play.google.com/console/signup, sign in with the Google
   account you want to own the app, choose **Personal** (or Organization if you have a D-U-N-S
   number), pay the one-time US$25 fee and finish identity verification. Verification can take a
   few days.
2. **Create app.** All apps > Create app. App name `Solis: Minimal Focus Launcher`, default
   language English (US), App, Free. Accept the declarations.
3. **App content** (left menu, Policy and programs). Paste the answers from
   `play/policy-answers.md`: privacy policy, ads (No), app access, content rating, target
   audience, data safety (No data collected), advertising ID (No), and the two sensitive
   permission declarations (QUERY_ALL_PACKAGES and Accessibility API, which needs a short video).
4. **Main store listing** (Grow users > Store presence). Paste `play/listing.md` and upload the
   icon, feature graphic and the 8 screenshots.
5. **Testing first.** A personal developer account created after 13 November 2023 must run a
   **closed test with at least 12 testers who stay opted in for 14 days** before it can apply for
   production. Test and release > Testing > Closed testing > Create track, add testers by email
   list or Google Group, then **Create new release** and upload `solis-1.0.0.aab`. Opt in to
   Play App Signing when asked (recommended, default).
6. After 14 days, Dashboard > **Apply for production**, then create a production release with the
   same bundle (or a newer one) and send it for review.

Organization accounts skip step 5's 12-tester rule and can go straight to Production > Create new
release.
