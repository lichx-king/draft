import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { Page } from '../models/page';
import { ProductDetail } from '../models/product-detail';
import { ProductSummary } from '../models/product-summary';
import { SearchCriteria } from '../models/search-criteria';

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It only calls the public product API of the Customer.
 *   - ISP: Conforms. The manager call moved to ManagerProductApiClient, so the Customer screens do not
 *     see it.
 *   - DIP: Conforms. HttpClient is injected through the constructor.
 */
/*
 * Coupling:
 *   - HttpClient: Data coupling. Passes a URL and query parameters.
 *   - SearchCriteria: Stamp coupling. Receives the whole criteria and calls toQueryParams(); every
 *     field becomes a parameter, so passing the object is deliberate.
 *   - ProductSummary, ProductDetail, Page: Data coupling. Their fromJson() factories take the JSON
 *     answer.
 *   - BrowseProductsController, SearchProductsController, ViewProductController (HTTP): Data
 *     coupling. Only URL paths, query parameters and JSON are exchanged.
 * Cohesion: Functional. All methods read products from the public API.
 */
/** Calls the public product API (Customer side). */
@Injectable({ providedIn: 'root' })
export class ProductApiClient {
  private readonly baseUrl = '/api/products';

  constructor(private http: HttpClient) {}

  getRandomProducts(): Observable<ProductSummary[]> {
    return this.http.get<any[]>(`${this.baseUrl}/random`).pipe(map((list) => list.map(ProductSummary.fromJson)));
  }

  searchProducts(criteria: SearchCriteria): Observable<Page<ProductSummary>> {
    return this.http
      .get(`${this.baseUrl}/search`, { params: criteria.toQueryParams() })
      .pipe(map((json) => Page.fromJson(json, ProductSummary.fromJson)));
  }

  filterProducts(criteria: SearchCriteria): Observable<Page<ProductSummary>> {
    return this.http
      .get(`${this.baseUrl}/filter`, { params: criteria.toQueryParams() })
      .pipe(map((json) => Page.fromJson(json, ProductSummary.fromJson)));
  }

  /** HTTP 404 is passed on unchanged. */
  getProductDetail(productId: number): Observable<ProductDetail> {
    return this.http.get(`${this.baseUrl}/${productId}`).pipe(map(ProductDetail.fromJson));
  }
}
