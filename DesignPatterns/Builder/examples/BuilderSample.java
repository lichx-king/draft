import java.util.ArrayList;
import java.util.List;

/** Cấu trúc Builder theo GoF. */
public class BuilderSample {

    static class Product {
        private final List<String> parts = new ArrayList<>();

        void add(String part) { parts.add(part); }

        @Override
        public String toString() { return "Product" + parts; }
    }

    interface Builder {
        void buildPartA();
        void buildPartB();
    }

    static class ConcreteBuilder implements Builder {
        private final Product product = new Product();

        @Override
        public void buildPartA() { product.add("A"); }

        @Override
        public void buildPartB() { product.add("B"); }

        Product getResult() { return product; }
    }

    static class Director {
        private final Builder builder;

        Director(Builder builder) { this.builder = builder; }

        void construct() {
            builder.buildPartA();
            builder.buildPartB();
        }
    }

    public static void main(String[] args) {
        ConcreteBuilder builder = new ConcreteBuilder();
        Director director = new Director(builder);
        director.construct();
        System.out.println(builder.getResult());
    }
}
