package fr.coupdepouce.back.repositories;

import fr.coupdepouce.back.entities.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    @Modifying(clearAutomatically = true)
    @Query("update Reservation r set r.status = 'EXPIRED' " +
        "where r.status = 'PENDING' and r.validationExpiresAt <= :now and r.availability.id = :availabilityId")
    int expirePendingReservations(@Param("availabilityId") UUID availabilityId, @Param("now") Instant now);

    @Modifying(clearAutomatically = true)
    @Query("update Reservation r set r.status = 'EXPIRED' " +
        "where r.status = 'PENDING' and r.validationExpiresAt <= :now")
    int expireAllPendingReservations(@Param("now") Instant now);

    @Modifying(clearAutomatically = true)
    @Query("delete from Reservation r " +
        "where r.availability.id in (select a.id from Availability a where a.startAt < :cutoff)")
    int deleteReservationsWithCourseBefore(@Param("cutoff") Instant cutoff);

    @Query("select count(*) from Reservation r where r.email = :email " +
        "and r.status in ('PENDING', 'CONFIRMED') and r.availability.startAt > :now")
    long countActiveByEmail(@Param("email") String email, @Param("now") Instant now);

    Optional<Reservation> findByValidationTokenHash(String tokenHash);

    Optional<Reservation> findByParentCancelTokenHash(String tokenHash);
    Optional<Reservation> findByVolunteerCancelTokenHash(String tokenHash);
}
