package fr.coupdepouce.back.dto;

import fr.coupdepouce.back.entities.Level;

import java.util.UUID;

public record LevelDto(UUID id, String name, Level.Cycle cycle) {
}
