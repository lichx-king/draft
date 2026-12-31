/*
 * SOLID (Lab 12):
 *   - OCP: Conforms. The item type is a type parameter; a new kind of list needs no change.
 */
/*
 * Coupling:
 *   - None: No dependency: the item type is a type parameter and fromJson() receives the function
 *     that creates one item (data coupling).
 * Cohesion: Functional. Describes one page of results and computes its number of pages.
 */
/** Generic page of results returned by the server for search, filter and the catalog table. */
export class Page<T> {
  constructor(
    public items: T[] = [],
    public page: number = 1,
    public pageSize: number = 20,
    public totalItems: number = 0,
  ) {}

  static fromJson<T>(json: any, mapItem: (json: any) => T): Page<T> {
    return new Page<T>((json.items ?? []).map(mapItem), json.page, json.pageSize, json.totalItems);
  }

  getTotalPages(): number {
    return Math.ceil(this.totalItems / this.pageSize);
  }

  isEmpty(): boolean {
    return this.totalItems === 0;
  }
}
