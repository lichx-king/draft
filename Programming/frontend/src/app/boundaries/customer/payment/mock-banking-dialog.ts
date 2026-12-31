import { Component, EventEmitter, Input, OnChanges, Output } from '@angular/core';
import { MoneyFormatter } from '../../../utils/money-formatter';
import { ParsedVietQR, parseVietQR } from '../../../utils/vietqr-emv-parser';

/*
 * SOLID:
 *   - SRP: Conforms. Simulates a VietQR banking app confirmation screen by decoding only the raw
 *     EMVCo qrData string (TLV + CRC-16) and emitting the user's confirm/close decision.
 *   - ISP: Conforms. Receives only qrData and submission state; does not accept pre-extracted amount
 *     or beneficiary fields, ensuring genuine end-to-end encode/decode verification.
 */
/*
 * Coupling:
 *   - PaymentScreen: Data coupling. Receives qrData string + booleans and emits confirm/close events.
 *   - parseVietQR, MoneyFormatter: Data coupling. Pure utility calls.
 * Cohesion: Functional. Decodes one VietQR payload and collects simulated transfer confirmation.
 */
/** Demo-only Mock Mobile Banking dialog that decodes and verifies the EMVCo VietQR qrData string. */
@Component({
  selector: 'app-mock-banking-dialog',
  standalone: true,
  template: `
    <div class="backdrop" (click)="onBackdropClick($event)">
      <div class="phone-dialog" role="dialog" aria-modal="true" aria-labelledby="mock-bank-title">
        <header class="bank-header">
          <div>
            <span class="badge">DEMO SIMULATOR</span>
            <h2 id="mock-bank-title">Mock Mobile Banking</h2>
            <p class="subtitle">VietQR / NAPAS 247 Scanner</p>
          </div>
          <button type="button" class="icon-close" (click)="close.emit()" [disabled]="submitting"
            aria-label="Close Mock Banking">&times;</button>
        </header>

        <div class="body">
          <div class="safety-banner" role="note">
            <strong>Safe simulation:</strong> Decoded locally from <code>qrData</code>. Confirming triggers
            the demo gateway only &mdash; no real bank account or money is involved.
          </div>

          <div class="checks">
            <span class="chip" [class.ok]="parsed.tlvNodes.length > 0" [class.fail]="parsed.tlvNodes.length === 0">
              {{ parsed.tlvNodes.length > 0 ? '✓ TLV Parsed (' + parsed.tlvNodes.length + ' tags)' : '✗ TLV Invalid' }}
            </span>
            <span class="chip" [class.ok]="parsed.crcValid" [class.fail]="!parsed.crcValid">
              {{ parsed.crcValid ? '✓ CRC-16 Valid (' + parsed.crcActual + ')' : '✗ CRC-16 Invalid' }}
            </span>
            @if (parsed.guid) {
              <span class="chip" [class.ok]="parsed.guid === 'A000000727'" [class.fail]="parsed.guid !== 'A000000727'">
                {{ parsed.guid === 'A000000727' ? '✓ NAPAS 247' : '✗ Unknown GUID' }}
              </span>
            }
          </div>

          @if (parsed.valid) {
            <section class="transfer-card">
              <div class="amount-box">
                <span class="label">Decoded Transfer Amount</span>
                <strong class="amount">{{ vnd(parsed.amount!) }}</strong>
                <span class="meta">
                  {{ parsed.initiationMethod === '12' ? 'Dynamic QR (Tag 01 = 12)' : 'Static QR (Tag 01 = ' + parsed.initiationMethod + ')' }}
                  &middot; {{ parsed.currencyCode === '704' ? 'VND (704)' : parsed.currencyCode }}
                  &middot; {{ parsed.countryCode }}
                </span>
              </div>

              <dl class="details">
                <dt>Beneficiary Bank</dt>
                <dd>{{ parsed.bankName }} <span class="muted">(BIN {{ parsed.bankBin }})</span></dd>

                <dt>Account Number</dt>
                <dd><code>{{ parsed.accountNumber }}</code> <span class="demo-tag">DEMO</span></dd>

                <dt>Service Code</dt>
                <dd><code>{{ parsed.serviceCode || 'N/A' }}</code></dd>

                <dt>Transfer Content</dt>
                <dd><code>{{ parsed.content || '(none)' }}</code></dd>
              </dl>
            </section>
          } @else {
            <div class="error-box" role="alert">
              <strong>Unable to verify VietQR payload</strong>
              <p>{{ parsed.error }}</p>
            </div>
          }

          <details class="inspector">
            <summary>Inspect raw EMVCo TLV &amp; CRC-16 verification</summary>
            <div class="inspector-content">
              <div class="raw-label">Raw <code>qrData</code> ({{ parsed.raw.length }} chars):</div>
              <code class="raw-payload">{{ parsed.raw }}</code>

              @if (parsed.tlvNodes.length > 0) {
                <table class="tlv-table">
                  <thead>
                    <tr><th>Tag</th><th>Len</th><th>Field</th><th>Value</th></tr>
                  </thead>
                  <tbody>
                    @for (node of parsed.tlvNodes; track node.tag) {
                      <tr>
                        <td><code>{{ node.tag }}</code></td>
                        <td>{{ formatLen(node.length) }}</td>
                        <td>{{ node.label }}</td>
                        <td class="val"><code>{{ node.value }}</code></td>
                      </tr>
                      @if (node.children) {
                        @for (child of node.children; track child.tag) {
                          <tr class="sub-row">
                            <td><code>{{ node.tag }}.{{ child.tag }}</code></td>
                            <td>{{ formatLen(child.length) }}</td>
                            <td>{{ child.label }}</td>
                            <td class="val"><code>{{ child.value }}</code></td>
                          </tr>
                          @if (child.children) {
                            @for (grand of child.children; track grand.tag) {
                              <tr class="sub-row deep">
                                <td><code>{{ node.tag }}.{{ child.tag }}.{{ grand.tag }}</code></td>
                                <td>{{ formatLen(grand.length) }}</td>
                                <td>{{ grand.label }}</td>
                                <td class="val"><code>{{ grand.value }}</code></td>
                              </tr>
                            }
                          }
                        }
                      }
                    }
                  </tbody>
                </table>
              }

              @if (parsed.crcExpected) {
                <p class="crc-line">
                  CRC-16/CCITT-FALSE: computed <code>{{ parsed.crcExpected }}</code> vs payload <code>{{ parsed.crcActual }}</code>
                </p>
              }
            </div>
          </details>

          @if (submitted) {
            <div class="receipt-banner" role="status">
              <span class="pulse-dot"></span>
              <div>
                <strong>Simulated transfer confirmed!</strong>
                <p>Waiting for AIMS to detect <code>PAID</code> via status polling and settle the order...</p>
              </div>
            </div>
          }
        </div>

        <footer class="actions">
          <button type="button" class="secondary" (click)="close.emit()" [disabled]="submitting">
            {{ submitted ? 'Close' : 'Cancel' }}
          </button>
          <button type="button" class="primary" (click)="confirm.emit()"
            [disabled]="!parsed.valid || submitting || submitted">
            @if (submitting) {
              Submitting transfer...
            } @else if (submitted) {
              Transfer confirmed
            } @else {
              Confirm simulated transfer
            }
          </button>
        </footer>
      </div>
    </div>
  `,
  styles: `
    .backdrop { position: fixed; inset: 0; z-index: 1000; display: grid; place-items: center; padding: 16px;
      background: rgb(15 23 42 / 55%); overflow-y: auto; }
    .phone-dialog { width: 100%; max-width: 480px; border-radius: 14px; overflow: hidden;
      background: var(--bg-surface); box-shadow: 0 20px 50px rgb(0 0 0 / 28%); }
    .bank-header { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px;
      padding: 18px 20px; background: linear-gradient(135deg, #005a9e, #0078d7); color: #ffffff; }
    .badge { display: inline-block; padding: 2px 8px; border-radius: 999px; font-size: 11px; font-weight: 700;
      letter-spacing: 0.04em; background: rgb(255 255 255 / 20%); }
    .bank-header h2 { margin: 6px 0 2px; font-size: 19px; line-height: 24px; }
    .subtitle { margin: 0; font-size: 13px; opacity: 0.9; }
    .icon-close { padding: 2px 8px; border: 0; border-radius: 6px; background: rgb(255 255 255 / 16%);
      color: #ffffff; font-size: 20px; line-height: 1; cursor: pointer; }
    .icon-close:hover:not(:disabled) { background: rgb(255 255 255 / 28%); }
    .body { display: flex; flex-direction: column; gap: 14px; padding: 18px 20px; max-height: 70vh; overflow-y: auto; }
    .safety-banner { padding: 10px 12px; border-radius: 8px; border: 1px solid #bfdbfe; background: var(--primary-subtle);
      color: var(--text-primary); font-size: 13px; line-height: 18px; }
    .checks { display: flex; flex-wrap: wrap; gap: 8px; }
    .chip { padding: 4px 10px; border-radius: 999px; font-size: 12px; font-weight: 600; }
    .chip.ok { background: var(--success-subtle); color: var(--success); }
    .chip.fail { background: var(--danger-subtle); color: var(--danger); }
    .transfer-card { border: 1px solid var(--border-default); border-radius: 10px; overflow: hidden; }
    .amount-box { display: flex; flex-direction: column; align-items: center; gap: 4px; padding: 14px 16px;
      background: var(--bg-page); border-bottom: 1px solid var(--border-default); text-align: center; }
    .amount-box .label { font-size: 12px; color: var(--text-secondary); text-transform: uppercase; letter-spacing: 0.04em; }
    .amount { font-size: 26px; line-height: 32px; color: var(--accent); font-variant-numeric: tabular-nums; }
    .meta { font-size: 12px; color: var(--text-secondary); }
    .details { display: grid; grid-template-columns: auto 1fr; gap: 8px 14px; margin: 0; padding: 14px 16px; }
    .details dt { color: var(--text-secondary); font-size: 13px; }
    .details dd { margin: 0; font-weight: 500; text-align: right; overflow-wrap: anywhere; }
    .muted { color: var(--text-secondary); font-weight: 400; }
    .demo-tag { display: inline-block; margin-left: 4px; padding: 1px 6px; border-radius: 4px; font-size: 11px;
      font-weight: 700; background: var(--bg-muted); color: var(--text-secondary); }
    .error-box { padding: 12px 14px; border-radius: 8px; background: var(--danger-subtle); color: var(--danger); }
    .error-box p { margin: 4px 0 0; }
    .inspector { border: 1px solid var(--border-default); border-radius: 8px; background: var(--bg-page); }
    .inspector summary { padding: 10px 12px; cursor: pointer; font-weight: 600; font-size: 13px; color: var(--primary); }
    .inspector-content { display: flex; flex-direction: column; gap: 10px; padding: 0 12px 12px; font-size: 12px; }
    .raw-label { color: var(--text-secondary); }
    .raw-payload { display: block; padding: 8px; border-radius: 6px; background: var(--bg-surface);
      border: 1px solid var(--border-default); word-break: break-all; font-size: 11px; }
    .tlv-table { width: 100%; border-collapse: collapse; font-size: 12px; background: var(--bg-surface); }
    .tlv-table th, .tlv-table td { padding: 5px 6px; border: 1px solid var(--border-default); text-align: left; }
    .tlv-table th { background: var(--bg-muted); font-weight: 600; }
    .tlv-table .sub-row td:first-child { padding-left: 14px; }
    .tlv-table .sub-row.deep td:first-child { padding-left: 22px; }
    .tlv-table .val { word-break: break-all; }
    .crc-line { margin: 0; color: var(--text-secondary); }
    .receipt-banner { display: flex; align-items: flex-start; gap: 10px; padding: 12px; border-radius: 8px;
      background: var(--success-subtle); color: var(--success); }
    .receipt-banner p { margin: 2px 0 0; font-size: 13px; color: var(--text-primary); }
    .pulse-dot { flex: 0 0 auto; width: 10px; height: 10px; margin-top: 5px; border-radius: 50%;
      background: var(--success); animation: pulse 1.2s ease-in-out infinite; }
    @keyframes pulse { 0%, 100% { opacity: 1; transform: scale(1); } 50% { opacity: 0.4; transform: scale(0.85); } }
    .actions { display: flex; justify-content: flex-end; gap: 10px; padding: 14px 20px;
      border-top: 1px solid var(--border-default); background: var(--bg-page); }
    button.primary, button.secondary { padding: 9px 16px; border: 0; border-radius: 6px; font: inherit;
      font-weight: 600; cursor: pointer; }
    button.primary { color: var(--text-on-primary); background: var(--primary); }
    button.primary:hover:not(:disabled) { background: var(--primary-hover); }
    button.primary:disabled { background: var(--text-disabled); cursor: not-allowed; }
    button.secondary { color: var(--text-primary); background: var(--bg-muted); }
    button.secondary:hover:not(:disabled) { background: var(--border-default); }
  `,
})
export class MockBankingDialog implements OnChanges {
  @Input() qrData = '';
  @Input() submitting = false;
  @Input() submitted = false;
  @Output() confirm = new EventEmitter<void>();
  @Output() close = new EventEmitter<void>();

  parsed: ParsedVietQR = parseVietQR('');

  ngOnChanges(): void {
    this.parsed = parseVietQR(this.qrData);
  }

  vnd(amount: number): string {
    return MoneyFormatter.formatVnd(amount);
  }

  formatLen(len: number): string {
    return String(len).padStart(2, '0');
  }

  onBackdropClick(event: MouseEvent): void {
    if (event.target === event.currentTarget && !this.submitting) {
      this.close.emit();
    }
  }
}
