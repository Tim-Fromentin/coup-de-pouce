package fr.coupdepouce.back.services;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.entities.*;
import fr.coupdepouce.back.events.ReservationConfirmedEvent;
import fr.coupdepouce.back.events.ReservationCreatedEvent;
import fr.coupdepouce.back.exceptions.ConflictException;
import fr.coupdepouce.back.exceptions.ExpiredException;
import fr.coupdepouce.back.exceptions.NotFoundException;
import fr.coupdepouce.back.repositories.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

@SpringBootTest
@RecordApplicationEvents
@Import(TestcontainersConfiguration.class)
@Transactional
public class ReservationServiceTest {

    @Autowired
    ApplicationEvents applicationEvents;

    @Autowired
    LevelRepository levelRepository;

    @Autowired
    SubjectRepository subjectRepository;

    @Autowired
    AvailabilityRepository availabilityRepository;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    LocationRepository locationRepository;

    @Autowired
    VolunteerRepository volunteerRepository;

    @Autowired
    VolunteerSkillRepository volunteerSkillRepository;

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-10-01T00:00:00Z"), ZoneOffset.UTC);
    private static final Clock ONE_SECOND_LATER = Clock.fixed(Instant.parse("2026-10-01T00:00:01Z"), ZoneOffset.UTC);
    private static final Clock ONE_HOUR_LATER_CLOCK = Clock.fixed(Instant.parse("2026-10-01T01:00:00Z"), ZoneOffset.UTC);


