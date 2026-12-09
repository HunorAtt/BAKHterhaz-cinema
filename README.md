# Mozijegy-foglaló

JavaFX asztali alkalmazás mozijegy-értékesítéshez és foglalási adminisztrációhoz. Beágyazott Spring Boot backendet és memóriabeli H2 adatbázist használ. A látogatók és a pénztárosok interaktív teremnézetben választanak helyet, az adminisztrátorok pedig külön ablakban kezelik a foglalásokat.

> **Megjegyzés:** Az alkalmazás nem tesz közzé HTTP REST végpontokat (nincs `@RestController`). A JavaFX kontrollerek a Spring beaneket az `org.example.Backend` statikus metódusain keresztül érik el. A beágyazott webszerver kizárólag a H2 konzolt szolgálja ki.

---

## Gyorsindítás

Az első futtatásig szükséges idő: kevesebb mint 3 perc.

### Előfeltételek

| Követelmény | Verzió | Megjegyzés |
| --- | --- | --- |
| JDK | 24 | A `pom.xml`-ben: `<java.version>24</java.version>` |
| Apache Maven | Globális telepítés | A repó nem tartalmaz `mvnw` wrappert |
| Spring Boot | 4.1.2 | A `pom.xml` kezeli |
| JavaFX | 21.0.1 | `javafx-controls`, `javafx-fxml` |
| Adatbázis | H2 (memóriabeli) | `runtime` scope, nem kell beállítani |

### 1. Lépjen a projekt gyökérkönyvtárába

```bash
cd Mozijegy-foglalo
```

### 2. Fordítsa le a projektet és futtassa a teszteket

Lefuttatja az egységteszteket és az end-to-end integrációs teszteket.

```bash
mvn clean test
```

### 3. Indítsa el az asztali alkalmazást

A `javafx-maven-plugin:0.0.8` pluginnal fut. Főosztály: `org.example.Application`.

```bash
mvn javafx:run
```

Indításkor az `Application.init()` elindítja a beágyazott Spring Boot backendet (`Backend.start()`). Ezután az `Application.start()` egyszerre két ablakot nyit meg:

| Ablak | Méret |
| --- | --- |
| Mozijegy Foglaló (kliens) | 1000×650 px |
| Admin felület (admin) | 1000×600 px |

### 4. (Opcionális) Csak a backend indítása

A `spring-boot-maven-plugin` pluginnal fut. Főosztály: `org.example.BackendApplication`.

```bash
mvn spring-boot:run
```

### 5. (Opcionális) A H2 konzol megnyitása

A backend futása közben nyissa meg böngészőben a `http://localhost:8089/h2-console` címet.

Használja ezeket a kapcsolódási adatokat:

```text
JDBC URL:  jdbc:h2:mem:mozijegydb
User Name: sa
Password:  (hagyja üresen)
```

> **Megjegyzés:** Az adatbázis memóriabeli, `ddl-auto=create-drop` beállítással. Leállításkor minden adat elvész, és minden indításkor újra feltöltődik a `data.sql` alapján.

---

## Konfigurációs referencia

Minden futásidejű beállítás a `Mozijegy-foglalo/src/main/resources/application.properties` fájlban található. A repó nem tartalmaz `.env` fájlokat, és nincsenek benne `${...}` környezeti változó hivatkozások.

| Kulcs | Kötelező | Alapértelmezett érték | Leírás |
| --- | --- | --- | --- |
| `spring.application.name` | Nem | `Mozijegy-foglalo` | A Spring Boot alkalmazás neve. |
| `server.port` | Nem | `8089` | A beágyazott webszerver és a H2 webes konzol portja. |
| `spring.datasource.url` | Igen | `jdbc:h2:mem:mozijegydb` | A memóriabeli H2 adatbázis JDBC URL-je. |
| `spring.datasource.username` | Igen | `sa` | Adatbázis-felhasználónév. |
| `spring.datasource.password` | Nem | *(üres)* | Adatbázis-jelszó. |
| `spring.jpa.hibernate.ddl-auto` | Nem | `create-drop` | Indításkor létrehozza, leállításkor eldobja az adatbázissémát. |
| `spring.jpa.show-sql` | Nem | `true` | A generált SQL utasításokat kiírja a konzolra. |
| `spring.jpa.defer-datasource-initialization` | Igen | `true` | Biztosítja, hogy a `data.sql` csak a Hibernate táblák létrehozása után fusson le. |
| `spring.sql.init.mode` | Igen | `always` | Minden indításkor lefuttatja a `data.sql` kezdőadat-szkriptet. |
| `spring.sql.init.encoding` | Nem | `UTF-8` | A `data.sql` karakterkódolása. |
| `spring.h2.console.enabled` | Nem | `true` | Engedélyezi a H2 webes konzolt a `/h2-console` címen. |

