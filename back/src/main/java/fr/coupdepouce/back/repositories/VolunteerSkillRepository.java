package fr.coupdepouce.back.repositories;

import fr.coupdepouce.back.entities.VolunteerSkill;
import fr.coupdepouce.back.entities.VolunteerSkillId;
import org.springframework.data.jpa.repository.JpaRepository;


public interface VolunteerSkillRepository extends JpaRepository<VolunteerSkill, VolunteerSkillId> {
}
