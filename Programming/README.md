# AIMS - mã nguồn

Triển khai theo thiết kế trong `DetailedDesign/` (Lab 06-09): Angular 17, Spring Boot 3 (Java 17), MySQL 8 trở lên.

| Thư mục | Nội dung |
|---|---|
| `backend/` | Spring Boot; package `backend.*` đúng theo Lab 06 |
| `frontend/` | Angular; `src/app/boundaries`, `services`, `models`, `utils` đúng theo Lab 06 |
| `database/seed.sql` | Dữ liệu mẫu |

Script tạo database là `DetailedDesign/DataModelling/aims.db`.

## Cần cài

- JDK 17 trở lên
- Node 20 (Angular 17 không chạy trên Node 22 trở lên)
- MySQL 8 trở lên

## Chạy

Tạo database, chạy trong thư mục `Programming/` (lần chạy lại sẽ xóa dữ liệu cũ):

```
mysql -u root -p < ../DetailedDesign/DataModelling/aims.db
mysql -u root -p < database/seed.sql
```

Backend, ở cổng 8080. Đặt mật khẩu MySQL qua biến môi trường `DB_PASSWORD`:

```
cd backend
./mvnw spring-boot:run
```

Frontend, mở http://localhost:4200:

```
cd frontend
npm install
npm start
```

Kiểm tra: http://localhost:4200/api/health trả về `{"status":"UP","database":"aims"}`.

Luôn mở web qua cổng 4200. Frontend gọi `/api` qua proxy (`proxy.conf.json`) để giữ cookie session, giỏ hàng cần cookie này.

## Quy ước

- Giữ đúng tên lớp, thao tác và đường dẫn API trong Lab 06.
- Không commit mật khẩu hoặc khóa VietQR, PayPal. Đọc chúng từ biến môi trường.
- Đăng nhập Product Manager được làm thêm ngoài 5 UC của Lab 06, tài khoản mẫu trong `seed.sql`: `manager@aims.test` / `manager123`. API dưới `/api/manager/**` lấy id người quản lý bằng `@SessionAttribute(ManagerAuthConfig.MANAGER_ID) int managerId`.
- Thanh toán VietQR đang dùng cổng demo `DemoVietQRSubsystem` (chưa có tài khoản merchant): màn hình thanh toán có nút "Simulate payment (demo)". Khi có tài khoản, viết `VietQRSubsystem` thực hiện `IPaymentQRCode`, đọc khóa từ biến môi trường, thêm bean của lớp này vào `VietQRConfig` với `havingValue = "live"` rồi đặt `VIETQR_MODE=live`. Chưa có bean này thì đặt `VIETQR_MODE=live` sẽ làm backend không khởi động được.
- Thanh toán thẻ (PayPal) dùng cổng demo khi chưa đặt `PAYPAL_CLIENT_ID` và `PAYPAL_CLIENT_SECRET`. Đặt hai biến này (tài khoản sandbox ở developer.paypal.com) thì backend gọi PayPal sandbox thật và chuyển khách sang trang thẻ của PayPal; tỉ giá đổi sang USD là `PAYPAL_VND_PER_USD` (mặc định 26000).
- Email chỉ ghi vào log backend và bảng `EmailLog`, chưa gửi thật.
- Làm trên nhánh `feature/...`, merge vào `release/programming`.
