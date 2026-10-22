package fr.coupdepouce.back.listeners;

import fr.coupdepouce.back.events.ReservationCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ReservationEmailListener {

    private static final Logger logger = LoggerFactory.getLogger(ReservationEmailListener.class);

    @TransactionalEventListener
    @Async
    public void sendValidationEmail(ReservationCreatedEvent createdEvent){
        logger.info("Réservation créée, email de validation à envoyer à {}", createdEvent.email());
    }
}
