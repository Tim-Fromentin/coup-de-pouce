package fr.coupdepouce.back.jobs;

import fr.coupdepouce.back.services.ReservationCleanupService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationJobs {

    private final ReservationCleanupService reservationCleanupService;

    public ReservationJobs(ReservationCleanupService reservationCleanupService) {
        this.reservationCleanupService = reservationCleanupService;
    }

    @Scheduled(fixedDelayString = "${app.jobs.pending-reservation-expiration-delay}")
    public void expirePendingReservations() {
        reservationCleanupService.expireAllPendingReservations();
    }

    @Scheduled(cron = "${app.jobs.reservation-purge-cron}", zone = "Europe/Paris")
    public void purgeOldReservations() {
        reservationCleanupService.purgeOldReservations();
    }
}
