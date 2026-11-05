package fr.coupdepouce.back.dto;

import jakarta.validation.constraints.NotBlank;

public record CancelReservationRequest(@NotBlank String token) {
}
