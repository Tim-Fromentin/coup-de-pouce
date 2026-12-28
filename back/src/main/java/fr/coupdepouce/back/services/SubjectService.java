package fr.coupdepouce.back.services;

import fr.coupdepouce.back.dto.SubjectDto;
import fr.coupdepouce.back.entities.Level;
import fr.coupdepouce.back.exceptions.NotFoundException;
import fr.coupdepouce.back.mappers.SubjectMapper;
import fr.coupdepouce.back.repositories.LevelRepository;
import fr.coupdepouce.back.repositories.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SubjectService {
    private final SubjectRepository subjectRepository;
    private final LevelRepository levelRepository;

    public SubjectService(SubjectRepository subjectRepository, LevelRepository levelRepository) {
        this.subjectRepository = subjectRepository;
        this.levelRepository = levelRepository;
    }

    @Transactional(readOnly = true)
    public List<SubjectDto> getSubjectByLevelId(UUID levelID) {
        Optional<Level> level = levelRepository.findById(levelID);
        if (level.isEmpty()) {
            throw new NotFoundException("Aucun niveau n'a été trouvé");
        }

        return subjectRepository.findSubjectByLevelId(levelID)
            .stream()
            .map(SubjectMapper::mapToDto)
            .toList();
    }
}
