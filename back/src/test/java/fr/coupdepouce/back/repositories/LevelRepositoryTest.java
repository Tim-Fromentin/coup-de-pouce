package fr.coupdepouce.back.repositories;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.entities.Level;
import fr.coupdepouce.back.entities.Subject;
import fr.coupdepouce.back.entities.Volunteer;
import fr.coupdepouce.back.entities.VolunteerSkill;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class LevelRepositoryTest {

    @Autowired
    SubjectRepository subjectRepository;

    @Autowired
    VolunteerRepository volunteerRepository;

    @Autowired
    LevelRepository levelRepository;

    @Autowired
    VolunteerSkillRepository volunteerSkillRepository;

    @Test
    public void findLevelsWithActiveVolunteer_keepsOnlyLevelsTaughtByAnActiveVolunteer() {
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Level ce1 = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000002"))
            .orElseThrow();

        Level ce2 = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000003"))
            .orElseThrow();

        Level cm1 = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000004"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        Subject french = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000002"))
            .orElseThrow();

        Volunteer inactiveVolunteer = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", false));
        Volunteer activeVolunteer = volunteerRepository.save(new Volunteer("jane", "doe", "jane@gmail.com", true));

        volunteerSkillRepository.save(new VolunteerSkill(activeVolunteer, cm1, math));
        volunteerSkillRepository.save(new VolunteerSkill(activeVolunteer, ce1, math));
        volunteerSkillRepository.save(new VolunteerSkill(activeVolunteer, ce1, french));
        volunteerSkillRepository.save(new VolunteerSkill(inactiveVolunteer, cp, math));

        List<Level> result = levelRepository.findLevelsWithActiveVolunteer();

        assertThat(result).containsExactly(ce1, cm1).doesNotContain(cp, ce2);
    }
}
