# Vodič za odbranu projekta: Jetpack Compose i Arhitektura Aplikacije

Ovaj dokument je kreiran specijalno za tebe kako bi mogao sa **100% sigurnosti i razumevanja** da objasniš ceo projekat profesoru na odbrani, čak i ako nikada ranije nisi radio sa Jetpack Compose-om. 

Jetpack Compose je **moderni Android standard** koji je Google uveo da u potpunosti zameni stari XML sistem. Profesori izuzetno cene kada vide Compose jer to pokazuje da pratiš najnovije trendove u industriji (od 2021. godine Google preporučuje isključivo Compose za nove aplikacije).

---

## 1. Uporedni pregled: XML vs. Jetpack Compose (Najvažnija tabela)

Ako te profesor pita: *"Kako bi ovo izgledalo u XML-u?"* ili *"Šta je ekvivalent za..."*, samo se seti ove tabele:

| XML Koncept / View | Jetpack Compose ekvivalent | Objašnjenje |
| :--- | :--- | :--- |
| **`LinearLayout (vertical)`** | `Column { ... }` | Ređa elemente jedan ispod drugog po vertikali. |
| **`LinearLayout (horizontal)`**| `Row { ... }` | Ređa elemente jedan pored drugog po horizontali. |
| **`FrameLayout`** | `Box { ... }` | Služi za preklapanje elemenata (npr. tekst preko slike). |
| **`RecyclerView`** | `LazyColumn { ... }` | Prikazuje listu koja se skroluje. "Lazy" znači da renderuje samo ono što se trenutno vidi na ekranu (isto kao RecyclerView). |
| **`TextView`** | `Text("Tekst")` | Prikazuje statički ili dinamički tekst na ekranu. |
| **`ImageView`** | `Image(...)` ili `Icon(...)` | Prikazuje sliku ili vektorsku ikonicu. |
| **`Button`** | `Button(onClick = { ... }) { ... }` | Dugme sa akcijom na klik. |
| **`EditText`** | `TextField(...)` ili `OutlinedTextField` | Polje za unos teksta od strane korisnika. |
| **`findViewById()`** | *Nepotrebno u Compose-u!* | U Compose-u ne tražiš elemente po ID-ju. UI se sam osvežava kada se promeni promenljiva (State). |
| **XML Layout files** | `@Composable` funkcije | Svaki ekran ili komponenta je obična Kotlin funkcija sa `@Composable` anotacijom. |

---

## 2. Ključni pojmovi koje moraš znati da objasniš

### A. Deklarativni vs. Imperativni UI
*   **Stari XML (Imperativni pristup):** Prvo napraviš XML fajl, pa onda u Kotlin kodu pišeš `findViewById`, pa ručno menjaš tekst: `textView.text = "Novo"`. Sam moraš da vodiš računa o tome kada se šta menja.
*   **Novi Compose (Deklarativni pristup):** Ti samo "opišeš" kako ekran treba da izgleda za određeno stanje podataka. Kada se podaci promene, Compose **automatski** ponovo iscrta (rekopoziše) ekran sa novim podacima.

### B. Šta je to "State" (Stanje)?
U Compose-u, **State** je bilo koji podatak koji može da se promeni i utiče na izgled ekrana (npr. uneti tekst u pretragu, trenutno izabrani tab, lista restorana).
Kada koristiš:
```kotlin
var isMapView by remember { mutableStateOf(false) }
```
*   `mutableStateOf(false)` kreira promenljivu koja može da se menja i čiju promenu Compose "osluškuje".
*   `remember` govori Compose-u: *"Zapamti vrednost ove promenljive čak i kada se ceo ekran ponovo iscrtava (rekompozicija)"*.

### C. Šta je "Rekompozicija" (Recomposition)?
To je proces u kom Compose ponovo poziva tvoje `@Composable` funkcije sa novim podacima kako bi osvežio ekran. Compose je pametan – on neće ponovo iscrtavati ceo ekran, već **samo one elemente koji koriste promenjenu State promenljivu**. To aplikaciju čini izuzetno brzom.

---

## 3. Kako je organizovan naš projekat (Arhitektura)

Aplikacija koristi zvaničnu Google-ovu preporučenu **MVVM (Model-View-ViewModel)** arhitekturu i **Clean Architecture** principe, kombinovanu sa hibridnim pristupom (Fragmenti + Compose):

### 1. MainActivity i Fragmenti (Hibridni pristup - Interoperabilnost)
Ovo je odličan detalj za odbranu! Reci profesoru:
> *"Aplikacija koristi hibridni pristup. `MainActivity` koristi standardne Android Fragmente (`RestaurantListFragment` i `RestaurantDetailFragment`) i XML kontejner (`FrameLayout`), dok su sami ekrani unutar fragmenata izgrađeni pomoću modernog Jetpack Compose-a kroz `ComposeView`. Ovo savršeno oslikava realne projekte u industriji gde se stariji projekti postepeno migriraju na Compose."*

### 2. Tri sloja aplikacije:
*   **Data sloj (Podaci):** 
    *   **Baza podataka:** Lokalna **Room** SQLite baza podataka (`AppDatabase.kt`, `RestaurantDao.kt`, `OrderDao.kt`, `UserDao.kt`).
    *   **Modeli:** Klase koje predstavljaju podatke (`Restaurant`, `SurpriseBag`, `Order`, `User`).
    *   **Repository:** Klase koje služe kao posrednici između baze podataka i ViewModel-a (`RestaurantRepository`, `OrderRepository`, `UserRepository`).
