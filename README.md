# Wiz Bill Box

Wiz Bill Box is a Wiz Labs Android app for saving bills. Take a photo of a bill, add the store, the product and the invoice date, and the app stores it in **your own Google Drive**. Sign in with the same Google account on any phone, or after reinstalling, and every bill comes back.

- **Package:** `com.wizlabs.billbox`
- **Launcher name:** Bill Box
- **Play title:** Wiz Bill Box: Bill Organizer
- **Tech:** Kotlin, Jetpack Compose, Google Identity Services, Drive REST v3
- **Version:** 2.4.0 (versionCode 9)

## Changelog

- **2.4.0 (9)**: bills with due dates (once, monthly, quarterly, yearly; Mark paid rolls to the next date, Undo, history), reminders 3 days before / the day before / on the day (own channel, Settings switch), "Due soon" home-screen widget + Add due bill shortcut, backup ZIP (bills, due bills, photos) saved and restored without sign-in, currency choice (label only, INR default), due bills synced to Drive as `due-bills.json`, WizEdgeToEdge, large-font and RTL fixes. Existing bills and Drive data untouched; no new permission.
- **2.3.0 (8)**: "Fill amount and date from photo" in the bill editor (bundled ML Kit text recognition, on device, nothing uploaded; the user confirms before saving), parser handles two-column reader output, warranty-tracker Play title, India-language listings, search guides on the Pages site.
- **2.2.0 (7)**: This month card + 12-month summary screen, Warranties ending soon list, home-screen widget (next warranty) and app shortcuts, shareable warranty card (amount/photo only if ticked), Send feedback + More Wiz apps in Settings, async data load behind the splash screen, Drive sync keeps unknown `bill.json` keys (mixed-version safe), Compose BOM / activity / core bump for the edge-to-edge Play flag, R8 full mode explicit, all 12 locales complete; contact email valvetecho77@gmail.com. Reading text from bill photos (OCR) NOT included (parser + tests only).
- **2.1.0 (6)**: item details (vehicle number, tyre part and position, size, odometer, fitting date; phone brand, model and IMEI / serial; jewellery metal, purity, weight and HUID), warranty terms on every bill, a "Same vehicle" list, search and CSV (`warranty_terms`, `details` appended) cover them, Phones and Jewellery categories; Tally gets 10 emotions with eyebrows, a tap pool and a Show Tally switch; sounds and haptics (`WizFeel`, 17 sounds, 85 KB) with Sounds and Vibration switches; Rate row; bottom update card; edge-to-edge theme cleanup; 12 UI languages (10 machine-translated); 12-locale Play listing; new Play icon (launcher unchanged).
- **2.0.0 (5)**: "Paper & Emerald" redesign (light-first, dark too, Manrope + IBM Plex Mono), Tally the filing-box mascot, text-free launcher icon, warranty reminders (30 / 7 / 1 day, local notifications), PDF bills, Under warranty / Expiring / Expired filter, CSV export, Hindi, tablet two-pane, ads-ready and ad-SDK-free (`wiz-ads` 0.3 `--no-sdk`), Play update popup (`wiz-update`), `material-icons-extended` removed.
- 1.1.0 (4): animated vault, rolling numbers, predictive back.
- 1.0.2 (3), 1.0.1 (2), 1.0.0 (1): first releases.

## Features

- **Add a bill:** take photos with the camera or pick several from the gallery. Photos are kept upright and resized to 2400 px so they stay readable but upload quickly.
- **Required fields:** store name, product / items, invoice date (date picker). Store names you've used before are suggested as you type.
- **Optional fields:** amount (₹), invoice number, category, payment mode, warranty (6 months to 5 years or a custom date), GSTIN, notes.
- **Google Drive storage and restore:** each bill is saved to `My Drive › Wiz Bill Box › <date> · <store> · <product>/`. That folder holds the photos plus a `bill.json` with the details.
- **Two-way sync:** adds, edits and deletes are synced between phones. Deleted bills go to the Drive bin, not hard-deleted.
- **Offline first:** everything is saved on the phone straight away. Uploads happen when you're online (when the app opens, after each save, or on pull-to-refresh).
- **Find bills fast:** search by store, product, invoice number, notes or GSTIN; filter by category; sort by date, recently added, amount or store. Bills are grouped by month.
- **At a glance:** total bills, amount spent this year, active warranties, and a "warranty ending soon" card (7–90 days, set in Settings).
- **Bill details:** swipe through photos, view full screen with pinch-zoom, share photos and details, open the bill in Google Drive, edit, delete.
- **PDF bills:** add a PDF (up to 15 MB); it is uploaded to the bill's Drive folder, previewed on the first page and opened in your PDF app. `bill.json` gets an optional `files` list (older versions ignore it).
- **Warranty reminders:** notifications 30, 7 and 1 day before a warranty ends, each switchable in Settings. A daily inexact check at 10:00 local time reads the phone's own bills (no network) and is re-armed after a restart.
- **Warranty filter and export:** All / Under warranty / Expiring / Expired on Home; Settings › Export writes every bill to a CSV file.
- **Item details (2.1.0):** optional fields per category (Vehicle, Electronics / Phones, Jewellery) and warranty terms (200 characters) on every bill, stored in `bill.json` under `details` and `warrantyTerms` (unknown keys survive edits; 2.0.0 apps ignore them).
- **Sound and touch (2.1.0):** short sounds and light haptics for moments (save, delete, toggles, Tally), with Sounds, Vibration and Show Tally switches. Silent mode stays silent; no new permission.
- **Settings:** account, backup status, open the Drive folder, reminders, warranty window (7–90 days), export, theme (system/light/dark), privacy policy.

