import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Level {
  id: string;
  name: string;
}

@Injectable({ providedIn: 'root' })
export class LevelService {
  private readonly http = inject(HttpClient);

  getLevels(): Observable<Level[]> {
    return this.http.get<Level[]>('/api/levels');
  }
}
