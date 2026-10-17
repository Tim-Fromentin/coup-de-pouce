package fr.coupdepouce.back.repositories;


import fr.coupdepouce.back.entities.Level;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;


public interface LevelRepository extends JpaRepository<Level, UUID> {
    List<Level> findAllByOrderByDisplayOrderAsc();
}
