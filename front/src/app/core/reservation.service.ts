import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SlotLocation } from '../features/reservation/reservation-draft.service';

export interface CreateReservationRequest {
  levelId: string;
  subjectId: string;
  startAt: string;
  locationId: string;
  isAdult: boolean;
  firstName: string;
  email: string;
  consent: boolean;
}

export interface ReservationSummary {
  level: string;
  subject: string;
  startAt: string;
  location: SlotLocation;
}

@Injectable({ providedIn: 'root' })
export class ReservationService {
  private readonly http = inject(HttpClient);

  createReservation(request: CreateReservationRequest): Observable<void> {
    return this.http.post<void>(`/api/reservations`, request);
  }

  confirmReservation(token: string): Observable<ReservationSummary> {
    return this.http.post<ReservationSummary>(`/api/reservations/confirm`, { token: token });
  }

  cancelReservation(token: string): Observable<void> {
    return this.http.post<void>(`/api/reservations/cancel`, { token: token });
  }

  cancelSummaryUrl(token: string): string {
    return `/api/reservations/cancel/${encodeURIComponent(token)}`;
  }
}
