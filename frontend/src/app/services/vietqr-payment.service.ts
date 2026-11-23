import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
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

  /** Demo gateway only: stands for the bank transfer. */
  simulatePayment(orderCode: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${orderCode}/demo-pay`, {});
  }
}
