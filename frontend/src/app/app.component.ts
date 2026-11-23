import { AsyncPipe } from '@angular/common';
import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Header } from './boundaries/shared/header';
import { NotificationService } from './services/notification.service';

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
