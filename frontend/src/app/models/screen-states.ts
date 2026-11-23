/** States of the Product List screen. */
export enum ListState {
  LOADING = 'LOADING',
  BROWSING = 'BROWSING',
  RESULTS = 'RESULTS',
  NO_RESULTS = 'NO_RESULTS',
  ERROR = 'ERROR',
}

/** States of the Product Detail screen. */
export enum DetailState {
  LOADING = 'LOADING',
  LOADED = 'LOADED',
  NOT_FOUND = 'NOT_FOUND',
  ERROR = 'ERROR',
}
