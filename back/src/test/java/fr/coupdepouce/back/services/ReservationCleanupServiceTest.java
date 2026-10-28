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
        Reservation oldReservation = reservationRepository.save(reservationOn(oldCourse, "Léo", "leo@gmail.com"));
        Reservation recentReservation = reservationRepository.save(reservationOn(recentCourse, "Inès", "ines@gmail.com"));

        int deletedCount = reservationCleanupService.purgeOldReservations();

        assertThat(deletedCount).isEqualTo(1);
        assertThat(reservationRepository.findById(oldReservation.getId())).isEmpty();
        assertThat(reservationRepository.findById(recentReservation.getId())).isPresent();
    }

    private Reservation reservationOn(Availability availability, String firstName, String email) {
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        return new Reservation(true,
            firstName,
            email,
            availability.getStartAt().minus(7, ChronoUnit.DAYS),
            "validation-" + firstName,
            availability.getStartAt().minus(7, ChronoUnit.DAYS).plus(30, ChronoUnit.MINUTES),
            "parent-cancel-" + firstName,
            "volunteer-cancel-" + firstName,
            availability,
            cp,
            math);
    }
}
