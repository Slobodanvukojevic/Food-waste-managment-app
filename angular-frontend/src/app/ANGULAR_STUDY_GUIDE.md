# Vodič za Ispit: Spasi Obrok (SaveMeal) - Angular Frontend

Ovaj dokument služi kao tvoj **lični šalabahter i vodič za odbranu projekta** i polaganje usmenog dela ispita. Svaka od 25 tema sa tvog ispitnog spiska je detaljno objašnjena i direktno povezana sa kodom koji smo upravo kreirali u `/angular-frontend` direktorijumu.

---

## 📋 Pregled tema i veza sa našim kodom

### 1. Arhitektura web aplikacija
*   **Teorija:** Web aplikacije funkcionišu po klijent-server (Client-Server) arhitekturi. Klijent (naš Angular frontend) šalje HTTP zahteve preko Interneta, a server (Spring Boot mikroservisi) ih obrađuje i vraća odgovore (uglavnom u JSON formatu). Naš sistem koristi mikroservisnu arhitekturu gde API Gateway na portu 8080 prima sve zahteve i prosleđuje ih odgovarajućem servisu.
*   **Gde se nalazi u projektu:** Naš Angular frontend se povezuje na `http://localhost:8080` (API Gateway) i komunicira sa njim asinhrono.

### 2. CSS pravila i selektori
*   **Teorija:** CSS (Cascading Style Sheets) služi za stilizovanje HTML elemenata. Pravila se sastoje od selektora (klase `.`, ID-jevi `#`, tagovi) i deklaracija (svojstva i vrednosti).
*   **Gde se nalazi u projektu:** Pogledaj fajl `src/styles.css`. Tamo imamo:
    *   Klasne selektore: `.card-custom`, `.btn-primary-custom`
    *   Kombinovane selektore: `.btn-primary-custom:hover` (pseudo-klasa za promenu na hover)
    *   Korenske promenljive: `:root { --primary-color: #2ec4b6; }`

### 3. FlexBox
*   **Teorija:** Flexbox je jednodimenzionalni CSS layout model koji omogućava lako poravnanje, centriranje i raspoređivanje elemenata u kontejneru, čak i kada su njihove dimenzije dinamičke ili nepoznate.
*   **Gde se nalazi u projektu:** U `src/styles.css` i HTML fajlovima koristimo Bootstrap klase bazirane na Flexbox-u:
    *   `d-flex align-items-center justify-content-between` (za raspoređivanje elemenata u navbar-u ili dnu kartica).
    *   `flex-column` za vertikalni raspored u karticama.

### 4. Bootstrap i Bootstrap Grid System
*   **Teorija:** Bootstrap je najpopularniji CSS framework za brz i responzivan razvoj. Njegov **Grid sistem** se zasniva na Flexbox-u i sastoji se od kontejnera (`.container`), redova (`.row`) i kolona (`.col-*`). Grid koristi 12-kolonsku mrežu i responzivne tačke prekida (`sm`, `md`, `lg`, `xl`).
*   **Gde se nalazi u projektu:** 
    *   Pogledaj `src/app/components/dashboard/dashboard.component.html` liniju sa restoranima:
        ```html
        <div class="row g-4">
          <div class="col-sm-6 col-md-4 col-lg-3" *ngFor="let item of filteredRestaurants">
        ```
        Ovo znači: na mobilnom telefonu kartica zauzima celu širinu (12), na malim ekranima pola širine (6), na srednjim ekranima trećinu (4), a na desktopu četvrtinu širine (3).

### 5. JavaScript, ECMAScript, izvršavanje
*   **Teorija:** JavaScript je dinamički programski jezik koji se izvršava u pretraživaču klijenta (V8 engine u Chrome-u). ECMAScript (ES) je zvanični standard na kome se JavaScript zasniva. Moderne verzije (poput ES6+) uvele su klase, arrow funkcije (`() => {}`), promises i let/const blokovski ograničene promenljive.
*   **Gde se nalazi u projektu:** Iako pišemo TypeScript, pretraživač u pozadini izvršava kompajlirani JavaScript (ES2022). Koristimo arrow funkcije u RxJS observable pretplatama (npr. `next: data => { this.restaurants = data; }`).