## How the Google Drive storage works

| | |
|---|---|
| Scope | `drive.file` only. The app can see the files it creates and nothing else in the user's Drive. It's a non-sensitive scope, so there's no Google security assessment. |
| Sign-in | `Identity.getAuthorizationClient(...).authorize()` from play-services-auth 21.4.0. Google shows its own account picker and consent screen. |
| Restore | After sign-in, the app lists every `bill.json` it created (by `appProperties`), downloads the details, and fetches photos when they're first shown. |
| Conflicts | A change made on this phone always wins until it has been uploaded. Otherwise the newer `updatedAt` wins. |
| Sign out | Revokes the app's Drive access and clears the phone's copy. Bills stay in Drive. |

The code is in `data/BillRepository.kt` (sync), `drive/DriveApi.kt` (REST) and `drive/DriveAuth.kt` (sign-in).

## ⚠️ One-time Google Cloud setup (required before sign-in works)

Google only lets an app use Drive if the app's package name and signing certificate are registered in a Google Cloud project. Until you do this, tapping **Sign in** shows *"Google sign-in isn't set up for this build yet"*. Everything else in the app works without it.

1. Go to <https://console.cloud.google.com/> and create a project, e.g. **Wiz Bill Box**.
2. **APIs & Services › Library** → enable **Google Drive API**.
3. **APIs & Services › OAuth consent screen** (Google Auth Platform):
   - User type **External**, app name **Wiz Bill Box**, your support email, and the Wiz Labs logo.
   - Add the scope `.../auth/drive.file` (and `email` and `profile`).
   - Add your privacy-policy URL (host `privacy-policy.html`, e.g. on GitHub Pages).
   - While testing, add your own Gmail under **Test users**. Click **Publish app** before the Play release. `drive.file` doesn't need verification.
4. **Credentials › Create credentials › OAuth client ID › Android**, once for **each** signing key:
   - Package name: `com.wizlabs.billbox`
   - SHA-1, from the list below:

   | Build | Where to get the SHA-1 |
   |---|---|
   | Debug (this Mac) | `C8:BF:06:F2:51:54:19:44:49:F2:4F:7C:20:E0:3E:FF:26:EB:8D:EE` |
   | Release keystore (upload key, alias `wizfueldensity`) | `F1:81:C6:7C:2D:2B:C5:A2:41:CC:25:28:5D:D9:5D:37:E0:22:50:02` |
   | Google Play app signing key | `80:3F:65:D4:62:D6:65:C3:F3:DB:06:A0:A5:E6:8F:66:DE:3D:02:B1` |

   You don't need to put a client ID in the code. Google matches the app by package name and SHA-1.

## Build

The Gradle wrapper download is blocked on this Mac, so use the local Gradle:

```bash
~/.local/opt/gradle-8.11.1/bin/gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

Note that play-services-auth comes from Google Maven, so the first build needs internet. After that, `--offline` works.

Signed release builds come from GitHub Actions (`.github/workflows/android.yml`), using the `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` secrets. It uploads two artifacts: `Wiz Bill Box (<version>) APK` and `Wiz Bill Box (<version>) AAB`.

## Play Store

All listing assets are ready: icon, feature graphic and 8 screenshots in `store-assets/`, listing text and release notes in `fastlane/metadata/android/en-US/`, and step-by-step Play Console answers (including the Data safety form) in [`store-assets/PLAY_CONSOLE_GUIDE.md`](store-assets/PLAY_CONSOLE_GUIDE.md). Regenerate art with `store-assets/render.sh` (headless Chrome; sources `icon.svg`, `feature.html`, `frame.html`, `mascot/tally.svg`). Screenshots are real emulator captures (`store-assets/raw/`) of a debug-only demo mode: `tools/seed/make_seed.py` builds sample bills and `tools/seed/push_seed.sh` loads them (a `demo-mode` file in the app's storage turns off sync).


- **Data safety:** photos and the bill details the user enters are stored in the user's own Google Drive (encrypted in transit). No data is collected by or shared with Wiz Labs. No ads are shown in this version and there is no analytics.
- **Permissions:** `INTERNET` and `ACCESS_NETWORK_STATE` (Drive and Play update checks), `POST_NOTIFICATIONS` (warranty reminders), `RECEIVE_BOOT_COMPLETED` (re-arm the daily check). The camera is used through the system camera app, so the app doesn't request the camera permission. The gallery uses the system photo picker, so it doesn't request storage permission either.
- **Privacy policy:** `privacy-policy.html` (also bundled at `app/src/main/assets/` and shown in the app).

## Project layout

```
app/src/main/java/com/wizlabs/billbox/
  MainActivity.kt          navigation, Google consent launcher
  AppViewModel.kt          sign-in, sync scheduling, error messages
  model/Models.kt          Bill, BillPhoto, Category, PaymentMode, AppData
  data/BillRepository.kt   local edits + Drive sync (push, pull, deletes)
  data/Codec.kt            JSON for the local store and Drive bill.json
  data/Store.kt            atomic local JSON file
  data/Photos.kt           photo import (EXIF rotation, resize) and cached decoding
  drive/DriveApi.kt        minimal Drive v3 REST client
  drive/DriveAuth.kt       Google Identity AuthorizationClient wrapper
  ui/screens/              Welcome, Home, BillEditor, BillDetail, Settings/Privacy
  ui/mascot/ engine/       Tally (code-drawn) and its tested brain
  reminders/               WarrantyScheduler (pure), WarrantyAlarms, receivers
  data/Files.kt CsvExport  PDF storage + thumbnails, CSV writer
  com/wizlabs/ads|update   shared modules (never hand-edit; sync from wiz-ads / wiz-update)
```
