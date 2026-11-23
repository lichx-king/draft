package backend.services;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import backend.entities.order.Order;

/**
 * Keeps unpaid orders in memory until they are paid ("temporarily save invoice"). They are lost
 * when the backend restarts and dropped after 2 hours.
 */
@Component
public class PendingOrderStore {

    private static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    /** 13 characters as Orders.orderCode: "AIMS", yyMMdd, then 3 random characters. */
    public String nextOrderCode() {
        StringBuilder code = new StringBuilder("AIMS").append(LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd")));
        for (int i = 0; i < 3; i++) {
            code.append(LETTERS.charAt(random.nextInt(LETTERS.length())));
        }
        return orders.containsKey(code.toString()) ? nextOrderCode() : code.toString();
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
