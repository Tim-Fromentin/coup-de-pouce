package fr.coupdepouce.back.listeners;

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
}