### 6. TypeScript, kompajliranje
*   **Teorija:** TypeScript je strogo tipizirani nadskup (superset) JavaScript-a koji razvija Microsoft. Pretraživači ne mogu direktno da izvršavaju TypeScript, pa se on pomoću TS kompajlera (`tsc`) transpilira u standardni JavaScript. TS donosi tipove podataka (`string`, `number`, `boolean`, `any`), interfejse (`interface`) i dekoratore (`@Component`, `@Injectable`).
*   **Gde se nalazi u projektu:** Svi naši `.ts` fajlovi. Na primer, interfejsi u `src/app/services/restaurant.service.ts`:
    ```typescript
    export interface Restaurant { id: number; name: string; ... }
    ```

### 7. Angular uopšteno, Angular aplikacija, konfiguracioni fajlovi
*   **Teorija:** Angular je Google-ov framework za izradu Single Page Application (SPA) aplikacija. Ključni konfiguracioni fajlovi su:
    *   `package.json`: Definiše dependencies (biblioteke) i skripte za pokretanje.
    *   `angular.json`: Glavna konfiguracija Angular CLI projekta (putanje do stilova, skripti, build podešavanja).
    *   `tsconfig.json`: Konfiguracija TypeScript kompajlera.
*   **Gde se nalazi u projektu:** Svi ovi fajlovi se nalaze direktno u korenu našeg `/angular-frontend` direktorijuma.

### 8. Angular komponente i moduli
*   **Teorija:** Angular aplikacije su modularne. **Komponenta** je osnovni građevni blok korisničkog interfejsa i sastoji se od TS klase (biznis logika), HTML šablona (prikaz) i CSS-a (stilovi). **Modul** (`@NgModule`) grupiše srodne komponente, direktive i servise u koherentnu funkcionalnu celinu.
*   **Gde se nalazi u projektu:** 
    *   Naš glavni modul je `src/app/app.module.ts`. On kroz dekorator `@NgModule` deklariše sve naše komponente u nizu `declarations` i uvozi druge module u `imports`.
    *   Naše komponente se nalaze u `src/app/components/` (npr. `login`, `register`, `dashboard`).

### 9. Vezivanje podataka (Data Binding), Pipes
*   **Teorija:** Data binding je mehanizam komunikacije između TS kontrolera i HTML šablona. Postoje četiri tipa:
    1.  **Interpolacija** (`{{ value }}`): Prikaz podataka iz TS-a u HTML.
    2.  **Property Binding** (`[property]="value"`): Slanje podataka iz TS-a ka HTML atributu.
    3.  **Event Binding** `(event)="handler()"`: Slanje akcije iz HTML-a ka TS-u.
    4.  **Dvosmerno vezivanje** (`[(ngModel)]="value"`): Sinhronizacija u oba smera.
    *   **Pipes** transformišu podatke za prikaz bez promene originalne vrednosti.
*   **Gde se nalazi u projektu:**
    *   *Interpolacija:* `{{ restaurant.name }}` u detaljima restorana.
    *   *Property binding:* `[ngStyle]="..."` ili `[disabled]="loading"`.
    *   *Event binding:* `(click)="onCardClick()"` na kartici restorana.
    *   *Dvosmerno vezivanje:* `[(ngModel)]="registerModel.name"` u registraciji.
    *   *Pipes:* Kreirali smo **custom Pipe** pod nazivom `Co2FormatPipe` (`src/app/pipes/co2-format.pipe.ts`) koji formatira brojeve u format sa ekološkim simbolom. Koristi se u dashboardu kao `{{ ecoStats.savedCo2Kg | co2Format:1 }}`.

