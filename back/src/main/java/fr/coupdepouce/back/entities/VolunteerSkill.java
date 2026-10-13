package fr.coupdepouce.back.entities;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;

@Entity
public class VolunteerSkill {
    @EmbeddedId
    private VolunteerSkillId id = new VolunteerSkillId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("volunteerId")
    @JoinColumn(name = "volunteer_id")
    private Volunteer volunteer;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("levelId")
    @JoinColumn(name = "level_id")
    private Level level;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("subjectId")
    @JoinColumn(name = "subject_id")
    private Subject subject;

    public VolunteerSkillId getId() {
        return id;
    }

    public Volunteer getVolunteer() {
        return volunteer;
    }

    public Level getLevel() {
        return level;
    }

    public Subject getSubject() {
        return subject;
    }

    protected VolunteerSkill() {
    }

    public VolunteerSkill(Volunteer volunteer, Level level, Subject subject) {
        this.volunteer = volunteer;
        this.level = level;
        this.subject = subject;
    }
}
