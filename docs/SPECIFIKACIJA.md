# ShadowTheater: funkcionalna specifikacija

| | |
|---|---|
| **Člani** | Alek Mitić |
| **Repozitorij** | ‹povezava na GitHub› |
| **Platforma in orodja** | Android, Android Studio, Kotlin, Jetpack Compose (Material 3) |
| **Različica dokumenta** | 0.1, 14. 12. 2026 |

---

## 1. Uvod

### 1.1 Namen

ShadowTheater je aplikacija za spremljanje, ocenjevanje in komentiranje filmov. Namenjena je ljubiteljem filmov, ki želijo na enem mestu poiskati filme, pogledati oceno in prebrati mnenja drugih, da se odločijo, ali je film vreden ogleda.

Aplikacija rešuje problem, da ni enotnega mesta, kjer bi uporabnik spremljal filme, ki si jih želi ogledati, in preveril, ali so tega vredni. Že ogledane filme lahko oceni in svoje mnenje deli z drugimi.

### 1.2 Uporabniki

| Vloga | Opis |
|---|---|
| Član | Ljubitelj filmov, ki želi slediti filmom, jih oceniti in prebrati mnenja drugih. |
| Administrator | Skrbnik kataloga, ki dodaja, popravlja in briše filme. |

### 1.3 Obseg

**Aplikacija omogoča:**

- prijavo z vlogo člana ali administratorja,
- pregled seznama filmov in podrobnosti filma s posterjem,
- sledenje filmom in prikaz sledenih filmov na domači strani,
- ocenjevanje (1–5 zvezdic) in pisanje recenzij,
- administratorju dodajanje, urejanje in brisanje filmov.

**Izven obsega** (v tej različici aplikacija tega ne dela):

- izposoja, nakup in predvajanje filmov,
- spletna različica in skupni strežnik (podatki so samo na eni napravi),
- AI pregled filma in playlisti.

### 1.4 Slovar pojmov

| Pojem | Pomen v tej aplikaciji |
|---|---|
| Sledenje | Član si film shrani na svojo domačo stran. |
| Recenzija | Ocena od 1 do 5 zvezdic z neobveznim besedilom. En uporabnik ima za film največ eno. |
| Komentar | Odgovor na recenzijo (načrtovano, US-09). |
| Poster | Slika filma, ki jo administrator doda kot spletno povezavo. |

---

## 2. Funkcionalne zahteve

**Prioritete (MoSCoW):** Must, Should, Could, Won't.

### US-01: Prijava

**Kot** uporabnik **želim** se prijaviti, **da** vidim svoje sledene filme in pravice svoje vloge.

**Prioriteta:** Must

```gherkin
Scenario: uspešna prijava
  Given sem na zaslonu za prijavo
  When vnesem "user" in geslo "user" ter pritisnem "Login"
  Then se odpre domača stran z napisom "Welcome, user!"

Scenario: napačno geslo
  Given sem na zaslonu za prijavo
  When vnesem "user" in geslo "abc"
  Then ostanem na zaslonu in vidim "Incorrect username or password"
```

### US-02: Pregled filma

**Kot** član **želim** videti podatke o filmu, **da** se odločim, ali ga bom gledal.

**Prioriteta:** Must

```gherkin
Scenario: film z ocenami
  Given film ima oceni 5 in 4
  When ga odprem na seznamu
  Then vidim naslov, leto, opis in povprečje 4,5 z dvema ocenama

Scenario: film brez opisa in ocen
  Given film nima opisa in ocen
  When ga odprem
  Then vidim "No description yet." in "No ratings yet"
```

### US-03: Sledenje filmu

**Kot** član **želim** slediti filmu, **da** ga ne pozabim.

**Prioriteta:** Must

```gherkin
Scenario: začnem slediti
  Given filmu "Inception" ne sledim
  When pritisnem "Follow"
  Then se gumb spremeni v "Unfollow" in film je na domači strani

Scenario: prazna domača stran
  Given ne sledim nobenemu filmu
  When odprem domačo stran
  Then vidim "You're not following any movies."
```

