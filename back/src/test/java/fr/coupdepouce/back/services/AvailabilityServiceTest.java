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
import static org.assertj.core.api.Assertions.tuple;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class AvailabilityServiceTest {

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
    public void returnsSlotsOfTheParisDayAroundDstChange() {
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


        List<SlotDto> result = availabilityService.getFreeSlots(
            cp.getId(),
            math.getId(),
            LocalDate.of(2026, 10, 25),
            LocalDate.of(2026, 10, 26));

        assertThat(result)
            .extracting(SlotDto::startAt)
            .contains(firstAvailability.getStartAt(), secondAvailability.getStartAt())
            .doesNotContain(thirdAvailability.getStartAt());
    }

    @Test
    public void returnsTheLocationIdOfEachSlot() {
        AvailabilityService availabilityService = new AvailabilityService(
            availabilityRepository, levelRepository, subjectRepository, FIXED_CLOCK);

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));
        Location library = locationRepository.save(new Location("bibliothèque", "1 place de la mairie", "41000", "Blois", true));
        Location townHall = locationRepository.save(new Location("mairie", "2 place de la mairie", "41000", "Blois", true));

        Availability mediathequeAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 20, 10, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 20, 11, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Availability libraryAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 20, 14, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 20, 15, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            library
        ));

        availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 21, 10, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 21, 11, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            townHall
        ));

        List<SlotDto> result = availabilityService.getFreeSlots(
            cp.getId(),
            math.getId(),
            LocalDate.of(2026, 10, 20),
            LocalDate.of(2026, 10, 21));

        assertThat(result)
            .extracting(SlotDto::startAt, slot -> slot.location().id())
            .containsExactlyInAnyOrder(
                tuple(mediathequeAvailability.getStartAt(), mediatheque.getId()),
                tuple(libraryAvailability.getStartAt(), library.getId()));
    }

    @Test
    public void excludesSlotsOfTheEndDay() {
        AvailabilityService availabilityService = new AvailabilityService(
            availabilityRepository, levelRepository, subjectRepository, FIXED_CLOCK);

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        Availability dayBeforeEndAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 21, 23, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 22, 0, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Availability endDayAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 22, 0, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 22, 1, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        List<SlotDto> result = availabilityService.getFreeSlots(
            cp.getId(),
            math.getId(),
            LocalDate.of(2026, 10, 21),
            LocalDate.of(2026, 10, 22));

        assertThat(result)
            .extracting(SlotDto::startAt)
            .containsExactly(dayBeforeEndAvailability.getStartAt())
            .doesNotContain(endDayAvailability.getStartAt());
    }

    @Test
    public void excludesSlotsOfInactiveVolunteers(){
        AvailabilityService availabilityService = new AvailabilityService(
            availabilityRepository, levelRepository, subjectRepository, FIXED_CLOCK);

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Volunteer jan = volunteerRepository.save(new Volunteer("jan", "doe", "jan@gmail.com", false));
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        volunteerSkillRepository.save(new VolunteerSkill(jan, cp, math));
        Availability johnAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 21, 23, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 22, 0, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Availability janAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 21, 14, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 21, 15, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            jan,
            mediatheque
        ));

        List<SlotDto> result = availabilityService.getFreeSlots(
            cp.getId(),
            math.getId(),
            LocalDate.of(2026, 10, 21),
            LocalDate.of(2026, 10, 22));

        assertThat(result)
            .extracting(SlotDto::startAt)
            .containsExactly(johnAvailability.getStartAt())
            .doesNotContain(janAvailability.getStartAt());
    }

    @Test
    public void excludesSlotsOfOtherLevelsAndSubjects() {
        AvailabilityService availabilityService = new AvailabilityService(
            availabilityRepository, levelRepository, subjectRepository, FIXED_CLOCK);

        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Volunteer jan = volunteerRepository.save(new Volunteer("jan", "doe", "jan@gmail.com", true));
        Volunteer jack = volunteerRepository.save(new Volunteer("jack", "doe", "jack@gmail.com", true));
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Level ce1 = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000002"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        Subject french = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000002"))
            .orElseThrow();

        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        volunteerSkillRepository.save(new VolunteerSkill(jan, ce1, math));
        volunteerSkillRepository.save(new VolunteerSkill(jack, cp, french));
        Location mediatheque = locationRepository.save(new Location("médiathèque", "3 rue charle de gaule", "41000", "Blois", true));

        Availability matchingAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 21, 10, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 21, 11, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            john,
            mediatheque
        ));

        Availability otherLevelAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 21, 14, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 21, 15, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            jan,
            mediatheque
        ));

        Availability otherSubjectAvailability = availabilityRepository.save(new Availability(
            ZonedDateTime.of(2026, 10, 21, 16, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            ZonedDateTime.of(2026, 10, 21, 17, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant(),
            jack,
            mediatheque
        ));

        List<SlotDto> result = availabilityService.getFreeSlots(
            cp.getId(),
            math.getId(),
            LocalDate.of(2026, 10, 21),
            LocalDate.of(2026, 10, 22));

        assertThat(result)
            .extracting(SlotDto::startAt)
            .containsExactly(matchingAvailability.getStartAt())
            .doesNotContain(otherLevelAvailability.getStartAt(), otherSubjectAvailability.getStartAt());
    }

}
