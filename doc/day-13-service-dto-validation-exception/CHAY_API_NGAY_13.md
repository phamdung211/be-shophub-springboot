# Kiểm tra API ShopHub Ngày 13

Chạy Spring Boot bằng JDK 25 với SQL Server và dữ liệu mẫu. Import [Postman collection](ShopHub-Day13.postman_collection.json) rồi chạy nhóm **Sản phẩm và danh mục** theo thứ tự. Collection lấy slug từ API, lưu ID do POST trả về và xóa sản phẩm do collection tạo.

## Thử API hồ sơ trên máy phát triển

Backend hiện chưa xác thực phiên DummyJSON từ Angular. Để kiểm tra hồ sơ trước khi tích hợp đăng nhập, chọn một tài khoản thử nghiệm có sẵn trong bảng `users`. Ví dụ sau dùng ID 2 và giới hạn ứng dụng ở loopback.

```powershell
$env:SHOPHUB_PROFILE_LOCAL_USER_ID = '2'
$env:SERVER_ADDRESS = '127.0.0.1'
mvn spring-boot:run
```

Đặt `profileEmail` và `profileUsername` bằng giá trị của tài khoản thử nghiệm rồi chạy nhóm **Hồ sơ tài khoản thử nghiệm**. PUT cập nhật tên, ảnh và số điện thoại của tài khoản này. Chế độ dùng tài khoản mẫu cần profile Spring `dev` và request loopback. Nếu chưa có principal và chưa cấu hình tài khoản mẫu, endpoint trả HTTP 401.
