# Mozijegy-foglaló

JavaFX asztali felületű, beágyazott Spring Boot + H2 (memóriabeli) adatbázissal működő mozijegy-értékesítő és adminisztrációs rendszer. Teremnézetes helyfoglalást biztosít a látogatóknak és pénztárosoknak, valós idejű foglaláskezelést az adminisztrátoroknak.

---

## 1. Quickstart

**Előfeltételek**

| Eszköz | Verzió | Megjegyzés |
| --- | --- | --- |
| JDK | 24 | A `pom.xml` szerint `<java.version>24</java.version>` |
| Apache Maven | globálisan telepítve | A repó nem tartalmaz `mvnw` wrappert |

> **Note:** A JavaFX `21.0.1` függőségként töltődik le. Az FXML fájlok `javafx/26` névtérrel készültek, a fordítás és futtatás mégis a `21.0.1` könyvtárakkal történik.

**1. Navigálás a projekt gyökerébe**

```bash
cd Mozijegy-foglalo
```

**2. Fordítás, egység- és integrációs tesztek futtatása**

```bash
mvn clean test
```

**3. A teljes asztali alkalmazás indítása**

```bash
mvn javafx:run
```

Az `Application.init()` elindítja a beágyazott Spring Boot backendet (`Backend.start()`), majd a `start()` két ablakot nyit meg egyszerre:

* **Mozijegy Foglaló** (kliensablak, 1000×650 px)
* **Admin felület** (1000×600 px)

**Opcionális: csak a backend indítása**

```bash
mvn spring-boot:run
```

Főosztály: `org.example.BackendApplication`.

> **Note:** A rendszer nem tesz közzé HTTP REST végpontokat (nincs `@RestController`). A `server.port` csak a beágyazott webszervert és a H2 konzolt szolgálja ki.

**4. Ellenőrzés: H2 webes konzol**

Nyisd meg a böngészőben:

```
http://localhost:8089/h2-console
```

JDBC URL: `jdbc:h2:mem:mozijegydb` · Felhasználó: `sa` · Jelszó: *(üres)*

---

## 2. Configuration Reference

A konfiguráció helye: `Mozijegy-foglalo/src/main/resources/application.properties`. A projekt nem használ `.env` fájlt és környezeti változó-hivatkozást (`${...}`).

| Kulcs | Kötelező | Alapértelmezett | Leírás |
| --- | --- | --- | --- |
| `spring.application.name` | Nem | `Mozijegy-foglalo` | A Spring Boot alkalmazás neve. |
| `server.port` | Nem | `8089` | A beágyazott webszerver és a H2 konzol portja. |
| `spring.datasource.url` | Igen | `jdbc:h2:mem:mozijegydb` | A memóriabeli H2 adatbázis kapcsolati URL-je. |
| `spring.datasource.username` | Igen | `sa` | Adatbázis-felhasználónév. |
| `spring.datasource.password` | Nem | *(üres)* | Adatbázis-jelszó. |
| `spring.jpa.hibernate.ddl-auto` | Nem | `create-drop` | Indításkor létrehozza, leállításkor eldobja a sémát. |
| `spring.jpa.show-sql` | Nem | `true` | A generált SQL utasítások kiírása a konzolra. |
| `spring.jpa.defer-datasource-initialization` | Igen | `true` | Biztosítja, hogy a `data.sql` a Hibernate táblák létrehozása után fusson. |
| `spring.sql.init.mode` | Igen | `always` | Minden indításkor lefuttatja a `data.sql` szkriptet. |
| `spring.sql.init.encoding` | Nem | `UTF-8` | A `data.sql` karakterkódolása. |
| `spring.h2.console.enabled` | Nem | `true` | Engedélyezi a H2 webes konzolt a `/h2-console` útvonalon. |

> **Warning:** Az adatbázis memóriabeli (`create-drop`). Az alkalmazás leállításakor minden foglalás elvész.

> **Note:** A `META-INF/persistence.xml` külön `br.com.fredericci.pu` egységet (`jdbc:h2:mem:my_database`) definiál, kizárólag a régi `org.example.Customer` entitáshoz. A futó JavaFX kontrollerek nem használják, az alkalmazás csak a Spring Data JPA kontextust használja.

---

## 3. Core Usage & Examples

### Backend életciklus

A kontrollerek a `Backend` osztály statikus metódusain keresztül érik el a Spring kontextusban élő repositorykat.

```java
Backend.start();                                              // Elindítja a Spring kontextust, betölti a data.sql-t
MovieRepository filmek = Backend.get(MovieRepository.class);  // Spring bean kikérése
Backend.stop();                                               // Lezárja a kontextust és a H2 adatbázist
```

