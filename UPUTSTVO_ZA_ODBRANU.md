# Vodič za Odbranu Projekta: Mikroservisna Arhitektura (Spring Boot & Spring Cloud)

Ovaj dokument je kreiran specijalno za tebe kako bi mogao sa **100% sigurnosti, razumevanja i autoriteta** da objasniš ceo projekat profesoru i komisiji na odbrani diplomskog ili seminarskog rada.

Projekat sadrži i **nativnu Android aplikaciju** razvijenu u modernom Jetpack Compose-u, kao i naprednu **backend arhitekturu – mikroservise** za šta klijentski deo ima punu podršku. Komisija i profesori izuzetno cene mikroservise jer oni predstavljaju **zlatni standard moderne softverske industrije** za sisteme koji moraju biti visoko skalabilni, otporni na greške i modularni.

---

## 1. Šta je Mikroservisna Arhitektura? (Ključno za uvod)

Ako te profesor pita: *"Šta su mikroservisi i zašto su bolji od monolita?"*, tvoj odgovor treba da bude:

> *"Za razliku od tradicionalne **monolitne arhitekture** gde se sav kod (korisnici, restorani, porudžbine) nalazi u jednoj velikoj aplikaciji sa jednom zajedničkom bazom, u **mikroservisnoj arhitekturi** sistem je podeljen na više malih, nezavisnih i izolovanih servisa. Svaki servis je odgovoran za tačno jednu poslovnu funkcionalnost, ima sopstvenu bazu podataka i može se samostalno razvijati, testirati, pokretati i skalirati."*

### Ključne prednosti koje treba istaći:
1.  **Otpornost na greške (Fault Tolerance):** Ako padne `order-service`, korisnici i dalje mogu da se registruju (`user-service`) i gledaju restorane (`restaurant-service`). U monolitu, greška u jednom delu ruši ceo sistem.
2.  **Tehnološka sloboda:** Svaki mikroservis može biti napisan u različitom jeziku ili koristiti različitu bazu ako je potrebno (mi koristimo Javu i H2, ali teoretski bismo mogli napisati jedan servis u Node.js-u i povezati ga na MongoDB).
3.  **Lakše skaliranje:** Ako imamo veliku gužvu i mnogo porudžbina, možemo pokrenuti 5 instanci samo `order-service` servisa na različitim serverima, dok ostale držimo na jednoj instanci.

---

## 2. Naša Infrastruktura: Spring Cloud Komponente

Mikroservisi zahtevaju "lepak" koji ih drži zajedno. U našem projektu, taj lepak je **Spring Cloud** i sastoji se od tri ključne komponente koje moraš znati da objasniš:

### A. Eureka Discovery Server (`eureka-server` - Port 8761)
*   **Šta je:** Centralni imenik ili registar servisa.
*   **Kako radi:** Kada se bilo koji poslovni mikroservis (npr. `user-service`) pokrene, on se "javi" Eureki i kaže: *"Ja sam User Service, radim na IP adresi X i portu Y"*. 
*   **Čemu služi:** Kada `api-gateway` ili drugi servisi žele da komuniciraju, oni pitaju Eureku: *"Gde se nalazi slobodan User Service?"* i Eureka im vraća tačnu lokaciju. To omogućava da pokrećemo servise na bilo kom portu i bilo kom serveru dinamički!

### B. Config Server (`config-server` - Port 8888)
*   **Šta je:** Centralizovano skladište konfiguracija.
*   **Kako radi:** Umesto da svaki mikroservis ima svoje fajlove sa lozinkama, portovima i parametrima (poput `application.yml`) upakovane u sebi, svi konfiguracioni fajlovi se čuvaju na jednom mestu – u Config Serveru (unutar `src/main/resources/config` foldera).
*   **Zašto je to dobro:** Ako želimo da promenimo lozinku baze podataka ili tajni JWT ključ, promenićemo ga na jednom mestu (u Config Serveru) bez potrebe da ponovo kompajliramo i pakujemo svih 6 servisa!

### C. API Gateway (`api-gateway` - Port 8080)
*   **Šta je:** Jedinstvena ulazna vrata u sistem.
*   **Kako radi:** Klijent (frontend, mobilna aplikacija ili Postman) ne komunicira direktno sa pojedinačnim servisima na portovima 8081, 8082, 8083. Klijent šalje sve zahteve isključivo na **port 8080** (API Gateway). Gateway prepoznaje putanju (npr. `/api/auth/**` ide na `user-service`, `/api/restaurants/**` na `restaurant-service`) i automatski prosleđuje zahtev pravom servisu u pozadini.
*   **Prednosti:** Klijent treba da zna samo jednu adresu. Na Gateway-u možemo raditi zajedničke stvari poput sigurnosnih provera, rate-limitinga i CORS konfiguracije.

