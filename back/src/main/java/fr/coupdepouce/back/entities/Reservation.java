package fr.coupdepouce.back.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String status = "PENDING";
    private boolean isAdult;
    private String firstName;
    private String email;
    private Instant consentAt;
    private String validationTokenHash;
    private Instant validationExpiresAt;
    private String parentCancelTokenHash;
    private String volunteerCancelTokenHash;
    private Instant createdAt;
    private Instant confirmedAt;
    private Instant cancelledAt;
    private String cancelledBy;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "availability_id")
    private Availability availability;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id")
    private Level level;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    private Subject subject;



    @PrePersist
    void onCreate(){
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public boolean isAdult() {
        return isAdult;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getEmail() {
        return email;
    }

    public Instant getConsentAt() {
        return consentAt;
    }

    public String getValidationTokenHash() {
        return validationTokenHash;
    }

    public Instant getValidationExpiresAt() {
        return validationExpiresAt;
    }

    public String getParentCancelTokenHash() {
        return parentCancelTokenHash;
    }

    public String getVolunteerCancelTokenHash() {
        return volunteerCancelTokenHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public String getCancelledBy() {
        return cancelledBy;
    }

    public Availability getAvailability() {
        return availability;
    }

    public Level getLevel() {
        return level;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setParentCancelTokenHash(String parentCancelTokenHash) {
        this.parentCancelTokenHash = parentCancelTokenHash;
    }

    public void setVolunteerCancelTokenHash(String volunteerCancelTokenHash) {
        this.volunteerCancelTokenHash = volunteerCancelTokenHash;
    }

    public void setConfirmedAt(Instant confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public void setCancelledAt(Instant cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public void setCancelledBy(String cancelledBy) {
        this.cancelledBy = cancelledBy;
    }

    protected Reservation(){}
    public Reservation( boolean isAdult, String firstName, String email, Instant consentAt, String validationTokenHash, Instant validationExpiresAt, String parentCancelTokenHash, String volunteerCancelTokenHash, Availability availability, Level level, Subject subject) {
        this.isAdult = isAdult;
        this.firstName = firstName;
        this.email = email;
        this.consentAt = consentAt;
        this.validationTokenHash = validationTokenHash;
        this.validationExpiresAt = validationExpiresAt;
        this.parentCancelTokenHash = parentCancelTokenHash;
        this.volunteerCancelTokenHash = volunteerCancelTokenHash;
        this.availability = availability;
        this.level = level;
        this.subject = subject;
    }
}
