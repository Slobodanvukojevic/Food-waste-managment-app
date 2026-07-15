# SaveMeal - Tehnička Dokumentacija i Dijagrami Projekta

Ovaj dokument sadrži kompletne, profesionalno modelovane dijagrame i arhitektonske detalje za unapređeni **SaveMeal** backend zasnovan na mikroservisnoj arhitekturi i Spring Cloud ekosistemu.

Svi dijagrami su kreirani pomoću **Mermaid.js** notacije, što vam omogućava da ih direktno editujete, vizuelizujete u Markdown čitačima (poput GitHub-a) ili izvezete u formate kao što su PNG, SVG ili PDF.

---

## Sadržaj
1. [Dijagram sistemske arhitekture (System Architecture)](#1-dijagram-sistemske-arhitekture)
2. [Dijagrami baze podataka (ER Diagrams)](#2-er-dijagrami-baze-podataka)
   - 2.1. User Service Šema
   - 2.2. Restaurant Service Šema
   - 2.3. Order Service Šema
3. [Dijagram slučajeva korišćenja (Use Case Diagram)](#3-dijagram-slučajeva-korišćenja)
4. [Dijagram sekvenci: Rezervacija i provera zaliha (Sequence Diagram)](#4-dijagram-sekvenci-rezervacija-i-provera-zaliha)

---

## 1. Dijagram sistemske arhitekture

Ovaj dijagram prikazuje celokupan mikroservisni ekosistem. Klijent komunicira isključivo preko **API Gateway**-a. Gateway preusmerava zahteve na odgovarajuće mikroservise koji su registrovani na **Eureka Naming Server**-u. **Config Server** obezbeđuje centralizovane konfiguracije iz lokalnog skladišta direktno u memoriju servisa prilikom startovanja.

```mermaid
graph TD
    %% Stilovi
    classDef client fill:#f9f,stroke:#333,stroke-width:2px;
    classDef infra fill:#bbf,stroke:#333,stroke-width:2px;
    classDef service fill:#bfb,stroke:#333,stroke-width:2px;
    classDef db fill:#fbb,stroke:#333,stroke-width:2px;

    %% Čvorovi
    Client[Klijent / Android App]:::client
    Gateway[API Gateway <br/> Port: 8080 <br/> Spring Security + JWT]:::infra
    Eureka[Eureka Server <br/> Port: 8761 <br/> Service Discovery]:::infra
    Config[Config Server <br/> Port: 8888 <br/> Centralized Configuration]:::infra

    subgraph "Domain Microservices"
        UserService[User Service <br/> Port: 8081 <br/> Auth & Profiles]:::service
        RestService[Restaurant Service <br/> Port: 8082 <br/> Listings & Stock]:::service
        OrderService[Order Service <br/> Port: 8083 <br/> Bookings & Promos]:::service
    end

    UserDB[(User DB <br/> H2 InMemory)]:::db
    RestDB[(Restaurant DB <br/> H2 InMemory)]:::db
    OrderDB[(Order DB <br/> H2 InMemory)]:::db

    %% Veze
    Client -->|1. HTTP / API Requests| Gateway
    Config -.->|Dostavlja YML konfiguraciju| Gateway
    Config -.->|Dostavlja YML konfiguraciju| UserService
    Config -.->|Dostavlja YML konfiguraciju| RestService
    Config -.->|Dostavlja YML konfiguraciju| OrderService

    Gateway -->|2. Traži instancu| Eureka
    UserService -->|Registracija| Eureka
    RestService -->|Registracija| Eureka
    OrderService -->|Registracija| Eureka

    Gateway -->|3. Rutiranje: /api/users/**| UserService
    Gateway -->|3. Rutiranje: /api/restaurants/**| RestService
    Gateway -->|3. Rutiranje: /api/orders/**| OrderService

    %% Inter-service komunikacija preko Feign-a
    OrderService -->|4. Feign: Provera korisnika| UserService
    OrderService -->|5. Feign: Provera & Skidanje zaliha| RestService

    %% Baze podataka
    UserService --> UserDB
    RestService --> RestDB
    OrderService --> OrderDB
```

---

## 2. ER Dijagrami baze podataka

U skladu sa zahtevima komponentnog razvoja, svaki mikroservis ima **svoju, potpuno nezavisnu bazu podataka** kako bi se obezbedila labava spregnutost (loose coupling). Svaka baza podataka se sastoji od **najmanje 3 tabele** sa definisanim primarnim i stranim ključevima.

### 2.1. User Service Šema (Baza podataka za korisnike)
Sadrži podatke o registraciji, dodatnim adresama i preferencijama korisnika za notifikacije i kategorije hrane.

```mermaid
erDiagram
    USERS {
        Long id PK
        String email UK
        String password
        String full_name
        String phone
        Double latitude
        Double longitude
        String role
    }
    USER_ADDRESSES {
        Long id PK
        Long user_id FK
        String street
        String city
        Double latitude
        Double longitude
    }
    USER_PREFERENCES {
        Long id PK
        Long user_id FK
        Boolean notifications_enabled
        String preferred_category
    }

    USERS ||--o{ USER_ADDRESSES : "poseduje"
    USERS ||--|| USER_PREFERENCES : "definiše"
```

### 2.2. Restaurant Service Šema (Baza podataka za restorane)
Sadrži podatke o partnerima, surprise paketima i recenzijama koje kupci ostavljaju za restorane.

```mermaid
erDiagram
    RESTAURANTS {
        Long id PK
        String name
        String description
        String address
        String image_url
        Double latitude
        Double longitude
        Double rating
        String category
    }
    SURPRISE_BAGS {
        Long id PK
        Long restaurant_id FK
        String name
        String description
        Double original_price
        Double discounted_price
        Integer quantity_available
        Timestamp pickup_start_time
        Timestamp pickup_end_time
        String status
    }
    RESTAURANT_REVIEWS {
        Long id PK
        Long restaurant_id FK
        Long user_id
        String user_name
        Double rating
        String comment
    }

    RESTAURANTS ||--o{ SURPRISE_BAGS : "nudi"
    RESTAURANTS ||--o{ RESTAURANT_REVIEWS : "prima"
```

### 2.3. Order Service Šema (Baza podataka za rezervacije i porudžbine)
Sadrži detalje o rezervacijama, istoriji promene statusa porudžbine (audit trail) i tabelu za promotivne kodove (popuste).

```mermaid
erDiagram
    ORDERS {
        Long id PK
        Long user_id
        Long surprise_bag_id
        Integer quantity
        Double total_price
        String status
        Timestamp reservation_time
        Timestamp pickup_time
        String pickup_code
    }
    ORDER_STATUS_HISTORY {
        Long id PK
        Long order_id FK
        String status
        Timestamp status_change_time
        String comment
    }
    PROMOCODES {
        Long id PK
        String code UK
        Double discount_amount
        Timestamp expiration_date
        Boolean active
    }

    ORDERS ||--o{ ORDER_STATUS_HISTORY : "beleži"
```

---

## 3. Dijagram slučajeva korišćenja

Ovaj dijagram modeluje ponašanje aktera (Kupac, Partner, Administrator) i interakciju sa sistemom kroz API Gateway.

```mermaid
leftToRightDirection
gc
flowchart LR
    %% Akteri
    Customer((Kupac))
    Partner((Partner / Restoran))
    Admin((Sistemski Admin))

    subgraph "SaveMeal Mikroservisi"
        UC1(Registracija i Prijava)
        UC2(Pregled obližnjih restorana <br/> Haversine lokacija)
        UC3(Kreiranje Surprise Bag paketa)
        UC4(Rezervacija paketa uz promo kod)
        UC5(Pregled istorije rezervacija)
        UC6(Preuzimanje paketa uz verifikaciju koda)
        UC7(Upravljanje korisnicima i promocodovima)
    end

    Customer --> UC1
    Customer --> UC2
    Customer --> UC4
    Customer --> UC5

    Partner --> UC1
    Partner --> UC3
    Partner --> UC6

    Admin --> UC1
    Admin --> UC7
```

---

## 4. Dijagram sekvenci: Rezervacija i provera zaliha

Ovaj dijagram detaljno korak-po-korak ilustruje složeni scenario gde klijent šalje zahtev za rezervaciju paketa preko **API Gateway**-a, a **Order Service** koordinira komunikaciju koristeći **Feign Client** sa ostalim mikroservisima.

```mermaid
sequenceDiagram
    autonumber
    actor Client as Klijent / Kupac
    participant Gateway as API Gateway (8080)
    participant User as User Service (8081)
    participant Rest as Restaurant Service (8082)
    participant Order as Order Service (8083)

    Client->>Gateway: POST /api/orders (JWT Token, userId, bagId, quantity, promoCode)
    Note over Gateway: Filter presreće zahtev, verifikuje JWT<br/>i dodaje "X-User-Email" i "X-User-Id" u zaglavlje.
    
    Gateway->>Order: Prosleđuje obogaćen zahtev
    
    Note over Order: Pokreće se @Transactional bookBag()
    
    Order->>User: GET /api/users/{id} (Preko Feign klijenta)
    alt Korisnik ne postoji
        User-->>Order: 404 Not Found
        Order-->>Gateway: Baca Exception (Korisnik ne postoji)
        Gateway-->>Client: 404 Bad Request
    else Korisnik postoji
        User-->>Order: Vraća UserDto podatke
    end

    Order->>Rest: GET /api/surprise-bags/{id} (Preko Feign klijenta)
    alt Paket ne postoji ili nema zaliha
        Rest-->>Order: Vraća status SOLD_OUT ili 404
        Order-->>Gateway: Baca InsufficientInventoryException
        Gateway-->>Client: 400 Bad Request
    else Paket ima dovoljno zaliha (AVAILABLE)
        Rest-->>Order: Vraća SurpriseBagDto (Cena, količina)
    end

    Order->>Rest: PUT /api/surprise-bags/{id}/decrease-stock?quantity=X (Preko Feign klijenta)
    Note over Rest: Transakciono smanjuje količinu.<br/>Ako padne na 0, menja status u SOLD_OUT.
    Rest-->>Order: Potvrda skidanja zaliha (200 OK)

    Note over Order: Računa ukupnu cenu.<br/>Ako je promoCode prosleđen i validan,<br/>primenjuje popust iz tabele PROMOCODES.
    Note over Order: Generiše jedinstveni verifikacioni kod (npr. SM-A9B3).
    
    Order->>Order: Čuva rezervaciju u tabelu ORDERS
    Order->>Order: Upisuje audit slog u ORDER_STATUS_HISTORY

    Order-->>Gateway: Vraća kreirani OrderDto
    Gateway-->>Client: 201 Created (Vraća pickupCode, ukupnu cenu, i lokaciju preuzimanja)
```

---

## Prednosti ove arhitekture
1. **Skalabilnost:** Svaka komponenta se može skalirati nezavisno (npr. `order-service` tokom špica porudžbina).
2. **Izolacija greške:** Kvar u `restaurant-service` ne ruši `user-service` ili mogućnost prijave na sistem.
3. **Komponentna nezavisnost:** Svaki mikroservis koristi sopstvenu šemu baze podataka, eliminišući deljene resurse i usko grlo.
4. **Jednostavnost testiranja:** Servisi se mogu lokalno testirati pojedinačno pokretanjem sopstvenih H2 baza podataka sa seed podacima.
