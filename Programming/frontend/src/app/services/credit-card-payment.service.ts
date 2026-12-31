import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PaymentResultView } from './vietqr-payment.service';

export interface PaymentApprovalView {
  paymentId: string;
  /** PayPal page where the customer enters the card; null with the demo gateway. */
  approvalUrl: string | null;
  demo: boolean;
}

/*
 * Coupling:
 *   - PayByCreditCardController (backend, HTTP): Data coupling. Each call sends only the order code
 *     in the URL, and the payment id for the capture.
 *   - HttpClient: Data coupling. Only a URL and a body are passed.
 *   - PaymentResultView (vietqr-payment.service): Data coupling (type only), but the type belongs to
 *     the UC09 service, so this service depends on another use case's file.
 *   - CreditCardPaymentScreen (caller): Stamp coupling. PaymentApprovalView.demo is returned but the
 *     screen reads the demo flag from isDemo() instead.
 * Cohesion: Functional. Each method calls one endpoint of the UC10 payment.
 */
/** UC10 Pay order by credit card through PayPal (/api/payments/paypal). */
@Injectable({ providedIn: 'root' })
export class CreditCardPaymentService {
  private readonly baseUrl = '/api/payments/paypal';

  constructor(private http: HttpClient) {}

  isDemo(): Observable<{ demo: boolean }> {
    return this.http.get<{ demo: boolean }>(`${this.baseUrl}/config`);
  }

  createPayment(orderCode: string): Observable<PaymentApprovalView> {
    return this.http.post<PaymentApprovalView>(`${this.baseUrl}/${orderCode}/create`, {});
  }

  capturePayment(orderCode: string, paymentId: string): Observable<PaymentResultView> {
    return this.http.post<PaymentResultView>(`${this.baseUrl}/${orderCode}/capture`, { paymentId });
  }
}
