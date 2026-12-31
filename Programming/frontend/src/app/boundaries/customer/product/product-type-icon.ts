import { Component, Input } from '@angular/core';
import { productTypeInfo } from '../../../utils/product-type-info';

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. The file only holds the icon; typeLabel() moved to product-type-info.ts.
 *   - OCP: Conforms. The drawing comes from the table of product types, so a new type does not change
 *     this component.
 */
/*
 * Coupling:
 *   - productTypeInfo: Data coupling. Passes the product type and reads the path of its icon.
 *   - ProductCard, ProductDetailView: Data coupling. Pass only the product type and a size.
 * Cohesion: Functional. Draws the icon of one product type.
 */
/** Media placeholder icon by product type (the requirements include no product image). */
@Component({
  selector: 'app-product-type-icon',
  standalone: true,
  template: `
    <svg [attr.width]="size" [attr.height]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor"
         stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      <path [attr.d]="iconPath" />
    </svg>
  `,
})
export class ProductTypeIcon {
  @Input() type = 'BOOK';
  @Input() size = 40;

  protected get iconPath(): string {
    return productTypeInfo(this.type).iconPath;
  }
}