### US-04: Ocena in recenzija

**Kot** član **želim** film oceniti in opisati, **da** delim mnenje z drugimi.

**Prioriteta:** Must

```gherkin
Scenario: shranim recenzijo
  Given sem na strani filma
  When izberem 4 zvezdice, napišem besedilo in pritisnem "Save review"
  Then se recenzija pokaže v razdelku "Reviews" in povprečje se posodobi

Scenario: brez izbrane ocene
  Given še nisem izbral zvezdic
  When napišem besedilo
  Then je gumb "Save review" onemogočen

Scenario: popravim svojo recenzijo
  Given sem film že ocenil
  When izberem drugo oceno in pritisnem "Update review"
  Then imam za ta film še vedno eno recenzijo z novo oceno
```

### US-05: Dodajanje filma

**Kot** administrator **želim** dodati film s posterjem, **da** je katalog aktualen.

**Prioriteta:** Must

```gherkin
Scenario: uspešno dodajanje
  Given sem prijavljen kot administrator
  When vnesem naslov, leto in povezavo do slike ter pritisnem "Save movie"
  Then se film pokaže na seznamu, poster pa na njegovi strani

Scenario: neveljaven vnos
  Given sem na obrazcu za film
  When je naslov prazen ali leto izven 1888–2100
  Then je gumb "Save movie" onemogočen

Scenario: povezava do slike ne deluje
  Given film ima napačno povezavo do posterja
  When odprem stran filma
  Then vidim "Couldn't load the poster."
```

### US-06: Urejanje in brisanje filma

**Kot** administrator **želim** popraviti ali izbrisati film, **da** v katalogu ni napačnih podatkov.

**Prioriteta:** Must

```gherkin
Scenario: brisanje
  Given sem administrator na strani filma
  When pritisnem "Delete movie" in potrdim z "Delete"
  Then film, njegova sledenja in recenzije izginejo

Scenario: preklic
  Given je odprto potrditveno okno
  When pritisnem "Cancel"
  Then film ostane nespremenjen

Scenario: član nima pravic
  Given sem prijavljen kot član
  When odprem stran filma
  Then gumbov "Edit movie" in "Delete movie" ni
```

### US-07: Hramba podatkov

**Kot** član **želim**, da se moja sledenja in ocene ohranijo, **da** jih ne vnašam znova.

**Prioriteta:** Must

```gherkin
Scenario: ponovni zagon
  Given sledim filmu in sem ga ocenil
  When aplikacijo zaprem, jo znova odprem in se prijavim
  Then sta sledenje in ocena še vedno tam

Scenario: izbrisan privzeti film
  Given je administrator izbrisal film "Avatar"
  When aplikacijo znova zaženem
  Then filma "Avatar" ni na seznamu
```

### US-08: Iskanje po naslovu

**Kot** član **želim** iskati po naslovu, **da** hitro najdem film.

**Prioriteta:** Should

```gherkin
Scenario: zadetek
  Given je v katalogu film "Interstellar"
  When v iskalnik vpišem "inter"
  Then je film med zadetki

Scenario: brez zadetkov
  Given noben naslov ne vsebuje "xyz"
  When iščem "xyz"
  Then vidim "No results."
```

### US-09: Komentiranje recenzij

**Kot** član **želim** komentirati recenzijo, **da** se o filmu pogovarjam z drugimi.

**Prioriteta:** Should

```gherkin
Scenario: dodam komentar
  Given obstaja recenzija
  When napišem komentar in ga oddam
  Then se pokaže pod recenzijo z mojim imenom

Scenario: prazen ali predolg komentar
  Given pišem komentar
  When je prazen ali daljši od 500 znakov
  Then se ne shrani in vidim sporočilo o napaki
```

### US-10: Brisanje recenzij

**Kot** član **želim** izbrisati svojo recenzijo, **da** umaknem mnenje. Administrator lahko izbriše katerokoli.

