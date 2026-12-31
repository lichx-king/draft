/** Ví dụ 1: tạo form sản phẩm nhiều trường (rút gọn từ ProductFormDTO của AIMS). */
public class BookFormExample {

    static class BookForm {
        private final String title;
        private final String barcode;
        private final int originalValue;
        private final int currentPrice;
        private final String publisher;  // tuỳ chọn
        private final Integer pages;     // tuỳ chọn
        private final String language;   // tuỳ chọn

        private BookForm(Builder b) {
            title = b.title;
            barcode = b.barcode;
            originalValue = b.originalValue;
            currentPrice = b.currentPrice;
            publisher = b.publisher;
            pages = b.pages;
            language = b.language;
        }

        @Override
        public String toString() {
            return title + " | " + barcode + " | " + currentPrice + "/" + originalValue + " VND"
                    + " | publisher=" + publisher + ", pages=" + pages + ", language=" + language;
        }

        static class Builder {
            private final String title;
            private final String barcode;
            private int originalValue;
            private int currentPrice;
            private String publisher;
            private Integer pages;
            private String language = "Vietnamese";

            Builder(String title, String barcode) {
                this.title = title;
                this.barcode = barcode;
            }

            Builder originalValue(int v) { originalValue = v; return this; }
            Builder currentPrice(int v) { currentPrice = v; return this; }
            Builder publisher(String v) { publisher = v; return this; }
            Builder pages(int v) { pages = v; return this; }
            Builder language(String v) { language = v; return this; }

            BookForm build() {
                if (title == null || title.isBlank() || barcode == null || barcode.isBlank()) {
                    throw new IllegalStateException("Tên sách và mã vạch là bắt buộc");
                }
                if (originalValue <= 0) {
                    throw new IllegalStateException("Giá trị gốc phải lớn hơn 0");
                }
                if (currentPrice < originalValue * 0.6 || currentPrice > originalValue * 1.2) {
                    throw new IllegalStateException("Giá bán phải từ 60% đến 120% giá trị gốc");
                }
                return new BookForm(this);
            }
        }
    }

    public static void main(String[] args) {
        BookForm form = new BookForm.Builder("Clean Code", "9780132350884")
                .originalValue(100_000)
                .currentPrice(80_000)
                .pages(464)
                .language("English")
                .build();
        System.out.println(form);

        try {
            new BookForm.Builder("Clean Code", "9780132350884")
                    .originalValue(100_000)
                    .currentPrice(50_000)
                    .build();
        } catch (IllegalStateException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}
