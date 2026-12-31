import { HttpErrorResponse } from '@angular/common/http';
import { Component, Inject, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { errorMessage, fieldErrors } from '../../../models/api-error';
import { ProductFormModel } from '../../../models/product-form';
import { PRODUCT_EDIT_API, ProductEditApi } from '../../../services/manager-product-api.tokens';
import { NotificationService } from '../../../services/notification.service';
import { ProductFormComponent } from './product-form';

/*
 * SOLID (Lab 12 -> Refactored):
 *   - ISP: Conforms. Injects ProductEditApi (only getProductForEdit() and updateProduct()) via
 *     PRODUCT_EDIT_API instead of the full ManagerProductApiClient.
 *   - DIP: Conforms. Depends on the ProductEditApi interface token rather than the concrete client.
 */

/*
 * Coupling:
 *   - ProductEditApi: Data coupling on getProductForEdit(productId); Stamp coupling on
 *     updateProduct(productId, model).
 *   - ProductFormComponent: Stamp coupling on ProductFormModel plus primitive flags/numbers.
 *   - NotificationService: Data coupling. showSuccess() and showError() take only a message string.
 *   - api-error (errorMessage): Data coupling. Extracts a string message from HttpErrorResponse.
 * Cohesion: Functional. ngOnInit(), saveChanges() and back() work together to load and save
 *   changes for an existing product in UC12.
 */

/** UI-05 Edit Product (UC12). */
@Component({
  selector: 'app-edit-product-screen',
  standalone: true,
  imports: [ProductFormComponent],
  template: `
    <h1 class="screen-title">Edit Product</h1>
    @if (model) {
      <app-product-form [model]="model" [editing]="true" [originalQty]="originalQty" submitLabel="Save Changes"
        [saving]="saving" [serverErrors]="serverErrors" (save)="saveChanges($event)" (cancel)="back()" />
    } @else if (!loadFailed) {
      <p class="placeholder">Loading...</p>
    }
  `,
})
export class EditProductScreen implements OnInit {
  productId = 0;
  model: ProductFormModel | null = null;
  originalQty: number | null = null;
  saving = false;
  serverErrors: Record<string, string> = {};
  loadFailed = false;

  constructor(
    @Inject(PRODUCT_EDIT_API) private api: ProductEditApi,
    private notification: NotificationService,
    private route: ActivatedRoute,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.productId = Number(this.route.snapshot.paramMap.get('id'));
    this.api.getProductForEdit(this.productId).subscribe({
      next: (model) => {
        this.model = model;
        this.originalQty = model.qtyStock;
      },
      error: (response: HttpErrorResponse) => {
        this.loadFailed = true;
        this.notification.showError(errorMessage(response, 'Cannot load the product.'));
      },
    });
  }

  saveChanges(model: ProductFormModel): void {
    this.saving = true;
    this.api.updateProduct(this.productId, model).subscribe({
      next: () => {
        this.notification.showSuccess('Product updated successfully.');
        this.router.navigate(['/manager/products', this.productId]);
      },
      error: (response: HttpErrorResponse) => {
        this.saving = false;
        this.serverErrors = fieldErrors(response);
        this.notification.showError(errorMessage(response, 'Cannot save the changes. Please try again.'));
      },
    });
  }

  back(): void {
    this.router.navigate(['/manager/products', this.productId]);
  }
}
