package fr.coupdepouce.back.controllers;

import fr.coupdepouce.back.TestcontainersConfiguration;
import fr.coupdepouce.back.entities.Level;
import fr.coupdepouce.back.entities.Subject;
import fr.coupdepouce.back.entities.Volunteer;
import fr.coupdepouce.back.entities.VolunteerSkill;
import fr.coupdepouce.back.repositories.LevelRepository;
import fr.coupdepouce.back.repositories.SubjectRepository;
import fr.coupdepouce.back.repositories.VolunteerRepository;
import fr.coupdepouce.back.repositories.VolunteerSkillRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class SubjectControllerTest {

    @Autowired
    MockMvcTester mockMvc;

    @Autowired
    LevelRepository levelRepository;

    @Autowired
    VolunteerSkillRepository volunteerSkillRepository;

    @Autowired
    SubjectRepository subjectRepository;

    @Autowired
    VolunteerRepository volunteerRepository;


    @Test
    public void getSubjectsReturnsOnlySubjectsWithAnActiveVolunteer() {
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));
        Volunteer jan = volunteerRepository.save(new Volunteer("jan", "doe", "jan@gmail.com", false));

        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();
        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        Subject english = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000003"))
            .orElseThrow();

        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        volunteerSkillRepository.save(new VolunteerSkill(jan, cp, english));


        assertThat(getSubjects(cp.getId().toString()))
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$[*].name")
            .asArray()
            .containsExactly("Mathématiques");
    }

    @Test
    public void getSubjectsExcludesSubjectsOfOtherLevels() {
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", true));

        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();

        Level ce1 = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000002"))
            .orElseThrow();

        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();

        Subject english = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000003"))
            .orElseThrow();

        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));
        volunteerSkillRepository.save(new VolunteerSkill(john, ce1, english));


        assertThat(getSubjects(cp.getId().toString()))
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$[*].name")
            .asArray()
            .containsExactly("Mathématiques");
    }

    @Test
    public void getSubjectsReturnsAnEmptyListWhenNoVolunteerIsActive() {
        Volunteer john = volunteerRepository.save(new Volunteer("john", "doe", "john@gmail.com", false));

        Level cp = levelRepository
            .findById(UUID.fromString("00000000-0000-0000-0001-000000000001"))
            .orElseThrow();


        Subject math = subjectRepository
            .findById(UUID.fromString("00000000-0000-0000-0002-000000000001"))
            .orElseThrow();


        volunteerSkillRepository.save(new VolunteerSkill(john, cp, math));


        assertThat(getSubjects(cp.getId().toString()))
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$[*].name")
            .asArray()
            .isEmpty();
    }

    @Test
    public void getSubjectsReturns404WhenLevelDoesNotExist() {
        assertThat(getSubjects("99999999-9999-9999-9999-999999999999"))
            .hasStatus(HttpStatus.NOT_FOUND)
            .bodyJson()
            .extractingPath("$.detail")
            .asString()
            .isEqualTo("Aucun niveau n'a été trouvé");
    }

    @Test
    public void getSubjectsReturns400WhenLevelIdIsNotAUuid() {
        assertThat(getSubjects("123"))
            .hasStatus(HttpStatus.BAD_REQUEST);
    }

    private MockMvcTester.MockMvcRequestBuilder getSubjects(String levelId) {
        return mockMvc.get().uri("/api/levels/{levelId}/subjects", levelId);
    }
}
