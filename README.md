# Cockroach Tailoring Measurements

Real Android app for tailors — a measurement book (naap kitab).
Unlimited customer entries, Gmail login, cloud sync. Phone kharab ho
ya naya phone lo: app install karke usi Gmail se login karo to purani
kitab wapas mil jayegi. Any tailor who installs it adds his OWN shop
name + shop photo. English + Roman Urdu, toggle in the menu
(default Roman Urdu).

- **Package:** `com.cockroach.tailoringmeasurements` — app name
  "Cockroach Tailoring Measurements"
- **Stack:** Kotlin + Jetpack Compose, minSdk 26 / targetSdk 34,
  AGP 8.5.2 + Kotlin 2.0.0 + Gradle 8.7 (same as Cockroach Cloner)
- **UI:** bilingual (English / Roman Urdu), big readable text,
  dark green + ivory + gold
- **Backend:** Firebase Auth (Google sign-in) + Cloud Firestore
  (`users/{uid}/entries`, fields in order: numberShumar, name,
  lambai, tera, bazo, chati, kamer, hip, gala, ghehra, shalwar,
  poncha, otherDetails, createdAt, updatedAt) + shop profile
  (`users/{uid}/profile/shop`: shopName + shopImageBase64 — the shop
  photo is stored as a base64 JPEG string, max 512px, quality 70,
  well under Firestore's 1 MB document limit, so it syncs with the
  Gmail login. NO Firebase Storage is used — Storage now needs a
  paid Blaze billing account, and this app stays 100% free.)
  Firestore offline persistence is ON — the book works without
  internet and syncs when back online. No ads. No photo attach on
  entries in v1. No prices anywhere.
- **Repo:** https://github.com/usmanbalouch2762/cockroach-tailoring-measurements (PRIVATE)
- **Screens:** Gmail sign-in → book list (shop cover on top, search
  by name or number, + button) → entry editor (all 13 fields in the
  user's exact order, Number Shumar auto = highest + 1, editable) →
  shop profile (shop name + photo from gallery) → menu: shop profile,
  language toggle, logout.

## Build

GitHub Actions builds the APK (`./gradlew assembleDebug`) and attaches
`Cockroach-Tailoring-Measurements.apk` to a GitHub Release — that release
link is a free direct download. Local `./gradlew` build does NOT work on
the agent VM (Java cannot open TCP sockets there); Actions is the only
build route.

## Signing — IMPORTANT

Every build is signed with the **bundled** debug keystore
(`app/src/main/assets/debug.keystore`, alias `cockroach-debug`,
password `cockroach`) so the APK signature is identical on every build.
Its fingerprints (same keystore as the Cloner):

- **SHA-1:** `83:7D:31:1E:B3:D1:8D:0A:A3:80:3D:51:9F:8B:BB:78:EC:0F:00:6C`
- **SHA-256:** `A2:4D:8C:96:AE:89:E1:50:0A:1D:5D:AF:6D:06:3B:A0:C4:A0:CF:B6:21:B3:95:63:A4:90:23:A1:29:9A:7A:BB`

Register the SHA-1 in the Firebase console (step 3 below) — Google
Sign-In fails with error 10 if the APK signature does not match the
registered SHA-1. This is a DEBUG key only; a Play Store release would
need a separate release key.

## Setup still needed (browser work — do in this order)

### 1. Firebase project — DONE

Project **Cockroach Tailoring Measure** (`cockroach-tailoring-measure`,
Google sign-in ON, Firestore production nam5 + own-data-only rules
published, Android app `com.cockroach.tailoringmeasurements`
registered with the SHA-1/SHA-256 above, `google-services.json` in
`app/` and pushed). **No Cloud Storage — it now needs a paid Blaze
billing account, so the shop photo is base64 in Firestore instead.**

### 2. Enable Auth + Firestore in that project

- **Build → Authentication → Sign-in method → Google → Enable → Save.**
- **Build → Firestore Database → Create database → Production mode →
  location nam5 (or nearest) → Create.**

### 3. Add the Android app + SHA-1, download google-services.json

- Project settings → Your apps → Android → package name
  `com.cockroach.tailoringmeasurements`, app nickname "Cockroach
  Tailoring Measurements" → Register.
- Add BOTH fingerprints: SHA-1 `83:7D:31:1E:B3:D1:8D:0A:A3:80:3D:51:9F:8B:BB:78:EC:0F:00:6C`
  and SHA-256 `A2:4D:8C:96:AE:89:E1:50:0A:1D:5D:AF:6D:06:3B:A0:C4:A0:CF:B6:21:B3:95:63:A4:90:23:A1:29:9A:7A:BB`.
- Download **google-services.json** → put it at `app/google-services.json`
  in this repo (private repo — its keys are public project identifiers,
  same as the Methods Firebase API key; never treat as a secret to rotate)
  → push to GitHub. **Without this file the Actions build FAILS**
  ("google-services.json is missing") — that is expected until this step
  is done.

### 4. Publish the Firestore rules

- Firestore Database → Rules → paste the contents of `firestore.rules`
  from this repo → Publish. (Each tailor can read/write only their own
  entries and their own shop profile.)

### 5. GitHub Actions workflow file (cannot be pushed by API)

The API token lacks the `workflow` scope — the Contents/Git Data APIs
404 for `.github/workflows/`. Add `.github/workflows/build_apk.yml`
(the file in this repo) via the **GitHub web UI** in browser profile
**"GitHub Main"**, signed in as usmanbalouch2762
(repo → Add file → Create new file → paste → Commit). If sign-in asks
for a device-verification code, the user must send a FRESH code quickly.
Once the file is in, the workflow runs on the next push — or trigger it
manually from Actions → Build Cockroach Tailoring Measurements APK →
Run workflow.

### 6. Download the APK

Actions run → Artifacts → `Cockroach-Tailoring-Measurements` (or the
auto-created Release) → save as
`~/workspace/your_files/Cockroach-Tailoring-Measurements.apk` → send to
the user as a WhatsApp attachment.

## Publish (free, no Play Store)

- **GitHub Releases** — free direct download link (automatic, step 5).
- **APKPure** — free developer account (developer.apkpure.com), APK
  upload free, review typically 24–48h. (Verified 2026-11-26: Aptoide
  is NOT free anymore for manual submissions — it needs a paid
  subscription for apps not already on Google Play — so APKPure is
  the free store route.)
- Play Store listing itself costs a $25 one-time Google developer fee
  (needs a card) — only later if the user wants it.
