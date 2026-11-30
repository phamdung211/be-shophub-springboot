package com.shophub.practice;

import com.shophub.ShopHubCliApp;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BÀI THỰC HÀNH NGÀY 6: ỨNG DỤNG SHOPHUB CLI & TỔNG KẾT JAVA CỐT LÕI
 *
 * Kiểm thử tự động và minh họa 7 chức năng nghiệp vụ cốt lõi:
 * 1. Xem danh sách sản phẩm (Bảng Console)
 * 2. Thêm mới sản phẩm (Validation dữ liệu)
 * 3. Cập nhật sản phẩm theo ID
 * 4. Xóa sản phẩm theo ID & xử lý ngoại lệ ProductNotFoundException
 * 5. Tìm kiếm & Lọc nâng cao bằng Stream API
 * 6. Quản lý giỏ hàng & kiểm tra tồn kho
 * 7. Xem giỏ hàng, tính thuế VAT 8% & Thanh toán Đa hình (Banking / COD)
 */
public class Day06Practice {

    private ProductService productService;
    private CartService cartService;
    private User testUser;

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("  BÀI THỰC HÀNH NGÀY 6: SHOPHUB CLI & TỔNG KẾT JAVA CỐT LÕI (7 TÍNH NĂNG) ");
        System.out.println("======================================================================");

        ProductService service = new ProductService();
        service.loadFromCsv("data/products.csv");
        CartService cart = new CartService();
        User user = new User(1L, "Thực tập sinh", "VNPT", "intern@vnpt.vn", "intern_vnpt", Role.CUSTOMER);

        // Chức năng 1: Hiển thị bảng sản phẩm
        System.out.println("\n--- [Chức Năng 1] Xem Danh Sách Sản Phẩm Nạp Từ CSV ---");
        ShopHubCliApp.printTable(service.getAll());

        // Chức năng 2: Thêm mới sản phẩm
        System.out.println("--- [Chức Năng 2] Thêm Mới Sản Phẩm Hợp Lệ ---");
        Product pNew = new Product(99L, "Bàn phím cơ Akko 3084B", 1_450_000L, 20, "Phụ kiện");
        service.add(pNew);
        System.out.println(" >> Đã thêm: " + pNew.getSummary());

        // Chức năng 3: Cập nhật thông tin
        System.out.println("\n--- [Chức Năng 3] Cập Nhật Thông Tin Sản Phẩm ID 99 ---");
        pNew.setPrice(1_390_000L);
        pNew.setStock(18);
        System.out.println(" >> Sau cập nhật: " + pNew.getSummary());

        // Chức năng 4: Xóa sản phẩm & Bẫy lỗi ngoại lệ
        System.out.println("\n--- [Chức Năng 4] Xóa Sản Phẩm & Kiểm Thử Ngoại Lệ ---");
        service.deleteById(99L);
        System.out.println(" >> Xóa thành công sản phẩm ID 99!");
        try {
            service.deleteById(9999L);
        } catch (ProductNotFoundException ex) {
            System.out.println(" >> Bắt ngoại lệ đúng chuẩn khi xóa ID không tồn tại: " + ex.getMessage());
        }

        // Chức năng 5: Tìm kiếm & Lọc Stream API
        System.out.println("\n--- [Chức Năng 5] Tìm Kiếm & Lọc Nâng Cao Với Stream API ---");
        System.out.println("1. Tìm kiếm tên có chứa 'Apple':");
        List<Product> appleList = service.getAll().stream()
                .filter(p -> p.getTitle().toLowerCase().contains("apple") || (p.getBrand() != null && p.getBrand().equalsIgnoreCase("apple")))
                .toList();
        appleList.forEach(p -> System.out.println("   - " + p.getTitle() + " | " + p.getPrice() + " đ"));

