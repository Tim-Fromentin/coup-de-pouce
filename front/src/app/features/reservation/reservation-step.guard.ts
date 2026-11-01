import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { ReservationDraftService } from './reservation-draft.service';

const RESERVATION_STEP_PATHS = [
  '/reserver/niveau',
  '/reserver/matiere',
  '/reserver/creneau',
  '/reserver/infos',
  '/reserver/recapitulatif',
];

export const reservationStepGuard: CanActivateFn = (_route, state) => {
  const draft = inject(ReservationDraftService);
  const router = inject(Router);

  const requestedIndex = RESERVATION_STEP_PATHS.indexOf(state.url.split('?')[0]);
  const reachableIndex = draft.reachableStepIndex();

  if (requestedIndex <= reachableIndex) {
    return true;
  }
  return router.parseUrl(RESERVATION_STEP_PATHS[reachableIndex]);
};
