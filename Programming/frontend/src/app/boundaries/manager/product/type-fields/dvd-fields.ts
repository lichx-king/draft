import { Component, Input } from '@angular/core';
import { ControlContainer, FormsModule, NgForm } from '@angular/forms';
import { ProductFormModel } from '../../../../models/product-form';
import { FieldErrorComponent } from './field-error';
import type { ProductTypeFieldsComponent } from './product-type-form-registry';

/*
 * Design Pattern (Strategy - GoF Behavioral, UI component strategy):
 *   - Role: ConcreteStrategy for rendering and binding DVD-specific form controls.
 *   - Purpose: Isolates DVD fields from ProductFormComponent so adding a new product type never
 *     edits the shared form template.
 */
@Component({
  selector: 'app-dvd-fields',
  standalone: true,
  imports: [FormsModule, FieldErrorComponent],
  viewProviders: [{ provide: ControlContainer, useExisting: NgForm }],
  styleUrls: ['./product-form-fields.css'],
  template: `
    <fieldset>
      <legend>DVD</legend>
      <label>Disc type
        <select id="discType" name="discType" [(ngModel)]="model.discType">
          <option value="BLURAY">Blu-ray</option>
          <option value="HD_DVD">HD-DVD</option>
        </select>
      </label>
      <label>Director <input id="director" name="director" [(ngModel)]="model.director" required maxlength="255" /> <app-field-error name="director" /></label>
      <label>Runtime (minutes) <input id="runtime" name="runtime" type="number" min="1" [(ngModel)]="model.runtime" required pattern="[0-9]+" /> <app-field-error name="runtime" /></label>
      <label>Studio <input id="studio" name="studio" [(ngModel)]="model.studio" required maxlength="255" /> <app-field-error name="studio" /></label>
      <label>Language <input id="language" name="language" [(ngModel)]="model.language" required maxlength="45" /> <app-field-error name="language" /></label>
      <label>Subtitles <input id="subtitles" name="subtitles" [(ngModel)]="model.subtitles" required maxlength="255" /> <app-field-error name="subtitles" /></label>
      <label>Genre <input id="genre" name="genre" [(ngModel)]="model.genre" maxlength="100" /> <app-field-error name="genre" /></label>
      <label>Release date <input id="releaseDate" name="releaseDate" type="date" [(ngModel)]="model.releaseDate" /></label>
    </fieldset>
  `,
})
export class DvdFieldsComponent implements ProductTypeFieldsComponent {
  @Input({ required: true }) model!: ProductFormModel;
}
