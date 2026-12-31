import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

/*
 * Design Pattern (Observer - GoF Behavioral, RxJS Subject/Observable):
 *   - Role: Subject managing the active notification banner state and auto-dismiss timer while exposing
 *     only a read-only Observable stream (message$) to observers such as AppComponent.
 *   - Purpose: Encapsulates state mutation inside showSuccess(), showError() and clear() so observers
 *     cannot call next() directly and bypass the 4-second dismissal invariant.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Manages banner state transitions and dismissal timing.
 *   - ISP: Conforms (fixed). Exposes a read-only Observable<Banner | null> instead of a mutable
 *     BehaviorSubject, segregating reader capabilities from publisher operations.
 */
/*
 * Coupling:
 *   - AppComponent (Observer): Data coupling. Subscribes to read-only message$ and calls clear().
 *   - Product and manager screens: Data coupling. Call showSuccess() and showError() with a message string.
 * Cohesion: Functional. Shows one banner at a time and hides it after four seconds.
 */
export interface Banner {
  kind: 'success' | 'error';
  text: string;
}

/**
 * Message banners of the Screen Standardization (green success, red error); the app shell observes them.
 */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly messageSubject = new BehaviorSubject<Banner | null>(null);
  /** Observer Pattern: read-only stream preventing external subscribers from mutating subject state. */
  readonly message$: Observable<Banner | null> = this.messageSubject.asObservable();
  private timer: ReturnType<typeof setTimeout> | undefined;

  showSuccess(message: string): void {
    this.show({ kind: 'success', text: message });
  }

  showError(message: string): void {
    this.show({ kind: 'error', text: message });
  }

  clear(): void {
    clearTimeout(this.timer);
    this.messageSubject.next(null);
  }

  private show(banner: Banner): void {
    clearTimeout(this.timer);
    this.messageSubject.next(banner);
    this.timer = setTimeout(() => this.messageSubject.next(null), 4000);
  }
}
