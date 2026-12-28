package fr.coupdepouce.back.events;

public record ReservationCancelledEvent(
    String recipientEmail,
    String recipientFirstName,
    String cancelledBy,
    String level,
    String subject,
    String date,
    String locationName
) {
}
