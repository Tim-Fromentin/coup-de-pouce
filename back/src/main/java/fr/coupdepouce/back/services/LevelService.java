package fr.coupdepouce.back.services;

import fr.coupdepouce.back.dto.LevelDto;
import fr.coupdepouce.back.mappers.LevelMapper;
import fr.coupdepouce.back.repositories.LevelRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LevelService {
    private final LevelRepository levelRepository;

    public LevelService(LevelRepository levelRepository) {
        this.levelRepository = levelRepository;
    }
    @Transactional(readOnly = true)
    public List<LevelDto> getAllLevels(){
        return levelRepository.findAllByOrderByDisplayOrderAsc()
            .stream()
            .map(LevelMapper::mapToDto)
            .toList();
    }
}
