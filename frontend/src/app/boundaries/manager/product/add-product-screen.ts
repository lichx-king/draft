import { HttpErrorResponse } from '@angular/common/http';
import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { errorMessage } from '../../../models/api-error';
import { ProductFormModel, emptyProductForm } from '../../../models/product-form';
import { ManagerProductApiClient } from '../../../services/manager-product-api-client';
import { NotificationService } from '../../../services/notification.service';
import { ProductFormComponent } from './product-form';

/** UI-04 Create Product (UC11). */
@Component({
  selector: 'app-add-product-screen',
  standalone: true,
  imports: [ProductFormComponent],
  template: `
    <h1 class="screen-title">Create Product</h1>
    <app-product-form [model]="model" submitLabel="Create Product" [saving]="saving"
      (save)="create($event)" (cancel)="back()" />
  `,
})
export class AddProductScreen {
  model: ProductFormModel = emptyProductForm();
  saving = false;

  constructor(
    private api: ManagerProductApiClient,
    private notification: NotificationService,
    private router: Router,
  ) {}

  create(model: ProductFormModel): void {
    this.saving = true;
    this.api.addProduct(model).subscribe({
      next: (id) => {
        this.notification.showSuccess('Product created.');
        this.router.navigate(['/manager/products', id]);
      },
      error: (response: HttpErrorResponse) => {
        this.saving = false;
        this.notification.showError(errorMessage(response, 'Cannot create the product. Please try again.'));
      },
    });
  }

  back(): void {
    this.router.navigate(['/manager/products']);
  }
}
