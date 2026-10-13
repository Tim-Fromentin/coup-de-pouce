package fr.coupdepouce.back.entities;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class VolunteerSkillId implements Serializable {
    private UUID volunteerId;
    private UUID levelId;
    private UUID subjectId;

    protected VolunteerSkillId(){}

    public VolunteerSkillId(UUID volunteerId, UUID levelId, UUID subjectId){
        this.volunteerId = volunteerId;
        this.levelId = levelId;
        this.subjectId = subjectId;
    }

    public UUID getVolunteerId() {
        return volunteerId;
    }

    public UUID getLevelId() {
        return levelId;
    }

    public UUID getSubjectId() {
        return subjectId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        VolunteerSkillId that = (VolunteerSkillId) o;
        return Objects.equals(volunteerId, that.volunteerId) && Objects.equals(levelId, that.levelId) && Objects.equals(subjectId, that.subjectId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(volunteerId, levelId, subjectId);
    }


}
