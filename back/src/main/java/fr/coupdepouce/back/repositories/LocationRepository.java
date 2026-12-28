package fr.coupdepouce.back.repositories;

import fr.coupdepouce.back.entities.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {
}
