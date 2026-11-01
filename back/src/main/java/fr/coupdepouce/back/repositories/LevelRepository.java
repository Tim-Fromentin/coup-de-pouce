package fr.coupdepouce.back.repositories;


import fr.coupdepouce.back.entities.Level;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;


public interface LevelRepository extends JpaRepository<Level, UUID> {
    List<Level> findAllByOrderByDisplayOrderAsc();

    @Query("select l from Level l where exists (select vs from VolunteerSkill vs" +
        " where vs.level.id = l.id and vs.volunteer.active = true) order by l.displayOrder")
    List<Level> findLevelsWithActiveVolunteer();
}
