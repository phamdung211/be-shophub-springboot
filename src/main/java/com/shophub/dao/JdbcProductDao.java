package com.shophub.dao;

import com.shophub.config.DbConnection;
import com.shophub.model.Product;
import com.shophub.model.ProductCategory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO thao tác trực tiếp với bảng products trong SQL Server (shophub_db) thông qua JDBC.
 * Toàn bộ truy vấn sử dụng PreparedStatement và try-with-resources để chống SQL Injection và tránh rò rỉ kết nối.
 */
@Repository
public class JdbcProductDao {

    private final DataSource dataSource;

    public JdbcProductDao() {
        this.dataSource = null;
    }

    @Autowired
    public JdbcProductDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Connection openConnection() throws SQLException {
        return dataSource == null ? DbConnection.getConnection() : dataSource.getConnection();
    }


    public List<ProductCategory> findCategories() {
        String sql = "SELECT slug, name FROM categories ORDER BY name";
        List<ProductCategory> categories = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                categories.add(new ProductCategory(rows.getString("slug"), rows.getString("name")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load product categories", e);
        }
        return categories;
    }

    private static final String BASE_SELECT = """
            SELECT p.id, p.title, p.description, p.price, p.discount_percentage, p.created_at,
                   p.rating, p.stock, p.brand, p.thumbnail,
                   c.name AS category_name, c.slug AS category_slug
            FROM products p
            LEFT JOIN categories c ON p.category_id = c.id
            """;

    /**
     * Lấy toàn bộ sản phẩm từ SQL Server, sắp xếp theo id tăng dần.
     */
    public List<Product> findAll() {
        String sql = BASE_SELECT + " ORDER BY p.id ASC";
        List<Product> products = new ArrayList<>();

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi truy vấn danh sách sản phẩm từ SQL Server.", e);
        }
        return products;
    }

    /**
     * Tìm sản phẩm theo ID.
     */
    public Optional<Product> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        String sql = BASE_SELECT + " WHERE p.id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi tìm sản phẩm ID=" + id + " từ SQL Server.", e);
        }
        return Optional.empty();
    }

    /**
     * Tìm kiếm sản phẩm theo từ khóa trong tên (LIKE %keyword%).
     */
    public List<Product> searchByTitle(String keyword) {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = BASE_SELECT + " WHERE p.title LIKE ? ORDER BY p.id ASC";
        List<Product> products = new ArrayList<>();

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi tìm kiếm sản phẩm với từ khóa: " + keyword, e);
        }
        return products;
    }

    /**
     * Thêm mới sản phẩm vào bảng products và gán lại ID tự tăng từ IDENTITY(1,1).
     */
    public Product insert(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Sản phẩm thêm mới không được null.");
        }
        String sql = """
                INSERT INTO products (category_id, title, description, price, discount_percentage, rating, stock, brand, thumbnail)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = openConnection()) {
            long categoryId = resolveCategoryId(conn, product.getCategory());

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, categoryId);
                ps.setNString(2, product.getTitle());
                ps.setNString(3, product.getDescription());
                ps.setBigDecimal(4, product.getExactPrice());
                ps.setBigDecimal(5, BigDecimal.valueOf(product.getDiscountPercentage()));
                ps.setBigDecimal(6, BigDecimal.valueOf(product.getRating()));
                ps.setInt(7, product.getStock());
                ps.setNString(8, product.getBrand());
                ps.setString(9, product.getThumbnail());

                int affected = ps.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Thêm sản phẩm thất bại, không có dòng nào được tạo.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        product.setId(keys.getLong(1));
                    }
                }
            }
            return product;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thêm sản phẩm vào SQL Server: " + e.getMessage(), e);
        }
    }

    /**
     * Cập nhật thông tin sản phẩm theo ID.
     */
    public boolean update(Product product) {
        if (product == null || product.getId() == null) {
            throw new IllegalArgumentException("Sản phẩm và ID không được null khi cập nhật.");
        }
        String sql = """
                UPDATE products
                SET category_id = ?, title = ?, description = ?, price = ?,
                    discount_percentage = ?, rating = ?, stock = ?, brand = ?, thumbnail = ?
                WHERE id = ?
                """;

        try (Connection conn = openConnection()) {
            long categoryId = resolveCategoryId(conn, product.getCategory());

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, categoryId);
                ps.setNString(2, product.getTitle());
                ps.setNString(3, product.getDescription());
                ps.setBigDecimal(4, product.getExactPrice());
                ps.setBigDecimal(5, BigDecimal.valueOf(product.getDiscountPercentage()));
                ps.setBigDecimal(6, BigDecimal.valueOf(product.getRating()));
                ps.setInt(7, product.getStock());
                ps.setNString(8, product.getBrand());
                ps.setString(9, product.getThumbnail());
                ps.setLong(10, product.getId());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi cập nhật sản phẩm ID=" + product.getId(), e);
        }
    }

    /**
     * Xóa sản phẩm theo ID.
     */
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi xóa sản phẩm ID=" + id, e);
        }
    }

    /**
     * Demo Transaction JDBC (COMMIT / ROLLBACK):
     * Trừ tồn kho sản phẩm, nếu gặp lỗi ở bước sau sẽ rollback để giữ nguyên dữ liệu ban đầu.
     */
    public void deductStockWithTransaction(Long productId, int quantity, boolean simulateError) throws SQLException {
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
        Connection conn = null;

        try {
            conn = openConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, quantity);
                ps.setLong(2, productId);
                ps.setInt(3, quantity);

                int updated = ps.executeUpdate();
                if (updated == 0) {
                    throw new SQLException("Không đủ tồn kho hoặc không tìm thấy sản phẩm ID=" + productId);
                }
            }

            if (simulateError) {
                throw new SQLException("Giả lập lỗi thanh toán ở bước tiếp theo -> kích hoạt ROLLBACK!");
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Tìm category_id theo tên danh mục; nếu chưa có thì lấy danh mục đầu tiên trong bảng categories.
     */
    private long resolveCategoryId(Connection conn, String categoryName) throws SQLException {
        if (categoryName != null && !categoryName.isBlank()) {
            String findSql = "SELECT TOP 1 id FROM categories WHERE name = ? OR slug = ?";
            try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                ps.setNString(1, categoryName.trim());
                ps.setString(2, categoryName.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getLong("id");
                    }
                }
            }
        }

        String fallbackSql = "SELECT TOP 1 id FROM categories ORDER BY id ASC";
        try (PreparedStatement ps = conn.prepareStatement(fallbackSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong("id");
            }
        }
        throw new SQLException("Bảng categories chưa có dữ liệu. Vui lòng chạy seed data trước.");
    }

    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        BigDecimal price = rs.getBigDecimal("price");
        double discount = rs.getDouble("discount_percentage");
        double rating = rs.getDouble("rating");
        int stock = rs.getInt("stock");
        String brand = rs.getString("brand");
        String category = rs.getString(dataSource == null ? "category_name" : "category_slug");
        if (category == null || category.isBlank()) {
            category = "Khác";
        }
        String thumbnail = rs.getString("thumbnail");

        String[] images = thumbnail == null || thumbnail.isBlank() ? new String[0] : new String[] { thumbnail };
        Product product = new Product(id, title, description, 0, discount, rating, stock, brand, category, thumbnail, images);
        product.setExactPrice(price);
        var createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            product.setCreatedAt(createdAt.toLocalDateTime());
        }
        return product;
    }
}
