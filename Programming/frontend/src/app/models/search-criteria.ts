import { HttpParams } from '@angular/common/http';
import { PriceRange } from './price-range';
import { SearchType } from './search-type';

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only holds the search state of the Product List screen.
 */
/*
 * Coupling:
 *   - SearchType, PriceRange: Data coupling. Stores one value of each.
 *   - HttpParams: Data coupling. toQueryParams() sets simple values.
 * Cohesion: Functional. Holds the immutable search state of the Product List screen and its query
 *   parameters.
 */
/** Immutable search state of the Product List screen. Every change returns a new object. */
export class SearchCriteria {
  constructor(
    public readonly keyword: string = '',
    public readonly searchType: SearchType = SearchType.TITLE,
    public readonly priceRange: PriceRange = PriceRange.ALL,
    public readonly page: number = 1,
  ) {}

  static empty(): SearchCriteria {
    return new SearchCriteria('', SearchType.TITLE, PriceRange.ALL, 1);
  }

  withKeyword(keyword: string, searchType: SearchType): SearchCriteria {
    return new SearchCriteria((keyword ?? '').trim(), searchType, this.priceRange, 1);
  }

  withPriceRange(priceRange: PriceRange): SearchCriteria {
    return new SearchCriteria(this.keyword, this.searchType, priceRange, 1);
  }

  withPage(page: number): SearchCriteria {
    return new SearchCriteria(this.keyword, this.searchType, this.priceRange, page);
  }

  hasKeyword(): boolean {
    return this.keyword.length > 0;
  }

  /** Neither a keyword nor a price range: the screen shows random products. */
  isEmpty(): boolean {
    return !this.hasKeyword() && this.priceRange === PriceRange.ALL;
  }

  toQueryParams(): HttpParams {
    let params = new HttpParams()
      .set('searchType', this.searchType)
      .set('priceRange', this.priceRange.code)
      .set('page', this.page);
    if (this.hasKeyword()) {
      params = params.set('keyword', this.keyword);
    }
    return params;
  }
}
