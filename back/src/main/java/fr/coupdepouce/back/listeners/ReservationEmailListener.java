package fr.coupdepouce.back.listeners;

import fr.coupdepouce.back.events.ReservationCancelledEvent;
import fr.coupdepouce.back.events.ReservationConfirmedEvent;
import fr.coupdepouce.back.events.ReservationCreatedEvent;
import fr.coupdepouce.back.services.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ReservationEmailListener {

    private static final Logger logger = LoggerFactory.getLogger(ReservationEmailListener.class);
    private final EmailService emailService;

    public ReservationEmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @TransactionalEventListener
    @Async
    public void onReservationCreated(ReservationCreatedEvent event) {
        logger.info("Réservation créée : envoi de l'email de validation");
        emailService.sendValidationEmail(event.email(), event.validationToken());
    }

    @TransactionalEventListener
    @Async
    public void onReservationConfirmed(ReservationConfirmedEvent event) {
        emailService.sendParentConfirmationEmail(event.parentEmail(),
            event.parentCancelToken(),
            event.studentFirstName(),
            event.level(),
            event.subject(),
            event.date(),
            event.locationName(),
            event.locationAddress());
        emailService.sendVolunteerConfirmationEmail(event.volunteerEmail(),
            event.volunteerCancelToken(),
            event.volunteerFirstName(),
            event.studentFirstName(),
            event.level(),
            event.subject(),
            event.date(),
            event.locationName(),
            event.locationAddress());
    }

    @TransactionalEventListener
    @Async
    public void onReservationCancelled(ReservationCancelledEvent event) {
        emailService.sendCancellationEmail(
            event.recipientEmail(),
            event.recipientFirstName(),
            event.cancelledBy(),
            event.level(),
            event.subject(),
            event.date(),
            event.locationName()
        );
    }
}
