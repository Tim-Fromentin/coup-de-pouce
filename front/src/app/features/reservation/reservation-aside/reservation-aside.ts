import { Component, computed, inject } from '@angular/core';
import { ReservationDraftService } from '../reservation-draft.service';

const DATE_LABEL = new Intl.DateTimeFormat('fr-FR', {
  weekday: 'long',
  day: 'numeric',
  month: 'long',
  hour: '2-digit',
  minute: '2-digit',
  timeZone: 'Europe/Paris',
});

@Component({
  selector: 'app-reservation-aside',
  templateUrl: './reservation-aside.html',
})
export class ReservationAside {
  private readonly reservation = inject(ReservationDraftService);

  protected readonly rows = computed(() => {
    const slot = this.reservation.slot();
    return [
      { label: 'Classe', value: this.reservation.level()?.name },
      { label: 'Matière', value: this.reservation.subject()?.name },
      { label: 'Date et heure', value: slot && DATE_LABEL.format(new Date(slot.startAt)) },
      { label: 'Lieu', value: slot && `${slot.location.name}, ${slot.location.address}` },
    ];
  });
}
