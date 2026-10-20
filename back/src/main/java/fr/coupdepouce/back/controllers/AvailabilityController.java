package fr.coupdepouce.back.controllers;

import fr.coupdepouce.back.dto.SlotDto;
import fr.coupdepouce.back.services.AvailabilityService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api")
public class AvailabilityController {
    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @GetMapping("/levels/{levelId}/subjects/{subjectId}/slots")
    public List<SlotDto> getAvailability(
        @PathVariable UUID levelId,
        @PathVariable UUID subjectId,
        @RequestParam  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to){
        return availabilityService.getAvailability(levelId, subjectId, from, to);
    }
}
