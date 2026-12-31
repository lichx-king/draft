/*
 * Design Decision (One lookup table, no pattern):
 *   - Rationale: The screens need only a label and a drawing for each product type. These are data,
 *     not behaviour, so one table replaces the switch of the icon and the map of the labels; a
 *     Strategy or Factory per type would add classes without any logic in them.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only tells how a product type is shown.
 *   - OCP: Conforms. A new product type adds one entry; ProductTypeIcon and the screens do not change.
 */
/*
 * Coupling:
 *   - None: No dependency. ProductTypeIcon, ProductCard, ProductDetailView and ProductFormComponent
 *     pass only the product type (data coupling).
 * Cohesion: Functional. Describes how each product type is shown.
 */
interface ProductTypeInfo {
  /** Text of the type badge. */
  label: string;
  /** Path data of the placeholder icon, drawn in a 24 x 24 box. */
  iconPath: string;
}

const PRODUCT_TYPES: Record<string, ProductTypeInfo> = {
  BOOK: {
    label: 'Book',
    iconPath: 'M5 4h12a2 2 0 0 1 2 2v14H7a2 2 0 0 1-2-2V4z M5 18a2 2 0 0 1 2-2h12',
  },
  NEWSPAPER: {
    label: 'Newspaper',
    iconPath: 'M6 4h14v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V8h2 M6 4v14M9 8h8M9 12h8M9 16h5',
  },
  CD: {
    label: 'CD',
    iconPath: 'M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0z M13.5 12a1.5 1.5 0 1 1-3 0 1.5 1.5 0 0 1 3 0z',
  },
  DVD: {
    label: 'DVD',
    iconPath:
      'M5 4h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z ' +
      'M7 4v16M17 4v16M3 8h4M3 12h4M3 16h4M17 8h4M17 12h4M17 16h4',
  },
};

/** An unknown type is shown with its own code and the book icon. */
export function productTypeInfo(type: string): ProductTypeInfo {
  return PRODUCT_TYPES[type] ?? { label: type, iconPath: PRODUCT_TYPES['BOOK'].iconPath };
}

/** Text of the type badge: Book | Newspaper | CD | DVD. */
export function typeLabel(type: string): string {
  return productTypeInfo(type).label;
}
