package fr.coupdepouce.back.controllers;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.entities.*;
import fr.coupdepouce.back.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class AvailabilityControllerTest {

    private static final String UNKNOWN_ID = "99999999-9999-9999-9999-999999999999";
    private static final String CP_ID = "00000000-0000-0000-0001-000000000001";
    private static final String MATH_ID = "00000000-0000-0000-0002-000000000001";

    @TestBean
    Clock clock;

    @Autowired
    MockMvcTester mockMvc;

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
    private Volunteer john;
    private Location library;

    static Clock clock() {
        return Clock.fixed(Instant.parse("2026-10-01T00:00:00Z"), ZoneOffset.UTC);
    }

    @BeforeEach
    void setUp() {
        cp = levelRepository.findById(UUID.fromString(CP_ID)).orElseThrow();
        math = subjectRepository.findById(UUID.fromString(MATH_ID)).orElseThrow();
        john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        library = locationRepository.save(new Location("Bibliotheque", "1 place de la mairie", "41000", "Blois", true));
    }

    @Test
    public void getSlotsReturnsOnlyFreeSlotsOfThePeriod() {
        saveAvailability("2026-10-20T08:00:00Z");
        saveAvailability("2026-10-25T08:00:00Z");
        Availability reserved = saveAvailability("2026-10-20T12:00:00Z");
        reservationRepository.save(new Reservation(true, "Leo", "leo@gmail.com", clock.instant(),
            "validation-hash", clock.instant().plus(30, ChronoUnit.MINUTES),
            "parent-hash", "volunteer-hash", reserved, cp, math));

        assertThat(getSlots(CP_ID, MATH_ID, "2026-10-20", "2026-10-21"))
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$[*].startAt")
            .asArray()
            .containsExactly("2026-10-20T08:00:00Z");
    }

    @Test
    public void getSlotsDoesNotExposeVolunteerData() {
        saveAvailability("2026-10-20T08:00:00Z");

        assertThat(getSlots(CP_ID, MATH_ID, "2026-10-20", "2026-10-21"))
            .hasStatus(HttpStatus.OK)
            .bodyText()
            .contains("Bibliotheque")
            .doesNotContainIgnoringCase("john", "doe", "volunteer", john.getId().toString());
    }

    @Test
    public void getSlotsReturns400WhenFromIsMissing() {
        assertThat(mockMvc.get().uri("/api/levels/{levelId}/subjects/{subjectId}/slots", CP_ID, MATH_ID)
            .param("to", "2026-10-21"))
            .hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    public void getSlotsReturns400WhenToIsMissing() {
        assertThat(mockMvc.get().uri("/api/levels/{levelId}/subjects/{subjectId}/slots", CP_ID, MATH_ID)
            .param("from", "2026-10-20"))
            .hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    public void getSlotsReturns400WhenDateIsMalformed() {
        assertThat(getSlots(CP_ID, MATH_ID, "20/10/2026", "2026-10-21"))
            .hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    public void getSlotsReturns400WhenEndIsBeforeStart() {
        assertThat(getSlots(CP_ID, MATH_ID, "2026-10-21", "2026-10-20"))
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .extractingPath("$.detail")
            .isEqualTo("La date de fin doit être après la date de début.");
    }

    @Test
    public void getSlotsReturns400WhenPeriodIsTooLong() {
        assertThat(getSlots(CP_ID, MATH_ID, "2026-10-01", "2026-12-03"))
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .extractingPath("$.detail")
            .isEqualTo("La période demandée ne peut pas dépasser 62 jours.");
    }

    @Test
    public void getSlotsReturns404WhenLevelDoesNotExist() {
        assertThat(getSlots(UNKNOWN_ID, MATH_ID, "2026-10-20", "2026-10-21"))
            .hasStatus(HttpStatus.NOT_FOUND)
            .bodyJson()
            .extractingPath("$.detail")
            .isEqualTo("Aucun niveau n'a été trouvé");
    }

    @Test
    public void getSlotsReturns404WhenSubjectDoesNotExist() {
        assertThat(getSlots(CP_ID, UNKNOWN_ID, "2026-10-20", "2026-10-21"))
            .hasStatus(HttpStatus.NOT_FOUND)
            .bodyJson()
            .extractingPath("$.detail")
            .isEqualTo("Aucune matière n'a été trouvée");
    }

    private Availability saveAvailability(String startAt) {
        Instant start = Instant.parse(startAt);
        return availabilityRepository.save(new Availability(start, start.plus(1, ChronoUnit.HOURS), john, library));
    }

    private MockMvcTester.MockMvcRequestBuilder getSlots(String levelId, String subjectId, String from, String to) {
        return mockMvc.get().uri("/api/levels/{levelId}/subjects/{subjectId}/slots", levelId, subjectId)
            .param("from", from)
            .param("to", to);
    }
}
