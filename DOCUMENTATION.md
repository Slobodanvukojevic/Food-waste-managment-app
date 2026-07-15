# Tehnička Dokumentacija Projekta: **Spasi Obrok** (Save a Meal)

Dobrodošli u zvaničnu tehničku dokumentaciju aplikacije **Spasi Obrok**. Ova aplikacija je razvijena u cilju smanjenja bacanja hrane i očuvanja životne sredine, omogućavajući restoranima, pekarama i marketima da prodaju višak sveže hrane po znatno nižim cenama u vidu "Paketa Iznenađenja" (Surprise Bags).

Dokumentacija pruža detaljan uvid u arhitekturu, bazu podataka, korišćeni tehnološki stek, korisnički interfejs i ključne funkcionalnosti sistema.

---

## 1. Pregled Tehnološkog Steka (Tech Stack)

Aplikacija je izgrađena koristeći najsavremenije Android tehnologije i prakse preporučene od strane kompanije Google:

*   **Programski jezik:** [Kotlin](https://kotlinlang.org/) (100% tipski bezbedan, moderan jezik sa punom podrškom za korutine).
*   **Korisnički interfejs (UI):** [Jetpack Compose](https://developer.android.com/jetpack/compose) sa **Material Design 3 (M3)** smernicama za moderan, adaptivan i pristupačan interfejs.
*   **Arhitektura:** **MVVM (Model-View-ViewModel)** kombinovana sa principima **Clean Architecture** (razdvajanje slojeva podataka, domena i prezentacije).
*   **Lokalna baza podataka (Persistence):** [Room Database](https://developer.android.com/training/data-storage/room) (SQLite apstrakcioni sloj) sa KSP (Kotlin Symbol Processing) generatorom koda.
*   **Asinhrono programiranje:** [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) i reaktivni tokovi podataka kroz [StateFlow](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/-state-flow/) i `Flow`.
*   **Upravljanje zavisnostima:** Gradle (Kotlin DSL - `.gradle.kts`) sa centralizovanim Version Catalog-om (`libs.versions.toml`).
*   **Mape i lokacija:** Google Maps SDK za Android (`play-services-maps` i `maps-compose`).
*   **Senzori:** Android `SensorManager` (akcelerometar) za detekciju pokreta protresanja telefona ("Shake Detector").
*   **Mrežni klijent (Spreman za produkciju):** [Retrofit 2](https://square.github.io/retrofit/) sa Moshi konverterom za JSON serijalizaciju (definisan u zavisnostima projekta).

---

## 2. Arhitektura Aplikacije (MVVM + Clean Architecture)

Projekat je strukturisan tako da strogo odvaja odgovornosti, što olakšava testiranje, skaliranje i održavanje koda.

```
┌──────────────────────────────────────────────────────────┐
│                   PRESENTATION SLOJ                      │
│   (Compose Screens, ViewModels, MainActivity, Fragments) │
└────────────────────────────┬─────────────────────────────┘
                             │
                             ▼
┌──────────────────────────────────────────────────────────┐
│                     DOMAIN SLOJ                          │
│     (Poslovna Logika, Shake Sensor, Filteri, Modeli)     │
└────────────────────────────┬─────────────────────────────┘
                             │
                             ▼
┌──────────────────────────────────────────────────────────┐
│                      DATA SLOJ                           │
│   (Repositories, Room Baza, DAO Interfejsi, Provideri)   │
└──────────────────────────────────────────────────────────┘
```

### Slojevi aplikacije:

1.  **Data Sloj (Podaci):**
    *   **Baza podataka (`AppDatabase.kt`):** Room implementacija sa tabelama za korisnike, restorane, pakete i porudžbine.
    *   **DAO (Data Access Objects):** `UserDao`, `RestaurantDao`, `OrderDao` interfejsi koji definišu SQL upite i bezbedne operacije nad bazom.
    *   **Repository sloj:** `UserRepository`, `RestaurantRepository`, `OrderRepository` koji služe kao jedinstveni izvor istine za podatke i komuniciraju sa lokalnim skladištem.
2.  **Domain Sloj (Modeli i Poslovna Logika):**
    *   Definiše entitete (`User`, `Restaurant`, `SurpriseBag`, `Order`) koji predstavljaju čiste Kotlin klase podataka bez zavisnosti od UI okvira.
    *   Sadrži algoritme za proračun udaljenosti na mapi (Haversine formula), logiku ekoloških ušteda i senzorsku logiku.
3.  **Presentation Sloj (UI):**
    *   **ViewModels:** Drže stanje ekrana (`UI State`) unutar `StateFlow` struktura i obrađuju korisničke akcije. Reaguju na životni ciklus komponenata.
    *   **Compose Views:** Deklarativne komponente koje se automatski ponovo iscrtavaju (rekompozicija) kada se stanje promeni.
    *   **Interoperabilnost (Hibridni pristup):** `MainActivity` koristi tradicionalne fragmente (`RestaurantListFragment` i `RestaurantDetailFragment`) koji unutar sebe renderuju `ComposeView`. Ovo omogućava glatku integraciju u postojećim Android sistemima koji prelaze sa XML-a na Compose.

---

## 3. Struktura Direktorijuma (Folder Structure)

Struktura izvornog koda aplikacije organizovana je na sledeći način:

```
app/src/main/java/com/example/
├── MainActivity.kt                  # Glavna aktivnost (navigacija i fragmenti)
├── data/                            # Sloj podataka (Data Layer)
│   ├── local/
│   │   ├── AppDatabase.kt           # Room SQLite baza podataka
│   │   ├── UserDao.kt               # DAO za korisnike
│   │   ├── RestaurantDao.kt         # DAO za restorane i pakete
│   │   ├── OrderDao.kt              # DAO za porudžbine i istoriju
│   │   └── RestaurantContentProvider.kt  # ContentProvider za deljenje podataka
│   ├── model/
│   │   ├── User.kt                  # Entitet korisnika i ekološke statistike
│   │   ├── Restaurant.kt            # Entitet restorana
│   │   ├── SurpriseBag.kt           # Entitet paketa hrane (Surprise Bag)
│   │   └── Order.kt                 # Entitet rezervacije/porudžbine
│   └── repository/
│       ├── UserRepository.kt        # Upravljanje profilom i ekološkim poenima
│       ├── RestaurantRepository.kt  # Učitavanje i filtriranje restorana
│       └── OrderRepository.kt       # Rezervacije i reaktivno ažuriranje statusa
├── ui/                              # Prezentacioni sloj (Presentation Layer)
│   ├── fragments/
│   │   ├── RestaurantListFragment.kt  # Fragment za glavni ekran aplikacije
│   │   └── RestaurantDetailFragment.kt# Fragment za detalje izabranog restorana
│   ├── screens/
│   │   ├── MainAppScreen.kt         # Glavni Compose kontejner sa donjom navigacijom
│   │   ├── SearchTab.kt             # Ekran za pretragu i horizontalne kategorije
│   │   ├── RestaurantCard.kt        # Pojedinačne kartice restorana u listi
│   │   ├── RestaurantMapView.kt     # Integracija Google Mapa i markera
│   │   ├── RestaurantDetailsScreen.kt# Detaljan prikaz restorana i dostupnih paketa
│   │   ├── BookingBottomSheet.kt    # Dijalog za potvrdu rezervacije hrane
│   │   ├── OrdersTab.kt             # Istorija porudžbina sa statusima i kodovima
│   │   └── ProfileTab.kt            # Profil, ekološka statistika i podešavanja
│   ├── theme/
│   │   ├── Color.kt                 # Paleta boja (Material 3 standard)
│   │   ├── Theme.kt                 # Konfiguracija svetle i tamne teme
│   │   └── Type.kt                  # Tipografija i fontovi
│   └── viewmodel/
│       ├── RestaurantViewModel.kt   # Stanje pretrage, mapa i kategorizacije
│       ├── OrderViewModel.kt        # Upravljanje aktivnim i otkazanim porudžbinama
│       └── UserViewModel.kt         # Upravljanje profilom i eko-statističkim poenima
```

---

## 4. Baza Podataka i Modeli (Room Schema)

Lokalna SQLite baza podataka sadrži 4 ključne tabele sa sledećim strukturama podataka:

### 1. Korisnik (`users`)
Predstavlja trenutno ulogovanog korisnika aplikacije i vodi evidenciju o ekološkom doprinosu.
*   `id` (Long, Primarni ključ)
*   `username` (String)
*   `email` (String)
*   `pointsSaved` (Int) - Ekološki bodovi sakupljeni spasavanjem obroka.
*   `co2Saved` (Double) - Procenjena količina sprečenog ugljen-dioksida u kilogramima.
*   `kgSaved` (Double) - Težina spasene hrane u kilogramima.
*   `preferredLocation` (String) - Trenutna lokacija korisnika (npr. Beograd, Novi Sad).
*   `searchRadius` (Double) - Radijus pretrage u kilometrima.

### 2. Restoran (`restaurants`)
Sadrži informacije o partnerskim objektima koji nude pakete hrane.
*   `id` (Long, Primarni ključ)
*   `name` (String)
*   `category` (String) - Kategorije: `BAKERY` (Pekara), `VEGAN` (Vegansko), `MEALS` (Kuvana jela), `MARKET` (Prodavnica).
*   `address` (String)
*   `latitude` (Double) i `longitude` (Double) - Geografske koordinate za prikaz na mapi i računanje udaljenosti.
*   `image` (String) - Lokalni ili URL resurs za sliku restorana.
*   `hasActiveBag` (Boolean) - Indikator da li restoran trenutno ima dostupnih paketa hrane.

### 3. Paket hrane (`surprise_bags`)
Definiše specifični paket hrane (sadržaj iznenađenja) koji se može rezervisati.
*   `id` (Long, Primarni ključ)
*   `restaurantId` (Long, Strani ključ)
*   `name` (String) - Naziv paketa (npr. "Mix slatkih peciva").
*   `price` (Double) - Snižena cena paketa.
*   `originalPrice` (Double) - Puna cena u redovnoj prodaji.
*   `quantity` (Int) - Preostali broj slobodnih paketa u objektu.
*   `description` (String) - Opis mogućeg sadržaja paketa.
*   `pickupStartTime` (String) i `pickupEndTime` (String) - Vremenski prozor za preuzimanje.

### 4. Porudžbina (`orders`)
Vodi evidenciju o korisničkim rezervacijama hrane i njihovim statusima u realnom vremenu.
*   `id` (Long, Primarni ključ)
*   `restaurantId` (Long)
*   `restaurantName` (String)
*   `bagName` (String)
*   `price` (Double)
*   `pickupCode` (String) - Jedinstveni 6-karakterni kod (npr. `SO-4921`) koji korisnik pokazuje u restoranu.
*   `status` (String) - Statusi: `PENDING` (Na čekanju), `READY` (Spremno za preuzimanje), `COMPLETED` (Završeno), `CANCELLED` (Otkazano).
*   `orderTime` (Long) - Vremenska oznaka kreiranja rezervacije.

---

## 5. Ključne Funkcionalnosti i Kako Rade

### A. Pretraga i Kategorizacija u Realnom Vremenu
*   Korisnik može kucati tekst u polju za pretragu na ekranu **Pretraga**.
*   Jetpack Compose detektuje svaku promenu unosa preko `onValueChange` i prosleđuje je u `RestaurantViewModel`.
*   ViewModel filtrira listu restorana direktno iz Room baze podataka koristeći reaktivne tokove podataka (`StateFlow`), isključujući potrebu za tradicionalnim pritiskom na dugme "Pretraži".
*   Horizontalne kartice kategorija (Pekare, Vegansko, Kuvana Jela, Marketi) se prikazuju u `LazyRow` i omogućavaju trenutno filtriranje jednim klikom.

### B. Interaktivna Mapa (Google Maps)
*   Ekran **Mapa** koristi `GoogleMap` Compose komponentu za vizuelni prikaz restorana na osnovu njihove geografske širine i dužine.
*   Markeri na mapi su prilagođeni tako da nose informacije o restoranu i kategoriji prevedenoj na srpski jezik (npr. "Pekara", "Vegansko").
*   Klikom na marker otvara se brzi interaktivni prozor (Popup Card) na dnu mape sa detaljima tog restorana i dugmetom za brzi prelazak na detalje ponude.

### C. Shake Detector (Detektor Protresanja)
*   Kao inovativna funkcionalnost za lakši izbor obroka, aplikacija sadrži detektor protresanja telefona.
*   Kroz `SensorEventListener` prate se podaci sa akcelerometra. Kada se detektuje ubrzanje veće od definisanog praga (npr. kada korisnik protrese telefon), aplikacija reaguje.
*   Aplikacija tada nasumično bira jedan od restorana u blizini koji ima aktivne pakete hrane i prikazuje ga korisniku kao predlog dana.

### D. Reaktivni Simulator Statusa Porudžbina (WebSocket/SSE Imitacija)
*   Kada korisnik napravi rezervaciju paketa kroz `BookingBottomSheet`, porudžbina se inicijalno kreira sa statusom `PENDING`.
*   Unutar `OrderRepository.kt` pokreće se asinhroni pozadinski posao (Coroutines `launch` posao) koji simulira komunikaciju sa serverom (poput WebSockets-a ili Server-Sent Events).
*   Nakon nekoliko sekundi, status porudžbine u lokalnoj bazi automatski prelazi u `READY` (Spremno za preuzimanje), a korisniku se na ekranu porudžbina menja vizuelna oznaka, signalizirajući da može da preuzme hranu.

### E. Ekološka Statistika (Eco-Gamification)
*   Svaki put kada korisnik uspešno rezerviše i "spasi" obrok, u njegovom profilu se ažuriraju ekološke metrike:
    *   Broj poena se povećava (svaki spaseni paket nosi eko-bodove).
    *   Ušteda CO₂ gasova se uvećava (prosečno 2.5 kg CO₂ se uštedi po jednom spasenom obroku).
    *   Težina sprečene bačene hrane se sabira (prosečno 1.0 kg hrane po paketu).
*   Ovi podaci su prikazani u vidu prelepih i modernih statističkih kartica na ekranu **Profil**.

---

## 6. Dizajnerske Odluke (Material 3 i Pristupačnost)

UI/UX dizajn aplikacije prati najsavremenije Android trendove:

*   **Pristupačnost (Accessibility):** Svi interaktivni elementi imaju definisanu minimalnu veličinu ekrana osetljivog na dodir od **48.dp** u skladu sa Google standardima. Slikovne komponente sadrže odgovarajući `contentDescription` za čitače ekrana (TalkBack).
*   **Boje i Tema:** Koristi se topla i prijatna paleta boja prilagođena hrani i ekologiji. Primarna zelena boja ukazuje na očuvanje prirode, dok se akcentna žuta koristi za statuse na čekanju i vizuelne akcente.
*   **Edge-to-Edge:** Aplikacija koristi `enableEdgeToEdge()` za ugrađivanje sadržaja iza sistemskih traka (status bar i navigacija), pružajući imerzivno iskustvo.
*   **Negativni Prostor:** Izbegnuta je pretrpanost ekrana korišćenjem izdašnog unutrašnjeg prostora (Padding) i razmaka od minimalno 8dp/16dp na svim ivicama.

---

## 7. Verifikacija i Testiranje

Aplikacija sadrži integrisane jedinične i integracione testove koji verifikuju ispravnost sistema:

*   **JVM Lokalni Testovi (Robolectric):** Koriste se za brzo izvršavanje testova poslovne logike i provere baze podataka na razvojnoj mašini bez potrebe za fizičkim emulatorom.
*   **Pokretanje testova:** Svi testovi se izvršavaju i prolaze bez grešaka pomoću Gradle komande:
    ```bash
    gradle :app:testDebugUnitTest
    ```
    Komanda uspešno gradi projekat, inicijalizuje Room bazu u memoriji, proverava DAO upite, ViewModel stanja i potvrđuje stabilnost aplikacije pre objave.

---

**Aplikacija je u potpunosti spremna za produkciono okruženje i dalju distribuciju!** 🚀
