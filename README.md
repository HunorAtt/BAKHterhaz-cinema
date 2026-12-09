# Mozijegy-foglaló

A JavaFX desktop app for cinema ticket sales and booking administration. It embeds a Spring Boot backend with an in-memory H2 database. Visitors and cashiers pick seats in an interactive room view. Admins manage bookings from a separate window.

> **Note:** The app exposes no HTTP REST endpoints (there is no `@RestController`). JavaFX controllers access Spring beans through static methods on `org.example.Backend`. The embedded web server only serves the H2 console.

---

## Quickstart

Time to first run: under 3 minutes.

### Prerequisites

| Requirement | Version | Notes |
| --- | --- | --- |
| JDK | 24 | Set via `<java.version>24</java.version>` in `pom.xml` |
| Apache Maven | Global install | The repo has no `mvnw` wrapper |
| Spring Boot | 4.1.2 | Managed by `pom.xml` |
| JavaFX | 21.0.1 | `javafx-controls`, `javafx-fxml` |
| Database | H2 (in-memory) | `runtime` scope, no setup needed |

### 1. Go to the project root

```bash
cd Mozijegy-foglalo
```

### 2. Build and run the tests

Runs unit tests and end-to-end integration tests.

```bash
mvn clean test
```

### 3. Launch the desktop app

Uses `javafx-maven-plugin:0.0.8`. Main class: `org.example.Application`.

```bash
mvn javafx:run
```

On launch, `Application.init()` starts the embedded Spring Boot backend (`Backend.start()`). `Application.start()` then opens two windows at once:

| Window | Size |
| --- | --- |
| Mozijegy Foglaló (client) | 1000×650 px |
| Admin felület (admin) | 1000×600 px |

### 4. (Optional) Run the backend only

Uses `spring-boot-maven-plugin`. Main class: `org.example.BackendApplication`.

```bash
mvn spring-boot:run
```

### 5. (Optional) Open the H2 console

Open `http://localhost:8089/h2-console` in a browser while the backend is running.

Use these connection values:

```text
JDBC URL:  jdbc:h2:mem:mozijegydb
User Name: sa
Password:  (leave empty)
```

> **Note:** The database is in-memory with `ddl-auto=create-drop`. All data is dropped on shutdown and re-seeded from `data.sql` on every start.

---

## Configuration Reference

All runtime settings live in `Mozijegy-foglalo/src/main/resources/application.properties`. The repo contains no `.env` files and no `${...}` environment variable references.

| Key | Required | Default | Description |
| --- | --- | --- | --- |
| `spring.application.name` | No | `Mozijegy-foglalo` | Spring Boot application name. |
| `server.port` | No | `8089` | Port for the embedded web server and the H2 web console. |
| `spring.datasource.url` | Yes | `jdbc:h2:mem:mozijegydb` | JDBC URL of the in-memory H2 database. |
| `spring.datasource.username` | Yes | `sa` | Database username. |
| `spring.datasource.password` | No | *(empty)* | Database password. |
| `spring.jpa.hibernate.ddl-auto` | No | `create-drop` | Creates the schema on startup and drops it on shutdown. |
| `spring.jpa.show-sql` | No | `true` | Prints generated SQL statements to the console. |
| `spring.jpa.defer-datasource-initialization` | Yes | `true` | Ensures `data.sql` runs only after Hibernate has created the tables. |
| `spring.sql.init.mode` | Yes | `always` | Runs the `data.sql` seed script on every startup. |
| `spring.sql.init.encoding` | No | `UTF-8` | Character encoding of `data.sql`. |
| `spring.h2.console.enabled` | No | `true` | Enables the H2 web console at `/h2-console`. |

> **Warning:** Do not remove `spring.jpa.defer-datasource-initialization` or `spring.sql.init.mode`. Without them, seed data fails to load or loads before the tables exist.

> **Note:** `META-INF/persistence.xml` defines a separate persistence unit, `br.com.fredericci.pu` (`jdbc:h2:mem:my_database`). It exists only for the legacy `org.example.Customer` entity. The running JavaFX controllers do not use it. The app uses only the Spring Data JPA context configured above.

---

## Core Usage & Examples

### Backend lifecycle

Controllers use the static `Backend` helper to start, access, and stop the Spring context.

```java
Backend.start();                                              // Starts the Spring context and loads data.sql
MovieRepository movies = Backend.get(MovieRepository.class);  // Fetch a Spring bean
Backend.stop();                                               // Closes the context and the H2 database
```

### Seed data

On every startup, `data.sql` generates screenings for 7 days starting at `CURRENT_DATE` (`SYSTEM_RANGE(0, 6)`).