**Prioriteta:** Should

```gherkin
Scenario: izbrišem svojo recenzijo
  Given sem film ocenil
  When pritisnem "Delete review" in potrdim
  Then recenzija izgine in povprečje se posodobi

Scenario: tuja recenzija
  Given sem član in recenzijo je napisal nekdo drug
  When jo gledam
  Then gumba za brisanje ni
```

### US-11: Registracija

**Kot** obiskovalec **želim** ustvariti račun, **da** imam svoj seznam in ocene.

**Prioriteta:** Could

```gherkin
Scenario: nov račun
  Given uporabniško ime še ne obstaja
  When vnesem ime in geslo z vsaj 8 znaki
  Then se ustvari račun in sem prijavljen

Scenario: zasedeno ime
  Given ime "user" že obstaja
  When se poskusim registrirati z njim
  Then računa ne ustvari in vidim sporočilo o napaki
```

### Won't (zavestno izpuščeno)

- Izposoja in plačila: zahtevajo plačilni sistem in pravice za filme.
- Spletna različica in sinhronizacija: zahtevata strežnik.
- AI pregled filma in agent za playliste: nista del te mobilne aplikacije.

---

## 3. Nefunkcionalne zahteve

| Oznaka | Kategorija | Zahteva | Kako preverimo |
|---|---|---|---|
| NFR-01 | Zmogljivost | Seznam 100 filmov se prikaže v manj kot 1 s na emulatorju Pixel 8. | Dodamo 100 testnih filmov in izmerimo s posnetkom zaslona. |
| NFR-02 | Varnost (MASVS-NETWORK) | Posterji se nalagajo samo prek HTTPS. | Povezava `http://` pokaže "Couldn't load the poster." |
| NFR-03 | Varnost (MASVS-STORAGE) | Podatki so v zasebni shrambi aplikacije. Gesla se ne shranjujejo vanjo. | Pregled XML datoteke v Device Explorerju. |
| NFR-04 | Dostopnost | Dotikalne površine so velike vsaj 48 × 48 dp. | Preverjanje z aplikacijo Accessibility Scanner. |
| NFR-05 | Združljivost | Aplikacija deluje od Androida ‹različica iz minSdk› naprej. | Zagon na emulatorju s to različico. |
| NFR-06 | Zanesljivost | Brez povezave delujejo vse funkcije razen nalaganja posterjev, ki niso v predpomnilniku. | Test v letalskem načinu. |

### 3.1 Osebni podatki in dovoljenja

| Podatek ali dovoljenje | Zakaj ga potrebujemo | Kdaj ga zahtevamo | Kje je shranjen |
|---|---|---|---|
| Uporabniško ime | Povezava sledenj in recenzij z uporabnikom | Ob prijavi | Na napravi (SharedPreferences) |
| Besedilo recenzij | Prikaz mnenj | Ob shranjevanju recenzije | Na napravi (SharedPreferences) |
| `INTERNET` | Nalaganje posterjev | Ob namestitvi (uporabnik ga ne potrjuje) | Se ne shranjuje |

**Znana omejitev:** demo računa sta zapisana v kodi, zato prijava ni prava zaščita.

---

## 4. Uporabniški vmesnik

### 4.1 Tok zaslonov

```mermaid
flowchart LR
    L[Prijava] -->|Login| H[Domača stran]
    H -->|meni: Movies| M[Seznam filmov]
    M -->|meni: Home| H
    H -->|izbira filma| D[Podrobnosti]
    M -->|izbira filma| D
    D -->|Back| H
    D -->|Back| M
    M -->|Add a movie, admin| F[Obrazec za film]
    D -->|Edit movie, admin| F
    F -->|Save ali Cancel| M
    F -->|Save ali Cancel| D
    H -->|meni: Logout| L
    M -->|meni: Logout| L
```

Meni ☰ (Home, Movies, Logout) je dostopen na vseh zaslonih po prijavi.

### 4.2 Zasloni

#### Prijava


