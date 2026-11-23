import { Routes } from '@angular/router';
import { ProductListScreen } from './boundaries/customer/product/product-list-screen';
import { ProductDetailScreen } from './boundaries/customer/product/product-detail-screen';
import { CartScreen } from './boundaries/customer/cart/cart-screen';
import { DeliveryInfoScreen } from './boundaries/customer/shipping/delivery-info-screen';
import { PaymentScreen } from './boundaries/customer/payment/payment-screen';
import { CreditCardPaymentScreen } from './boundaries/customer/payment/credit-card-payment-screen';
import { OrderSuccessScreen } from './boundaries/customer/order/order-success-screen';
import { ManageProductScreen } from './boundaries/manager/product/manage-product-screen';
import { AddProductScreen } from './boundaries/manager/product/add-product-screen';
import { EditProductScreen } from './boundaries/manager/product/edit-product-screen';
import { ManagerProductDetailScreen } from './boundaries/manager/product/manager-product-detail-screen';
import { LoginScreen } from './boundaries/manager/auth/login-screen';
import { managerGuard } from './utils/manager.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'products' },
  { path: 'products', component: ProductListScreen },
  { path: 'products/:id', component: ProductDetailScreen },
  { path: 'cart', component: CartScreen },
  { path: 'checkout/delivery', component: DeliveryInfoScreen },
  { path: 'payment/:orderCode', component: PaymentScreen },
  { path: 'payment/:orderCode/credit-card', component: CreditCardPaymentScreen },
  { path: 'order-success/:orderCode', component: OrderSuccessScreen },
  { path: 'manager/login', component: LoginScreen },
  { path: 'manager/products', component: ManageProductScreen, canActivate: [managerGuard] },
  { path: 'manager/products/new', component: AddProductScreen, canActivate: [managerGuard] },
  { path: 'manager/products/:id', component: ManagerProductDetailScreen, canActivate: [managerGuard] },
  { path: 'manager/products/:id/edit', component: EditProductScreen, canActivate: [managerGuard] },
];
