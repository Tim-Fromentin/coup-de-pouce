import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Slot } from '../features/reservation/reservation-draft.service';

@Injectable({ providedIn: 'root' })
export class SlotService {
  private readonly http = inject(HttpClient);

  getSlots(levelId: string, subjectId: string, from: string, to: string): Observable<Slot[]> {
    return this.http.get<Slot[]>(
      `/api/levels/${levelId}/subjects/${subjectId}/slots?from=${from}&to=${to}`,
    );
  }
}
