# Tehnička Dokumentacija Projekta: **Spasi Obrok** (SaveMeal Full-Stack Monorepo)

Dobrodošli u zvaničnu tehničku dokumentaciju celokupnog rešenja **Spasi Obrok (SaveMeal)**. Ovaj sistem je razvijen sa ciljem smanjenja bacanja hrane i očuvanja životne sredine, omogućavajući restoranima i pekarama da ponude višak sveže hrane po sniženim cenama u vidu "Paketa Iznenađenja" (Surprise Bags), a korisnicima da ih lako pronađu, rezervišu i preuzmu.

Ovaj repozitorijum je organizovan kao **objedinjeni Full-Stack Monorepo** i sadrži sve ključne delove sistema:
1. **Distribuirani Backend:** 6 mikroservisa zasnovanih na **Spring Boot 3.2.4** i **Spring Cloud (2023.0.1)**.
2. **Veb Klijent (Angular Frontend):** SPA klijentska aplikacija u `angular-frontend/` direktorijumu.
3. **Mobilni Klijent (Android App):** Nativna mobilna aplikacija razvijena u Jetpack Compose-u i Material 3 dizajnu u korenskom `app/` direktorijumu.

---

## 1. Pregled Arhitekture Sistema

Sistem se sastoji od **6 nezavisnih i izolovanih servisa** koji međusobno komuniciraju i čine koherentnu celinu:

```
                          ┌────────────────────────┐
                          │     Klijent (Postman/  │
                          │   Android/Front aplik) │
                          └───────────┬────────────┘
                                      │ (Port 8080)
                                      ▼
┌──────────────────┐      ┌────────────────────────┐
│  Eureka Server   │◄────►│      API Gateway       │
│  (Service Disc)  │      │     (api-gateway)      │
│   (Port 8761)    │      └───────────┬────────────┘
└────────┬─────────┘                  │
         │                            ├───────────────────────┬───────────────────────┐
         │ (Registracija i otkrivanje)│ (Rutiranje)           │ (Rutiranje)           │ (Rutiranje)
         ▼                            ▼                       ▼                       ▼
┌──────────────────┐      ┌────────────────────────┐┌────────────────────────┐┌────────────────────────┐
│  Config Server   │      │      User Service      ││   Restaurant Service   ││     Order Service      │
│  (config-server) │      │     (user-service)     ││  (restaurant-service)  ││    (order-service)     │
│   (Port 8888)    │      │ (Port 8081 | H2 Mem)   ││ (Port 8082 | H2 Mem)   ││ (Port 8083 | H2 Mem)   │
└──────────────────┘      └────────────────────────┘└────────────────────────┘└────────────────────────┘
```

### Komponente infrastrukture:
1.  **Eureka Discovery Server (`eureka-server` - Port 8761):** 
    *   Služi kao centralni registar svih pokrenutih instanci mikroservisa.
    *   Omogućava dinamičko otkrivanje servisa i balansiranje opterećenja (Load Balancing) bez hardkodovanja IP adresa ili portova.
2.  **Config Server (`config-server` - Port 8888):**
    *   Centralizuje konfiguraciju svih mikroservisa na jednom mestu.
    *   Učitava YAML konfiguracione fajlove direktno iz sopstvenog classpath-a (korišćenjem `native` profila), što eliminiše potrebu za spoljnim Git repozitorijumima tokom razvoja i demonstracije.
3.  **API Gateway (`api-gateway` - Port 8080):**
    *   Jedinstvena ulazna tačka (Single Entry Point) za sve klijentske aplikacije.
    *   Rutira dolazne HTTP zahteve ka odgovarajućim mikroservisima koristeći **Spring Cloud Gateway** i Eureka registar.
    *   Svi eksterni klijenti komuniciraju isključivo preko ovog gateway-a na portu 8080.

### Poslovni mikroservisi:
4.  **User Service (`user-service` - Port 8081):**
    *   Upravlja registracijom korisnika, prijavom na sistem, generisanjem JWT tokena, autentifikacijom i autorizacijom korisnika.
    *   Vodi evidenciju o ekološkoj statistici korisnika (broj spasenih obroka, sačuvani CO₂ u kilogramima i težina hrane u kilogramima).
