package fr.coupdepouce.back.services;

import fr.coupdepouce.back.repositories.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class ReservationCleanupService {

    private static final Logger logger = LoggerFactory.getLogger(ReservationCleanupService.class);

    private final Clock clock;

    private final ReservationRepository reservationRepository;

    public ReservationCleanupService(Clock clock, ReservationRepository reservationRepository) {
        this.clock = clock;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = false)
    public int expireAllPendingReservations() {
        int expiredCount = reservationRepository.expireAllPendingReservations(clock.instant());
        logger.info("{} réservation(s) en attente expirée(s)", expiredCount);
        return expiredCount;
    }
}
