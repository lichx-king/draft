import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';
import { errorMessage } from '../../../models/api-error';
import { Invoice } from '../../../models/cart-order';
import { CartService } from '../../../services/cart.service';
import { OrderService } from '../../../services/order.service';
import { PaymentResultView, QRCodeView, VietQRPaymentService } from '../../../services/vietqr-payment.service';
import { MoneyFormatter } from '../../../utils/money-formatter';
import { ParsedVietQR, parseVietQR } from '../../../utils/vietqr-emv-parser';
import { MockBankingDialog } from './mock-banking-dialog';
import { PaymentFailureDialog } from './payment-failure-dialog';

/*
 * Design Pattern (Observer - GoF Behavioral):
 *   - Role: ConcreteObserver subscribing to VietQRPaymentService.watchPaymentStatus().
 *   - Purpose: Reacts to PAID/EXPIRED emissions with UI navigation or error display while delegating
 *     timer scheduling and stream termination to VietQRPaymentService.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms (fixed). Renders the payment view and handles user interactions; polling mechanics
 *     and stream completion now live in VietQRPaymentService, and EMVCo decoding lives in MockBankingDialog.
 */
/*
 * Coupling:
 *   - VietQRPaymentService: Data coupling. Passes only the order code and subscribes to status updates.
 *   - OrderService: Data coupling. getInvoice() takes only the order code.
 *   - CartService: Data coupling. refreshCount() takes no argument.
 *   - PaymentFailureDialog, MockBankingDialog: Data coupling. Passes primitives and receives events.
 *   - QRCodeView, Invoice: Stamp coupling. Whole objects are kept; the template shows part of them.
 *   - MoneyFormatter, parseVietQR: Data coupling. Pure formatting/parsing helpers.
 * Cohesion: Communicational. The methods coordinate the view state of the VietQR payment screen.
 */