5.  **Restaurant Service (`restaurant-service` - Port 8082):**
    *   Upravlja podacima o restoranima, pekarama, njihovim lokacijama (geografska širina i dužina).
    *   Sadrži naprednu **Haversine formulu** integrisanu u bazu za računanje udaljenosti i pronalaženje najbližih restorana u realnom vremenu.
    *   Upravlja kreiranjem i zalihama "Paketa Iznenađenja" (Surprise Bags).
6.  **Order Service (`order-service` - Port 8083):**
    *   Upravlja procesom rezervacije paketa hrane, validacijom i primenom promo kodova (npr. `WELCOMESM` za 150 RSD popusta).
    *   Generiše jedinstvene kodove za preuzimanje (`pickupCode`).
    *   Kroz **distribuirane HTTP pozive** komunicira sa `user-service` i `restaurant-service` kako bi potvrdio identitet korisnika i automatski smanjio zalihe dostupnih paketa hrane u realnom vremenu pri rezervaciji.

---

## 2. Korišćeni Tehnološki Stek (Tech Stack)

Sistem je razvijen korišćenjem najmodernijih industrijskih standarda za Java backend razvoj:

*   **Programski jezik:** Java 17
*   **Osnovni framework:** Spring Boot 3.2.4
*   **Cloud komponente:** Spring Cloud 2023.0.1 (Eureka, Cloud Gateway, Config Server, OpenFeign)
*   **Baza podataka (Database-per-Service):** **In-Memory H2 Database** (svaki mikroservis ima sopstvenu, potpuno izolovanu bazu podataka u memoriji koja se automatski kreira pri pokretanju).
*   **Sigurnost:** Spring Security + JWT (JSON Web Tokens) za bezbednu autentifikaciju.
*   **Pomoćne biblioteke:** Project Lombok (za automatsko generisanje getter-a, setter-a, konstruktora i builder-a).
*   **Kontejnerizacija:** Docker i Docker Compose za brzo podizanje celog sistema jednom komandom.

---

## 3. Struktura Projekta

Fajlovi u repozitorijumu su organizovani u jasan i pregledan Full-Stack Monorepo sa sledećom strukturom:

```
/
├── pom.xml                        # Korenski Maven POM fajl za backend mikroservise
├── build.gradle.kts               # Korenski Gradle build fajl za Android aplikaciju
├── settings.gradle.kts            # Korenski Gradle settings fajl sa definisanim :app modulom
├── gradle.properties              # Svojstva Gradle-a (aktiviran AndroidX)
├── docker-compose.yml             # Docker Compose za pokretanje celog backenda u kontejnerima
├── DOCKER_GUIDE.md                # Detaljno uputstvo za Docker i primere REST API zahteva
├── UPUTSTVO_ZA_ODBRANU.md         # Vodič sa odgovorima na pitanja za odbranu diplomskog/seminarskog
├── .github/workflows/ci.yml       # GitHub Actions CI/CD automatizacija (Maven + Angular + Android)
│
├── app/                           # [Novo] Nativna Android klijent aplikacija (Jetpack Compose, Material 3)
│   ├── build.gradle.kts           # Gradle konfiguracija specifična za Android klijent
│   └── src/main/                  # Izvorni kod i resursi mobilnog klijenta
│
├── angular-frontend/              # [Novo] Veb klijent aplikacija (Angular 17+ SPA)
│   ├── package.json               # npm zavisnosti i skripte
│   └── src/                       # Izvorni kod Angular klijenta
│
├── api-gateway/                   # Izvorni kod za API Gateway servis (Spring Cloud Gateway)
├── config-server/                 # Izvorni kod za Config Server sa ugrađenim YAML konfiguracijama
├── eureka-server/                 # Izvorni kod za Eureka Discovery Server
├── user-service/                  # Izvorni kod za User Service (Autentifikacija, JWT, eko-statistika)
├── restaurant-service/            # Izvorni kod za Restaurant Service (Restorani, Haversine udaljenost)
└── order-service/                 # Izvorni kod za Order Service (Rezervacija hrane, promo kodovi)
```

---

## 4. Baze Podataka (Database-per-Service)

U skladu sa najboljim mikroservisnim praksama, svaki servis poseduje sopstvenu nezavisnu bazu podataka:

1.  **User Database (`userdb`):**
    *   `users` tabela: Čuva podatke o korisnicima, lozinkama (heširanim), ulogama (`CUSTOMER` ili `PARTNER`) i ekološkom doprinosu (bodovi, ušteda CO₂, kilogrami sačuvane hrane).
