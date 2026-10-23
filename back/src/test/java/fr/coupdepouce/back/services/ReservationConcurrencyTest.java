package fr.coupdepouce.back.services;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.entities.*;
import fr.coupdepouce.back.exceptions.ConflictException;
import fr.coupdepouce.back.repositories.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class ReservationConcurrencyTest {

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
    VolunteerSkillRepository volunteerSkillRepository;

    @Autowired
    ReservationService reservationService;



    @Test
    public void simultaneousReservationsGiveOneSuccessAndOneConflict() throws Exception{

        Instant startAt = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MINUTES);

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
            startAt,
            startAt.plus(1, ChronoUnit.HOURS),
            john,
            mediatheque
        ));


        CountDownLatch startSignal = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Future<String> leoResult = executor.submit(reservationAttempt(startSignal, cp, math, availability, "Léo", "leo@gmail.com"));
        Future<String> leaResult = executor.submit(reservationAttempt(startSignal, cp, math, availability, "Léa", "lea@gmail.com"));

        startSignal.countDown();

        List<String> results = List.of(leoResult.get(), leaResult.get());
        executor.shutdown();

        assertThat(results).containsExactlyInAnyOrder("OK", "CONFLICT");
        assertThat(reservationRepository.findAll()).hasSize(1);
    }

    @AfterEach
    void cleanUp() {
        reservationRepository.deleteAll();
        availabilityRepository.deleteAll();
        volunteerSkillRepository.deleteAll();
        volunteerRepository.deleteAll();
        locationRepository.deleteAll();
    }

    private Callable<String> reservationAttempt(CountDownLatch startSignal, Level level, Subject subject,
                                     Availability availability, String firstName, String email) {
        return () -> {
            startSignal.await();
            try {
                reservationService.createPendingReservation(level.getId(), subject.getId(), availability.getStartAt(),
                    availability.getLocation().getId(), true, firstName, email);
                return "OK";
            } catch (ConflictException e) {
                return "CONFLICT";
            }
        };
    }
}
