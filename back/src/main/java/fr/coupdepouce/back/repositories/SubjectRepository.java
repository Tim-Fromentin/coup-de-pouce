package fr.coupdepouce.back.repositories;

import fr.coupdepouce.back.entities.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SubjectRepository extends JpaRepository<Subject, UUID> {
    @Query("select distinct vs.subject from VolunteerSkill vs where vs.level.id = :levelId and vs.volunteer.active = true")
    List<Subject> findSubjectByLevelId(@Param("levelId") UUID levelId);
}

