# Awesome Pizza

Benvenuto nel repository del backend di **Awesome Pizza**, un portale per la gestione degli ordini di una pizzeria.

## Descrizione del Progetto

Il progetto nasce dall'esigenza della pizzeria "Awesome Pizza" di gestire gli ordini dei propri clienti in modo efficiente.
In questa prima iterazione di sviluppo, ci concentriamo sulla realizzazione delle **API REST** necessarie per il funzionamento del sistema, senza interfaccia grafica.

### Requisiti Funzionali

Il sistema è progettato per soddisfare i seguenti requisiti (secondo l'esercizio):

*   **Cliente**:
    *   Può ordinare le pizze senza necessità di registrazione.
    *   Riceve un **codice ordine** univoco al momento dell'ordine.
    *   Può monitorare lo stato dell'ordine fino all'evasione utilizzando il codice ricevuto.
*   **Pizzaiolo**:
    *   Visualizza la coda degli ordini.
    *   Prende in carico gli ordini uno alla volta.
    *   Quando la pizza è pronta, passa all'ordine successivo.

## Tecnologie Utilizzate

*   **Linguaggio**: Java 25
*   **Framework**: Spring Boot 4
*   **Build Tool**: Maven
*   **Testing**: JUnit, Mockito

## API Endpoints

Il backend espone le seguenti API REST per supportare i casi d'uso:

### Cliente

*   **Inserisci un ordine**
    *   `POST /api/orders`
    *   Body richiesto: Dettagli dell'ordine (Pizze richieste, ecc.)
    *   Risposta: Oggetto ordine creato con `id` e stato `PENDING`.
*   **Segui lo stato dell'ordine**
    *   `GET /api/orders/{id}`
    *   Restituisce i dettagli e lo stato corrente dell'ordine.

### Pizzaiolo

*   **Visualizza la coda degli ordini**
    *   `GET /api/orders?status=PENDING`
    *   Restituisce la lista degli ordini in attesa, ordinati per data di creazione.
*   **Gestione Ordine (Prendi in carico / Completa)**
    *   `PATCH /api/orders/{id}`
    *   Permette di aggiornare lo stato dell'ordine.
    *   Esempi Body:
        *   `{ "status": "IN_PROGRESS" }` (Presa in carico)
        *   `{ "status": "COMPLETED" }` (Pizza pronta)

## Come Eseguire il Progetto

Per avviare l'applicazione utilizzando Maven Wrapper:

```bash
./mvnw spring-boot:run
```

L'applicazione sarà disponibile su `http://localhost:8080`.

## Testing

Il progetto include test di unità per validare la logica di business e i controller.
Per eseguire i test:

```bash
./mvnw test
```

Il progetto include inoltre un file `test.http` con esempi di richieste HTTP per testare manualmente le API. La sezione dedicata al Customer è stata omessa in questa iterazione, poiché non è richiesta per il funzionamento del sistema. Inoltre, le API non accetteranno l'uso dei Customers, ma si concentreranno esclusivamente sulla gestione degli ordini.
