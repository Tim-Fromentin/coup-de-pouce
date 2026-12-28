import { Component, computed, CUSTOM_ELEMENTS_SCHEMA, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';
import 'cally';
import { SlotService } from '../../../core/slot.service';
import { ReservationDraftService, Slot } from '../reservation-draft.service';
import { ApiError } from '../../../core/api-error';
import { LoadingIndicator } from '../../../shared/loading-indicator/loading-indicator';

const FRANCE_DAY = new Intl.DateTimeFormat('en-CA', {
  timeZone: 'Europe/Paris',
});
const DAY_LABEL = new Intl.DateTimeFormat('fr-FR', {
  timeZone: 'UTC',
  weekday: 'long',
  day: 'numeric',
  month: 'long',
});
const MONTH_LABEL = new Intl.DateTimeFormat('fr-FR', {
  month: 'long',
  year: 'numeric',
});
const HOUR_LABEL = new Intl.DateTimeFormat('fr-FR', {
  hour: '2-digit',
  minute: '2-digit',
  timeZone: 'Europe/Paris',
});

@Component({
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  imports: [ReservationSteps, BottomActions, LoadingIndicator],
  selector: 'app-slot-step',
  styleUrl: './slot-step.css',
  templateUrl: './slot-step.html',
})
export class SlotStep {
  private readonly slotService = inject(SlotService);
  private readonly router = inject(Router);
  protected readonly reservation = inject(ReservationDraftService);
  protected readonly slots = signal<Slot[]>([]);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly isLoading = signal(true);
  protected readonly selectedDay = signal<string | null>(null);
  protected readonly showSelectionError = signal<boolean>(false);

  protected readonly displayedMonth = signal(firstDayOfMonth(new Date()));

  protected selectSlot(slot: Slot): void {
    this.reservation.selectSlot({
      startAt: slot.startAt,
      endAt: slot.endAt,
      location: slot.location,
    });
    this.showSelectionError.set(false);
  }

  protected isSelected(slot: Slot): boolean {
    const selectedSlot = this.reservation.slot();
    return selectedSlot?.startAt === slot.startAt && selectedSlot?.location.id === slot.location.id;
  }

  protected showNextMonth(): void {
    const month = this.displayedMonth();
    this.displayedMonth.set(new Date(month.getFullYear(), month.getMonth() + 1, 1));
    this.loadSlots();
  }
  protected readonly slotsOfSelectedDay = computed(() =>
    this.slots()
      .filter((slot) => FRANCE_DAY.format(new Date(slot.startAt)) === this.selectedDay())
      .sort((a, b) => a.startAt.localeCompare(b.startAt)),
  );

  protected readonly focusedDate = computed(() => toIsoDate(this.displayedMonth()));

  protected readonly monthLabel = computed(() =>
    capitalize(MONTH_LABEL.format(this.displayedMonth())),
  );

  protected readonly availableDays = computed(
    () => new Set(this.slots().map((slot) => FRANCE_DAY.format(new Date(slot.startAt)))),
  );

  protected formatHour(slot: Slot): string {
    return HOUR_LABEL.format(new Date(slot.startAt));
  }

  protected readonly selectedDayLabel = computed(() => {
    const day = this.selectedDay();
    if (!day) {
      return null;
    }
    return capitalize(DAY_LABEL.format(new Date(day)));
  });

  protected readonly getDayParts = computed(() => {
    const availableDays = this.availableDays();
    return (date: Date): string => (availableDays.has(toCallyDate(date)) ? 'available' : '');
  });

  protected readonly isDayDisallowed = computed(() => {
    const availableDays = this.availableDays();
    return (date: Date): boolean => !availableDays.has(toCallyDate(date));
  });

  protected loadSlots(): void {
    const level = this.reservation.level();
    const subject = this.reservation.subject();
    if (!level || !subject) {
      return;
    }
    const month = this.displayedMonth();
    const from = toIsoDate(month);
    const to = toIsoDate(new Date(month.getFullYear(), month.getMonth() + 1, 1));

    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.slotService.getSlots(level.id, subject.id, from, to).subscribe({
      next: (result) => {
        if (month.getTime() !== this.displayedMonth().getTime()) {
          return;
        }
        this.slots.set(result);
        this.isLoading.set(false);
      },
      error: (error: ApiError) => {
        if (month.getTime() !== this.displayedMonth().getTime()) {
          return;
        }
        this.errorMessage.set(error.message);
        this.isLoading.set(false);
      },
    });
  }

  protected continue(): void {
    if (!this.reservation.slot()) {
      this.showSelectionError.set(true);
      return;
    }
    void this.router.navigateByUrl('/reserver/infos');
  }

  constructor() {
    this.loadSlots();
  }

  protected changeMonth(event: Event): void {
    const focusedDay = (event as CustomEvent<Date>).detail;
    const month = new Date(focusedDay.getUTCFullYear(), focusedDay.getUTCMonth(), 1);

    if (month.getTime() === this.displayedMonth().getTime()) {
      return;
    }
    this.displayedMonth.set(month);
    this.loadSlots();
  }

  protected selectDay(event: Event): void {
    const day = (event.target as HTMLInputElement).value;
    this.selectedDay.set(day);
  }
}

function firstDayOfMonth(date: Date) {
  return new Date(date.getFullYear(), date.getMonth(), 1);
}
function toIsoDate(date: Date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');

  return `${year}-${month}-${day}`;
}

// Cally envoie des dates à minuit UTC : toISOString ne les décale pas
function toCallyDate(date: Date): string {
  return date.toISOString().slice(0, 10);
}

function capitalize(text: string): string {
  return text.charAt(0).toUpperCase() + text.slice(1);
}
