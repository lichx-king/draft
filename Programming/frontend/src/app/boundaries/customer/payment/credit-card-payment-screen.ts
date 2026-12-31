import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { errorMessage } from '../../../models/api-error';
import { Invoice } from '../../../models/cart-order';
import { CartService } from '../../../services/cart.service';
import { CreditCardPaymentService } from '../../../services/credit-card-payment.service';
import { OrderService } from '../../../services/order.service';
import { PaymentResultView } from '../../../services/vietqr-payment.service';
import { CardValidator } from '../../../utils/card-validator';
import { MoneyFormatter } from '../../../utils/money-formatter';
import { PaymentFailureDialog } from './payment-failure-dialog';

/*
 * SOLID (Lab 12):
 *   - SRP: Issue. It shows the form and handles the return from PayPal; a change to one requires
 *     retesting both.
 *     Improvement: Move the PayPal return to its own component.
 *   - OCP: Issue. It branches on demo and approvalUrl; a gateway with another flow requires editing
 *     it.
 *     Improvement: Put each payment flow in its own component.
 */
/*
 * Coupling:
 *   - CreditCardPaymentService: Control coupling. The demo flag from isDemo() decides which form
 *     the template shows, whether pay() validates the card and the label of the button; whether
 *     approvalUrl is null decides between leaving for PayPal and capturing at once. The other
 *     calls pass only the order code and the payment id (data coupling).
 *   - OrderService: Data coupling. getInvoice() takes only the order code.
 *   - CartService: Data coupling. refreshCount() takes no argument.
 *   - CardValidator: Data coupling. validate() takes the four card fields and uses all of them.
 *   - PaymentFailureDialog: Data coupling. Passes a message and receives two events.
 *   - PaymentResultView (vietqr-payment.service): Stamp coupling. Only order.orderCode is read, and
 *     the type is imported from the UC09 service.
 *   - Invoice: Stamp coupling. The whole invoice is kept; the template shows four of its fields.
 *   - MoneyFormatter: Data coupling. formatVnd() takes one number.
 * Cohesion: Communicational. The methods share the state of the screen (orderCode, invoice, demo,
 *   card, busy, failure); ngOnInit() also chooses between three entries (back from PayPal,
 *   cancelled, first visit). vnd() is a formatting helper that uses none of this state.
 */
