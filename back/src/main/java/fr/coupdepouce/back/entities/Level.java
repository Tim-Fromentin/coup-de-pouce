package fr.coupdepouce.back.entities;


import jakarta.persistence.*;

import java.util.UUID;


@Entity
public class Level {

    public enum Cycle {
        PRIMAIRE,
        COLLEGE,
        LYCEE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String name;
    private int displayOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "cycle", nullable = false)
    private Cycle cycle;

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public Cycle getCycle() {
        return cycle;
    }

    protected Level() {

    }
}