### Kezdőadatok

Indításkor a `data.sql` az aktuális naptól (`CURRENT_DATE`) számított 7 napra (`SYSTEM_RANGE(0, 6)`) generál vetítéseket.

**Termek**

| Terem | Elrendezés | Férőhely |
| --- | --- | --- |
| Nagy terem | 7 sor × 18 szék | 126 |
| Kis terem | 4 sor × 15 szék | 60 |

**Filmek és napi idősávok**

| Film | Hossz | Korhatár | Idősávok |
| --- | --- | --- | --- |
| Bosszúállók: Doctor Doom ébredése | 151 perc | 12+ | 14:30 (Nagy), 17:30 (Kis), 19:30 (Nagy), 21:00 (Kis) |
| Az éhezők viadala: Az aratás hajnala | 158 perc | 16+ | 14:30 (Nagy), 17:30 (Kis), 19:30 (Nagy), 21:00 (Kis) |
| Az elrabolt lány | 151 perc | 12+ | 14:30 (Nagy), 17:30 (Kis), 19:30 (Nagy) |
| 28 évvel később – A csonttemplom | 109 perc | 18+ | 19:30 (Nagy), 21:00 (Nagy), 23:00 (Kis) |

### Árképzés (`PricingService`)

Alapjegyár: `2500` Ft (`BASE_TICKET_PRICE`).

| `Discount` | Kedvezmény | Egységár |
| --- | --- | --- |
| `none` / `null` | 0% | 2500 Ft |
| `student` | -20% | 2000 Ft |
| `elderly` | -25% | 1875 Ft |
| `child` | -50% | 1250 Ft |

```java
PricingService pricing = new PricingService();

int egyseg = pricing.calculateUnitPrice(Discount.student);       // 2000
int osszes = pricing.calculateTotalPrice(3, Discount.student);   // 3 * 2000 = 6000
```

Várt kimenet:

```text
egyseg = 2000
osszes = 6000
```

> **Note:** A `calculateTicketPrice(boolean isStudent, boolean isElderly)` csak a service rétegben és a unit tesztben érhető el. A UI a `Discount` enumot használja.

### Foglalási szabályok

| Szabály | Érték | Felelős osztály |
| --- | --- | --- |
| Szék / foglalás | min. `1`, max. `10` | `BookingValidator` |
| Foglalási határidő | a kezdés előtt `15` perccel zár | `BookingValidator`, `ScreeningService` |
| Dupla foglalás | `validateSeatsAvailable` ellenőrzi | `BookingValidator` |
| Gyerekjegy | csak `ageRating <= 12` filmre | `AgeRatingValidator` |
| Foglalási kód | 8 karakter, készlet: `ABCDEFGHJKLMNPQRSTUVWXYZ23456789` | `BookingCodeGenerator` |

```java
BookingCodeGenerator generator = new BookingCodeGenerator();
String kod = generator.generateUnique(code -> bookingRepo.existsByCode(code));
// pl. "K7M3QX9A"

boolean ok = generator.isValidFormat("K7M3QX9A");    // true
boolean rossz = generator.isValidFormat("K7M30X9A"); // false (a 0 nincs a készletben)
```

> **Warning:** A UI állapotrekordja (`FoglalasAllapot.Szek(int sor, int oszlop)`) **0-indexelt**, míg az adatbázisba mentett `Ticket(screening, rowNo, seatNo, price)` **1-indexelt**. Konverzió nélkül eggyel eltolt széket mentesz.

### Ügyféladatok validálása (`CustomerValidator.validateBookingForm`)

Meghívja: `LefoglalasController.MentesGomb()`. A teljes nevet szóköz mentén vezeték- és keresztnévre bontja.

| Mező | Minta |
| --- | --- |
| Név | `^[a-zA-ZáéíóöőúüűÁÉÍÓÖŐÚÜŰ\-\s]{2,50}$` |
| E-mail | `^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$` |
| Telefon | `^(\+36\|06)[0-9]{8,9}$` |
| Fizetési mód | kötelező |

Érvényes telefonszám-példák: `+36301234567`, `06301234567`.

### Teremtelítettség (`RoomOccupancyService`)

```java
RoomOccupancyService occ = new RoomOccupancyService();
Collection<Ticket> jegyek = ticketRepo.findByScreeningId(screening.getId());

int szabad      = occ.calculateAvailableSeats(screening, jegyek);
double szazalek = occ.calculateOccupancyPercentage(screening, jegyek);
boolean teli    = occ.isSoldOut(screening, jegyek);
```

Várt kimenet (Nagy terem, 26 eladott jegy):

