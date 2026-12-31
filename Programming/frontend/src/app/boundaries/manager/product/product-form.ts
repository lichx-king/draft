import { NgComponentOutlet } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges, Type, ViewChild } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { ProductFormModel } from '../../../models/product-form';
import { ProductPriceRule } from '../../../utils/product-price-rule';
import { typeLabel } from '../../../utils/product-type-info';
import { FieldErrorComponent } from './type-fields/field-error';
import {
  PRODUCT_TYPE_FORM_REGISTRY,
  ProductTypeFieldsComponent,
  findProductTypeFieldsComponent,
} from './type-fields/product-type-form-registry';

/*
 * Design Pattern (Strategy - GoF Behavioral, UI dynamic component outlet):
 *   - Role: Context. Renders the common form sections (General, Price & Stock, Dimensions) and
 *     delegates type-specific fields to the component returned by PRODUCT_TYPE_FORM_REGISTRY via
 *     NgComponentOutlet.
 *   - Purpose: Removes both hard-coded product type lists (<option> tags and @switch cases) from
 *     the shared form template.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Owns only shared product fields, price/stock hints and submit/cancel actions;
 *     each subtype's fields live in its own standalone component.
 *   - OCP: Conforms. Adding a new product type adds one component and one entry in
 *     PRODUCT_TYPE_FORM_REGISTRY; this template and class do not change.
 */
/*
 * Coupling:
 *   - PRODUCT_TYPE_FORM_REGISTRY: Data coupling via registry lookup.
 *   - typeLabel: Data coupling. Passes only the product type.
 *   - ProductFormModel: Stamp coupling on shared product fields.
 *   - FieldErrorComponent: Data coupling. Passes the name of a field.
 *   - ProductPriceRule: Data coupling. isValid(originalValue, currentPrice) takes only two numbers.
 * Cohesion: Communicational. Shared product sections, price/stock getters and dynamic subtype
 *   host operate on the same ProductFormModel input for Add and Edit screens.
 */