        System.out.println("2. Lọc sản phẩm có giá từ 2,000,000 đến 10,000,000 đ:");
        List<Product> midRange = service.getAll().stream()
                .filter(p -> p.getPrice() >= 2_000_000L && p.getPrice() <= 10_000_000L)
                .sorted(Comparator.comparingLong(Product::getPrice))
                .toList();
        midRange.forEach(p -> System.out.printf("   - %s: %,d đ%n", p.getTitle(), p.getPrice()));

        // Chức năng 6: Thêm vào giỏ hàng
        System.out.println("\n--- [Chức Năng 6] Thêm Vào Giỏ Hàng & Kiểm Tra Tồn Kho ---");
        Product p1 = service.getById(1L); // iPhone 15 Pro Max
        CartItem item1 = new CartItem(p1, 2);
        System.out.println(" >> Thêm 2 chiếc '" + p1.getTitle() + "' vào giỏ hàng. Tồn kho gốc: " + p1.getStock());

        // Chức năng 7: Tính tiền, VAT & Thanh toán Đa hình (Polymorphism)
        System.out.println("\n--- [Chức Năng 7] Xem Giỏ Hàng, Tính Thuế VAT & Thanh Toán Đa Hình ---");
        CartItem[] items = { item1 };
        long subtotal = cart.calculateSubtotal(items);
        long grandTotal = cart.calculateTotalWithVat(items, 0.08);
        System.out.printf(" >> Tạm tính: %,d đ | VAT 8%%: %,d đ | Tổng thanh toán: %,d đ%n",
                subtotal, (grandTotal - subtotal), grandTotal);

        PaymentProcessor banking = new BankingPayment("0988776655", "Vietcombank");
        String receipt = cart.checkout(user, items, 0.08, banking);
        System.out.println("\n" + receipt);
        System.out.println(" >> Tồn kho iPhone 15 sau khi trừ thanh toán: " + p1.getStock());

