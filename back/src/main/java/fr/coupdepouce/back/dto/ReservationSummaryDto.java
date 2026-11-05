package fr.coupdepouce.back.dto;

import java.time.Instant;

public record ReservationSummaryDto(String level, String subject, Instant startAt, LocationDto location) {
}