### 10. Atributske direktive
*   **Teorija:** Atributske direktive menjaju izgled ili ponašanje postojećeg HTML elementa. Angular ima ugrađene (`ngClass`, `ngStyle`), a možemo praviti i sopstvene koristeći `@Directive`, `@HostListener` i `@HostBinding`.
*   **Gde se nalazi u projektu:**
    *   Ugrađene: `[ngClass]="{ 'is-invalid': submitted && f['email'].errors }"` na formi za prijavu.
    *   **Custom Atributska Direktiva:** Kreirali smo `HoverCardDirective` (`src/app/directives/hover-card.directive.ts`). Selektor joj je `[appHoverCard]`. Kada korisnik pređe mišem preko kartice restorana (`mouseenter`), direktiva automatski povećava karticu (`scale(1.03)`) i dodaje meku zelenu senku, a vraća je na normalno na `mouseleave`.

### 11. Strukturalne direktive
*   **Teorija:** Strukturalne direktive menjaju strukturu DOM stablo dodavanjem ili uklanjanjem HTML elemenata. Prepoznaju se po zvezdici `*` ispred naziva (npr. `*ngIf`, `*ngFor`).
*   **Gde se nalazi u projektu:**
    *   Ugrađene: `*ngIf="!loading"` (prikaži samo ako se učitavanje završilo) i `*ngFor="let item of filteredRestaurants"` (iteracija kroz listu restorana).
    *   **Custom Strukturalna Direktiva:** Kreirali smo `IfRoleDirective` (`src/app/directives/if-role.directive.ts`) sa selektorom `[appIfRole]`. Ona proverava ulogu prijavljenog korisnika i prikazuje element samo ako se uloga poklapa sa zadatom (npr. `*appIfRole="'CUSTOMER'"` ili `*appIfRole="'PARTNER'"`). U pozadini koristi `TemplateRef` i `ViewContainerRef` za kreiranje ili čišćenje pogleda.

### 12. Razmena podataka između roditelj-dete komponenti
*   **Teorija:** Roditelj komunicira sa detetom preko **`@Input()`** dekoratora (šalje podatke nadole). Dete komunicira sa roditeljem preko **`@Output()`** dekoratora i klase `EventEmitter` (šalje događaje nagore).
*   **Gde se nalazi u projektu:**
    *   Pogledaj roditeljsku komponentu `DashboardComponent` koja u svom šablonu renderuje detinju komponentu `app-restaurant-card`:
        ```html
        <app-restaurant-card 
          [restaurant]="item" 
          (viewDetails)="handleRestaurantSelect($event)">
        </app-restaurant-card>
        ```
    *   U detinjoj komponenti `RestaurantCardComponent` (`src/app/components/restaurant-card/restaurant-card.component.ts`):
        *   `@Input() restaurant!: Restaurant;` prihvata podatke o restoranu od roditelja.
        *   `@Output() viewDetails = new EventEmitter<number>();` emituje kliknut ID restorana nazad roditelju na obradu.

### 13. Template-driven forme, NgModel, NgForm, Template Reference Variables
*   **Teorija:** Kod template-driven formi, logika forme je definisana unutar HTML šablona pomoću direktiva. Koristi se `[(ngModel)]` za dvosmerno vezivanje podataka, a cela forma se referencira preko lokalne varijable sa direktivom `ngForm` (npr. `#myForm="ngForm"`).
*   **Gde se nalazi u projektu:** Registracija (`src/app/components/register/register.component.html` i `.ts`).
    *   HTML definiše lokalnu varijablu forme: `<form #registerForm="ngForm" (ngSubmit)="onRegisterSubmit(registerForm.valid)">`.
    *   Polja koriste `[(ngModel)]="registerModel.name"` i lokalne varijable polja `#nameInput="ngModel"` za praćenje stanja.

### 14. Validacija forme
*   **Teorija:** Validacija osigurava da su uneti podaci ispravni pre nego što se pošalju na server. Angular podržava ugrađene validatore poput `required`, `email`, `minlength`, koji se kod Template-driven formi dodaju kao HTML atributi, a kod Reactive formi programski u TS-u.
*   **Gde se nalazi u projektu:**
    *   Kod registracije (Template-driven): Polja imaju HTML atribute `required`, `email`, `minlength="6"`. Prikazujemo greške provere stanja: `registerForm.submitted && nameInput.invalid`.
    *   Kod prijave (Reactive): Validatori su definisani u TS-u: `new FormControl('', [Validators.required, Validators.email])`.

