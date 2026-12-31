import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DeliveryInfo, Invoice, OrderResult, ShippingFee } from '../models/cart-order';

/*
 * Coupling:
 *   - HttpClient: Data coupling. Only a URL and a small body are passed.
 *   - DeliveryInfo, Invoice, OrderResult, ShippingFee: Data coupling. getShippingFee() sends only the province and
 *     submitDeliveryInfo() sends the five fields of DeliveryInfo, all used; the other models are return types.
 *   - PlaceOrderController (backend): Data coupling through the REST contract /api/orders; OrderResult lacks the
 *     paymentMethod field of OrderResultDTO.
 *   - Users (CartScreen, DeliveryInfoScreen, OrderSuccessScreen, PaymentScreen): Data coupling. Only an order code
 *     or a province is passed.
 * Cohesion: Communicational. Every method calls the same /api/orders resource, in the order of the Place Order steps.
 */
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
