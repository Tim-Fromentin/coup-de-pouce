import { Component, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';
import 'cally';

@Component({
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  imports: [RouterLink, ReservationSteps, BottomActions],
  selector: 'app-slot-step',
  styleUrl: './slot-step.css',
  templateUrl: './slot-step.html',
})
export class SlotStep {}
