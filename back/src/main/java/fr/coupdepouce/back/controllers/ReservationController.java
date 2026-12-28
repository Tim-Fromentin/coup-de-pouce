package fr.coupdepouce.back.controllers;

import fr.coupdepouce.back.dto.CancelReservationRequest;
import fr.coupdepouce.back.dto.ConfirmReservationRequest;
import fr.coupdepouce.back.dto.CreateReservationRequest;
import fr.coupdepouce.back.dto.ReservationSummaryDto;
import fr.coupdepouce.back.services.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void createReservation(@Valid @RequestBody CreateReservationRequest request){
        reservationService.createPendingReservation(request.levelId(), request.subjectId(), request.startAt(), request.locationId(), request.isAdult(), request.firstName(), request.email());
    }

    @PostMapping("/confirm")
    public ReservationSummaryDto confirmReservation(@Valid @RequestBody ConfirmReservationRequest request){
        return reservationService.confirmReservation(request.token());
    }

    @GetMapping("/cancel/{token}")
    public ReservationSummaryDto getCancelSummary(@PathVariable String token){
        return reservationService.getCancelSummary(token);
    }

    @PostMapping("/cancel")
    public void cancelReservation(@Valid @RequestBody CancelReservationRequest request){
        reservationService.cancelReservation(request.token());
    }
}
