/*
 * Coupling:
 *   - No outgoing dependencies on other project modules.
 *   - AddProductScreen, EditProductScreen, ProductFormComponent, ManagerProductApiClient: Stamp
 *     coupling. Bundles fields for four product types into one flat interface where screens use
 *     only the subset matching type.
 * Cohesion: Communicational. Defines the form fields and emptyProductForm() initializer for
 *   creating or editing a product.
 */

/**
 * Add / edit product form (Lab 06, ProductFormModel). Matches backend ProductFormDTO.
 * Dates are yyyy-MM-dd; authors are comma separated; tracks are "Title | m:ss", one per line;
 * sections are one per line.
 */
export interface ProductFormModel {
  type: 'BOOK' | 'NEWSPAPER' | 'CD' | 'DVD';
  title: string;
  category: string;
  description: string;
  imageUrl: string | null;
  barcode: string;
  height: number | null;
  width: number | null;
  length: number | null;
  weight: number | null;
  originalValue: number | null;
  currentPrice: number | null;
  qtyStock: number | null;
  stockChangeReason: string | null;
  authors: string | null;
  coverType: string | null;
  publisher: string | null;
  publicationDate: string | null;
  numberOfPages: number | null;
  language: string | null;
  genre: string | null;
  editorInChief: string | null;
  issueNumber: number | null;
  publicationFrequency: string | null;
  issn: string | null;
  sections: string | null;
  artists: string | null;
  recordLabel: string | null;
  tracks: string | null;
  releaseDate: string | null;
  discType: string | null;
  director: string | null;
  runtime: number | null;
  studio: string | null;
  subtitles: string | null;
}

export function emptyProductForm(): ProductFormModel {
  return {
    type: 'BOOK', title: '', category: '', description: '', imageUrl: null, barcode: '',
    height: null, width: null, length: null, weight: null,
    originalValue: null, currentPrice: null, qtyStock: 0, stockChangeReason: null,
    authors: null, coverType: 'PAPERBACK', publisher: null, publicationDate: null, numberOfPages: null,
    language: null, genre: null, editorInChief: null, issueNumber: null, publicationFrequency: null,
    issn: null, sections: null, artists: null, recordLabel: null, tracks: null, releaseDate: null,
    discType: 'BLURAY', director: null, runtime: null, studio: null, subtitles: null,
  };
}
