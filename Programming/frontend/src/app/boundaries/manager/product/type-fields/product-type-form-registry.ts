import { Type } from '@angular/core';
import { ProductFormModel } from '../../../../models/product-form';
import { BookFieldsComponent } from './book-fields';
import { CdFieldsComponent } from './cd-fields';
import { DvdFieldsComponent } from './dvd-fields';
import { NewspaperFieldsComponent } from './newspaper-fields';

/*
 * Design Pattern (Strategy - GoF Behavioral, UI registry):
 *   - Role: Strategy contract (ProductTypeFieldsComponent) and single lookup registry
 *     (PRODUCT_TYPE_FORM_REGISTRY) mapping each product type to its dynamic field component. The
 *     display label comes from utils/product-type-info.ts.
 *   - Purpose: Eliminates the dual hard-coding in ProductFormComponent (type <option> tags and
 *     @switch branches). Adding a new product type adds one field component and one registry entry
 *     without modifying ProductFormComponent.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Single source of truth for product-type form options and field components.
 *   - OCP: Conforms. ProductFormComponent derives both the dropdown options and the active field
 *     component from this registry.
 */

/** Common input contract implemented by every per-type form field component. */
export interface ProductTypeFieldsComponent {
  model: ProductFormModel;
}

export interface ProductTypeFormEntry {
  readonly type: ProductFormModel['type'];
  readonly component: Type<ProductTypeFieldsComponent>;
}

export const PRODUCT_TYPE_FORM_REGISTRY: readonly ProductTypeFormEntry[] = [
  { type: 'BOOK', component: BookFieldsComponent },
  { type: 'NEWSPAPER', component: NewspaperFieldsComponent },
  { type: 'CD', component: CdFieldsComponent },
  { type: 'DVD', component: DvdFieldsComponent },
];

export function findProductTypeFieldsComponent(
  type: ProductFormModel['type'],
): Type<ProductTypeFieldsComponent> | null {
  return PRODUCT_TYPE_FORM_REGISTRY.find((entry) => entry.type === type)?.component ?? null;
}
