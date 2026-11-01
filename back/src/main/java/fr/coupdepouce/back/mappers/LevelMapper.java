package fr.coupdepouce.back.mappers;

import fr.coupdepouce.back.dto.LevelDto;
import fr.coupdepouce.back.entities.Level;

public class LevelMapper {
    public static LevelDto mapToDto (Level level){
        return new LevelDto(
            level.getId(),
            level.getName(),
            level.getCycle()
        );
    }
}
