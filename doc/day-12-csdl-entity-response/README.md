# Ngày 12 — Rà soát CSDL, JPA và response API

## Đối chiếu CSDL với frontend

| Chức năng | Bảng | Quy ước |
| --- | --- | --- |
| Danh mục và sản phẩm | categories, products, product_images | FE dùng slug danh mục. Mô tả tối đa 2.000 đơn vị UTF-16. Ảnh có khóa ghép sản phẩm và thứ tự. |
| Hồ sơ | users | Giữ ảnh đại diện và mật khẩu băm. DTO công khai chỉ trả trường hồ sơ cần thiết. |
| Giỏ hàng | carts | Một dòng cho mỗi cặp user và product, có số lượng. |
| Đặt hàng | orders, order_items | Lưu thông tin người nhận và đơn giá tại lúc đặt. |
| Đánh giá | product_reviews | Khóa ngoại đến sản phẩm và tác giả. Điểm từng lượt là số nguyên từ 1 đến 5, bình luận tối đa 1.000 đơn vị UTF-16. |

Catalog hiện dùng các trường chung. Khi có lựa chọn màu, kích cỡ hoặc dung lượng trên FE, bổ sung biến thể cùng tồn kho theo biến thể. Giá và đơn giá đang dùng DECIMAL(15,2) để giữ số tiền chính xác theo schema hiện tại. Giá trả qua API sản phẩm hiện là VND nguyên. Giảm giá và điểm tổng hợp giữ phần lẻ vì giao diện hỗ trợ các giá trị như 12,5% và 4,8. Số lượng và số sao từng review dùng kiểu nguyên.

Review dùng DATETIME2(3) ghi UTC qua SYSUTCDATETIME(). Các bảng Ngày 7 dùng GETDATE() cho thời gian cũ. Chỉ chuyển dữ liệu đó khi đã xác nhận múi giờ gốc. Script UTC đi kèm yêu cầu điền múi giờ trước khi chạy.

## Sơ đồ quan hệ

```mermaid
erDiagram
    CATEGORIES ||--o{ PRODUCTS : groups
    PRODUCTS ||--o{ PRODUCT_IMAGES : has
    PRODUCTS ||--o{ PRODUCT_REVIEWS : receives
    USERS ||--o{ PRODUCT_REVIEWS : writes
    USERS ||--o{ CARTS : owns
    PRODUCTS ||--o{ CARTS : contains
    USERS ||--o{ ORDERS : places
    ORDERS ||--o{ ORDER_ITEMS : has
    PRODUCTS ||--o{ ORDER_ITEMS : references
```

Hibernate dùng `ddl-auto=validate` để kiểm tra mapping và `show-sql=true` để in SQL. Entity dùng cho persistence. API sản phẩm hiện giữ model trả về và luồng JDBC đang phục vụ Angular.

## Hợp đồng response

Thành công dùng `status = 0`, dữ liệu nằm trong `data`, `message` có thể chứa thông báo thành công. Lỗi dùng `status = 1`, `message` là mã lỗi, `description` là mô tả và `data` là null.

| Tình huống | HTTP | Mã lỗi |
| --- | --- | --- |
| Đọc thành công | 200 | |
| Tạo thành công | 201 | |
| JSON hoặc tham số không hợp lệ | 400 | error.HTTP.400 hoặc error.PRODUCT.invalidInput |
| Không thấy sản phẩm | 404 | error.PRODUCT.notFound |
| Trùng sản phẩm | 409 | error.PRODUCT.alreadyExists |
| Lỗi ngoài dự kiến | 500 | error.SYSTEM.internal |

```json
{"status":0,"message":null,"data":"pong","description":null}
```

```json
{"status":1,"message":"error.PRODUCT.notFound","data":null,"description":"Không tìm thấy sản phẩm với mã ID: 999"}
```

## Nghiệm thu

- Chạy kiểm tra schema trong SSMS bằng `verify-schema.sql`.
- Chạy `mvn "-Dtest=ProductControllerTest,ShopHubApplicationTests" test` với JDK của dự án và SQL Server đã cấu hình.
- Gọi `GET /api/ping`, `GET /api/products` và `GET /api/products/999`. Kiểm tra mã HTTP, bốn trường JSON, và xác nhận Angular đọc được danh sách từ `data`.
