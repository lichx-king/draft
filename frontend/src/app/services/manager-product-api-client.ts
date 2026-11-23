import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ManagedProduct } from '../models/managed-product';
import { Page } from '../models/page';
import { ProductFormModel } from '../models/product-form';

export interface DeleteResult {
  deletedCount: number;
  failedIds: number[];
  message: string;
}

/** Product Manager calls of UC11-UC13 (Lab 06, ManagerProductApiClient). Needs a logged-in session. */
@Injectable({ providedIn: 'root' })
export class ManagerProductApiClient {
  private readonly baseUrl = '/api/manager/products';

  constructor(private http: HttpClient) {}

  getProducts(page: number): Observable<Page<ManagedProduct>> {
    return this.http
      .get(this.baseUrl, { params: { page } })
      .pipe(map((json) => Page.fromJson(json, ManagedProduct.fromJson)));
  }

  getProductForEdit(productId: number): Observable<ProductFormModel> {
    return this.http.get<ProductFormModel>(`${this.baseUrl}/${productId}/form`);
  }

  addProduct(model: ProductFormModel): Observable<number> {
    return this.http.post<{ id: number }>(this.baseUrl, model).pipe(map((body) => body.id));
  }

  updateProduct(productId: number, model: ProductFormModel): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${productId}`, model);
  }

  deleteProducts(productIds: number[]): Observable<DeleteResult> {
    return this.http.delete<DeleteResult>(this.baseUrl, { body: productIds });
  }
}
