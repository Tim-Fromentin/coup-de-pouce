import { Component, computed, inject } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterOutlet } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { filter, map } from 'rxjs';
import { Location } from '@angular/common';
import { InstanceService } from '../instance.service';
import { ReservationAside } from '../../features/reservation/reservation-aside/reservation-aside';

const PAGES_WITHOUT_BACK_BUTTON = ['/', '/reservation/confirmer', '/reservation/annuler'];

const RESERVATION_STEPS = [
  { label: 'Classe', path: '/reserver/niveau' },
  { label: 'Matière', path: '/reserver/matiere' },
  { label: 'Créneau', path: '/reserver/creneau' },
  { label: 'Infos', path: '/reserver/infos' },
  { label: 'Récapitulatif', path: '/reserver/recapitulatif' },
];

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink, ReservationAside],
  templateUrl: './layout.html',
})
export class Layout {
  private readonly router = inject(Router);
  private readonly location = inject(Location);

  protected readonly instance = inject(InstanceService).instance;

  private readonly currentPath = toSignal(
    this.router.events.pipe(
      filter((event) => event instanceof NavigationEnd),
      map((event) => event.urlAfterRedirects.split('?')[0]),
    ),
  );

  protected readonly steps = RESERVATION_STEPS;

  protected readonly showButton = computed(() => {
    const path = this.currentPath();
    return path !== undefined && !PAGES_WITHOUT_BACK_BUTTON.includes(path);
  });

  protected readonly currentStepIndex = computed(() =>
    RESERVATION_STEPS.findIndex((step) => step.path === this.currentPath()),
  );

  // Pas d'encart sur le récapitulatif, qui affiche déjà tous les choix
  protected readonly showAside = computed(() => {
    const index = this.currentStepIndex();
    return index >= 0 && index < RESERVATION_STEPS.length - 1;
  });

  protected goBack(): void {
    this.location.back();
  }
}
