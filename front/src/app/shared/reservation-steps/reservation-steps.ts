import { Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-reservation-steps',
  templateUrl: './reservation-steps.html',
})
export class ReservationSteps {
  readonly current = input.required<number>();
  readonly total = input(5);

  protected readonly steps = computed(() =>
    Array.from({ length: this.total() }, (_, index) => index + 1),
  );
}
