import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DetailState } from '../../../models/detail-state';
import { ProductDetail } from '../../../models/product-detail';
import { ManagerProductApiClient } from '../../../services/manager-product-api-client';
import { ProductDetailView } from '../../shared/product-detail-view';

/*
 * SOLID (Lab 12 -> Refactored):
 *   - LSP: Conforms. It no longer extends the Customer screen; both screens contain ProductDetailView.
 *   - ISP: Conforms. It does not receive CartService or any cart method.
 *   - DIP: Conforms. Its services are injected with inject().
 */
/*
 * Coupling:
 *   - ManagerProductApiClient: Data coupling. getProductDetail() takes only the product id.
 *   - ActivatedRoute, Router: Data coupling. Reads the id of the URL; navigate() takes only the
 *     product id.
 *   - ProductDetailView: Stamp coupling. Passes the whole ProductDetail to display.
 *   - DetailState: Data coupling. Enum literals.
 * Cohesion: Communicational. loadProduct() and editProduct() work on the displayed product; goBack()
 *   uses none of this state.
 */
/**
 * Product Detail screen, Product Manager view (UI-02b, UI-04a, UI-05a). Same display as the
 * Customer view plus original value, stock and status, and an Edit Product action.
 */
@Component({
  selector: 'app-manager-product-detail-screen',
  standalone: true,
  imports: [ProductDetailView],
  templateUrl: './manager-product-detail-screen.html',
  styleUrls: ['../../customer/product/product-shared.css', '../../customer/product/product-detail-screen.css'],
})
export class ManagerProductDetailScreen implements OnInit {
  private apiClient = inject(ManagerProductApiClient);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  protected product: ProductDetail | null = null;
  protected state = DetailState.LOADING;
  protected readonly DetailState = DetailState;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loadProduct(id);
  }

  /** Requests the manager view of the product (any status). */
  private loadProduct(productId: number): void {
    this.state = DetailState.LOADING;
    this.apiClient.getProductDetail(productId).subscribe({
      next: (detail) => {
        this.product = detail;
        this.state = DetailState.LOADED;
      },
      error: (err: HttpErrorResponse) =>
        (this.state = err.status === 404 ? DetailState.NOT_FOUND : DetailState.ERROR),
    });
  }

  editProduct(): void {
    if (this.product) {
      this.router.navigate(['/manager/products', this.product.id, 'edit']);
    }
  }

  goBack(): void {
    this.router.navigate(['/manager/products']);
  }
}