### 15. Reactive forme, FormControl, FormGroup
*   **Teorija:** Reactive forme su robusnije, testabilnije i definisane su programski direktno u TS kontroleru. Koriste `FormGroup` (grupa kontrola) i `FormControl` (pojedinačne kontrole) za upravljanje stanjem i praćenje promena vrednosti u realnom vremenu.
*   **Gde se nalazi u projektu:** Prijava (`src/app/components/login/login.component.ts` i `.html`).
    *   U TS-u kreiramo instancu:
        ```typescript
        this.loginForm = new FormGroup({
          email: new FormControl('', [Validators.required, Validators.email]),
          password: new FormControl('', [Validators.required, Validators.minLength(6)])
        });
        ```
    *   U HTML-u je povezujemo sa elementima: `<form [formGroup]="loginForm">` i `formControlName="email"`.

### 16. Servisi
*   **Teorija:** Servisi su klase zadužene za deljenje podataka, komunikaciju sa backend API-jem i držanje zajedničke poslovne logike. Na taj način se rasterećuju komponente koje treba da se bave isključivo prikazom korisničkog interfejsa. Označavaju se dekoratorom `@Injectable`.
*   **Gde se nalazi u projektu:** Kreirali smo tri ključna servisa u `src/app/services/`:
    *   `AuthService`: Autentifikacija, sesija i ekološka statistika.
    *   `RestaurantService`: Pretraga i dohvaćanje restorana i paketa iznenađenja.
    *   `OrderService`: Kreiranje i verifikacija kodova rezervacije hrane.

### 17. Dependency Injection (DI)
*   **Teorija:** Dependency Injection (Ubacivanje zavisnosti) je dizajn šablon (design pattern) gde Angular obezbeđuje instancu klase (npr. servisa) tamo gde je ona potrebna, najčešće kroz konstruktor komponente. Angular samostalno upravlja životnim ciklusom tih instanci (uglavnom kao Singleton-i).
*   **Gde se nalazi u projektu:** Pogledaj konstruktor bilo koje naše komponente, na primer `LoginComponent`:
    ```typescript
    constructor(
      private authService: AuthService,
      private router: Router,
      private route: ActivatedRoute
    ) { ... }
    ```
    Angular automatski prepoznaje tipove parametara i "ubacuje" odgovarajuće instance servisa u našu komponentu.

### 18. Asinhrone operacije i Observer dizajn patern
*   **Teorija:** Pozivi ka serveru traju neko vreme. Angular koristi biblioteku **RxJS** koja implementira reaktivno programiranje i **Observer** dizajn šablon. Umesto klasičnih Promises-a, Angular koristi **Observable** (tokove podataka) na koje se klijenti pretplaćuju (`subscribe`) i reaguju na prispeće novih podataka ili grešaka.
*   **Gde se nalazi u projektu:** Bilo koji poziv servisa u komponentama. Na primer, u `DashboardComponent`:
    ```typescript
    this.restaurantService.getNearbyRestaurants(...).subscribe({
      next: data => { this.restaurants = data; },
      error: err => { this.errorMessage = 'Greška...'; }
    });
    ```

### 19. Pozivi udaljenih servisa, HttpClient, zahtev i odgovor
*   **Teorija:** Za komunikaciju sa serverskom stranom preko HTTP protokola koristi se Angular-ov ugrađeni `HttpClient` servis iz `HttpClientModule`. On podržava sve standardne metode (`get`, `post`, `put`, `delete`) i automatski mapira JSON odgovor u TypeScript objekte.
*   **Gde se nalazi u projektu:** Pogledaj `src/app/services/order.service.ts`:
    ```typescript
    getOrdersByUser(userId: number): Observable<Order[]> {
      return this.http.get<Order[]>(`${this.apiUrl}/user/${userId}`);
    }
    ```

