package fr.coupdepouce.back.dto;

import java.time.Instant;

public record SlotDto(LocationDto location, Instant startAt, Instant endAt ) {
}
