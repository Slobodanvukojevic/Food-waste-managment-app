# SaveMeal - Uputstvo za Pokretanje (Docker & REST API Vodič za Odbranu)

Ovaj vodič sadrži korak-po-korak uputstvo za uspešno pokretanje celog sistema pomoću **Docker-a** i spisak svih REST API ruta sa gotovim primerima (payload-ima) koje možete direktno kopirati u **Postman**, **Insomnia** ili **Talend API** klijent tokom odbrane rada pred komisijom.

---

## 1. Pokretanje sistema preko Docker-a (Jedna Komanda)

Za potrebe odbrane, ceo sistem (svih 6 nezavisnih servisa) možete pokrenuti u pozadini pomoću jedne komande.

### Korak 1: Kompilacija aplikacije (generisanje .jar fajlova)
U korenskom (root) direktorijumu projekta pokrenite Maven kompilaciju kako bi se napravili izvršni fajlovi za sve mikroservise:
```bash
mvn clean package -DskipTests
```

### Korak 2: Pokretanje Docker Compose-a
Nakon uspešne kompilacije, pokrenite sve kontejnere jednom komandom:
```bash
docker compose up --build -d
```
*Ova komanda će podići sve servise, automatski ispoštovati redosled pokretanja (Eureka -> Config Server -> Mikroservisi) i staviti ih u zajedničku izolovanu mrežu.*

