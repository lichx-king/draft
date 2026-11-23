import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DeliveryInfo, Invoice, OrderResult, ShippingFee } from '../models/cart-order';

/** Place Order calls (/api/orders). An order code is created when the delivery information is submitted. */
@Injectable({ providedIn: 'root' })
export class OrderService {
  private http = inject(HttpClient);
  private readonly baseUrl = '/api/orders';

  /** Checks the stock of the cart; answers 409 with the shortages when it is not enough. */
  checkStock(): Observable<{ ok: boolean }> {
    return this.http.post<{ ok: boolean }>(`${this.baseUrl}/request`, {});
  }

  getShippingFee(province: string): Observable<ShippingFee> {
    return this.http.post<ShippingFee>(`${this.baseUrl}/shipping-fee`, { province });
  }

  submitDeliveryInfo(info: DeliveryInfo): Observable<Invoice> {
    return this.http.post<Invoice>(`${this.baseUrl}/delivery-info`, info);
  }

  getInvoice(orderCode: string): Observable<Invoice> {
    return this.http.get<Invoice>(`${this.baseUrl}/${orderCode}/invoice`);
  }

  getOrderResult(orderCode: string): Observable<OrderResult> {
    return this.http.get<OrderResult>(`${this.baseUrl}/${orderCode}/result`);
  }
}
