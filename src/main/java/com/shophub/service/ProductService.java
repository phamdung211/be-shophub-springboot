package com.shophub.service;

import com.shophub.dao.JdbcProductDao;
import com.shophub.dto.ProductWriteRequest;
import com.shophub.exception.ApiRequestException;
import com.shophub.exception.ProductNotFoundException;
import com.shophub.model.Product;
import com.shophub.model.ProductCategory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Lớp dịch vụ quản lý danh mục sản phẩm ShopHub trên bộ nhớ.
 * Áp dụng Collection Framework (List, Map), Generics, Stream API, Optional và
 * đọc file CSV.
 */
@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private final JdbcProductDao jdbcProductDao;

    public ProductService() {
        this.jdbcProductDao = null;
    }

    @Autowired
    public ProductService(JdbcProductDao jdbcProductDao) {
        this.jdbcProductDao = jdbcProductDao;
    }

    /**
     * Lấy danh mục hiển thị từ SQL Server.
     */
    public List<ProductCategory> getCategories() {
        if (jdbcProductDao != null) {
            return jdbcProductDao.findCategories();
        }
        return products.stream().map(Product::getCategory).distinct()
                .map(category -> new ProductCategory(category, category)).toList();
    }

    public Product createProduct(ProductWriteRequest request) {
        Product product = new Product();
        applyProductFields(product, request);
        if (jdbcProductDao == null && request.id() != null && findById(request.id()).isPresent()) {
            throw new ApiRequestException(HttpStatus.CONFLICT, "error.PRODUCT.alreadyExists",
                    "Sản phẩm với ID " + request.id() + " đã tồn tại");
        }
        if (jdbcProductDao == null) {
            Long id = request.id();
            if (id == null) {
                id = products.stream().mapToLong(Product::getId).max().orElse(0) + 1;
            }
            product.setId(id);
        }
        Product saved = add(product);
        return jdbcProductDao == null ? saved : getById(saved.getId());
    }

    public Product updateProduct(Long id, ProductWriteRequest request) {
        Product current = getById(id);
        Product product = new Product();
        product.setId(id);
        product.setCreatedAt(current.getCreatedAt());
        product.setRating(current.getRating());
        applyProductFields(product, request);
        if (!update(product)) {
            throw new ProductNotFoundException(id);
        }
        return product;
    }

    private void applyProductFields(Product product, ProductWriteRequest request) {
        String category = getCategories().stream().map(ProductCategory::slug)
                .filter(slug -> slug.equalsIgnoreCase(request.category().trim()))
                .findFirst().orElseThrow(() -> new ApiRequestException(HttpStatus.BAD_REQUEST,
                        "error.PRODUCT.invalidCategory", "category: Danh mục không tồn tại"));
        product.setTitle(request.title());
        product.setDescription(request.description());
        product.setExactPrice(request.price());
        product.setDiscountPercentage(request.discountPercentage().doubleValue());
        product.setStock(request.stock().intValueExact());
        product.setBrand(request.brand());
        product.setCategory(category);
        product.setThumbnail(request.thumbnail());
        product.setImages(new String[]{request.thumbnail()});
    }

    public boolean isUsingDatabase() {
        return jdbcProductDao != null;
    }

    /**
     * Lấy toàn bộ danh sách sản phẩm hiện có (từ SQL Server nếu dùng JDBC, hoặc bản
     * sao RAM).
     */
    public List<Product> getAll() {
        if (jdbcProductDao != null) {
            return jdbcProductDao.findAll();
        }
        return new ArrayList<>(products);
    }

    /**
     * Tìm sản phẩm theo ID bọc trong Optional (tránh lỗi NullPointerException).
     */
    public Optional<Product> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        if (jdbcProductDao != null) {
            return jdbcProductDao.findById(id);
        }
        return products.stream()
                .filter(p -> Objects.equals(p.getId(), id))
                .findFirst();
    }

    /**
     * Lấy sản phẩm theo ID. Nếu không tìm thấy, ném Custom Exception
     * ProductNotFoundException.
     */
    public Product getById(Long id) {
        return findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    /**
     * Thêm mới một sản phẩm (lưu vào SQL Server nếu dùng JDBC, hoặc thêm vào danh
     * sách RAM).
     */
    public Product add(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Sản phẩm thêm mới không được null.");
        }
        if (jdbcProductDao != null) {
            return jdbcProductDao.insert(product);
        }
        if (product.getId() == null) {
            throw new IllegalArgumentException("Sản phẩm phải có ID xác định.");
        }
        boolean exists = products.stream()
                .anyMatch(p -> Objects.equals(p.getId(), product.getId()));
        if (exists) {
            throw new IllegalArgumentException("Sản phẩm với ID " + product.getId() + " đã tồn tại.");
        }
        products.add(product);
        return product;
    }

    /**
     * Cập nhật sản phẩm theo ID.
     */
    public boolean update(Product product) {
        if (product == null || product.getId() == null) {
            throw new IllegalArgumentException("Sản phẩm và ID không được null khi cập nhật.");
        }
        if (jdbcProductDao != null) {
            return jdbcProductDao.update(product);
        }
        for (int i = 0; i < products.size(); i++) {
            if (Objects.equals(products.get(i).getId(), product.getId())) {
                products.set(i, product);
                return true;
            }
        }
        return false;
    }

    /**
     * Xóa sản phẩm theo ID.
     */
    public boolean removeById(Long id) {
        if (id == null) {
            return false;
        }
        if (jdbcProductDao != null) {
            return jdbcProductDao.deleteById(id);
        }
        return products.removeIf(p -> Objects.equals(p.getId(), id));
    }

    /**
     * Xóa sản phẩm theo ID (ném ngoại lệ ProductNotFoundException nếu không tìm
     * thấy).
     */
    public boolean deleteById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID sản phẩm cần xóa không được null.");
        }
        if (jdbcProductDao != null) {
            boolean deleted = jdbcProductDao.deleteById(id);
            if (!deleted) {
                throw new ProductNotFoundException(id);
            }
            return true;
        }
        boolean exists = products.stream().anyMatch(p -> Objects.equals(p.getId(), id));
        if (!exists) {
            throw new ProductNotFoundException(id);
        }
        return products.removeIf(p -> Objects.equals(p.getId(), id));
    }

    /**
     * Lọc sản phẩm theo danh mục (Category) bằng Stream filter.
     */
    public List<Product> filterByCategory(String category) {
        if (category == null || category.isBlank()) {
            return getAll();
        }
        return getAll().stream()
                .filter(p -> p.getCategory() != null && p.getCategory().equalsIgnoreCase(category.trim()))
                .collect(Collectors.toList());
    }

    /**
     * Tìm kiếm sản phẩm theo từ khóa (trong tiêu đề hoặc mô tả) không phân biệt hoa
     * thường.
     */
    public List<Product> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAll();
        }
        if (jdbcProductDao != null) {
            return jdbcProductDao.searchByTitle(keyword);
        }
        String lowerKeyword = keyword.trim().toLowerCase();
        return products.stream()
                .filter(p -> (p.getTitle() != null && p.getTitle().toLowerCase().contains(lowerKeyword))
                        || (p.getDescription() != null && p.getDescription().toLowerCase().contains(lowerKeyword)))
                .collect(Collectors.toList());
    }

    /**
     * Lọc danh sách sản phẩm còn hàng trong kho (stock > 0).
     */
    public List<Product> getInStock() {
        return getAll().stream()
                .filter(Product::isInStock)
                .collect(Collectors.toList());
    }

    /**
     * Lấy Top N sản phẩm có giá bán cao nhất (sắp xếp giảm dần bằng Stream sorted).
     */
    public List<Product> getTopMostExpensive(int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }
        return getAll().stream()
                .sorted(Comparator.comparingLong(Product::getPrice).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Gom nhóm các sản phẩm theo từng danh mục bằng Stream groupingBy (trả về Map).
     */
    public Map<String, List<Product>> groupByCategory() {
        return getAll().stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCategory() != null ? p.getCategory() : "Khác",
                        Collectors.toList()));
    }

    /**
     * Chuyển danh sách sản phẩm sang HashMap tra cứu nhanh theo ID: O(1).
     */
    public Map<Long, Product> getProductMapById() {
        return getAll().stream()
                .collect(Collectors.toMap(
                        Product::getId,
                        p -> p,
                        (existing, replacement) -> existing,
                        HashMap::new));
    }

    /**
     * Tính tổng giá trị toàn bộ kho hàng (Stream mapToDouble & sum).
     */
    public double calculateTotalInventoryValue() {
        return getAll().stream()
                .mapToDouble(p -> (double) p.getPrice() * p.getStock())
                .sum();
    }

    /**
     * Nạp danh sách sản phẩm từ file CSV sử dụng try-with-resources và
     * BufferedReader.
     * Tự động bỏ qua dòng tiêu đề, bỏ qua dòng rỗng hoặc dòng dữ liệu lỗi mà không
     * làm sập chương trình.
     *
     * @param resourceOrFilePath Đường dẫn file tương đối/tuyệt đối hoặc tên tài
     *                           nguyên trong classpath
     * @return Số lượng sản phẩm nạp thành công
     */
    public int loadFromCsv(String resourceOrFilePath) {
        if (resourceOrFilePath == null || resourceOrFilePath.isBlank()) {
            throw new IllegalArgumentException("Đường dẫn file CSV không được rỗng.");
        }

        try (BufferedReader reader = openReader(resourceOrFilePath)) {
            String line;
            int lineNumber = 0;
            int loadedCount = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();

                // Bỏ qua dòng trống
                if (trimmed.isEmpty()) {
                    continue;
                }

                // Dòng đầu tiên là header -> Bỏ qua
                if (lineNumber == 1
                        && (trimmed.toLowerCase().startsWith("id,") || trimmed.toLowerCase().startsWith("id;"))) {
                    continue;
                }

                Product product = parseCsvLine(trimmed, lineNumber);
                if (product != null) {
                    try {
                        add(product);
                        loadedCount++;
                    } catch (IllegalArgumentException ex) {
                        System.err.printf("[Cảnh báo] Bỏ qua sản phẩm tại dòng %d: %s%n", lineNumber, ex.getMessage());
                    }
                }
            }

            return loadedCount;
        } catch (IOException e) {
            System.err.printf("[Lỗi I/O] Không thể đọc file CSV: %s (%s)%n", resourceOrFilePath, e.getMessage());
            return 0;
        }
    }

    /**
     * Mở luồng BufferedReader từ tệp hệ thống hoặc classpath resource.
     */
    private BufferedReader openReader(String pathStr) throws IOException {
        Path path = Paths.get(pathStr);
        if (Files.exists(path)) {
            return Files.newBufferedReader(path, StandardCharsets.UTF_8);
        }

        // Thử tìm trong Classpath
        InputStream is = getClass().getClassLoader().getResourceAsStream(pathStr.replace('\\', '/'));
        if (is != null) {
            return new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        }

        // Thử thêm tiền tố data/ hoặc src/main/resources/
        File directFile = new File(pathStr);
        if (directFile.exists()) {
            return Files.newBufferedReader(directFile.toPath(), StandardCharsets.UTF_8);
        }

        throw new IOException("Tệp không tồn tại ở hệ thống tệp lẫn Classpath: " + pathStr);
    }

    /**
     * Parse một dòng CSV thành đối tượng Product an toàn, bẫy lỗi
     * NumberFormatException.
     */
    private Product parseCsvLine(String line, int lineNumber) {
        String[] parts = line.split(",", -1);
        if (parts.length < 10) {
            System.err.printf("[Cảnh báo] Bỏ qua dòng %d do thiếu cột (yêu cầu ít nhất 10 cột, có %d): %s%n",
                    lineNumber, parts.length, line);
            return null;
        }

        try {
            Long id = Long.parseLong(parts[0].trim());
            String title = parts[1].trim();
            String description = parts[2].trim();
            long price = (long) Double.parseDouble(parts[3].trim());
            double discountPercentage = Double.parseDouble(parts[4].trim());
            double rating = Double.parseDouble(parts[5].trim());
            int stock = Integer.parseInt(parts[6].trim());
            String brand = parts[7].trim();
            String category = parts[8].trim();
            String thumbnail = parts[9].trim();

            return new Product(id, title, description, price, discountPercentage, rating, stock, brand, category,
                    thumbnail, new String[0]);
        } catch (NumberFormatException ex) {
            System.err.printf("[Cảnh báo] Lỗi định dạng số tại dòng %d: %s (Chi tiết: %s)%n", lineNumber, line,
                    ex.getMessage());
            return null;
        } catch (IllegalArgumentException ex) {
            System.err.printf("[Cảnh báo] Lỗi dữ liệu nghiệp vụ tại dòng %d: %s (%s)%n", lineNumber, line,
                    ex.getMessage());
            return null;
        }
    }

    public int count() {
        return getAll().size();
    }

    public int size() {
        return getAll().size();
    }

    public int loadFromCsv(Path path) {
        return loadFromCsv(path != null ? path.toString() : "");
    }

    public void clear() {
        products.clear();
    }
}
