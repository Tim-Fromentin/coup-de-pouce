package fr.coupdepouce.back.controllers;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.entities.*;
import fr.coupdepouce.back.repositories.*;
import fr.coupdepouce.back.services.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class ReservationControllerTest {

    private static final Instant NOW = Instant.parse("2026-10-01T00:00:00Z");
    private static final Instant SLOT_START = Instant.parse("2026-10-20T08:00:00Z");
    private static final String VALIDATION_TOKEN = "validation-token";
    private static final String PARENT_TOKEN = "parent-token";
    private static final String VOLUNTEER_TOKEN = "volunteer-token";
    private static final AtomicInteger NEXT_IP = new AtomicInteger(1);

    @TestBean
    Clock clock;

    @Autowired
    MockMvcTester mockMvc;

    @Autowired
    TokenService tokenService;

    @Autowired
    LevelRepository levelRepository;

    @Autowired
    SubjectRepository subjectRepository;

    @Autowired
    VolunteerRepository volunteerRepository;

    @Autowired
    VolunteerSkillRepository volunteerSkillRepository;

    @Autowired
    LocationRepository locationRepository;

    @Autowired
    AvailabilityRepository availabilityRepository;

    @Autowired
    ReservationRepository reservationRepository;

    private Level cp;
    private Subject math;
    private Location library;
    private Availability availability;

    static Clock clock() {
        return Clock.fixed(NOW, ZoneOffset.UTC);
    }

    @BeforeEach
    void setUp() {
        cp = levelRepository.findById(UUID.fromString("00000000-0000-0000-0001-000000000001")).orElseThrow();
        math = subjectRepository.findById(UUID.fromString("00000000-0000-0000-0002-000000000001")).orElseThrow();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        library = locationRepository.save(new Location("Bibliotheque", "1 place de la mairie", "41000", "Blois", true));
        availability = availabilityRepository.save(
            new Availability(SLOT_START, SLOT_START.plus(1, ChronoUnit.HOURS), john, library));
    }

    @Test
    public void createReservationReturns202WithAnEmptyBody() {
        assertThat(postReservation(reservationJson("Leo", "leo@gmail.com", true)))
            .hasStatus(HttpStatus.ACCEPTED)
            .bodyText()
            .isEmpty();

        assertThat(reservationRepository.findAll())
            .extracting(Reservation::getEmail, Reservation::getStatus)
            .containsExactly(tuple("leo@gmail.com", "PENDING"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"levelId", "subjectId", "startAt", "locationId", "isAdult", "firstName", "email", "consent"})
    public void createReservationReturns400WhenAFieldIsMissing(String field) {
        String json = reservationJson("Leo", "leo@gmail.com", true)
            .replace("\"" + field + "\"", "\"removed\"");

        assertThat(postReservation(json)).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(reservationRepository.count()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    public void createReservationReturns400WhenFirstNameIsBlank(String firstName) {
        assertThat(postReservation(reservationJson(firstName, "leo@gmail.com", true)))
            .hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    public void createReservationReturns400WhenFirstNameIsTooLong() {
        assertThat(postReservation(reservationJson("a".repeat(101), "leo@gmail.com", true)))
            .hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    public void createReservationAcceptsAFirstNameOf100Characters() {
        assertThat(postReservation(reservationJson("a".repeat(100), "leo@gmail.com", true)))
            .hasStatus(HttpStatus.ACCEPTED);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "leo", "leo@", "@gmail.com"})
    public void createReservationReturns400WhenEmailIsInvalid(String email) {
        assertThat(postReservation(reservationJson("Leo", email, true)))
            .hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    public void createReservationReturns400WhenConsentIsRefused() {
        assertThat(postReservation(reservationJson("Leo", "leo@gmail.com", false)))
            .hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    public void createReservationReturns409WhenSlotIsAlreadyTaken() {
        saveReservation("PENDING", NOW.plus(30, ChronoUnit.MINUTES));

        assertThat(postReservation(reservationJson("Lea", "lea@gmail.com", true)))
            .hasStatus(HttpStatus.CONFLICT)
            .bodyJson()
            .extractingPath("$.detail")
            .isEqualTo("Ce créneau vient d'être pris, choisissez-en un autre.");
        assertThat(reservationRepository.count()).isEqualTo(1);
    }

    @Test
    public void confirmReservationReturnsASummaryWithoutTokenOrPersonalData() {
        Reservation reservation = saveReservation("PENDING", NOW.plus(30, ChronoUnit.MINUTES));

        assertThat(postToken("/api/reservations/confirm", VALIDATION_TOKEN))
            .hasStatus(HttpStatus.OK)
            .bodyText()
            .contains("Bibliotheque")
            .doesNotContainIgnoringCase("token", "leo", "john", "doe", "@gmail.com");
        assertThat(reservation.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    public void confirmReservationReturns400WhenTokenIsBlank() {
        assertThat(postToken("/api/reservations/confirm", " ")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    public void confirmReservationReturns404WhenTokenIsUnknown() {
        Reservation reservation = saveReservation("PENDING", NOW.plus(30, ChronoUnit.MINUTES));

        assertThat(postToken("/api/reservations/confirm", "unknown-token"))
            .hasStatus(HttpStatus.NOT_FOUND)
            .bodyJson()
            .extractingPath("$.detail")
            .isEqualTo("Ce lien de validation n'existe pas.");
        assertThat(reservation.getStatus()).isEqualTo("PENDING");
    }

    @Test
    public void confirmReservationReturns410WhenTokenIsExpired() {
        saveReservation("PENDING", NOW.minus(1, ChronoUnit.MINUTES));

        assertThat(postToken("/api/reservations/confirm", VALIDATION_TOKEN))
            .hasStatus(HttpStatus.GONE)
            .bodyJson()
            .extractingPath("$.detail")
            .isEqualTo("Ce lien a expiré : le créneau a été libéré, vous pouvez en choisir un autre.");
    }

    @ParameterizedTest
    @ValueSource(strings = {PARENT_TOKEN, VOLUNTEER_TOKEN})
    public void getCancelSummaryDoesNotCancelTheReservation(String token) {
        Reservation reservation = saveReservation("CONFIRMED", NOW);

        assertThat(getCancelSummary(token))
            .hasStatus(HttpStatus.OK)
            .bodyText()
            .contains("Bibliotheque")
            .doesNotContainIgnoringCase("token", "leo", "john", "doe", "@gmail.com");
        assertThat(reservation.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    public void getCancelSummaryReturns404WhenTokenIsUnknown() {
        saveReservation("CONFIRMED", NOW);

        assertThat(getCancelSummary("unknown-token")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    public void getCancelSummaryReturns404WhenReservationIsAlreadyCancelled() {
        saveReservation("CANCELLED", NOW);

        assertThat(getCancelSummary(PARENT_TOKEN)).hasStatus(HttpStatus.NOT_FOUND);
    }

    @ParameterizedTest
    @ValueSource(strings = {PARENT_TOKEN, VOLUNTEER_TOKEN})
    public void cancelReservationCancelsTheReservation(String token) {
        Reservation reservation = saveReservation("CONFIRMED", NOW);

        assertThat(postToken("/api/reservations/cancel", token))
            .hasStatus(HttpStatus.OK)
            .bodyText()
            .isEmpty();
        assertThat(reservation.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    public void cancelReservationReturns400WhenTokenIsBlank() {
        assertThat(postToken("/api/reservations/cancel", " ")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    public void cancelReservationReturns404WhenTokenIsUnknown() {
        Reservation reservation = saveReservation("CONFIRMED", NOW);

        assertThat(postToken("/api/reservations/cancel", "unknown-token")).hasStatus(HttpStatus.NOT_FOUND);
        assertThat(reservation.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    public void cancelReservationReturns404WhenReservationIsAlreadyCancelled() {
        saveReservation("CANCELLED", NOW);

        assertThat(postToken("/api/reservations/cancel", PARENT_TOKEN)).hasStatus(HttpStatus.NOT_FOUND);
    }

    private Reservation saveReservation(String status, Instant validationExpiresAt) {
        Reservation reservation = new Reservation(true, "Leo", "leo@gmail.com", NOW,
            tokenService.hash(VALIDATION_TOKEN), validationExpiresAt,
            tokenService.hash(PARENT_TOKEN), tokenService.hash(VOLUNTEER_TOKEN),
            availability, cp, math);
        reservation.setStatus(status);
        return reservationRepository.saveAndFlush(reservation);
    }

    private String reservationJson(String firstName, String email, boolean consent) {
        return """
            {
              "levelId": "%s",
              "subjectId": "%s",
              "startAt": "%s",
              "locationId": "%s",
              "isAdult": true,
              "firstName": "%s",
              "email": "%s",
              "consent": %s
            }
            """.formatted(cp.getId(), math.getId(), SLOT_START, library.getId(), firstName, email, consent);
    }

    private MockMvcTester.MockMvcRequestBuilder postReservation(String json) {
        String ip = "10.1.0." + NEXT_IP.getAndIncrement();
        return mockMvc.post().uri("/api/reservations")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json)
            .with(request -> {
                request.setRemoteAddr(ip);
                return request;
            });
    }

    private MockMvcTester.MockMvcRequestBuilder postToken(String uri, String token) {
        return mockMvc.post().uri(uri)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\": \"" + token + "\"}");
    }

    private MockMvcTester.MockMvcRequestBuilder getCancelSummary(String token) {
        return mockMvc.get().uri("/api/reservations/cancel/{token}", token);
    }
}
