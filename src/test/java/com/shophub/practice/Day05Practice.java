package com.shophub.practice;

import com.shophub.exception.ProductNotFoundException;
import com.shophub.model.ApiResponse;
import com.shophub.model.Product;
import com.shophub.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BÀI THỰC HÀNH NGÀY 5: COLLECTION, GENERICS, STREAM API, EXCEPTION & CSV I/O
 *
 * Mục tiêu:
 * 1. Làm chủ Java Generics qua lớp chuẩn hóa ApiResponse<T>.
 * 2. Sử dụng List<Product>, HashMap<Long, Product> thay thế hoàn toàn mảng tĩnh.
 * 3. Ứng dụng Stream API (filter, map, sorted, collect, groupingBy, sum) trong ProductService.
 * 4. Xử lý ngoại lệ với custom ProductNotFoundException và Optional<Product>.
 * 5. Đọc file CSV bằng try-with-resources & BufferedReader, chống sập khi dữ liệu lỗi.
 */
public class Day05Practice {

    private ProductService productService;

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("  BÀI THỰC HÀNH NGÀY 5: COLLECTION, GENERICS, STREAM, EXCEPTION & CSV ");
        System.out.println("======================================================================");

        runSnippet1_GenericApiResponse();
        runSnippet2_ExceptionAndOptional();
        runSnippet3_CsvLoadingAndResilience();
        runSnippet4_StreamApiBusinessQueries();
        runSnippet5_MapAndGrouping();

