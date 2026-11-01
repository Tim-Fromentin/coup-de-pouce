import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { ReservationDraftService } from './reservation-draft.service';
import { reservationStepGuard } from './reservation-step.guard';

@Component({ template: '' })
class EmptyScreen {}

describe('reservationStepGuard', () => {
  let router: Router;
  let draft: ReservationDraftService;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter(
          ['niveau', 'matiere', 'creneau', 'infos', 'recapitulatif'].map((step) => ({
            path: `reserver/${step}`,
            canActivate: [reservationStepGuard],
            component: EmptyScreen,
          })),
        ),
      ],
    });
    router = TestBed.inject(Router);
    draft = TestBed.inject(ReservationDraftService);
  });

  it('laisse toujours accéder au choix du niveau', async () => {
    await router.navigateByUrl('/reserver/niveau');

    expect(router.url).toBe('/reserver/niveau');
  });

  it('renvoie au niveau si on va au créneau sans rien avoir choisi', async () => {
    await router.navigateByUrl('/reserver/creneau');

    expect(router.url).toBe('/reserver/niveau');
  });

  it('renvoie à la matière si le niveau est choisi mais pas la matière', async () => {
    draft.selectLevel({ id: 'level-cp', name: 'CP' });

    await router.navigateByUrl('/reserver/recapitulatif');

    expect(router.url).toBe('/reserver/matiere');
  });

  it('laisse revenir à une étape déjà faite', async () => {
    draft.selectLevel({ id: 'level-cp', name: 'CP' });
    draft.selectSubject({ id: 'subject-maths', name: 'Mathématiques' });

    await router.navigateByUrl('/reserver/niveau');

    expect(router.url).toBe('/reserver/niveau');
  });
});
