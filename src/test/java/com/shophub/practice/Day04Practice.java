package com.shophub.practice;

import com.shophub.dao.ProductDao;
import com.shophub.model.BaseEntity;
import com.shophub.model.CartItem;
import com.shophub.model.OrderStatus;
import com.shophub.model.Product;
import com.shophub.model.Role;
import com.shophub.model.User;
import com.shophub.service.BankingPayment;
import com.shophub.service.CartService;
import com.shophub.service.CodPayment;
import com.shophub.service.PaymentProcessor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BÀI THỰC HÀNH NGÀY 4: CLASS, OBJECT, 4 TÍNH CHẤT OOP, ENUM & PACKAGE SHOPHUB
 *
 * Mục tiêu:
 * 1. Thực hành Class vs Object, Constructor Overloading, this, static, final, toString().
 * 2. Vận dụng 4 tính chất OOP: Encapsulation, Inheritance (BaseEntity), Polymorphism (@Override), Abstraction.
 * 3. Sử dụng Enum (OrderStatus, Role) an toàn kiểu thay cho chuỗi rời rạc.
 * 4. Tổ chức code theo mô hình phân tầng package: model, dao, service.
 */
public class Day04Practice {

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("     BÀI THỰC HÀNH NGÀY 4: OOP, ENUM & KIẾN TRÚC PACKAGE (SHOPHUB)    ");
        System.out.println("======================================================================");

        runSnippet1_ClassObjectAndEncapsulation();
        runSnippet2_InheritanceAndPolymorphism();
        runSnippet3_EnumAndPackageWorkflow();

