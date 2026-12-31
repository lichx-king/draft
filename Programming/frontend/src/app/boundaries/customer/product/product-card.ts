import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CartRequest } from '../../../models/cart-request';
import { ProductSummary } from '../../../models/product-summary';
import { typeLabel } from '../../../utils/product-type-info';
import { ProductTypeIcon } from './product-type-icon';

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only shows one product and emits two events.
 *   - ISP: Conforms. ProductListScreen uses its input and both events.
 */
/*
 * Coupling:
 *   - ProductSummary: Stamp coupling. Receives the whole object; imageUrl is not shown.
 *   - ProductTypeIcon, typeLabel: Data coupling. Pass only the product type.
 *   - CartRequest: Data coupling. Emits the product id and the quantity.
 *   - ProductListScreen: Data coupling. Communicates only through the viewDetails and addToCart
 *     events.
 * Cohesion: Functional. Shows one product and its quantity stepper and reports the two actions.
 */
/** One product in the list: media placeholder, type, title, category, price, stepper, Add to Cart, View Details. */
@Component({
  selector: 'app-product-card',
  standalone: true,
  imports: [ProductTypeIcon],
  template: `
    <article class="card panel">
      <div class="media"><app-product-type-icon [type]="product.type" /></div>
      <span class="type-badge">{{ typeLabel(product.type) }}</span>
      <h3 class="title" [title]="product.title">{{ product.title }}</h3>
      <p class="category muted">Category: {{ product.category }}</p>
      <p><span class="price">{{ product.getFormattedPrice() }}</span><span class="vat">excl. VAT</span></p>
      <div class="buy">
        <div class="stepper">
          <button type="button" (click)="decreaseQuantity()" [disabled]="quantity <= 1" aria-label="Decrease">−</button>
          <span>{{ quantity }}</span>
          <button type="button" (click)="increaseQuantity()" aria-label="Increase">+</button>
        </div>
        <button type="button" class="btn btn-accent" (click)="onAddToCart()">Add to Cart</button>
      </div>
      <button type="button" class="btn btn-outline details" (click)="onViewDetails()">View Details</button>
    </article>
  `,
  styleUrls: ['./product-shared.css'],
  styles: `
    .card { display: flex; flex-direction: column; gap: 8px; padding: 12px; height: 100%; }
    .media { height: 120px; }
    .type-badge { align-self: flex-start; }
    .title { margin: 0; font-size: 14px; font-weight: 500; line-height: 20px; height: 40px; overflow: hidden;
      display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
    .category { margin: 0; font-size: 12px; }
    p { margin: 0; }
    .buy { display: flex; gap: 8px; margin-top: auto; }
    .buy .btn { flex: 1; padding: 0 8px; }
    .details { width: 100%; }
  `,
})
export class ProductCard {
  @Input({ required: true }) product!: ProductSummary;
  @Output() viewDetails = new EventEmitter<number>();
  @Output() addToCart = new EventEmitter<CartRequest>();
  protected quantity = 1;
  protected readonly typeLabel = typeLabel;

  increaseQuantity(): void {
    this.quantity = this.quantity + 1;
  }

  decreaseQuantity(): void {
    if (this.quantity > 1) {
      this.quantity = this.quantity - 1;
    }
  }

  onViewDetails(): void {
    this.viewDetails.emit(this.product.id);
  }

  onAddToCart(): void {
    this.addToCart.emit({ productId: this.product.id, quantity: this.quantity });
    this.quantity = 1;
  }
}
