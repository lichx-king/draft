import { HttpParams } from '@angular/common/http';
import { PriceRange } from './price-range';
import { SearchType } from './search-type';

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
