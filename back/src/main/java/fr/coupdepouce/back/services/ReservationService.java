package fr.coupdepouce.back.services;


import fr.coupdepouce.back.entities.Availability;
import fr.coupdepouce.back.entities.Level;
import fr.coupdepouce.back.entities.Reservation;
import fr.coupdepouce.back.entities.Subject;
import fr.coupdepouce.back.events.ReservationCreatedEvent;
import fr.coupdepouce.back.exceptions.ConflictException;
import fr.coupdepouce.back.exceptions.ExpiredException;
import fr.coupdepouce.back.exceptions.NotFoundException;
import fr.coupdepouce.back.repositories.AvailabilityRepository;
import fr.coupdepouce.back.repositories.LevelRepository;
import fr.coupdepouce.back.repositories.ReservationRepository;
import fr.coupdepouce.back.repositories.SubjectRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class ReservationService {
    private final LevelRepository levelRepository;
    private final SubjectRepository subjectRepository;
    private final AvailabilityRepository availabilityRepository;
    private final ReservationRepository reservationRepository;
    private final Clock clock;
    private final TokenService tokenService;
    private final ApplicationEventPublisher applicationEventPublisher;

    public ReservationService(LevelRepository levelRepository, SubjectRepository subjectRepository, AvailabilityRepository availabilityRepository, ReservationRepository reservationRepository, Clock clock, TokenService tokenService, ApplicationEventPublisher applicationEventPublisher) {
        this.levelRepository = levelRepository;
        this.subjectRepository = subjectRepository;
        this.availabilityRepository = availabilityRepository;
        this.reservationRepository = reservationRepository;
        this.clock = clock;
        this.tokenService = tokenService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional(readOnly = false)
    public void createPendingReservation(UUID levelId,
                        UUID subjectId,
                        Instant startAt,
                        UUID locationId,
                        boolean isAdult,
                        String firstName,
                        String email
    ){

        Instant now = Instant.now(clock);
        Instant consentAt = Instant.now(clock);
        Instant validationExpiresAt = now.plus(Duration.of(30, ChronoUnit.MINUTES));

        String validationToken = tokenService.createToken();
        String parentCancelToken = tokenService.createToken();
        String volunteerCancelToken = tokenService.createToken();

        String validationTokenHash = tokenService.hash(validationToken);
        String parentCancelTokenHash = tokenService.hash(parentCancelToken);
        String volunteerCancelTokenHash = tokenService.hash(volunteerCancelToken);

        Optional<Level> level = levelRepository.findById(levelId);
        Optional<Subject> subject = subjectRepository.findById(subjectId);
        Optional<Availability> availability = availabilityRepository.findOldestFreeAvailability(levelId, subjectId, startAt, locationId, now);
        if (level.isEmpty()){
            throw new NotFoundException("Aucun niveau n'a été trouvé.");
        }
        if (subject.isEmpty()){
            throw new NotFoundException("Aucune matière n'a été trouvée.");
        }
        if (availability.isEmpty()){
            throw new ConflictException("Ce créneau vient d'être pris, choisissez-en un autre.");
        }
        Reservation reservation = new Reservation(isAdult,
            firstName,
            email,
            consentAt,
            validationTokenHash,
            validationExpiresAt,
            parentCancelTokenHash,
            volunteerCancelTokenHash,
            availability.get(),
            level.get(),
            subject.get()
        );
        reservationRepository.expirePendingReservations(availability.get().getId(), now);
        try {
        reservationRepository.saveAndFlush(reservation);
        applicationEventPublisher.publishEvent(new ReservationCreatedEvent(reservation.getEmail(), validationToken));
        } catch (DataIntegrityViolationException e){
            throw new ConflictException("Ce créneau vient d'être pris, choisissez-en un autre.");
        }
    }

    @Transactional(readOnly = false, noRollbackFor = ExpiredException.class)
    public void confirmReservation(String token){
        String tokenHash = tokenService.hash(token);
        Instant now = Instant.now(clock);
        Optional<Reservation> reservation = reservationRepository.findByValidationTokenHash(tokenHash);
        if (reservation.isEmpty()){
            throw new NotFoundException("Ce lien de validation n'existe pas.");
        }
        if (reservation.get().getStatus().equals("CONFIRMED")){
            return;
        }
        if (!reservation.get().getStatus().equals("PENDING")){
            throw new ExpiredException("Ce lien a expiré : le créneau a été libéré, vous pouvez en choisir un autre.");
        }
        if (!reservation.get().getValidationExpiresAt().isAfter(now)){
            reservation.get().setStatus("EXPIRED");
            throw new ExpiredException("Ce lien a expiré : le créneau a été libéré, vous pouvez en choisir un autre.");
        }
        reservation.get().setStatus("CONFIRMED");
        reservation.get().setConfirmedAt(now);
    }
}
