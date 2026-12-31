import { Component, Input } from '@angular/core';
import { ControlContainer, FormsModule, NgForm } from '@angular/forms';
import { ProductFormModel } from '../../../../models/product-form';
import { FieldErrorComponent } from './field-error';
import type { ProductTypeFieldsComponent } from './product-type-form-registry';

/*
 * Design Pattern (Strategy - GoF Behavioral, UI component strategy):
 *   - Role: ConcreteStrategy for rendering and binding Newspaper-specific form controls.
 *   - Purpose: Isolates Newspaper fields from ProductFormComponent so adding a new product type
 *     never edits the shared form template.
 */
@Component({
  selector: 'app-newspaper-fields',
  standalone: true,
  imports: [FormsModule, FieldErrorComponent],
  viewProviders: [{ provide: ControlContainer, useExisting: NgForm }],
  styleUrls: ['./product-form-fields.css'],
  template: `
    <fieldset>
      <legend>Newspaper</legend>
      <label>Editor-in-chief <input id="editorInChief" name="editorInChief" [(ngModel)]="model.editorInChief" required maxlength="255" /> <app-field-error name="editorInChief" /></label>
      <label>Publisher <input id="publisher" name="publisher" [(ngModel)]="model.publisher" required maxlength="255" /> <app-field-error name="publisher" /></label>
      <label>Publication date <input id="publicationDate" name="publicationDate" type="date" [(ngModel)]="model.publicationDate" required /> <app-field-error name="publicationDate" /></label>
      <label>Issue number <input id="issueNumber" name="issueNumber" type="number" min="1" [(ngModel)]="model.issueNumber" pattern="[0-9]+" /> <app-field-error name="issueNumber" /></label>
      <label>Publication frequency <input id="publicationFrequency" name="publicationFrequency" [(ngModel)]="model.publicationFrequency" maxlength="45" /> <app-field-error name="publicationFrequency" /></label>
      <label>ISSN <input id="issn" name="issn" [(ngModel)]="model.issn" maxlength="20" /> <app-field-error name="issn" /></label>
      <label>Language <input id="language" name="language" [(ngModel)]="model.language" maxlength="45" /> <app-field-error name="language" /></label>
      <label class="wide">Sections (one per line)
        <textarea id="sections" name="sections" rows="3" [(ngModel)]="model.sections"></textarea>
      </label>
    </fieldset>
  `,
})
export class NewspaperFieldsComponent implements ProductTypeFieldsComponent {
  @Input({ required: true }) model!: ProductFormModel;
}