/** UI-03d Pay by VietQR (UC09): shows the invoice and the QR code, then observes payment completion. */
@Component({
  selector: 'app-payment-screen',
  standalone: true,
  imports: [RouterLink, PaymentFailureDialog, MockBankingDialog],
  template: `
    <h1 class="screen-title">Payment</h1>
    @if (invoice) {
      <div class="layout">
        <section class="panel">
          <h2>Invoice {{ invoice.orderCode }}</h2>
          <table>
            @for (line of invoice.items; track line.productId) {
              <tr><td>{{ line.title }} &times; {{ line.quantity }}</td><td class="num">{{ vnd(line.lineTotal) }}</td></tr>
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
          <div class="qr-header">
            <h2>Scan to pay with VietQR</h2>
            @if (qr) {
              <span class="countdown" [class.urgent]="remainingSeconds <= 120" aria-live="polite">
                Expires in {{ countdownText }}
              </span>
            }
          </div>

          @if (qr) {
            <div class="vietqr-frame">
              <div class="vietqr-brand">
                <span class="vietqr-logo">VietQR</span>
                <span class="napas-tag">NAPAS 247 &middot; EMVCo</span>
              </div>
              @if (qr.qrLink) {
                <img class="qr" [src]="qr.qrLink" alt="VietQR code for order {{ qr.orderCode }}" />
              } @else {
                <div class="qr demo" aria-label="Demo QR code">
                  <strong>DEMO QR</strong>
                  <code>{{ qr.qrData }}</code>
                </div>
              }
              @if (qr.demo) {
                <p class="demo-note">
                  Demo VietQR account &mdash; safe to scan with a real banking app to verify format;
                  use <strong>Open Mock Banking</strong> below to complete without real money.
                </p>
              }
            </div>

            <dl class="transfer-info">
              @if (parsedQr?.bankBin) {
                <dt>Bank</dt>
                <dd>{{ parsedQr!.bankName }} <span class="muted">({{ parsedQr!.bankBin }})</span></dd>
              }
              @if (parsedQr?.accountNumber) {
                <dt>Account</dt>
                <dd class="copy-row">
                  <code>{{ parsedQr!.accountNumber }}</code>
                  <button type="button" class="copy-btn" (click)="copyValue('account', parsedQr!.accountNumber)">
                    {{ copiedField === 'account' ? 'Copied' : 'Copy' }}
                  </button>
                </dd>
              }
              <dt>Amount</dt>
              <dd class="copy-row">
                <strong>{{ vnd(qr.amount) }}</strong>
                <button type="button" class="copy-btn" (click)="copyValue('amount', '' + qr.amount)">
                  {{ copiedField === 'amount' ? 'Copied' : 'Copy' }}
                </button>
              </dd>
              <dt>Transfer content</dt>
              <dd class="copy-row">
                <code>{{ qr.content }}</code>
                <button type="button" class="copy-btn" (click)="copyValue('content', qr.content)">
                  {{ copiedField === 'content' ? 'Copied' : 'Copy' }}
                </button>
              </dd>
              <dt>Valid until</dt>
              <dd>{{ qr.expiresAt.slice(11, 16) }}</dd>
            </dl>

            <div class="status-row" role="status">
              <span class="waiting-dot"></span>
              <span class="waiting">Waiting for your payment...</span>
            </div>

            <div class="qr-actions">
              <button type="button" class="secondary" (click)="checkStatusNow()" [disabled]="checkingStatus">
                {{ checkingStatus ? 'Checking...' : 'Check status now' }}
              </button>
              @if (qr.demo) {
                <button type="button" (click)="openMockBanking()">Open Mock Banking</button>
              }
            </div>
          } @else {
            <p class="muted">Creating the QR code...</p>
          }

          <a class="alt" [routerLink]="['/payment', invoice.orderCode, 'credit-card']">Pay by credit card (PayPal) instead</a>
        </section>
      </div>
    }

    @if (mockBankOpen && qr) {
      <app-mock-banking-dialog
        [qrData]="qr.qrData"
        [submitting]="simulating"
        [submitted]="simulatedPaid"
        (confirm)="confirmSimulatedTransfer()"
        (close)="closeMockBanking()" />
    }

    @if (failure) {
      <app-payment-failure-dialog [message]="failure" (retry)="retry()" (back)="backToDelivery()" />
    }
  `,
  styles: `
    .layout { display: grid; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); gap: 24px; margin-top: 16px; }
    .panel { min-width: 0; padding: 20px; border: 1px solid var(--border-default); border-radius: 8px; background: var(--bg-surface); }
    h2 { margin: 0 0 12px; font-size: 18px; }
    table { width: 100%; border-collapse: collapse; }
    td { padding: 6px 0; border-bottom: 1px solid var(--border-default); }
    .num { text-align: right; font-variant-numeric: tabular-nums; white-space: nowrap; }
    .sum td { padding-top: 12px; }
    .total td { font-weight: 700; color: var(--accent); border-bottom: 0; }
    .muted { color: var(--text-secondary); }
    .qr-panel { display: flex; flex-direction: column; align-items: center; gap: 14px; text-align: center; }
    .qr-header { width: 100%; display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 8px; }
    .qr-header h2 { margin: 0; }
    .countdown { padding: 3px 10px; border-radius: 999px; font-size: 12px; font-weight: 600; font-variant-numeric: tabular-nums;
      background: var(--primary-subtle); color: var(--primary); }
    .countdown.urgent { background: var(--danger-subtle); color: var(--danger); }
    .vietqr-frame { width: 100%; max-width: 300px; padding: 14px; border: 1px solid var(--border-default);
      border-radius: 12px; background: var(--bg-page); display: flex; flex-direction: column; align-items: center; gap: 10px; }
    .vietqr-brand { width: 100%; display: flex; justify-content: space-between; align-items: center; }
    .vietqr-logo { font-weight: 800; font-size: 15px; color: var(--primary); letter-spacing: 0.02em; }
    .napas-tag { font-size: 11px; font-weight: 600; color: var(--text-secondary); }
    .qr { width: 224px; max-width: 100%; aspect-ratio: 1; display: block; border-radius: 8px; background: #ffffff;
      border: 1px solid var(--border-default); }
    .qr.demo { display: flex; flex-direction: column; justify-content: center; gap: 8px; padding: 16px;
      border: 2px dashed var(--border-strong); background: var(--bg-muted); overflow-wrap: anywhere; }
    .demo-note { margin: 0; font-size: 12px; line-height: 17px; color: var(--text-secondary); }
    .transfer-info { width: 100%; max-width: 380px; display: grid; grid-template-columns: auto 1fr; gap: 6px 14px;
      margin: 0; text-align: left; align-items: center; }
    .transfer-info dt { color: var(--text-secondary); }
    .transfer-info dd { margin: 0; font-weight: 500; overflow-wrap: anywhere; }
    .copy-row { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
    .copy-btn { padding: 2px 8px; border: 1px solid var(--border-strong); border-radius: 4px; background: var(--bg-surface);
      color: var(--primary); font-size: 12px; font-weight: 500; cursor: pointer; flex: 0 0 auto; }
    .copy-btn:hover { background: var(--primary-subtle); }
    .status-row { display: flex; align-items: center; gap: 8px; }
    .waiting-dot { width: 8px; height: 8px; border-radius: 50%; background: var(--primary);
      animation: waiting-pulse 1.4s ease-in-out infinite; }
    @keyframes waiting-pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.3; } }
    .waiting { margin: 0; color: var(--primary); font-weight: 500; }
    .qr-actions { display: flex; flex-wrap: wrap; justify-content: center; gap: 10px; }
    .qr-actions button { padding: 9px 16px; border: 0; border-radius: 6px; font: inherit; font-weight: 600; cursor: pointer;
      color: var(--text-on-primary); background: var(--primary); }
    .qr-actions button:hover:not(:disabled) { background: var(--primary-hover); }
    .qr-actions button.secondary { color: var(--text-primary); background: var(--bg-muted); }
    .qr-actions button.secondary:hover:not(:disabled) { background: var(--border-default); }
    .qr-actions button:disabled { opacity: 0.6; cursor: not-allowed; }
    .alt { color: var(--primary); text-decoration: underline; }
  `,
})
export class PaymentScreen implements OnInit, OnDestroy {
  orderCode = '';
  invoice: Invoice | null = null;
  qr: QRCodeView | null = null;
  parsedQr: ParsedVietQR | null = null;
  failure = '';
  mockBankOpen = false;
  simulating = false;
  simulatedPaid = false;
  checkingStatus = false;
  remainingSeconds = 0;
  copiedField = '';
  private polling?: Subscription;
  private countdownTimer?: ReturnType<typeof setInterval>;
  private copyTimer?: ReturnType<typeof setTimeout>;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private orderService: OrderService,
    private payment: VietQRPaymentService,
    private cartService: CartService,
  ) {}

  get countdownText(): string {
    const mins = Math.floor(this.remainingSeconds / 60);
    const secs = this.remainingSeconds % 60;
    return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
  }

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
    this.clearTimers();
  }

  vnd(amount: number): string {
    return MoneyFormatter.formatVnd(amount);
  }

  openMockBanking(): void {
    if (!this.qr) {
      return;
    }
    this.mockBankOpen = true;
  }

  closeMockBanking(): void {
    if (!this.simulating) {
      this.mockBankOpen = false;
    }
  }

  confirmSimulatedTransfer(): void {
    this.simulating = true;
    this.payment.simulatePayment(this.orderCode).subscribe({
      next: () => {
        this.simulating = false;
        this.simulatedPaid = true;
      },
      error: (response: HttpErrorResponse) => {
        this.simulating = false;
        this.mockBankOpen = false;
        this.failure = errorMessage(response, 'The payment failed.');
      },
    });
  }

  checkStatusNow(): void {
    if (this.checkingStatus) {
      return;
    }
    this.checkingStatus = true;
    this.payment.checkPaymentStatus(this.orderCode).subscribe({
      next: (result) => {
        this.checkingStatus = false;
        this.handleStatusResult(result);
      },
      error: (response: HttpErrorResponse) => {
        this.checkingStatus = false;
        this.failure = errorMessage(response, 'Cannot check the payment status.');
      },
    });
  }

  copyValue(field: string, value: string): void {
    if (typeof navigator !== 'undefined' && navigator.clipboard) {
      navigator.clipboard.writeText(value).catch(() => {});
    }
    this.copiedField = field;
    if (this.copyTimer) {
      clearTimeout(this.copyTimer);
    }
    this.copyTimer = setTimeout(() => {
      this.copiedField = '';
    }, 1500);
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
    this.parsedQr = null;
    this.mockBankOpen = false;
    this.simulating = false;
    this.simulatedPaid = false;
    this.polling?.unsubscribe();
    this.clearCountdown();

    this.payment.generateQRCode(this.orderCode).subscribe({
      next: (qr) => {
        this.qr = qr;
        this.parsedQr = parseVietQR(qr.qrData);
        this.startCountdown(qr.expiresAt);
        // Observer Pattern: subscribes to VietQRPaymentService's self-completing status stream.
        this.polling = this.payment.watchPaymentStatus(this.orderCode).subscribe({
          next: (result) => this.handleStatusResult(result),
          error: (response: HttpErrorResponse) => {
            this.mockBankOpen = false;
            this.failure = errorMessage(response, 'Cannot check the payment status.');
          },
        });
      },
      error: (response: HttpErrorResponse) => (this.failure = errorMessage(response, 'Cannot create the QR code.')),
    });
  }

  private handleStatusResult(result: PaymentResultView): void {
    if (result.state === 'PAID') {
      this.mockBankOpen = false;
      this.polling?.unsubscribe();
      this.clearCountdown();
      this.cartService.refreshCount();
      this.router.navigate(['/order-success', this.orderCode]);
    } else if (result.state === 'EXPIRED') {
      this.mockBankOpen = false;
      this.polling?.unsubscribe();
      this.clearCountdown();
      this.failure = 'The QR code has expired. Create a new one to pay.';
    }
  }

  private startCountdown(expiresAtIso: string): void {
    this.clearCountdown();
    const targetMs = new Date(expiresAtIso).getTime();
    const update = () => {
      const diff = Math.max(0, Math.floor((targetMs - Date.now()) / 1000));
      this.remainingSeconds = Number.isFinite(diff) ? diff : 0;
      if (this.remainingSeconds === 0) {
        this.clearCountdown();
      }
    };
    update();
    this.countdownTimer = setInterval(update, 1000);
  }

  private clearCountdown(): void {
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer);
      this.countdownTimer = undefined;
    }
  }

  private clearTimers(): void {
    this.clearCountdown();
    if (this.copyTimer) {
      clearTimeout(this.copyTimer);
      this.copyTimer = undefined;
    }
  }
}
