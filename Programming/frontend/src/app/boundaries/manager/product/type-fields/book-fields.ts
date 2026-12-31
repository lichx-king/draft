import { Component, Input } from '@angular/core';
import { ControlContainer, FormsModule, NgForm } from '@angular/forms';
import { ProductFormModel } from '../../../../models/product-form';
import { FieldErrorComponent } from './field-error';
import type { ProductTypeFieldsComponent } from './product-type-form-registry';

/*
 * Design Pattern (Strategy - GoF Behavioral, UI component strategy):
 *   - Role: ConcreteStrategy for rendering and binding Book-specific form controls.
 *   - Purpose: Isolates Book fields from ProductFormComponent so adding a new product type never
 *     edits the shared form template. Registers its ngModel controls with the parent NgForm via
 *     ControlContainer viewProviders.
 */
@Component({
  selector: 'app-book-fields',
  standalone: true,
  imports: [FormsModule, FieldErrorComponent],
  viewProviders: [{ provide: ControlContainer, useExisting: NgForm }],
  styleUrls: ['./product-form-fields.css'],
  template: `
    <fieldset>
      <legend>Book</legend>
      <label class="wide">Authors (separated by commas) <input id="authors" name="authors" [(ngModel)]="model.authors" required /> <app-field-error name="authors" /></label>
      <label>Cover type
        <select id="coverType" name="coverType" [(ngModel)]="model.coverType">
          <option value="PAPERBACK">Paperback</option>
          <option value="HARDCOVER">Hardcover</option>
        </select>
      </label>
      <label>Publisher <input id="publisher" name="publisher" [(ngModel)]="model.publisher" required maxlength="255" /> <app-field-error name="publisher" /></label>
      <label>Publication date <input id="publicationDate" name="publicationDate" type="date" [(ngModel)]="model.publicationDate" required /> <app-field-error name="publicationDate" /></label>
      <label>Number of pages <input id="numberOfPages" name="numberOfPages" type="number" min="1" [(ngModel)]="model.numberOfPages" pattern="[0-9]+" /> <app-field-error name="numberOfPages" /></label>
      <label>Language <input id="language" name="language" [(ngModel)]="model.language" maxlength="45" /> <app-field-error name="language" /></label>
      <label>Genre <input id="genre" name="genre" [(ngModel)]="model.genre" maxlength="100" /> <app-field-error name="genre" /></label>
    </fieldset>
  `,
})
export class BookFieldsComponent implements ProductTypeFieldsComponent {
  @Input({ required: true }) model!: ProductFormModel;
}
