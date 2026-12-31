# Builder và Observer – Nhóm 5

Mỗi thư mục `Builder/` và `Observer/` có poster (PDF, PPTX), tài liệu mô tả (PDF, DOCX), sơ đồ trong `diagrams/` và ba chương trình Java độc lập trong `examples/`.

## Chạy ví dụ

Mở terminal tại thư mục `DesignPatterns/` và dùng JDK 17 trở lên. Tham số `-encoding UTF-8` giúp trình biên dịch đọc đúng tiếng Việt trên Windows.

```sh
javac -encoding UTF-8 -d out Builder/examples/BuilderSample.java
java -cp out BuilderSample
```

Nếu terminal Windows hiển thị sai dấu, chạy `chcp 65001` rồi dùng `java -Dfile.encoding=UTF-8 -cp out BuilderSample` trong Command Prompt.

Để chạy ví dụ khác, thay đường dẫn nguồn trong lệnh `javac` và tên lớp trong lệnh `java` theo bảng dưới đây.

| Tệp nguồn | Lớp chạy | Nội dung |
|---|---|---|
| `Builder/examples/BuilderSample.java` | `BuilderSample` | Director điều phối các bước dựng sản phẩm |
| `Builder/examples/BookFormExample.java` | `BookFormExample` | Tạo và kiểm tra form sách |
| `Builder/examples/InvoiceExportExample.java` | `InvoiceExportExample` | Xuất hoá đơn dạng văn bản và HTML |
| `Observer/examples/ObserverSample.java` | `ObserverSample` | Đăng ký, nhận thông báo và huỷ đăng ký |
| `Observer/examples/OrderPaidExample.java` | `OrderPaidExample` | Xử lý sự kiện đơn hàng đã thanh toán |
| `Observer/examples/PriceWatchExample.java` | `PriceWatchExample` | Theo dõi giá sách theo ngưỡng của An và Bình |