Uporabnik vnese ime in geslo. **Pokriva:** US-01

#### Domača stran


Seznam sledenih filmov. **Pokriva:** US-03, US-07

#### Seznam filmov


Vsi filmi, sledenje in gumb za dodajanje (samo administrator). **Pokriva:** US-02, US-03, US-05

#### Podrobnosti filma


Poster, podatki, ocena in recenzije. **Pokriva:** US-02, US-03, US-04, US-06

#### Obrazec za film


Administrator doda ali uredi film. **Pokriva:** US-05, US-06

---

## 5. Arhitektura

### 5.1 Kontekst (C4, raven 1)

```mermaid
flowchart TB
    C([Član]) -->|sledi, ocenjuje, bere| APP[ShadowTheater<br/>Android aplikacija]
    A([Administrator]) -->|ureja katalog| APP
    APP -->|HTTPS| IMG[Strežnik s slikami posterjev]
```

### 5.2 Vsebniki (C4, raven 2)

Lastnega strežnika ni. Edina zunanja storitev je spletni strežnik, na katerem je slika posterja.

```mermaid
flowchart LR
    APP[ShadowTheater<br/>Kotlin, Compose] --> LDB[(SharedPreferences<br/>JSON)]
    APP -->|HTTPS GET| IMG[Strežnik s slikami]
```

### 5.3 Plasti aplikacije

```mermaid
flowchart LR
    UI[Zasloni<br/>screens/] --> NAV[Stanje in navigacija<br/>AppNavigation.kt]
    NAV --> ST[MovieStorage<br/>data/]
    ST --> L[(SharedPreferences)]
    UI --> COIL[Coil] --> N[Strežnik s slikami]
```

Zasloni so narejeni z Jetpack Compose in Material 3. Stanje hrani funkcija `ShadowTheaterNavigation` (ločenega ViewModela še ni). `MovieStorage` z `org.json` zapiše podatke v SharedPreferences. Posterje nalaga knjižnica Coil 3 z OkHttp.

---

## 6. Podatkovni model

```mermaid
erDiagram
    USER ||--o{ MOVIE_FOLLOW : "sledi"
    MOVIE ||--o{ MOVIE_FOLLOW : "je sleden"
    USER ||--o{ REVIEW : "napiše"
    MOVIE ||--o{ REVIEW : "ima"
    REVIEW ||--o{ COMMENT : "ima"
    USER ||--o{ COMMENT : "napiše"
    USER {
        string username PK
    }
    MOVIE {
        int id PK
        string title
        int year
        string description
        string posterUrl
    }
    MOVIE_FOLLOW {
        string userId PK
        int movieId PK
    }
    REVIEW {
        int id PK
        int movieId FK
        string userId FK
        int rating
        string text
    }
    COMMENT {
        int id PK
        int reviewId FK
        string userId FK
        string text
    }
```

`USER` in `MOVIE` sta v razmerju M:N prek `MOVIE_FOLLOW`. `USER` se še ne shranjuje (demo računa sta v kodi). `COMMENT` je pripravljen razred za US-09 in se še ne uporablja.

### Movie

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | da | največji obstoječi id + 1 |
| title | String | da | ni prazen |
| year | Int | da | 1888–2100 |
| description | String? | ne | opis zgodbe |
| posterUrl | String? | ne | HTTPS povezava do slike |

### MovieFollow

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| userId | String | da | uporabniško ime |
| movieId | Int | da | sledeni film |

### Review

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | da | oznaka recenzije |
| movieId | Int | da | ocenjeni film |
| userId | String | da | avtor |
| rating | Int | da | 1–5 |
| text | String? | ne | mnenje |

### Comment (načrtovano)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | Int | da | oznaka komentarja |
| reviewId | Int | da | komentirana recenzija |
| userId | String | da | avtor |
| text | String | da | 1–500 znakov |

**Hramba:** samo na napravi, v SharedPreferences z imenom `shadowtheater`, ključi `movies`, `follows`, `reviews`. Ob odstranitvi aplikacije se podatki izbrišejo.

