import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, interval, switchMap, takeWhile } from 'rxjs';
import { OrderResult } from '../models/cart-order';

export interface QRCodeView {
  orderCode: string;
  amount: number;
  content: string;
  qrData: string;
  qrLink: string | null;
  expiresAt: string;
  /** True while the group uses the demo gateway instead of a VietQR merchant account. */
  demo: boolean;
}

export interface PaymentResultView {
  state: 'PENDING' | 'PAID' | 'EXPIRED';
  order: OrderResult | null;
}

/*
 * Design Pattern (Observer - GoF Behavioral, Reactive Polling Stream):
 *   - Role: Observable publisher in watchPaymentStatus() that encapsulates periodic HTTP status checks
 *     and automatically completes once a terminal state ('PAID' or 'EXPIRED') is emitted.
 *   - Purpose: Moves polling lifecycle logic out of PaymentScreen so the UI component simply observes
 *     state transitions, and prevents background timer leaks after terminal states.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Encapsulates all VietQR API communication and status-stream mechanics in one service.
 */
/*
 * Coupling:
 *   - PayOrderController, VietQRDemoController (backend, HTTP): Data coupling. Sends only orderCode in URL.
 * Cohesion: Functional. All methods communicate with /api/payments/vietqr for one order payment lifecycle.
 */
/** UC09 Pay order by VietQR (/api/payments/vietqr). */
@Injectable({ providedIn: 'root' })
export class VietQRPaymentService {
  private readonly baseUrl = '/api/payments/vietqr';

  constructor(private http: HttpClient) {}

  generateQRCode(orderCode: string): Observable<QRCodeView> {
    return this.http.post<QRCodeView>(`${this.baseUrl}/${orderCode}/qrcode`, {});
  }

  checkPaymentStatus(orderCode: string): Observable<PaymentResultView> {
    return this.http.get<PaymentResultView>(`${this.baseUrl}/${orderCode}/status`);
  }

  /**
   * Observer Pattern: emits periodic status updates and inclusively completes upon PAID or EXPIRED.
   */
  watchPaymentStatus(orderCode: string, intervalMs = 3000): Observable<PaymentResultView> {
    return interval(intervalMs).pipe(
      switchMap(() => this.checkPaymentStatus(orderCode)),
      takeWhile((result) => result.state === 'PENDING', true),
    );
  }

  /** Demo gateway only: stands for the bank transfer. */
  simulatePayment(orderCode: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${orderCode}/demo-pay`, {});
  }
}