> **Figyelem:** Ne távolítsa el a `spring.jpa.defer-datasource-initialization` és a `spring.sql.init.mode` beállításokat. Nélkülük a kezdőadatok nem töltődnek be, vagy a táblák létrehozása előtt próbálnak betöltődni.

> **Megjegyzés:** A `META-INF/persistence.xml` egy különálló perzisztencia-egységet, a `br.com.fredericci.pu`-t definiálja (`jdbc:h2:mem:my_database`). Ez kizárólag a régi `org.example.Customer` entitáshoz tartozik, a futó JavaFX kontrollerek nem használják. Az alkalmazás csak a fent konfigurált Spring Data JPA kontextust használja.

---

## Alapvető használat és példák

### Backend életciklus

A kontrollerek a statikus `Backend` segédosztállyal indítják, érik el és állítják le a Spring kontextust.

```java
Backend.start();                                              // Elindítja a Spring kontextust és betölti a data.sql-t
MovieRepository movies = Backend.get(MovieRepository.class);  // Spring bean kikérése
Backend.stop();                                               // Lezárja a kontextust és a H2 adatbázist
```

### Kezdőadatok

Minden indításkor a `data.sql` 7 napra előre generálja a vetítéseket a `CURRENT_DATE` naptól kezdve (`SYSTEM_RANGE(0, 6)`).

**Termek**

| Terem | Elrendezés | Férőhely |
| --- | --- | --- |
| Nagy terem | 7 sor × 18 szék | 126 |
| Kis terem | 4 sor × 15 szék | 60 |

**Filmek és napi idősávok**

| Film | Hossz | Korhatár | Plakát | Idősávok |
| --- | --- | --- | --- | --- |
| Bosszúállók: Doctor Doom ébredése | 151 perc | 12+ | `Doom.png` | 14:30 (Nagy), 17:30 (Kis), 19:30 (Nagy), 21:00 (Kis) |
| Az éhezők viadala: Az aratás hajnala | 158 perc | 16+ | `Ehezok.png` | 14:30 (Nagy), 17:30 (Kis), 19:30 (Nagy), 21:00 (Kis) |
| Az elrabolt lány | 151 perc | 12+ | `elrabolt.png` | 14:30 (Nagy), 17:30 (Kis), 19:30 (Nagy) |
| 28 évvel később – A csonttemplom | 109 perc | 18+ | `28evvelkesobb.png` | 19:30 (Nagy), 21:00 (Nagy), 23:00 (Kis) |

### Foglalási folyamat

1. **Film és idősáv kiválasztása.** A 15 percnél hamarabb kezdődő idősávok le vannak tiltva (`ScreeningService.isSlotBookable`).
2. **1–10 szék kiválasztása** a teremnézetben (`BookingValidator`).
3. **Kedvezmény kiválasztása, majd az ügyféladatok és a fizetési mód megadása.** A végösszeget a `PricingService` számolja, a bevitelt a `CustomerValidator` ellenőrzi.
4. **Mentés.** Az alkalmazás egyedi, 8 karakteres foglalási kódot generál, és elmenti a jegyeket.

### Árképzés

A `PricingService` alapjegyára `2500` Ft (`BASE_TICKET_PRICE`).

| `Discount` | Egységár | Változás |
| --- | --- | --- |
| `none` / `null` | 2500 Ft | 0% |
| `student` | 2000 Ft | -20% |
| `elderly` | 1875 Ft | -25% |
| `child` | 1250 Ft | -50% |

```java
PricingService pricing = new PricingService();

int unit  = pricing.calculateUnitPrice(Discount.student);        // 2000
int total = pricing.calculateTotalPrice(4, Discount.student);    // 4 * 2000
System.out.println(unit + " / " + total);
```

Várt kimenet:

```text
2000 / 8000
```

> **Megjegyzés:** A `calculateTicketPrice(boolean isStudent, boolean isElderly)` metódus csak a service rétegben és annak unit tesztjében érhető el. A felület a `Discount` enumot használja.

### Foglalási kódok

A `BookingCodeGenerator.generateUnique(Predicate<String>)` 8 karakteres kódot ad vissza (`CODE_LENGTH = 8`). A kód a `ABCDEFGHJKLMNPQRSTUVWXYZ23456789` készletből áll, amely nem tartalmazza az összetéveszthető `0`, `O`, `1` és `I` karaktereket. Legfeljebb 100 próbálkozással keres olyan kódot, amelyet a predikátum elfogad.

