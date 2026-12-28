import { Component, inject } from '@angular/core';
import { ReservationDraftService } from '../reservation-draft.service';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-check-email',
  styleUrl: './check-email.css',
  templateUrl: './check-email.html',
})
export class CheckEmail {
  private readonly reservation = inject(ReservationDraftService);
  protected readonly email: string | null = this.reservation.email();

  constructor() {
    this.reservation.clear();
  }
}
