import { Component, computed, inject } from '@angular/core';
import { Router } from '@angular/router';
import { BottomActions } from '../../../shared/bottom-actions/bottom-actions';
import { ReservationSteps } from '../../../shared/reservation-steps/reservation-steps';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ReservationDraftService } from '../reservation-draft.service';
import { FormField } from '../../../shared/form-field/form-field';
import { toSignal } from '@angular/core/rxjs-interop';

const FIRST_NAME_MAX_LENGTH = 100;

@Component({
  imports: [ReservationSteps, BottomActions, ReactiveFormsModule, FormField],
  selector: 'app-info-step',
  styleUrl: './info-step.css',
  templateUrl: './info-step.html',
})
export class InfoStep {
  private readonly formBuilder = inject(FormBuilder);
  private readonly router = inject(Router);
  protected readonly reservation = inject(ReservationDraftService);

  protected readonly form = this.formBuilder.group({
    isAdult: this.formBuilder.control<boolean | null>(
      this.reservation.isAdult(),
      Validators.required,
    ),
    firstName: this.formBuilder.nonNullable.control<string>(this.reservation.firstName() ?? '', [
      Validators.required,
      Validators.pattern(/\S/),
      Validators.maxLength(FIRST_NAME_MAX_LENGTH),
    ]),
    email: this.formBuilder.nonNullable.control<string>(this.reservation.email() ?? '', [
      Validators.required,
      Validators.email,
    ]),
    consent: this.formBuilder.nonNullable.control(
      this.reservation.consent(),
      Validators.requiredTrue,
    ),
  });
  protected readonly isAdult = toSignal(this.form.controls.isAdult.valueChanges, {
    initialValue: this.form.controls.isAdult.value,
  });
  protected readonly firstNameLabel = computed(() =>
    this.isAdult() === true ? 'Votre prénom' : "Prénom de l'enfant",
  );

  protected readonly emailLabel = computed(() =>
    this.isAdult() === true ? 'Votre email' : 'Email du parent',
  );

  protected submit(): void {
    if (this.form.invalid || this.form.controls.isAdult.value === null) {
      this.form.markAllAsTouched();
      return;
    }
    this.reservation.saveStudentInfo(
      this.form.controls.isAdult.value,
      this.form.controls.firstName.value.trim(),
      this.form.controls.email.value.trim(),
      this.form.controls.consent.value,
    );
    void this.router.navigateByUrl('/reserver/recapitulatif');
  }

  protected emailError(): string | null {
    const email = this.form.controls.email;
    if (!email.touched) {
      return null;
    }
    if (email.hasError('required')) {
      return 'Saisissez une adresse email.';
    }
    if (email.hasError('email')) {
      return 'Saisissez une adresse email valide, par exemple nom@exemple.fr.';
    }
    return null;
  }

  protected firstNameError(): string | null {
    const firstName = this.form.controls.firstName;
    if (!firstName.touched) {
      return null;
    }
    if (firstName.hasError('required')) {
      return 'Saisissez un prénom.';
    }
    if (firstName.hasError('pattern')) {
      return 'Saisissez un prénom.';
    }
    if (firstName.hasError('maxlength')) {
      return `Saisissez un prénom de ${FIRST_NAME_MAX_LENGTH} caractères au plus.`;
    }
    return null;
  }
}
