package com.shophub;

import com.shophub.dao.JdbcProductDao;
import com.shophub.model.Product;
import com.shophub.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JdbcProductDaoTest {

    private final JdbcProductDao dao = new JdbcProductDao();

    @Test
    @DisplayName("Đọc danh sách sản phẩm thật từ SQL Server (shophub_db)")
    void testFindAllFromSqlServer() {
        List<Product> products = dao.findAll();
        assertFalse(products.isEmpty(), "Bảng products trong shophub_db phải có dữ liệu mẫu.");
        System.out.println("Số sản phẩm hiện có trong shophub_db: " + products.size());
    }

    @Test
    @DisplayName("Kiểm thử CRUD đầy đủ (Insert -> Find -> Update -> Search -> Delete) trên SQL Server")
    void testCrudLifecycle() {
        Product temp = new Product(null, "Sản phẩm Test JDBC", 500_000L, 10.0, 15, "Điện tử");
        Product inserted = dao.insert(temp);
        Long generatedId = inserted.getId();

        try {
            assertNotNull(generatedId, "SQL Server IDENTITY phải sinh ID mới.");

            Optional<Product> found = dao.findById(generatedId);
            assertTrue(found.isPresent());
            assertEquals("Sản phẩm Test JDBC", found.get().getTitle());
            assertEquals(500_000L, found.get().getPrice());

            found.get().setTitle("Sản phẩm Test JDBC Đã Sửa");
            found.get().setPrice(650_000L);
            assertTrue(dao.update(found.get()));

            Product updated = dao.findById(generatedId).orElseThrow();
            assertEquals("Sản phẩm Test JDBC Đã Sửa", updated.getTitle());
            assertEquals(650_000L, updated.getPrice());

            List<Product> searchResults = dao.searchByTitle("Test JDBC");
            assertTrue(searchResults.stream().anyMatch(p -> generatedId.equals(p.getId())));
        } finally {
            if (generatedId != null) {
                assertTrue(dao.deleteById(generatedId), "Dọn dẹp bản ghi test khỏi DB.");
            }
        }
    }

    @Test
    @DisplayName("Demo Transaction ROLLBACK: Lỗi giữa chừng phải hoàn tác tồn kho về nguyên trạng")
    void testTransactionRollback() {
        List<Product> all = dao.findAll();
        assertFalse(all.isEmpty());
        Product target = all.stream().filter(p -> p.getStock() > 0).findFirst().orElseThrow();

        int originalStock = target.getStock();

        assertThrows(SQLException.class,
                () -> dao.deductStockWithTransaction(target.getId(), 1, true));

        Product afterRollback = dao.findById(target.getId()).orElseThrow();
        assertEquals(originalStock, afterRollback.getStock(),
                "Sau khi rollback, tồn kho trong SQL Server phải giữ nguyên như ban đầu.");
    }

    @Test
    @DisplayName("ProductService hoạt động với JdbcProductDao")
    void testProductServiceWithJdbc() {
        ProductService service = new ProductService(dao);
        assertTrue(service.isUsingDatabase());
        assertTrue(service.count() > 0);
    }
}
