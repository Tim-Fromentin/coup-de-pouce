package fr.coupdepouce.back.events;

public record ReservationConfirmedEvent(
    String parentEmail,
    String studentFirstName,
    String parentCancelToken,

    String volunteerEmail,
    String volunteerFirstName,
    String volunteerCancelToken,

    String level,
    String subject,
    String date,
    String locationName,
    String locationAddress
) {
}
