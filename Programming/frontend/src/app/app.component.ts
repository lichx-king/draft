import { AsyncPipe } from '@angular/common';
import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Header } from './boundaries/shared/header';
import { NotificationService } from './services/notification.service';

/*
 * Design Pattern (Observer - GoF Behavioral):
 *   - Role: ConcreteObserver subscribing to NotificationService.message$ via Angular's AsyncPipe.
 *   - Purpose: Reactively renders and dismisses banner updates without polling or mutating the subject.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - ISP: Conforms (fixed). Consumes the segregated read-only Observable<Banner | null> stream.
 */
/*
 * Coupling:
 *   - Header: Data coupling. Placed in the template without inputs.
 *   - NotificationService: Data coupling. Subscribes to read-only message$ and calls clear().
 * Cohesion: Functional. The page shell: header, notification banner and routed screen.
 */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, Header, AsyncPipe],
  template: `
    <app-header />
    <main class="content">
      @if (notification.message$ | async; as banner) {
        <div class="banner" [class.error]="banner.kind === 'error'" role="status">
          <span>{{ banner.text }}</span>
          <button type="button" (click)="notification.clear()" aria-label="Close">×</button>
        </div>
      }
      <router-outlet />
    </main>
  `,
  styles: `
    .banner { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; padding: 10px 16px;
      border-radius: 4px; color: var(--success); background: var(--success-subtle); font-weight: 500; }
    .banner.error { color: var(--danger); background: var(--danger-subtle); }
    .banner button { border: 0; background: none; color: inherit; font-size: 18px; cursor: pointer; }
  `,
})
export class AppComponent {
  constructor(protected notification: NotificationService) {}
}
