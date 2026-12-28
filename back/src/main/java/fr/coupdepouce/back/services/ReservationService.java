package fr.coupdepouce.back.services;


import fr.coupdepouce.back.dto.CancelTokenMatch;
import fr.coupdepouce.back.dto.ReservationSummaryDto;
import fr.coupdepouce.back.entities.*;
import fr.coupdepouce.back.events.ReservationCancelledEvent;
import fr.coupdepouce.back.events.ReservationConfirmedEvent;
import fr.coupdepouce.back.exceptions.TooManyRequestsException;
import fr.coupdepouce.back.mappers.ReservationMapper;
import fr.coupdepouce.back.events.ReservationCreatedEvent;
import fr.coupdepouce.back.exceptions.ConflictException;
import fr.coupdepouce.back.exceptions.ExpiredException;
import fr.coupdepouce.back.exceptions.NotFoundException;
import fr.coupdepouce.back.repositories.AvailabilityRepository;
import fr.coupdepouce.back.repositories.LevelRepository;
import fr.coupdepouce.back.repositories.ReservationRepository;
import fr.coupdepouce.back.repositories.SubjectRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Objects;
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
    private final long maxActiveReservationsPerEmail;

    public ReservationService(LevelRepository levelRepository, SubjectRepository subjectRepository, AvailabilityRepository availabilityRepository, ReservationRepository reservationRepository, Clock clock, TokenService tokenService, ApplicationEventPublisher applicationEventPublisher, @Value("${app.anti-spam.max-active-reservations-per-email}") long maxActiveReservationsPerEmail) {
        this.levelRepository = levelRepository;
        this.subjectRepository = subjectRepository;
        this.availabilityRepository = availabilityRepository;
        this.reservationRepository = reservationRepository;
        this.clock = clock;
        this.tokenService = tokenService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.maxActiveReservationsPerEmail = maxActiveReservationsPerEmail;
    }

    @Transactional(readOnly = false)
    public void createPendingReservation(UUID levelId,
                                         UUID subjectId,
                                         Instant startAt,
                                         UUID locationId,
                                         boolean isAdult,
                                         String firstName,
                                         String email
    ) {

        Instant now = Instant.now(clock);
        Instant consentAt = Instant.now(clock);
        Instant validationExpiresAt = now.plus(Duration.of(30, ChronoUnit.MINUTES));

        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);

        String validationToken = tokenService.createToken();
        String parentCancelToken = tokenService.createToken();
        String volunteerCancelToken = tokenService.createToken();

        String validationTokenHash = tokenService.hash(validationToken);
        String parentCancelTokenHash = tokenService.hash(parentCancelToken);
        String volunteerCancelTokenHash = tokenService.hash(volunteerCancelToken);

        Optional<Level> level = levelRepository.findById(levelId);
        Optional<Subject> subject = subjectRepository.findById(subjectId);
        Optional<Availability> availability = availabilityRepository.findOldestFreeAvailability(levelId, subjectId, startAt, locationId, now);

        if (level.isEmpty()) {
            throw new NotFoundException("Aucun niveau n'a été trouvé.");
        }

        if (reservationRepository.countActiveByEmail(normalizedEmail, now) >= maxActiveReservationsPerEmail) {
            throw new TooManyRequestsException("Vous ne pouvez pas faire de nouvelle réservation pour le moment. Vérifiez vos emails ou annulez un cours déjà réservé.");
        }

        if (subject.isEmpty()) {
            throw new NotFoundException("Aucune matière n'a été trouvée.");
        }

        if (availability.isEmpty()) {
            throw new ConflictException("Ce créneau vient d'être pris, choisissez-en un autre.");
        }

        Reservation reservation = new Reservation(isAdult,
            firstName,
            normalizedEmail,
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
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Ce créneau vient d'être pris, choisissez-en un autre.");
        }
    }

    @Transactional(readOnly = false, noRollbackFor = ExpiredException.class)
    public ReservationSummaryDto confirmReservation(String token) {
        String tokenHash = tokenService.hash(token);

        String parentCancelToken = tokenService.createToken();
        String volunteerCancelToken = tokenService.createToken();
        String parentCancelTokenHash = tokenService.hash(parentCancelToken);
        String volunteerCancelTokenHash = tokenService.hash(volunteerCancelToken);
        Instant now = Instant.now(clock);
        Optional<Reservation> reservation = reservationRepository.findByValidationTokenHash(tokenHash);
        if (reservation.isEmpty()) {
            throw new NotFoundException("Ce lien de validation n'existe pas.");
        }
        if (reservation.get().getStatus().equals("CONFIRMED")) {
            return ReservationMapper.mapToSummaryDto(reservation.get());
        }
        if (!reservation.get().getStatus().equals("PENDING")) {
            throw new ExpiredException("Ce lien a expiré : le créneau a été libéré, vous pouvez en choisir un autre.");
        }
        if (!reservation.get().getValidationExpiresAt().isAfter(now)) {
            reservation.get().setStatus("EXPIRED");
            throw new ExpiredException("Ce lien a expiré : le créneau a été libéré, vous pouvez en choisir un autre.");
        }

        Availability availability = reservation.get().getAvailability();
        String date = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'à' HH'h'mm", Locale.FRENCH)
            .withZone(ZoneId.of("Europe/Paris"))
            .format(availability.getStartAt());
        Location location = availability.getLocation();
        String locationAddress = location.getAddress() + ", " + location.getPostalCode() + " " + location.getCity();
        reservation.get().setParentCancelTokenHash(parentCancelTokenHash);
        reservation.get().setVolunteerCancelTokenHash(volunteerCancelTokenHash);
        reservation.get().setStatus("CONFIRMED");
        reservation.get().setConfirmedAt(now);
        applicationEventPublisher.publishEvent(new ReservationConfirmedEvent(
            reservation.get().getEmail(),
            reservation.get().getFirstName(),
            parentCancelToken,
            availability.getVolunteer().getEmail(),
            availability.getVolunteer().getFirstName(),
            volunteerCancelToken,
            reservation.get().getLevel().getName(),
            reservation.get().getSubject().getName(),
            date,
            location.getName(),
            locationAddress
        ));
        return ReservationMapper.mapToSummaryDto(reservation.get());
    }

    private CancelTokenMatch findReservationDetailByCancelToken(String token) {
        String tokenHash = tokenService.hash(token);
        return reservationRepository.findByParentCancelTokenHash(tokenHash)
            .map(reservation -> new CancelTokenMatch(reservation, "PARENT"))
            .or(() -> reservationRepository.findByVolunteerCancelTokenHash(tokenHash)
                .map(reservation -> new CancelTokenMatch(reservation, "VOLUNTEER")))
            .orElseThrow(() -> new NotFoundException("Ce lien d'annulation n'est pas valide."));
    }

    @Transactional(readOnly = true)
    public ReservationSummaryDto getCancelSummary(String token) {
        CancelTokenMatch reservationDetail = findReservationDetailByCancelToken(token);
        Reservation reservation = reservationDetail.reservation();
        if (!Objects.equals(reservation.getStatus(), "CONFIRMED")) {
            throw new NotFoundException("Ce lien d'annulation n'est pas valide.");
        }
        return ReservationMapper.mapToSummaryDto(reservation);
    }

    @Transactional(readOnly = false)
    public void cancelReservation(String token) {
        CancelTokenMatch reservationDetail = findReservationDetailByCancelToken(token);
        Reservation reservation = reservationDetail.reservation();
        boolean cancelByVolunteer = Objects.equals(reservationDetail.cancelledBy(), "VOLUNTEER");
        Availability availability = reservation.getAvailability();
        Volunteer volunteer = availability.getVolunteer();

        if (!Objects.equals(reservation.getStatus(), "CONFIRMED")) {
            throw new NotFoundException("Ce lien d'annulation n'est pas valide.");
        }

        reservation.setCancelledBy(reservationDetail.cancelledBy());
        reservation.setCancelledAt(Instant.now(clock));
        reservation.setStatus("CANCELLED");
        if (cancelByVolunteer) {
            reservation.getAvailability().setActive(false);
        }
        String recipientEmail = cancelByVolunteer ? reservation.getEmail() : volunteer.getEmail();
        String recipientName = cancelByVolunteer ? reservation.getFirstName() : volunteer.getFirstName();
        String date = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'à' HH'h'mm", Locale.FRENCH)
            .withZone(ZoneId.of("Europe/Paris"))
            .format(availability.getStartAt());

        applicationEventPublisher.publishEvent(new ReservationCancelledEvent(
            recipientEmail,
            recipientName,
            reservationDetail.cancelledBy(),
            reservation.getLevel().getName(),
            reservation.getSubject().getName(),
            date,
            availability.getLocation().getName()
        ));
    }
}
