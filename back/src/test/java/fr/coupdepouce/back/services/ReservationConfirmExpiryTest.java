package fr.coupdepouce.back.services;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.entities.*;
import fr.coupdepouce.back.exceptions.ConflictException;
import fr.coupdepouce.back.exceptions.ExpiredException;
import fr.coupdepouce.back.repositories.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class ReservationConfirmExpiryTest {

    @MockitoBean
    EmailService emailService;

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
    ReservationService reservationService;

    @Autowired
    TokenService tokenService;


    @Test
    public void expiredLinkMarksReservationExpired() {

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
            Instant.now(),
            tokenHash,
            Instant.now().minus(1, ChronoUnit.MINUTES),
            "FIeiokwslc$6",
            "efeolw5&",
            availability,
            cp,
            math);
        reservationRepository.save(reservation);



        assertThatThrownBy(() -> reservationService.confirmReservation(token)).isInstanceOf(ExpiredException.class);
        Optional<Reservation> leoReservation = reservationRepository.findById(reservation.getId());

        assertThat(leoReservation.get().getStatus()).isEqualTo("EXPIRED");
    }

    @AfterEach
    void cleanUp() {
        reservationRepository.deleteAll();
        availabilityRepository.deleteAll();
        volunteerRepository.deleteAll();
        locationRepository.deleteAll();
    }


}
