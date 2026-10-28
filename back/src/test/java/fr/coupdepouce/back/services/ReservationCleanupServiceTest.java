package fr.coupdepouce.back.services;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.entities.*;
import fr.coupdepouce.back.repositories.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class ReservationCleanupServiceTest {

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final Clock FIXED_CLOCK = Clock.fixed(
        ZonedDateTime.of(2026, 10, 15, 12, 0, 0, 0, PARIS).toInstant(), PARIS);
    private static final Instant NOW = FIXED_CLOCK.instant();
    private static final Instant PURGE_CUTOFF = ZonedDateTime.of(2026, 7, 15, 12, 0, 0, 0, PARIS).toInstant();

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

    @Test
    public void purgeDeletesReservationsWhoseCourseIsOlderThanThreeMonths() {
        ReservationCleanupService reservationCleanupService = new ReservationCleanupService(FIXED_CLOCK, reservationRepository, 3);

        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability oldCourse = availabilityRepository.save(new Availability(
            PURGE_CUTOFF.minus(1, ChronoUnit.MINUTES),
            PURGE_CUTOFF.plus(59, ChronoUnit.MINUTES),
            john,
            mediatheque
        ));
        Availability recentCourse = availabilityRepository.save(new Availability(
            PURGE_CUTOFF.plus(1, ChronoUnit.MINUTES),
            PURGE_CUTOFF.plus(61, ChronoUnit.MINUTES),
            john,
            mediatheque
        ));
        Reservation oldReservation = reservationRepository.save(reservationOn(oldCourse, "Léo", "leo@gmail.com", oldCourse.getStartAt().minus(7, ChronoUnit.DAYS)));
        Reservation recentReservation = reservationRepository.save(reservationOn(recentCourse, "Inès", "ines@gmail.com", recentCourse.getStartAt().minus(7, ChronoUnit.DAYS)));

        int deletedCount = reservationCleanupService.purgeOldReservations();

        assertThat(deletedCount).isEqualTo(1);
        assertThat(reservationRepository.findById(oldReservation.getId())).isEmpty();
        assertThat(reservationRepository.findById(recentReservation.getId())).isPresent();
    }

    @Test
    public void expireMarksOnlyReservationsWithOverdueLinkAsExpired() {
        ReservationCleanupService reservationCleanupService = new ReservationCleanupService(FIXED_CLOCK, reservationRepository, 3);

        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Availability firstCourse = availabilityRepository.save(new Availability(
            NOW.plus(7, ChronoUnit.DAYS),
            NOW.plus(7, ChronoUnit.DAYS).plus(1, ChronoUnit.HOURS),
            john,
            mediatheque
        ));
        Availability secondCourse = availabilityRepository.save(new Availability(
            NOW.plus(8, ChronoUnit.DAYS),
            NOW.plus(8, ChronoUnit.DAYS).plus(1, ChronoUnit.HOURS),
            john,
            mediatheque
        ));
        Reservation overdueReservation = reservationRepository.save(
            reservationOn(firstCourse, "Léo", "leo@gmail.com", NOW.minus(1, ChronoUnit.MINUTES)));
        Reservation validReservation = reservationRepository.save(
            reservationOn(secondCourse, "Inès", "ines@gmail.com", NOW.plus(1, ChronoUnit.MINUTES)));

        int expiredCount = reservationCleanupService.expireAllPendingReservations();

        assertThat(expiredCount).isEqualTo(1);
        assertThat(reservationRepository.findById(overdueReservation.getId()).orElseThrow().getStatus())
            .isEqualTo("EXPIRED");
        assertThat(reservationRepository.findById(validReservation.getId()).orElseThrow().getStatus())
            .isEqualTo("PENDING");
    }

    private Reservation reservationOn(Availability availability, String firstName, String email, Instant validationExpiresAt) {
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        return new Reservation(true,
            firstName,
            email,
            validationExpiresAt.minus(30, ChronoUnit.MINUTES),
            "validation-" + firstName,
            validationExpiresAt,
            "parent-cancel-" + firstName,
            "volunteer-cancel-" + firstName,
            availability,
            cp,
            math);
    }
}
