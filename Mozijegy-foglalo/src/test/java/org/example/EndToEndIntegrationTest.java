package org.example;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.example.controllers.AdminController;
import org.example.controllers.FoglalasAllapot;
import org.example.controllers.LefoglalasController;
import org.example.controllers.NagyteremController;
import org.example.model.Booking;
import org.example.model.Movie;
import org.example.model.Screening;
import org.example.model.Ticket;
import org.example.repository.BookingRepository;
import org.example.repository.MovieRepository;
import org.example.repository.ScreeningRepository;
import org.example.repository.TicketRepository;
import org.example.service.AgeRatingValidator;
import org.example.service.BookingCodeGenerator;
import org.example.service.BookingValidator;
import org.example.service.CustomerValidator;
import org.example.service.PricingService;
import org.example.service.RoomOccupancyService;
import org.example.service.ScreeningService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class EndToEndIntegrationTest {

    @BeforeAll
    static void initEnvironment() throws Exception {
        // 1. JavaFX toolkit elindítása headless/teszt módhoz (ha még nem fut)
        try {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(latch::countDown);
            assertTrue(latch.await(5, TimeUnit.SECONDS));
        } catch (IllegalStateException ignored) {
            // A JavaFX toolkit már elindult
        }

        // 2. Valódi Spring Boot + H2 adatbázis + data.sql indítása
        Backend.start();
    }

    @AfterAll
    static void tearDown() {
        Backend.stop();
    }

    @Test
    @DisplayName("1. Minden FXML nézet és kontroller hiba nélkül betöltődik")
    void allFxmlViewsLoadCleanly() throws Exception {
        String[] fxmlUtvonalak = {
                "/META-INF/FXML-ek/FXMLFilmValaszto.fxml",
                "/META-INF/FXML-ek/FXMLNagyTerem.fxml",
                "/META-INF/FXML-ek/FXMLKisTerem.fxml",
                "/META-INF/FXML-ek/Lefoglalas.fxml",
                "/META-INF/FXML-ek/FXMLAdminFelulet.fxml"
        };

        for (String utvonal : fxmlUtvonalak) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(utvonal));
            Parent root = loader.load();
            assertNotNull(root, "Nem sikerült betölteni: " + utvonal);
            assertNotNull(loader.getController(), "Hiányzó kontroller: " + utvonal);
        }
    }

    @Test
    @DisplayName("2. Teljes foglalási, validációs, adatbázis-mentési és admin törlési folyamat")
    void fullBookingAndAdminLifecycle() throws Exception {
        MovieRepository movieRepo = Backend.get(MovieRepository.class);
        ScreeningRepository screeningRepo = Backend.get(ScreeningRepository.class);
        BookingRepository bookingRepo = Backend.get(BookingRepository.class);
        TicketRepository ticketRepo = Backend.get(TicketRepository.class);

        ScreeningService screeningService = new ScreeningService();
        RoomOccupancyService occupancyService = new RoomOccupancyService();
        BookingValidator bookingValidator = new BookingValidator();
        AgeRatingValidator ageRatingValidator = new AgeRatingValidator();
        PricingService pricingService = new PricingService();
        CustomerValidator customerValidator = new CustomerValidator();
        BookingCodeGenerator codeGenerator = new BookingCodeGenerator();

        // A) Holnapi 16+ film vetítésének lekérése az adatbázisból
        Movie movie16 = movieRepo.findAll().stream()
                .filter(m -> m.getAgeRating() == 16)
                .findFirst()
                .orElseThrow();

        LocalDate holnap = LocalDate.now().plusDays(1);
        List<Screening> holnapiVetitesek = screeningRepo
                .findByMovieIdAndStartTimeBetweenOrderByStartTime(
                        movie16.getId(), holnap.atStartOfDay(), holnap.plusDays(1).atStartOfDay());

        List<Screening> foglalhatok = screeningService.filterBookableScreenings(holnapiVetitesek, LocalDateTime.now());
        assertFalse(foglalhatok.isEmpty(), "A holnapi napon kell lennie foglalható vetítésnek.");
        Screening vetites = foglalhatok.get(0);

        // B) Szabad helyek lekérése foglalás előtt
        int kezdoSzabadHely = occupancyService.calculateAvailableSeats(
                vetites, ticketRepo.findByScreeningId(vetites.getId()));

        // C) Korhatár-validáció: 16+ filmre gyerekjegy tiltva, diák engedélyezve
        assertThrows(IllegalArgumentException.class, () ->
                ageRatingValidator.validate(movie16, Discount.child));
        assertDoesNotThrow(() ->
                ageRatingValidator.validate(movie16, Discount.student));

        // D) Ügyféladatok és 2 szék validálása
        customerValidator.validateBookingForm("Teszt Elek", "teszt@pelda.hu", "+36 30 123 4567", "Bankkártya");
        Set<FoglalasAllapot.Szek> valasztottSzekek = Set.of(
                new FoglalasAllapot.Szek(1, 2), // 2. sor 3. szék
                new FoglalasAllapot.Szek(1, 3)  // 2. sor 4. szék
        );
        bookingValidator.validateBooking(vetites, valasztottSzekek, ticketRepo.findByScreeningId(vetites.getId()));

        // E) Árképzés + egyedi kód + mentés DB-be
        int egysegar = pricingService.calculateUnitPrice(Discount.student); // 2000 Ft
        int vegosszeg = pricingService.calculateTotalPrice(2, Discount.student); // 4000 Ft
        String kod = codeGenerator.generateUnique(k -> bookingRepo.findByCode(k).isPresent());

        Booking foglalas = new Booking(kod, vetites, "Teszt Elek", "teszt@pelda.hu",
                "+36 30 123 4567", "Bankkártya", Discount.student, vegosszeg);
        for (FoglalasAllapot.Szek sz : valasztottSzekek) {
            foglalas.addTicket(new Ticket(vetites, sz.sor() + 1, sz.oszlop() + 1, egysegar));
        }
        bookingRepo.save(foglalas);

        // F) Ellenőrzés: csökkent a szabad helyek száma, és ugyanarra a székre már nem lehet foglalni
        List<Ticket> frissJegyek = ticketRepo.findByScreeningId(vetites.getId());
        assertEquals(kezdoSzabadHely - 2, occupancyService.calculateAvailableSeats(vetites, frissJegyek));
        assertThrows(IllegalArgumentException.class, () ->
                bookingValidator.validateBooking(vetites, valasztottSzekek, frissJegyek));

        // G) Terem és űrlap kontroller állapotátadásának ellenőrzése
        FXMLLoader teremLoader = new FXMLLoader(getClass().getResource("/META-INF/FXML-ek/FXMLNagyTerem.fxml"));
        teremLoader.load();
        NagyteremController teremCtrl = teremLoader.getController();
        assertDoesNotThrow(() -> teremCtrl.vetitesBeallitasa(vetites));

        FXMLLoader urlapLoader = new FXMLLoader(getClass().getResource("/META-INF/FXML-ek/Lefoglalas.fxml"));
        urlapLoader.load();
        LefoglalasController urlapCtrl = urlapLoader.getController();
        assertDoesNotThrow(() -> urlapCtrl.adatAtadas(new FoglalasAllapot(vetites, valasztottSzekek)));

        // H) Admin felület betöltése, visszakeresés és takarítás (törlés)
        FXMLLoader adminLoader = new FXMLLoader(getClass().getResource("/META-INF/FXML-ek/FXMLAdminFelulet.fxml"));
        adminLoader.load();
        AdminController adminCtrl = adminLoader.getController();
        assertNotNull(adminCtrl);

        Booking mentett = bookingRepo.findByCode(kod).orElseThrow();
        assertEquals(4000, mentett.getTotalPrice());
        bookingRepo.deleteById(mentett.getId());
        assertTrue(bookingRepo.findByCode(kod).isEmpty());
    }
}