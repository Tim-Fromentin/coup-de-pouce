package fr.coupdepouce.back.events;

public record ReservationCreatedEvent(String email, String validationToken) {
}
