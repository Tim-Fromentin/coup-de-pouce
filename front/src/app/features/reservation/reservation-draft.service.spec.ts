import { TestBed } from '@angular/core/testing';
import { ReservationDraftService, Slot } from './reservation-draft.service';

const CP = { id: 'level-cp', name: 'CP' };
const CE1 = { id: 'level-ce1', name: 'CE1' };
const MATHS = { id: 'subject-maths', name: 'Mathématiques' };
const FRENCH = { id: 'subject-french', name: 'Français' };
const SLOT: Slot = {
  startAt: '2026-11-04T13:00:00Z',
  endAt: '2026-11-04T14:00:00Z',
  location: {
    id: '00000000-0000-0000-0003-000000000001',
    name: 'Médiathèque',
    address: '1 place Gambetta',
    postalCode: '45000',
    city: 'Orléans',
  },
};

describe('ReservationDraftService', () => {
  beforeEach(() => sessionStorage.clear());

  function createService(): ReservationDraftService {
    TestBed.resetTestingModule();
    return TestBed.inject(ReservationDraftService);
  }

  it('commence vide, avec seule la première étape accessible', () => {
    const draft = createService();

    expect(draft.level()).toBeNull();
    expect(draft.reachableStepIndex()).toBe(0);
  });

  it('ouvre les étapes une à une, jusqu’au récapitulatif même pour un mineur', () => {
    const draft = createService();

    draft.selectLevel(CP);
    expect(draft.reachableStepIndex()).toBe(1);
    draft.selectSubject(MATHS);
    expect(draft.reachableStepIndex()).toBe(2);
    draft.selectSlot(SLOT);
    expect(draft.reachableStepIndex()).toBe(3);
    draft.selectIsAdult(false);
    expect(draft.reachableStepIndex()).toBe(3);
    draft.saveStudentInfo(false, 'Léa', 'parent@example.com', true);
    expect(draft.reachableStepIndex()).toBe(4);
  });

  it('garde le majeur ou non, le prénom et l’email de l’élève', () => {
    const draft = createService();

    draft.saveStudentInfo(true, 'Léa', 'lea@example.com', true);

    expect(draft.isAdult()).toBe(true);
    expect(draft.firstName()).toBe('Léa');
    expect(draft.email()).toBe('lea@example.com');
    expect(draft.consent()).toBe(true);
  });

  it('bloque le récapitulatif tant que la politique de confidentialité n’est pas acceptée', () => {
    const draft = createService();
    draft.selectLevel(CP);
    draft.selectSubject(MATHS);
    draft.selectSlot(SLOT);

    draft.saveStudentInfo(true, 'Léa', 'lea@example.com', false);

    expect(draft.reachableStepIndex()).toBe(3);
  });

  it('efface la matière et le créneau quand on change de niveau, mais garde le majeur ou non', () => {
    const draft = createService();
    draft.selectLevel(CP);
    draft.selectSubject(MATHS);
    draft.selectSlot(SLOT);
    draft.selectIsAdult(true);

    draft.selectLevel(CE1);

    expect(draft.level()).toEqual(CE1);
    expect(draft.subject()).toBeNull();
    expect(draft.slot()).toBeNull();
    expect(draft.isAdult()).toBe(true);
  });

  it('garde la suite quand on rechoisit le même niveau', () => {
    const draft = createService();
    draft.selectLevel(CP);
    draft.selectSubject(MATHS);
    draft.selectSlot(SLOT);

    draft.selectLevel(CP);

    expect(draft.subject()).toEqual(MATHS);
    expect(draft.slot()).toEqual(SLOT);
  });

  it('efface le créneau quand on change de matière, mais garde le niveau', () => {
    const draft = createService();
    draft.selectLevel(CP);
    draft.selectSubject(MATHS);
    draft.selectSlot(SLOT);

    draft.selectSubject(FRENCH);

    expect(draft.level()).toEqual(CP);
    expect(draft.slot()).toBeNull();
  });

  it('retrouve les choix après un rechargement de la page', () => {
    const draft = createService();
    draft.selectLevel(CP);
    draft.selectSubject(MATHS);

    const reloaded = createService();

    expect(reloaded.level()).toEqual(CP);
    expect(reloaded.subject()).toEqual(MATHS);
  });

  it('repart de zéro si la sauvegarde est illisible', () => {
    sessionStorage.setItem('coup-de-pouce.reservation-draft', '{pas du json');

    const draft = createService();

    expect(draft.level()).toBeNull();
  });

  it('vide le parcours, y compris la sauvegarde', () => {
    const draft = createService();
    draft.selectLevel(CP);

    draft.clear();

    expect(draft.level()).toBeNull();
    expect(createService().level()).toBeNull();
  });

  it('retrouve tout le parcours après une restauration, y compris la sauvegarde', () => {
    const draft = createService();
    draft.selectLevel(CP);
    draft.selectSubject(MATHS);
    draft.selectSlot(SLOT);
    draft.saveStudentInfo(false, 'Inès', 'parent@example.org', true);
    const snapshot = draft.snapshot();
    draft.clear();

    draft.restore(snapshot);

    expect(draft.snapshot()).toEqual(snapshot);
    expect(createService().snapshot()).toEqual(snapshot);
  });
});