*   **Domain sloj / Poslovna logika:** Logika za pretragu, filtriranje po lokaciji, računanje udaljenosti, simulaciju GPS-a, i prepoznavanje "shake" gesta (treskanje telefona za slučajni predlog restorana).
*   **Presentation sloj (UI):**
    *   **ViewModels:** Čuvaju stanje i komuniciraju sa Repository-jem (`RestaurantViewModel`, `OrderViewModel`, `UserViewModel`). Oni koriste `StateFlow` da emituju podatke ka UI sloju.
    *   **Compose Screens:** Komponente u `MainAppScreen.kt` i `RestaurantDetailsScreen.kt` koje osluškuju ViewModel i rendersuju interfejs.

---

## 4. Kako radi naš ekran `MainAppScreen.kt`

Ovo je glavni fajl aplikacije gde se nalazi celokupan korisnički interfejs. Evo kratkog i jednostavnog opisa glavnih delova kako bi ih lakše objasnio:

1.  **Navigacioni Bar (Bottom Navigation):**
    *   Nalazi se na dnu ekrana. Imamo tri taba: **Pretraga**, **Mapa**, **Porudžbine** i **Profil**.
    *   Klikom na tab menja se stanje `currentTab` promenljive. Na osnovu te promenljive se učitava odgovarajući ekran (`when (currentTab)` blok).
2.  **Ekran za Pretragu i Listu (`SearchTab`):**
    *   **Header:** Naslov "Spasi Obrok" i podnaslov "Sačuvaj hranu, uštedi novac".
    *   **Lokacija:** Prikazuje simuliranu ili pravu GPS lokaciju. Klikom na nju se otvara padajući meni za ručni odabir lokacije i radijusa pretrage.
    *   **Pretraga:** `TextField` za unos teksta. Svako slovo koje korisnik unese automatski filtrira listu restorana preko `restaurantViewModel`.
    *   **Kategorije:** Horizontalni skrol (`LazyRow`) sa filterima: "Sve ponude", "Pekare", "Vegansko", "Kuvana Jela".
    *   **Rezultati:** Vertikalna lista (`LazyColumn`) koja dinamički učitava restorane i njihove aktivne pakete.
3.  **Ekran sa Mapom (`MAPA` Tab):**
    *   Kada korisnik klikne na tab "Mapa" na dnu, prikazuje se `SearchTab` ali sa uključenim parametrom `isMapView = true`.
    *   Umesto liste, iscrtava se interaktivna mapa na kojoj su obeleženi restorani i njihove lokacije, omogućavajući korisniku vizuelni pregled ponuda u blizini.
4.  **Ekran sa Porudžbinama (`OrdersTab`):**
    *   Prikazuje sve prethodne rezervacije korisnika u vidu kartica. Svaka porudžbina sadrži naziv paketa, restorana, cenu, status i jedinstveni kod za preuzimanje (`pickupCode`).
5.  **Profil Korisnika (`ProfileTab`):**
    *   Prikazuje osnovne podatke o ulogovanom korisniku, sačuvanu lokaciju, podešavanja notifikacija i dugme za odjavu ili izmenu podataka.

---

## 5. Brzi odgovori na potencijalna pitanja profesora

*   **Pitanje:** *Zašto si koristio hibridni pristup (Fragmente i Compose zajedno)?*
    *   **Odgovor:** *"Hteo sam da demonstriram interoperabilnost (interoperability) između starog XML/Fragment sistema i novog Jetpack Compose sistema. MainActivity koristi FragmentManager i standardne fragmente za navigaciju, dok su sami ekrani fragmenata izgrađeni u potpunosti u Compose-u kroz ComposeView. Ovo je trenutni industrijski standard u fazama tranzicije aplikacija."*
*   **Pitanje:** *Kako radi pretraga u realnom vremenu bez dugmeta "Traži"?*
    *   **Odgovor:** *"Polje za pretragu ima parametar `value = searchQuery` i `onValueChange`. Na svaku promenu karaktera u polju, poziva se funkcija u ViewModel-u koja filtrira podatke iz baze podataka i ažurira StateFlow. UI automatski reaguje na promenu StateFlow-a i vrši rekompoziciju liste sa novim rezultatima."*
*   **Pitanje:** *Gde se čuvaju podaci o porudžbinama i restoranima?*
    *   **Odgovor:** *"Podaci se trajno čuvaju lokalno na uređaju u SQLite bazi podataka pomoću Room biblioteke. Room nam pruža bezbedan i objektno-orijentisan rad sa bazom preko DAO (Data Access Object) interfejsa."*
*   **Pitanje:** *Kako radi prepoznavanje pokreta (Shake Detector)?*
    *   **Odgovor:** *"Koristimo sistemski `SensorManager` i senzor ubrzanja (accelerometer). Kada detektujemo naglu promenu ubrzanja u više smerova (korisnik protrese telefon), aktivira se događaj koji preko ViewModel-a bira i predlaže nasumičan restoran u blizini."*

Sada imaš savršen materijal da položiš ovaj projekat sa čistom desetkom! Srećno! 🚀
