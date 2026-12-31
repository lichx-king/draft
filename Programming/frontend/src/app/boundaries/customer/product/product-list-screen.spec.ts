import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { Page } from '../../../models/page';
import { PriceRange } from '../../../models/price-range';
import { ProductSummary } from '../../../models/product-summary';
import { SearchCriteria } from '../../../models/search-criteria';
import { SearchType } from '../../../models/search-type';
import { CartService } from '../../../services/cart.service';
import { NotificationService } from '../../../services/notification.service';
import { ProductSearchService } from '../../../services/product-search.service';
import { ProductListScreen } from './product-list-screen';

/** ProductListScreen against the alternative flows of UC01, UC02 and UC03 in the SRS. */
describe('ProductListScreen', () => {
  let fixture: ComponentFixture<ProductListScreen>;
  let search: jasmine.SpyObj<ProductSearchService>;

  const product = new ProductSummary(1, 'Clean Code', 'BOOK', 'Programming', 200000, null);
  const onePage = new Page([product], 1, 20, 1);
  const noProduct = new Page<ProductSummary>([], 1, 20, 0);

  const page = (): HTMLElement => fixture.nativeElement;
  const text = (selector: string) => page().querySelector(selector)?.textContent?.trim() ?? null;
  const lastCriteria = (): SearchCriteria => search.find.calls.mostRecent().args[0];

  async function open(answer: Page<ProductSummary>): Promise<void> {
    search.find.and.returnValue(of(answer));
    fixture = TestBed.createComponent(ProductListScreen);
    await refresh();
  }

  async function refresh(): Promise<void> {
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  async function type(keyword: string): Promise<void> {
    const input = page().querySelector<HTMLInputElement>('input.keyword')!;
    input.value = keyword;
    input.dispatchEvent(new Event('input'));
    await refresh();
  }

  async function click(selector: string, index = 0): Promise<void> {
    page().querySelectorAll<HTMLButtonElement>(selector)[index].click();
    await refresh();
  }

  beforeEach(() => {
    search = jasmine.createSpyObj<ProductSearchService>('ProductSearchService', ['find']);
    TestBed.configureTestingModule({
      imports: [ProductListScreen],
      providers: [
        provideRouter([]),
        { provide: ProductSearchService, useValue: search },
        { provide: CartService, useValue: {} },
        { provide: NotificationService, useValue: jasmine.createSpyObj('NotificationService', ['showError', 'showSuccess']) },
      ],
    });
  });

  it('shows the random products when it opens (UC01)', async () => {
    await open(onePage);

    expect(lastCriteria().isEmpty()).toBeTrue();
    expect(text('.summary')).toBe('Showing 1 products');
    expect(page().querySelectorAll('app-product-card').length).toBe(1);
  });

  it('shows "No products available" when the store has no active product (UC01)', async () => {
    await open(noProduct);

    expect(text('.empty h2')).toBe('No products available');
    expect(page().querySelector('.summary')).toBeNull();
    expect(text('.subtitle')).toBe('');
  });

  for (const keyword of ['', '   ']) {
    it(`asks for a keyword and keeps the list when the keyword is "${keyword}" (UC02)`, async () => {
      await open(onePage);
      await type(keyword);
      await click('button.search');

      expect(text('.keyword-error')).toBe('Please enter a keyword.');
      expect(page().querySelector('input.keyword')!.classList).toContain('invalid');
      expect(search.find).toHaveBeenCalledTimes(1);
      expect(page().querySelectorAll('app-product-card').length).toBe(1);
    });
  }

  it('removes the message when the Customer types and then searches (UC02)', async () => {
    await open(onePage);
    await click('button.search');
    await type('clean');
    expect(page().querySelector('.keyword-error')).toBeNull();

    await click('button.search');
    expect(lastCriteria().keyword).toBe('clean');
    expect(lastCriteria().searchType).toBe(SearchType.TITLE);
  });

  it('shows "No products found" when a search has no result (UC02)', async () => {
    await open(onePage);
    search.find.and.returnValue(of(noProduct));
    await type('zzz');
    await click('button.search');

    expect(text('.empty h2')).toBe('No products found');
  });

  it('keeps the search when a price range is chosen (UC03)', async () => {
    await open(onePage);
    await type('clean');
    await click('button.search');
    await click('button.chip', 1);

    expect(lastCriteria().keyword).toBe('clean');
    expect(lastCriteria().priceRange).toBe(PriceRange.values()[1]);
  });

  it('ends the search when the keyword field was emptied before a price range is chosen (UC03)', async () => {
    await open(onePage);
    await type('clean');
    await click('button.search');
    await type('');
    await click('button.search');
    await click('button.chip', 0);

    expect(lastCriteria().isEmpty()).toBeTrue();
    expect(page().querySelector('.keyword-error')).toBeNull();
  });

  it('offers "Try again" when the products cannot be read', async () => {
    await open(onePage);
    search.find.and.returnValue(throwError(() => new HttpErrorResponse({ status: 500 })));
    await click('button.chip', 1);
    expect(text('.state-message button')).toBe('Try again');

    search.find.and.returnValue(of(onePage));
    await click('.state-message button');
    expect(page().querySelectorAll('app-product-card').length).toBe(1);
  });
});
