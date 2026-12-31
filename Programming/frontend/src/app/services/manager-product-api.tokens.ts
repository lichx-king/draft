import { InjectionToken, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ManagedProduct } from '../models/managed-product';
import { Page } from '../models/page';
import { ProductFormModel } from '../models/product-form';
import { DeleteResult, ManagerProductApiClient } from './manager-product-api-client';

/*
 * Design Decision (Segregated client interfaces + Angular InjectionTokens, no GoF pattern):
 *   - Rationale: Each manager screen calls only one or two methods of ManagerProductApiClient.
 *     Narrow TypeScript interfaces backed by root-provided InjectionTokens solve ISP and DIP
 *     directly without wrapping HttpClient in separate Proxy or Facade classes.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - ISP: Conforms. AddProductScreen, EditProductScreen and ManageProductScreen each depend only
 *     on the operations they invoke.
 *   - DIP: Conforms. Screens depend on narrow abstractions (tokens) rather than the concrete
 *     ManagerProductApiClient class, simplifying isolated unit tests.
 */
/*
 * Coupling:
 *   - ManagerProductApiClient: Wired only in the root token factory; screens do not import it.
 * Cohesion: Functional. Declares role-specific API contracts for UC11, UC12 and UC13 screens.
 */

/** Narrow API contract for UI-04 Create Product (UC11). */
export interface ProductCreateApi {
  addProduct(model: ProductFormModel): Observable<number>;
}

/** Narrow API contract for UI-05 Edit Product (UC12). */
export interface ProductEditApi {
  getProductForEdit(productId: number): Observable<ProductFormModel>;
  updateProduct(productId: number, model: ProductFormModel): Observable<void>;
}

/** Narrow API contract for UI-06 Manage Product Catalog (UC13). */
export interface ProductCatalogApi {
  getProducts(page: number): Observable<Page<ManagedProduct>>;
  deleteProducts(productIds: number[]): Observable<DeleteResult>;
}

export const PRODUCT_CREATE_API = new InjectionToken<ProductCreateApi>('PRODUCT_CREATE_API', {
  providedIn: 'root',
  factory: () => inject(ManagerProductApiClient),
});

export const PRODUCT_EDIT_API = new InjectionToken<ProductEditApi>('PRODUCT_EDIT_API', {
  providedIn: 'root',
  factory: () => inject(ManagerProductApiClient),
});

export const PRODUCT_CATALOG_API = new InjectionToken<ProductCatalogApi>('PRODUCT_CATALOG_API', {
  providedIn: 'root',
  factory: () => inject(ManagerProductApiClient),
});
