package fr.coupdepouce.back.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfirmReservationRequest(@NotBlank String token) {
}