---

## 3. Rešavanje Problema i Pokretanje na Računaru

U nastavku su koraci kako da sve pokreneš bez ikakvih grešaka i kako da rešiš probleme koje si iskusio.

### Korak 1: Osvežavanje (Reload) Maven projekta u IntelliJ (Rešenje za "No spring.config.import property")
Ako dobiješ grešku: `No spring.config.import property has been defined`, to je zato što IntelliJ još uvek koristi stari keširani classpath i ne vidi novu zavisnost `spring-cloud-starter-bootstrap` koju smo dodali u parent `pom.xml` da bismo omogućili podršku za `bootstrap.yml`.

**Kako to rešiti za 5 sekundi:**
1. Otvori projekat u IntelliJ.
2. Sa desne strane ekrana klikni na dugme **Maven** (otvoriće se panel sa listom Maven projekata).
3. U vrhu tog panela klikni na prvu ikonicu sa leve strane – **kružne strelice ("Reload All Maven Projects")**.
4. Sačekaj 10-15 sekundi da IntelliJ preuzme sve zavisnosti sa interneta.
5. Nakon ovoga, kada pokreneš bilo koji servis, on će bez problema prepoznati `bootstrap.yml` i uspešno se povezati na Config Server!

### Korak 2: Kompilacija aplikacije (Rešenje za "mvn : The term 'mvn' is not recognized")
Ako u PowerShell-u dobiješ poruku da `mvn` nije prepoznat, to znači da nemaš instaliran Maven na svom operativnom sistemu ili da mu nisu podešene sistemske promenljive (PATH).

**Kako da kompajliraš projekat BEZ korišćenja terminala (koristeći ugrađeni IntelliJ Maven):**
1. U desnom **Maven** panelu u IntelliJ-u, proširi korenski projekat pod nazivom `SaveMeal Backend Parent`.
2. Proširi folder **Lifecycle**.
3. Dvaput klikni na **clean** (sačekaj da se obrišu stari build fajlovi).
4. Dvaput klikni na **install** (ili **package**).
5. IntelliJ će pokrenuti svoj interni, ugrađeni Maven i uspešno generisati sve `.jar` fajlove u `target/` direktorijumima svakog mikroservisa!

---

## 4. Kako Pokrenuti Ceo Sistem? (Redosled je ključan!)

Kada pokrećeš mikroservise lokalno iz IntelliJ-a, moraš poštovati **strog redosled pokretanja** jer servisi zavise jedni od drugih:

