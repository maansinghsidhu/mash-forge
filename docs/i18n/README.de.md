# MashForge (`com.northfield.mashforge`)

**MashForge** ist das ultimative, 100 % offline fähige Profi-Labor für Heimbrau-Wasserchemie, Einmaischtemperatur und Refraktometer-ABV-Berechnung für Hobbybrauer und All-Grain-Enthusiasten, entwickelt nativ für Android in Kotlin und Jetpack Compose.

## 🧪 Hauptmerkmale

- **All-Grain-Wasserchemie & Salzlöser**: Berechnet die Restalkalität (RA) nach Palmer & Mosher ($\text{RA} = \text{Alkalinität}_{\text{CaCO}_3} - (\text{Ca}/3.5 + \text{Mg}/7.0)$), prognostiziert den Maische-pH-Wert aus der Lovibond-Säure des Malzes und gleicht Calcium-, Magnesium-, Natrium-, Chlorid-, Sulfat- und Bicarbonat-Ionen aus.
- **Salz- & Säure-Zugaben**: Dosiert Gips ($\text{CaSO}_4$), Calciumchlorid ($\text{CaCl}_2$), Bittersalz ($\text{MgSO}_4$), Milchsäure (88%) und Phosphorsäure präzise, um Zielprofile wie Burton, Pilsen oder München zu erreichen.
- **Einmaischtemperatur-Rechner**: Präzise Palmer-Malztemperatur- und Wasservolumenberechnungen mit thermischer Massenkorrektur.
- **Tinseth-IBU- & Morey-SRM-Schätzer**: Live-Hopfenausnutzung und Pintglas-Farbgradienten-Vorschau.
- **Sean Terrill Refraktometer-ABV-Rechner**: Exakte kubische Polynom-Würzekorrekturgleichung für vergorene Refraktometer-Brix-Messungen zur Bestimmung von Endvergärungsgrad (FG) und Alkoholgehalt (ABV) ohne Alkoholeinflussfehler.
- **Jetpack Glance Widget & Timer**: Startbildschirm-Widgets und Benachrichtigungen mit Countdowns für Maischerasten und Hopfengaben.
- **Optionales Pro-Sync**: Sicheres Cloud Firestore Multi-Device Brauprotokoll-Backup und Firebase AI Logic Wasseranalyse-Parser.

---

## 📐 Pure-Kotlin Domänenformeln

MashForge enthält robuste Pure-Kotlin-Domänenmodelle für Brauberechnungen:
1. **Palmer Restalkalität**: $\text{RA} = \text{Alkalinität} - \left(\frac{\text{Ca}}{3.5} + \frac{\text{Mg}}{7.0}\right)$
2. **Sean Terrill Refraktometer-Korrektur**: Kubische Polynomkorrektur für vergorene Würze-Brix zur Bestimmung von FG und ABV.
3. **Tinseth Hopfenausnutzung**: $\text{Ausnutzung} = 1.65 \times 0.000125^{\text{Kochminuten}} \times \frac{1 - e^{-0.04 \times \text{Minuten}}}{4.15} \times \text{Dichtefaktor}$

---

## 🔒 Datenschutzrichtlinie

MashForge verfügt über eine strikte Offline-First-Architektur. Alle Wasserberechnungen, Rezepte und Sude laufen zu 100 % offline auf dem Gerät. Wenn das optionale Cloud-Sync aktiviert ist, werden Daten sicher unter Ihrem mandantenbezogenen Firebase-Konto gespeichert.

Lesen Sie die [Datenschutzrichtlinie von Northfield Software Ltd](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge).

---

## 🚀 Build- & Testbefehle

```bash
# JVM-Unit-Tests ausführen
./gradlew testDebugUnitTest

# FOSS Debug-APK assemblieren
./gradlew assembleFossDebug
```
