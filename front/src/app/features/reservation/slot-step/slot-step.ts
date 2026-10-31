import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';

@Component({
  imports: [RouterLink, ReservationSteps, BottomActions],
  selector: 'app-slot-step',
  styleUrl: './slot-step.css',
  templateUrl: './slot-step.html',
})
export class SlotStep {}