### Korak 3: Provera statusa
Otvorite web čitač (Browser) i posetite:
* **Eureka Service Discovery**: [http://localhost:8761](http://localhost:8761)
  * *Ovdje ćete videti tabelu sa registrovanim servisima: `API-GATEWAY`, `USER-SERVICE`, `RESTAURANT-SERVICE`, `ORDER-SERVICE`.*
* **Config Server**: [http://localhost:8888/user-service/default](http://localhost:8888/user-service/default)
  * *Prikazaće konfiguraciju koju User Service povlači iz Config Servera.*

Za zaustavljanje svih servisa koristite:
```bash
docker compose down
```

---

## 2. Demonstracija Rada: REST API Scenariji za Komisiju

Sva komunikacija sa klijentske strane se odvija isključivo preko **API Gateway-a na portu 8080**.

### 🔐 Scenario A: Autentifikacija & Korisnički Profili (`user-service`)

#### 1. Registracija novog kupca (Customer)
* **Metoda**: `POST`
* **URL**: `http://localhost:8080/api/auth/register`
* **Zaglavlja (Headers)**: `Content-Type: application/json`
* **Body (JSON)**:
```json
{
  "email": "slobodan@example.com",
  "password": "lozinka123",
  "fullName": "Slobodan Vasić",
  "phone": "+381641234567",
  "role": "CUSTOMER"
}
```
* **Očekivani odgovor (200 OK)**: Dobijate kreiranog korisnika i generisan **JWT Token**.

#### 2. Prijava na sistem (Login)
* **Metoda**: `POST`
* **URL**: `http://localhost:8080/api/auth/login`
* **Zaglavlja (Headers)**: `Content-Type: application/json`
* **Body (JSON)**:
```json
{
  "email": "slobodan@example.com",
  "password": "lozinka123"
}
```
* **Očekivani odgovor (200 OK)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoiQ1VTVE9NRVIiLC...",
  "email": "slobodan@example.com",
  "fullName": "Slobodan Vasić",
  "role": "CUSTOMER"
}
```
> ⚠️ **VAŽNO ZA NAREDNE KORAKE**: Kopirajte vrednost polja `"token"`. Za sve rute ispod ovoga, morate dodati zaglavlje:  
> `Authorization: Bearer <KOPIRANI_TOKEN>`

---

### 🍔 Scenario B: Pregled Restorana & Ponude (`restaurant-service`)

#### 3. Pronalaženje najbližih restorana (Haversine Formula)
Ova ruta koristi složenu matematičku formulu integrisanu u bazu za vraćanje najbližih lokacija u odnosu na geografske koordinate korisnika (npr. u Novom Sadu).
* **Metoda**: `GET`
* **URL**: `http://localhost:8080/api/restaurants/nearby?latitude=45.2532&longitude=19.8315&radius=5.0`
* **Zaglavlja (Headers)**: `Authorization: Bearer <KOPIRANI_TOKEN>`
* **Očekivani odgovor (200 OK)**: Lista restorana poređana po udaljenosti (u kilometrima) od unete tačke (npr. Pekara Evropa na 0.0 km, Index Maja na ~0.2 km).

#### 4. Pregled dostupnih Surprise Bag paketa za određeni restoran
Vraća aktivne pakete sa viškom hrane koji su trenutno dostupni za rezervaciju.
* **Metoda**: `GET`
* **URL**: `http://localhost:8080/api/surprise-bags/restaurant/1`
* **Zaglavlja (Headers)**: `Authorization: Bearer <KOPIRANI_TOKEN>`
* **Očekivani odgovor**: Vraća detalje paketa "Mix Slatko Pecivo" sa originalnom cenom (600 RSD), sniženom cenom (200 RSD) i trenutnim zalihama.

---

### 🛍️ Scenario C: Rezervacija, Promo Kodovi & Preuzimanje (`order-service`)

U ovom koraku se demonstrira **distribuirana transakcija**: `order-service` poziva `user-service` da proveri korisnika, a zatim `restaurant-service` da proveri i smanji zalihe paketa za traženu količinu.

#### 5. Kreiranje rezervacije (Kupovina paketa) sa promo kodom
Sistem automatski proverava i primenjuje podrazumevani promo kod `WELCOMESM` koji donosi popust od **150 RSD**.
* **Metoda**: `POST`
* **URL**: `http://localhost:8080/api/orders?userId=1&surpriseBagId=1&quantity=1&promoCode=WELCOMESM`
* **Zaglavlja (Headers)**: `Authorization: Bearer <KOPIRANI_TOKEN>`
* **Očekivani odgovor (200 OK)**:
```json
{
  "id": 1,
  "userId": 1,
  "userEmail": "slobodan@example.com",
  "surpriseBagId": 1,
  "surpriseBagName": "Mix Slatko Pecivo",
  "restaurantId": 1,
  "restaurantName": "Pekara Evropa",
  "quantity": 1,
  "totalPrice": 50.0, 
  "status": "PENDING",
  "pickupCode": "SM-X9A2",
  "reservationTime": "2026-07-15T10:15:30"
}
```
*Primjetite da je cena smanjena sa 200 RSD na 50 RSD (primenjen popust 150 RSD) i generisan je jedinstveni `pickupCode`.*

#### 6. Provera da li su se zalihe automatski smanjile
Ponovite upit iz koraka 4 (`GET http://localhost:8080/api/surprise-bags/restaurant/1`). Videćete da su zalihe paketa "Mix Slatko Pecivo" opale sa 5 na 4.

#### 7. Istorija rezervacija za kupca
* **Metoda**: `GET`
* **URL**: `http://localhost:8080/api/orders/user/1`
* **Zaglavlja (Headers)**: `Authorization: Bearer <KOPIRANI_TOKEN>`

#### 8. Verifikacija i preuzimanje paketa u restoranu (Krajnji ciklus)
Kada kupac dođe u pekaru, pokazuje svoj `pickupCode` (npr. `SM-X9A2`). Partner unosi kod da potvrdi preuzimanje.
* **Metoda**: `POST`
* **URL**: `http://localhost:8080/api/orders/pickup?pickupCode=SM-X9A2` (zamenite sa vašim kodom iz koraka 5)
* **Zaglavlja (Headers)**: `Authorization: Bearer <KOPIRANI_TOKEN>`
* **Očekivani odgovor (200 OK)**: Status rezervacije prelazi u `COMPLETED`, unosi se tačno vreme preuzimanja, i transakcija je uspešno arhivirana u istoriju promena (Audit Trail).

---

## 3. Prednosti za odbranu rada (Šta istaći pred komisijom?)

1. **Self-contained Config**: Mikroservisi ne zavise od eksternog Git repozitorijuma za konfiguracije, već ih Config Server učitava direktno iz svog classpath-a (`native` profil) koji se pakuje unutar Docker-a.
2. **Graceful Failures**: Ako neki od servisa padne, Gateway i Eureka će ga automatski deregistrovati, dok ostali delovi sistema nastavljaju da rade nesmetano.
3. **Audit Trail**: Svaka promena statusa porudžbine upisuje se u zasebnu istorijsku tabelu, čime je obezbeđen potpun uvid u životni ciklus porudžbine.
4. **Haversine Formula**: Geografska pretraga se računa direktno u bazi podataka pomoću naprednog SQL trigonometrijskog upita, što je izuzetno performantno za velike količine podataka.
