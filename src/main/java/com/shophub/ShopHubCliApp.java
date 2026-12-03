package com.shophub;

import com.shophub.config.DbConnection;
import com.shophub.dao.JdbcProductDao;
import com.shophub.exception.ProductNotFoundException;
import com.shophub.model.CartItem;
import com.shophub.model.Product;
import com.shophub.model.Role;
import com.shophub.model.User;
import com.shophub.service.BankingPayment;
import com.shophub.service.CartService;
import com.shophub.service.CodPayment;
import com.shophub.service.PaymentProcessor;
import com.shophub.service.ProductService;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Ứng dụng Console ShopHub CLI hoàn chỉnh - Tổng kết Giai đoạn A (Java Cốt Lõi).
 * Kết hợp OOP, Collection, Generics, Stream API, Exception Handling & File CSV.
 */
public class ShopHubCliApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static ProductService productService = new ProductService();
    private static final CartService cartService = new CartService();
    private static final List<CartItem> cart = new ArrayList<>();

    // Giả lập người dùng đang đăng nhập hệ thống
    private static final User currentUser = new User(1L, "Thực tập sinh", "VNPT", "intern@vnpt.vn", "intern_vnpt", Role.CUSTOMER);

    public static void main(String[] args) {
        initData();
        boolean running = true;

        System.out.println("==========================================================");
        System.out.println("     CHÀO MỪNG BẠN ĐẾN VỚI HỆ THỐNG QUẢN LÝ SHOPHUB CLI    ");
        System.out.println("==========================================================");

        while (running) {
            printMainMenu();
            int choice = promptInt(" >> Chọn chức năng (0 - 7): ", 0, 7);
            System.out.println();

            switch (choice) {
                case 1 -> handleListProducts();
                case 2 -> handleAddProduct();
                case 3 -> handleUpdateProduct();
                case 4 -> handleDeleteProduct();
                case 5 -> handleSearchProducts();
                case 6 -> handleAddToCart();
                case 7 -> handleViewCartAndCheckout();
                case 0 -> {
                    System.out.println(" >> Cảm ơn bạn đã sử dụng ShopHub CLI. Tạm biệt!");
                    running = false;
                }
                default -> System.out.println(" >> Lựa chọn không hợp lệ, vui lòng thử lại!");
            }
            System.out.println();
        }
    }

    public static void initData() {
        try (Connection conn = DbConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                productService = new ProductService(new JdbcProductDao());
                int count = productService.count();
                System.out.printf(" >> [Hệ thống] Đã kết nối SQL Server (%s) - Hiện có %d sản phẩm.%n", conn.getCatalog(), count);
                return;
            }
        } catch (SQLException e) {
            System.out.printf(" >> [Cảnh báo] Không thể kết nối SQL Server (%s). Chuyển sang chế độ CSV/RAM.%n", e.getMessage());
        }

        productService = new ProductService();
        productService.clear();

        // 1. Thử nạp từ data/products.csv hoặc src/main/resources/data/products.csv
        String[] potentialPaths = {
                "data/products.csv",
                "src/main/resources/data/products.csv",
                "be-shophub/be-shophub-springboot/src/main/resources/data/products.csv"
        };

        boolean loaded = false;
        for (String p : potentialPaths) {
            Path path = Paths.get(p);
            if (Files.exists(path)) {
                int count = productService.loadFromCsv(path);
                if (count > 0) {
                    System.out.printf(" >> [Hệ thống] Đã nạp thành công %d sản phẩm từ file CSV (%s).%n", count, p);
                    loaded = true;
                    break;
                }
            }
        }

        // 2. Thử nạp từ Classpath nếu chưa nạp được qua file hệ thống
        if (!loaded) {
            InputStream is = ShopHubCliApp.class.getClassLoader().getResourceAsStream("data/products.csv");
            if (is != null) {
                int count = productService.loadFromCsv("data/products.csv");
                if (count > 0) {
                    System.out.printf(" >> [Hệ thống] Đã nạp thành công %d sản phẩm từ Classpath resource.%n", count);
                    loaded = true;
                }
            }
        }

        // 3. Fallback khởi tạo dữ liệu mẫu nếu không tìm thấy file
        if (!loaded) {
            System.out.println(" >> [Cảnh báo] Không tìm thấy file products.csv, khởi tạo danh sách mặc định.");
            productService.add(new Product(1L, "iPhone 15 Pro Max 256GB", 29_990_000L, 5.0, 45, "Điện thoại"));
            productService.add(new Product(2L, "Samsung Galaxy S24 Ultra", 26_990_000L, 8.0, 30, "Điện thoại"));
            productService.add(new Product(3L, "MacBook Pro M3 14 inch", 39_990_000L, 0.0, 12, "Laptop"));
            productService.add(new Product(4L, "Tai nghe Sony WH-1000XM5", 7_490_000L, 15.0, 20, "Âm thanh"));
            productService.add(new Product(5L, "Chuột Logitech MX Master 3S", 2_190_000L, 10.0, 50, "Phụ kiện"));
        }
    }

    private static void printMainMenu() {
        System.out.println("------------------------- MENU CHÍNH ---------------------");
        System.out.println(" 1. Xem danh sách sản phẩm");
        System.out.println(" 2. Thêm mới sản phẩm");
        System.out.println(" 3. Sửa thông tin sản phẩm");
        System.out.println(" 4. Xóa sản phẩm theo ID");
        System.out.println(" 5. Tìm kiếm & Lọc sản phẩm (Stream API)");
        System.out.println(" 6. Thêm sản phẩm vào giỏ hàng");
        System.out.println(" 7. Xem giỏ hàng & Đặt hàng thanh toán (Checkout)");
        System.out.println(" 0. Thoát chương trình");
        System.out.println("----------------------------------------------------------");
    }

    // 1. Xem danh sách sản phẩm
    public static void handleListProducts() {
        System.out.println("=== DANH SÁCH SẢN PHẨM HIỆN CÓ ===");
        printTable(productService.getAll());
    }

    // 2. Thêm mới sản phẩm
    public static void handleAddProduct() {
        System.out.println("=== THÊM MỚI SẢN PHẨM ===");
        long nextId = productService.getAll().stream()
                .mapToLong(Product::getId)
                .max()
                .orElse(0L) + 1L;

        String title = promptString("Nhập tên sản phẩm: ");
        long price = (long) promptDouble("Nhập giá bán (VND > 0): ", 1.0);
        int stock = promptInt("Nhập số lượng tồn kho (>= 0): ", 0, 1_000_000);
        String category = promptString("Nhập danh mục sản phẩm: ");

        Product newProduct = new Product(nextId, title, price, stock, category);
        Product saved = productService.add(newProduct);
        System.out.printf(" >> Thêm mới thành công sản phẩm: [ID: %d] %s%n", saved.getId(), saved.getTitle());
    }

    // 3. Sửa thông tin sản phẩm
    public static void handleUpdateProduct() {
        System.out.println("=== CẬP NHẬT THÔNG TIN SẢN PHẨM ===");
        long id = promptLong("Nhập ID sản phẩm cần cập nhật: ");
        Optional<Product> opt = productService.findById(id);

        if (opt.isEmpty()) {
            System.out.printf(" >> Lỗi: Không tìm thấy sản phẩm có ID = %d!%n", id);
            return;
        }

        Product p = opt.get();
        System.out.printf("Đang sửa sản phẩm: %s (Giá hiện tại: %,d đ, Tồn kho: %d)%n", p.getTitle(), p.getPrice(), p.getStock());

        System.out.print("Tên mới (nhấn Enter để giữ nguyên): ");
        String title = scanner.nextLine().trim();
        if (!title.isEmpty()) {
            p.setTitle(title);
        }

        System.out.print("Giá mới (nhấn Enter để giữ nguyên): ");
        String priceStr = scanner.nextLine().trim();
        if (!priceStr.isEmpty()) {
            try {
                long price = (long) Double.parseDouble(priceStr);
                if (price >= 0) {
                    p.setPrice(price);
                }
            } catch (NumberFormatException ignored) {
            }
        }

        System.out.print("Tồn kho mới (nhấn Enter để giữ nguyên): ");
        String stockStr = scanner.nextLine().trim();
        if (!stockStr.isEmpty()) {
            try {
                int stock = Integer.parseInt(stockStr);
                if (stock >= 0) {
                    p.setStock(stock);
                }
            } catch (NumberFormatException ignored) {
            }
        }

        productService.update(p);
        System.out.println(" >> Cập nhật thông tin thành công!");
    }

    // 4. Xóa sản phẩm
    public static void handleDeleteProduct() {
        System.out.println("=== XÓA SẢN PHẨM ===");
        long id = promptLong("Nhập ID sản phẩm cần xóa: ");
        try {
            boolean removed = productService.deleteById(id);
            if (removed) {
                System.out.printf(" >> Đã xóa thành công sản phẩm có ID = %d!%n", id);
            }
        } catch (ProductNotFoundException e) {
            System.out.println(" >> Thất bại: " + e.getMessage());
        }
    }

    // 5. Tìm kiếm & Lọc (Stream API)
    public static void handleSearchProducts() {
        System.out.println("=== TÌM KIẾM & LỌC SẢN PHẨM (STREAM API) ===");
        System.out.println(" 1. Tìm kiếm theo tên sản phẩm");
        System.out.println(" 2. Lọc theo khoảng giá");
        System.out.println(" 3. Lọc theo danh mục sản phẩm");
        System.out.println(" 4. Sắp xếp danh sách theo giá tăng dần");
        System.out.println(" 5. Sắp xếp danh sách theo giá giảm dần");
        int subChoice = promptInt(" >> Chọn phương thức tìm kiếm (1 - 5): ", 1, 5);

        List<Product> results = switch (subChoice) {
            case 1 -> {
                String keyword = promptString("Nhập từ khóa cần tìm: ").toLowerCase();
                yield productService.getAll().stream()
                        .filter(p -> p.getTitle() != null && p.getTitle().toLowerCase().contains(keyword))
                        .collect(Collectors.toList());
            }
            case 2 -> {
                double min = promptDouble("Nhập giá tối thiểu: ", 0.0);
                double max = promptDouble("Nhập giá tối đa: ", min);
                yield productService.getAll().stream()
                        .filter(p -> p.getPrice() >= min && p.getPrice() <= max)
                        .collect(Collectors.toList());
            }
            case 3 -> {
                String cat = promptString("Nhập tên danh mục: ");
                yield productService.getAll().stream()
                        .filter(p -> p.getCategory() != null && p.getCategory().equalsIgnoreCase(cat))
                        .collect(Collectors.toList());
            }
            case 4 -> productService.getAll().stream()
                    .sorted(Comparator.comparingLong(Product::getPrice))
                    .collect(Collectors.toList());
            case 5 -> productService.getAll().stream()
                    .sorted(Comparator.comparingLong(Product::getPrice).reversed())
                    .collect(Collectors.toList());
            default -> List.of();
        };

        System.out.println("\n >> KẾT QUẢ TÌM KIẾM:");
        printTable(results);
    }

    // 6. Thêm vào giỏ hàng
    public static void handleAddToCart() {
        System.out.println("=== THÊM SẢN PHẨM VÀO GIỎ HÀNG ===");
        long id = promptLong("Nhập ID sản phẩm muốn mua: ");
        Optional<Product> opt = productService.findById(id);

        if (opt.isEmpty()) {
            System.out.printf(" >> Lỗi: Không tìm thấy sản phẩm có ID = %d!%n", id);
            return;
        }

        Product product = opt.get();
        if (product.getStock() <= 0) {
            System.out.println(" >> Rất tiếc, sản phẩm này hiện đã hết hàng trong kho!");
            return;
        }

        int quantity = promptInt(String.format("Nhập số lượng muốn mua (còn %d sản phẩm): ", product.getStock()), 1, product.getStock());

        // Kiểm tra xem sản phẩm đã có trong giỏ chưa
        Optional<CartItem> existingItem = cart.stream()
                .filter(item -> item.getProduct().getId().equals(id))
                .findFirst();

        if (existingItem.isPresent()) {
            int currentQty = existingItem.get().getQuantity();
            if (currentQty + quantity > product.getStock()) {
                System.out.printf(" >> Lỗi: Tổng số lượng trong giỏ (%d) vượt quá tồn kho (%d)!%n", (currentQty + quantity), product.getStock());
                return;
            }
            existingItem.get().setQuantity(currentQty + quantity);
        } else {
            cart.add(new CartItem(product, quantity));
        }

        System.out.printf(" >> Đã thêm %d x '%s' vào giỏ hàng thành công!%n", quantity, product.getTitle());
    }

    // 7. Xem giỏ hàng & Đặt hàng
    public static void handleViewCartAndCheckout() {
        System.out.println("=== THÔNG TIN GIỎ HÀNG & THANH TOÁN ===");
        if (cart.isEmpty()) {
            System.out.println(" >> Giỏ hàng của bạn đang trống! Hãy chọn mục 6 để thêm sản phẩm.");
            return;
        }

        System.out.println("+------+--------------------------------+------------+----------+----------------+");
        System.out.printf("| %-4s | %-30s | %-10s | %-8s | %-14s |%n", "STT", "Tên Sản Phẩm", "Đơn Giá", "Số Lượng", "Thành Tiền");
        System.out.println("+------+--------------------------------+------------+----------+----------------+");
        int index = 1;
        long subtotal = 0;
        for (CartItem item : cart) {
            long itemTotal = item.getSubtotal();
            subtotal += itemTotal;
            String title = item.getProduct().getTitle().length() > 30 ? item.getProduct().getTitle().substring(0, 27) + "..." : item.getProduct().getTitle();
            System.out.printf("| %-4d | %-30s | %,10d | %-8d | %,14d |%n",
                    index++, title, item.getProduct().getDiscountedPrice(), item.getQuantity(), itemTotal);
        }
        System.out.println("+------+--------------------------------+------------+----------+----------------+");

        long vat = Math.round(subtotal * 0.08);
        long grandTotal = subtotal + vat;
        System.out.printf(" >> Tiền hàng tạm tính : %,15d VND%n", subtotal);
        System.out.printf(" >> Thuế VAT (8%%)      : %,15d VND%n", vat);
        System.out.printf(" >> TỔNG TIỀN THANH TOÁN: %,15d VND%n%n", grandTotal);

        System.out.print("Bạn có muốn tiến hành thanh toán và đặt hàng ngay? (y/n): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println(" >> Đã tạm dừng đặt hàng.");
            return;
        }

        System.out.println("\n--- CHỌN PHƯƠNG THỨC THANH TOÁN (OOP POLYMORPHISM) ---");
        System.out.println(" 1. Chuyển khoản ngân hàng (Banking)");
        System.out.println(" 2. Thanh toán khi nhận hàng (COD)");
        int payChoice = promptInt(" >> Chọn phương thức (1 hoặc 2): ", 1, 2);

        PaymentProcessor processor = (payChoice == 1)
                ? new BankingPayment("0988776655", "Vietcombank")
                : new CodPayment();

        try {
            // Thực hiện nghiệp vụ checkout qua CartService
            CartItem[] cartArray = cart.toArray(new CartItem[0]);
            String receipt = cartService.checkout(currentUser, cartArray, 0.08, processor);

            System.out.println("\n" + receipt);
            System.out.println(" >> [Thành công] Đơn hàng đã được xác nhận và tồn kho đã được cập nhật!");

            // Xóa sạch giỏ hàng sau khi đặt thành công
            cart.clear();
        } catch (Exception e) {
            System.out.println(" >> Lỗi đặt hàng: " + e.getMessage());
        }
    }

    // Tiện ích hiển thị bảng sản phẩm
    public static void printTable(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println(" >> Không có sản phẩm nào thỏa mãn!");
            return;
        }
        String line = "+------+--------------------------------+------------+----------+----------------+";
        System.out.println(line);
        System.out.printf("| %-4s | %-30s | %-10s | %-8s | %-14s |%n", "ID", "Tên Sản Phẩm", "Giá (VND)", "Tồn Kho", "Danh Mục");
        System.out.println(line);
        for (Product p : products) {
            String title = p.getTitle().length() > 30 ? p.getTitle().substring(0, 27) + "..." : p.getTitle();
            System.out.printf("| %-4d | %-30s | %,10d | %-8d | %-14s |%n",
                    p.getId(), title, p.getPrice(), p.getStock(), p.getCategory());
        }
        System.out.println(line);
        System.out.printf(" >> Tổng số lượng hiển thị: %d sản phẩm.%n", products.size());
    }

    // Getters phục vụ Unit Test
    public static ProductService getProductService() {
        return productService;
    }

    public static List<CartItem> getCart() {
        return cart;
    }

    public static CartService getCartService() {
        return cartService;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    // Các hàm nhập liệu an toàn
    private static int promptInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.printf(" >> Lỗi: Số phải trong khoảng [%d - %d]. Vui lòng nhập lại!%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println(" >> Lỗi: Vui lòng nhập số nguyên hợp lệ!");
            }
        }
    }

    private static long promptLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(" >> Lỗi: Vui lòng nhập số ID hợp lệ!");
            }
        }
    }

    private static double promptDouble(String prompt, double min) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(scanner.nextLine().trim());
                if (val >= min) return val;
                System.out.printf(" >> Lỗi: Giá trị phải >= %,.0f. Vui lòng nhập lại!%n", min);
            } catch (NumberFormatException e) {
                System.out.println(" >> Lỗi: Vui lòng nhập số thực hợp lệ!");
            }
        }
    }

    private static String promptString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = scanner.nextLine().trim();
            if (!val.isEmpty()) return val;
            System.out.println(" >> Lỗi: Không được bỏ trống!");
        }
    }
}