/** UI-03f Pay by Credit Card (UC10). The card is checked here and never sent to AIMS. */
@Component({
  selector: 'app-credit-card-payment-screen',
  standalone: true,
  imports: [FormsModule, RouterLink, PaymentFailureDialog],
  template: `
    <div class="title-row">
      <a class="back" [routerLink]="['/payment', orderCode]">← Back to payment</a>
      <h1 class="screen-title">Pay by Credit Card</h1>
    </div>
    @if (invoice) {
      <div class="layout">
        <form class="panel" (ngSubmit)="pay()" novalidate>
          <h2>Pay by credit card</h2>
          <p class="muted">Card payment is processed through PayPal. AIMS does not store your card details.</p>
          @if (demo === false) {
            <p>You will enter your card on PayPal's secure page, then come back here.</p>
          } @else {
            <label>Cardholder name <span class="req">*</span>
              <input id="holder" name="holder" autocomplete="cc-name" [(ngModel)]="card.holder" />
              @if (errors['holder']) { <small>{{ errors['holder'] }}</small> }
            </label>
            <label>Card number <span class="req">*</span>
              <input id="number" name="number" inputmode="numeric" autocomplete="cc-number" [(ngModel)]="card.number"
                placeholder="4111 1111 1111 1111" />
              @if (errors['number']) { <small>{{ errors['number'] }}</small> }
            </label>
            <div class="pair">
              <label>Expiration date <span class="req">*</span>
                <input id="expiry" name="expiry" placeholder="MM/YY" autocomplete="cc-exp" [(ngModel)]="card.expiry" />
                @if (errors['expiry']) { <small>{{ errors['expiry'] }}</small> }
              </label>
              <label>Security code (CVV) <span class="req">*</span>
                <input id="cvv" name="cvv" type="password" inputmode="numeric" autocomplete="cc-csc" [(ngModel)]="card.cvv" />
                @if (errors['cvv']) { <small>{{ errors['cvv'] }}</small> }
              </label>
            </div>
            <p class="muted">Demo gateway: no money is taken. Test card 4111 1111 1111 1111, any future date, any CVV.</p>
          }
        </form>

        <aside class="panel">
          <h2>Order summary</h2>
          <dl>
            <dt>Order code</dt><dd>{{ invoice.orderCode }}</dd>
            <dt>Total product price (incl. 10% VAT)</dt><dd>{{ vnd(invoice.totalIncludingVat) }}</dd>
            <dt>Delivery fee (no VAT)</dt><dd>{{ vnd(invoice.shippingFee) }}</dd>
            <dt class="total">Total amount to pay</dt><dd class="total">{{ vnd(invoice.totalAmount) }}</dd>
          </dl>
          <button type="button" (click)="pay()" [disabled]="busy || demo === null">
            {{ busy ? 'Processing...' : demo === false ? 'Continue to PayPal' : 'Pay ' + vnd(invoice.totalAmount) }}
          </button>
          <a class="button secondary" [routerLink]="['/payment', orderCode]">Cancel</a>
        </aside>
      </div>
    } @else if (busy) {
      <p class="placeholder">Completing your payment...</p>
    }
    @if (failure) {
      <app-payment-failure-dialog [message]="failure" (retry)="failure = ''" (back)="router.navigate(['/checkout/delivery'])" />
    }
  `,
  styles: `
    .title-row { display: grid; grid-template-columns: 1fr auto 1fr; align-items: center; gap: 12px; }
    .back { justify-self: start; padding: 8px 14px; border: 1px solid var(--primary); border-radius: 6px; color: var(--primary); }
    .layout { display: grid; grid-template-columns: minmax(0, 3fr) minmax(0, 2fr); gap: 24px; margin-top: 24px; }
    @media (max-width: 760px) { .layout { grid-template-columns: 1fr; } .title-row { grid-template-columns: 1fr; } }
    .panel { display: flex; flex-direction: column; gap: 14px; padding: 20px; border: 1px solid var(--border-default);
      border-radius: 8px; background: var(--bg-surface); align-self: start; }
    h2 { margin: 0; font-size: 17px; font-weight: 500; }
    .muted { margin: 0; color: var(--text-secondary); font-size: 13px; }
    label { display: flex; flex-direction: column; gap: 6px; font-weight: 500; }
    .req, small { color: var(--danger); }
    input { padding: 10px 12px; border: 1px solid var(--border-strong); border-radius: 4px; font: inherit; }
    .pair { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
    dl { display: grid; grid-template-columns: 1fr auto; gap: 12px; margin: 0; }
    dt { color: var(--text-secondary); }
    dd { margin: 0; text-align: right; font-weight: 500; font-variant-numeric: tabular-nums; }
    .total { padding-top: 12px; border-top: 1px solid var(--border-default); color: var(--text-primary); font-weight: 700; }
    dd.total { color: var(--accent); }
    button, .button { padding: 10px 16px; border: 1px solid var(--primary); border-radius: 4px; font: inherit; font-weight: 500;
      text-align: center; cursor: pointer; color: var(--text-on-primary); background: var(--primary); }
    button:disabled { background: var(--text-disabled); border-color: var(--text-disabled); cursor: not-allowed; }
    .button.secondary { color: var(--primary); background: var(--bg-surface); }
  `,
})
export class CreditCardPaymentScreen implements OnInit {
  orderCode = '';
  invoice: Invoice | null = null;
  demo: boolean | null = null;
  card = { holder: '', number: '', expiry: '', cvv: '' };
  errors: Record<string, string> = {};
  busy = false;
  failure = '';

  constructor(
    private route: ActivatedRoute,
    protected router: Router,
    private orderService: OrderService,
    private payment: CreditCardPaymentService,
    private cartService: CartService,
  ) {}

  ngOnInit(): void {
    this.orderCode = this.route.snapshot.paramMap.get('orderCode') ?? '';
    const query = this.route.snapshot.queryParamMap;
    if (query.get('paypal') === 'return' && query.get('token')) {
      // Back from PayPal's approval page: take the money now.
      this.capture(query.get('token')!);
      return;
    }
    if (query.get('paypal') === 'cancel') {
      this.failure = 'The payment was cancelled on PayPal.';
    }
    this.payment.isDemo().subscribe({ next: (config) => (this.demo = config.demo), error: () => (this.demo = true) });
    this.orderService.getInvoice(this.orderCode).subscribe({
      next: (invoice) => (this.invoice = invoice),
      error: (response: HttpErrorResponse) => (this.failure = errorMessage(response, 'Cannot load the invoice.')),
    });
  }

  vnd(amount: number): string {
    return MoneyFormatter.formatVnd(amount);
  }

  pay(): void {
    if (this.demo) {
      this.errors = CardValidator.validate(this.card);
      if (Object.keys(this.errors).length) return;
    }
    this.busy = true;
    this.payment.createPayment(this.orderCode).subscribe({
      next: (approval) => {
        if (approval.approvalUrl) {
          window.location.href = approval.approvalUrl;
        } else {
          this.capture(approval.paymentId);
        }
      },
      error: (response: HttpErrorResponse) => this.fail(response, 'Cannot start the card payment.'),
    });
  }

  private capture(paymentId: string): void {
    this.busy = true;
    this.payment.capturePayment(this.orderCode, paymentId).subscribe({
      next: (result: PaymentResultView) => {
        this.cartService.refreshCount();
        this.router.navigate(['/order-success', result.order?.orderCode ?? this.orderCode]);
      },
      error: (response: HttpErrorResponse) => this.fail(response, 'The card payment failed.'),
    });
  }

  private fail(response: HttpErrorResponse, fallback: string): void {
    this.busy = false;
    this.failure = errorMessage(response, fallback);
  }
}
