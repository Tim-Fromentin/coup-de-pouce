package fr.coupdepouce.back.controllers;

import fr.coupdepouce.back.dto.SubjectDto;
import fr.coupdepouce.back.services.SubjectService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/levels")
public class SubjectController {
    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @GetMapping("/{levelId}/subjects")
    public List<SubjectDto> getSubjectByLevelId(@PathVariable UUID levelId) {
        return subjectService.getSubjectByLevelId(levelId);
    }
}
