# Informativa sulla Privacy — MashForge

**Data di entrata in vigore:** 27 dicembre 2026
**Pacchetto:** `com.northfield.mashforge`
**Sviluppatore:** Northfield Software LTD (Maani Singh)
**Indirizzo Registrato:** 89 Queens Head Road, Birmingham, UK
**Contatto Supporto e Privacy:** `maanindersinghsidhu@gmail.com`

---

## 1. Architettura Offline-First e Garanzia Zero Tracciamento

MashForge è progettato in modo che ogni funzionalità principale (chimica dell'acqua, temperatura di strike, amaro/colore in bollitura, ABV con rifrattometro, ricette e timer) funzioni **al 100% offline**, senza barriere di account, senza SDK pubblicitari di terze parti e senza SDK di analisi comportamentale o tracciamento dei crash.

## 2. Dati Memorizzati Localmente sul Dispositivo

Tutte le ricette, i profili di acqua di rete personalizzati, i log di cotta, le preferenze di unità di misura e lo stato attivo del timer del giorno di cotta sono memorizzati localmente sul dispositivo nello spazio di archiviazione dell'app crittografato dal sistema operativo (database SQLite `Room` e preferenze `DataStore`). Disinstallare l'app o cancellare la memoria dell'app rimuove permanentemente i dati locali, a meno che non si scelga esplicitamente di abilitare la Sincronizzazione Cloud.

## 3. Funzionalità Opzionali sotto il Vostro Controllo

- **Accesso Google opzionale e sincronizzazione Cloud Firestore (Pro):** Se scegliete di accedere con Google Credential Manager, l'autenticazione è circoscritta al tenant isolato della Identity Platform di MashForge e memorizzata nel nostro database Cloud Firestore denominato (`mash-forge`) rigorosamente sotto il vostro ID utente (`uid`) per eseguire il backup e sincronizzare le vostre ricette tra i vostri dispositivi. Potete disconnettervi in qualsiasi momento in **Impostazioni lab e cloud sync** o richiedere la cancellazione dei record cloud tramite `maanindersinghsidhu@gmail.com`.
- **Scanner IA opzionale per rapporti acqua e malti (Pro):** Quando inviate esplicitamente del testo incollato o scegliete un'immagine nello Scanner per rapporti acqua IA, tale payload viene inviato in modo transitorio tramite Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per restituire dati strutturati su ioni e malti. MashForge non vende né conserva le foto inviate per l'addestramento dei modelli al di fuori dei termini delle API di Google Cloud.
- **Google Play Billing:** Gli abbonamenti e le licenze Pro a vita sono elaborati direttamente dalla libreria Google Play Billing v8. MashForge non accede mai né memorizza i dettagli delle carte di pagamento.
- **Autorizzazioni:** Viene richiesto solo `POST_NOTIFICATIONS` (richiesta di runtime opzionale su Android 13+ all'avvio di un timer di cotta) affinché i conti alla rovescia attivi del mash e del luppolo rimangano visibili durante la brassatura.

## 4. Cancellazione dei Dati e Contatti

Per esportare, revisionare o eliminare i vostri dati di cotta sincronizzati sul cloud opzionale, inviate un'email a `maanindersinghsidhu@gmail.com` indicando l'email del vostro account Google o l'identificativo utente con cui avete effettuato l'accesso.
