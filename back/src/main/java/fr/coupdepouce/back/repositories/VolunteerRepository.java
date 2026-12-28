package fr.coupdepouce.back.repositories;

import fr.coupdepouce.back.entities.Volunteer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VolunteerRepository extends JpaRepository<Volunteer, UUID> {
}
