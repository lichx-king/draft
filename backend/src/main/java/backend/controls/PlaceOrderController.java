package backend.controls;

import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.OrderDAO;
import backend.daos.PaymentTransactionDAO;
import backend.daos.ProductDAO;
import backend.dto.CartDTO.StockShortageDTO;
import backend.dto.DeliveryInfoRequest;
import backend.dto.InvoiceDTO;
import backend.dto.OrderResultDTO;
import backend.entities.cart.CartItem;
import backend.entities.order.Order;
import backend.entities.order.OrderItem;
import backend.entities.order.PaymentTransaction;
import backend.exceptions.EmptyCartException;
import backend.exceptions.InsufficientStockException;
import backend.exceptions.OrderNotFoundException;
import backend.services.EmailService;
import backend.services.PendingOrderStore;
import backend.services.ShippingFeeCalculator;
import backend.services.ShippingFeeCalculator.ShippingFee;
import jakarta.servlet.http.HttpSession;

/**
 * UC08 Place order. The order gets its code when the delivery information is submitted, waits
 * unpaid in PendingOrderStore, and is saved by recordOrder() once a payment controller confirms it.
 */
@RestController
public class PlaceOrderController {

    private final CartController cartController;
    private final PendingOrderStore pendingOrders;
    private final ShippingFeeCalculator shippingFeeCalculator;
    private final OrderDAO orderDAO;
    private final ProductDAO productDAO;
    private final PaymentTransactionDAO paymentTransactionDAO;
    private final EmailService emailService;

    public PlaceOrderController(CartController cartController, PendingOrderStore pendingOrders,
            ShippingFeeCalculator shippingFeeCalculator, OrderDAO orderDAO, ProductDAO productDAO,
            PaymentTransactionDAO paymentTransactionDAO, EmailService emailService) {
        this.cartController = cartController;
        this.pendingOrders = pendingOrders;
        this.shippingFeeCalculator = shippingFeeCalculator;
        this.orderDAO = orderDAO;
        this.productDAO = productDAO;
        this.paymentTransactionDAO = paymentTransactionDAO;
        this.emailService = emailService;
    }

    public record ProvinceRequest(String province) {
    }

    /** Checks the stock; answers 409 with the available quantity of each short product. */
    @PostMapping("/api/orders/request")
    public Map<String, Boolean> requestToPlaceOrder(HttpSession session) {
        requireEnoughStock(cartController.loadItems(session));
        return Map.of("ok", true);
    }

    @PostMapping("/api/orders/shipping-fee")
    public ShippingFee calculateShippingFee(@RequestBody ProvinceRequest request, HttpSession session) {
        List<CartItem> items = cartController.loadItems(session);
        double weight = items.stream().mapToDouble(i -> i.product().getWeight() * i.quantity()).sum();
        int subtotal = items.stream().mapToInt(CartItem::getLineTotal).sum();
        return shippingFeeCalculator.calculate(weight, subtotal, request.province());
    }

    /** Validates the delivery form, creates the order code and keeps the unpaid order with its invoice. */
    @PostMapping("/api/orders/delivery-info")
    public InvoiceDTO submitDeliveryInfo(@RequestBody DeliveryInfoRequest request, HttpSession session) {
        request.validate();
        List<CartItem> items = cartController.loadItems(session);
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
        return InvoiceDTO.fromOrder(findPendingOrder(orderCode));
    }

    /** The paid order and its successful transaction (UI-03g). */
    @GetMapping("/api/orders/{orderCode}/result")
    public OrderResultDTO getOrderResult(@PathVariable String orderCode) {
        Order order = orderDAO.findByCode(orderCode).orElseThrow(() -> new OrderNotFoundException(orderCode));
        return OrderResultDTO.of(order, paymentTransactionDAO.findSuccessfulPayment(order.getInvoiceId()).orElse(null));
    }

    /** Used by the payment controllers. */
    public Order findPendingOrder(String orderCode) {
        return pendingOrders.find(orderCode).orElseThrow(() -> new OrderNotFoundException(orderCode));
    }

    /** Saves the paid order, its transaction and the stock change, then sends the invoice email. */
    @Transactional
    public OrderResultDTO recordOrder(Order order, PaymentTransaction transaction) {
        order.markPaid();
        orderDAO.insertOrder(order);
        paymentTransactionDAO.insertPayment(transaction, order.getInvoiceId());
        order.getItems().forEach(i -> productDAO.decreaseStock(i.productId(), i.quantity()));
        pendingOrders.remove(order.getOrderCode());
        emailService.sendInvoiceEmail(order, transaction);
        return OrderResultDTO.of(order, transaction);
    }

    /** Empties the cart of the session that paid. */
    public void emptyCart(HttpSession session) {
        cartController.emptyCart(session);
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
