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
public class SubjectRepositoryTest {

    @Autowired
    SubjectRepository subjectRepository;

    @Autowired
    VolunteerRepository volunteerRepository;

    @Autowired
    LevelRepository levelRepository;

    @Autowired
    VolunteerSkillRepository volunteerSkillRepository;


    @Test
    public void findSubjectByLevelId_excludesInactiveVolunteers() {
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        Subject french = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000002"))
            .orElseThrow();

        Volunteer inactiveVolunteer = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", false));
        Volunteer activeVolunteer = volunteerRepository.save(new Volunteer("jane", "doe", "jane@gmail.com", true));

        VolunteerSkill inactiveSkill = new VolunteerSkill(inactiveVolunteer, cp, math);
        VolunteerSkill activeSkill = new VolunteerSkill(activeVolunteer, cp, french);
        volunteerSkillRepository.save(inactiveSkill);
        volunteerSkillRepository.save(activeSkill);

        List<Subject> result = subjectRepository.findSubjectByLevelId(cp.getId());

        assertThat(result).doesNotContain(math).contains(french);
    }

    @Test
    public void findSubjectByLevelId_returnsNoDuplicates() {
        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        Volunteer jane = volunteerRepository.save(new Volunteer("jane", "doe", "jane@gmail.com", true));
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));

        VolunteerSkill janeSkill = new VolunteerSkill(jane, cp, math);
        VolunteerSkill johnSkill = new VolunteerSkill(john, cp, math);

        volunteerSkillRepository.save(janeSkill);
        volunteerSkillRepository.save(johnSkill);

        List<Subject> result = subjectRepository.findSubjectByLevelId(cp.getId());

        assertThat(result).containsOnlyOnce(math);
    }
}
