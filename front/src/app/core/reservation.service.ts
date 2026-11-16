import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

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

@Injectable({ providedIn: 'root' })
export class ReservationService {
  private readonly http = inject(HttpClient);

  createReservation(request: CreateReservationRequest): Observable<void> {
    return this.http.post<void>(`/api/reservations`, request);
  }
}
