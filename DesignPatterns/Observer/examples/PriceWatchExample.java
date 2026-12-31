import java.util.ArrayList;
import java.util.List;

/** Ví dụ 2: khách hàng theo dõi giá sản phẩm. */
public class PriceWatchExample {

    /** Observer */
    interface PriceObserver {
        void onPriceChanged(String product, int oldPrice, int newPrice);
    }

    /** Subject */
    static class Product {
        private final List<PriceObserver> observers = new ArrayList<>();
        private final String title;
        private int price;

        Product(String title, int price) {
            this.title = title;
            this.price = price;
        }

        void attach(PriceObserver o) { observers.add(o); }
        void detach(PriceObserver o) { observers.remove(o); }

        void setPrice(int newPrice) {
            if (newPrice == price) {
                return;
            }
            int oldPrice = price;
            price = newPrice;
            observers.forEach(o -> o.onPriceChanged(title, oldPrice, newPrice));
        }
    }

    static class CustomerAlert implements PriceObserver {
        private final String customer;
        private final int expectedPrice;

        CustomerAlert(String customer, int expectedPrice) {
            this.customer = customer;
            this.expectedPrice = expectedPrice;
        }

        @Override
        public void onPriceChanged(String product, int oldPrice, int newPrice) {
            if (oldPrice > expectedPrice && newPrice <= expectedPrice) {
                System.out.println("Báo " + customer + ": " + product + " còn " + newPrice + " VND");
            }
        }
    }

    static class PriceHistory implements PriceObserver {
        @Override
        public void onPriceChanged(String product, int oldPrice, int newPrice) {
            System.out.println("Lịch sử giá " + product + ": " + oldPrice + " -> " + newPrice);
        }
    }

    public static void main(String[] args) {
        Product book = new Product("Clean Code", 100_000);
        PriceObserver an = new CustomerAlert("An", 90_000);
        PriceObserver binh = new CustomerAlert("Bình", 70_000);
        book.attach(new PriceHistory());
        book.attach(an);
        book.attach(binh);

        book.setPrice(85_000);
        book.detach(an);  // An ngừng theo dõi
        book.setPrice(65_000);
    }
}
