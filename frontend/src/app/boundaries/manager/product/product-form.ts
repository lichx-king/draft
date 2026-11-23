import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ProductFormModel } from '../../../models/product-form';
import { ProductPriceRule } from '../../../utils/product-price-rule';

/** Fields shared by Add Product (UI-04) and Edit Product (UI-05). The server checks everything again. */
@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [FormsModule],
  template: `
    <form class="product-form" #form="ngForm" (ngSubmit)="save.emit(model)">
      <fieldset>
        <legend>General information</legend>
        <label>Product type
          <select id="type" name="type" [(ngModel)]="model.type" [disabled]="editing">
            <option value="BOOK">Book</option>
            <option value="NEWSPAPER">Newspaper</option>
            <option value="CD">CD</option>
            <option value="DVD">DVD</option>
          </select>
        </label>
        <label>Title <input id="title" name="title" [(ngModel)]="model.title" required /></label>
        <label>Category <input id="category" name="category" [(ngModel)]="model.category" required /></label>
        <label>Barcode <input id="barcode" name="barcode" [(ngModel)]="model.barcode" required /></label>
        <label class="wide">Description
          <textarea id="description" name="description" rows="3" [(ngModel)]="model.description" required
            placeholder="One line per item, e.g. Condition: New"></textarea>
        </label>
        <label class="wide">Image URL (optional) <input id="imageUrl" name="imageUrl" [(ngModel)]="model.imageUrl" /></label>
      </fieldset>

      <fieldset>
        <legend>Price and stock</legend>
        <label>Original value (VND) <input id="originalValue" name="originalValue" type="number" min="1" [(ngModel)]="model.originalValue" required /></label>
        <label>Current price (VND) <input id="currentPrice" name="currentPrice" type="number" min="1" [(ngModel)]="model.currentPrice" required /></label>
        @if (priceError) {
          <p class="error wide">{{ priceError }}</p>
        }
        <label>Quantity in stock <input id="qtyStock" name="qtyStock" type="number" min="0" [(ngModel)]="model.qtyStock" required /></label>
        @if (stockChanged) {
          <label>Reason for the stock change
            <input id="stockChangeReason" name="stockChangeReason" [(ngModel)]="model.stockChangeReason" required
              placeholder="e.g. New delivery, damaged items" />
          </label>
        }
      </fieldset>

      <fieldset>
        <legend>Dimensions</legend>
        <label>Height (cm) <input id="height" name="height" type="number" step="0.1" min="0" [(ngModel)]="model.height" required /></label>
        <label>Width (cm) <input id="width" name="width" type="number" step="0.1" min="0" [(ngModel)]="model.width" required /></label>
        <label>Length (cm) <input id="length" name="length" type="number" step="0.1" min="0" [(ngModel)]="model.length" required /></label>
        <label>Weight (kg) <input id="weight" name="weight" type="number" step="0.01" min="0" [(ngModel)]="model.weight" required /></label>
      </fieldset>

      @switch (model.type) {
        @case ('BOOK') {
          <fieldset>
            <legend>Book</legend>
            <label class="wide">Authors (separated by commas) <input id="authors" name="authors" [(ngModel)]="model.authors" required /></label>
            <label>Cover type
              <select id="coverType" name="coverType" [(ngModel)]="model.coverType">
                <option value="PAPERBACK">Paperback</option>
                <option value="HARDCOVER">Hardcover</option>
              </select>
            </label>
            <label>Publisher <input id="publisher" name="publisher" [(ngModel)]="model.publisher" required /></label>
            <label>Publication date <input id="publicationDate" name="publicationDate" type="date" [(ngModel)]="model.publicationDate" required /></label>
            <label>Number of pages <input id="numberOfPages" name="numberOfPages" type="number" min="1" [(ngModel)]="model.numberOfPages" /></label>
            <label>Language <input id="language" name="language" [(ngModel)]="model.language" /></label>
            <label>Genre <input id="genre" name="genre" [(ngModel)]="model.genre" /></label>
          </fieldset>
        }
        @case ('NEWSPAPER') {
          <fieldset>
            <legend>Newspaper</legend>
            <label>Editor-in-chief <input id="editorInChief" name="editorInChief" [(ngModel)]="model.editorInChief" required /></label>
            <label>Publisher <input id="publisher" name="publisher" [(ngModel)]="model.publisher" required /></label>
            <label>Publication date <input id="publicationDate" name="publicationDate" type="date" [(ngModel)]="model.publicationDate" required /></label>
            <label>Issue number <input id="issueNumber" name="issueNumber" type="number" min="1" [(ngModel)]="model.issueNumber" /></label>
            <label>Publication frequency <input id="publicationFrequency" name="publicationFrequency" [(ngModel)]="model.publicationFrequency" /></label>
            <label>ISSN <input id="issn" name="issn" [(ngModel)]="model.issn" /></label>
            <label>Language <input id="language" name="language" [(ngModel)]="model.language" /></label>
            <label class="wide">Sections (one per line)
              <textarea id="sections" name="sections" rows="3" [(ngModel)]="model.sections"></textarea>
            </label>
          </fieldset>
        }
        @case ('CD') {
          <fieldset>
            <legend>CD</legend>
            <label>Artists <input id="artists" name="artists" [(ngModel)]="model.artists" required /></label>
            <label>Record label <input id="recordLabel" name="recordLabel" [(ngModel)]="model.recordLabel" required /></label>
            <label>Genre <input id="genre" name="genre" [(ngModel)]="model.genre" required /></label>
            <label>Release date <input id="releaseDate" name="releaseDate" type="date" [(ngModel)]="model.releaseDate" /></label>
            <label class="wide">Tracks (one per line: Title | 3:45)
              <textarea id="tracks" name="tracks" rows="4" [(ngModel)]="model.tracks" required></textarea>
            </label>
          </fieldset>
        }
        @case ('DVD') {
          <fieldset>
            <legend>DVD</legend>
            <label>Disc type
              <select id="discType" name="discType" [(ngModel)]="model.discType">
                <option value="BLURAY">Blu-ray</option>
                <option value="HD_DVD">HD-DVD</option>
              </select>
            </label>
            <label>Director <input id="director" name="director" [(ngModel)]="model.director" required /></label>
            <label>Runtime (minutes) <input id="runtime" name="runtime" type="number" min="1" [(ngModel)]="model.runtime" required /></label>
            <label>Studio <input id="studio" name="studio" [(ngModel)]="model.studio" required /></label>
            <label>Language <input id="language" name="language" [(ngModel)]="model.language" required /></label>
            <label>Subtitles <input id="subtitles" name="subtitles" [(ngModel)]="model.subtitles" required /></label>
            <label>Genre <input id="genre" name="genre" [(ngModel)]="model.genre" /></label>
            <label>Release date <input id="releaseDate" name="releaseDate" type="date" [(ngModel)]="model.releaseDate" /></label>
          </fieldset>
        }
      }

      <div class="actions">
        <button type="button" class="secondary" (click)="cancel.emit()">Cancel</button>
        <button type="submit" [disabled]="form.invalid || !!priceError || saving">{{ submitLabel }}</button>
      </div>
    </form>
  `,
  styles: `
    .product-form { display: flex; flex-direction: column; gap: 16px; max-width: 880px; margin: 16px auto 0; }
    fieldset { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 12px 16px; margin: 0;
      padding: 16px; border: 1px solid var(--border-default); border-radius: 8px; background: var(--bg-surface); }
    legend { padding: 0 6px; font-weight: 700; }
    label { display: flex; flex-direction: column; gap: 4px; font-weight: 500; min-width: 0; }
    .wide { grid-column: 1 / -1; }
    input, select, textarea { padding: 8px 10px; border: 1px solid var(--border-strong); border-radius: 4px; font: inherit; font-weight: 400; }
    input:disabled, select:disabled { background: var(--bg-muted); color: var(--text-secondary); }
    .error { margin: 0; color: var(--danger); }
    .actions { display: flex; justify-content: flex-end; gap: 12px; }
    button { padding: 8px 20px; border: 0; border-radius: 4px; font: inherit; font-weight: 500; cursor: pointer;
      color: var(--text-on-primary); background: var(--primary); }
    button:hover:enabled { background: var(--primary-hover); }
    button:disabled { background: var(--text-disabled); cursor: not-allowed; }
    button.secondary { color: var(--text-primary); background: var(--bg-muted); }
  `,
})
export class ProductFormComponent {
  @Input({ required: true }) model!: ProductFormModel;
  @Input() editing = false;
  /** Stock when the edit form was opened; a change needs a reason. */
  @Input() originalQty: number | null = null;
  @Input() submitLabel = 'Save';
  @Input() saving = false;
  @Output() save = new EventEmitter<ProductFormModel>();
  @Output() cancel = new EventEmitter<void>();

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
