package fr.coupdepouce.back.dto;

import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.UUID;

public record CreateReservationRequest(@NotNull UUID levelId,
                                       @NotNull UUID subjectId,
                                       @NotNull Instant startAt,
                                       @NotNull UUID locationId,
                                       @NotNull Boolean isAdult,
                                       @NotBlank String firstName,
                                       @Email @NotBlank String email,
                                       @AssertTrue boolean consent
) {

}