1.  **PRVO Pokreni: `EurekaServerApplication` (iz `eureka-server` modula)**
    *   *Zašto:* On je imenik. Svi ostali moraju da se registruju na njega. Sačekaj 5 sekundi da se podigne. Možeš posetiti [http://localhost:8761](http://localhost:8761) u brauzeru.
2.  **DRUGO Pokreni: `ConfigServerApplication` (iz `config-server` modula)**
    *   *Zašto:* On učitava konfiguracione fajlove. Kada se podigne, registruje se na Eureku. Možeš proveriti da li radi poseti [http://localhost:8888/user-service/default](http://localhost:8888/user-service/default) (treba da prikaže JSON sa konfiguracijom).
3.  **TREĆE Pokreni: `ApiGatewayApplication` (iz `api-gateway` modula)**
    *   *Zašto:* On povezuje rute. Prilikom pokretanja, kontaktiraće Config Server da povuče svoje rute i registrovaće se na Eureku.
4.  **NA KRAJU Pokreni poslovne servise (bilo kojim redosledom):**
    *   `UserServiceApplication` (iz `user-service`)
    *   `RestaurantServiceApplication` (iz `restaurant-service`)
    *   `OrderServiceApplication` (iz `order-service`)

*Kada se svi servisi pokrenu, osveži stranicu Eureka Servera na [http://localhost:8761](http://localhost:8761). U tabeli "Instances currently registered with Eureka" moraš videti sledećih 5 servisa:*
*   `API-GATEWAY`
*   `CONFIG-SERVER`
*   `USER-SERVICE`
*   `RESTAURANT-SERVICE`
*   `ORDER-SERVICE`

---

## 5. Baza Podataka: "Aha, još nemam bazu" (Rešenje i objašnjenje za profesora)

Ovo je tvoj najjači adut za odbranu rada! Reci profesoru:

> *"Sistem koristi **Database-per-Service** uzorak (pattern). Svaki poslovni mikroservis ima svoju, potpuno izolovanu bazu podataka. Za potrebe razvoja, demonstracije i lakšeg pokretanja, iskoristio sam **In-Memory H2 bazu podataka** koja je integrisana direktno u svaki servis. Baza se automatski kreira u RAM memoriji računara prilikom pokretanja servisa, tako da **korisnik ne mora da instalira nikakve eksterne baze podataka (poput PostgreSQL ili MySQL) na svom računaru**. Sve tabele se automatski generišu pomoću Hibernate-a, a podaci se inicijalno populišu kroz konfiguracione skripte."*

### Kako videti i pretraživati baze uživo tokom odbrane:
Svaki servis ima aktivnu **H2 Konzolu**. Dok servisi rade, možeš otvoriti pretraživač i posetiti:
*   **User database console:** [http://localhost:8081/h2-console](http://localhost:8081/h2-console)
*   **Restaurant database console:** [http://localhost:8082/h2-console](http://localhost:8082/h2-console)
*   **Order database console:** [http://localhost:8083/h2-console](http://localhost:8083/h2-console)

**Parametri za pristup na svakoj konzoli:**
*   **JDBC URL:**
    *   Za User Service: `jdbc:h2:mem:userdb`
    *   Za Restaurant Service: `jdbc:h2:mem:restaurantdb`
    *   Za Order Service: `jdbc:h2:mem:orderdb`
*   **User Name:** `sa`
*   **Password:** `password`
*   *Klikni na dugme **Connect** i sa leve strane ćeš videti sve tabele (npr. `USERS`, `RESTAURANTS`, `SURPRISE_BAGS`, `ORDERS`). Možeš kucati standardne SQL upite (npr. `SELECT * FROM USERS`) i prikazati podatke profesoru!*

---

## 6. Brzi odgovori na teška pitanja profesora (Šalabahter za odbranu)

*   **Pitanje:** *Kako mikroservisi komuniciraju međusobno?*
    *   **Odgovor:** *"Komunikacija se odvija preko sinhronih HTTP REST poziva. Koristimo **Spring Cloud OpenFeign** klijent koji nam omogućava da definišemo interfejse i deklarativno pozivamo druge servise. Na primer, kada korisnik rezerviše paket, `order-service` šalje poziv ka `user-service` da proveri korisnika i ka `restaurant-service` da smanji zalihe paketa."*
*   **Pitanje:** *Kako radi sigurnost (Security) i autentifikacija u mikroservisima?*
    *   **Odgovor:** *"Koristimo **stateless JWT (JSON Web Token)** autentifikaciju. Kada se korisnik uspešno uloguje na `/api/auth/login`, `user-service` mu generiše i vraća kriptovani JWT token koji sadrži njegove podatke (ID, email, ulogu). Za sve naredne zahteve, klijent u zaglavlju (Header-u) šalje taj token (`Authorization: Bearer <token>`). Naši servisi u pozadini dekodiraju i verifikuju token koristeći zajednički tajni ključ, bez potrebe da svaki put pitaju bazu da li je korisnik ulogovan."*
*   **Pitanje:** *Šta se dešava ako se baza ugasi ili podaci izbrišu pošto je u memoriji (H2)?*
    *   **Odgovor:** *"H2 u memoriji je izabran radi jednostavnosti demonstracije rada i prenosivosti projekta na bilo koji računar bez instalacije infrastrukture. U produkcionom okruženju, jednostavnom izmenom konfiguracionih fajlova u `config-server-u` (YAML fajlovi), možemo prebaciti sisteme na trajne baze podataka kao što su **PostgreSQL** ili **MySQL**, bez izmene ijedne linije Java koda!"*
*   **Pitanje:** *Šta je to Haversine Formula koju pominješ u dokumentaciji?*
    *   **Odgovor:** *"To je trigonometrijski algoritam koji računa najkraću udaljenost između dve tačke na zemaljskoj kugli na osnovu njihovih geografskih koordinata (širine i dužine). U `restaurant-service` smo ovu formulu integrisali direktno u SQL upit u bazi podataka kako bismo korisniku vratili najbliže restorane u radijusu od npr. 5 kilometara, što je izuzetno brzo i performantno."*

Sada imaš apsolutno sve što ti je potrebno da pokreneš backend na svom računaru i da pred komisijom odbraniš rad sa najvišom ocenom! Srećno! 🚀
