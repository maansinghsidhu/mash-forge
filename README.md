# MashForge (`com.northfield.mashforge`)

**MashForge** is a professional, offline-first homebrew water chemistry, strike temperature, and refractometer ABV calculation laboratory built natively for Android in Kotlin and Jetpack Compose.

## 🧪 Core Features

- **All-Grain Water Chemistry & Salt Solver**: Computes residual alkalinity (RA) using Palmer & Mosher equations (`RA = Alkalinity_CaCO3 - (Ca/3.5 + Mg/7.0)`), predicts mash pH from malt bill Lovibond acidity, and balances calcium, magnesium, sodium, chloride, sulfate, and bicarbonate ion ratios.
- **Salt & Acid Additions**: Doses Gypsum ($\text{CaSO}_4$), Calcium Chloride ($\text{CaCl}_2$), Epsom Salt ($\text{MgSO}_4$), Lactic Acid (88%), and Phosphoric Acid to hit target Burton, Pilsen, or Munich profiles.
- **Strike Temperature Calculator**: Precise Palmer grain temperature and water volume calculations with thermal mass correction.
- **Tinseth IBU & Morey SRM Estimator**: Live hop utilization and pint-glass color gradient preview.
- **Sean Terrill Refractometer ABV Calculator**: Exact cubic polynomial wort-correction equation for fermented refractometer Brix readings to calculate accurate Final Gravity (FG) and Alcohol By Volume (ABV) without alcohol interference errors.
- **Jetpack Glance Widget & Timers**: Home screen widgets and foreground notifications with countdowns for mash rests and hop additions.
- **Optional Pro Sync**: Secure Cloud Firestore multi-device brew log backup and Firebase AI Logic photo receipt / water report parser.

---

## 📐 Pure-Kotlin Domain Formulas

MashForge embeds robust, pure-Kotlin domain models for brewing calculations:
1. **Palmer Residual Alkalinity**: $\text{RA} = \text{Alkalinity} - \left(\frac{\text{Ca}}{3.5} + \frac{\text{Mg}}{7.0}\right)$
2. **Sean Terrill Refractometer Correction**: Cubic polynomial correction for fermented wort Brix to determine FG and ABV.
3. **Tinseth Hop Utilization**: $\text{Utilization} = 1.65 \times 0.000125^{\text{BoilMin}} \times \frac{1 - e^{-0.04 \times \text{Minutes}}}{4.15} \times \text{GravityFactor}$

---

## 🔒 Privacy Policy

MashForge is built with a strict privacy-first architecture. All water calculations, recipes, and brew logs run entirely offline on-device. When optional cloud sync is enabled, data is securely stored under your tenant-scoped Firebase account.

Read the full [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge).

---

## 🚀 Build & Test Commands

```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Assemble FOSS debug APK
./gradlew assembleFossDebug
```
