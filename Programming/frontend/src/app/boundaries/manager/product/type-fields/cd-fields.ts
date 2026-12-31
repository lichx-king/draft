import { Component, Input } from '@angular/core';
import { ControlContainer, FormsModule, NgForm } from '@angular/forms';
import { ProductFormModel } from '../../../../models/product-form';
import { FieldErrorComponent } from './field-error';
import type { ProductTypeFieldsComponent } from './product-type-form-registry';

/*
 * Design Pattern (Strategy - GoF Behavioral, UI component strategy):
 *   - Role: ConcreteStrategy for rendering and binding CD-specific form controls.
 *   - Purpose: Isolates CD fields from ProductFormComponent so adding a new product type never
 *     edits the shared form template.
 */
@Component({
  selector: 'app-cd-fields',
  standalone: true,
  imports: [FormsModule, FieldErrorComponent],
  viewProviders: [{ provide: ControlContainer, useExisting: NgForm }],
  styleUrls: ['./product-form-fields.css'],
  template: `
    <fieldset>
      <legend>CD</legend>
      <label>Artists <input id="artists" name="artists" [(ngModel)]="model.artists" required maxlength="255" /> <app-field-error name="artists" /></label>
      <label>Record label <input id="recordLabel" name="recordLabel" [(ngModel)]="model.recordLabel" required maxlength="255" /> <app-field-error name="recordLabel" /></label>
      <label>Genre <input id="genre" name="genre" [(ngModel)]="model.genre" required maxlength="100" /> <app-field-error name="genre" /></label>
      <label>Release date <input id="releaseDate" name="releaseDate" type="date" [(ngModel)]="model.releaseDate" /></label>
      <label class="wide">Tracks (one per line: Title | 3:45)
        <textarea id="tracks" name="tracks" rows="4" [(ngModel)]="model.tracks" required
          pattern="\\s*[^|\\n]+\\|\\s*\\d+:\\d+\\s*(\\n\\s*[^|\\n]+\\|\\s*\\d+:\\d+\\s*)*"></textarea>
        <app-field-error name="tracks" formatMessage="Write one track per line, for example: Sunrise | 3:45" />
      </label>
    </fieldset>
  `,
})
export class CdFieldsComponent implements ProductTypeFieldsComponent {
  @Input({ required: true }) model!: ProductFormModel;
}
