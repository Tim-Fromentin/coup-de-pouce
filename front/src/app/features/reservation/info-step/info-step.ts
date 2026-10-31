import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';

@Component({
  imports: [RouterLink, ReservationSteps, BottomActions],
  selector: 'app-info-step',
  styleUrl: './info-step.css',
  templateUrl: './info-step.html',
})
export class InfoStep {}