        System.out.println("\n======================================================================");
        System.out.println("               HOÀN THÀNH TOÀN BỘ BÀI THỰC HÀNH NGÀY 4!               ");
        System.out.println("======================================================================");
    }

    private static void runSnippet1_ClassObjectAndEncapsulation() {
        System.out.println("\n--- [Snippet 1] Class, Object, Constructor, final & Encapsulation ---");

        Product keyboard = new Product(10L, "Bàn phím cơ Akko", 1_500_000L, 10.0, 5, "Điện tử");
        System.out.println("1. In đối tượng qua toString(): " + keyboard);
        System.out.println("2. Giá sau giảm 10%: " + keyboard.getDiscountedPrice() + " đ");

        keyboard.decreaseStock(2);
        System.out.println("3. Sau khi xuất kho 2 chiếc, tồn kho còn: " + keyboard.getStock());

        try {
            keyboard.setPrice(-50_000L);
        } catch (IllegalArgumentException ex) {
            System.out.println("4. Encapsulation chặn giá âm thành công: " + ex.getMessage());
        }
    }

    private static void runSnippet2_InheritanceAndPolymorphism() {
        System.out.println("\n--- [Snippet 2] Inheritance (BaseEntity), Polymorphism & Abstraction ---");

        // Upcasting: Mảng kiểu lớp cha BaseEntity chứa cả Product và User
        BaseEntity[] entities = {
                new Product(1L, "Áo khoác Hoodie", 400_000L, 25.0, 12, "Thời trang"),
                new User(100L, "Minh", "Nguyễn", "minh.nguyen@shophub.vn", "minhdev", Role.CUSTOMER)
        };

        System.out.println("1. Duyệt mảng đa hình BaseEntity[] gọi getSummary():");
        for (BaseEntity entity : entities) {
            System.out.println("   -> " + entity.getSummary());
        }

        // Runtime Polymorphism qua Interface PaymentProcessor
        PaymentProcessor cod = new CodPayment();
        PaymentProcessor banking = new BankingPayment("VCB");
        System.out.println("2. Thanh toán đa hình:");
        System.out.println("   -> " + cod.pay(300_000L));
        System.out.println("   -> " + banking.pay(300_000L));
    }

    private static void runSnippet3_EnumAndPackageWorkflow() {
        System.out.println("\n--- [Snippet 3] Enum (OrderStatus, Role) & Luồng DAO -> Service ---");

        ProductDao productDao = new ProductDao();
        CartService cartService = new CartService();

        System.out.println("1. Danh sách sản phẩm còn hàng từ ProductDao:");
        for (Product p : productDao.findInStock()) {
            System.out.println("   " + p.getSummary());
        }

        User customer = new User(201L, "An", "Trần", "an.tran@shophub.vn", "antran", Role.CUSTOMER);
        Product shirt = productDao.findById(1L);
        Product thermos = productDao.findById(4L);

        CartItem[] cart = {
                new CartItem(shirt, 2),
                new CartItem(thermos) // Dùng constructor 1 tham số (mặc định quantity = 1)
        };

        String receipt = cartService.checkout(customer, cart, CartService.DEFAULT_VAT_RATE, new BankingPayment("MB"));
        System.out.println("2. Kết quả checkout qua CartService:");
        System.out.println("   " + receipt);

        OrderStatus current = OrderStatus.PENDING;
        System.out.println("3. Kiểm tra Enum OrderStatus:");
        System.out.println("   PENDING có hủy được không? " + current.canCancel());
        System.out.println("   PENDING -> CONFIRMED hợp lệ? " + current.canTransitionTo(OrderStatus.CONFIRMED));
        System.out.println("   PENDING -> DELIVERED hợp lệ? " + current.canTransitionTo(OrderStatus.DELIVERED));
    }

    // =========================================================================
    // BỘ KIỂM THỬ TỰ ĐỘNG JUNIT 5
    // =========================================================================

    @Test
    @DisplayName("Kiểm thử Encapsulation và nghiệp vụ của Product")
    void testProductEncapsulationAndBusinessLogic() {
        Product product = new Product(1L, "Chuột Logitech", 500_000L, 20.0, 10, "Điện tử");

        assertEquals(400_000L, product.getDiscountedPrice());
        assertTrue(product.isInStock());
        assertNotNull(product.getCreatedAt());

        product.decreaseStock(4);
        assertEquals(6, product.getStock());

        product.increaseStock(2);
        assertEquals(8, product.getStock());

        assertThrows(IllegalArgumentException.class, () -> product.setPrice(-1L));
        assertThrows(IllegalArgumentException.class, () -> product.setDiscountPercentage(120.0));
        assertThrows(IllegalStateException.class, () -> product.decreaseStock(20));
    }

    @Test
    @DisplayName("Kiểm thử Inheritance và Polymorphism trên BaseEntity")
    void testInheritanceAndPolymorphism() {
        BaseEntity productEntity = new Product(1L, "Màn hình Dell", 4_000_000L, 10.0, 3, "Điện tử");
        BaseEntity userEntity = new User(2L, "Linh", "Phạm", "linh@shophub.vn", "linhadmin", Role.ADMIN);

        assertTrue(productEntity.getSummary().contains("[Product #1]"));
        assertTrue(userEntity.getSummary().contains("[User #2]"));
        assertTrue(userEntity.getSummary().contains("Quản trị viên"));
    }

    @Test
    @DisplayName("Kiểm thử CartItem (Composition) và User")
    void testCartItemAndUser() {
        Product p = new Product(1L, "Tai nghe", 1_000_000L, 15.0, 5, "Điện tử");
        CartItem item = new CartItem(p, 2); // 850_000 * 2 = 1_700_000

        assertEquals(1_700_000L, item.getSubtotal());
        assertThrows(IllegalArgumentException.class, () -> new CartItem(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new CartItem(p, 0));

        User user = new User(10L, "Huy", "Lê", "huy@shophub.vn", "huyle", Role.CUSTOMER);
        assertEquals("Huy Lê", user.getFullName());
        assertFalse(user.getRole().isAdmin());
        assertThrows(IllegalArgumentException.class, () -> user.setEmail("invalid-email"));
    }

    @Test
    @DisplayName("Kiểm thử chuyển trạng thái Enum OrderStatus")
    void testOrderStatusTransitions() {
        assertTrue(OrderStatus.PENDING.canCancel());
        assertTrue(OrderStatus.CONFIRMED.canCancel());
        assertFalse(OrderStatus.SHIPPED.canCancel());

        assertTrue(OrderStatus.PENDING.canTransitionTo(OrderStatus.CONFIRMED));
        assertTrue(OrderStatus.PENDING.canTransitionTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.PENDING.canTransitionTo(OrderStatus.DELIVERED));
        assertFalse(OrderStatus.DELIVERED.canTransitionTo(OrderStatus.CANCELLED));
    }

    @Test
    @DisplayName("Kiểm thử ProductDao và CartService với đa hình PaymentProcessor")
    void testProductDaoAndCartServiceCheckout() {
        ProductDao dao = new ProductDao();
        Product[] all = dao.findAll();
        Product[] inStock = dao.findInStock();

        assertEquals(4, all.length);
        assertEquals(3, inStock.length); // Sản phẩm id=3 có stock=0

        Product newProduct = new Product(5L, "Lót chuột XL", 150_000L, 0.0, 20, "Phụ kiện");
        dao.save(newProduct);
        assertEquals(5, dao.findAll().length);
        assertNotNull(dao.findById(5L));

        CartService cartService = new CartService();
        User customer = new User(1L, "Nam", "Đỗ", "nam@shophub.vn", "namdo", Role.CUSTOMER);
        Product shirt = dao.findById(1L); // Giá 200k giảm 10% = 180k, stock = 25
        int initialStock = shirt.getStock();

        CartItem[] items = { new CartItem(shirt, 2) }; // Subtotal = 360_000
        assertEquals(360_000L, cartService.calculateSubtotal(items));
        assertEquals(388_800L, cartService.calculateTotalWithVat(items, 0.08));

        String receipt = cartService.checkout(customer, items, 0.08, new CodPayment());
        assertTrue(receipt.contains("COD"));
        assertTrue(receipt.contains("PENDING"));
        assertEquals(initialStock - 2, shirt.getStock());

        // Nếu đặt vượt tồn kho, không được trừ kho
        int stockBeforeFail = shirt.getStock();
        CartItem[] tooMany = { new CartItem(shirt, 999) };
        assertThrows(IllegalStateException.class,
                () -> cartService.checkout(customer, tooMany, 0.08, new BankingPayment("TPB")));
        assertEquals(stockBeforeFail, shirt.getStock());
    }
}
