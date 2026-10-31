import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormField } from './form-field';

@Component({
  imports: [FormField],
  template: `
    <app-form-field label="Prénom de l'élève" fieldId="first-name" [error]="error()">
      <input id="first-name" type="text" />
    </app-form-field>
  `,
})
class Host {
  readonly error = signal<string | null>(null);
}

describe('FormField', () => {
  it('relie le label au champ et n’affiche pas d’erreur par défaut', async () => {
    const fixture = TestBed.createComponent(Host);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('label')?.getAttribute('for')).toBe('first-name');
    expect(page.querySelector('input#first-name')).not.toBeNull();
    expect(page.querySelector('#first-name-error')).toBeNull();
  });

  it('affiche le message d’erreur avec un id dérivé du champ', async () => {
    const fixture = TestBed.createComponent(Host);
    fixture.componentInstance.error.set('Indiquez le prénom de l’élève.');
    await fixture.whenStable();

    const error = (fixture.nativeElement as HTMLElement).querySelector('#first-name-error');
    expect(error?.textContent).toContain('Indiquez le prénom de l’élève.');
  });
});
