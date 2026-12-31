import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Ví dụ 1: xử lý sau khi đơn hàng được thanh toán (dựa trên PlaceOrderController của AIMS). */
public class OrderPaidExample {

    record Order(String code, String email, String product, int quantity, int total) { }

    /** Observer */
    interface OrderPaidObserver {
        void onOrderPaid(Order order);
    }

    /** Subject */
    static class OrderRecorder {
        private final List<OrderPaidObserver> observers = new ArrayList<>();

        void attach(OrderPaidObserver o) { observers.add(o); }
        void detach(OrderPaidObserver o) { observers.remove(o); }

        void recordOrder(Order order) {
            System.out.println("Lưu đơn " + order.code());
            observers.forEach(o -> o.onOrderPaid(order));
        }
    }

    static class StockUpdater implements OrderPaidObserver {
        private final Map<String, Integer> stock;

        StockUpdater(Map<String, Integer> stock) { this.stock = stock; }

        @Override
        public void onOrderPaid(Order order) {
            stock.merge(order.product(), -order.quantity(), Integer::sum);
            System.out.println("Tồn kho " + order.product() + " = " + stock.get(order.product()));
        }
    }

    static class InvoiceEmailSender implements OrderPaidObserver {
        @Override
        public void onOrderPaid(Order order) {
            System.out.println("Gửi hoá đơn " + order.total() + " VND tới " + order.email());
        }
    }

    /** Thêm sau, không sửa OrderRecorder */
    static class LoyaltyPointAdder implements OrderPaidObserver {
        @Override
        public void onOrderPaid(Order order) {
            System.out.println("Cộng " + order.total() / 10_000 + " điểm cho " + order.email());
        }
    }

    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>(Map.of("Clean Code", 10));

        OrderRecorder recorder = new OrderRecorder();
        recorder.attach(new StockUpdater(stock));
        recorder.attach(new InvoiceEmailSender());
        recorder.attach(new LoyaltyPointAdder());
        recorder.recordOrder(new Order("ORD001", "khach@example.com", "Clean Code", 2, 160_000));
    }
}
