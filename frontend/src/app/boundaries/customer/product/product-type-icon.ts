import { Component, Input } from '@angular/core';

/** Media placeholder icon by product type (the requirements include no product image). */
@Component({
  selector: 'app-product-type-icon',
  standalone: true,
  template: `
    <svg [attr.width]="size" [attr.height]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor"
         stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      @switch (type) {
        @case ('CD') {
          <circle cx="12" cy="12" r="9" /><circle cx="12" cy="12" r="1.5" />
        }
        @case ('DVD') {
          <rect x="3" y="4" width="18" height="16" rx="2" />
          <path d="M7 4v16M17 4v16M3 8h4M3 12h4M3 16h4M17 8h4M17 12h4M17 16h4" />
        }
        @case ('NEWSPAPER') {
          <path d="M6 4h14v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V8h2" />
          <path d="M6 4v14M9 8h8M9 12h8M9 16h5" />
        }
        @default {
          <path d="M5 4h12a2 2 0 0 1 2 2v14H7a2 2 0 0 1-2-2V4z" /><path d="M5 18a2 2 0 0 1 2-2h12" />
        }
      }
    </svg>
  `,
})
export class ProductTypeIcon {
  @Input() type = 'BOOK';
  @Input() size = 40;
}

/** Text of the type badge: Book | Newspaper | CD | DVD. */
export function typeLabel(type: string): string {
  return ({ BOOK: 'Book', NEWSPAPER: 'Newspaper', CD: 'CD', DVD: 'DVD' } as Record<string, string>)[type] ?? type;
}
