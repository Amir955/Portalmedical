import { Component } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { AccountService } from '../../../core/services/account.service';
import { SpecialiteService } from '../../../core/services/specialite.service';
import { Specialite, resolveSpecialite, searchSpecialites, specialiteLabel } from 'src/models/specialite';

/** Staff sign-up page (médecin or secrétaire). */
@Component({
  selector: 'app-inscription',
  templateUrl: './inscription.component.html',
  styleUrls: ['./inscription.component.css']
})
export class InscriptionComponent {
  readonly minLength = 8;
  readonly today = new Date().toISOString().slice(0, 10);

  inscriptionForm: FormGroup;
  showPassword = false;
  submitting = false;
  /** Shown inside the form until the user edits it. */
  formError = '';
  specialites: Specialite[] = [];

  constructor(
    private formBuilder: FormBuilder,
    private accountService: AccountService,
    private toastr: ToastrService,
    private router: Router,
    specialiteService: SpecialiteService
  ) {
    specialiteService.getAll().subscribe((list) => this.specialites = list);
    this.inscriptionForm = this.formBuilder.group({
      nom: ['', Validators.required],
      prenom: ['', Validators.required],
      age: ['', Validators.required],
      // The slug of a specialty picked from the list (typed text alone is not accepted).
      specialite: ['', [Validators.required, (c: AbstractControl) => !c.value || this.isKnownSpecialty(c.value) ? null : { unknown: true }]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(this.minLength)]],
      // Public sign-up is for doctors; secretaries are created by their doctor.
      role: ['Medecin']
    });
    this.inscriptionForm.valueChanges.subscribe(() => this.formError = '');
  }

  /** Specialty autocomplete: suggestions for what is typed (all of them once one is chosen). */
  specialtySuggestions(value: string | null | undefined): Specialite[] {
    return resolveSpecialite(this.specialites, value) === value && !!value
      ? this.specialites
      : searchSpecialites(this.specialites, value || '');
  }

  /** The field shows the label of the chosen slug, or the text being typed. */
  readonly specialtyDisplay = (value: string | null): string => specialiteLabel(this.specialites, value) || value || '';

  /** On leaving the field, a typed label ("cardiologue") becomes the specialty. */
  resolveSpecialtyText(): void {
    const control = this.inscriptionForm.get('specialite');
    const slug = resolveSpecialite(this.specialites, control.value);
    if (slug) {
      control.setValue(slug);
    }
  }

  get specialtyError(): string {
    return this.inscriptionForm.get('specialite').hasError('unknown')
      ? 'Choisissez une spécialité dans la liste'
      : 'Choisissez votre spécialité';
  }

  private isKnownSpecialty(value: string): boolean {
    return this.specialites.some((s) => s.slug === value);
  }

  get passwordValue(): string {
    return this.inscriptionForm.get('password').value || '';
  }

  get hasMinLength(): boolean {
    return this.passwordValue.length >= this.minLength;
  }

  get hasLetterAndDigit(): boolean {
    return /[A-Za-zÀ-ÿ]/.test(this.passwordValue) && /\d/.test(this.passwordValue);
  }

  showError(name: string): boolean {
    const control = this.inscriptionForm.get(name);
    return control.invalid && (control.dirty || control.touched);
  }

  getErrorEmailMessage(): string {
    const email = this.inscriptionForm.get('email');
    if (email.hasError('required')) {
      return 'Saisissez votre adresse e-mail';
    }
    return email.hasError('email') ? 'Adresse e-mail invalide' : '';
  }

  getErrorPasswordMessage(): string {
    const password = this.inscriptionForm.get('password');
    if (password.hasError('required')) {
      return 'Choisissez un mot de passe';
    }
    return password.hasError('minlength') ? `Au moins ${this.minLength} caractères` : '';
  }

  registerUser(): void {
    if (this.inscriptionForm.invalid || this.submitting) {
      this.inscriptionForm.markAllAsTouched();
      return;
    }

    const value = this.inscriptionForm.value;
    const user = {
      ...value,
      nom: value.nom.trim(),
      prenom: value.prenom.trim(),
      email: value.email.trim()
    };

    this.submitting = true;
    this.formError = '';
    this.accountService.addUserWithoutImage(user).subscribe(
      () => {
        this.submitting = false;
        this.toastr.success('Vous pouvez maintenant vous connecter.', 'Compte créé');
        this.router.navigateByUrl('/connexion');
      },
      error => {
        this.submitting = false;
        if (error && error.status === 409) {
          this.inscriptionForm.get('email').setErrors({ taken: true });
          this.formError = 'Cette adresse e-mail est déjà utilisée. Connectez-vous ou utilisez une autre adresse.';
        } else if (error && error.status === 400) {
          this.formError = 'Vérifiez les informations saisies.';
        } else {
          this.formError = 'Le compte n’a pas pu être créé. Réessayez dans un instant.';
        }
      }
    );
  }
}
