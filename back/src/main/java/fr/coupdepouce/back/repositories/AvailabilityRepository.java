package fr.coupdepouce.back.repositories;

import fr.coupdepouce.back.entities.Availability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;


public interface AvailabilityRepository extends JpaRepository<Availability, UUID> {

}
