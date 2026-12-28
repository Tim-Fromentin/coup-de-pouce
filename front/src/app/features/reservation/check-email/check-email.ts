import { Component, inject } from '@angular/core';
import { ReservationDraftService } from '../reservation-draft.service';
import { Router, RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-check-email',
  styleUrl: './check-email.css',
  templateUrl: './check-email.html',
})
export class CheckEmail {
  private readonly reservation = inject(ReservationDraftService);
  private readonly router = inject(Router);
  private readonly sentDraft = this.reservation.snapshot();
  protected readonly email: string | null = this.sentDraft.email;

  constructor() {
    this.reservation.clear();
  }

  protected editEmail(): void {
    this.reservation.restore(this.sentDraft);
    void this.router.navigateByUrl('/reserver/infos');
  }
}
