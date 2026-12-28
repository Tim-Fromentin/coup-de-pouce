import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { ReservationDraft, ReservationDraftService } from '../reservation-draft.service';
import { CheckEmail } from './check-email';

const DRAFT: ReservationDraft = {
  level: { id: 'level-1', name: 'CP' },
  subject: { id: 'subject-1', name: 'Mathématiques' },
  slot: {
    startAt: '2026-11-04T13:00:00Z',
    endAt: '2026-11-04T14:00:00Z',
    location: {
      id: 'location-1',
      name: 'Médiathèque',
      address: '1 place de la Mairie',
      postalCode: '00000',
      city: 'Exempleville',
    },
  },
  isAdult: false,
  firstName: 'Inès',
  email: 'parent@example.org',
  consent: true,
};

describe('CheckEmail', () => {
  let fixture: ComponentFixture<CheckEmail>;
  let draft: ReservationDraftService;
  let page: HTMLElement;

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [CheckEmail],
      providers: [provideRouter([])],
    }).compileComponents();
    draft = TestBed.inject(ReservationDraftService);
  });

  async function render(): Promise<void> {
    fixture = TestBed.createComponent(CheckEmail);
    page = fixture.nativeElement;
    await fixture.whenStable();
  }

  it('affiche l’email puis vide le brouillon et sa sauvegarde', async () => {
    draft.restore(DRAFT);
    await render();

    expect(page.textContent).toContain('parent@example.org');
    expect(draft.email()).toBeNull();
    expect(JSON.stringify(sessionStorage)).not.toContain('parent@example.org');
  });

  it('retrouve les choix et mène à /reserver/infos au clic sur « Je me suis trompé d’email »', async () => {
    draft.restore(DRAFT);
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    await render();

    page.querySelector<HTMLButtonElement>('button')?.click();

    expect(draft.snapshot()).toEqual(DRAFT);
    expect(navigate).toHaveBeenCalledWith('/reserver/infos');
  });

  it('ne propose pas de corriger l’email après un rechargement de la page', async () => {
    await render();

    expect(page.textContent).toContain('Un lien vous a été envoyé par email.');
    expect(page.querySelector('button')).toBeNull();
  });
});
