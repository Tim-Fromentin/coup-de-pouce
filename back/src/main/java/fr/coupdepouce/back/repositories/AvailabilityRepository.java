package fr.coupdepouce.back.repositories;

import fr.coupdepouce.back.entities.Availability;
import fr.coupdepouce.back.entities.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;


public interface AvailabilityRepository extends JpaRepository<Availability, UUID> {
    @Query("select a from Availability a inner join VolunteerSkill vk on vk.volunteer = a.volunteer where a.active = true and a.volunteer.active = true " +
        "and vk.level.id = :levelId and vk.subject.id = :subjectId")
    List<Availability> findAvailability(@Param("levelId") UUID levelId, @Param("subjectId") UUID subjectId);
}