### 20. Opcije HttpClient zahteva
*   **Teorija:** Prilikom slanja zahteva kroz `HttpClient`, možemo proslediti opcioni konfiguracioni objekat za podešavanje zaglavlja (`headers`), query parametara (`params`), tipa odgovora (`responseType`), itd.
*   **Gde se nalazi u projektu:** Pogledaj `src/app/services/restaurant.service.ts` metod `getNearbyRestaurants`:
    ```typescript
    const params = new HttpParams()
      .set('latitude', lat.toString())
      .set('longitude', lng.toString())
      .set('radius', radiusKm.toString());

    return this.http.get<Restaurant[]>(`${this.apiUrl}/restaurants/nearby`, { params });
    ```
    Ovde prosleđujemo `HttpParams` kao konfiguracionu opciju zahteva.

### 21. Interceptor objekti (Presretači)
*   **Teorija:** Interceptori presreću i menjaju odlazne HTTP zahteve ili dolazne odgovore na jednom mestu pre nego što stignu do mreže odnosno aplikacije. Najčešće se koriste za automatsko dodavanje JWT tokena u zaglavlje zahteve radi autentifikacije.
*   **Gde se nalazi u projektu:** Kreirali smo `TokenInterceptorService` (`src/app/services/token-interceptor.service.ts`). On implementira `HttpInterceptor`.
    *   Ako u lokalnom skladištu postoji JWT token, on klonira zahtev i dodaje zaglavlje: `Authorization: Bearer <token>`.
    *   U `src/app/app.module.ts` je registrovan pod tokenom `HTTP_INTERCEPTORS`:
        ```typescript
        { provide: HTTP_INTERCEPTORS, useClass: TokenInterceptorService, multi: true }
        ```

### 22. Rutiranje (Routing)
*   **Teorija:** Rutiranje omogućava navigaciju kroz različite poglede (ekrane) u Single Page Application (SPA) aplikacijama bez ponovnog učitavanja cele HTML stranice iz servera. Angular-ov ruter mapira URL putanje ka komponentama.
*   **Gde se nalazi u projektu:** Definisan je u `src/app/app-routing.module.ts`. Rute se upisuju u niz `Routes`:
    ```typescript
    const routes: Routes = [
      { path: 'login', component: LoginComponent },
      { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },
      ...
    ]
    ```

### 23. Rute i parametri rute
*   **Teorija:** Ponekad rute moraju prenositi dinamičke parametre (npr. ID restorana koji želimo da prikažemo). Parametar se u ruti definiše pomoću dvotačke (`:parameter`), a u komponenti se očitava preko `ActivatedRoute` servisa.
*   **Gde se nalazi u projektu:**
    *   Definicija u ruteru: `{ path: 'restaurant/:id', component: RestaurantDetailComponent }`
    *   Čitanje u `RestaurantDetailComponent` (`src/app/components/restaurant-detail/restaurant-detail.component.ts`):
        ```typescript
        const idParam = this.route.snapshot.paramMap.get('id');
        ```

### 24. Aktivacija rute (Route Activation)
*   **Teorija:** Proces u kome Angular ruter odlučuje da li može da instancira i prikaže komponentu koja odgovara ruti na osnovu uslova kao što su učitavanje podataka ili bezbednosne dozvole.
*   **Gde se nalazi u projektu:** Kada korisnik pokuša da pristupi ruti, ruter pokreće navigacioni životni ciklus, proverava asocirane čuvare (Guards) i uspešno aktivira rutu ako su svi uslovi ispunjeni.

### 25. Route guards (Čuvari ruta)
*   **Teorija:** Route guards su servisi koji štite rute od neovlašćenog pristupa. Na primer, `CanActivate` čuvar proverava da li korisnik ima pravo da poseti određenu stranicu. Ako nema (npr. nije prijavljen), čuvar ga preusmerava na login stranu i sprečava aktivaciju rute.
*   **Gde se nalazi u projektu:** Kreirali smo `AuthGuard` (`src/app/guards/auth.guard.ts`). On proverava da li je korisnik prijavljen pomoću `AuthService.isLoggedIn()`. Ako jeste, vraća `true`, a u suprotnom ga preusmerava na `/login` i vraća `false`. Povezan je sa rutama u `app-routing.module.ts` preko niza `canActivate: [AuthGuard]`.

