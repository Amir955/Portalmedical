import { Component, OnInit, ViewChild } from '@angular/core';
import { MatCalendar, MatCalendarCellCssClasses } from '@angular/material/datepicker';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { UserEntity } from '../../../models/userEntity';
import { AccountService } from '../../core/services/account.service';
import { RendezVousService } from '../../core/services/rendez-vous.service';
import { CalendrierPublic, Creneaux, PlanningService } from '../../core/services/planning.service';
import { doctorSpecialty, doctorSpecialtySlug, specialtyFilterOptions } from '../landing/landing.data';

@Component({
  selector: 'app-demande-rendez-vous',
  templateUrl: './demande-rendez-vous.component.html',
  styleUrls: ['./demande-rendez-vous.component.css']
})
export class DemandeRendezVousComponent implements OnInit {
  ajoutRDVform: FormGroup = new FormGroup({});
  medecins: UserEntity[] = [];
  filteredMedecins: UserEntity[] = [];
  /** Taken times per "doctorId|yyyy-MM-dd", loaded from the public endpoint. */
  private takenSlots: { [key: string]: string[] } = {};
  calendarDate: Date = this.getStartOfDay(new Date());

  /** Each doctor's bookable times per "doctorId|yyyy-MM-dd" (their opening hours and days off). */
  private planning: { [key: string]: Creneaux } = {};
  /** Open weekdays and days off per doctor, to mark the calendar. */
  private calendriers: { [doctorId: number]: CalendrierPublic } = {};
  @ViewChild(MatCalendar) calendar?: MatCalendar<Date>;

  /** Greys out days the doctor does not work and days off. */
  readonly dateFilter = (date: Date | null): boolean => !date || !this.closedReason(date);

  /** "cal-conge" on days off, "cal-ferme" on days the doctor does not work. */
  readonly dateClass = (date: Date): MatCalendarCellCssClasses => {
    const reason = this.closedReason(date);
    return reason ? 'cal-' + reason : '';
  }

  /** Specialties of the listed doctors: value = slug, label shown. */
  specialtyOptions: { value: string; label: string }[] = [];
  locationOptions: string[] = [];

  selectedDoctor: UserEntity | null = null;
  filterQuery = '';
  selectedSpecialty = 'all';
  selectedLocation = 'all';
  submitting = false;
  /** Shown above the submit button until the form is edited. */
  formError = '';
  formErrorTitle = '';
  readonly timezoneLabel = this.buildTimezoneLabel();

  readonly minDate = this.getTodayString();
  readonly minCalendarDate = this.getStartOfDay(new Date());

  constructor(
    private fb: FormBuilder,
    private userService: AccountService,
    private rdvService: RendezVousService,
    private planningService: PlanningService,
    private toastr: ToastrService,
    private route: ActivatedRoute
  ) { }

  ngOnInit(): void {
    this.ajoutRDVform = this.fb.group({
      patientNom: ['', [Validators.required, Validators.maxLength(60)]],
      patientPrenom: ['', [Validators.required, Validators.maxLength(60)]],
      patientDateNaissance: ['', Validators.required],
      patientTelephone: ['', [Validators.required, Validators.pattern(/^\+?[0-9 ()-]{8,20}$/)]],
      patientEmail: ['', [Validators.required, Validators.email]],
      user: ['', Validators.required],
      date: [this.minDate, Validators.required],
      heure: ['', Validators.required]
    });

    const dateControl = this.ajoutRDVform.get('date');
    if (dateControl) {
      dateControl.valueChanges.subscribe(() => {
        this.syncCalendarDate();
        this.loadTakenSlots(this.filteredMedecins);
        this.syncSelectedSlot();
      });
    }

    this.ajoutRDVform.valueChanges.subscribe(() => this.formError = '');
    this.getAllMedecin();
  }

  /** Date of birth as typed ("jj/mm/aaaa"); the form keeps yyyy-MM-dd once it is complete and valid. */
  birthText = '';
  birthError = '';
  readonly maxBirthDate = new Date();
  readonly minBirthDate = new Date(1900, 0, 1);

  /** The picker opens on the typed date, or around 1990 to keep the year list short. */
  get birthStartAt(): Date {
    const control = this.ajoutRDVform.get('patientDateNaissance');
    return control && control.value ? new Date(control.value + 'T00:00:00') : new Date(1990, 0, 1);
  }

