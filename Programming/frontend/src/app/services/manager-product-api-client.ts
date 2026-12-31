import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ManagedProduct } from '../models/managed-product';
import { Page } from '../models/page';
import { ProductDetail } from '../models/product-detail';
import { ProductFormModel } from '../models/product-form';
import type { ProductCatalogApi, ProductCreateApi, ProductEditApi } from './manager-product-api.tokens';

export interface DeleteResult {
  deletedCount: number;
  deactivatedCount: number;
  failedIds: number[];
  message: string;
}

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Encapsulates HTTP calls to /api/manager/products.
 *   - ISP, DIP: Conforms. Implements ProductCreateApi, ProductEditApi and ProductCatalogApi so
 *     each manager screen injects only the role-specific interface it needs.
 */

/*
 * Coupling:
 *   - ManagedProduct: Data coupling. Passes ManagedProduct.fromJson into Page.fromJson() to map rows.
 *   - Page: Data coupling. Calls Page.fromJson() to deserialize the paginated response.
 *   - ProductDetail: Data coupling. Its fromJson() factory takes the JSON answer.
 *   - ProductFormModel: Stamp coupling. getProductForEdit() returns the whole form model;
 *     addProduct() and updateProduct() send the entire ProductFormModel as the request payload.
 *   - DeleteResult: Data coupling. Typed response payload returned by deleteProducts().
 * Cohesion: Communicational. All six methods (getProducts, getProductDetail, getProductForEdit,
 *   addProduct, updateProduct, deleteProducts) call the same /api/manager/products endpoint for the
 *   Product Manager.
 */

/** Product Manager calls (Lab 06, ManagerProductApiClient). Needs a logged-in session. */
@Injectable({ providedIn: 'root' })
export class ManagerProductApiClient implements ProductCreateApi, ProductEditApi, ProductCatalogApi {
  private readonly baseUrl = '/api/manager/products';

  constructor(private http: HttpClient) {}

  getProducts(page: number): Observable<Page<ManagedProduct>> {
    return this.http
      .get(this.baseUrl, { params: { page } })
      .pipe(map((json) => Page.fromJson(json, ManagedProduct.fromJson)));
  }

  /** Detail of a product in any status, with its stock information (UC04, manager view). */
  getProductDetail(productId: number): Observable<ProductDetail> {
    return this.http.get(`${this.baseUrl}/${productId}`).pipe(map(ProductDetail.fromJson));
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
