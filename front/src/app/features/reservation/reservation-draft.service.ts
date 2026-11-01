import { computed, Injectable, signal } from '@angular/core';

export interface Choice {
  id: string;
  name: string;
}

export interface SlotLocation {
  name: string;
  address: string;
  postalCode: string;
  city: string;
}

export interface Slot {
  location: SlotLocation;
  startAt: string;
  endAt: string;
}

export interface ReservationDraft {
  level: Choice | null;
  subject: Choice | null;
  slot: Slot | null;
  isAdult: boolean | null;
}

const EMPTY_DRAFT: ReservationDraft = {
  level: null,
  subject: null,
  slot: null,
  isAdult: null,
};

@Injectable({ providedIn: 'root' })
export class ReservationDraftService {
  private readonly draft = signal<ReservationDraft>(EMPTY_DRAFT);

  readonly level = computed(() => this.draft().level);
  readonly subject = computed(() => this.draft().subject);
  readonly slot = computed(() => this.draft().slot);
  readonly isAdult = computed(() => this.draft().isAdult);

  readonly isComplete = computed(() => {
    const { level, subject, slot } = this.draft();
    return level !== null && subject !== null && slot !== null;
  });

  selectLevel(level: Choice): void {
    this.draft.update((draft) => ({ ...draft, level }));
  }

  selectSubject(subject: Choice): void {
    this.draft.update((draft) => ({ ...draft, subject }));
  }

  selectSlot(slot: Slot): void {
    this.draft.update((draft) => ({ ...draft, slot }));
  }

  selectIsAdult(isAdult: boolean): void {
    this.draft.update((draft) => ({ ...draft, isAdult }));
  }

  clear(): void {
    this.draft.set(EMPTY_DRAFT);
  }
}
