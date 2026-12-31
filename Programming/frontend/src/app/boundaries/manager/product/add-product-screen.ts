import { HttpErrorResponse } from '@angular/common/http';
import { Component, Inject } from '@angular/core';
import { Router } from '@angular/router';
import { errorMessage, fieldErrors } from '../../../models/api-error';
import { ProductFormModel, emptyProductForm } from '../../../models/product-form';
import { PRODUCT_CREATE_API, ProductCreateApi } from '../../../services/manager-product-api.tokens';
import { NotificationService } from '../../../services/notification.service';
import { ProductFormComponent } from './product-form';

/*
 * SOLID (Lab 12 -> Refactored):
 *   - ISP: Conforms. Injects ProductCreateApi (only addProduct()) via PRODUCT_CREATE_API instead
 *     of the full ManagerProductApiClient.
 *   - DIP: Conforms. Depends on the ProductCreateApi interface token rather than the concrete client.
 */

/*
 * Coupling:
 *   - ProductCreateApi: Stamp coupling on ProductFormModel; sees only addProduct().
 *   - ProductFormComponent: Stamp coupling. Passes the whole ProductFormModel via [model] and
 *     receives it back from (save), alongside primitive inputs (submitLabel, saving).
 *   - NotificationService: Data coupling. showSuccess() and showError() take only a message string.
 *   - api-error (errorMessage): Data coupling. Extracts a string message from HttpErrorResponse.
 * Cohesion: Functional. create() and back() handle the single screen workflow of creating a new
 *   product for UC11.
 */

/** UI-04 Create Product (UC11). */
@Component({
  selector: 'app-add-product-screen',
  standalone: true,
  imports: [ProductFormComponent],
  template: `
    <h1 class="screen-title">Create Product</h1>
    <app-product-form [model]="model" submitLabel="Create Product" [saving]="saving" [serverErrors]="serverErrors"
      (save)="create($event)" (cancel)="back()" />
  `,
})
export class AddProductScreen {
  model: ProductFormModel = emptyProductForm();
  saving = false;
  serverErrors: Record<string, string> = {};

  constructor(
    @Inject(PRODUCT_CREATE_API) private api: ProductCreateApi,
    private notification: NotificationService,
    private router: Router,
  ) {}

  create(model: ProductFormModel): void {
    this.saving = true;
    this.api.addProduct(model).subscribe({
      next: (id) => {
        this.notification.showSuccess('Product created successfully.');
        this.router.navigate(['/manager/products', id]);
      },
      error: (response: HttpErrorResponse) => {
        this.saving = false;
        this.serverErrors = fieldErrors(response);
        this.notification.showError(errorMessage(response, 'Cannot create the product. Please try again.'));
      },
    });
  }

  back(): void {
    this.router.navigate(['/manager/products']);
  }
}