/** Fields shared by Add Product (UI-04) and Edit Product (UI-05). The server checks everything again. */
@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [FormsModule, NgComponentOutlet, FieldErrorComponent],
  styleUrls: ['./type-fields/product-form-fields.css', './product-form.css'],
  template: `
    <form class="product-form" #form="ngForm" (ngSubmit)="submit()">
      <fieldset>
        <legend>General information</legend>
        <label>Product type
          <select id="type" name="type" [(ngModel)]="model.type" [disabled]="editing">
            @for (entry of productTypes; track entry.type) {
              <option [value]="entry.type">{{ typeLabel(entry.type) }}</option>
            }
          </select>
        </label>
        <label>Title <input id="title" name="title" [(ngModel)]="model.title" required maxlength="255" /> <app-field-error name="title" /></label>
        <label>Category <input id="category" name="category" [(ngModel)]="model.category" required maxlength="100" /> <app-field-error name="category" /></label>
        <label>Barcode <input id="barcode" name="barcode" [(ngModel)]="model.barcode" required maxlength="45" pattern="[0-9]+" /> <app-field-error name="barcode" formatMessage="Enter digits only." /></label>
        <label class="wide">Description
          <textarea id="description" name="description" rows="3" [(ngModel)]="model.description" required
            placeholder="One line per item, e.g. Condition: New"></textarea>
          <app-field-error name="description" />
        </label>
        <label class="wide">Image URL (optional) <input id="imageUrl" name="imageUrl" [(ngModel)]="model.imageUrl" maxlength="500" /> <app-field-error name="imageUrl" /></label>
      </fieldset>

      <fieldset>
        <legend>Price and stock</legend>
        <label>Original value (VND) <input id="originalValue" name="originalValue" type="number" min="1" [(ngModel)]="model.originalValue" required pattern="[0-9]+" /> <app-field-error name="originalValue" /></label>
        <label>Current price (VND) <input id="currentPrice" name="currentPrice" type="number" min="1" [(ngModel)]="model.currentPrice" required pattern="[0-9]+" /> <app-field-error name="currentPrice" /></label>
        @if (priceError) {
          <p class="error wide">{{ priceError }}</p>
        }
        <label>Quantity in stock <input id="qtyStock" name="qtyStock" type="number" min="0" [(ngModel)]="model.qtyStock" required pattern="[0-9]+" /> <app-field-error name="qtyStock" /></label>
        @if (stockChanged) {
          <label>Reason for the stock change
            <input id="stockChangeReason" name="stockChangeReason" [(ngModel)]="model.stockChangeReason" required
              placeholder="e.g. New delivery, damaged items" maxlength="255" /> <app-field-error name="stockChangeReason" />
          </label>
        }
      </fieldset>

      <fieldset>
        <legend>Dimensions</legend>
        <label>Height (cm) <input id="height" name="height" type="number" step="0.1" min="0.01" [(ngModel)]="model.height" required /> <app-field-error name="height" /></label>
        <label>Width (cm) <input id="width" name="width" type="number" step="0.1" min="0.01" [(ngModel)]="model.width" required /> <app-field-error name="width" /></label>
        <label>Length (cm) <input id="length" name="length" type="number" step="0.1" min="0.01" [(ngModel)]="model.length" required /> <app-field-error name="length" /></label>
        <label>Weight (kg) <input id="weight" name="weight" type="number" step="0.01" min="0.001" [(ngModel)]="model.weight" required /> <app-field-error name="weight" /></label>
      </fieldset>

      @if (activeFieldsComponent) {
        <ng-container *ngComponentOutlet="activeFieldsComponent; inputs: fieldsInputs" />
      }

      @if (form.submitted && (form.invalid || priceError)) {
        <p class="error" role="alert">Some fields are missing or invalid. Please correct them and try again.</p>
      }
      <div class="actions">
        <button type="button" class="secondary" (click)="cancel.emit()">Cancel</button>
        <button type="submit" [disabled]="saving">{{ submitLabel }}</button>
      </div>
    </form>
  `,
})
export class ProductFormComponent implements OnChanges {
  readonly productTypes = PRODUCT_TYPE_FORM_REGISTRY;
  protected readonly typeLabel = typeLabel;

  @Input({ required: true }) model!: ProductFormModel;
  @Input() editing = false;
  /** Stock when the edit form was opened; a change needs a reason. */
  @Input() originalQty: number | null = null;
  @Input() submitLabel = 'Save';
  @Input() saving = false;
  /** Errors found only by the server, by field name, e.g. a barcode that is already used. */
  @Input() serverErrors: Record<string, string> = {};
  @Output() save = new EventEmitter<ProductFormModel>();
  @Output() cancel = new EventEmitter<void>();

  @ViewChild('form') private form?: NgForm;
  fieldsInputs: Record<string, unknown> = {};

  ngOnChanges(changes: SimpleChanges): void {
    this.fieldsInputs = { model: this.model };
    if (changes['serverErrors']) {
      for (const [field, server] of Object.entries(this.serverErrors)) {
        this.form?.controls[field]?.setErrors({ server });
      }
    }
  }

  /** Sends the form only when every field is valid; otherwise the messages under the fields appear. */
  submit(): void {
    if (this.form?.valid && !this.priceError) {
      this.save.emit(this.model);
    }
  }

  get activeFieldsComponent(): Type<ProductTypeFieldsComponent> | null {
    return this.model ? findProductTypeFieldsComponent(this.model.type) : null;
  }

  get priceError(): string {
    const { originalValue, currentPrice } = this.model;
    if (!originalValue || !currentPrice) return '';
    return ProductPriceRule.isValid(originalValue, currentPrice)
      ? ''
      : 'Current price must be between 60% and 120% of the original value.';
  }

  get stockChanged(): boolean {
    return this.editing && this.originalQty !== null && this.model.qtyStock !== this.originalQty;
  }
}
