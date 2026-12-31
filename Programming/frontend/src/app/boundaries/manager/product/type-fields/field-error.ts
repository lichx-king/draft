import { Component, Input } from '@angular/core';
import { NgForm } from '@angular/forms';

/*
 * Coupling:
 *   - NgForm: Stamp coupling. Reads the control with the given name and whether the form was submitted.
 * Cohesion: Functional. Shows why one field of the product form is not valid.
 */
/** Message under a field of the product form (UC11, UC12): shown once the field was left or the form submitted. */
@Component({
  selector: 'app-field-error',
  standalone: true,
  template: `
    @if (message) {
      <small role="alert">{{ message }}</small>
    }
  `,
  styles: `
    small { color: var(--danger); font-weight: 400; }
  `,
})
export class FieldErrorComponent {
  /** Name of the form control. */
  @Input({ required: true }) name!: string;
  /** Text for a value in the wrong format. */
  @Input() formatMessage = 'Enter a whole number.';

  constructor(private form: NgForm) {}

  get message(): string {
    const control = this.form.controls[this.name];
    const errors = control?.errors;
    if (!errors || !(control.touched || this.form.submitted)) return '';
    if (errors['server']) return errors['server'];
    if (errors['required']) return 'This field is required.';
    if (errors['pattern']) return this.formatMessage;
    if (errors['min']) return `The value must be at least ${errors['min'].min}.`;
    return `At most ${errors['maxlength'].requiredLength} characters.`;
  }
}
