import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { Page } from '../models/page';
import { ProductSummary } from '../models/product-summary';
import { SearchCriteria } from '../models/search-criteria';
import { ProductApiClient } from './product-api-client';

/*
 * Design Decision (Extracted service, not a GoF Facade):
 *   - Rationale: The rule that picks the request (random list, search or filter) was inside
 *     ProductListScreen. Moving it here is enough to change or test it without the screen. It stands in
 *     front of one class only, so calling it a Facade would promise more than it does.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only decides which list the criteria ask for.
 *   - DIP: Conforms. ProductApiClient is injected through the constructor.
 */
/*
 * Coupling:
 *   - ProductApiClient: Stamp coupling. Passes the whole SearchCriteria.
 *   - SearchCriteria, Page, ProductSummary: Data coupling. Immutable criteria in, one page out.
 * Cohesion: Functional. One operation: find the products of the criteria.
 */
/** Finds the products that the Product List screen shows for its current criteria (UC01-UC03). */
@Injectable({ providedIn: 'root' })
export class ProductSearchService {
  constructor(private apiClient: ProductApiClient) {}

  /** Random products when nothing is set, a search when there is a keyword, a filter otherwise. */
  find(criteria: SearchCriteria): Observable<Page<ProductSummary>> {
    if (criteria.isEmpty()) {
      return this.apiClient
        .getRandomProducts()
        .pipe(map((products) => new Page(products, 1, Math.max(products.length, 1), products.length)));
    }
    return criteria.hasKeyword()
      ? this.apiClient.searchProducts(criteria)
      : this.apiClient.filterProducts(criteria);
  }
}
