package backend.services;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import backend.entities.order.Order;

/*
 * SOLID (Lab 12 -> Refactored for UC08):
 *   - SRP: Conforms (fixed). Stores unpaid orders in memory and delegates order-code generation to
 *     OrderCodeGenerator.
 */
/*
 * Coupling:
 *   - OrderCodeGenerator: Data coupling. Passes key-collision predicate to nextUniqueCode().
 *   - Order: Stamp coupling. Stores and retrieves unpaid Order instances by orderCode.
 * Cohesion: Functional. Manages the temporary in-memory store of unpaid orders.
 */
/**
 * Keeps unpaid orders in memory until they are paid ("temporarily save invoice"). Dropped after 2 hours.
 */
@Component
public class PendingOrderStore {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final OrderCodeGenerator codeGenerator;

    public PendingOrderStore() {
        this(new OrderCodeGenerator());
    }

    @Autowired
    public PendingOrderStore(OrderCodeGenerator codeGenerator) {
        this.codeGenerator = codeGenerator;
    }

    /** 13 characters as Orders.orderCode: "AIMS", yyMMdd, then 3 random characters. */
    public String nextOrderCode() {
        return codeGenerator.nextUniqueCode(orders::containsKey);
    }

    public void put(Order order) {
        LocalDateTime limit = LocalDateTime.now().minusHours(2);
        orders.values().removeIf(o -> o.getCreatedAt().isBefore(limit));
        orders.put(order.getOrderCode(), order);
    }

    public Optional<Order> find(String orderCode) {
        return Optional.ofNullable(orderCode == null ? null : orders.get(orderCode));
    }

    public void remove(String orderCode) {
        orders.remove(orderCode);
    }
}
