# Progetto Collateral Protect

# Obiettivo

Creare un’applicazione che aiuta gli utenti/investitori che usano i protocolli DeFi (Finanza decentralizzata) di borrow/landing, a preservare il loro capitale minimizzando i rischi di liquidazione (perdita del collaterale).

## Spiegazione

### Cosa sono i protocolli DeFi di borrowing/landing?

Sono delle piattaforme che sfruttano la tecnologia della blockchain per permettere agli utenti/investitori o, a chi semplicemente possiede criptovalute, di dare o prendere in prestito denaro e/o crypto.  Ogni operazione di borrow/land si chiama “position”. Ogni “position” ha un indice (Health value) che indica il rischio di liquidazione.

Motivi per cui questi protocolli vengono utilizzati:

- Un investitore ha bisogno di soldi (Euro/Dollari). L’investitore potrebbe prendere un prestito lasciando come collaterale una valuta(investimento) che possiede.
- Un investitore potrebbe guadagnare interessi dando in prestito una valuta che possiede.
- (Avanzato) Un investitore “prevede” che una valuta sta per perdere valore. Prende in prestito quella valuta e la vende nel mercato. Aspetta che la valuta perda valore per poi ricomprarla ad un prezzo piu’ basso restituendo il prestito e incassando il resto. Esempio concreto (ipotetico):
    - ValutaX costa 100$, l’utente ne prende in prestito una
    - Vende la ValutaX per 100$ e aspetta che il prezzo scenda
    - Prezzo della ValutaX scende a 80$, l’utente ne compra una
    - Restituisce la valuta, e tiene per se il resto di 20$.
- Per questi operazioni non c’e’ bisogno di autorizzazioni.

### Punti deboli e i rischi che questi protocolli portano.

- Rischio:
    - Sappiamo che quando si prende un prestito bisogna prima bloccare un collaterale. Se il collaterale perde valore, scatta una liquidazione istantanea (il collaterale viene venduto in automatico per ripagare il debito). Questo vuol dire che l’investitore perde il collaterale.
- Punti deboli:
    - Non hanno dei meccanismi di notifica per avvisare gli utenti in tempo reale quando ci sono rischi o anomalie.
    - Non offrono meccanismi di assistenza.

### Come Collateral Protect aiuterà questi utenti/investitori

- Ci sono piu’ protocolli DeFi di landing che un utente usa contemporaneamente. Per ora la nostra app avrà la possibilità di visualizzerà tutte le “position” che un certo utente ha nei diversi protocolli. Noi useremo il protocollo MoonWell (piu’ avanti si aggiungeranno piu protocolli)
- Ci sara’ il meccanismo di notifica, per avvisare l’utente in tempo per prevenire le perdite.
- Ci saranno dei meccanismi di difesa che aiuteranno gli utenti a migliorare la situazione delle “position”. Esempio:
    - Se una certa “position” sta per entrare un punto critico, il meccanismo calcolerà qual e’ la somma minima da ripagare per abbassare il rischio o aggiungere al collaterale (sistemare Health value).
    - Ogni utente può scegliere quanto e’ disposto rischiare (aggressivo-moderato-difensivo), cosi il meccanismo assiste quel utente rispettivamente
        - Esempio: Se un utente ha una position aperta che ha il rischio moderato però vuole diventare piu difensivo, cambia il suo stato in difensivo e il meccanismo calcolerà i cambiamenti da fare per portare la position in uno stato piu difensivo.

# Dettagli Tecnici

## Flusso Utente Semplice

L'utente avvia il bot Telegram e si registra creando un profilo personalizzato. Fornisce l'indirizzo del suo wallet DeFi, e il sistema salva i dati in un database leggero. Subito dopo, il backend inizia a interrogare la blockchain per recuperare tutte le posizioni attive (nel protocollo Moonwell): asset depositati, prestiti aperti, stato del mercato ecc.

## Monitoraggio Continuo

Ogni 15 minuti, il backend Java scandisce per ogni utente lo stato di tutte le posizioni attive, calcolando il livello di rischio in base alla volatilità. Se rileva pericoli imminenti, invia notifiche Telegram dettagliate (alert).

## Meccanismi di Difesa

L'utente può ignorare l'alert o richiedere calcoli avanzati: se l’utente chiede assistenza, il backend esegue ulteriori calcoli e suggerisce azioni di protezione come "ripaga X $ di debito" o "aggiungi Y di $ di collaterale" per stabilizzare la posizione. Queste opzioni minimizzano le perdite e ottimizzano il capitale.

## Profilo Rischio Personalizzato

Ogni utente imposta il proprio "Risk Appetite" (Aggressive, Moderate, Defensive). Il backend adatta i calcoli di conseguenza. Ad esempio per un profilo “Defensive” propone mosse conservative permettendo cambi dinamici per maggiore sicurezza.

| Profilo | HF Target | Buffer contro Drop Prezzo | Esempio Uso |
| --- | --- | --- | --- |
| Aggressive | 1.2-1.5 | 20-33% | Massima leva, monitora costante |
| Moderate | 1.5-2.0 | 33-50% | Equilibrio rischio/rendimento |
| Defensive | 2.0-3.0+ | 50-66%+ | Priorità sicurezza, volatilità alta |

**Perché ogni 5 Minuti?*

- **Volatilità crypto**: Prezzi possono crollare del 20-30% in 10-15 minuti (es. LUNA 2022, ETH flash crash), rendendo 15min troppo lenti per alert tempestivi.
- **Liquidazioni istantanee**: triggera HF≤1; 5min cattura il 90% dei rischi imminenti.

## Architettura

- **Frontend**: Bot Telegram per interazioni naturali (registrazione, alert, comandi).
    - Anche per garantire la sicurezza nell’autenticazione.
- **Backend Java**: Gestisce query MoonWell, polling ogni 5', calcoli rischio e notifiche.
- **Database**: NoSQL: Salva profili.

---
# Curiosità

Nel file Tesi_GJopalaj.pdf trovate lo studio per intero.
