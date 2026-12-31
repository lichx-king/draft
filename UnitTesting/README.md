# Unit Testing - TEAM 05

```
UnitTesting/
├── TestPlan/
│   ├── TEAM-05TestPlan-UnitTest-Ver1.0.xlsx
│   └── TEAM-05TestPlan-UnitTest-Ver1.0.pdf
└── Images/            ảnh kết quả chạy test, mỗi unit một ảnh
```

Mã nguồn test (JUnit 5, Mockito) nằm theo cấu trúc Maven: `Programming/backend/src/test/java/backend/`.

## Kết quả

- **Test Plan (test case có mã định danh UT)**: **135 test case**, 135 pass.
- **Tổng toàn bộ JUnit 5 backend (`./mvnw test`)**: **163 test / 25 lớp test**, 163 pass (`BUILD SUCCESS`, gồm thêm 28 test của các helper/DAO/subsystem phụ trợ như `ProductDAOTest`, `ProductDAOWriteTest`, `ProductHistoryDAOTest`, `ProductFactoryTest`, `DetailSectionBuilderTest`, `ProductFormMapperTest`, `ProductManagementControllersTest`, `PayPalSubsystemTest`, `ProductTypeRegistryTest`).

| Người | Unit | UC | Test case | Lớp test | Ảnh |
|---|---|---|---|---|---|
| Lê Quý Thành | `AuthController.login()`, `me()`, `logout()` (`IManagerLookup`, `ManagerSessionManager`) | UC26 | UT001–UT008 | `controls/AuthControllerTest` | `AuthController.png` |
| Lê Quý Thành | `PayOrderController` + `VietQRPaymentWorkflow` + `VietQRDemoController` | UC09 | UT009–UT015, UT100 | `controls/PayOrderControllerTest` | `PayOrderController.png` |
| Lê Quý Thành | `DemoVietQRSubsystem` (`IPaymentQRCode`, `IPaymentQRSimulator`) | UC09 | UT016–UT019 | `subsystems/vietqr/DemoVietQRSubsystemTest` | `DemoVietQRSubsystem.png` |
| Lê Quý Thành | `OrderSettlementService` + `InvoiceEmailObserver` + `ApiExceptionHandler` | UC09 / Shared | UT101–UT104 | `services/OrderSettlementServiceTest` | `OrderSettlementService.png` |
| Đoàn Tiến Thành | `SearchCriteria.validate()` | UC02, UC03 | UT020–UT034 | `dto/SearchCriteriaTest` | `SearchCriteria.png` |
| Đoàn Tiến Thành | `ProductSearchQuery.where()` | UC02, UC03 | UT035–UT039 | `daos/ProductSearchQueryTest` | `ProductSearchQuery.png` |
| Đoàn Tiến Thành | `BrowseProductsController.getRandomProducts()` | UC01 | UT120–UT123 | `controls/BrowseProductsControllerTest` | `BrowseProductsController.png` |
| Đoàn Tiến Thành | `SearchProductsController.searchProducts()`, `filterProducts()` | UC02, UC03 | UT124–UT127 | `controls/SearchProductsControllerTest` | `SearchProductsController.png` |
| Đoàn Tiến Thành | `ViewProductController.viewProductDetails()`, `viewProductDetailsForManager()` | UC04 | UT128–UT132 | `controls/ViewProductControllerTest` | `ViewProductController.png` |
| Đoàn Tiến Thành | `ProductDetailAssembler.forCustomer()`, `forManager()` | UC04 | UT133–UT139 | `services/productdetail/ProductDetailAssemblerTest` | `ProductDetailAssembler.png` |
| Sái Văn Hiếu | `ProductFormMapper.toEntity()` | UC11, UC12 | UT040–UT053, UT140–UT142 | `dto/ProductFormDTOTest` | `ProductFormDTO.png` |
| Sái Văn Hiếu | `AddProductService.addProduct()` | UC11 | UT054–UT059 | `services/productmanage/AddProductServiceTest` | `AddProductService.png` |
| Sái Văn Hiếu | `UpdateProductService.getProductForEdit()`, `updateProduct()` | UC12 | UT143–UT151 | `services/productmanage/UpdateProductServiceTest` | `UpdateProductService.png` |
| Sái Văn Hiếu | `DeleteProductService.deleteProducts()` | UC13 | UT152–UT161 | `services/productmanage/DeleteProductServiceTest` | `DeleteProductService.png` |
| Đinh Việt Hùng | `ShippingFeeCalculator.calculate()` (`IShippingFeeStrategy`, OCP) | UC08 | UT060–UT068 | `services/ShippingFeeCalculatorTest` | `ShippingFeeCalculator.png` |
| Đặng Đức Khải | `PayByCreditCardController.createPayment()`, `capturePayment()` | UC10 | UT080–UT099 | `controls/PayByCreditCardControllerTest` | `PayByCreditCardController.png` |

Ảnh của UT001–UT019, UT035–UT068 và UT100–UT161 là báo cáo Surefire từ `./mvnw test`; ảnh của các unit còn lại chụp từ cửa sổ test của IDE.

## Chạy test

Không cần MySQL, vì DAO và cổng thanh toán đều được mock.

```
cd Programming/backend
./mvnw test
```

Chạy riêng một lớp: `./mvnw test -Dtest=AuthControllerTest`

## Quy ước

- Thiết kế test case theo hộp đen: phân hoạch tương đương (EP), giá trị biên (BVA), chuyển trạng thái (State Transition), bảng quyết định (Decision Table) và đoán lỗi (Error Guessing), ghi kỹ thuật ở cột Notes của Test Plan.
- Lớp test đặt cùng package với lớp được test, tên `<TênLớp>Test`.
- Mỗi phương thức test ứng với một test case trong Test Plan, ghi ID ở `@DisplayName`, ví dụ `"UT001 login with an unknown email returns 401"`.
- Mỗi thành viên có dải ID riêng: `UT001–UT019` & `UT100–UT104` (Lê Quý Thành), `UT020–UT039` & `UT120–UT139` (Đoàn Tiến Thành), `UT040–UT059` & `UT140–UT161` (Sái Văn Hiếu), `UT060–UT068` (Đinh Việt Hùng), `UT080–UT099` (Đặng Đức Khải).
