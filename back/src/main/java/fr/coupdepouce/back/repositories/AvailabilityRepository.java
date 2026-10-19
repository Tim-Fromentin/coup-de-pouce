package fr.coupdepouce.back.repositories;

import fr.coupdepouce.back.entities.Availability;
import fr.coupdepouce.back.entities.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


public interface AvailabilityRepository extends JpaRepository<Availability, UUID> {
    @Query("select a from Availability a inner join VolunteerSkill vk on vk.volunteer = a.volunteer " +
        "where a.active = true and a.volunteer.active = true " +
        "and vk.level.id = :levelId and vk.subject.id = :subjectId and a.startAt >= :periodStart and a.startAt < :periodEnd and a.startAt > :now " +
        "and not exists (select r from Reservation r where r.availability.id = a.id and " +
        "(r.status = 'CONFIRMED' or (r.status = 'PENDING' and r.validationExpiresAt > :now) ) ) ")
    List<Availability> findAvailability(@Param("levelId") UUID levelId, @Param("subjectId") UUID subjectId, @Param("periodStart")
    Instant periodStart, @Param("periodEnd") Instant periodEnd, @Param("now") Instant now);
}
