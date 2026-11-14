import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';
import { ReservationDraftService, Slot } from '../reservation-draft.service';

const DAY_LABEL = new Intl.DateTimeFormat('fr-FR', {
  weekday: 'long',
  day: 'numeric',
  month: 'long',
  year: 'numeric',
  timeZone: 'Europe/Paris',
});
const HOUR_LABEL = new Intl.DateTimeFormat('fr-FR', {
  hour: '2-digit',
  minute: '2-digit',
  timeZone: 'Europe/Paris',
});

@Component({
  imports: [RouterLink, ReservationSteps, BottomActions],
  selector: 'app-summary-step',
  styleUrl: './summary-step.css',
  templateUrl: './summary-step.html',
})
export class SummaryStep {
  protected readonly reservation = inject(ReservationDraftService);

  protected readonly firstNameLabel = computed(() =>
    this.reservation.isAdult() === true ? 'Votre prénom' : "Prénom de l'enfant",
  );

  protected readonly emailLabel = computed(() =>
    this.reservation.isAdult() === true ? 'Votre email' : 'Email du parent',
  );

  protected formatDate(slot: Slot | null): string {
    if (!slot) {
      return '';
    }
    return `${DAY_LABEL.format(new Date(slot.startAt))} de ${HOUR_LABEL.format(new Date(slot.startAt))} à ${HOUR_LABEL.format(new Date(slot.endAt))}`;
  }
}
