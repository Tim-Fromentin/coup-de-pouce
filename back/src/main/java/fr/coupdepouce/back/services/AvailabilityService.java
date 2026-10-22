package fr.coupdepouce.back.services;

import fr.coupdepouce.back.dto.SlotDto;
import fr.coupdepouce.back.entities.Level;
import fr.coupdepouce.back.entities.Subject;
import fr.coupdepouce.back.exceptions.BadRequestException;
import fr.coupdepouce.back.exceptions.NotFoundException;
import fr.coupdepouce.back.mappers.AvailabilityMapper;
import fr.coupdepouce.back.repositories.AvailabilityRepository;
import fr.coupdepouce.back.repositories.LevelRepository;
import fr.coupdepouce.back.repositories.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AvailabilityService {
    private final AvailabilityRepository availabilityRepository;
    private final LevelRepository levelRepository;
    private final SubjectRepository subjectRepository;
    private final Clock clock;

    public AvailabilityService(AvailabilityRepository availabilityRepository, LevelRepository levelRepository, SubjectRepository subjectRepository, Clock clock) {
        this.availabilityRepository = availabilityRepository;
        this.levelRepository = levelRepository;
        this.subjectRepository = subjectRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<SlotDto> getFreeSlots(UUID levelId, UUID subjectId, LocalDate periodStart, LocalDate periodEnd){
        Optional<Level> level = levelRepository.findById(levelId);
        Optional<Subject> subject = subjectRepository.findById(subjectId);
        long periodDays = ChronoUnit.DAYS.between(periodStart, periodEnd);
        if (level.isEmpty()) {
            throw new NotFoundException("Aucun niveau n'a été trouvé");
        }
        if (subject.isEmpty()) {
            throw new NotFoundException("Aucune matière n'a été trouvée");
        }
        if (periodDays > 62){
            throw new BadRequestException("La période demandée ne peut pas dépasser 62 jours.");
        }
        if (periodDays < 0){
            throw new BadRequestException("La date de fin doit être après la date de début.");
        }
        Instant now = Instant.now(clock);

        ZoneId paris = ZoneId.of("Europe/Paris");
        Instant from = periodStart.atStartOfDay(paris).toInstant();
        Instant to = periodEnd.atStartOfDay(paris).plusDays(1).toInstant();

        return  availabilityRepository.findFreeAvailabilities(levelId, subjectId, from, to, now)
            .stream()
            .map(AvailabilityMapper::mapToDto)
            .distinct()
            .toList();

    }
}
