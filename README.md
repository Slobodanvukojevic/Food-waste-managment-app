# Spasi Obrok (SaveMeal)

Aplikacija za smanjenje bacanja hrane. Restorani i pekare objavljuju višak hrane po sniženim cenama u vidu paketa iznenađenja, dok korisnici mogu da pregledaju ponudu u blizini, rezervišu paket i preuzmu ga.

## Struktura projekta

Projekat je organizovan kao monorepo i sastoji se iz tri dela:

- **Backend (`eureka-server`, `config-server`, `api-gateway`, `user-service`, `restaurant-service`, `order-service`)** – Spring Boot mikroservisi sa odvojenim H2 bazama podataka za korisnike, restorane i porudžbine.
- **Android aplikacija (`app/`)** – mobilni klijent u Kotlinu i Jetpack Compose-u za pretragu restorana, prikaz na mapi i rezervaciju paketa.
- **Web aplikacija (`angular-frontend/`)** – Angular klijent za pregled ponude i upravljanje rezervacijama.

## Tehnologije

- **Backend:** Java 17, Spring Boot, Spring Cloud (API Gateway, Eureka, Config Server), H2 baza, Docker
- **Mobile:** Kotlin, Jetpack Compose, Room, Retrofit, Google Maps
- **Web:** Angular, TypeScript, Bootstrap

## Pokretanje

Backend servisi se mogu pokrenuti zajedno putem `docker-compose.yml` fajla, dok se Android projekat pokreće direktno iz Android Studija.
