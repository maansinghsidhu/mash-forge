# MashForge (`mash-forge`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #25 of 150 (Wave 1 · Position #25/30)
- **Package ID:** `com.northfield.mashforge`
- **Google Play Title (`<= 30` chars):** `MashForge: Homebrew Water Lab`
- **Cluster & Pillar:** `C3` — Specialty Beverage, Fermentation, Pizza, BBQ & Precision Culinary Labs (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **93/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `mash-forge-fgxbk`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `mash-forge`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Precision all-grain water chemistry, strike temp & refractometer ABV lab
- **Competitor Gap Verified:** Brewfather charges recurring annual subscriptions for core recipe limits and AI-backed tiers, while BeerSmith splits desktop, web, and mobile licenses with a dated Material 2 UI and clunky water-salt workflows. Homebrewers want a fast, offline-first water chemistry, strike-temp, and refractometer ABV workbench without account walls.
- **Primary ASO Keyword:** `homebrew water calculator`
- **Secondary ASO Keywords:** `refractometer abv calculator`, `all grain mash calculator`, `ibu srm beer recipe`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Split-Pane Brew-Day Lab & Stepper**
- **Design Archetype:** Tactile Instrument
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF6F0` · Dark Surface: `#120F0C`
  - Primary Accent: `#A34818` · Secondary Accent: `#2A6B5D`
- **Typography Pairing:** Space Grotesk (Display/Headers) + JetBrains Mono (Tabular Numerals & Ion Metrics) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Sulfate-to-Chloride balance spectrum slider paired with a live Morey SRM pint-glass gradient canvas and Ca/SO4/Cl ion gauge rings
- **Native Android Superpower:** Jetpack Glance Brew-Day Mash & Boil Step Widget plus Foreground Timer Notification with inline mash-rest and hop-addition actions
- **Permissions Policy:** `android.permission.POST_NOTIFICATIONS`

## 3. Core Pure-Kotlin Domain Engine
Palmer & Mosher residual alkalinity (RA = Alkalinity_CaCO3 - (Ca/3.5 + Mg/7.0)) and mash pH prediction from grain-bill Lovibond acidity; salt/acid addition solver (gypsum CaSO4, CaCl2, Epsom MgSO4, lactic 88%, phosphoric 10%) targeting sulfate-to-chloride balance; Palmer strike-water infusion formula; Tinseth IBU utilization; Morey SRM; and Sean Terrill cubic wort-correction equation for fermented refractometer Brix-to-FG/ABV.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline all-grain water salt/acid solver, strike-temp calculator, and Tinseth/Morey IBU-SRM estimator with zero login or ads
- Refractometer & hydrometer ABV calculator with fermented Brix wort correction and temperature compensation
- Interactive sulfate-to-chloride flavor balance bar and Lovibond SRM glass color swatch preview
- Unlimited local active brew-day session with BeerXML/CSV text summary share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`mashforge_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`mashforge_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`mashforge_pro_lifetime`): `$59.99`
- **Pro Features:**
- AI municipal water-report & grain-bill receipt parser via Firebase AI Logic (gemini-2.5-flash)
- Multi-device brew-house profile & batch log sync via Firebase Auth and Cloud Firestore
- Branded brew-day PDF spec sheet & batch BeerXML archive export
- Unlimited saved recipes, side-by-side water-profile comparison matrix, and historical attenuation analytics
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal BeerXML/grain-bill photo & water-report PDF/image extraction via gemini-2.5-flash structured JSON that auto-populates local municipal water ions (Ca, Mg, Na, Cl, SO4, HCO3) and malt-bill SRM/pH targets.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`brew_recipes`, `water_profiles`, `brew_sessions`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-water-salt-profile-and-strike-temp.yaml`
- `.maestro/02-refractometer-abv-correction-and-export.yaml`
- `.maestro/03-pro-water-report-ai-and-recipe-sync.yaml`
