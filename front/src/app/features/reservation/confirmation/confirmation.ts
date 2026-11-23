import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ReservationService, ReservationSummary } from '../../../core/reservation.service';
import { ApiError } from '../../../core/api-error';
import { ReservationDraftService } from '../reservation-draft.service';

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
  imports: [RouterLink],
  selector: 'app-confirmation',
  styleUrl: './confirmation.css',
  templateUrl: './confirmation.html',
})
export class Confirmation {
  private readonly route = inject(ActivatedRoute);
  private readonly reservationService = inject(ReservationService);
  private readonly reservationDraftService = inject(ReservationDraftService);

  status = signal<'loading' | 'confirmed' | 'expired' | 'invalid' | 'error'>('loading');
  summary = signal<ReservationSummary | null>(null);
  errorMessage = signal<string | null>(null);

  protected confirm() {
    this.status.set('loading');
    this.errorMessage.set(null);
    const token = this.route.snapshot.queryParamMap.get('token');
    if (!token) {
      this.status.set('invalid');
      return;
    }
    window.history.replaceState(null, '', '/reservation/confirmer');
    this.reservationService.confirmReservation(token).subscribe({
      next: (result) => {
        this.summary.set(result);
        this.status.set('confirmed');
        this.reservationDraftService.clear();
      },
      error: (error: ApiError) => {
        this.errorMessage.set(error.message);
        if (error.status === 404 || error.status === 400) {
          this.status.set('invalid');
        } else if (error.status === 410) {
          this.status.set('expired');
        } else {
          this.status.set('error');
        }
      },
    });
  }

  constructor() {
    this.confirm();
  }

  protected formatDate(startAt: string): string {
    const date = new Date(startAt);
    return `${DAY_LABEL.format(date)} à ${HOUR_LABEL.format(date)}`;
  }
}
