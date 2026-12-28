import { computed, Injectable, signal } from '@angular/core';

const STORAGE_KEY = 'coup-de-pouce.reservation-draft';

export interface Choice {
  id: string;
  name: string;
}

export interface SlotLocation {
  id: string;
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
  firstName: string | null;
  email: string | null;
  consent: boolean;
}

const EMPTY_DRAFT: ReservationDraft = {
  level: null,
  subject: null,
  slot: null,
  isAdult: null,
  firstName: null,
  email: null,
  consent: false,
};

@Injectable({ providedIn: 'root' })
export class ReservationDraftService {
  private readonly draft = signal<ReservationDraft>(loadDraft());

  readonly level = computed(() => this.draft().level);
  readonly subject = computed(() => this.draft().subject);
  readonly slot = computed(() => this.draft().slot);
  readonly isAdult = computed(() => this.draft().isAdult);
  readonly firstName = computed(() => this.draft().firstName);
  readonly email = computed(() => this.draft().email);
  readonly consent = computed(() => this.draft().consent);

  readonly reachableStepIndex = computed(() => {
    const { level, subject, slot, isAdult, firstName, email, consent } = this.draft();
    if (!level) return 0;
    if (!subject) return 1;
    if (!slot) return 2;
    if (isAdult === null || firstName === null || email === null || !consent) return 3;
    return 4;
  });

  selectLevel(level: Choice): void {
    if (this.draft().level?.id === level.id) {
      return;
    }
    this.save({ ...this.draft(), level, subject: null, slot: null });
  }

  selectSubject(subject: Choice): void {
    if (this.draft().subject?.id === subject.id) {
      return;
    }
    this.save({ ...this.draft(), subject, slot: null });
  }

  selectSlot(slot: Slot): void {
    this.save({ ...this.draft(), slot });
  }

  selectIsAdult(isAdult: boolean): void {
    this.save({ ...this.draft(), isAdult });
  }

  saveStudentInfo(isAdult: boolean, firstName: string, email: string, consent: boolean): void {
    this.save({ ...this.draft(), isAdult, firstName, email, consent });
  }

  snapshot(): ReservationDraft {
    return this.draft();
  }

  restore(draft: ReservationDraft): void {
    this.save(draft);
  }

  clear(): void {
    this.save(EMPTY_DRAFT);
  }

  private save(draft: ReservationDraft): void {
    this.draft.set(draft);
    try {
      sessionStorage.setItem(STORAGE_KEY, JSON.stringify(draft));
    } catch {
      // Stockage indisponible (navigation privée, quota) : le parcours marche quand même, sans survivre au rechargement
    }
  }
}

function loadDraft(): ReservationDraft {
  try {
    const saved = sessionStorage.getItem(STORAGE_KEY);
    return saved ? { ...EMPTY_DRAFT, ...JSON.parse(saved) } : EMPTY_DRAFT;
  } catch {
    return EMPTY_DRAFT;
  }
}
