package com.shophub.practice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Arrays;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BÀI THỰC HÀNH NGÀY 3: MẢNG (ARRAYS) & PHƯƠNG THỨC (METHODS) TRONG JAVA
 * 
 * Mục tiêu:
 * 1. Nắm vững cấu trúc dữ liệu Mảng, thuộc tính length, cơ chế vùng nhớ Heap/Stack.
 * 2. Sử dụng thành thạo bộ công cụ java.util.Arrays (toString, sort, binarySearch, copyOf, equals).
 * 3. Hiểu sâu bản chất cơ chế Pass-by-Value 100% của Java (Primitive vs Reference).
 * 4. Nắm vững kỹ thuật Nạp chồng phương thức (Method Overloading) và Tham số biến thiên (Varargs).
 * 5. Hoàn thành 4 hàm logic nghiệp vụ cốt lõi cho ShopHub E-Commerce:
 *    - calculateDiscount: Tính số tiền giảm giá (% và voucher code).
 *    - formatPrice: Định dạng tiền tệ hiển thị chuẩn VNĐ.
 *    - filterInStock: Lọc các sản phẩm còn tồn kho.
 *    - calculateCartTotal: Tính tổng hóa đơn giỏ hàng kèm thuế VAT.
 */
public class Day03Practice {

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("       BÀI THỰC HÀNH NGÀY 3: MẢNG & PHƯƠNG THỨC TRONG JAVA (SHOPHUB)   ");
        System.out.println("======================================================================");

        // Chạy lần lượt các phần kiến thức cốt lõi
        runSnippet1_ArrayBasics();
        runSnippet2_ArraysUtility();
        runSnippet3_PassByValueDeepDive();
        runSnippet4_MethodOverloadingAndVarargs();

        // Chạy kiểm thử 4 hàm nghiệp vụ ShopHub
        runSnippet5_ShopHubFunction1_CalculateDiscount();
        runSnippet6_ShopHubFunction2_FormatPrice();
        runSnippet7_ShopHubFunction3_FilterInStock();
        runSnippet8_ShopHubFunction4_CalculateCartTotal();

