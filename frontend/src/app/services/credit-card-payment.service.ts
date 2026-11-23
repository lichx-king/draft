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