```java
String code = BookingCodeGenerator.generateUnique(c -> !bookingRepository.existsByCode(c));
System.out.println(code + " valid=" + BookingCodeGenerator.isValidFormat(code));
```

Várt kimenet (a kód értéke változó):

```text
K7XM2QPD valid=true
```

> **Megjegyzés:** A fenti `existsByCode` csak szemléltető példa. Bármilyen predikátumot átadhat, amely `true` értéket ad, ha a kód szabad. A valódi kontrollerek ezt a foglalási repositoryhoz kötik.

### Validációs szabályok

| Komponens | Szabály |
| --- | --- |
| `BookingValidator` | Foglalásonként 1–10 szék (`MIN_SEATS_PER_BOOKING` / `MAX_SEATS_PER_BOOKING`). Érvényesíti a 15 perces zárási határidőt (`validateScreeningTime`), és elutasítja a dupla foglalásokat (`validateSeatsAvailable`). |
| `AgeRatingValidator` | A `Discount.child` csak `ageRating <= 12` esetén engedélyezett (`MAX_CHILD_ALLOWED_AGE_RATING`). |
| `CustomerValidator.validateBookingForm` | A teljes nevet szóköz mentén bontja. Név: `^[a-zA-ZáéíóöőúüűÁÉÍÓÖŐÚÜŰ\-\s]{2,50}$`. E-mail: `^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$`. Telefon: `^(\+36\|06)[0-9]{8,9}$`. A fizetési mód megadása kötelező. |

> **Figyelem:** A székindexelés rétegenként eltér. A felület állapotrekordja, a `FoglalasAllapot.Szek(int sor, int oszlop)` **0-indexelt**. Az adatbázisba mentett `Ticket(screening, rowNo, seatNo, price)` entitás **1-indexelt**. A két réteg határán konvertálni kell.

### Teremtelítettség

A `RoomOccupancyService` ezeket a metódusokat biztosítja: `calculateTotalCapacity(Room)`, `calculateAvailableSeats(Screening, Collection<Ticket>)`, `calculateOccupancyPercentage(Screening, Collection<Ticket>)` és `isSoldOut(Screening, Collection<Ticket>)`. A `NagyteremController` és az `AdminController` használja.

### Admin keresés

Az admin keresőmező működése:

- **8 karakter, érvényes kódformátum:** pontos `findByCode()` keresést futtat.
- **Minden más bevitel:** részleges, kis- és nagybetű-érzéketlen keresés a foglaló nevére vagy a film címére.
- **Az ablak fókuszának visszanyerésekor:** a foglalási táblázat automatikusan újratöltődik.

### A service osztályok felületi integrációjának állapota

| Osztály | Felületi állapot |
| --- | --- |
| `PricingService` | Bekötve a `LefoglalasController`-be |
| `ScreeningService.isSlotBookable` | Bekötve a `filmValasztoController`-be |
| `ScreeningService.isScreeningBookable`, `filterBookableScreenings` | Csak a service rétegben és a tesztekben |
| `BookingValidator` | Bekötve a `NagyteremController`-be és a `LefoglalasController`-be |
| `AgeRatingValidator` | Bekötve a `LefoglalasController`-be |
| `CustomerValidator.validateBookingForm` | Bekötve a `LefoglalasController.MentesGomb()` metódusba |
| `CustomerValidator.validate(Customer)` | Csak a service rétegben (a foglalás nem példányosít `Customer`-t) |
| `BookingCodeGenerator` | Bekötve a `LefoglalasController`-be és az `AdminController`-be |
| `RoomOccupancyService` | Bekötve a `NagyteremController`-be és az `AdminController`-be |

> **Megjegyzés:** A `FXMLReklam.fxml` és az üres `ReklamController.java` jelen van a repóban, de sem kontroller, sem az `Application` osztály nem tölti be őket.

---

## Hibaelhárítás és GYIK

### 1. "A kivalasztott szek (X. sor, Y. szek) idokozben mar foglalt lett!"

**Ok:** Egy másik foglalás elvitte a széket, miután Ön kiválasztotta (race condition). A `NagyteremController.LefoglaltniAHelyet` (a Tovább gomb) és a `LefoglalasController.MentesGomb` (a végleges mentés) is újra lekérdezi a `TicketRepository.findByScreeningId()` metódust, mielőtt továbblépne.

