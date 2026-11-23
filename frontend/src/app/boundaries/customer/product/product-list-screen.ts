import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { errorMessage } from '../../../models/api-error';
import { CartRequest } from '../../../models/cart-request';
import { Page } from '../../../models/page';
import { PriceRange } from '../../../models/price-range';
import { ProductSummary } from '../../../models/product-summary';
import { ListState } from '../../../models/screen-states';
import { SearchCriteria } from '../../../models/search-criteria';
import { SearchType } from '../../../models/search-type';
import { CartService } from '../../../services/cart.service';
import { NotificationService } from '../../../services/notification.service';
import { ProductApiClient } from '../../../services/product-api-client';
import { ProductCard } from './product-card';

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
  protected readonly SearchType = SearchType;
  protected readonly ListState = ListState;
  protected readonly maxKeywordLength = 100;

  constructor(
    private apiClient: ProductApiClient,
    private cartService: CartService,
    private notification: NotificationService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.browseProducts();
  }

  browseProducts(): void {
    this.state = ListState.LOADING;
    this.criteria = SearchCriteria.empty();
    this.apiClient.getRandomProducts().subscribe({
      next: (list) => {
        this.displayProducts(list);
        this.state = ListState.BROWSING;
      },
      error: (err: HttpErrorResponse) => this.showError(errorMessage(err, 'Cannot load products. Please try again.')),
    });
  }

  searchProducts(keyword: string, searchType: SearchType): void {
    this.criteria = this.criteria.withKeyword(keyword, searchType);
    this.keywordInput = this.criteria.keyword;
    this.loadResults();
  }

  filterProducts(priceRange: PriceRange): void {
    this.criteria = this.criteria.withPriceRange(priceRange);
    this.loadResults();
  }

  changePage(page: number): void {
    if (page < 1 || page > this.totalPages) {
      return;
    }
    this.criteria = this.criteria.withPage(page);
    this.loadResults();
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

  protected displayProducts(products: ProductSummary[]): void {
    this.products = products;
    this.totalItems = products.length;
    this.totalPages = 1;
  }

  protected displaySearchResults(result: Page<ProductSummary>): void {
    if (result.isEmpty()) {
      this.products = [];
      this.totalItems = 0;
      this.totalPages = 0;
      this.state = ListState.NO_RESULTS;
      return;
    }
    this.products = result.items;
    this.totalItems = result.totalItems;
    this.totalPages = result.getTotalPages();
    this.state = ListState.RESULTS;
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

  /** Search when there is a keyword, filter otherwise; back to the random list when nothing is set. */
  private loadResults(): void {
    if (!this.criteria.hasKeyword() && this.criteria.priceRange === PriceRange.ALL) {
      this.browseProducts();
      return;
    }
    this.state = ListState.LOADING;
    const request = this.criteria.hasKeyword()
      ? this.apiClient.searchProducts(this.criteria)
      : this.apiClient.filterProducts(this.criteria);
    request.subscribe({
      next: (page) => this.displaySearchResults(page),
      error: (err: HttpErrorResponse) => this.showError(errorMessage(err, 'Cannot search products. Please try again.')),
    });
  }
}
