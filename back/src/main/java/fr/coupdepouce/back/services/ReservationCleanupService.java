package fr.coupdepouce.back.services;

import fr.coupdepouce.back.repositories.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

@Service
public class ReservationCleanupService {

    private static final Logger logger = LoggerFactory.getLogger(ReservationCleanupService.class);
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    private final Clock clock;

    private final ReservationRepository reservationRepository;

    private final int retentionMonths;

    public ReservationCleanupService(Clock clock, ReservationRepository reservationRepository,
                                     @Value("${app.retention.reservation-months}") int retentionMonths) {
        this.clock = clock;
        this.reservationRepository = reservationRepository;
        this.retentionMonths = retentionMonths;
    }

    @Transactional(readOnly = false)
    public int expireAllPendingReservations() {
        int expiredCount = reservationRepository.expireAllPendingReservations(clock.instant());
        logger.info("{} réservation(s) en attente expirée(s)", expiredCount);
        return expiredCount;
    }

    @Transactional(readOnly = false)
    public int purgeOldReservations() {
        Instant cutoff = clock.instant()
            .atZone(PARIS)
            .minusMonths(retentionMonths)
            .toInstant();
        int deletedCount = reservationRepository.deleteReservationsWithCourseBefore(cutoff);
        logger.info("{} réservation(s) dont le cours date de plus de {} mois supprimée(s)", deletedCount, retentionMonths);
        return deletedCount;
    }
}