  /** Date chosen in the calendar: shown as jj/mm/aaaa in the field. */
  onBirthPicked(date: Date | null): void {
    if (!date) {
      return;
    }
    const pad = (n: number) => (n < 10 ? '0' + n : String(n));
    this.birthText = `${pad(date.getDate())}/${pad(date.getMonth() + 1)}/${date.getFullYear()}`;
    this.birthError = '';
    const control = this.ajoutRDVform.get('patientDateNaissance');
    if (control) {
      control.setValue(this.toDateInputValue(date));
      control.markAsTouched();
    }
  }

  /** Types digits only; the slashes are added automatically. */
  onBirthInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    const digits = input.value.replace(/\D/g, '').slice(0, 8);
    let text = digits;
    if (digits.length > 4) {
      text = digits.slice(0, 2) + '/' + digits.slice(2, 4) + '/' + digits.slice(4);
    } else if (digits.length > 2) {
      text = digits.slice(0, 2) + '/' + digits.slice(2);
    }
    this.birthText = text;
    input.value = text;
    this.birthError = '';

    const control = this.ajoutRDVform.get('patientDateNaissance');
    if (!control) {
      return;
    }
    if (digits.length < 8) {
      control.setValue('');
      return;
    }
    const day = +digits.slice(0, 2);
    const month = +digits.slice(2, 4);
    const year = +digits.slice(4);
    const date = new Date(year, month - 1, day);
    const real = date.getFullYear() === year && date.getMonth() === month - 1 && date.getDate() === day;
    if (!real) {
      this.birthError = 'Cette date n’existe pas.';
      control.setValue('');
    } else if (date > new Date() || year < 1900) {
      this.birthError = 'Vérifiez l’année de naissance.';
      control.setValue('');
    } else {
      control.setValue(this.toDateInputValue(date));
    }
  }

  onBirthBlur(): void {
    const control = this.ajoutRDVform.get('patientDateNaissance');
    if (control) {
      control.markAsTouched();
    }
    if (this.birthText && this.birthText.length < 10 && !this.birthError) {
      this.birthError = 'Format attendu : jj/mm/aaaa.';
    }
  }

  private setFormError(message: string, title = 'Demande non envoyée'): void {
    this.formError = message;
    this.formErrorTitle = title;
  }

  get selectedDate(): string {
    const control = this.ajoutRDVform.get('date');
    return control ? (control.value || '') : '';
  }

  get selectedSlot(): string {
    const control = this.ajoutRDVform.get('heure');
    return control ? (control.value || '') : '';
  }

  get selectedMonthLabel(): string {
    const label = this.calendarDate.toLocaleDateString('fr-FR', {
      month: 'long',
      year: 'numeric'
    });

    return label.charAt(0).toUpperCase() + label.slice(1);
  }

  getAllMedecin(): void {
    this.userService.getuserByRole('Medecin').subscribe((data) => {
      this.medecins = (data || []).slice().sort((a, b) =>
        this.getDoctorDisplayName(a).localeCompare(this.getDoctorDisplayName(b))
      );
      this.specialtyOptions = specialtyFilterOptions(this.medecins);
      this.locationOptions = this.buildUniqueOptions(this.medecins.map((doctor) => this.getDoctorLocation(doctor)));
      this.applyFilters();
      this.applyLinkParams();
    });
  }

  /** Filters and doctor sent by the home page (?q, ?specialite, ?ville, ?medecin, ?date). */
  private applyLinkParams(): void {
    const params = this.route.snapshot.queryParamMap;
    const q = params.get('q');
    const specialite = params.get('specialite');
    const ville = params.get('ville');
    if (q) {
      this.filterQuery = q;
    }
    if (specialite && this.specialtyOptions.some((option) => option.value === specialite)) {
      this.selectedSpecialty = specialite;
    }
    if (ville && this.locationOptions.indexOf(ville) !== -1) {
      this.selectedLocation = ville;
    }
    if (q || specialite || ville) {
      this.applyFilters();
    }

    const date = params.get('date');
    if (date && /^\d{4}-\d{2}-\d{2}$/.test(date) && date >= this.minDate) {
      this.ajoutRDVform.patchValue({ date });
    }
    const doctorId = Number(params.get('medecin'));
    const doctor = doctorId ? this.medecins.find((d) => d.id === doctorId) : null;
    if (doctor) {
      this.selectDoctor(doctor);
      setTimeout(() => {
        const scheduler = document.querySelector('.scheduler-shell');
        if (scheduler) {
          scheduler.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
      }, 300);
    }
  }

  /** Fetches the taken times of these doctors for the selected date (cached per day). */
  loadTakenSlots(doctors: UserEntity[], force = false): void {
    const date = this.selectedDate;
    if (!date) {
      return;
    }

    (doctors || []).forEach((doctor) => {
      const key = this.slotKey(doctor.id, date);
      if (!this.planning[key]) {
        this.planningService.getCreneaux(doctor.id, date).subscribe(
          (creneaux) => {
            this.planning[key] = creneaux;
            this.syncSelectedSlot();
          },
          () => { /* keeps "no slot" until the next date change */ }
        );
      }
      if (!force && this.takenSlots[key]) {
        return;
      }
      this.rdvService.getTakenSlots(doctor.id, date).subscribe(
        (slots) => {
          this.takenSlots[key] = slots || [];
          this.syncSelectedSlot();
        },
        () => {
          this.takenSlots[key] = this.takenSlots[key] || [];
        }
      );
    });
  }

  applyFilters(): void {
    const query = this.normalize(this.filterQuery);

    this.filteredMedecins = this.medecins.filter((doctor) => {
      const specialty = this.getDoctorSpecialty(doctor);
      const location = this.getDoctorLocation(doctor);
      const haystack = this.normalize([
        doctor.nom,
        doctor.prenom,
        doctor.email,
        doctor.cin,
        doctor.numtelephone,
        doctor.ville,
        doctor.gouvernerat,
        specialty
      ].join(' '));

      const matchesQuery = !query || haystack.indexOf(query) !== -1;
      const matchesSpecialty = this.selectedSpecialty === 'all' || doctorSpecialtySlug(doctor) === this.selectedSpecialty;
      const matchesLocation = this.selectedLocation === 'all' || location === this.selectedLocation;

      return matchesQuery && matchesSpecialty && matchesLocation;
    });

    if (this.selectedDoctor && !this.filteredMedecins.some((doctor) => doctor.id === this.selectedDoctor.id)) {
      this.clearSelectedDoctor();
    }

    this.loadTakenSlots(this.filteredMedecins);
  }

  resetFilters(): void {
    this.filterQuery = '';
    this.selectedSpecialty = 'all';
    this.selectedLocation = 'all';
    this.applyFilters();
  }

  selectDoctor(doctor: UserEntity): void {
    this.selectedDoctor = doctor;
    this.ajoutRDVform.patchValue({
      user: doctor.id,
      heure: ''
    });
    this.loadTakenSlots([doctor], true);
    this.loadCalendrier(doctor);
  }

  private loadCalendrier(doctor: UserEntity): void {
    const apply = () => {
      // Starts on the first day the doctor actually receives.
      if (this.selectedDoctor === doctor && this.closedReason(this.calendarDate)) {
        const next = this.nextOpenDate(this.calendarDate);
        if (next) {
          this.onCalendarDateChange(next);
        }
      }
      setTimeout(() => this.calendar && this.calendar.updateTodaysDate());
    };
    if (this.calendriers[doctor.id]) {
      apply();
      return;
    }
    this.planningService.getCalendrier(doctor.id).subscribe(
      (calendrier) => {
        this.calendriers[doctor.id] = calendrier;
        apply();
      },
      () => { /* the calendar simply stays unmarked */ }
    );
  }

  /** "conge", "ferme" or '' for the selected doctor on that day. */
  closedReason(date: Date): '' | 'conge' | 'ferme' {
    const calendrier = this.selectedDoctor ? this.calendriers[this.selectedDoctor.id] : null;
    if (!calendrier || !date) {
      return '';
    }
    if (this.congeOn(date)) {
      return 'conge';
    }
    const weekday = date.getDay() === 0 ? 7 : date.getDay();
    return calendrier.joursOuverts.indexOf(weekday) === -1 ? 'ferme' : '';
  }

  private congeOn(date: Date): { dateDebut: string; dateFin: string; motif: string | null } | null {
    const calendrier = this.selectedDoctor ? this.calendriers[this.selectedDoctor.id] : null;
    if (!calendrier) {
      return null;
    }
    const value = this.toDateInputValue(date);
    return calendrier.conges.find((c) => c.dateDebut <= value && value <= c.dateFin) || null;
  }

  /** First day after this one when the doctor receives (within a year). */
  nextOpenDate(from: Date): Date | null {
    const calendrier = this.selectedDoctor ? this.calendriers[this.selectedDoctor.id] : null;
    if (!calendrier || !calendrier.joursOuverts.length) {
      return null;
    }
    const day = this.getStartOfDay(from);
    for (let i = 0; i < 366; i++) {
      if (!this.closedReason(day)) {
        return new Date(day);
      }
      day.setDate(day.getDate() + 1);
    }
    return null;
  }

  /** Upcoming days off of the selected doctor, for the legend under the calendar. */
  get upcomingConges(): { dateDebut: string; dateFin: string; motif: string | null }[] {
    const calendrier = this.selectedDoctor ? this.calendriers[this.selectedDoctor.id] : null;
    return calendrier ? calendrier.conges.slice(0, 3) : [];
  }

  /** "du 10 au 12 novembre" / "le 10 novembre". */
  congePeriod(c: { dateDebut: string; dateFin: string }): string {
    const fmt = (v: string, year: boolean) => new Date(v + 'T00:00:00').toLocaleDateString('fr-FR',
      year ? { day: 'numeric', month: 'long', year: 'numeric' } : { day: 'numeric', month: 'long' });
    return c.dateDebut === c.dateFin ? 'le ' + fmt(c.dateDebut, true) : `du ${fmt(c.dateDebut, false)} au ${fmt(c.dateFin, true)}`;
  }

  capitalize(text: string): string {
    return text ? text.charAt(0).toUpperCase() + text.slice(1) : text;
  }

  /** The selected day is closed: why, in a sentence for the patient. */
  get closedTitle(): string {
    const date = new Date(this.selectedDate + 'T00:00:00');
    const conge = this.congeOn(date);
    if (conge) {
      return 'Le cabinet est en congé ' + this.congePeriod(conge);
    }
    return 'Le cabinet ne reçoit pas le ' + date.toLocaleDateString('fr-FR', { weekday: 'long' });
  }

  get closedMotif(): string {
    const conge = this.congeOn(new Date(this.selectedDate + 'T00:00:00'));
    return conge && conge.motif ? conge.motif : '';
  }

  /** The selected day is closed (planning loaded and no consultation). */
  get selectedDayClosed(): boolean {
    return !!this.selectedClosedLabel || (!!this.selectedDate && !!this.closedReason(new Date(this.selectedDate + 'T00:00:00')));
  }

  get nextOpenLabel(): string {
    const next = this.selectedDate ? this.nextOpenDate(new Date(this.selectedDate + 'T00:00:00')) : null;
    return next ? next.toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' }) : '';
  }

  goToNextOpenDay(): void {
    const next = this.nextOpenDate(new Date(this.selectedDate + 'T00:00:00'));
    if (next) {
      this.onCalendarDateChange(next);
      if (this.calendar) {
        this.calendar.activeDate = next;
      }
    }
  }

  clearSelectedDoctor(): void {
    this.selectedDoctor = null;
    this.ajoutRDVform.patchValue({
      user: '',
      heure: ''
    });
  }

  selectSlot(slot: string): void {
    if (!this.selectedDoctor || this.isSlotUnavailableForDoctor(this.selectedDoctor, this.selectedDate, slot)) {
      return;
    }

    this.ajoutRDVform.patchValue({ heure: slot });
  }

  onCalendarDateChange(date: Date | null): void {
    if (!date) {
      return;
    }

    this.calendarDate = this.getStartOfDay(date);
    this.ajoutRDVform.patchValue({
      date: this.toDateInputValue(this.calendarDate),
      heure: ''
    });
  }

  ajoutRdv(): void {
    if (!this.selectedDoctor) {
      this.setFormError('Choisissez d’abord un médecin.');
      return;
    }

    if (this.ajoutRDVform.invalid) {
      this.ajoutRDVform.markAllAsTouched();
      this.setFormError('Complétez vos coordonnées et choisissez un créneau.', 'Demande incomplète');
      return;
    }

    if (this.isSlotUnavailableForDoctor(this.selectedDoctor, this.selectedDate, this.selectedSlot)) {
      this.setFormError('Ce créneau vient d’être pris. Choisissez une autre heure.', 'Créneau indisponible');
      return;
    }

    const appointmentDate = new Date(this.selectedDate + 'T' + this.selectedSlot + ':00');
    const formValue = this.ajoutRDVform.value;
    const payload: any = {
      patientNom: formValue.patientNom.trim(),
      patientPrenom: formValue.patientPrenom.trim(),
      patientDateNaissance: formValue.patientDateNaissance,
      patientTelephone: formValue.patientTelephone.trim(),
      patientEmail: formValue.patientEmail.trim(),
      user: { id: this.selectedDoctor.id },
      dateOfApt: appointmentDate
    };
    const doctor = this.selectedDoctor;

    this.submitting = true;
    this.formError = '';
    this.rdvService.demandeRDV(payload).subscribe(
      () => {
        this.submitting = false;
        this.toastr.success(
          'Votre demande a été envoyée. Vous recevrez la réponse du médecin par e-mail.',
          'Demande envoyée',
          { timeOut: 9000 }
        );
        this.ajoutRDVform.patchValue({ heure: '' });
        this.loadTakenSlots([doctor], true);
      },
      (error) => {
        this.submitting = false;
        if (error && error.status === 409) {
          this.setFormError('Ce créneau vient d’être réservé. Choisissez une autre heure.', 'Créneau indisponible');
          this.ajoutRDVform.patchValue({ heure: '' }, { emitEvent: false });
          this.loadTakenSlots([doctor], true);
        } else if (error && error.status === 429) {
          this.setFormError('Vous avez déjà envoyé plusieurs demandes. Attendez la réponse du cabinet ou réessayez plus tard.', 'Trop de demandes');
        } else if (error && error.status === 400) {
          this.setFormError('Vérifiez vos coordonnées et le créneau choisi.', 'Demande incomplète');
        } else {
          this.setFormError('Impossible d’envoyer la demande pour le moment. Réessayez dans un instant.');
        }
      }
    );
  }

  getDoctorDisplayName(doctor: UserEntity): string {
    return ((doctor && doctor.nom) || '') + ' ' + ((doctor && doctor.prenom) || '');
  }

  getDoctorInitials(doctor: UserEntity): string {
    const first = doctor && doctor.nom ? doctor.nom.charAt(0) : 'M';
    const second = doctor && doctor.prenom ? doctor.prenom.charAt(0) : 'D';
    return (first + second).toUpperCase();
  }

  getDoctorSpecialty(doctor: UserEntity): string {
    return doctorSpecialty(doctor);
  }

  /** Practice address for patients: street, then postcode and town (falls back to the town alone). */
  getDoctorAddress(doctor: UserEntity): string {
    const town = [doctor.codepostal, doctor.ville || doctor.gouvernerat].filter((part) => !!part).join(' ');
    const address = [doctor.adresseCabinet, town].filter((part) => !!part).join(', ');
    return address || this.getDoctorLocation(doctor);
  }

  getDoctorLocation(doctor: UserEntity): string {
    return doctor.ville || (doctor.gouvernerat as any) || 'Localisation non renseignée';
  }

  getDoctorAvailabilityLabel(doctor: UserEntity): string {
    const creneaux = this.planning[this.slotKey(doctor.id, this.selectedDate)];
    if (creneaux && creneaux.fermeture) {
      return creneaux.fermeture === 'conge' ? 'En congé ce jour' : 'Ne consulte pas ce jour';
    }
    const available = this.getAvailableSlotsForDoctor(doctor, this.selectedDate).length;

    if (available === 0) {
      return 'Journée complète';
    }

    if (available <= 3) {
      return 'Peu de créneaux';
    }

    return 'Créneaux visibles';
  }

  getPreviewSlots(doctor: UserEntity): string[] {
    return this.getAvailableSlotsForDoctor(doctor, this.selectedDate).slice(0, 4);
  }

  getSelectedDoctorAvailableSlots(): string[] {
    if (!this.selectedDoctor) {
      return [];
    }

    return this.getAvailableSlotsForDoctor(this.selectedDoctor, this.selectedDate);
  }

  getMeetingLocation(doctor: UserEntity | null): string {
    if (!doctor) {
      return 'À définir';
    }

    const location = this.getDoctorLocation(doctor);
    return location === 'Localisation non renseignée' ? 'Cabinet ou confirmation par email' : location;
  }

  /** The doctor's opening-hour slots on that day (empty while loading or when closed). */
  slotsFor(doctor: UserEntity, dateValue: string): string[] {
    const creneaux = doctor ? this.planning[this.slotKey(doctor.id, dateValue)] : null;
    return creneaux ? creneaux.slots : [];
  }

  get selectedDoctorSlots(): string[] {
    return this.selectedDoctor ? this.slotsFor(this.selectedDoctor, this.selectedDate) : [];
  }

  /** Why the selected doctor has no slot that day (day off, not a working day), or ''. */
  get selectedClosedLabel(): string {
    return this.selectedDoctor
      ? PlanningService.closedLabel(this.planning[this.slotKey(this.selectedDoctor.id, this.selectedDate)])
      : '';
  }

  get meetingDuration(): string {
    const creneaux = this.selectedDoctor ? this.planning[this.slotKey(this.selectedDoctor.id, this.selectedDate)] : null;
    return (creneaux ? creneaux.dureeCreneau : 30) + ' min';
  }

  getAvailableSlotsForDoctor(doctor: UserEntity, dateValue: string): string[] {
    return this.slotsFor(doctor, dateValue).filter((slot) => !this.isSlotUnavailableForDoctor(doctor, dateValue, slot));
  }

  isSlotUnavailableForDoctor(doctor: UserEntity, dateValue: string, slot: string): boolean {
    if (!doctor || !dateValue || !slot) {
      return false;
    }

    return this.isPastSlot(dateValue, slot) || this.isSlotTaken(doctor, dateValue, slot);
  }

  isSlotTaken(doctor: UserEntity, dateValue: string, slot: string): boolean {
    const taken = doctor ? this.takenSlots[this.slotKey(doctor.id, dateValue)] : null;
    return !!taken && taken.indexOf(slot) !== -1;
  }

  /** "Réservé" or "Passé" for a slot that cannot be picked, otherwise empty. */
  getSlotStatus(slot: string): string {
    if (!this.selectedDoctor) {
      return '';
    }
    if (this.isSlotTaken(this.selectedDoctor, this.selectedDate, slot)) {
      return 'Réservé';
    }
    return this.isPastSlot(this.selectedDate, slot) ? 'Passé' : '';
  }

  formatDateLabel(dateValue: string): string {
    if (!dateValue) {
      return 'Date non choisie';
    }

    const date = new Date(dateValue + 'T00:00:00');
    return date.toLocaleDateString('fr-FR', {
      day: '2-digit',
      month: 'long',
      year: 'numeric'
    });
  }

  hasError(controlName: string, errorName?: string): boolean {
    const control = this.ajoutRDVform.get(controlName);

    if (!control) {
      return false;
    }

    if (!errorName) {
      return control.invalid && (control.dirty || control.touched);
    }

    return control.hasError(errorName) && (control.dirty || control.touched);
  }

  private syncSelectedSlot(): void {
    if (!this.selectedDoctor || !this.selectedSlot) {
      return;
    }

    if (this.isSlotUnavailableForDoctor(this.selectedDoctor, this.selectedDate, this.selectedSlot)) {
      this.ajoutRDVform.patchValue({ heure: '' }, { emitEvent: false });
    }
  }

  private syncCalendarDate(): void {
    if (!this.selectedDate) {
      return;
    }

    const nextDate = new Date(this.selectedDate + 'T00:00:00');
    if (!isNaN(nextDate.getTime())) {
      this.calendarDate = nextDate;
    }
  }

  private slotKey(doctorId: number, dateValue: string): string {
    return doctorId + '|' + dateValue;
  }

  private buildUniqueOptions(values: string[]): string[] {
    const normalized = values.filter((value) => !!value);
    return Array.from(new Set(normalized)).sort((a, b) => a.localeCompare(b));
  }

  private normalize(value: any): string {
    return String(value || '').trim().toLowerCase();
  }

  private isPastSlot(dateValue: string, slot: string): boolean {
    const slotDate = new Date(dateValue + 'T' + slot + ':00');
    if (isNaN(slotDate.getTime())) {
      return false;
    }

    return slotDate.getTime() < new Date().getTime();
  }

  private toDateInputValue(date: Date): string {
    return [
      date.getFullYear(),
      this.pad(date.getMonth() + 1),
      this.pad(date.getDate())
    ].join('-');
  }

  private pad(value: number): string {
    return value < 10 ? '0' + value : String(value);
  }

  private getStartOfDay(date: Date): Date {
    return new Date(date.getFullYear(), date.getMonth(), date.getDate());
  }

  private getTodayString(): string {
    return this.toDateInputValue(new Date());
  }

  private buildTimezoneLabel(): string {
    const now = new Date();
    const offsetMinutes = -now.getTimezoneOffset();
    const sign = offsetMinutes >= 0 ? '+' : '-';
    const abs = Math.abs(offsetMinutes);
    const hours = this.pad(Math.floor(abs / 60));
    const minutes = this.pad(abs % 60);

    return 'UTC ' + sign + hours + ':' + minutes + ' Heure locale';
  }
}
