package fr.coupdepouce.back.controllers;


import fr.coupdepouce.back.dto.LevelDto;
import fr.coupdepouce.back.services.LevelService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/levels")
public class LevelController {

    private final LevelService levelService;

    public LevelController(LevelService levelService) {
        this.levelService = levelService;
    }

    @GetMapping("")
    public List<LevelDto> getLevels(){
        return levelService.getAllLevels();
    }
}