**Rooms**

| Room | Layout | Capacity |
| --- | --- | --- |
| Nagy terem | 7 rows × 18 seats | 126 |
| Kis terem | 4 rows × 15 seats | 60 |

**Movies and daily time slots**

| Movie | Length | Age rating | Poster | Slots |
| --- | --- | --- | --- | --- |
| Bosszúállók: Doctor Doom ébredése | 151 min | 12+ | `Doom.png` | 14:30 (Nagy), 17:30 (Kis), 19:30 (Nagy), 21:00 (Kis) |
| Az éhezők viadala: Az aratás hajnala | 158 min | 16+ | `Ehezok.png` | 14:30 (Nagy), 17:30 (Kis), 19:30 (Nagy), 21:00 (Kis) |
| Az elrabolt lány | 151 min | 12+ | `elrabolt.png` | 14:30 (Nagy), 17:30 (Kis), 19:30 (Nagy) |
| 28 évvel később – A csonttemplom | 109 min | 18+ | `28evvelkesobb.png` | 19:30 (Nagy), 21:00 (Nagy), 23:00 (Kis) |

### Booking flow

1. **Pick a movie and a time slot.** Slots starting in under 15 minutes are disabled (`ScreeningService.isSlotBookable`).
2. **Select 1–10 seats** in the room view (`BookingValidator`).
3. **Choose a discount, then enter customer details and a payment method.** Totals come from `PricingService`, and input is checked by `CustomerValidator`.
4. **Save.** A unique 8-character booking code is generated and the tickets are persisted.

### Pricing

`PricingService` uses a base ticket price of `2500` Ft (`BASE_TICKET_PRICE`).

| `Discount` | Unit price | Change |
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

Expected output:

```text
2000 / 8000
```

> **Note:** `calculateTicketPrice(boolean isStudent, boolean isElderly)` exists only in the service layer and its unit test. The UI uses the `Discount` enum.

### Booking codes

`BookingCodeGenerator.generateUnique(Predicate<String>)` returns an 8-character code (`CODE_LENGTH = 8`). It draws from `ABCDEFGHJKLMNPQRSTUVWXYZ23456789`, which excludes the ambiguous `0`, `O`, `1`, and `I`. It makes at most 100 attempts to find a code the predicate accepts.

```java
String code = BookingCodeGenerator.generateUnique(c -> !bookingRepository.existsByCode(c));
System.out.println(code + " valid=" + BookingCodeGenerator.isValidFormat(code));
```

Expected output (the code value varies):

```text
K7XM2QPD valid=true
```

> **Note:** `existsByCode` above is illustrative. Pass any predicate that returns `true` when the code is free. The real controllers wire this to the booking repository.

### Validation rules

| Component | Rule |
| --- | --- |
| `BookingValidator` | 1 to 10 seats per booking (`MIN_SEATS_PER_BOOKING` / `MAX_SEATS_PER_BOOKING`). Enforces the 15-minute cutoff (`validateScreeningTime`) and rejects double bookings (`validateSeatsAvailable`). |
| `AgeRatingValidator` | `Discount.child` is allowed only when `ageRating <= 12` (`MAX_CHILD_ALLOWED_AGE_RATING`). |
| `CustomerValidator.validateBookingForm` | Splits the full name on whitespace. Name: `^[a-zA-ZáéíóöőúüűÁÉÍÓÖŐÚÜŰ\-\s]{2,50}$`. Email: `^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$`. Phone: `^(\+36\|06)[0-9]{8,9}$`. Payment method required. |

> **Warning:** Seat indexing differs between layers. The UI state record `FoglalasAllapot.Szek(int sor, int oszlop)` is **0-indexed**. The persisted `Ticket(screening, rowNo, seatNo, price)` entity is **1-indexed**. Convert when working across the boundary.

### Occupancy

`RoomOccupancyService` provides `calculateTotalCapacity(Room)`, `calculateAvailableSeats(Screening, Collection<Ticket>)`, `calculateOccupancyPercentage(Screening, Collection<Ticket>)`, and `isSoldOut(Screening, Collection<Ticket>)`. It is used by `NagyteremController` and `AdminController`.

### Admin search

The admin search field behaves as follows:

- **8 characters in valid code format:** runs an exact `findByCode()` lookup.
- **Anything else:** runs a partial, case-insensitive search on the customer name or movie title.
- **Window focus regained:** the bookings table reloads automatically.

### Integration status of service classes

