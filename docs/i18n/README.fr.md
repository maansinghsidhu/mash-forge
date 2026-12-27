# MashForge (`com.northfield.mashforge`)

**MashForge** est le laboratoire professionnel ultime et 100 % hors-ligne de chimie de l’eau de brassage amateur, de température d’empâtage et de calcul d’ABV par réfractomètre pour les brasseurs artisanaux et passionnés all-grain, développé nativement pour Android en Kotlin et Jetpack Compose.

## 🧪 Caractéristiques Principales

- **Chimie de l’Eau All-Grain et Solveur de Sels** : Calcule l’alcalinité résiduelle (AR) selon les formules de Palmer et Mosher ($\text{AR} = \text{Alcalinité}_{\text{CaCO}_3} - (\text{Ca}/3.5 + \text{Mg}/7.0)$), prédit le pH de la maiche à partir de l’acidité Lovibond des malts et équilibre les ions calcium, magnésium, sodium, chlorure, sulfate et bicarbonate.
- **Ajout de Sels et d’Acides** : Dose le gypse ($\text{CaSO}_4$), le chlorure de calcium ($\text{CaCl}_2$), le sel d’Epsom ($\text{MgSO}_4$), l’acide lactique (88%) et l’acide phosphorique pour atteindre les profils cibles Burton, Pilsen ou Munich.
- **Calculateur de Température d’Empâtage** : Calculs précis de la température du grain et du volume d’eau de Palmer avec correction de masse thermique.
- **Estimateur d’IBU Tinseth et SRM Morey** : Utilisation du houblon en direct et aperçu du dégradé de couleur en verre pinte.
- **Calculateur ABV par Réfractomètre de Sean Terrill** : Équation polynomiale cubique exacte de correction du moût pour les lectures Brix de réfractomètre fermenté, permettant de calculer la densité finale (FG) et le taux d’alcool (ABV) exacts sans erreurs d’interférence d’alcool.
- **Widget Jetpack Glance et Minuteurs** : Widgets d’écran d’accueil et notifications persistantes avec compte à rebours pour les paliers d’empâtage et les ajouts de houblon.
- **Synchro Pro Optionnelle** : Sauvegarde sécurisée sur Cloud Firestore pour la synchronisation multi-appareils des brassins et analyseur de rapports d’eau par Firebase AI Logic.

---

## 📐 Formules de Domaine en Kotlin Pur

MashForge intègre des modèles de domaine robustes en Kotlin pur pour les calculs de brassage :
1. **Alcalinité Résiduelle de Palmer** : $\text{AR} = \text{Alcalinité} - \left(\frac{\text{Ca}}{3.5} + \frac{\text{Mg}}{7.0}\right)$
2. **Correction de Réfractomètre de Sean Terrill** : Correction polynomiale cubique pour les Brix de moût fermenté afin de déterminer la FG et l’ABV.
3. **Utilisation du Houblon de Tinseth** : $\text{Utilisation} = 1.65 \times 0.000125^{\text{MinÉbullition}} \times \frac{1 - e^{-0.04 \times \text{Minutes}}}{4.15} \times \text{FacteurGravité}$

---

## 🔒 Politique de Confidentialité

MashForge est construit avec une architecture stricte axée sur la confidentialité. Tous les calculs d’eau, recettes et registres de brassins s’exécutent 100 % hors-ligne sur l’appareil. Lorsque la synchronisation cloud optionnelle est activée, les données sont stockées en toute sécurité sous votre compte Firebase tenant-scoped.

Lisez la [Politique de Confidentialité de Northfield Software Ltd](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge).

---

## 🚀 Commandes de Build et Test

```bash
# Exécuter les tests unitaires JVM
./gradlew testDebugUnitTest

# Assembler l’APK FOSS debug
./gradlew assembleFossDebug
```
