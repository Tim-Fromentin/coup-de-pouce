import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';

@Component({
  imports: [RouterLink, ReservationSteps, BottomActions],
  selector: 'app-summary-step',
  styleUrl: './summary-step.css',
  templateUrl: './summary-step.html',
})
export class SummaryStep {}
