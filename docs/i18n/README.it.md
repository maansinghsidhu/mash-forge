# MashForge (`com.northfield.mashforge`)

**MashForge** è un laboratorio professionale, offline-first, per la chimica dell'acqua di birrificazione domestica, la temperatura di ammostamento e il calcolo dell'ABV con rifrattometro, sviluppato nativamente per Android in Kotlin e Jetpack Compose.

## 🧪 Caratteristiche Principali

- **Chimica dell'acqua All-Grain e solutore sali**: Calcola l'alcalinità residua (RA) usando le equazioni di Palmer & Mosher (`RA = Alkalinity_CaCO3 - (Ca/3.5 + Mg/7.0)`), predice il pH del mash dall'acidità Lovibond dei malti e bilancia i rapporti degli ioni calcio, magnesio, sodio, cloruro, solfato e bicarbonato.
- **Aggiunte di Sali e Acidi**: Dosa gesso ($\text{CaSO}_4$), cloruro di calcio ($\text{CaCl}_2$), sale di Epsom ($\text{MgSO}_4$), acido lattico (88%) e acido fosforico per centrare i profili target Burton, Pilsen o Monaco.
- **Calcolatore della Temperatura di Strike**: Calcoli precisi della temperatura dei grani e del volume d'acqua secondo Palmer con correzione della massa termica.
- **Estimatore IBU Tinseth & SRM Morey**: Utilizzo del luppolo in tempo reale e anteprima del gradiente di colore del bicchiere.
- **Calcolatore ABV Rifrattometro Sean Terrill**: Esatta equazione polinomiale cubica di correzione del mosto fermentato per letture Brix del rifrattometro per calcolare con precisione la densità finale (FG) e il grado alcolico (ABV) senza errori dovuti all'interferenza dell'alcol.
- **Widget Jetpack Glance e Timer**: Widget per la schermata home e notifiche in primo piano con conto alla rovescia per i riposi del mash e le aggiunte di luppolo.
- **Sincronizzazione Pro Opzionale**: Backup sicuro su cloud Firestore multi-dispositivo dei log di cotta e parser di foto ricevute / rapporti sull'acqua con Firebase AI Logic.

---

## 📐 Formule di Dominio in Puro Kotlin

MashForge incorpora modelli di dominio robusti in puro Kotlin per i calcoli birrari:
1. **Alcalinità Residua di Palmer**: $\text{RA} = \text{Alkalinity} - \left(\frac{\text{Ca}}{3.5} + \frac{\text{Mg}}{7.0}\right)$
2. **Correzione Rifrattometro Sean Terrill**: Correzione polinomiale cubica per i Brix del mosto fermentato per determinare FG e ABV.
3. **Utilizzo Luppolo Tinseth**: $\text{Utilization} = 1.65 \times 0.000125^{\text{BoilMin}} \times \frac{1 - e^{-0.04 \times \text{Minutes}}}{4.15} \times \text{GravityFactor}$

---

## 🔒 Informativa sulla Privacy

MashForge è costruito con un'architettura rigorosamente incentrata sulla privacy. Tutti i calcoli dell'acqua, le ricette e i log di cotta vengono eseguiti interamente offline sul dispositivo. Quando la sincronizzazione cloud opzionale è abilitata, i dati sono memorizzati in modo sicuro sotto il vostro account Firebase con ambito tenant.

Leggi l'Informativa sulla Privacy completa di [Northfield Software Ltd](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge).

---

## 🚀 Comandi di Compilazione e Test

```bash
# Esegui unit test JVM
./gradlew testDebugUnitTest

# Compila l'APK FOSS di debug
./gradlew assembleFossDebug
```
