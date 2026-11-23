import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Subscription, interval, switchMap } from 'rxjs';
import { errorMessage } from '../../../models/api-error';
import { Invoice } from '../../../models/cart-order';
import { CartService } from '../../../services/cart.service';
import { OrderService } from '../../../services/order.service';
import { QRCodeView, VietQRPaymentService } from '../../../services/vietqr-payment.service';
import { MoneyFormatter } from '../../../utils/money-formatter';
import { PaymentFailureDialog } from './payment-failure-dialog';

/** UI-03d Pay by VietQR (UC09): shows the invoice and the QR code, then waits for the transfer. */
@Component({
  selector: 'app-payment-screen',
  standalone: true,
  imports: [RouterLink, PaymentFailureDialog],
  template: `
    <h1 class="screen-title">Payment</h1>
    @if (invoice) {
      <div class="layout">
        <section class="panel">
          <h2>Invoice {{ invoice.orderCode }}</h2>
          <table>
            @for (line of invoice.items; track line.productId) {
              <tr><td>{{ line.title }} × {{ line.quantity }}</td><td class="num">{{ vnd(line.lineTotal) }}</td></tr>
            }
            <tr class="sum"><td>Total excl. VAT</td><td class="num">{{ vnd(invoice.totalExcludingVat) }}</td></tr>
            <tr><td>VAT (10%)</td><td class="num">{{ vnd(invoice.vatAmount) }}</td></tr>
            <tr><td>Total incl. VAT</td><td class="num">{{ vnd(invoice.totalIncludingVat) }}</td></tr>
            <tr><td>Shipping fee</td><td class="num">{{ vnd(invoice.shippingFee) }}</td></tr>
            <tr class="total"><td>Total to pay</td><td class="num">{{ vnd(invoice.totalAmount) }}</td></tr>
          </table>
          <p class="muted">Deliver to {{ invoice.delivery.customerName }}, {{ invoice.delivery.phone }},
            {{ invoice.delivery.address }}, {{ invoice.delivery.province }}</p>
        </section>

        <section class="panel qr-panel">
          <h2>Scan to pay with VietQR</h2>
          @if (qr) {
            @if (qr.qrLink) {
              <img class="qr" [src]="qr.qrLink" alt="VietQR code for order {{ qr.orderCode }}" />
            } @else {
              <div class="qr demo" aria-label="Demo QR code">
                <strong>DEMO QR</strong>
                <code>{{ qr.qrData }}</code>
              </div>
            }
            <dl>
              <dt>Amount</dt><dd>{{ vnd(qr.amount) }}</dd>
              <dt>Transfer content</dt><dd><code>{{ qr.content }}</code></dd>
              <dt>Valid until</dt><dd>{{ qr.expiresAt.slice(11, 16) }}</dd>
            </dl>
            <p class="waiting" role="status">Waiting for your payment...</p>
            @if (qr.demo) {
              <button type="button" (click)="simulatePayment()" [disabled]="simulating">Simulate payment (demo)</button>
            }
          } @else {
            <p class="muted">Creating the QR code...</p>
          }
          <a class="alt" [routerLink]="['/payment', invoice.orderCode, 'credit-card']">Pay by credit card (PayPal) instead</a>
        </section>
      </div>
    }
    @if (failure) {
      <app-payment-failure-dialog [message]="failure" (retry)="retry()" (back)="backToDelivery()" />
    }
  `,
  styles: `
    .layout { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 24px; margin-top: 16px; }
    .panel { min-width: 0; padding: 20px; border: 1px solid var(--border-default); border-radius: 8px; background: var(--bg-surface); }
    h2 { margin: 0 0 12px; font-size: 18px; }
    table { width: 100%; border-collapse: collapse; }
    td { padding: 6px 0; border-bottom: 1px solid var(--border-default); }
    .num { text-align: right; font-variant-numeric: tabular-nums; white-space: nowrap; }
    .sum td { padding-top: 12px; }
    .total td { font-weight: 700; color: var(--accent); border-bottom: 0; }
    .muted { color: var(--text-secondary); }
    .qr-panel { display: flex; flex-direction: column; align-items: center; gap: 12px; text-align: center; }
    .qr { width: 240px; max-width: 100%; aspect-ratio: 1; }
    .qr.demo { display: flex; flex-direction: column; justify-content: center; gap: 8px; padding: 16px;
      border: 2px dashed var(--border-strong); border-radius: 8px; background: var(--bg-muted); overflow-wrap: anywhere; }
    dl { display: grid; grid-template-columns: auto 1fr; gap: 4px 12px; margin: 0; text-align: left; }
    dt { color: var(--text-secondary); }
    dd { margin: 0; font-weight: 500; }
    .waiting { margin: 0; color: var(--primary); }
    button { padding: 8px 16px; border: 0; border-radius: 4px; font: inherit; font-weight: 500; cursor: pointer;
      color: var(--text-on-primary); background: var(--primary); }
    button:disabled { background: var(--text-disabled); }
    .alt { color: var(--primary); text-decoration: underline; }
  `,
})
export class PaymentScreen implements OnInit, OnDestroy {
  orderCode = '';
  invoice: Invoice | null = null;
  qr: QRCodeView | null = null;
  failure = '';
  simulating = false;
  private polling?: Subscription;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private orderService: OrderService,
    private payment: VietQRPaymentService,
    private cartService: CartService,
  ) {}

  ngOnInit(): void {
    this.orderCode = this.route.snapshot.paramMap.get('orderCode') ?? '';
    this.orderService.getInvoice(this.orderCode).subscribe({
      next: (invoice) => {
        this.invoice = invoice;
        this.createQRCode();
      },
      error: (response: HttpErrorResponse) => (this.failure = errorMessage(response, 'Cannot load the invoice.')),
    });
  }

  ngOnDestroy(): void {
    this.polling?.unsubscribe();
  }

  vnd(amount: number): string {
    return MoneyFormatter.formatVnd(amount);
  }

  simulatePayment(): void {
    this.simulating = true;
    this.payment.simulatePayment(this.orderCode).subscribe({
      error: (response: HttpErrorResponse) => {
        this.simulating = false;
        this.failure = errorMessage(response, 'The payment failed.');
      },
    });
  }

  retry(): void {
    this.failure = '';
    if (this.invoice) {
      this.createQRCode();
    } else {
      this.ngOnInit();
    }
  }

  backToDelivery(): void {
    this.router.navigate(['/checkout/delivery']);
  }

  private createQRCode(): void {
    this.qr = null;
    this.simulating = false;
    this.polling?.unsubscribe();
    this.payment.generateQRCode(this.orderCode).subscribe({
      next: (qr) => {
        this.qr = qr;
        this.polling = interval(3000)
          .pipe(switchMap(() => this.payment.checkPaymentStatus(this.orderCode)))
          .subscribe({
            next: (result) => {
              if (result.state === 'PAID') {
                this.polling?.unsubscribe();
                this.cartService.refreshCount();
                this.router.navigate(['/order-success', this.orderCode]);
              } else if (result.state === 'EXPIRED') {
                this.polling?.unsubscribe();
                this.failure = 'The QR code has expired. Create a new one to pay.';
              }
            },
            error: (response: HttpErrorResponse) => {
              this.polling?.unsubscribe();
              this.failure = errorMessage(response, 'Cannot check the payment status.');
            },
          });
      },
      error: (response: HttpErrorResponse) => (this.failure = errorMessage(response, 'Cannot create the QR code.')),
    });
  }
}
