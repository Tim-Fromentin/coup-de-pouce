import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReservationDraftService } from '../reservation-draft.service';
import { ReservationAside } from './reservation-aside';

describe('ReservationAside', () => {
  let fixture: ComponentFixture<ReservationAside>;
  let draft: ReservationDraftService;

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({ imports: [ReservationAside] }).compileComponents();
    draft = TestBed.inject(ReservationDraftService);
    fixture = TestBed.createComponent(ReservationAside);
    await fixture.whenStable();
  });

  function values(): string[] {
    const page = fixture.nativeElement as HTMLElement;
    return [...page.querySelectorAll('dd')].map((value) => value.textContent.trim());
  }

  it('affiche « À choisir » tant que rien n’est choisi', () => {
    expect(values()).toEqual(['À choisir', 'À choisir', 'À choisir', 'À choisir']);
  });

  it('se remplit au fur et à mesure des choix', async () => {
    draft.selectLevel({ id: 'level-1', name: 'CP' });
    draft.selectSubject({ id: 'subject-1', name: 'Mathématiques' });
    await fixture.whenStable();

    expect(values()).toEqual(['CP', 'Mathématiques', 'À choisir', 'À choisir']);
  });

  it('affiche le créneau en heure de Paris, avec son lieu', async () => {
    draft.selectSlot({
      startAt: '2026-11-04T13:00:00Z',
      endAt: '2026-11-04T14:00:00Z',
      location: {
        id: 'location-1',
        name: 'Médiathèque',
        address: '1 place de la Mairie',
        postalCode: '00000',
        city: 'Exempleville',
      },
    });
    await fixture.whenStable();

    expect(values()[2]).toContain('mercredi 4 novembre');
    expect(values()[2]).toContain('14:00');
    expect(values()[3]).toBe('Médiathèque, 1 place de la Mairie');
  });

  it('n’affiche ni le prénom ni l’email', async () => {
    draft.saveStudentInfo(true, 'Inès', 'ines@example.org', true);
    await fixture.whenStable();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).not.toContain('Inès');
    expect(text).not.toContain('ines@example.org');
  });
});
