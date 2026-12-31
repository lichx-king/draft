import { Component, EventEmitter, Input, Output } from '@angular/core';

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only shows a message and emits the user's choice.
 *   - ISP: Conforms. Both payment screens use all its inputs and events.
 */
/*
 * Coupling:
 *   - PaymentScreen, CreditCardPaymentScreen: Data coupling. Receives a message and emits
 *     two events without data.
 * Cohesion: Functional. Shows one failure and two choices: retry or go back.
 */
/** UI-03e: the QR code expired or the payment failed; the customer retries or changes the order. */
@Component({
  selector: 'app-payment-failure-dialog',
  standalone: true,
  template: `
    <div class="backdrop">
      <div class="dialog" role="alertdialog" aria-labelledby="payment-failed-title">
        <h2 id="payment-failed-title">Payment not completed</h2>
        <p>{{ message }}</p>
        <div class="actions">
          <button type="button" class="secondary" (click)="back.emit()">Back to delivery information</button>
          <button type="button" (click)="retry.emit()">Try again</button>
        </div>
      </div>
    </div>
  `,
  styles: `
    .backdrop { position: fixed; inset: 0; display: grid; place-items: center; padding: 16px; background: rgb(0 0 0 / 40%); }
    .dialog { width: 100%; max-width: 440px; padding: 24px; border-radius: 8px; background: var(--bg-surface); }
    h2 { margin: 0 0 8px; color: var(--danger); font-size: 20px; }
    .actions { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 12px; margin-top: 20px; }
    button { padding: 8px 16px; border: 0; border-radius: 4px; font: inherit; font-weight: 500; cursor: pointer;
      color: var(--text-on-primary); background: var(--primary); }
    button.secondary { color: var(--text-primary); background: var(--bg-muted); }
  `,
})
export class PaymentFailureDialog {
  @Input() message = '';
  @Output() retry = new EventEmitter<void>();
  @Output() back = new EventEmitter<void>();
}