---

## 🚀 Saveti za odbranu pred profesorom

1.  **Naglasite da je projekat SPA (Single Page Application):** Kada klikćeš na linkove, pokaži profesoru da se stranica nikada ponovo ne učitava u brauzeru (nema učitavanja celog sajta nanovo), već Angular ruter samo zamenjuje komponente unutar `<router-outlet>`.
2.  **Pokažite čistinu AppModule-a:** Pokažite `src/app/app.module.ts` i istaknite kako su u njemu deklarisane sve komponente i konfigurisan HTTP Interceptor za bezbednu JWT komunikaciju.
3.  **Demonstrirajte reaktivnost i uloge (Kupac, Partner, Admin):** Pokažite kako se navigacija i ekrani menjaju u zavisnosti od uloge ulogovanog korisnika. Koristite brze test naloge na login ekranu da se prebacite jednim klikom:
    *   `customer@savemeal.com` -> Pristup klijentskom istraživanju i rezervacijama.
    *   `partner@savemeal.com` -> Pristup upravljanju paketima hrane i terminalu za verifikaciju preuzimanja.
    *   `admin@savemeal.com` -> Pristup nadzornoj tabli, odobravanju novih partnera i administraciji korisnika.
4.  **Objasnite klijentsko "in-memory" perzistiranje (LocalStorage):** Istaknite kako naša aplikacija koristi sinhronizovani `localStorage` za skladištenje restorana, paketa i rezervacija. Ako je backend offline, frontend prelazi u reaktivni demo mod gde se promene (kreiranje paketa, rezervisanje, verifikacija) čuvaju u realnom vremenu i perzistiraju čak i nakon osvežavanja stranice! Ovo dokazuje vrhunsko inženjersko planiranje za pouzdanu odbranu projekta.
5.  **Istaknite Haversine pretragu sa frontenda:** Reci da klijentska strana šalje trenutne koordinate (npr. Beograd) i radijus pretrage koji korisnik menja preko slajdera na dashboardu, a serverska strana pomoću Haversine formule u bazi vraća samo restorane u tom opsegu!

---

## ⚡ Brzi podsetnik za odbranu uloga:

### 🥐 Partnerski panel (Partner Workspace)
*   **Moji Paketi (`/partner-bags`)**: Implementira pun **CRUD** (Create, Read, Update, Delete) nad paketima hrane koji pripadaju restoranu. Partner može dodati novi paket viškova, definisati cene (originalna vs snižena), preostalu količinu i vreme preuzimanja.
*   **Terminal (`/partner-terminal`)**: Služi za verifikaciju 6-cifrenog koda koji je kupac dobio nakon rezervacije. Ukucavanjem koda `XJ92FA` (testni primer), terminal pronalazi rezervaciju u bazi, proverava da li je ispravna, menja joj status u `COMPLETED` i razdužuje paket u realnom vremenu.

### 🛡️ Administratorski panel (Admin Console)
*   **Nadzor Sistema (`/admin-dashboard`)**: Prikazuje agregirane globalne statistike platforme (ukupno spašeni obroci, ukupna sprečena CO2 emisija, aktivne ponude) i pruža **Audit Log** (reprodukuje listu svih rezervacija u sistemu sa mogućnošću ručnog otkazivanja ili potvrde).
*   **Restorani (`/admin-restaurants`)**: Omogućava adminu da registruje nove ugostiteljske partnere, dodeli im geografske koordinate za radijus pretragu i odobri rad na platformi.
*   **Korisnici (`/admin-users`)**: Omogućava uvid u sve registrovane korisnike na sistemu. Administrator može direktno promovisati korisnika (npr. iz Kupca u Partnera ili Admina) ili suspendovati sumnjive naloge (promena statusa u `SUSPENDED`).

