package fr.coupdepouce.back.dto;

import fr.coupdepouce.back.entities.Reservation;

public record CancelTokenMatch(Reservation reservation, String cancelledBy) {
}