2.  **Restaurant Database (`restaurantdb`):**
    *   `restaurants` tabela: Sadrži geografske podatke o restoranima, adrese i kategorije (`BAKERY`, `VEGAN`, `MEALS`, `MARKET`).
    *   `surprise_bags` tabela: Vodi evidenciju o dostupnim paketima, originalnoj i sniženoj ceni, vremenskom prozoru preuzimanja i preostalim zalihama.
3.  **Order Database (`orderdb`):**
    *   `orders` tabela: Sadrži detalje o rezervacijama (id korisnika, id paketa, količina, ukupna cena, status `PENDING` / `COMPLETED`, vreme rezervacije i vreme preuzimanja).
    *   `order_status_history` tabela: **Audit trail** koji beleži svaku promenu statusa porudžbine radi potpune istorijske sledljivosti.

Sve baze podataka su **in-memory H2 baze**, što znači da nije potrebna nikakva spoljna instalacija baze (PostgreSQL, MySQL, itd.). H2 konzola je aktivna na svakom servisu i može joj se pristupiti iz pretraživača na lokaciji `/h2-console` uz korisničko ime `sa` i lozinku `password`.

---

## 5. Glavne REST API Rute (Preko API Gateway-a na portu 8080)

Sva komunikacija se odvija preko API Gateway-a na portu `8080`. Za detaljne primere JSON payload-a, pogledajte `DOCKER_GUIDE.md`.

### 🔐 Korisnici i Autentifikacija (`user-service`)
*   `POST /api/auth/register` - Registracija novog kupca ili partnera (restorana).
*   `POST /api/auth/login` - Prijava na sistem i preuzimanje JWT tokena.
*   `GET /api/users/{id}/eco-stats` - Preuzimanje ekološke statistike korisnika (CO2 i kg spasene hrane).

### 🍔 Restorani i Ponuda (`restaurant-service`)
*   `GET /api/restaurants/nearby?latitude={lat}&longitude={lng}&radius={rad}` - Pretraga najbližih restorana u odnosu na unetu lokaciju korišćenjem Haversine formule.
*   `GET /api/surprise-bags/restaurant/{restaurantId}` - Prikaz svih trenutno aktivnih Surprise Bag paketa za određeni restoran sa preostalim zalihama.

### 🛍️ Rezervacije i Porudžbine (`order-service`)
*   `POST /api/orders?userId={uid}&surpriseBagId={sbid}&quantity={qty}&promoCode={code}` - Kreiranje nove rezervacije hrane uz opcionalnu proveru i primenu promo koda (npr. `WELCOMESM`). Generiše 6-karakterni `pickupCode`.
*   `GET /api/orders/user/{userId}` - Istorija svih rezervacija za datog korisnika.
*   `POST /api/orders/pickup?pickupCode={code}` - Partner (restoran) unosi kod za preuzimanje kako bi verifikovao transakciju. Status prelazi u `COMPLETED`, a korisniku se automatski dodeljuju ekološki poeni.

---

## 6. Prednosti Dizajna za Odbranu Rada

Tokom razgovora sa komisijom, preporučuje se isticanje sledećih tehničkih odluka:

1.  **Potpuna Izolacija (Loose Coupling):** Mikroservisi ne znaju direktno jedni za druge. Sve interakcije i otkrivanja portova se vrše preko Eureke.
2.  **Lokalni Config Server (Self-Contained Config):** Umesto zavisnosti od eksternog GitHub repozitorijuma, Config Server sve konfiguracije povlači iz sopstvenog classpath-a, što omogućava stabilan rad u oflajn okruženju tokom prezentacije.
3.  **Database-per-Service:** Svaki servis ima sopstvenu in-memory bazu podataka. Pad jednog servisa ili baze ne utiče na funkcionisanje ostalih.
4.  **Audit Trail:** Svaka promena statusa porudžbine se loguje u zasebnu tabelu istorije, čime se dokazuje praćenje životnog ciklusa transakcija.
5.  **Haversine Formula u SQL-u:** Geografska pretraga se računa direktno u bazi podataka kroz trigonometrijski upit, što je drastično brže i performantnije od preuzimanja svih podataka i računanja u Java memoriji.

---

Za uputstva o pokretanju i testiranju sistema, pročitajte **`DOCKER_GUIDE.md`** ili **`UPUTSTVO_ZA_ODBRANU.md`**.
