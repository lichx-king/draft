import { HttpErrorResponse } from '@angular/common/http';
import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { ApiErrorBody, Cart, StockShortage } from '../../../models/cart-order';
import { CartService } from '../../../services/cart.service';
import { OrderService } from '../../../services/order.service';
import { CartItemRowComponent } from './cart-item-row';

/*
 * SOLID (Lab 12):
 *   - OCP: Issue. placeOrder() branches on a specific error code; a code with special UI behavior
 *     requires editing it.
 *     Improvement: Use a shared map from error code to handler.
 */
/*
 * Coupling:
 *   - CartService: Data coupling. load() takes no argument; updateQuantity() and remove() take a product id
 *     (and a quantity).
 *   - OrderService: Data coupling. checkStock() takes no argument.
 *   - Router: Data coupling. navigate() takes a fixed route path.
 *   - CartItemRowComponent: Stamp coupling for the [item] input (whole CartItem, seven of nine fields shown);
 *     Data coupling for the events quantityChange (a number) and removed.
 *   - Cart: Stamp coupling. The whole cart is kept; the template uses only items and totalExcludingVat.
 *   - StockShortage: Data coupling. The list is shown as it is.
 *   - HttpErrorResponse, ApiErrorBody: Stamp coupling for showError(), which uses only error.message; Control
 *     coupling in placeOrder(), where the backend error code "INSUFFICIENT_STOCK" decides the flow.
 * Cohesion: Communicational. reload(), changeQuantity(), removeItem(), placeOrder() and showError() share the state
 *   of the screen (cart, shortages, message, loading); placeOrder() also starts the checkout.
 */
/** UC06 - Màn hình giỏ hàng. */
@Component({
  selector: 'app-cart-screen',
  standalone: true,
  imports: [DecimalPipe, RouterLink, CartItemRowComponent],
  template: `
    <div class="page">
      <h2>Giỏ hàng</h2>

      @if (message) { <div class="alert">{{ message }}</div> }

      @if (shortages.length > 0) {
        <div class="alert error-box">
          <strong>Không đủ hàng để đặt. Vui lòng cập nhật giỏ hàng:</strong>
          <ul>
            @for (s of shortages; track s.productId) {
              <li>{{ s.title }}: bạn muốn {{ s.requested }}, chỉ còn {{ s.available }}.</li>
            }
          </ul>
        </div>
      }

      @if (cart && cart.items.length > 0) {
        @for (item of cart.items; track item.productId) {
          <app-cart-item-row
            [item]="item"
            (quantityChange)="changeQuantity(item.productId, $event)"
            (removed)="removeItem(item.productId)" />
        }

        <div class="summary">
          <div>Tổng tiền hàng (chưa VAT): <strong>{{ cart.totalExcludingVat | number: '1.0-0' }} đ</strong></div>
          <div class="muted">VAT 10% và phí giao hàng sẽ được tính ở bước sau.</div>
        </div>

        <div class="actions">
          <a routerLink="/">← Tiếp tục mua sắm</a>
          <button type="button" class="primary" (click)="placeOrder()" [disabled]="loading">Đặt hàng</button>
        </div>
      } @else if (cart) {
        <p>Giỏ hàng của bạn đang trống.</p>
        <a routerLink="/">← Về trang chủ</a>
      }

    </div>
  `,
  styles: [`
    .page { max-width: 900px; margin: 24px auto; padding: 0 16px; }
    .summary { text-align: right; padding: 16px 12px; font-size: 18px; }
    .muted { color: #666; font-size: 13px; }
    .actions { display: flex; justify-content: space-between; align-items: center; }
    .primary { background: #1565c0; color: #fff; border: 0; padding: 10px 28px; border-radius: 4px; cursor: pointer; font-size: 16px; }
    .primary:disabled { opacity: .6; cursor: default; }
    .alert { padding: 10px 12px; background: #fff8e1; border: 1px solid #ffe082; border-radius: 4px; margin-bottom: 12px; }
    .error-box { background: #fff4f4; border-color: #ef9a9a; color: #b71c1c; }
  `],
})
export class CartScreen implements OnInit {
  private cartService = inject(CartService);
  private orderService = inject(OrderService);
  private router = inject(Router);

  cart: Cart | null = null;
  shortages: StockShortage[] = [];
  message = '';
  loading = false;

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.cartService.load().subscribe({
      next: (c) => (this.cart = c),
      error: () => (this.message = 'Không tải được giỏ hàng. Hãy chắc chắn backend đang chạy và bạn mở web qua cổng 4200.'),
    });
  }

  changeQuantity(productId: number, quantity: number): void {
    this.shortages = [];
    this.cartService.updateQuantity(productId, quantity).subscribe({
      next: (c) => (this.cart = c),
      error: (e) => this.showError(e),
    });
  }

  removeItem(productId: number): void {
    this.shortages = [];
    this.cartService.remove(productId).subscribe({
      next: (c) => (this.cart = c),
      error: (e) => this.showError(e),
    });
  }


  /** Kiểm tra tồn kho rồi sang màn hình nhập thông tin giao hàng. */
  placeOrder(): void {
    this.loading = true;
    this.message = '';
    this.shortages = [];
    this.orderService.checkStock().subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/checkout/delivery']);
      },
      error: (e: HttpErrorResponse) => {
        this.loading = false;
        const body = e.error as ApiErrorBody | null;
        if (body?.code === 'INSUFFICIENT_STOCK') {
          this.shortages = body.details as StockShortage[];
          this.reload(); // cập nhật lại các dòng báo thiếu hàng
        } else {
          this.showError(e);
        }
      },
    });
  }

  private showError(e: HttpErrorResponse): void {
    this.message = (e.error as ApiErrorBody | null)?.message ?? 'Có lỗi xảy ra, vui lòng thử lại.';
  }
}
