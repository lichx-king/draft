package backend.controls;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import backend.dto.CartDTO.StockShortageDTO;
import backend.dto.DeliveryInfoRequest;
import backend.dto.InvoiceDTO;
import backend.dto.OrderResultDTO;
import backend.entities.cart.CartItem;
import backend.entities.order.Order;
import backend.entities.order.OrderItem;
import backend.exceptions.EmptyCartException;
import backend.exceptions.InsufficientStockException;
import backend.services.ICartSessionService;
import backend.services.IOrderSettlementService;
import backend.services.PendingOrderStore;
import backend.services.ShippingFeeCalculator;
import backend.services.ShippingFeeCalculator.ShippingFee;
import jakarta.servlet.http.HttpSession;

/*
 * SOLID (Lab 12 -> Refactored for UC08):
 *   - SRP: Conforms (fixed). Handles only the UC08 checkout HTTP endpoints; paid-order persistence,
 *     stock deduction, cart clearing and post-commit email dispatch live in OrderSettlementService
 *     and InvoiceEmailObserver.
 *   - ISP: Conforms (fixed). Depends on narrow ICartSessionService and IOrderSettlementService
 *     interfaces rather than concrete CartController and three concrete DAOs.
 *   - DIP: Improved. PendingOrderStore and ShippingFeeCalculator are still concrete classes; each has
 *     one implementation, so no interface was added.
 */
/*
 * Coupling:
 *   - ICartSessionService: Stamp coupling. Loads session CartItem lines.
 *   - ShippingFeeCalculator: Data coupling. Passes weight, subtotal and province (Strategy Context).
 *   - PendingOrderStore: Data/Stamp coupling. Generates order code and stores unpaid order.
 *   - IOrderSettlementService: Data coupling. Reads pending invoice or settled order result by orderCode.
 * Cohesion: Sequential. Guides the customer through stock check, shipping fee preview, delivery-info
 *   submission and order-result viewing.
 */
/** UC08 Place order: checkout endpoints delegating cart access and order settlement to services. */
@RestController
public class PlaceOrderController {

    private final ICartSessionService cartService;
    private final PendingOrderStore pendingOrders;
    private final ShippingFeeCalculator shippingFeeCalculator;
    private final IOrderSettlementService orderSettlement;

    public PlaceOrderController(ICartSessionService cartService, PendingOrderStore pendingOrders,
            ShippingFeeCalculator shippingFeeCalculator, IOrderSettlementService orderSettlement) {
        this.cartService = cartService;
        this.pendingOrders = pendingOrders;
        this.shippingFeeCalculator = shippingFeeCalculator;
        this.orderSettlement = orderSettlement;
    }

    public record ProvinceRequest(String province) {
    }

    /** Checks the stock; answers 409 with the available quantity of each short product. */
    @PostMapping("/api/orders/request")
    public Map<String, Boolean> requestToPlaceOrder(HttpSession session) {
        requireEnoughStock(cartService.loadItems(session));
        return Map.of("ok", true);
    }

    @PostMapping("/api/orders/shipping-fee")
    public ShippingFee calculateShippingFee(@RequestBody ProvinceRequest request, HttpSession session) {
        List<CartItem> items = cartService.loadItems(session);
        double weight = items.stream().mapToDouble(i -> i.product().getWeight() * i.quantity()).sum();
        int subtotal = items.stream().mapToInt(CartItem::getLineTotal).sum();
        return shippingFeeCalculator.calculate(weight, subtotal, request.province());
    }

    /** Validates the delivery form, creates the order code and keeps the unpaid order with its invoice. */
    @PostMapping("/api/orders/delivery-info")
    public InvoiceDTO submitDeliveryInfo(@RequestBody DeliveryInfoRequest request, HttpSession session) {
        request.validate();
        List<CartItem> items = cartService.loadItems(session);
        requireEnoughStock(items);
        List<OrderItem> lines = items.stream().map(i -> new OrderItem(i.product().getId(), i.product().getTitle(),
                i.quantity(), i.product().getCurrentPrice(), i.product().getWeight())).toList();
        Order order = new Order(pendingOrders.nextOrderCode(), lines, request.toEntity());
        ShippingFee fee = shippingFeeCalculator.calculate(order.getTotalWeight(), order.getSubtotal(), request.province());
        order.createInvoice(fee.shippingFee());
        pendingOrders.put(order);
        return InvoiceDTO.fromOrder(order);
    }

    @GetMapping("/api/orders/{orderCode}/invoice")
    public InvoiceDTO getInvoice(@PathVariable String orderCode) {
        return InvoiceDTO.fromOrder(orderSettlement.getRequiredPendingOrder(orderCode));
    }

    /** The paid order and its successful transaction (UI-03g). */
    @GetMapping("/api/orders/{orderCode}/result")
    public OrderResultDTO getOrderResult(@PathVariable String orderCode) {
        return orderSettlement.getSettledOrderResult(orderCode);
    }

    private void requireEnoughStock(List<CartItem> items) {
        if (items.isEmpty()) {
            throw new EmptyCartException();
        }
        List<StockShortageDTO> shortages = items.stream().filter(i -> i.getLackingQuantity() > 0)
                .map(i -> new StockShortageDTO(i.product().getId(), i.product().getTitle(), i.quantity(),
                        i.product().getQtyStock()))
                .toList();
        if (!shortages.isEmpty()) {
            throw new InsufficientStockException(shortages);
        }
    }
}
