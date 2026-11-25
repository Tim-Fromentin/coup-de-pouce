import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { LoadingIndicator } from '../../../shared/loading-indicator/loading-indicator';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';
import { Subject, SubjectService } from '../../../core/subject.service';
import { ReservationDraftService } from '../reservation-draft.service';
import { ApiError } from '../../../core/api-error';

@Component({
  imports: [ReservationSteps, BottomActions, LoadingIndicator],
  selector: 'app-subject-step',
  styleUrl: './subject-step.css',
  templateUrl: './subject-step.html',
})
export class SubjectStep {
  private readonly subjectService = inject(SubjectService);
  private readonly router = inject(Router);
  protected readonly reservation = inject(ReservationDraftService);

  protected readonly subjects = signal<Subject[]>([]);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly isLoading = signal(true);
  protected readonly showSelectionError = signal(false);

  private readonly levelId = this.reservation.level()?.id;

  protected selectSubject(subject: Subject): void {
    this.reservation.selectSubject({ id: subject.id, name: subject.name });
    this.showSelectionError.set(false);
  }

  protected continue(): void {
    if (!this.reservation.subject()) {
      this.showSelectionError.set(true);
      return;
    }
    void this.router.navigateByUrl('/reserver/creneau');
  }

  protected loadSubjects() {
    if (!this.levelId) {
      return;
    }
    this.isLoading.set(true);
    this.errorMessage.set(null);
    this.subjectService.getSubjects(this.levelId).subscribe({
      next: (result) => {
        this.subjects.set(result);
        this.isLoading.set(false);
      },
      error: (error: ApiError) => {
        this.errorMessage.set(error.message);
        this.isLoading.set(false);
      },
    });
  }

  constructor() {
    this.loadSubjects();
  }
}
