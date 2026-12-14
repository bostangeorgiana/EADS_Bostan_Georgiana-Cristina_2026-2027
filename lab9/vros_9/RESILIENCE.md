# Lab 9 - Resilienta (VROS -> DeliveryRequestService)

Apel remote: VROS (8081) -> DeliveryRequestService (8083), clasa DeliveryRequestClient.

Parametri (application.properties din vros_9):
- delivery-requests.connect-timeout-ms=1000  -> cat asteptam conectarea
- delivery-requests.read-timeout-ms=2000     -> cat asteptam raspunsul (Timeout)
- resilience4j.retry.instances.deliveryRequests.max-attempts=3     -> 3 incercari in total (Retry)
- resilience4j.retry.instances.deliveryRequests.wait-duration=500ms -> pauza intre incercari
- retry-exceptions = ResourceAccessException (timeout, conexiune refuzata) si HttpServerErrorException (5xx)

Cum lucreaza impreuna:
1. Timeout-ul se aplica la FIECARE incercare (maxim 2 s).
2. Daca incercarea pica (timeout sau 5xx), Retry asteapta 500 ms si incearca din nou, de maxim 3 ori.
3. Daca toate incercarile pica, se apeleaza Fallback-ul: ultima lista cunoscuta (cache), cu source = "fallback-cache".
4. Cel mai rau caz: 3 x 2 s + 2 x 0,5 s = 7 s, apoi fallback.
5. Erorile 4xx (cerere gresita) NU se reincearca: repetarea nu ajuta.

Retry doar pentru operatii sigure:
- GET (citire) e idempotent -> are Retry.
- POST (creare) NU e idempotent: un retry ar putea crea cererea de doua ori -> fara Retry.
  Fallback la POST: raspuns 503 cu mesaj "Cererea NU a fost salvata. Incearca mai tarziu."