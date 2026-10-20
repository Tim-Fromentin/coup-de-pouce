package fr.coupdepouce.back.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
public class Availability {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private Instant startAt;
    private Instant endAt;
    private boolean active = true;
    private Instant createdAt;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volunteer_id")
    private Volunteer volunteer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;


    @PrePersist
    void onCreate(){
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Instant getStartAt() {
        return startAt;
    }

    public Instant getEndAt() {
        return endAt;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Volunteer getVolunteer() {
        return volunteer;
    }

    public Location getLocation() {
        return location;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    protected Availability(){}

    public Availability(Instant startAt, Instant endAt, Volunteer volunteer, Location location) {
        this.startAt = startAt;
        this.endAt = endAt;
        this.volunteer = volunteer;
        this.location = location;
    }
}
