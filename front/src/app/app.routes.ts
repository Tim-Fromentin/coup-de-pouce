import { Routes } from '@angular/router';
import { reservationStepGuard } from './features/reservation/reservation-step.guard';

export const routes: Routes = [
  {
    path: '',
    title: 'Coup de pouce',
    loadComponent: () => import('./pages/home/home').then((m) => m.Home),
  },
  {
    path: 'reserver/niveau',
    title: 'Choisir le niveau · Coup de pouce',
    canActivate: [reservationStepGuard],
    loadComponent: () =>
      import('./features/reservation/level-step/level-step').then((m) => m.LevelStep),
  },
  {
    path: 'reserver/matiere',
    title: 'Choisir la matière · Coup de pouce',
    canActivate: [reservationStepGuard],
    loadComponent: () =>
      import('./features/reservation/subject-step/subject-step').then((m) => m.SubjectStep),
  },
  {
    path: 'reserver/creneau',
    title: 'Choisir le créneau · Coup de pouce',
    canActivate: [reservationStepGuard],
    loadComponent: () =>
      import('./features/reservation/slot-step/slot-step').then((m) => m.SlotStep),
  },
  {
    path: 'reserver/infos',
    title: "Informations sur l'élève · Coup de pouce",
    canActivate: [reservationStepGuard],
    loadComponent: () =>
      import('./features/reservation/info-step/info-step').then((m) => m.InfoStep),
  },
  {
    path: 'reserver/recapitulatif',
    title: 'Récapitulatif · Coup de pouce',
    canActivate: [reservationStepGuard],
    loadComponent: () =>
      import('./features/reservation/summary-step/summary-step').then((m) => m.SummaryStep),
  },
  {
    path: 'reserver/verifiez-vos-emails',
    title: 'Vérifiez vos emails · Coup de pouce',
    loadComponent: () =>
      import('./features/reservation/check-email/check-email').then((m) => m.CheckEmail),
  },
  {
    path: 'reservation/confirmer',
    title: 'Confirmation de la réservation · Coup de pouce',
    loadComponent: () =>
      import('./features/reservation/confirmation/confirmation').then((m) => m.Confirmation),
  },
  {
    path: 'reservation/annuler',
    title: 'Annulation du cours · Coup de pouce',
    loadComponent: () =>
      import('./features/cancellation/cancellation/cancellation').then((m) => m.Cancellation),
  },
  {
    path: 'donnees-personnelles',
    title: 'Données personnelles · Coup de pouce',
    loadComponent: () =>
      import('./pages/privacy-policy/privacy-policy').then((m) => m.PrivacyPolicy),
  },
  {
    path: 'mentions-legales',
    title: 'Mentions légales · Coup de pouce',
    loadComponent: () => import('./pages/legal-notice/legal-notice').then((m) => m.LegalNotice),
  },
  {
    path: '**',
    title: 'Page introuvable · Coup de pouce',
    loadComponent: () => import('./pages/not-found/not-found').then((m) => m.NotFound),
  },
];