        System.out.println("\n======================================================================");
        System.out.println("               HOÀN THÀNH TOÀN BỘ 7 TÍNH NĂNG NGÀY 6!                 ");
        System.out.println("======================================================================");
    }

    @BeforeEach
    void setUp() {
        productService = new ProductService();
        productService.loadFromCsv("data/products.csv");
        cartService = new CartService();
        testUser = new User(1L, "Thực tập sinh", "VNPT", "intern@vnpt.vn", "intern_vnpt", Role.CUSTOMER);
    }

    @Test
    @DisplayName("Chức năng 1: Nạp CSV và hiển thị đầy đủ danh sách sản phẩm")
    void testFeature1_LoadAndList() {
        assertTrue(productService.count() >= 8, "Phải nạp ít nhất 8 sản phẩm từ file CSV");
        Product p1 = productService.getById(1L);
        assertNotNull(p1);
        assertEquals("iPhone 15 Pro Max 256GB", p1.getTitle());
    }

    @Test
    @DisplayName("Chức năng 2: Thêm mới sản phẩm có validation")
    void testFeature2_AddProduct() {
        int initialCount = productService.count();
        Product newProduct = new Product(101L, "Màn hình Dell UltraSharp 27", 12_500_000L, 5, "Màn hình");
        productService.add(newProduct);

        assertEquals(initialCount + 1, productService.count());
        assertEquals("Màn hình Dell UltraSharp 27", productService.getById(101L).getTitle());

        // Kiểm tra không cho trùng ID
        assertThrows(IllegalArgumentException.class, () -> productService.add(newProduct));
    }

    @Test
    @DisplayName("Chức năng 3: Cập nhật thông tin sản phẩm")
    void testFeature3_UpdateProduct() {
        Product p = productService.getById(2L);
        assertNotNull(p);

        p.setPrice(25_000_000L);
        p.setStock(40);

        Product updated = productService.getById(2L);
        assertEquals(25_000_000L, updated.getPrice());
        assertEquals(40, updated.getStock());
    }

    @Test
    @DisplayName("Chức năng 4: Xóa sản phẩm và ném ngoại lệ ProductNotFoundException")
    void testFeature4_DeleteProductAndException() {
        // Thêm sản phẩm tạm để xóa
        Product temp = new Product(999L, "Sản phẩm tạm", 100_000L, 1, "Khác");
        productService.add(temp);
        assertTrue(productService.findById(999L).isPresent());

        // Xóa thành công
        assertTrue(productService.deleteById(999L));
        assertFalse(productService.findById(999L).isPresent());

        // Xóa ID không tồn tại -> Bắt buộc ném ProductNotFoundException
        ProductNotFoundException ex = assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteById(9999L)
        );
        assertEquals(9999L, ex.getProductId());
    }

    @Test
    @DisplayName("Chức năng 5: Tìm kiếm & Lọc nâng cao bằng Stream API")
    void testFeature5_StreamApiSearchAndFilter() {
        // 1. Tìm theo từ khóa
        List<Product> searchResults = productService.getAll().stream()
                .filter(p -> p.getTitle().toLowerCase().contains("sony"))
                .collect(Collectors.toList());
        assertEquals(1, searchResults.size());

        // 2. Lọc theo khoảng giá: 2,000,000 -> 8,000,000 (Sony 7.49tr, Logitech 2.19tr, Marshall 3.89tr, Keychron 2.15tr)
        List<Product> priceRange = productService.getAll().stream()
                .filter(p -> p.getPrice() >= 2_000_000L && p.getPrice() <= 8_000_000L)
                .collect(Collectors.toList());
        assertEquals(4, priceRange.size());

        // 3. Sắp xếp giá tăng dần
        List<Product> sortedAsc = productService.getAll().stream()
                .sorted(Comparator.comparingLong(Product::getPrice))
                .collect(Collectors.toList());
        assertTrue(sortedAsc.get(0).getPrice() <= sortedAsc.get(sortedAsc.size() - 1).getPrice());
    }

    @Test
    @DisplayName("Chức năng 6: Thêm vào giỏ hàng và kiểm soát tồn kho")
    void testFeature6_AddToCartAndStockValidation() {
        Product p = productService.getById(5L); // Chuột Logitech tồn 50
        assertNotNull(p);

        CartItem validItem = new CartItem(p, 5);
        assertEquals(5, validItem.getQuantity());

        // Cố tình đặt hàng số lượng lớn hơn tồn kho khi checkout -> Bị IllegalStateException
        CartItem overflowItem = new CartItem(p, 100);
        CartItem[] cart = { overflowItem };
        PaymentProcessor cod = new CodPayment();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> cartService.checkout(testUser, cart, 0.08, cod)
        );
        assertTrue(ex.getMessage().contains("chỉ còn"));
    }

    @Test
    @DisplayName("Chức năng 7: Tính VAT 8% và Thanh toán Đa hình (Banking & COD)")
    void testFeature7_CheckoutAndPolymorphicPayment() {
        Product p1 = productService.getById(1L); // Giá gốc 29.99tr, giảm 5% -> 28,490,500 đ, tồn 45
        int initialStock = p1.getStock();

        CartItem item = new CartItem(p1, 1);
        CartItem[] items = { item };

        // Kiểm tra tính VAT 8%
        long subtotal = cartService.calculateSubtotal(items);
        assertEquals(p1.getDiscountedPrice(), subtotal);
        long expectedTotal = Math.round(subtotal * 1.08);
        assertEquals(expectedTotal, cartService.calculateTotalWithVat(items, 0.08));

        // Thanh toán bằng Banking (Đa hình)
        PaymentProcessor banking = new BankingPayment("0988776655", "Vietcombank");
        String receipt = cartService.checkout(testUser, items, 0.08, banking);

        assertNotNull(receipt);
        assertTrue(receipt.contains("Đơn hàng của"));
        assertTrue(receipt.toUpperCase().contains("VIETCOMBANK"));

        // Kiểm tra tồn kho đã bị trừ 1 sản phẩm
        assertEquals(initialStock - 1, p1.getStock(), "Tồn kho phải giảm 1 sau khi checkout thành công");
    }
}
