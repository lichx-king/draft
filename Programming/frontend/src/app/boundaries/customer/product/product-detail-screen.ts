import { HttpErrorResponse } from '@angular/common/http';
import { Location } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { errorMessage } from '../../../models/api-error';
import { DetailState } from '../../../models/detail-state';
import { ProductDetail } from '../../../models/product-detail';
import { CartService } from '../../../services/cart.service';
import { NotificationService } from '../../../services/notification.service';
import { ProductApiClient } from '../../../services/product-api-client';
import { ProductDetailView } from '../../shared/product-detail-view';

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It loads a product for the Customer and adds it to the cart; ProductDetailView
 *     displays it.
 *   - LSP: Conforms. No screen inherits from it any more, so no subclass has to ignore its cart methods.
 *   - DIP: Conforms. Its services are injected with inject().
 */
/*
 * Coupling:
 *   - ProductApiClient: Data coupling. getProductDetail() takes only the product id.
 *   - ActivatedRoute, Location: Data coupling. Reads the id of the URL; back() takes no argument.
 *   - CartService: Data coupling. addToCart() takes only the product id and the quantity.
 *   - NotificationService: Data coupling. Passes only a message.
 *   - ProductDetailView: Stamp coupling. Passes the whole ProductDetail to display.
 *   - DetailState, errorMessage (api-error): Data coupling. Enum literals; the HTTP error and a
 *     fallback text.
 * Cohesion: Communicational. loadProduct(), the quantity stepper and addToCart() share product and
 *   quantity; goBack() uses none of this state.
 */
/**
 * Product Detail screen, Customer view (UI-02). Shows the common information and the
 * type-specific section of one product and lets the Customer add it to the cart.
 */
@Component({
  selector: 'app-product-detail-screen',
  standalone: true,
  imports: [ProductDetailView],
  templateUrl: './product-detail-screen.html',
  styleUrls: ['./product-shared.css', './product-detail-screen.css'],
})
export class ProductDetailScreen implements OnInit {
  private apiClient = inject(ProductApiClient);
  private route = inject(ActivatedRoute);
  private location = inject(Location);
  private cartService = inject(CartService);
  private notification = inject(NotificationService);

  protected product: ProductDetail | null = null;
  protected quantity = 1;
  protected state = DetailState.LOADING;
  protected readonly DetailState = DetailState;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loadProduct(id);
  }

  private loadProduct(productId: number): void {
    this.state = DetailState.LOADING;
    this.apiClient.getProductDetail(productId).subscribe({
      next: (detail) => this.displayProductDetails(detail),
      error: (err: HttpErrorResponse) =>
        (this.state = err.status === 404 ? DetailState.NOT_FOUND : DetailState.ERROR),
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
}
