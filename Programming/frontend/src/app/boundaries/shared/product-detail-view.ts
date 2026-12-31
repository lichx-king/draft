import { Component, Input } from '@angular/core';
import { ProductDetail } from '../../models/product-detail';
import { MoneyFormatter } from '../../utils/money-formatter';
import { typeLabel } from '../../utils/product-type-info';
import { ProductTypeIcon } from '../customer/product/product-type-icon';

/*
 * Design Decision (Composition instead of inheritance, no pattern):
 *   - Rationale: The Customer screen and the Product Manager screen share the display of a product, not
 *     its behaviour. Each screen places this component in its own template and adds its own actions,
 *     so neither has to inherit from the other.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only displays a product; loading, cart and navigation stay in the screens.
 *   - ISP: Conforms. One input; the stock table appears only when the answer has stock information.
 */
/*
 * Coupling:
 *   - ProductDetail: Stamp coupling. Receives the whole object and shows all of it except imageUrl.
 *   - ProductTypeIcon, typeLabel, MoneyFormatter: Data coupling. Pass the product type or an amount.
 *   - ProductDetailScreen, ManagerProductDetailScreen: Data coupling. They pass the product and may put
 *     their own controls in the content slot.
 * Cohesion: Functional. Displays the detail of one product.
 */
/** Detail of one product: header, price, stock information if any, and its sections (UI-02, UI-02b). */
@Component({
  selector: 'app-product-detail-view',
  standalone: true,
  imports: [ProductTypeIcon],
  templateUrl: './product-detail-view.html',
  styleUrls: ['../customer/product/product-shared.css', './product-detail-view.css'],
})
export class ProductDetailView {
  @Input({ required: true }) product!: ProductDetail;
  protected readonly typeLabel = typeLabel;
  protected readonly formatVnd = MoneyFormatter.formatVnd;
}
