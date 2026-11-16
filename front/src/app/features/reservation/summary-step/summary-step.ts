import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';
import { ReservationDraftService, Slot } from '../reservation-draft.service';
import { CreateReservationRequest, ReservationService } from '../../../core/reservation.service';
import { ApiError } from '../../../core/api-error';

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
  private reservationService = inject(ReservationService);
  private router = inject(Router);

  protected readonly isSubmitting = signal<boolean>(false);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly isSlotTaken = signal<boolean>(false);

  protected readonly firstNameLabel = computed(() =>
    this.reservation.isAdult() === true ? 'Votre prénom' : "Prénom de l'enfant",
  );

  protected readonly emailLabel = computed(() =>
    this.reservation.isAdult() === true ? 'Votre email' : 'Email du parent',
  );

  protected submit(): void {
    this.isSlotTaken.set(false);
    if (this.isSubmitting()) {
      return;
    }
    const levelId = this.reservation.level()?.id;
    const subjectId = this.reservation.subject()?.id;
    const startAt = this.reservation.slot()?.startAt;
    const locationId = this.reservation.slot()?.location.id;
    const isAdult = this.reservation.isAdult();
    const firstName = this.reservation.firstName();
    const email = this.reservation.email();
    const consent = this.reservation.consent();

    if (
      !levelId ||
      !subjectId ||
      !startAt ||
      !locationId ||
      isAdult === null ||
      !firstName ||
      !email ||
      !consent
    ) {
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    const createReservationRequest: CreateReservationRequest = {
      levelId: levelId,
      subjectId: subjectId,
      startAt: startAt,
      locationId: locationId,
      isAdult: isAdult,
      firstName: firstName,
      email: email,
      consent: consent,
    };
    this.reservationService.createReservation(createReservationRequest).subscribe({
      next: () => {
        this.reservation.clear();
        void this.router.navigateByUrl('/reserver/verifiez-vos-emails');
      },
      error: (error: ApiError) => {
        this.errorMessage.set(error.message);
        this.isSubmitting.set(false);
        if (error.status === 409) {
          this.isSlotTaken.set(true);
        }
      },
    });
  }

  protected formatDate(slot: Slot | null): string {
    if (!slot) {
      return '';
    }
    return `${DAY_LABEL.format(new Date(slot.startAt))} de ${HOUR_LABEL.format(new Date(slot.startAt))} à ${HOUR_LABEL.format(new Date(slot.endAt))}`;
  }
}
