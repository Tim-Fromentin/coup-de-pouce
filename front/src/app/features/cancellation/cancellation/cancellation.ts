import { Component, computed, inject, signal } from '@angular/core';
import { LoadingIndicator } from '../../../shared/loading-indicator/loading-indicator';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ReservationService, ReservationSummary } from '../../../core/reservation.service';
import { httpResource } from '@angular/common/http';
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
  imports: [LoadingIndicator, RouterLink],
  selector: 'app-cancellation',
  styleUrl: './cancellation.css',
  templateUrl: './cancellation.html',
})
export class Cancellation {
  private readonly route = inject(ActivatedRoute);
  private readonly reservationService = inject(ReservationService);

  private readonly token = this.route.snapshot.queryParamMap.get('token');

  protected readonly summary = httpResource<ReservationSummary>(() =>
    this.token ? this.reservationService.cancelSummaryUrl(this.token) : undefined,
  );

  // Erreur du récapitulatif qui mérite un nouvel essai (back coupé, 500…).
  // Un 404 veut dire que le lien est mauvais : il reste sur « Lien non valable ».
  protected readonly summaryError = computed(() => {
    const error = this.summary.error();
    return error instanceof ApiError && error.status !== 404 ? error : null;
  });

  protected readonly isCancelled = signal(false);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly isCancelling = signal(false);

  constructor() {
    window.history.replaceState(null, '', '/reservation/annuler');
  }

  protected cancel(): void {
    if (this.isCancelling() || !this.token) {
      return;
    }
    this.isCancelling.set(true);
    this.errorMessage.set(null);
    this.reservationService.cancelReservation(this.token).subscribe({
      next: () => {
        this.isCancelled.set(true);
        this.isCancelling.set(false);
      },
      error: (error: ApiError) => {
        this.errorMessage.set(error.message);
        this.isCancelling.set(false);
      },
    });
  }

  protected formatDate(startAt: string): string {
    const date = new Date(startAt);
    return `${DAY_LABEL.format(date)}, ${HOUR_LABEL.format(date)}`;
  }
}
