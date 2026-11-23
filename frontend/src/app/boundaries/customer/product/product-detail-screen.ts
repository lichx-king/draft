import { HttpErrorResponse } from '@angular/common/http';
import { Location } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { errorMessage } from '../../../models/api-error';
import { ProductDetail } from '../../../models/product-detail';
import { DetailState } from '../../../models/screen-states';
import { CartService } from '../../../services/cart.service';
import { NotificationService } from '../../../services/notification.service';
import { ProductApiClient } from '../../../services/product-api-client';
import { ProductTypeIcon, typeLabel } from './product-type-icon';

/**
 * Product Detail screen, Customer view (UI-02). Shows the common information and the
 * type-specific section of one product and lets the Customer add it to the cart.
 */
@Component({
  selector: 'app-product-detail-screen',
  standalone: true,
  imports: [ProductTypeIcon],
  templateUrl: './product-detail-screen.html',
  styleUrls: ['./product-shared.css', './product-detail-screen.css'],
})
export class ProductDetailScreen implements OnInit {
  protected apiClient = inject(ProductApiClient);
  protected route = inject(ActivatedRoute);
  protected location = inject(Location);
  private cartService = inject(CartService);
  protected notification = inject(NotificationService);

  protected product: ProductDetail | null = null;
  protected quantity = 1;
  protected state = DetailState.LOADING;
  protected readonly DetailState = DetailState;
  protected readonly typeLabel = typeLabel;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loadProduct(id);
  }

  protected loadProduct(productId: number): void {
    this.state = DetailState.LOADING;
    this.apiClient.getProductDetail(productId).subscribe({
      next: (detail) => this.displayProductDetails(detail),
      error: (err: HttpErrorResponse) => this.handleLoadError(err),
    });
  }

  displayProductDetails(productDetail: ProductDetail): void {
    this.product = productDetail;
    this.quantity = 1;
    this.state = DetailState.LOADED;
  }

  goBack(): void {
    this.location.back();
  }

  increaseQuantity(): void {
    this.quantity = this.quantity + 1;
  }

  decreaseQuantity(): void {
    if (this.quantity > 1) {
      this.quantity = this.quantity - 1;
    }
  }

  addToCart(): void {
    if (!this.product) {
      return;
    }
    this.cartService.addToCart(this.product.id, this.quantity).subscribe({
      next: () => this.notification.showSuccess('Added to cart.'),
      error: (err: HttpErrorResponse) => this.notification.showError(errorMessage(err, 'Cannot add the product to the cart.')),
    });
  }

  /** HTTP 404: NOT_FOUND; other errors: ERROR. */
  protected handleLoadError(err: HttpErrorResponse): void {
    this.state = err.status === 404 ? DetailState.NOT_FOUND : DetailState.ERROR;
  }
}
