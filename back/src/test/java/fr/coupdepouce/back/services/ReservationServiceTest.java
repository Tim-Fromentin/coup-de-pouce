package fr.coupdepouce.back.services;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.dto.ReservationSummaryDto;
import fr.coupdepouce.back.entities.*;
import fr.coupdepouce.back.events.ReservationCancelledEvent;
import fr.coupdepouce.back.events.ReservationConfirmedEvent;
import fr.coupdepouce.back.events.ReservationCreatedEvent;
import fr.coupdepouce.back.exceptions.ConflictException;
import fr.coupdepouce.back.exceptions.ExpiredException;
import fr.coupdepouce.back.exceptions.NotFoundException;
import fr.coupdepouce.back.exceptions.TooManyRequestsException;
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

    private static final long MAX_ACTIVE_RESERVATIONS_PER_EMAIL = 2;


    @Test
    public void reserveFreeSlotCreatesPendingReservation() {
        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);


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
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);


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
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);
        ReservationService oneHourLaterReservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, ONE_HOUR_LATER_CLOCK, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);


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
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);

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

        // Donnée témoin : une autre réservation en attente, sur un autre lieu, qui ne doit pas sortir
        Location gymnase = locationRepository.save(new Location("gymnase", "8 avenue jean jaurès", "41000", "Blois", true));
        Availability otherAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 28, 14, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 28, 15, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            gymnase
        ));
        Reservation witness = new Reservation(true,
            "Léa",
            "lea@gmail.com",
            FIXED_CLOCK.instant(),
            tokenService.hash("witness-validation-token"),
            FIXED_CLOCK.instant().plus(30, ChronoUnit.MINUTES),
            "witness-parent-cancel-hash",
            "witness-volunteer-cancel-hash",
            otherAvailability,
            cp,
            math);
        reservationRepository.save(witness);

        ReservationSummaryDto reservationSummary = reservationService.confirmReservation(token);

        assertThat(reservation.getStatus()).isEqualTo("CONFIRMED");
        assertThat(reservation.getConfirmedAt()).isEqualTo(FIXED_CLOCK.instant());

        assertThat(reservationSummary)
            .extracting(ReservationSummaryDto::level, ReservationSummaryDto::subject, ReservationSummaryDto::startAt)
            .containsExactly("CP", "Mathématiques", ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant());
        assertThat(reservationSummary.location().name()).isEqualTo("médiathèque");

        List<ReservationConfirmedEvent> confirmedEvents = applicationEvents.stream(ReservationConfirmedEvent.class).toList();
        assertThat(confirmedEvents).hasSize(1);
        ReservationConfirmedEvent confirmedEvent = confirmedEvents.get(0);
        assertThat(tokenService.hash(confirmedEvent.parentCancelToken())).isEqualTo(reservation.getParentCancelTokenHash());
        assertThat(tokenService.hash(confirmedEvent.volunteerCancelToken())).isEqualTo(reservation.getVolunteerCancelTokenHash());
    }

    @Test
    public void confirmWithUnknownLinkIsRejected() {

        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);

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
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);
        ReservationService secondReservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, ONE_SECOND_LATER, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);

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

        ReservationSummaryDto firstSummary = reservationService.confirmReservation(token);
        ReservationSummaryDto secondSummary = secondReservationService.confirmReservation(token);

        assertThat(reservation.getStatus()).isEqualTo("CONFIRMED");
        assertThat(reservation.getConfirmedAt()).isEqualTo(FIXED_CLOCK.instant());

        // Le deuxième clic renvoie le même récapitulatif, sans nouvelle confirmation
        assertThat(secondSummary).isEqualTo(firstSummary);
        assertThat(secondSummary.location().name()).isEqualTo("médiathèque");
        assertThat(applicationEvents.stream(ReservationConfirmedEvent.class)).hasSize(1);
    }

    @Test
    public void confirmCancelledReservationIsRejected() {
        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);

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

    @Test
    public void cancelSummaryReturnsTheReservationDetails() {
        TokenService tokenService = new TokenService();
        ReservationService reservationService = new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, tokenService, applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);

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

        String parentCancelToken = "parent-cancel-token";
        String tokenHash = tokenService.hash(parentCancelToken);


        Reservation reservation = new Reservation(true,
            "Léo",
            "leo@gmail.com",
            FIXED_CLOCK.instant(),
            "edpPff2",
            FIXED_CLOCK.instant().plus(30, ChronoUnit.MINUTES),
            tokenHash,
            "efeolw5&",
            availability,
            cp,
            math);

        reservation.setStatus("CONFIRMED");
        reservationRepository.save(reservation);

        Location gymnase = locationRepository.save(new Location("gymnase", "8 avenue jean jaurès", "41000", "Blois", true));
        Availability otherAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 28, 14, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 28, 15, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            gymnase
        ));
        Reservation witness = new Reservation(true,
            "Léa",
            "lea@gmail.com",
            FIXED_CLOCK.instant(),
            "witness-validation-hash",
            FIXED_CLOCK.instant().plus(30, ChronoUnit.MINUTES),
            tokenService.hash("witness-parent-cancel-token"),
            "witness-volunteer-cancel-hash",
            otherAvailability,
            cp,
            math);
        witness.setStatus("CONFIRMED");
        reservationRepository.save(witness);

        ReservationSummaryDto reservationSummary = reservationService.getCancelSummary(parentCancelToken);

        assertThat(reservationSummary)
            .extracting(ReservationSummaryDto::level, ReservationSummaryDto::subject, ReservationSummaryDto::startAt)
            .containsExactly("CP", "Mathématiques", ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant());
        assertThat(reservationSummary.location().name()).isEqualTo("médiathèque");
    }

    @Test
    public void cancelSummaryDoesNotCancelTheReservation() {
        ReservationService reservationService = newReservationService();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability availability = saveAvailability(john, "médiathèque", 25);
        Reservation reservation = saveConfirmedReservation("Léo", "leo@gmail.com", availability, "leo-parent-cancel", "leo-volunteer-cancel");
        Reservation witness = saveConfirmedReservation("Léa", "lea@gmail.com", saveAvailability(john, "gymnase", 28), "lea-parent-cancel", "lea-volunteer-cancel");

        reservationService.getCancelSummary("leo-parent-cancel");

        assertThat(reservation.getStatus()).isEqualTo("CONFIRMED");
        assertThat(reservation.getCancelledAt()).isNull();
        assertThat(availability.isActive()).isTrue();
        assertThat(witness.getStatus()).isEqualTo("CONFIRMED");
        assertThat(applicationEvents.stream(ReservationCancelledEvent.class)).isEmpty();
    }

    @Test
    public void cancelByParentFreesTheSlot() {
        ReservationService reservationService = newReservationService();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability availability = saveAvailability(john, "médiathèque", 25);
        Reservation reservation = saveConfirmedReservation("Léo", "leo@gmail.com", availability, "leo-parent-cancel", "leo-volunteer-cancel");
        Reservation witness = saveConfirmedReservation("Léa", "lea@gmail.com", saveAvailability(john, "gymnase", 28), "lea-parent-cancel", "lea-volunteer-cancel");

        reservationService.cancelReservation("leo-parent-cancel");

        assertThat(reservation)
            .extracting(Reservation::getStatus, Reservation::getCancelledBy, Reservation::getCancelledAt)
            .containsExactly("CANCELLED", "PARENT", FIXED_CLOCK.instant());
        assertThat(availability.isActive()).isTrue();
        assertThat(witness.getStatus()).isEqualTo("CONFIRMED");

        List<ReservationCancelledEvent> cancelledEvents = applicationEvents.stream(ReservationCancelledEvent.class).toList();
        assertThat(cancelledEvents)
            .extracting(ReservationCancelledEvent::recipientEmail, ReservationCancelledEvent::recipientFirstName, ReservationCancelledEvent::cancelledBy)
            .containsExactly(tuple("john@gmail.com", "john", "PARENT"));
    }

    @Test
    public void cancelByVolunteerDeactivatesTheSlot() {
        ReservationService reservationService = newReservationService();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability availability = saveAvailability(john, "médiathèque", 25);
        Availability witnessAvailability = saveAvailability(john, "gymnase", 28);
        Reservation reservation = saveConfirmedReservation("Léo", "leo@gmail.com", availability, "leo-parent-cancel", "leo-volunteer-cancel");
        Reservation witness = saveConfirmedReservation("Léa", "lea@gmail.com", witnessAvailability, "lea-parent-cancel", "lea-volunteer-cancel");

        reservationService.cancelReservation("leo-volunteer-cancel");

        assertThat(reservation)
            .extracting(Reservation::getStatus, Reservation::getCancelledBy, Reservation::getCancelledAt)
            .containsExactly("CANCELLED", "VOLUNTEER", FIXED_CLOCK.instant());
        assertThat(availability.isActive()).isFalse();
        assertThat(witness.getStatus()).isEqualTo("CONFIRMED");
        assertThat(witnessAvailability.isActive()).isTrue();

        List<ReservationCancelledEvent> cancelledEvents = applicationEvents.stream(ReservationCancelledEvent.class).toList();
        assertThat(cancelledEvents)
            .extracting(ReservationCancelledEvent::recipientEmail, ReservationCancelledEvent::recipientFirstName, ReservationCancelledEvent::cancelledBy)
            .containsExactly(tuple("leo@gmail.com", "Léo", "VOLUNTEER"));
    }

    @Test
    public void cancelWithUnknownTokenIsRejected() {
        ReservationService reservationService = newReservationService();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Reservation witness = saveConfirmedReservation("Léa", "lea@gmail.com", saveAvailability(john, "gymnase", 28), "lea-parent-cancel", "lea-volunteer-cancel");

        assertThatThrownBy(() -> reservationService.cancelReservation("unknown-token"))
            .isInstanceOf(NotFoundException.class);
        assertThat(witness.getStatus()).isEqualTo("CONFIRMED");
        assertThat(applicationEvents.stream(ReservationCancelledEvent.class)).isEmpty();
    }

    @Test
    public void cancelAlreadyCancelledReservationIsRejected() {
        ReservationService reservationService = newReservationService();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability availability = saveAvailability(john, "médiathèque", 25);
        Reservation reservation = saveConfirmedReservation("Léo", "leo@gmail.com", availability, "leo-parent-cancel", "leo-volunteer-cancel");
        Reservation witness = saveConfirmedReservation("Léa", "lea@gmail.com", saveAvailability(john, "gymnase", 28), "lea-parent-cancel", "lea-volunteer-cancel");
        reservationService.cancelReservation("leo-parent-cancel");

        assertThatThrownBy(() -> reservationService.cancelReservation("leo-volunteer-cancel"))
            .isInstanceOf(NotFoundException.class);
        assertThat(reservation.getCancelledBy()).isEqualTo("PARENT");
        assertThat(availability.isActive()).isTrue();
        assertThat(witness.getStatus()).isEqualTo("CONFIRMED");
        assertThat(applicationEvents.stream(ReservationCancelledEvent.class)).hasSize(1);
    }

    @Test
    public void cancelPendingReservationIsRejected() {
        ReservationService reservationService = newReservationService();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Reservation reservation = saveConfirmedReservation("Léo", "leo@gmail.com", saveAvailability(john, "médiathèque", 25), "leo-parent-cancel", "leo-volunteer-cancel");
        reservation.setStatus("PENDING");
        Reservation witness = saveConfirmedReservation("Léa", "lea@gmail.com", saveAvailability(john, "gymnase", 28), "lea-parent-cancel", "lea-volunteer-cancel");

        assertThatThrownBy(() -> reservationService.cancelReservation("leo-parent-cancel"))
            .isInstanceOf(NotFoundException.class);
        assertThat(reservation.getStatus()).isEqualTo("PENDING");
        assertThat(reservation.getCancelledAt()).isNull();
        assertThat(witness.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    public void reserveIsRejectedWhenEmailHasTooManyActiveReservations() {
        ReservationService reservationService = newReservationService();
        Level cp = levelRepository.findById(UUID.fromString("00000000-0000-0000-0001-000000000001")).orElseThrow();
        Subject math = subjectRepository.findById(UUID.fromString("00000000-0000-0000-0002-000000000001")).orElseThrow();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        saveConfirmedReservation("Léo", "leo@gmail.com", saveAvailability(john, "médiathèque", 25), "leo-parent-cancel-1", "leo-volunteer-cancel-1");
        saveConfirmedReservation("Léo", "leo@gmail.com", saveAvailability(john, "gymnase", 28), "leo-parent-cancel-2", "leo-volunteer-cancel-2");
        Availability freeAvailability = saveAvailability(john, "bibliothèque", 27);

        assertThatThrownBy(() -> reservationService.createPendingReservation(cp.getId(), math.getId(), freeAvailability.getStartAt(), freeAvailability.getLocation().getId(), true, "Léo", "leo@gmail.com"))
            .isInstanceOf(TooManyRequestsException.class);
        reservationService.createPendingReservation(cp.getId(), math.getId(), freeAvailability.getStartAt(), freeAvailability.getLocation().getId(), true, "Léa", "lea@gmail.com");

        assertThat(reservationRepository.findAll())
            .extracting(Reservation::getEmail, Reservation::getStatus)
            .containsExactlyInAnyOrder(
                tuple("leo@gmail.com", "CONFIRMED"),
                tuple("leo@gmail.com", "CONFIRMED"),
                tuple("lea@gmail.com", "PENDING")
            );
        assertThat(applicationEvents.stream(ReservationCreatedEvent.class))
            .extracting(ReservationCreatedEvent::email)
            .containsExactly("lea@gmail.com");
    }

    @Test
    public void reserveCountsEmailRegardlessOfCaseAndSpaces() {
        ReservationService reservationService = newReservationService();
        Level cp = levelRepository.findById(UUID.fromString("00000000-0000-0000-0001-000000000001")).orElseThrow();
        Subject math = subjectRepository.findById(UUID.fromString("00000000-0000-0000-0002-000000000001")).orElseThrow();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        saveConfirmedReservation("Léo", "leo@gmail.com", saveAvailability(john, "médiathèque", 25), "leo-parent-cancel-1", "leo-volunteer-cancel-1");
        saveConfirmedReservation("Léo", "leo@gmail.com", saveAvailability(john, "gymnase", 28), "leo-parent-cancel-2", "leo-volunteer-cancel-2");
        Availability freeAvailability = saveAvailability(john, "bibliothèque", 27);

        assertThatThrownBy(() -> reservationService.createPendingReservation(cp.getId(), math.getId(), freeAvailability.getStartAt(), freeAvailability.getLocation().getId(), true, "Léo", " Leo@Gmail.com "))
            .isInstanceOf(TooManyRequestsException.class);
        reservationService.createPendingReservation(cp.getId(), math.getId(), freeAvailability.getStartAt(), freeAvailability.getLocation().getId(), true, "Léa", "lea@gmail.com");

        assertThat(reservationRepository.findAll())
            .extracting(Reservation::getEmail, Reservation::getStatus)
            .containsExactlyInAnyOrder(
                tuple("leo@gmail.com", "CONFIRMED"),
                tuple("leo@gmail.com", "CONFIRMED"),
                tuple("lea@gmail.com", "PENDING")
            );
        assertThat(applicationEvents.stream(ReservationCreatedEvent.class))
            .extracting(ReservationCreatedEvent::email)
            .containsExactly("lea@gmail.com");
    }

    @Test
    public void cancelledReservationsDoNotCountTowardsEmailLimit() {
        ReservationService reservationService = newReservationService();
        Level cp = levelRepository.findById(UUID.fromString("00000000-0000-0000-0001-000000000001")).orElseThrow();
        Subject math = subjectRepository.findById(UUID.fromString("00000000-0000-0000-0002-000000000001")).orElseThrow();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        saveConfirmedReservation("Léo", "leo@gmail.com", saveAvailability(john, "médiathèque", 25), "leo-parent-cancel-1", "leo-volunteer-cancel-1");
        Reservation cancelledReservation = saveConfirmedReservation("Léo", "leo@gmail.com", saveAvailability(john, "gymnase", 28), "leo-parent-cancel-2", "leo-volunteer-cancel-2");
        cancelledReservation.setStatus("CANCELLED");
        Availability freeAvailability = saveAvailability(john, "bibliothèque", 27);

        reservationService.createPendingReservation(cp.getId(), math.getId(), freeAvailability.getStartAt(), freeAvailability.getLocation().getId(), true, "Léo", "leo@gmail.com");

        assertThat(reservationRepository.findAll())
            .extracting(Reservation::getEmail, Reservation::getStatus)
            .containsExactlyInAnyOrder(
                tuple("leo@gmail.com", "CONFIRMED"),
                tuple("leo@gmail.com", "CANCELLED"),
                tuple("leo@gmail.com", "PENDING")
            );
        assertThat(applicationEvents.stream(ReservationCreatedEvent.class))
            .extracting(ReservationCreatedEvent::email)
            .containsExactly("leo@gmail.com");
    }

    @Test
    public void pastReservationsDoNotCountTowardsEmailLimit() {
        ReservationService reservationService = newReservationService();
        Level cp = levelRepository.findById(UUID.fromString("00000000-0000-0000-0001-000000000001")).orElseThrow();
        Subject math = subjectRepository.findById(UUID.fromString("00000000-0000-0000-0002-000000000001")).orElseThrow();
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        Location gymnase = locationRepository.save(new Location("gymnase", "8 avenue jean jaurès", "41000", "Blois", true));
        Availability pastAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 9, 20, 14, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 9, 20, 15, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            gymnase
        ));
        saveConfirmedReservation("Léo", "leo@gmail.com", pastAvailability, "leo-parent-cancel-1", "leo-volunteer-cancel-1");
        saveConfirmedReservation("Léo", "leo@gmail.com", saveAvailability(john, "médiathèque", 25), "leo-parent-cancel-2", "leo-volunteer-cancel-2");
        Availability freeAvailability = saveAvailability(john, "bibliothèque", 27);

        reservationService.createPendingReservation(cp.getId(), math.getId(), freeAvailability.getStartAt(), freeAvailability.getLocation().getId(), true, "Léo", "leo@gmail.com");

        assertThat(reservationRepository.findAll())
            .extracting(reservation -> reservation.getAvailability().getLocation().getName(), Reservation::getStatus)
            .containsExactlyInAnyOrder(
                tuple("gymnase", "CONFIRMED"),
                tuple("médiathèque", "CONFIRMED"),
                tuple("bibliothèque", "PENDING")
            );
        assertThat(applicationEvents.stream(ReservationCreatedEvent.class))
            .extracting(ReservationCreatedEvent::email)
            .containsExactly("leo@gmail.com");
    }


    private ReservationService newReservationService() {
        return new ReservationService(levelRepository, subjectRepository, availabilityRepository, reservationRepository, FIXED_CLOCK, new TokenService(), applicationEventPublisher, MAX_ACTIVE_RESERVATIONS_PER_EMAIL);
    }

    private Availability saveAvailability(Volunteer volunteer, String locationName, int dayOfMonth) {
        Location location = locationRepository.save(new Location(locationName, "3 rue charle de gaule", "41000", "Blois", true));
        return availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, dayOfMonth, 14, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, dayOfMonth, 15, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            volunteer,
            location
        ));
    }

    private Reservation saveConfirmedReservation(String firstName, String email, Availability availability, String parentCancelToken, String volunteerCancelToken) {
        TokenService tokenService = new TokenService();
        Level cp = levelRepository.findById(UUID.fromString("00000000-0000-0000-0001-000000000001")).orElseThrow();
        Subject math = subjectRepository.findById(UUID.fromString("00000000-0000-0000-0002-000000000001")).orElseThrow();
        Reservation reservation = new Reservation(true,
            firstName,
            email,
            FIXED_CLOCK.instant(),
            tokenService.hash(parentCancelToken + "-validation"),
            FIXED_CLOCK.instant().plus(30, ChronoUnit.MINUTES),
            tokenService.hash(parentCancelToken),
            tokenService.hash(volunteerCancelToken),
            availability,
            cp,
            math);
        reservation.setStatus("CONFIRMED");
        return reservationRepository.save(reservation);
    }


}
