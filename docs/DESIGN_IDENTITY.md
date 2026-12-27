# MashForge — Design Identity & Visual System

## 1. Design Archetype: Tactile Instrument
MashForge is engineered as a **Tactile Instrument** for precision all-grain brewers: a dark-roast & mash-copper benchtop meter brought to Android. Surfaces mimic unbleached brewer's grain ledger paper (`#FAF6F0`) in daylight and roasted chocolate-malt slate (`#120F0C`) in dark cellar mode, punctuated by `#A34818` Copper Mash Tun primary accents and `#2A6B5D` Hop Leaf Patina secondary controls.

## 2. Verified Color System (WCAG AA >= 4.5:1)
- **Light Mode**:
  - Background / Surface: `#FAF6F0` · Surface Container Low: `#F4EDE3` · Surface Container: `#ECE3D6` · Card: `#FFFFFF`
  - Primary: `#A34818` (`onPrimary = #FFFFFF`, contrast **6.00:1**; `#A34818` on `#FAF6F0` contrast **5.58:1**)
  - Secondary: `#2A6B5D` (`onSecondary = #FFFFFF`, contrast **6.25:1**; `#2A6B5D` on `#FAF6F0` contrast **5.82:1**)
  - On Surface: `#1C1612` (contrast **15.8:1**) · On Surface Variant: `#574B42` (contrast **7.6:1**)
  - Error: `#B3261E` (`onError = #FFFFFF`, contrast **6.4:1**)
- **Dark Mode**:
  - Background / Surface: `#120F0C` · Surface Container Low: `#1C1712` · Surface Container: `#251E17` · Card: `#30271F`
  - Primary: `#EC8E5C` (`onPrimary = #240D03`, contrast **7.1:1**; `#EC8E5C` on `#120F0C` contrast **7.4:1**)
  - Primary Container: `#A34818` (`onPrimaryContainer = #FFFFFF`, contrast **6.00:1**)
  - Secondary: `#5AB8A3` (`onSecondary = #06211B`, contrast **7.8:1**; `#5AB8A3` on `#120F0C` contrast **8.1:1**)
  - Secondary Container: `#2A6B5D` (`onSecondaryContainer = #FFFFFF`, contrast **6.25:1**)
  - On Surface: `#F5EFE6` (contrast **16.1:1**) · On Surface Variant: `#CBBFB2` (contrast **10.2:1**)
- **Material You Dynamic Color**: Supported as an opt-in toggle in Settings (`false` by default) so MashForge's Copper & Hop Patina instrument identity remains unmistakable on first launch.

## 3. Typography & Tabular Numerals
- **Display & Headings**: `Space Grotesk` (`Regular`, `Medium`, `Bold`) bundled in `res/font/`.
- **Telemetry, Ion Readouts, SG/Brix/ABV & Timers**: `JetBrains Mono` (`Regular`, `Medium`, `Bold`) with `fontFeatureSettings = "tnum"` on every numeric readout so live slider scrubs and countdown ticks never jitter horizontally.

## 4. Navigation Paradigm: Split-Pane Brew-Day Lab & Stepper
- **Zero login wall, instant offline benchtop value** on launch.
- **4-Stage Brew-Day Stepper Rail**:
  1. `1. Water & Salts` — Municipal source ions, interactive `SO4:Cl` spectrum & ion gauge rings, gypsum/CaCl2/Epsom/acid solver, AI water report scanner (Pro).
  2. `2. Mash & Strike` — Grain bill Lovibond acidity, Palmer strike-water infusion calculator, mash-rest timer & live notification trigger.
  3. `3. Boil & SRM` — Hop schedule with Tinseth IBU utilization, Morey SRM pint-glass canvas preview, boil timer & BeerXML/PDF brew sheet export.
  4. `4. Gravity & Log` — Sean Terrill cubic fermented refractometer Brix-to-FG/ABV correction, hydrometer temperature compensation, batch log & cloud sync.
- **Adaptive Split-Pane**: On compact phones (`< 600dp`), the live instrument visualizer anchors at the top of the lab step with concise telemetry strip; on tablets/landscape (`>= 600dp`), the live Instrument Canvas & Brew Summary stay pinned in the left pane while controls scroll independently on the right.

## 5. Signature Custom Compose Canvas & Haptics
- **Interactive Sulfate-to-Chloride (`SO4:Cl`) Spectrum Slider + Morey SRM Pint-Glass Canvas + `Ca / SO4 / Cl` Ion Gauge Rings**:
  - Scrubbing the spectrum bar fires `HapticFeedbackType.TextHandleMove` across malty (`1:3`) to crisp (`4:1`) detents while updating salt grams (`g`), Residual Alkalinity (`ppm as CaCO3`), predicted mash pH, and the live pint-glass SRM fill gradient in real time.

## 6. Native Android Superpowers
- **Jetpack Glance Brew-Day Mash & Boil Step Widget** (`BrewDayWidget`) displaying active batch name, current step, target temp/timer, and predicted mash pH with one-tap `Next Step` & `Open Lab` controls.
- **Ongoing Brew-Day Timer Notification** (`POST_NOTIFICATIONS`) with inline `Next Rest` and `Log Hop` quick actions via `BroadcastReceiver`.

## 7. Accessibility & Font Scale Resilience
- All touch targets `>= 48.dp`, full `contentDescription` and `testTag` semantics (`testTagsAsResourceId = true` on root), edge-to-edge `WindowInsets`, and `FlowRow`/flexible wrapping verified up to `1.5x` (`150%`) `fontScale`.
