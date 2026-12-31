import { HttpErrorResponse } from '@angular/common/http';
import { Component, Inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { errorMessage } from '../../../models/api-error';
import { ManagedProduct } from '../../../models/managed-product';
import { Page } from '../../../models/page';
import { PRODUCT_CATALOG_API, ProductCatalogApi } from '../../../services/manager-product-api.tokens';
import { NotificationService } from '../../../services/notification.service';
import { MoneyFormatter } from '../../../utils/money-formatter';

/*
 * SOLID (Lab 12 -> Refactored):
 *   - ISP: Conforms. Injects ProductCatalogApi (only getProducts() and deleteProducts()) via
 *     PRODUCT_CATALOG_API instead of the full ManagerProductApiClient.
 *   - DIP: Conforms. Depends on the ProductCatalogApi interface token rather than the concrete client.
 */

/*
 * Coupling:
 *   - ProductCatalogApi: Data coupling on page number and selected product id list.
 *   - ManagedProduct, DeleteResult: Stamp coupling on table rows and delete response summary.
 *   - Page, NotificationService, MoneyFormatter, api-error: Data coupling.
 * Cohesion: Communicational. ngOnInit(), load(), toggle() and deleteSelected() share screen state
 *   (page, selectedIds, deleting) to manage the catalog and delete products (UC13).
 */

/** UI-06 Manage Product Catalog (UC13 delete; links to UC11 and UC12). */
@Component({
  selector: 'app-manage-product-screen',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="bar">
      <h1 class="screen-title">Manage Product Catalog</h1>
      <div class="actions">
        <a class="button" routerLink="/manager/products/new">+ Create Product</a>
        <button type="button" class="danger" [disabled]="selectedIds.length === 0 || deleting" (click)="deleteSelected()">
          Delete selected ({{ selectedIds.length }}/{{ maxPerRequest }})
        </button>
      </div>
    </div>

    <div class="table-box">
      <table>
        <thead>
          <tr><th></th><th>ID</th><th>Title</th><th>Type</th><th>Category</th><th class="num">Current price</th>
            <th class="num">Stock</th><th>Status</th><th></th></tr>
        </thead>
        <tbody>
          @for (product of page.items; track product.id) {
            <tr>
              <td><input type="checkbox" [id]="'select-' + product.id" [checked]="selectedIds.includes(product.id)"
                (change)="toggle(product.id)" [attr.aria-label]="'Select ' + product.title" /></td>
              <td class="num">{{ product.id }}</td>
              <td><a [routerLink]="['/manager/products', product.id]">{{ product.title }}</a></td>
              <td>{{ product.type }}</td>
              <td>{{ product.category }}</td>
              <td class="num">{{ formatVnd(product.currentPrice) }}</td>
              <td class="num">{{ product.qtyStock }}</td>
              <td><span class="status" [class.off]="!product.active">{{ product.getStatusLabel() }}</span></td>
              <td><a [routerLink]="['/manager/products', product.id, 'edit']">Edit</a></td>
            </tr>
          } @empty {
            <tr><td colspan="9" class="placeholder">No products yet.</td></tr>
          }
        </tbody>
      </table>
    </div>

    @if (page.getTotalPages() > 1) {
      <div class="pager">
        <button type="button" class="secondary" [disabled]="page.page <= 1" (click)="load(page.page - 1)">Previous</button>
        <span>Page {{ page.page }} of {{ page.getTotalPages() }}</span>
        <button type="button" class="secondary" [disabled]="page.page >= page.getTotalPages()" (click)="load(page.page + 1)">Next</button>
      </div>
    }
  `,
  styles: `
    .bar { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; margin-bottom: 16px; }
    .actions { display: flex; gap: 12px; }
    .table-box { overflow-x: auto; background: var(--bg-surface); border: 1px solid var(--border-default); border-radius: 8px; }
    table { width: 100%; border-collapse: collapse; }
    th, td { padding: 10px 12px; text-align: left; border-bottom: 1px solid var(--border-default); }
    th { color: var(--text-secondary); font-weight: 500; }
    td a { color: var(--primary); }
    .num { text-align: right; font-variant-numeric: tabular-nums; }
    .status { padding: 2px 8px; border-radius: 4px; color: var(--success); background: var(--success-subtle); }
    .status.off { color: var(--danger); background: var(--danger-subtle); }
    .pager { display: flex; justify-content: center; align-items: center; gap: 16px; margin-top: 16px; }
    .button, button { padding: 8px 16px; border: 0; border-radius: 4px; font: inherit; font-weight: 500; cursor: pointer;
      color: var(--text-on-primary); background: var(--primary); }
    button.danger { background: var(--danger); }
    button.secondary { color: var(--text-primary); background: var(--bg-muted); }
    button:disabled { background: var(--text-disabled); cursor: not-allowed; }
  `,
})
export class ManageProductScreen implements OnInit {
  readonly maxPerRequest = 10;
  page = new Page<ManagedProduct>();
  selectedIds: number[] = [];
  deleting = false;
  formatVnd = MoneyFormatter.formatVnd;

  constructor(
    @Inject(PRODUCT_CATALOG_API) private api: ProductCatalogApi,
    private notification: NotificationService,
  ) {}

  ngOnInit(): void {
    this.load(1);
  }

  load(pageNumber: number): void {
    this.api.getProducts(pageNumber).subscribe({
      next: (page) => (this.page = page),
      error: (response: HttpErrorResponse) =>
        this.notification.showError(errorMessage(response, 'Cannot load the product catalog.')),
    });
  }

  toggle(id: number): void {
    if (this.selectedIds.includes(id)) {
      this.selectedIds = this.selectedIds.filter((selected) => selected !== id);
    } else if (this.selectedIds.length >= this.maxPerRequest) {
      this.notification.showError(`You can delete at most ${this.maxPerRequest} products at a time.`);
    } else {
      this.selectedIds = [...this.selectedIds, id];
    }
  }

  deleteSelected(): void {
    const count = this.selectedIds.length;
    if (!confirm(`Delete ${count} selected product(s)? Products still in stock are deactivated instead.`)) return;
    this.deleting = true;
    this.api.deleteProducts(this.selectedIds).subscribe({
      next: (result) => {
        this.deleting = false;
        this.selectedIds = [];
        if (result.failedIds.length) {
          this.notification.showError(`${result.message} Failed ids: ${result.failedIds.join(', ')}.`);
        } else {
          this.notification.showSuccess(result.message);
        }
        this.load(this.page.page);
      },
      error: (response: HttpErrorResponse) => {
        this.deleting = false;
        this.notification.showError(errorMessage(response, 'Cannot delete the products. Please try again.'));
      },
    });
  }
}
