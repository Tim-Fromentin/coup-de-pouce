import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { LoadingIndicator } from '../../../shared/loading-indicator/loading-indicator';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';
import { Cycle, Level, LevelService } from '../../../core/level.service';
import { ApiError } from '../../../core/api-error';
import { ReservationDraftService } from '../reservation-draft.service';

const CYCLES: { cycle: Cycle; title: string }[] = [
  { cycle: 'PRIMAIRE', title: 'Primaire' },
  { cycle: 'COLLEGE', title: 'Collège' },
  { cycle: 'LYCEE', title: 'Lycée' },
];

@Component({
  imports: [ReservationSteps, BottomActions, LoadingIndicator],
  selector: 'app-level-step',
  styleUrl: './level-step.css',
  templateUrl: './level-step.html',
})
export class LevelStep {
  private readonly levelService = inject(LevelService);
  private readonly router = inject(Router);
  protected readonly reservation = inject(ReservationDraftService);

  protected readonly levels = signal<Level[]>([]);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly isLoading = signal(true);
  protected readonly showSelectionError = signal(false);

  protected readonly levelsByCycle = computed(() =>
    CYCLES.map(({ cycle, title }) => ({
      title,
      levels: this.levels().filter((level) => level.cycle === cycle),
    })).filter((group) => group.levels.length > 0),
  );

  protected selectLevel(level: Level): void {
    this.reservation.selectLevel({ id: level.id, name: level.name });
    this.showSelectionError.set(false);
  }

  protected continue(): void {
    if (!this.reservation.level()) {
      this.showSelectionError.set(true);
      return;
    }
    void this.router.navigateByUrl('/reserver/matiere');
  }

  protected loadLevels() {
    this.isLoading.set(true);
    this.errorMessage.set(null);
    this.levelService.getLevels().subscribe({
      next: (result) => {
        this.levels.set(result);
        this.isLoading.set(false);
      },
      error: (error: ApiError) => {
        this.errorMessage.set(error.message);
        this.isLoading.set(false);
      },
    });
  }
  constructor() {
    this.loadLevels();
  }
}