```text
szabad   = 100
szazalek = 20.6
teli     = false
```

### Admin keresés

Az `AdminController` az ablak fókuszának visszanyerésekor automatikusan újratölti a foglalási táblázatot.

| Keresőmező tartalma | Végrehajtott keresés |
| --- | --- |
| Érvényes, 8 karakteres kód | Pontos `findByCode()` keresés |
| Bármi más | Részleges, kis- és nagybetű-érzéketlen keresés a foglaló nevére vagy a film címére |

### Részben vagy nem bekötött komponensek

| Komponens | Állapot |
| --- | --- |
| `ScreeningService.isSlotBookable` | Bekötve a `filmValasztoController`-be |
| `ScreeningService.isScreeningBookable`, `filterBookableScreenings` | Csak service rétegben és tesztekben használt |
| `CustomerValidator.validate(Customer)` | Csak service rétegben létezik, a foglalási folyamat `Booking` entitást használ |
| `FXMLReklam.fxml` + `ReklamController` | Jelen van, de semmi nem tölti be |

---

## 4. Troubleshooting & FAQ

### 1. „A kivalasztott szek (X. sor, Y. szek) idokozben mar foglalt lett!"

**Ok:** Két felhasználó ugyanazt a széket foglalta. A `NagyteremController.LefoglaltniAHelyet` (továbbgomb) és a `LefoglalasController.MentesGomb` (véglegesítés) is friss lekérdezést futtat a `TicketRepository.findByScreeningId()` metóduson.

**Megoldás:** A rendszer figyelmeztető ablakot jelenít meg, újratölti a teremnézetet, és szürkére állítja a foglalt székeket. Válassz másik széket.

### 2. „Erre a vetitesre mar nem lehet online jegyet foglalni (a kezdes elott 15 perccel zarul a foglalas)."

**Ok:** A rendszeridő elérte a `startTime - 15 perc` időpontot.

**Működés:** Az `idosavokFrissitese()` letiltja az idősáv-gombokat. Ha a felület közben nyitva maradt, a `BookingValidator` a mentésnél akadályozza meg a foglalást.

**Megoldás:** Válassz későbbi vetítést.

### 3. „16 even aluliaknak nem ajanlott filmre gyerekjegy nem valthato."

**Ok:** `Discount.child` csak `ageRating <= 12` filmnél engedélyezett. A hibaüzenetben `16` vagy `18` szerepel a film korhatárától függően.

**Működés:** A `kedvezmenyBox` figyelő visszaállítja az előző érvényes értéket (alapértelmezetten `Normál (teljes ár)`).

### 4. A Kis terem székei nem egyeznek az adatbázissal

**Ok:** Az eltérés két forrás között van:

| Forrás | Elrendezés |
| --- | --- |
| `data.sql` | 4 sor × 15 szék (60 férőhely) |
| `FXMLKisTerem.fxml` | Trapéz: 12 / 14 / 16 / 18 szék soronként (szintén 60 gomb) |

A `NagyteremController.szekGombja()` a `VBox` gyermekelemeinek indexe alapján képezi le a székeket. Ennek következménye:

* Az 1–2. sor 13–15. oszlopához nem tartozik UI gomb (`null`).
* A 3–4. sor 16–18. székei kattinthatók és elmenthetők az adatbázisba.

> **Warning:** Ez az eltérés vezethet a 5. pontban leírt túlfoglalási kivételhez. Az `FXMLKisTerem.fxml` és a `data.sql` elrendezését egyeztesd, mielőtt éles használatra veszed.

### 5. `IllegalStateException: Az eladott jegyek szama (X) meghaladja a terem kapacitasat (Y).`

**Ok:** A `RoomOccupancyService.calculateAvailableSeats()` dobja, ha egy vetítéshez több `Ticket` van mentve, mint `Room.rowCount * Room.seatsPerRow`. Tipikus okok: kézi adatbázis-módosítás, vagy a Kis terem fenti elrendezési eltérése.

**Megoldás:** Ellenőrizd a `TICKET` tábla tartalmát a H2 konzolon (`http://localhost:8089/h2-console`), és töröld a kapacitáson túli rekordokat.

### GYIK

**Miért tűnnek el a foglalások újraindítás után?**
A `spring.datasource.url` memóriabeli (`jdbc:h2:mem:mozijegydb`), a `ddl-auto` pedig `create-drop`.

**Miért nincs `./mvnw`?**
A repó nem tartalmaz Maven wrappert. Használj globálisan telepített `mvn`-t.

**Mit tegyek, ha a 8089-es port foglalt?**
Írd át a `server.port` értékét az `application.properties` fájlban, és frissítsd a H2 konzol URL-jét is.