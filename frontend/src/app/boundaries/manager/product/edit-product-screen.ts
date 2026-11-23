import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { errorMessage } from '../../../models/api-error';
import { ProductFormModel } from '../../../models/product-form';
import { ManagerProductApiClient } from '../../../services/manager-product-api-client';
import { NotificationService } from '../../../services/notification.service';
import { ProductFormComponent } from './product-form';

/** UI-05 Edit Product (UC12). */
@Component({
  selector: 'app-edit-product-screen',
  standalone: true,
  imports: [ProductFormComponent],
  template: `
    <h1 class="screen-title">Edit Product</h1>
    @if (model) {
      <app-product-form [model]="model" [editing]="true" [originalQty]="originalQty" submitLabel="Save Changes"
        [saving]="saving" (save)="saveChanges($event)" (cancel)="back()" />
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
  loadFailed = false;

  constructor(
    private api: ManagerProductApiClient,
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
        this.notification.showSuccess('Product updated.');
        this.router.navigate(['/manager/products', this.productId]);
      },
      error: (response: HttpErrorResponse) => {
        this.saving = false;
        this.notification.showError(errorMessage(response, 'Cannot save the changes. Please try again.'));
      },
    });
  }

  back(): void {
    this.router.navigate(['/manager/products', this.productId]);
  }
}
