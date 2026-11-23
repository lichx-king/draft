import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { Page } from '../models/page';
import { ProductDetail } from '../models/product-detail';
import { ProductSummary } from '../models/product-summary';
import { SearchCriteria } from '../models/search-criteria';

/** Calls the public product API (Customer side) and the manager product detail. */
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

  /** Product Manager view (any status); the session cookie is sent automatically. */
  getProductDetailForManager(productId: number): Observable<ProductDetail> {
    return this.http.get(`/api/manager/products/${productId}`).pipe(map(ProductDetail.fromJson));
  }
}
