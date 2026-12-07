# VROS - graful de dependente intre module (Spring Modulith)

Generat cu `DocumentationTests` in folderul `docs/modulith`:
- `components.puml` = diagrama cu toate modulele
- `module-<nume>.puml` = diagrama fiecarui modul
- `module-<nume>.adoc` = "canvas"-ul fiecarui modul (bean-uri, API, evenimente)
- `all-docs.adoc` = documentul care le adune pe toate

## Graful real

```
common        -> (nimic)
delivery      -> common
fleet         -> common, delivery (doar evenimentul DeliveryCreated)
scenario      -> common, fleet::api, delivery
optimization  -> common, scenario, fleet::api, delivery   (impus cu allowedDependencies)
security      -> delivery, fleet                          (impus cu allowedDependencies)
```

- Nu exista cicluri (verificat de `ModularityTests`).
- Comunicare sincrona doar prin API-uri publice: `DeliveryApi`, `ScenarioApi`, `fleet.api.FleetApi`, `fleet.DriverApi`.
- Comunicare asincrona prin evenimentul `DeliveryCreated` (delivery -> fleet), salvat in tabela `event_publication`.

## Cuplaj ramas

1. Baza de date comuna: tabelele `scenario_vehicles` si `scenario_deliveries` au chei straine spre `vehicles` si `deliveries`; `customers.user_id` si `drivers.user_id` au chei straine spre `users`.
2. `common.Person` este o superclasa JPA folosita si de `delivery` (Customer), si de `fleet` (Driver).
3. `security` apeleaza sincron `delivery` si `fleet` la inregistrare (`/register`).
4. `optimization` cere vehiculele si livrarile unul cate unul (multe apeluri pentru un scenariu mare).
5. Mesajele Kafka (OptimizationDto) sunt copiate si in proiectul OptimizationWorker.

## Imbunatatiri propuse

1. Fiecare modul sa aiba tabelele lui, fara chei straine intre module (doar id-uri).
2. Inlocuirea mostenirii din `Person` cu campuri proprii in Customer si Driver.
3. `security` sa publice un eveniment `UserRegistered`, iar `delivery` / `fleet` sa creeze profilul ascultand evenimentul.
4. Metode "bulk" in API: `findVehicles(Set<Long> ids)`, `findDeliveries(Set<Long> ids)`.
5. Un modul/librarie comuna pentru contractele Kafka, folosita de VROS si de Worker.