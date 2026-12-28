import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Subject {
  id: string;
  name: string;
}

@Injectable({ providedIn: 'root' })
export class SubjectService {
  private readonly http = inject(HttpClient);

  getSubjects(levelId: string): Observable<Subject[]> {
    return this.http.get<Subject[]>(`/api/levels/${levelId}/subjects`);
  }
}
