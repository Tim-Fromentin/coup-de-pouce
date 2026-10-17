package fr.coupdepouce.back.mappers;


import fr.coupdepouce.back.dto.SubjectDto;
import fr.coupdepouce.back.entities.Subject;

public class SubjectMapper {
    public static SubjectDto mapToDto (Subject subject){
        return new SubjectDto(
            subject.getId(),
            subject.getName()
        );
    }
}
