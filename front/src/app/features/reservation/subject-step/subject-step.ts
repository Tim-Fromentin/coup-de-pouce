import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';

@Component({
  imports: [RouterLink, ReservationSteps, BottomActions],
  selector: 'app-subject-step',
  styleUrl: './subject-step.css',
  templateUrl: './subject-step.html',
})
export class SubjectStep {}