        System.out.println("\n======================================================================");
        System.out.println("               HOÀN THÀNH TOÀN BỘ BÀI THỰC HÀNH NGÀY 3!               ");
        System.out.println("======================================================================");
    }

    // =========================================================================
    // 1. CÁC HÀM NGHIỆP VỤ CỐT LÕI (SHOPHUB BUSINESS METHODS)
    // =========================================================================

    /**
     * Hàm 1: Tính số tiền được giảm giá dựa trên phần trăm chiết khấu.
     *
     * @param price           Đơn giá gốc của sản phẩm (VNĐ)
     * @param discountPercent Tỷ lệ chiết khấu (%) (Ví dụ: 10, 25.5)
     * @return Số tiền được giảm giá
     */
    public static double calculateDiscount(double price, double discountPercent) {
        if (price <= 0 || discountPercent <= 0) {
            return 0.0;
        }
        // Giới hạn chiết khấu tối đa 100%
        double validPercent = Math.min(discountPercent, 100.0);
        return price * (validPercent / 100.0);
    }

    /**
     * Hàm 1 (Nạp chồng - Overloading): Tính số tiền giảm giá dựa theo mã Voucher.
     *
     * @param price       Đơn giá gốc sản phẩm (VNĐ)
     * @param voucherCode Mã voucher (ví dụ: WELCOME, FREESHIP, BLACKFRIDAY, VIP)
     * @return Số tiền được giảm
     */
    public static double calculateDiscount(double price, String voucherCode) {
        if (price <= 0 || voucherCode == null || voucherCode.trim().isEmpty()) {
            return 0.0;
        }

        String normalizedCode = voucherCode.trim().toUpperCase();
        return switch (normalizedCode) {
            case "WELCOME" -> {
                // Giảm 10% cho khách hàng mới, trần tối đa 50.000 VNĐ
                double discount = price * 0.10;
                yield Math.min(discount, 50_000.0);
            }
            case "FREESHIP" -> {
                // Miễn phí vận chuyển tương đương 30.000 VNĐ cho đơn từ 150.000 VNĐ
                yield (price >= 150_000.0) ? 30_000.0 : 0.0;
            }
            case "BLACKFRIDAY" -> {
                // Siêu sale 35%, giảm tối đa 500.000 VNĐ
                double discount = price * 0.35;
                yield Math.min(discount, 500_000.0);
            }
            case "VIP" -> {
                // Khách hàng thân thiết VIP: Giảm trực tiếp 15% không giới hạn trần
                yield price * 0.15;
            }
            default -> 0.0; // Voucher không hợp lệ hoặc đã hết hạn
        };
    }

    /**
     * Hàm 2: Định dạng số tiền kiểu số nguyên sang chuỗi tiền tệ VNĐ hiển thị đẹp mắt.
     * Ví dụ: 1250000 -> "1.250.000 đ"
     *
     * @param amount Số tiền (VNĐ)
     * @return Chuỗi định dạng tiền tệ có dấu phân cách hàng nghìn
     */
    public static String formatPrice(long amount) {
        return formatPrice(amount, "đ");
    }

    /**
     * Hàm 2 (Nạp chồng - Overloading): Định dạng tiền tệ với ký hiệu đơn vị tùy biến.
     *
     * @param amount       Số tiền
     * @param currencyUnit Đơn vị tiền tệ (ví dụ: "đ", "VNĐ", "VND")
     * @return Chuỗi định dạng tiền tệ
     */
    public static String formatPrice(long amount, String currencyUnit) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.GERMANY); // Dùng dấu chấm cho hàng nghìn
        symbols.setGroupingSeparator('.');
        DecimalFormat formatter = new DecimalFormat("#,##0", symbols);
        return formatter.format(amount) + " " + currencyUnit;
    }

    /**
     * Hàm 3: Lọc danh sách số lượng sản phẩm, chỉ giữ lại các sản phẩm còn tồn kho (> 0).
     * Vì mảng trong Java cố định kích thước, cần đếm số phần tử hợp lệ trước rồi cấp phát mảng mới.
     *
     * @param quantities Mảng chứa số lượng tồn kho của các sản phẩm
     * @return Mảng mới chỉ chứa các sản phẩm còn tồn kho (> 0)
     */
    public static int[] filterInStock(int[] quantities) {
        if (quantities == null || quantities.length == 0) {
            return new int[0];
        }

        // Bước 1: Đếm số lượng phần tử thỏa mãn điều kiện tồn kho > 0
        int count = 0;
        for (int qty : quantities) {
            if (qty > 0) {
                count++;
            }
        }

        // Bước 2: Cấp phát mảng mới đúng với số lượng tìm được
        int[] inStockArr = new int[count];
        int targetIndex = 0;

        // Bước 3: Sao chép các phần tử hợp lệ vào mảng mới
        for (int qty : quantities) {
            if (qty > 0) {
                inStockArr[targetIndex++] = qty;
            }
        }

        return inStockArr;
    }

    /**
     * Hàm 4: Tính tổng số tiền thanh toán của giỏ hàng kèm theo thuế VAT.
     *
     * @param itemPrices Đơn giá của từng sản phẩm trong giỏ hàng (VNĐ)
     * @param quantities Số lượng tương ứng của từng sản phẩm
     * @param vatRate    Thuế suất VAT (Ví dụ: 0.08 cho 8%, 0.10 cho 10%)
     * @return Tổng số tiền phải thanh toán sau thuế
     * @throws IllegalArgumentException khi mảng null, kích thước 2 mảng không bằng nhau, hoặc vatRate âm
     */
    public static double calculateCartTotal(long[] itemPrices, int[] quantities, double vatRate) {
        if (itemPrices == null || quantities == null) {
            throw new IllegalArgumentException("Dữ liệu mảng đơn giá và số lượng giỏ hàng không được null!");
        }
        if (itemPrices.length != quantities.length) {
            throw new IllegalArgumentException("Lỗi: Số lượng sản phẩm (" + quantities.length 
                    + ") không khớp với số lượng đơn giá (" + itemPrices.length + ")!");
        }
        if (vatRate < 0.0) {
            throw new IllegalArgumentException("Thuế suất VAT không thể là số âm: " + vatRate);
        }

        // Bước 1: Tính tổng tiền hàng trước thuế (SubTotal)
        long subTotal = 0L;
        for (int i = 0; i < itemPrices.length; i++) {
            if (itemPrices[i] > 0 && quantities[i] > 0) {
                subTotal += itemPrices[i] * quantities[i];
            }
        }

        // Bước 2: Cộng thêm thuế VAT: Total = SubTotal + SubTotal * vatRate
        return subTotal * (1.0 + vatRate);
    }

    /**
     * Hàm phụ trợ minh họa Varargs: Tính tổng giá trị của số lượng voucher bất kỳ.
     *
     * @param voucherAmounts Danh sách giá trị các voucher (0, 1 hoặc nhiều giá trị)
     * @return Tổng số tiền voucher
     */
    public static long sumVoucherValues(long... voucherAmounts) {
        long total = 0L;
        for (long amount : voucherAmounts) {
            total += amount;
        }
        return total;
    }

    // =========================================================================
    // 2. CÁC PHƯƠNG THỨC THỰC HÀNH & DEMO LÝ THUYẾT (SNIPPETS 1 -> 8)
    // =========================================================================

    /**
     * SNIPPET 1: Khai báo, khởi tạo và các đặc tính của Mảng
     */
    private static void runSnippet1_ArrayBasics() {
        System.out.println("\n--- [Snippet 1] Khai Báo, Khởi Tạo & Vùng Nhớ Của Mảng ---");

        // Cách 1: Khởi tạo với kích thước định trước (mặc định giá trị là 0)
        int[] initialStocks = new int[4];
        System.out.println("1. Mảng vừa cấp phát new int[4]: " + Arrays.toString(initialStocks));
        System.out.println("-> Giá trị khởi tạo mặc định của kiểu nguyên thủy số là: 0");

        // Gán giá trị theo chỉ số index (0 đến length - 1)
        initialStocks[0] = 15;
        initialStocks[1] = 50;
        initialStocks[2] = 0;
        initialStocks[3] = 99;
        System.out.println("2. Mảng sau khi gán giá trị: " + Arrays.toString(initialStocks));

        // Cách 2: Khởi tạo mảng kèm giá trị cụ thể (Array Literal)
        String[] productCategories = { "Điện tử", "Thời trang", "Gia dụng", "Sách" };
        System.out.println("3. Danh mục sản phẩm (Array Literal): " + Arrays.toString(productCategories));

        // Thuộc tính length vs phương thức length() của String
        System.out.println("4. Độ dài mảng productCategories (.length): " + productCategories.length);
        System.out.println("   Độ dài chuỗi category đầu tiên (.length()): " + productCategories[0].length());

        // Duyệt mảng bằng For-each
        System.out.print("5. Duyệt danh mục bằng For-Each: ");
        for (String cat : productCategories) {
            System.out.print("[" + cat + "] ");
        }
        System.out.println();
    }

    /**
     * SNIPPET 2: Lớp tiện ích java.util.Arrays (toString, sort, binarySearch, copyOf, equals)
     */
    private static void runSnippet2_ArraysUtility() {
        System.out.println("\n--- [Snippet 2] Sử Dụng Bộ Công Cụ java.util.Arrays ---");

        long[] originalPrices = { 450_000L, 120_000L, 890_000L, 250_000L, 99_000L };
        System.out.println("1. In mảng bằng Arrays.toString(): " + Arrays.toString(originalPrices));

        // 1. Sắp xếp mảng tăng dần: Arrays.sort()
        long[] sortedPrices = Arrays.copyOf(originalPrices, originalPrices.length);
        Arrays.sort(sortedPrices);
        System.out.println("2. Sau khi sắp xếp tăng dần: " + Arrays.toString(sortedPrices));

        // 2. Tìm kiếm nhị phân: Arrays.binarySearch() (bắt buộc mảng đã sort)
        long targetPrice = 250_000L;
        int foundIndex = Arrays.binarySearch(sortedPrices, targetPrice);
        System.out.println("3. Tìm giá " + targetPrice + " trong mảng đã sort -> Vị trí index: " + foundIndex);

        // 3. Sao chép và mở rộng mảng: Arrays.copyOf()
        long[] expandedPrices = Arrays.copyOf(sortedPrices, 7);
        System.out.println("4. Mở rộng mảng từ 5 lên 7 phần tử: " + Arrays.toString(expandedPrices));

        // 4. So sánh nội dung 2 mảng: Arrays.equals()
        long[] clonePrices = Arrays.copyOf(originalPrices, originalPrices.length);
        System.out.println("5. So sánh originalPrices == clonePrices (Địa chỉ): " + (originalPrices == clonePrices));
        System.out.println("   So sánh bằng Arrays.equals() (Nội dung): " + Arrays.equals(originalPrices, clonePrices));
    }

    /**
     * SNIPPET 3: Thí nghiệm minh chứng 100% Pass-by-Value trong Java
     */
    private static void runSnippet3_PassByValueDeepDive() {
        System.out.println("\n--- [Snippet 3] Thí Nghiệm Bản Chất Pass-By-Value Trong Java ---");

        // Thử nghiệm 1: Truyền Primitive (long)
        long originalPrice = 200_000L;
        modifyPrimitivePrice(originalPrice);
        System.out.println("1. Truyền kiểu Primitive vào hàm:");
        System.out.println("   Giá trị ngoài hàm sau khi gọi: " + originalPrice + " VNĐ (HOÀN TOÀN KHÔNG ĐỔI)");

        // Thử nghiệm 2: Truyền Tham chiếu Mảng (Sửa đổi phần tử bên trong)
        int[] cartQuantities = { 1, 2, 5 };
        System.out.println("\n2. Truyền Mảng vào hàm và sửa phần tử arr[0] = 99:");
        System.out.println("   Mảng trước khi gọi hàm: " + Arrays.toString(cartQuantities));
        modifyArrayElement(cartQuantities);
        System.out.println("   Mảng sau khi gọi hàm:   " + Arrays.toString(cartQuantities) 
                + " -> BỊ ĐỔI VÌ CÙNG TRỎ CHUNG Ô NHỚ HEAP!");

        // Thử nghiệm 3: Truyền Tham chiếu Mảng nhưng gán new bên trong hàm
        System.out.println("\n3. Truyền Mảng vào hàm và gán param = new int[]{...}:");
        System.out.println("   Mảng trước khi gọi hàm: " + Arrays.toString(cartQuantities));
        reassignArrayReference(cartQuantities);
        System.out.println("   Mảng sau khi gọi hàm:   " + Arrays.toString(cartQuantities) 
                + " -> KHÔNG ĐỔI VÌ 'new' CHỈ ĐỔI THAM CHIẾU NỘI BỘ HÀM!");
    }

    private static void modifyPrimitivePrice(long price) {
        price = price * 2; // Chỉ tác động lên bản sao trên Stack của hàm
    }

    private static void modifyArrayElement(int[] arr) {
        arr[0] = 99; // Tác động trực tiếp vào vùng nhớ Heap được chia sẻ
    }

    private static void reassignArrayReference(int[] arr) {
        arr = new int[]{ 999, 888 }; // 'arr' trỏ sang vùng nhớ Heap mới, không ảnh hưởng caller
    }

    /**
     * SNIPPET 4: Nạp chồng phương thức (Method Overloading) & Tham số biến thiên (Varargs)
     */
    private static void runSnippet4_MethodOverloadingAndVarargs() {
        System.out.println("\n--- [Snippet 4] Nạp Chồng Phương Thức & Varargs ---");

        // 1. Thử nghiệm Varargs tính tổng giá trị voucher
        long totalV1 = sumVoucherValues(); // 0 tham số
        long totalV2 = sumVoucherValues(20_000L, 50_000L); // 2 tham số
        long totalV3 = sumVoucherValues(10_000L, 20_000L, 30_000L, 50_000L); // 4 tham số
        System.out.println("1. Varargs khi không truyền voucher nào: " + totalV1 + " VNĐ");
        System.out.println("2. Varargs khi áp dụng 2 voucher:         " + totalV2 + " VNĐ");
        System.out.println("3. Varargs khi áp dụng 4 voucher:         " + totalV3 + " VNĐ");
    }

    /**
     * SNIPPET 5: Kiểm thử Hàm Nghiệp Vụ 1 - calculateDiscount
     */
    private static void runSnippet5_ShopHubFunction1_CalculateDiscount() {
        System.out.println("\n--- [Snippet 5] Kiểm Thử Hàm 1: calculateDiscount ---");

        double originalPrice = 1_000_000.0;

        // Trường hợp 1: Giảm giá theo phần trăm thường
        double discount15Percent = calculateDiscount(originalPrice, 15.0);
        System.out.printf("1. Giá gốc %s | Giảm 15%%: -%s -> Còn lại: %s%n",
                formatPrice((long) originalPrice),
                formatPrice((long) discount15Percent),
                formatPrice((long) (originalPrice - discount15Percent)));

        // Trường hợp 2: Áp dụng mã Voucher "WELCOME" (Giảm 10%, trần 50k)
        double discountWelcome = calculateDiscount(originalPrice, "WELCOME");
        System.out.printf("2. Mã 'WELCOME' (10%% max 50k): Giảm được %s%n", formatPrice((long) discountWelcome));

        // Trường hợp 3: Áp dụng mã Voucher "BLACKFRIDAY" (Giảm 35%, max 500k)
        double discountBF = calculateDiscount(originalPrice, "BLACKFRIDAY");
        System.out.printf("3. Mã 'BLACKFRIDAY' (35%% max 500k): Giảm được %s%n", formatPrice((long) discountBF));

        // Trường hợp 4: Mã Voucher "VIP" (Giảm 15% không giới hạn)
        double discountVIP = calculateDiscount(originalPrice, "VIP");
        System.out.printf("4. Mã 'VIP' (15%% không giới hạn): Giảm được %s%n", formatPrice((long) discountVIP));
    }

    /**
     * SNIPPET 6: Kiểm thử Hàm Nghiệp Vụ 2 - formatPrice
     */
    private static void runSnippet6_ShopHubFunction2_FormatPrice() {
        System.out.println("\n--- [Snippet 6] Kiểm Thử Hàm 2: formatPrice ---");

        long[] testAmounts = { 0L, 9_900L, 150_000L, 1_250_000L, 34_990_000L };

        System.out.println("Chuyển đổi số nguyên sang định dạng tiền tệ hiển thị:");
        for (long amt : testAmounts) {
            String formatted = formatPrice(amt);
            String formattedVND = formatPrice(amt, "VNĐ");
            System.out.printf("   Số thô: %-12d -> Chuẩn: %-16s | Đơn vị: %s%n", amt, formatted, formattedVND);
        }
    }

    /**
     * SNIPPET 7: Kiểm thử Hàm Nghiệp Vụ 3 - filterInStock
     */
    private static void runSnippet7_ShopHubFunction3_FilterInStock() {
        System.out.println("\n--- [Snippet 7] Kiểm Thử Hàm 3: filterInStock ---");

        int[] warehouseStock = { 12, 0, 5, 0, 0, 34, 1, 0, 88 };
        System.out.println("1. Danh sách tồn kho ban đầu (gồm cả hàng hết = 0):");
        System.out.println("   " + Arrays.toString(warehouseStock));

        int[] inStockOnly = filterInStock(warehouseStock);
        System.out.println("2. Danh sách sau khi lọc (chỉ giữ lại mặt hàng còn > 0):");
        System.out.println("   " + Arrays.toString(inStockOnly));
        System.out.println("-> Tổng số mặt hàng còn hàng có thể mở bán: " + inStockOnly.length + " mặt hàng.");
    }

    /**
     * SNIPPET 8: Kiểm thử Hàm Nghiệp Vụ 4 - calculateCartTotal
     */
    private static void runSnippet8_ShopHubFunction4_CalculateCartTotal() {
        System.out.println("\n--- [Snippet 8] Kiểm Thử Hàm 4: calculateCartTotal ---");

        // Giỏ hàng mẫu gồm 3 sản phẩm: Áo thun (150k x 2), Quần jean (450k x 1), Bàn phím cơ (1.2M x 1)
        long[] itemPrices = { 150_000L, 450_000L, 1_200_000L };
        int[] quantities = { 2, 1, 1 };
        double vatRate = 0.08; // Thuế VAT 8%

        System.out.println("Chi tiết giỏ hàng:");
        for (int i = 0; i < itemPrices.length; i++) {
            System.out.printf("   Sản phẩm #%d: Đơn giá %s x Số lượng %d = %s%n",
                    i + 1,
                    formatPrice(itemPrices[i]),
                    quantities[i],
                    formatPrice(itemPrices[i] * quantities[i]));
        }

        double totalWithVat = calculateCartTotal(itemPrices, quantities, vatRate);
        System.out.println("-> Thuế suất VAT áp dụng: 8%");
        System.out.println("=> TỔNG TIỀN PHẢI THANH TOÁN (ĐÃ GỒM VAT): " + formatPrice((long) totalWithVat));

        // Thử nghiệm xử lý ngoại lệ an toàn khi dữ liệu đầu vào không hợp lệ
        System.out.println("\nThử nghiệm xử lý ngoại lệ khi kích thước mảng bị lệch:");
        try {
            long[] pricesMismatch = { 100_000L, 200_000L };
            int[] quantitiesMismatch = { 1 }; // Chỉ có 1 phần tử
            calculateCartTotal(pricesMismatch, quantitiesMismatch, 0.1);
        } catch (IllegalArgumentException ex) {
            System.out.println("-> Bắt thành công lỗi nghiệp vụ: " + ex.getMessage());
        }
    }

    // =========================================================================
    // 3. BỘ KIỂM THỬ TỰ ĐỘNG JUNIT 5 (JUNIT TESTS)
    // =========================================================================

    @Test
    @DisplayName("Kiểm thử tính giảm giá theo phần trăm")
    void testCalculateDiscountPercent() {
        assertEquals(50_000.0, calculateDiscount(500_000.0, 10.0), 0.001);
        assertEquals(0.0, calculateDiscount(500_000.0, 0.0), 0.001);
        assertEquals(500_000.0, calculateDiscount(500_000.0, 150.0), 0.001); // Trần tối đa 100%
        assertEquals(0.0, calculateDiscount(-100.0, 10.0), 0.001); // Giá âm
    }

    @Test
    @DisplayName("Kiểm thử tính giảm giá theo mã Voucher")
    void testCalculateDiscountVoucher() {
        assertEquals(50_000.0, calculateDiscount(1_000_000.0, "WELCOME"), 0.001); // Bị chặn trần 50k
        assertEquals(30_000.0, calculateDiscount(200_000.0, "FREESHIP"), 0.001);
        assertEquals(0.0, calculateDiscount(100_000.0, "FREESHIP"), 0.001); // Đơn < 150k
        assertEquals(350_000.0, calculateDiscount(1_000_000.0, "BLACKFRIDAY"), 0.001);
        assertEquals(150_000.0, calculateDiscount(1_000_000.0, "VIP"), 0.001);
        assertEquals(0.0, calculateDiscount(1_000_000.0, "EXPIRED_CODE"), 0.001);
    }

    @Test
    @DisplayName("Kiểm thử định dạng tiền tệ VNĐ")
    void testFormatPrice() {
        assertEquals("1.250.000 đ", formatPrice(1_250_000L));
        assertEquals("0 đ", formatPrice(0L));
        assertEquals("100.000 VNĐ", formatPrice(100_000L, "VNĐ"));
    }

    @Test
    @DisplayName("Kiểm thử lọc sản phẩm còn tồn kho")
    void testFilterInStock() {
        int[] input = { 10, 0, 4, 0, 25, 0 };
        int[] expected = { 10, 4, 25 };
        assertArrayEquals(expected, filterInStock(input));

        // Trường hợp tất cả đều hết hàng
        assertArrayEquals(new int[0], filterInStock(new int[]{ 0, 0, 0 }));

        // Trường hợp mảng rỗng hoặc null
        assertArrayEquals(new int[0], filterInStock(new int[0]));
        assertArrayEquals(new int[0], filterInStock(null));
    }

    @Test
    @DisplayName("Kiểm thử tính tổng tiền giỏ hàng kèm VAT")
    void testCalculateCartTotal() {
        long[] prices = { 100_000L, 200_000L };
        int[] quantities = { 2, 1 }; // (100k*2) + (200k*1) = 400k
        double vat = 0.1; // 10% VAT -> 440k
        assertEquals(440_000.0, calculateCartTotal(prices, quantities, vat), 0.001);

        // Ngoại lệ khi độ dài mảng không khớp
        assertThrows(IllegalArgumentException.class, () -> {
            calculateCartTotal(new long[]{ 100_000L }, new int[]{ 1, 2 }, 0.1);
        });

        // Ngoại lệ khi VAT âm
        assertThrows(IllegalArgumentException.class, () -> {
            calculateCartTotal(prices, quantities, -0.05);
        });
    }
}
