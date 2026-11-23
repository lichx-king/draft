import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export interface Banner {
  kind: 'success' | 'error';
  text: string;
}

/**
 * Message banners of the Screen Standardization (green success, red error); the app shell shows them.
 * Simple version so the product screens can run; Lê Quý Thành owns this class.
 */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  readonly message$ = new BehaviorSubject<Banner | null>(null);
  private timer: ReturnType<typeof setTimeout> | undefined;

  showSuccess(message: string): void {
    this.show({ kind: 'success', text: message });
  }

  showError(message: string): void {
    this.show({ kind: 'error', text: message });
  }

  clear(): void {
    clearTimeout(this.timer);
    this.message$.next(null);
  }

  private show(banner: Banner): void {
    clearTimeout(this.timer);
    this.message$.next(banner);
    this.timer = setTimeout(() => this.message$.next(null), 4000);
  }
}
