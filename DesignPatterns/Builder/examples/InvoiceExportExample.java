import java.util.List;

/** Ví dụ 2: xuất một hoá đơn ra nhiều định dạng. */
public class InvoiceExportExample {

    record Line(String title, int quantity, int price) {
        int amount() { return quantity * price; }
    }

    record Invoice(String orderCode, List<Line> lines) {
        int total() { return lines.stream().mapToInt(Line::amount).sum(); }
    }

    /** Builder */
    interface InvoiceBuilder {
        void buildHeader(String orderCode);
        void buildLine(Line line);
        void buildTotal(int total);
    }

    /** ConcreteBuilder 1 */
    static class TextInvoiceBuilder implements InvoiceBuilder {
        private final StringBuilder out = new StringBuilder();

        @Override
        public void buildHeader(String orderCode) { out.append("HOÁ ĐƠN " + orderCode + "\n"); }

        @Override
        public void buildLine(Line l) {
            out.append("- " + l.title() + " x" + l.quantity() + ": " + l.amount() + "\n");
        }

        @Override
        public void buildTotal(int total) { out.append("Tổng: " + total + " VND"); }

        String getResult() { return out.toString(); }
    }

    /** ConcreteBuilder 2 */
    static class HtmlInvoiceBuilder implements InvoiceBuilder {
        private final StringBuilder out = new StringBuilder();

        @Override
        public void buildHeader(String orderCode) { out.append("<h1>Hoá đơn " + orderCode + "</h1>\n<ul>\n"); }

        @Override
        public void buildLine(Line l) {
            out.append("  <li>" + l.title() + " x" + l.quantity() + ": " + l.amount() + "</li>\n");
        }

        @Override
        public void buildTotal(int total) { out.append("</ul>\n<b>Tổng: " + total + " VND</b>"); }

        String getResult() { return out.toString(); }
    }

    /** Director */
    static class InvoiceExporter {
        private final InvoiceBuilder builder;

        InvoiceExporter(InvoiceBuilder builder) { this.builder = builder; }

        void export(Invoice invoice) {
            builder.buildHeader(invoice.orderCode());
            invoice.lines().forEach(builder::buildLine);
            builder.buildTotal(invoice.total());
        }
    }

    public static void main(String[] args) {
        Invoice invoice = new Invoice("ORD001",
                List.of(new Line("Clean Code", 2, 80_000), new Line("Refactoring", 1, 90_000)));

        TextInvoiceBuilder text = new TextInvoiceBuilder();
        new InvoiceExporter(text).export(invoice);
        System.out.println(text.getResult());

        HtmlInvoiceBuilder html = new HtmlInvoiceBuilder();
        new InvoiceExporter(html).export(invoice);
        System.out.println(html.getResult());
    }
}