```json
[{ "id": 1, "movieId": 1, "userId": "user", "rating": 4, "text": "Dober film." }]
```

---

## 7. Zunanji vmesniki

### 7.1 Slika posterja

| | |
|---|---|
| **Namen** | Prikaz posterja na strani filma |
| **Dokumentacija** | [Coil](https://coil-kt.github.io/coil/) |
| **Avtentikacija** | brez |
| **Omejitve** | določa strežnik, na katerem je slika |

**Zahteva** (primer):

```http
GET https://example.com/poster.jpg
```

**Odgovor:** `200 OK`, `Content-Type: image/jpeg`, telo je slika.

**Napake:** ob 4xx, 5xx, prekoračenem času ali brez povezave aplikacija izpiše "Couldn't load the poster."

### API-ji naprave

Aplikacija ne uporablja kamere, lokacije ali drugih API-jev naprave. Potrebuje samo dovoljenje `INTERNET`.

---

## 8. Dinamika

### 8.1 Oddaja recenzije

```mermaid
sequenceDiagram
    actor U as Član
    participant D as MovieDetails
    participant N as AppNavigation
    participant S as MovieStorage
    U->>D: izbere zvezdice in pritisne Save review
    D->>N: onSaveReview(rating, text)
    N->>N: zamenja prejšnjo recenzijo tega uporabnika
    N->>S: save(movies, follows, reviews)
    N-->>D: nov seznam recenzij
    D-->>U: recenzija in novo povprečje
```

### 8.2 Prikaz posterja

```mermaid
sequenceDiagram
    actor U as Uporabnik
    participant A as Aplikacija
    participant S as Strežnik s slikami
    U->>A: odpre film
    A->>S: GET posterUrl
    alt uspeh
        S-->>A: slika
        A-->>U: prikaže poster
    else napaka ali ni povezave
        A-->>U: "Couldn't load the poster."
    end
```

### 8.3 Stanja

Diagrama stanj ni, ker noben objekt v aplikaciji nima statusov.

### 8.4 Algoritem: povprečna ocena

- **Vhod:** seznam ocen filma (`Int`, 1–5)
- **Izhod:** povprečje na eno decimalko in število ocen
- **Pravilo:** vsota ocen / število ocen
- **Robni primeri:** brez ocen se izpiše "No ratings yet" (ni deljenja z 0). Decimalni znak je odvisen od jezika naprave.
- **Primer:** (5 + 4 + 4) / 3 = 4,33, izpiše se "★ 4,3 / 5 (3)"

---

## 9. Sledljivost

"V delu" pri US-01 do US-07 pomeni, da je koda napisana, scenariji pa še niso preverjeni.

| Zgodba | Prioriteta | Zasloni | Preverjanje | Stanje |
|---|---|---|---|---|
| US-01 | Must | Prijava | ročni test po scenarijih | v delu |
| US-02 | Must | Filmi, Podrobnosti | ročni test po scenarijih | v delu |
| US-03 | Must | Domov, Filmi, Podrobnosti | ročni test po scenarijih | v delu |
| US-04 | Must | Podrobnosti | ročni test po scenarijih | v delu |
| US-05 | Must | Obrazec, Podrobnosti | ročni test po scenarijih | v delu |
| US-06 | Must | Podrobnosti, Obrazec | ročni test po scenarijih | v delu |
| US-07 | Must | Domov, Podrobnosti | ročni test po scenarijih | v delu |
| US-08 | Should | Filmi | ročni test po scenarijih | načrtovano |
| US-09 | Should | Podrobnosti | ročni test po scenarijih | načrtovano |
| US-10 | Should | Podrobnosti | ročni test po scenarijih | načrtovano |
| US-11 | Could | Prijava | ročni test po scenarijih | načrtovano |

---

## 10. Zgodovina sprememb

| Različica | Datum | Spremembe |
|---|---|---|
| 0.1 | 14. 12. 2026 | Prva različica |