        System.out.println("\n======================================================================");
        System.out.println("               HOÀN THÀNH TOÀN BỘ BÀI THỰC HÀNH NGÀY 5!               ");
        System.out.println("======================================================================");
    }

    @BeforeEach
    void setUp() {
        productService = new ProductService();
        productService.loadFromCsv("data/products.csv");
    }

    // =========================================================================
    // SNIPPET 1: Generics & Chuẩn hóa API Response
    // =========================================================================
    private static void runSnippet1_GenericApiResponse() {
        System.out.println("\n--- [Snippet 1] Generics & ApiResponse<T> ---");

        Product sample = new Product(1L, "iPhone 15 Pro Max", 29_990_000L, 5.0, 45, "Điện thoại");

        // ApiResponse chứa 1 đối tượng đơn lẻ
        ApiResponse<Product> singleResponse = ApiResponse.success(sample);
        System.out.println("1. Single Response (JSON Payload format):");
        System.out.println("   -> Status: " + singleResponse.getStatus());
        System.out.println("   -> Message: " + singleResponse.getMessage());
        System.out.println("   -> Data: " + singleResponse.getData().getTitle());
        System.out.println("   -> Description: " + singleResponse.getDescription());

        // ApiResponse thông báo lỗi
        ApiResponse<Product> errorResponse = ApiResponse.error(
                "error.PRODUCT.notFound",
                "Không tìm thấy sản phẩm yêu cầu");
        System.out.println("2. Error Response:");
        System.out.println("   -> Status: " + errorResponse.getStatus()
                + " | Msg: " + errorResponse.getMessage()
                + " | Desc: " + errorResponse.getDescription());
    }

    // =========================================================================
    // SNIPPET 2: Exception Handling (ProductNotFoundException) & Optional
    // =========================================================================
    private static void runSnippet2_ExceptionAndOptional() {
        System.out.println("\n--- [Snippet 2] Exception Handling & Optional<T> ---");

        ProductService service = new ProductService();
        service.add(new Product(10L, "Chuột Dareu EM901", 450_000L, 10.0, 15, "Phụ kiện"));

        // Tìm thấy với Optional
        Optional<Product> optFound = service.findById(10L);
        System.out.println("1. Tìm ID 10 có tồn tại? " + optFound.isPresent());
        optFound.ifPresent(p -> System.out.println("   -> Tên sản phẩm: " + p.getTitle()));

        // Không tìm thấy & Ném Custom Exception
        System.out.println("2. Thử tìm kiếm ID không tồn tại (999L):");
        try {
            Product notFound = service.getById(999L);
        } catch (ProductNotFoundException ex) {
            System.out.println("   -> Bắt thành công ProductNotFoundException: " + ex.getMessage());
            System.out.println("   -> Mã sản phẩm gây lỗi: " + ex.getProductId());
        }
    }

    // =========================================================================
    // SNIPPET 3: Đọc file CSV bằng try-with-resources và kiểm thử file lỗi
    // =========================================================================
    private static void runSnippet3_CsvLoadingAndResilience() {
        System.out.println("\n--- [Snippet 3] Đọc File CSV & Khả năng chống sập (Fault Tolerance) ---");

        ProductService service = new ProductService();

        // 1. Nạp file chuẩn data/products.csv
        int loaded = service.loadFromCsv("data/products.csv");
        System.out.println("1. Nạp thành công " + loaded + " sản phẩm từ file CSV chuẩn data/products.csv");

        // 2. Nạp file lỗi data/products_corrupt.csv (thiếu cột, giá sai định dạng)
        System.out.println("2. Thử nghiệm đọc file lỗi data/products_corrupt.csv (chứa dòng thiếu cột và chữ cái trong ô giá):");
        ProductService corruptTestService = new ProductService();
        int corruptLoaded = corruptTestService.loadFromCsv("data/products_corrupt.csv");
        System.out.printf("   -> Kết quả: Không hề bị crash! Đã nạp thành công %d bản ghi hợp lệ.%n", corruptLoaded);
    }

    // =========================================================================
    // SNIPPET 4: Stream API (filter, search, sorted, reduce)
    // =========================================================================
    private static void runSnippet4_StreamApiBusinessQueries() {
        System.out.println("\n--- [Snippet 4] Truy Vấn Nghiệp Vụ Nâng Cao Bằng Stream API ---");

        ProductService service = new ProductService();
        service.loadFromCsv("data/products.csv");

        // 1. Lọc theo danh mục
        System.out.println("1. Sản phẩm thuộc danh mục 'Điện thoại':");
        List<Product> phones = service.filterByCategory("Điện thoại");
        phones.forEach(p -> System.out.println("   - " + p.getTitle() + " | " + p.getPrice() + " đ"));

        // 2. Tìm kiếm theo từ khóa
        System.out.println("2. Tìm kiếm với từ khóa 'Apple':");
        List<Product> appleItems = service.search("Apple");
        appleItems.forEach(p -> System.out.println("   - " + p.getTitle()));

        // 3. Top 3 sản phẩm đắt nhất
        System.out.println("3. Top 3 sản phẩm giá cao nhất kho:");
        List<Product> top3 = service.getTopMostExpensive(3);
        top3.forEach(p -> System.out.printf("   - %s: %,d đ%n", p.getTitle(), p.getPrice()));

        // 4. Tổng giá trị tồn kho
        double totalVal = service.calculateTotalInventoryValue();
        System.out.printf("4. Tổng giá trị toàn bộ kho hàng: %,.0f VNĐ%n", totalVal);
    }

    // =========================================================================
    // SNIPPET 5: HashMap tra cứu O(1) và Gom nhóm groupingBy
    // =========================================================================
    private static void runSnippet5_MapAndGrouping() {
        System.out.println("\n--- [Snippet 5] HashMap tra cứu O(1) & Stream groupingBy ---");

        ProductService service = new ProductService();
        service.loadFromCsv("data/products.csv");

        // Gom nhóm theo Category
        System.out.println("1. Phân loại sản phẩm theo danh mục (Map<String, List<Product>>):");
        Map<String, List<Product>> grouped = service.groupByCategory();
        grouped.forEach((cat, list) -> System.out.println("   [" + cat + "]: " + list.size() + " sản phẩm"));

        // HashMap tra cứu O(1)
        System.out.println("2. Tra cứu tức thời qua Map<Long, Product>:");
        Map<Long, Product> map = service.getProductMapById();
        Product p3 = map.get(3L);
        System.out.println("   Tra cứu ID 3: " + (p3 != null ? p3.getTitle() : "Không tìm thấy"));
    }

    // =========================================================================
    // JUNIT 5 TESTS
    // =========================================================================

    @Test
    @DisplayName("Kiểm tra ApiResponse<T> Generic chuẩn hóa phản hồi")
    void testApiResponseGeneric() {
        Product sample = new Product(100L, "Chuột Gaming", 500_000L, 0.0, 10, "Phụ kiện");
        ApiResponse<Product> response = ApiResponse.success(sample);

        assertEquals(ApiResponse.STATUS_SUCCESS, response.getStatus());
        assertNull(response.getMessage());
        assertEquals(sample, response.getData());
        assertNull(response.getDescription());

        ApiResponse<Void> err = ApiResponse.error(
                "error.INTEGRATE.subscriptionIsNotFound",
                "Thông tin Gói tích hợp chưa chính xác");
        assertEquals(ApiResponse.STATUS_ERROR, err.getStatus());
        assertEquals("error.INTEGRATE.subscriptionIsNotFound", err.getMessage());
        assertNull(err.getData());
        assertEquals("Thông tin Gói tích hợp chưa chính xác", err.getDescription());

        ApiResponse<Void> sysErr = ApiResponse.error(504, "error.SYSTEM.timeout", "Hệ thống phản hồi chậm");
        assertEquals(504, sysErr.getStatus());
        assertNull(sysErr.getData());
    }

    @Test
    @DisplayName("Kiểm tra nạp 8 sản phẩm từ file products.csv")
    void testLoadFromCsvSuccess() {
        assertEquals(8, productService.count(), "Phải nạp đúng 8 sản phẩm từ file CSV");

        Product p1 = productService.getById(1L);
        assertNotNull(p1);
        assertEquals("iPhone 15 Pro Max 256GB", p1.getTitle());
        assertEquals(29_990_000L, p1.getPrice());
        assertEquals("Điện thoại", p1.getCategory());
    }

    @Test
    @DisplayName("Kiểm tra tính an toàn (Resilience) khi đọc file CSV bị lỗi dòng")
    void testLoadCorruptCsvDoesNotCrash() {
        ProductService testService = new ProductService();
        int loaded = testService.loadFromCsv("data/products_corrupt.csv");

        // File corrupt có 1 dòng hợp lệ id=1 và 1 dòng hợp lệ id=3 (dòng 2 lỗi format số, dòng header/empty/thiếu cột bị bỏ qua)
        assertEquals(2, loaded, "Chương trình không bị crash và nạp đúng 2 dòng hợp lệ");
        assertEquals(2, testService.count());
    }

    @Test
    @DisplayName("Kiểm tra Optional và ném ngoại lệ ProductNotFoundException")
    void testProductNotFoundException() {
        assertTrue(productService.findById(1L).isPresent());
        assertFalse(productService.findById(9999L).isPresent());

        ProductNotFoundException ex = assertThrows(
                ProductNotFoundException.class,
                () -> productService.getById(9999L)
        );
        assertEquals(9999L, ex.getProductId());
        assertTrue(ex.getMessage().contains("9999"));
    }

    @Test
    @DisplayName("Kiểm tra các hàm Stream: filter, search, inStock, topMostExpensive")
    void testStreamOperations() {
        // Lọc danh mục
        List<Product> phones = productService.filterByCategory("Điện thoại");
        assertEquals(2, phones.size());

        // Tìm kiếm từ khóa
        List<Product> searchResults = productService.search("Sony");
        assertEquals(1, searchResults.size());
        assertEquals("Tai nghe Sony WH-1000XM5", searchResults.get(0).getTitle());

        // Lọc còn hàng: Có 8 sản phẩm, trong đó sản phẩm ID 6 (Keychron) có stock = 0
        List<Product> inStock = productService.getInStock();
        assertEquals(7, inStock.size());
        assertFalse(inStock.stream().anyMatch(p -> p.getId().equals(6L)));

        // Top 2 sản phẩm đắt nhất: MacBook (39.99tr) và iPhone (29.99tr)
        List<Product> top2 = productService.getTopMostExpensive(2);
        assertEquals(2, top2.size());
        assertEquals(39_990_000L, top2.get(0).getPrice());
        assertEquals(29_990_000L, top2.get(1).getPrice());
    }

    @Test
    @DisplayName("Kiểm tra Map tra cứu ID và groupingBy theo Category")
    void testMapAndGrouping() {
        Map<String, List<Product>> grouped = productService.groupByCategory();
        assertTrue(grouped.containsKey("Điện thoại"));
        assertTrue(grouped.containsKey("Laptop"));
        assertTrue(grouped.containsKey("Âm thanh"));
        assertTrue(grouped.containsKey("Phụ kiện"));
        assertTrue(grouped.containsKey("Thời trang"));

        Map<Long, Product> map = productService.getProductMapById();
        assertEquals(8, map.size());
        assertEquals("MacBook Pro M3 14 inch", map.get(3L).getTitle());
    }
}