    @Test
    public void reserveFreeSlotCreatesPendingReservation() {
        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher);


        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));

        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));

        Availability availability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 25, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));


        reservationService.createPendingReservation(cp.getId(), math.getId(), availability.getStartAt(), mediatheque.getId(), true, "Léo", "leo@gmail.com");
        List<Reservation> result = reservationRepository.findAll();

        assertThat(result).hasSize(1);

        Reservation reservation = result.get(0);
        assertThat(reservation.getStatus()).isEqualTo("PENDING");
        assertThat(reservation.getValidationExpiresAt()).isEqualTo(Instant.parse("2026-10-01T00:30:00Z"));
        assertThat(reservation.getValidationTokenHash()).hasSize(64);

        List<ReservationCreatedEvent> createdEvents = applicationEvents.stream(ReservationCreatedEvent.class).toList();
        assertThat(createdEvents).hasSize(1);
        ReservationCreatedEvent createdEvent = createdEvents.get(0);
        assertThat(createdEvent.email()).isEqualTo("leo@gmail.com");
        assertThat(tokenService.hash(createdEvent.validationToken())).isEqualTo(reservation.getValidationTokenHash());

    }


    @Test
    public void secondReservationOnSameSlotIsRejected() {
        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher);


        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));

        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));

        Availability availability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 25, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));


        reservationService.createPendingReservation(cp.getId(), math.getId(), availability.getStartAt(), mediatheque.getId(), true, "Léo", "leo@gmail.com");
        assertThatThrownBy(() -> reservationService.createPendingReservation(cp.getId(),
            math.getId(),
            availability.getStartAt(),
            mediatheque.getId(),
            true,
            "Léa",
            "lea@gmail.com")).isInstanceOf(ConflictException.class);
        List<Reservation> result = reservationRepository.findAll();

        assertThat(result).hasSize(1);

        Reservation reservation = result.get(0);
        assertThat(reservation.getStatus()).isEqualTo("PENDING");
        assertThat(reservation.getValidationExpiresAt()).isEqualTo(Instant.parse("2026-10-01T00:30:00Z"));
        assertThat(reservation.getValidationTokenHash()).hasSize(64);

    }

    @Test
    public void expiredPendingReservationFreesTheSlot() {
        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher);
        ReservationService oneHourLaterReservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, ONE_HOUR_LATER_CLOCK, tokenService, applicationEventPublisher);


        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));

        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));

        Availability availability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 25, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));


        reservationService.createPendingReservation(cp.getId(), math.getId(), availability.getStartAt(), mediatheque.getId(), true, "Léo", "leo@gmail.com");
        oneHourLaterReservationService.createPendingReservation(cp.getId(),
            math.getId(),
            availability.getStartAt(),
            mediatheque.getId(),
            true,
            "Léa",
            "lea@gmail.com");
        List<Reservation> result = reservationRepository.findAll();

        assertThat(result)
            .extracting(Reservation::getFirstName, Reservation::getStatus)
            .containsExactlyInAnyOrder(
                tuple("Léo", "EXPIRED"),
                tuple("Léa", "PENDING")
            );

    }

    @Test
    public void confirmWithValidLinkConfirmsReservation() {

        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher);

        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability availability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 25, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        String token = "random-token-test";
        String tokenHash = tokenService.hash(token);
        Reservation reservation = new Reservation(true,
            "Léo",
            "leo@gmail.com",
            FIXED_CLOCK.instant(),
            tokenHash,
            FIXED_CLOCK.instant().plus(30, ChronoUnit.MINUTES),
            "FIeiokwslc$6",
            "efeolw5&",
            availability,
            cp,
            math);
        reservationRepository.save(reservation);

        reservationService.confirmReservation(token);

        assertThat(reservation.getStatus()).isEqualTo("CONFIRMED");
        assertThat(reservation.getConfirmedAt()).isEqualTo(FIXED_CLOCK.instant());

        List<ReservationConfirmedEvent> confirmedEvents = applicationEvents.stream(ReservationConfirmedEvent.class).toList();
        assertThat(confirmedEvents).hasSize(1);
        ReservationConfirmedEvent confirmedEvent = confirmedEvents.get(0);
        assertThat(tokenService.hash(confirmedEvent.parentCancelToken())).isEqualTo(reservation.getParentCancelTokenHash());
        assertThat(tokenService.hash(confirmedEvent.volunteerCancelToken())).isEqualTo(reservation.getVolunteerCancelTokenHash());
    }

    @Test
    public void confirmWithUnknownLinkIsRejected() {

        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher);

        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability availability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 25, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        String token = "random-token-test";
        String tokenHash = tokenService.hash(token);
        Reservation reservation = new Reservation(true,
            "Léo",
            "leo@gmail.com",
            FIXED_CLOCK.instant(),
            tokenHash,
            FIXED_CLOCK.instant().plus(30, ChronoUnit.MINUTES),
            "FIeiokwslc$6",
            "efeolw5&",
            availability,
            cp,
            math);
        reservationRepository.save(reservation);


        assertThatThrownBy(() -> reservationService.confirmReservation("false-token")).isInstanceOf(NotFoundException.class);
        assertThat(reservation.getStatus()).isEqualTo("PENDING");
    }

    @Test
    public void confirmTwiceKeepsTheFirstConfirmation() {

        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher);
        ReservationService secondReservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, ONE_SECOND_LATER, tokenService, applicationEventPublisher);

        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability availability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 25, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        String token = "random-token-test";
        String tokenHash = tokenService.hash(token);
        Reservation reservation = new Reservation(true,
            "Léo",
            "leo@gmail.com",
            FIXED_CLOCK.instant(),
            tokenHash,
            FIXED_CLOCK.instant().plus(30, ChronoUnit.MINUTES),
            "FIeiokwslc$6",
            "efeolw5&",
            availability,
            cp,
            math);

        reservationRepository.save(reservation);

        reservationService.confirmReservation(token);
        secondReservationService.confirmReservation(token);

        assertThat(reservation.getStatus()).isEqualTo("CONFIRMED");
        assertThat(reservation.getConfirmedAt()).isEqualTo(FIXED_CLOCK.instant());
    }

    @Test
    public void confirmCancelledReservationIsRejected() {
        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher);

        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability availability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 25, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        String token = "random-token-test";
        String tokenHash = tokenService.hash(token);
        Reservation reservation = new Reservation(true,
            "Léo",
            "leo@gmail.com",
            FIXED_CLOCK.instant(),
            tokenHash,
            FIXED_CLOCK.instant().plus(30, ChronoUnit.MINUTES),
            "FIeiokwslc$6",
            "efeolw5&",
            availability,
            cp,
            math);
        reservation.setStatus("CANCELLED");
        reservationRepository.save(reservation);

        assertThatThrownBy(() -> reservationService.confirmReservation(token))
            .isInstanceOf(ExpiredException.class);
        assertThat(reservation.getStatus()).isEqualTo("CANCELLED");
    }

}
