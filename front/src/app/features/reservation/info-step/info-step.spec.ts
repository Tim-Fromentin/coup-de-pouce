import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { ReservationDraftService } from '../reservation-draft.service';
import { InfoStep } from './info-step';

describe('InfoStep', () => {
  let fixture: ComponentFixture<InfoStep>;
  let draft: ReservationDraftService;
  let page: HTMLElement;
  let navigate: ReturnType<typeof vi.spyOn>;

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [InfoStep],
      providers: [provideRouter([])],
    }).compileComponents();
    draft = TestBed.inject(ReservationDraftService);
    navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    await render();
  });

  async function render(): Promise<void> {
    fixture = TestBed.createComponent(InfoStep);
    page = fixture.nativeElement;
    document.body.append(page);
    await fixture.whenStable();
  }

  afterEach(() => page.remove());

  async function choose(label: string): Promise<void> {
    const option = [...page.querySelectorAll('fieldset label')].find((element) =>
      element.textContent.includes(label),
    );
    option?.querySelector('input')?.click();
    await fixture.whenStable();
  }

  function type(id: string, value: string): void {
    const input = page.querySelector<HTMLInputElement>('#' + id)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  async function submit(): Promise<void> {
    page.querySelector('form')?.dispatchEvent(new Event('submit'));
    await fixture.whenStable();
  }

  async function fillAndSubmit(
    values: { firstName?: string; email?: string; consent?: boolean } = {},
  ): Promise<void> {
    const { firstName = 'Inès', email = 'parent@example.org', consent = true } = values;
    await choose('Mon enfant');
    type('first-name', firstName);
    type('email', email);
    if (consent) {
      page.querySelector<HTMLInputElement>('#consent')?.click();
    }
    await submit();
  }

  function expectNothingSaved(): void {
    expect(draft.isAdult()).toBeNull();
    expect(draft.firstName()).toBeNull();
    expect(draft.email()).toBeNull();
    expect(draft.consent()).toBe(false);
    expect(navigate).not.toHaveBeenCalled();
  }

  it('enregistre les informations sans espaces autour et mène au récapitulatif', async () => {
    await fillAndSubmit({ firstName: '  Inès  ' });

    expect(draft.isAdult()).toBe(false);
    expect(draft.firstName()).toBe('Inès');
    expect(draft.email()).toBe('parent@example.org');
    expect(draft.consent()).toBe(true);
    expect(navigate).toHaveBeenCalledWith('/reserver/recapitulatif');
  });

  it('demande qui vient au cours si rien n’est choisi', async () => {
    await submit();

    expect(page.querySelector('#is-adult-error')?.textContent).toContain(
      'Indiquez qui vient au cours.',
    );
    expect(page.querySelector('#first-name')).toBeNull();
    expectNothingSaved();
  });

  it.each(['', '   '])('refuse un prénom vide ou fait d’espaces (« %s »)', async (firstName) => {
    await fillAndSubmit({ firstName });

    expect(page.querySelector('#first-name-error')?.textContent).toBe('Saisissez un prénom.');
    expectNothingSaved();
  });

  it('refuse un prénom de plus de 100 caractères', async () => {
    await fillAndSubmit({ firstName: 'a'.repeat(101) });

    expect(page.querySelector('#first-name-error')?.textContent).toBe(
      'Saisissez un prénom de 100 caractères au plus.',
    );
    expectNothingSaved();
  });

  it('accepte un prénom de 100 caractères', async () => {
    await fillAndSubmit({ firstName: 'a'.repeat(100) });

    expect(draft.firstName()).toBe('a'.repeat(100));
    expect(navigate).toHaveBeenCalledOnce();
  });

  it.each([
    ['', 'Saisissez une adresse email.'],
    ['parent', 'Saisissez une adresse email valide'],
    ['parent@', 'Saisissez une adresse email valide'],
  ])('refuse l’email « %s »', async (email, message) => {
    await fillAndSubmit({ email });

    expect(page.querySelector('#email-error')?.textContent).toContain(message);
    expectNothingSaved();
  });

  it('refuse de continuer sans accepter la politique de confidentialité', async () => {
    await fillAndSubmit({ consent: false });

    expect(page.querySelector('#consent-error')?.textContent).toContain(
      'Acceptez la politique de confidentialité pour continuer.',
    );
    expectNothingSaved();
  });

  it('change les libellés selon que l’élève est mineur ou majeur', async () => {
    const labels = () =>
      [...page.querySelectorAll('app-form-field label')].map((label) => label.textContent);

    await choose('Mon enfant');
    expect(labels()).toEqual(["Prénom de l'enfant", 'Email du parent']);

    await choose('Moi, je suis majeur');
    expect(labels()).toEqual(['Votre prénom', 'Votre email']);
  });

  it('garde un prénom contenant du HTML comme du texte', async () => {
    const firstName = '<script>alert(1)</script>';
    page.remove();
    draft.saveStudentInfo(false, firstName, 'parent@example.org', true);
    await render();

    expect(page.querySelector<HTMLInputElement>('#first-name')?.value).toBe(firstName);
    expect(page.querySelector('script')).toBeNull();
  });
});
