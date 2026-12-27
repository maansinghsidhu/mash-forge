# Politique de Confidentialité — MashForge

**Date d’effet :** 27 décembre 2026
**Paquet :** `com.northfield.mashforge`
**Développeur :** Northfield Software LTD (Maani Singh)
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, R-U
**Contact Support & Confidentialité :** `maanindersinghsidhu@gmail.com`

---

## 1. Architecture 100 % Hors-Ligne et Garantie Sans Traçage

MashForge est conçu de manière à ce que chaque fonctionnalité principale de chimie de l’eau, de température d’empâtage, d’amertume et de couleur d’ébullition, d’ABV par réfractomètre, de recettes et de minuteurs fonctionne **100 % hors-ligne** sans mur d’inscription, sans SDK publicitaire tiers et sans SDK d’analyse comportementale ou de suivi des plantages.

## 2. Données Stockées Localement sur Votre Appareil

Toutes les recettes, profils d’eau municipaux personnalisés, registres de brassins, préférences d’unités et état actif des minuteurs sont stockés localement sur votre appareil dans le stockage chiffré du système d’exploitation (base de données SQLite `Room` et préférences `DataStore`). La désinstallation de l’application ou l’effacement du stockage supprime définitivement les données locales, sauf si vous choisissez d’activer la synchronisation cloud.

## 3. Fonctionnalités Optionnelles sous Votre Contrôle

- **Connexion Google optionnelle et Synchro Cloud Firestore (Pro) :** Si vous choisissez de vous connecter via Google Credential Manager, l’authentification est limitée au tenant isolé d’Identity Platform de MashForge et stockée dans notre base de données Cloud Firestore (`mash-forge`) strictement sous votre ID utilisateur (`uid`) pour sauvegarder et synchroniser vos recettes sur vos appareils. Vous pouvez vous déconnecter à tout moment dans **Paramètres et Synchronisation** ou demander la suppression des enregistrements cloud via `maanindersinghsidhu@gmail.com`.
- **Scanner IA d’Eau et de Malts optionnel (Pro) :** Lorsque vous soumettez explicitement du texte collé ou choisissez une image dans le scanner d’eau, cette charge utile est envoyée de manière transitoire via Firebase AI Logic (`gemini-2.5-flash`) uniquement pour renvoyer des données structurées d’ions et de malts. MashForge ne vend ni ne conserve les photos soumises pour l’entraînement de modèles en dehors des conditions de l’API Google Cloud.
- **Google Play Billing :** Les abonnements et les accès Pro à vie sont traités directement par la bibliothèque Google Play Billing Library v8. MashForge n’accède jamais et ne stocke jamais les détails de cartes de paiement.
- **Autorisations :** Seule l’autorisation `POST_NOTIFICATIONS` (invite optionnelle sous Android 13+ lors du lancement d’un minuteur de brassage) est demandée pour garder visibles les paliers d’empâtage et comptes à rebours de houblon pendant que vous brassez.

## 4. Suppression des Données et Contact

Pour exporter, consulter ou supprimer vos données de brassage synchronisées dans le cloud, envoyez un e-mail à `maanindersinghsidhu@gmail.com` avec l’e-mail de votre compte Google ou votre identifiant d’utilisateur connecté.
