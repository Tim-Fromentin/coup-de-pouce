package fr.coupdepouce.back.services;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.dto.SlotDto;
import fr.coupdepouce.back.entities.*;
import fr.coupdepouce.back.repositories.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class AvailabilityServiceTest {

    // « Maintenant » figé au 1er octobre 2026 : les créneaux de fin octobre restent à venir quel que soit le jour du test
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-10-01T00:00:00Z"), ZoneOffset.UTC);

    @Autowired
    AvailabilityRepository availabilityRepository;

    @Autowired
    VolunteerSkillRepository volunteerSkillRepository;

    @Autowired
    VolunteerRepository volunteerRepository;

    @Autowired
    LocationRepository locationRepository;

    @Autowired
    LevelRepository levelRepository;

    @Autowired
    SubjectRepository subjectRepository;

    @Test
    public void testChangeDate() {
        AvailabilityService availabilityService = new AvailabilityService(
            availabilityRepository, levelRepository, subjectRepository, FIXED_CLOCK);

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        VolunteerSkill johnSkill = volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));
        Availability firstAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 25, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 25, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Availability secondAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 25, 23, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 26, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Availability thirdAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 26, 0, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 26, 1, 30, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));


        List<SlotDto> result = availabilityService.getAvailability(
            cp.getId(),
            math.getId(),
            LocalDate.of(2026, 10, 25),
            LocalDate.of(2026, 10, 25));

        assertThat(result)
            .extracting(SlotDto::startAt)
            .contains(firstAvailability.getStartAt(), secondAvailability.getStartAt())
            .doesNotContain(thirdAvailability.getStartAt());
    }

}
