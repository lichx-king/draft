package backend.daos;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import backend.entities.order.DeliveryInfo;
import backend.entities.order.Invoice;
import backend.entities.order.Order;
import backend.entities.order.OrderItem;
import backend.entities.order.OrderStatus;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only stores and reads orders.
 */
/*
 * Coupling:
 *   - Order: Stamp coupling. insertOrder(Order) reads most of the object and writes the generated ids back with
 *     setId() and setInvoiceId(); findByCode() rebuilds it with five setters, which keeps those setters public
 *     (potential content coupling).
 *   - OrderItem, DeliveryInfo, Invoice, OrderStatus: Data coupling. Created from simple values or read field by
 *     field; the status is stored by its name.
 *   - JdbcTemplate: Data coupling. Only an SQL text and its arguments are passed.
 *   - OrderSettlementService (caller): Stamp coupling for insertOrder(Order), Data coupling for findByCode(String).
 * Cohesion: Communicational. insertOrder() and findByCode() work on the same four tables; insertOrder() performs
 *   its four inserts one after another.
 */
/** Paid orders: tables Orders, OrderItem, DeliveryInfo and Invoice. */
@Repository
public class OrderDAO {

    private final JdbcTemplate jdbcTemplate;

    public OrderDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Saves a paid order with its lines, delivery information and invoice; sets its id and invoice id. */
    public void insertOrder(Order order) {
        order.setId(insert("INSERT INTO Orders (orderCode, status) VALUES (?, ?)", order.getOrderCode(),
                order.getStatus().name()));
        for (OrderItem item : order.getItems()) {
            jdbcTemplate.update("INSERT INTO OrderItem (order_id, product_id, productTitle, quantity, unitPrice) "
                    + "VALUES (?, ?, ?, ?, ?)", order.getId(), item.productId(), item.productTitle(), item.quantity(),
                    item.unitPrice());
        }
        DeliveryInfo d = order.getDeliveryInfo();
        jdbcTemplate.update("INSERT INTO DeliveryInfo (order_id, receiverName, phoneNumber, email, province, "
                + "shippingAddress, note) VALUES (?, ?, ?, ?, ?, ?, ?)", order.getId(), d.receiverName(),
                d.phoneNumber(), d.email(), d.province(), d.shippingAddress(), d.note());
        Invoice i = order.getInvoice();
        order.setInvoiceId(insert("INSERT INTO Invoice (order_id, totalProductPriceExclVAT, vatAmount, "
                + "totalProductPriceInclVAT, shippingFee, totalAmount) VALUES (?, ?, ?, ?, ?, ?)", order.getId(),
                i.totalProductPriceExclVAT(), i.vatAmount(), i.totalProductPriceInclVAT(), i.shippingFee(),
                i.totalAmount()));
    }

    public Optional<Order> findByCode(String orderCode) {
        List<Integer> ids = jdbcTemplate.queryForList("SELECT id FROM Orders WHERE orderCode = ?", Integer.class, orderCode);
        if (ids.isEmpty()) {
            return Optional.empty();
        }
        int id = ids.get(0);
        List<OrderItem> items = jdbcTemplate.query("SELECT product_id, productTitle, quantity, unitPrice FROM OrderItem "
                + "WHERE order_id = ? ORDER BY id", (rs, n) -> new OrderItem((Integer) rs.getObject("product_id"),
                        rs.getString("productTitle"), rs.getInt("quantity"), rs.getInt("unitPrice"), 0), id);
        DeliveryInfo delivery = jdbcTemplate.queryForObject("SELECT * FROM DeliveryInfo WHERE order_id = ?",
                (rs, n) -> new DeliveryInfo(rs.getString("receiverName"), rs.getString("phoneNumber"),
                        rs.getString("email"), rs.getString("province"), rs.getString("shippingAddress"),
                        rs.getString("note")), id);
        Order order = new Order(orderCode, items, delivery);
        order.setId(id);
        jdbcTemplate.query("SELECT status, createdAt FROM Orders WHERE id = ?", rs -> {
            order.setStatus(OrderStatus.valueOf(rs.getString("status")));
            order.setCreatedAt(rs.getTimestamp("createdAt").toLocalDateTime());
        }, id);
        jdbcTemplate.query("SELECT * FROM Invoice WHERE order_id = ?", rs -> {
            order.setInvoiceId(rs.getInt("id"));
            order.setInvoice(new Invoice(rs.getInt("totalProductPriceExclVAT"), rs.getInt("vatAmount"),
                    rs.getInt("totalProductPriceInclVAT"), rs.getInt("shippingFee"), rs.getInt("totalAmount")));
        }, id);
        return Optional.of(order);
    }

    private int insert(String sql, Object... args) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            return ps;
        }, key);
        return key.getKey().intValue();
    }
}