| Class | UI status |
| --- | --- |
| `PricingService` | Wired into `LefoglalasController` |
| `ScreeningService.isSlotBookable` | Wired into `filmValasztoController` |
| `ScreeningService.isScreeningBookable`, `filterBookableScreenings` | Service layer and tests only |
| `BookingValidator` | Wired into `NagyteremController`, `LefoglalasController` |
| `AgeRatingValidator` | Wired into `LefoglalasController` |
| `CustomerValidator.validateBookingForm` | Wired into `LefoglalasController.MentesGomb()` |
| `CustomerValidator.validate(Customer)` | Service layer only (bookings do not instantiate `Customer`) |
| `BookingCodeGenerator` | Wired into `LefoglalasController`, `AdminController` |
| `RoomOccupancyService` | Wired into `NagyteremController`, `AdminController` |

> **Note:** `FXMLReklam.fxml` and the empty `ReklamController.java` are in the repo but are never loaded by any controller or by `Application`.

---

## Troubleshooting & FAQ

### 1. "A kivalasztott szek (X. sor, Y. szek) idokozben mar foglalt lett!"

**Cause:** Another booking took the seat after you selected it (race condition). Both `NagyteremController.LefoglaltniAHelyet` (the Next button) and `LefoglalasController.MentesGomb` (the final save) re-query `TicketRepository.findByScreeningId()` before proceeding.

**Behavior:** A warning dialog appears. The room view reloads, and the newly taken seats are greyed out.

**Fix:** Pick a different seat and continue.

### 2. "Erre a vetitesre mar nem lehet online jegyet foglalni (a kezdes elott 15 perccel zarul a foglalas)."

**Cause:** The screening starts in under 15 minutes (`BOOKING_CUTOFF_MINUTES = 15`). If the app stays open past `startTime - 15 min`, `idosavokFrissitese()` disables the slot buttons. `BookingValidator` also blocks saving at later steps.

**Fix:** Choose a later screening.

### 3. "16 even aluliaknak nem ajanlott filmre gyerekjegy nem valthato." (or `18`)

**Cause:** A child discount was selected for a film rated above 12 (`AgeRatingValidator`).

**Behavior:** The `kedvezmenyBox` listener reverts the selection to the previous valid discount. The default is `"Normál (teljes ár)"`.

**Fix:** Use a non-child discount type, or choose a film rated 12 or below.

### 4. Kis terem seat layout mismatch (FXML vs. database)

**Cause:** `data.sql` defines Kis terem as 4 rows × 15 seats (60). `FXMLKisTerem.fxml` is a trapezoid with 12, 14, 16, and 18 seat buttons in rows 1 to 4 (also 60 buttons). `NagyteremController.szekGombja()` maps seats by `VBox` child index, so the two layouts diverge:

- Seats in columns 13–15 of rows 1–2 have no UI button (`null`).
- Seats 16–18 of rows 3–4 are clickable and can be saved to the database, even though the room defines only 15 seats per row.

> **Warning:** This mismatch can produce tickets that exceed the room's `rowCount * seatsPerRow` capacity (see the next item).

**Fix:** Align either the `data.sql` room definition or the FXML layout so row and seat counts match.

### 5. `IllegalStateException: Az eladott jegyek szama (X) meghaladja a terem kapacitasat (Y).`

**Cause:** `RoomOccupancyService.calculateAvailableSeats()` found more `Ticket` rows for a screening than `Room.rowCount * Room.seatsPerRow`. Typical triggers are manual database edits or the Kis terem layout mismatch above.

**Fix:** Remove the surplus tickets (for example, in the H2 console at `http://localhost:8089/h2-console`), or fix the layout mismatch. Restarting also clears the data, because the in-memory database is re-seeded on every start.

### 6. FAQ

**Why is all my data gone after a restart?**
The datasource is `jdbc:h2:mem:mozijegydb` with `ddl-auto=create-drop`, and `data.sql` re-seeds on every start. For persistence, change the JDBC URL to a file-based H2 URL and adjust `ddl-auto` and `spring.sql.init.mode`.

**The H2 console isn't reachable.**
Check that the backend is running, `spring.h2.console.enabled=true`, and nothing else is using port `8089` (`server.port`). The console runs on the same port as the embedded web server.

**`./mvnw` fails with "No such file".**
The repo ships no Maven wrapper. Install Maven globally and use `mvn`.

**The admin search doesn't find my booking by code.**
The exact-code lookup runs only when the input is a valid 8-character code. Codes use `ABCDEFGHJKLMNPQRSTUVWXYZ23456789` and never contain `0`, `O`, `1`, or `I`. Any other input falls back to a partial search on customer name or movie title.