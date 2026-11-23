import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { MoneyFormatter } from '../../../utils/money-formatter';
import { ProductDetailScreen } from '../../customer/product/product-detail-screen';
import { ProductTypeIcon } from '../../customer/product/product-type-icon';

/**
 * Product Detail screen, Product Manager view (UI-02b, UI-04a, UI-05a). Same layout as the
 * Customer view plus original value, stock and status, and an Edit Product action.
 */
@Component({
  selector: 'app-manager-product-detail-screen',
  standalone: true,
  imports: [ProductTypeIcon],
  templateUrl: './manager-product-detail-screen.html',
  styleUrls: ['../../customer/product/product-shared.css', '../../customer/product/product-detail-screen.css'],
})
export class ManagerProductDetailScreen extends ProductDetailScreen {
  private router = inject(Router);
  protected readonly formatVnd = MoneyFormatter.formatVnd;

  /** Requests the manager view of the product (any status). */
  protected override loadProduct(productId: number): void {
    this.state = this.DetailState.LOADING;
    this.apiClient.getProductDetailForManager(productId).subscribe({
      next: (detail) => this.displayProductDetails(detail),
      error: (err: HttpErrorResponse) => this.handleLoadError(err),
    });
  }

  editProduct(): void {
    if (this.product) {
      this.router.navigate(['/manager/products', this.product.id, 'edit']);
    }
  }

  override goBack(): void {
    this.router.navigate(['/manager/products']);
  }
}
