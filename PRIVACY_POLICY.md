# Privacy Policy — MashForge

**Effective Date:** December 27, 2026
**Package:** `com.northfield.mashforge`
**Developer:** Northfield Software LTD (Maani Singh)
**Registered Address:** 89 Queens Head Road, Birmingham, UK
**Support & Privacy Contact:** `maanindersinghsidhu@gmail.com`

---

## 1. Offline-First Architecture & Zero Tracking Guarantee

MashForge is engineered so that every core water-chemistry, strike-temperature, boil bitterness/color, refractometer ABV, recipe, and timer feature works **100% offline** with no account wall, no third-party advertising SDKs, and no behavioral analytics or crash-tracking SDKs.

## 2. Data Stored Locally on Your Device

All recipes, custom municipal water profiles, batch logs, unit preferences, and active brew-day timer state are stored locally on your device inside encrypted-by-OS app storage (`Room` SQLite database and `DataStore` preferences). Uninstalling the app or clearing app storage permanently removes local data unless you explicitly choose to enable Cloud Sync.

## 3. Optional Features You Control

- **Optional Google Sign-In & Cloud Firestore Sync (Pro):** If you choose to sign in with Google Credential Manager, authentication is scoped to MashForge's isolated Identity Platform tenant and stored in our named Cloud Firestore database (`mash-forge`) strictly under your user ID (`uid`) to back up and synchronize your recipes across your devices. You may sign out at any time in **Lab Settings & Cloud Sync** or request cloud record deletion via `maanindersinghsidhu@gmail.com`.
- **Optional AI Water Report & Grain Scanner (Pro):** When you explicitly submit pasted report text or choose an image in the AI Water Report Scanner, that payload is sent transiently via Firebase AI Logic (`gemini-2.5-flash`) solely to return structured ion and grain data. MashForge does not sell or retain submitted photos for model training outside Google Cloud API terms.
- **Google Play Billing:** Subscription and lifetime Pro entitlements are processed directly by Google Play Billing Library v8. MashForge never accesses or stores raw payment card details.
- **Permissions:** Only `POST_NOTIFICATIONS` (optional Android 13+ runtime prompt when starting a brew timer) is requested so active mash-rest and hop countdowns stay visible while brewing.

## 4. Data Deletion & Contact

To export, review, or delete your optional cloud-synced brew data, email `maanindersinghsidhu@gmail.com` with your Google account email or signed-in user identifier.