**Működés:** Figyelmeztető ablak jelenik meg. A teremnézet újratöltődik, az időközben elkelt székek szürkék lesznek.

**Megoldás:** Válasszon másik széket, és folytassa.

### 2. "Erre a vetitesre mar nem lehet online jegyet foglalni (a kezdes elott 15 perccel zarul a foglalas)."

**Ok:** A vetítés kezdetéig kevesebb mint 15 perc van hátra (`BOOKING_CUTOFF_MINUTES = 15`). Ha az alkalmazás nyitva marad a `startTime - 15 perc` időpont után, az `idosavokFrissitese()` letiltja az idősáv-gombokat. A későbbi lépéseknél a `BookingValidator` is megakadályozza a mentést.

**Megoldás:** Válasszon későbbi vetítést.

### 3. "16 even aluliaknak nem ajanlott filmre gyerekjegy nem valthato." (vagy `18`)

**Ok:** 12-nél magasabb korhatárú filmre gyerekkedvezményt választott (`AgeRatingValidator`).

**Működés:** A `kedvezmenyBox` figyelője visszaállítja a kiválasztást az előző érvényes kedvezményre. Az alapértelmezett érték `"Normál (teljes ár)"`.

**Megoldás:** Válasszon másik kedvezménytípust, vagy olyan filmet, amelynek korhatára legfeljebb 12.

### 4. Kis terem székelrendezés eltérése (FXML és adatbázis)

**Ok:** A `data.sql` a Kis termet 4 sorral és soronként 15 székkel (60) definiálja. A `FXMLKisTerem.fxml` trapéz alakú: az 1–4. sorban rendre 12, 14, 16 és 18 szék gomb van (szintén 60 gomb). A `NagyteremController.szekGombja()` a `VBox` gyermekelemeinek indexe alapján képezi le a székeket, ezért a két elrendezés eltér:

- Az 1–2. sor 13–15. oszlopába eső székekhez nincs UI gomb (`null`).
- A 3–4. sor 16–18. székei kattinthatók és az adatbázisba menthetők, annak ellenére, hogy a terem soronként csak 15 széket definiál.

> **Figyelem:** Ez az eltérés olyan jegyeket eredményezhet, amelyek meghaladják a terem `rowCount * seatsPerRow` kapacitását (lásd a következő pontot).

**Megoldás:** Igazítsa egymáshoz a `data.sql` teremdefinícióját és az FXML elrendezést, hogy a sor- és székszámok egyezzenek.

### 5. `IllegalStateException: Az eladott jegyek szama (X) meghaladja a terem kapacitasat (Y).`

**Ok:** A `RoomOccupancyService.calculateAvailableSeats()` egy vetítéshez több `Ticket` rekordot talált, mint a `Room.rowCount * Room.seatsPerRow` érték. Tipikus kiváltó ok a kézi adatbázis-módosítás vagy a fenti Kis terem elrendezési eltérés.

**Megoldás:** Törölje a felesleges jegyeket (például a H2 konzolban a `http://localhost:8089/h2-console` címen), vagy javítsa az elrendezési eltérést. Az újraindítás is törli az adatokat, mivel a memóriabeli adatbázis minden indításkor újratöltődik.

### 6. GYIK

**Miért tűnt el minden adat újraindítás után?**
Az adatforrás `jdbc:h2:mem:mozijegydb`, `ddl-auto=create-drop` beállítással, és a `data.sql` minden indításkor újra feltölti az adatokat. Tartós tároláshoz cserélje a JDBC URL-t fájl alapú H2 URL-re, és módosítsa a `ddl-auto` és a `spring.sql.init.mode` értékét.

**A H2 konzol nem érhető el.**
Ellenőrizze, hogy fut-e a backend, hogy a `spring.h2.console.enabled=true` be van-e állítva, és hogy a `8089`-es portot (`server.port`) nem használja-e más program. A konzol a beágyazott webszerverrel azonos porton fut.

**A `./mvnw` hibával áll le ("No such file").**
A repó nem tartalmaz Maven wrappert. Telepítse globálisan a Mavent, és használja az `mvn` parancsot.

**Az admin keresés nem találja a foglalást kód alapján.**
A pontos kódkeresés csak akkor fut le, ha a bevitel érvényes, 8 karakteres kód. A kódok a `ABCDEFGHJKLMNPQRSTUVWXYZ23456789` készletből állnak, és sosem tartalmaznak `0`, `O`, `1` vagy `I` karaktert. Minden más bevitel esetén részleges keresés fut a foglaló nevére vagy a film címére.