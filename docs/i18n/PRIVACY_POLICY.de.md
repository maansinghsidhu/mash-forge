# Datenschutzrichtlinie — MashForge

**Gültig ab:** 27. Dezember 2026
**Paket:** `com.northfield.mashforge`
**Entwickler:** Northfield Software LTD (Maani Singh)
**Registrierte Adresse:** 89 Queens Head Road, Birmingham, UK
**Support- & Datenschutz-Kontakt:** `maanindersinghsidhu@gmail.com`

---

## 1. 100 % Offline-Architektur & Keine-Verfolgung-Garantie

MashForge ist so konzipiert, dass jede Kernfunktion für Wasserchemie, Einmaischtemperatur, Bitterkeit & Farbe, Refraktometer-ABV, Rezepte und Timer **100 % offline** und ohne Account-Zwang, ohne Werbe-SDKs von Drittanbietern und ohne Verhaltens- oder Absturz-Tracking-SDKs funktioniert.

## 2. Lokal auf Ihrem Gerät Gespeicherte Daten

Alle Rezepte, benutzerdefinierten Quellwasserprofile, Sude, Einheiteneinstellungen und der aktive Timer-Status werden lokal auf Ihrem Gerät im verschlüsselten App-Speicher des Betriebssystems gespeichert (`Room`-SQLite-Datenbank und `DataStore`-Einstellungen). Das Deinstallieren der App oder das Löschen der App-Daten entfernt lokale Daten dauerhaft, es sei denn, Sie aktivieren explizit das Cloud-Sync.

## 3. Optionale Funktionen unter Ihrer Kontrolle

- **Optionaler Google-Login & Cloud Firestore Sync (Pro):** Wenn Sie sich mit Google Credential Manager anmelden, ist die Authentifizierung auf den isolierten Identity Platform-Tenant von MashForge beschränkt und wird in unserer Cloud Firestore-Datenbank (`mash-forge`) streng unter Ihrer Benutzer-ID (`uid`) gespeichert, um Ihre Rezepte geräteübergreifend zu sichern und zu synchronisieren. Sie können sich jederzeit unter **Lab-Einstellungen & Cloud Sync** abmelden oder die Löschung von Cloud-Datensätzen über `maanindersinghsidhu@gmail.com` anfordern.
- **Optionaler KI-Wasser- & Malzscanner (Pro):** Wenn Sie explizit eingefügten Berichtstext absenden oder ein Bild im Wasser-Scanner auswählen, wird dieser Inhalt vorübergehend über Firebase AI Logic (`gemini-2.5-flash`) gesendet, ausschließlich um strukturierte Ionen- und Malzdaten zurückzugeben. MashForge verkauft oder speichert eingereichte Fotos nicht zum Zweck des Modelltrainings außerhalb der Google Cloud API-Bedingungen.
- **Google Play Billing:** Abonnements und lebenslange Pro-Berechtigungen werden direkt über die Google Play Billing Library v8 abgewickelt. MashForge greift niemals auf Zahlungskartendaten zu und speichert diese auch nicht.
- **Berechtigungen:** Es wird lediglich `POST_NOTIFICATIONS` angefordert (optionaler Android 13+-Laufzeitdialog beim Starten eines Brautimers), um Maischerasten und Hopfen-Countdowns während des Brauens sichtbar zu halten.

## 4. Datenlöschung & Kontakt

Um Ihre in der Cloud synchronisierten Braudaten zu exportieren, einzusehen oder zu löschen, senden Sie eine E-Mail an `maanindersinghsidhu@gmail.com` mit Ihrer Google-Konto-E-Mail oder Ihrer angemeldeten Benutzerkennung.
