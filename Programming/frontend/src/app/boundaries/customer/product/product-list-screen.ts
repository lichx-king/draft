import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { errorMessage } from '../../../models/api-error';
import { CartRequest } from '../../../models/cart-request';
import { ListState } from '../../../models/list-state';
import { Page } from '../../../models/page';
import { PriceRange } from '../../../models/price-range';
import { ProductSummary } from '../../../models/product-summary';
import { SearchCriteria } from '../../../models/search-criteria';
import { SearchType } from '../../../models/search-type';
import { CartService } from '../../../services/cart.service';
import { NotificationService } from '../../../services/notification.service';
import { ProductSearchService } from '../../../services/product-search.service';
import { ProductCard } from './product-card';

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It shows the list and the state of the search form; ProductSearchService decides
 *     which request the criteria need. The summary line stays here because it is text of this screen.
 *   - DIP: Conforms. Its services are injected through the constructor.
 */
/*
 * Coupling:
 *   - ProductSearchService: Stamp coupling. find() receives the whole SearchCriteria.
 *   - CartService: Data coupling. addToCart() takes only the product id and the quantity.
 *   - NotificationService: Data coupling. Passes only a message.
 *   - Router: Data coupling. navigate() takes only the product id.
 *   - ProductCard: Stamp coupling. Receives the whole ProductSummary; sends back only an id or a
 *     CartRequest (data coupling).
 *   - Page, ProductSummary: Stamp coupling. Whole objects are kept; page and pageSize of a Page are
 *     not read.
 *   - SearchCriteria, PriceRange, SearchType, ListState: Data coupling. Immutable values and enum
 *     literals.
 *   - errorMessage (api-error): Data coupling. Takes the HTTP error and a fallback text.
 * Cohesion: Communicational. browseProducts(), searchProducts(), filterProducts() and changePage()
 *   share the state of the screen (criteria, products, state, totals); addToCart() only forwards a
 *   card event to the cart and uses none of it.
 */
/**
 * Product List & Search screen (UI-01, UI-01b, UI-01c). Home screen of the Customer: 20 random
 * products, search by title or category, filter by price range, add to cart.
 */
@Component({
  selector: 'app-product-list-screen',
  standalone: true,
  imports: [FormsModule, ProductCard],
  templateUrl: './product-list-screen.html',
  styleUrls: ['./product-shared.css', './product-list-screen.css'],
})
export class ProductListScreen implements OnInit {
  protected products: ProductSummary[] = [];
  protected criteria = SearchCriteria.empty();
  protected priceRanges = PriceRange.values();
  protected state = ListState.LOADING;
  protected totalItems = 0;
  protected totalPages = 0;

  /** Values bound to the search form before the Customer clicks Search. */
  protected keywordInput = '';
  protected searchTypeInput = SearchType.TITLE;
  /** Message under the search form; empty when the keyword is valid. */
  protected keywordError = '';
  protected readonly SearchType = SearchType;
  protected readonly ListState = ListState;
  protected readonly maxKeywordLength = 100;

  private request?: Subscription;

  constructor(
    private productSearch: ProductSearchService,
    private cartService: CartService,
    private notification: NotificationService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.browseProducts();
  }

  /** Shows 20 random products (UC01). */
  browseProducts(): void {
    this.keywordError = '';
    this.criteria = SearchCriteria.empty();
    this.loadProducts();
  }

  /** UC02. Without a keyword the current list stays and the Customer is asked for one. */
  searchProducts(keyword: string, searchType: SearchType): void {
    if (!keyword.trim()) {
      this.keywordError = 'Please enter a keyword.';
      return;
    }
    this.keywordError = '';
    this.criteria = this.criteria.withKeyword(keyword, searchType);
    this.keywordInput = this.criteria.keyword;
    this.loadProducts();
  }

  /** UC03. Keeps the current search, unless the Customer has emptied the keyword field. */
  filterProducts(priceRange: PriceRange): void {
    this.keywordError = '';
    if (!this.keywordInput.trim()) {
      this.criteria = this.criteria.withKeyword('', this.criteria.searchType);
    }
    this.criteria = this.criteria.withPriceRange(priceRange);
    this.loadProducts();
  }

  changePage(page: number): void {
    if (page < 1 || page > this.totalPages) {
      return;
    }
    this.criteria = this.criteria.withPage(page);
    this.loadProducts();
  }

  selectProduct(productId: number): void {
    this.router.navigate(['/products', productId]);
  }

  addToCart(request: CartRequest): void {
    this.cartService.addToCart(request.productId, request.quantity).subscribe({
      next: () => this.notification.showSuccess('Added to cart.'),
      error: (err: HttpErrorResponse) => this.notification.showError(errorMessage(err, 'Cannot add the product to the cart.')),
    });
  }

  protected displaySearchResults(result: Page<ProductSummary>): void {
    this.products = result.items;
    this.totalItems = result.totalItems;
    this.totalPages = result.getTotalPages();
    if (this.criteria.isEmpty()) {
      this.state = result.isEmpty() ? ListState.NO_PRODUCTS : ListState.BROWSING;
    } else {
      this.state = result.isEmpty() ? ListState.NO_RESULTS : ListState.RESULTS;
    }
  }

  protected showError(message: string): void {
    this.state = ListState.ERROR;
    this.notification.showError(message);
  }

  getResultSummary(): string {
    if (this.state === ListState.BROWSING) {
      return `Showing ${this.totalItems} products`;
    }
    const count = `${this.totalItems} product${this.totalItems === 1 ? '' : 's'} found`;
    const by = this.criteria.searchType === SearchType.CATEGORY ? 'category' : 'title';
    const keyword = this.criteria.hasKeyword() ? ` for ${by} "${this.criteria.keyword}"` : '';
    const price = this.criteria.priceRange === PriceRange.ALL ? '' : ` · ${this.criteria.priceRange.label}`;
    return count + keyword + price;
  }

  protected get pages(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }

  /** Cancels the request still running, so that an old answer never replaces a newer one. */
  private loadProducts(): void {
    const fallback = `Cannot ${this.criteria.isEmpty() ? 'load' : 'search'} products. Please try again.`;
    this.state = ListState.LOADING;
    this.request?.unsubscribe();
    this.request = this.productSearch.find(this.criteria).subscribe({
      next: (page) => this.displaySearchResults(page),
      error: (err: HttpErrorResponse) => this.showError(errorMessage(err, fallback)),
    });
  }
}
