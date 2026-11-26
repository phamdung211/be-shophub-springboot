package com.shophub.dao;

import com.shophub.model.Product;

import java.util.Arrays;

/**
 * Tầng truy xuất dữ liệu sản phẩm giả lập trên bộ nhớ (dùng mảng trước khi học
 * Collection & Database).
 */
public class ProductDao {

    private Product[] products;
    private int size;

    public ProductDao() {
        this.products = seedSampleProducts();
        this.size = this.products.length;
    }

    private Product[] seedSampleProducts() {
        return new Product[] {
                new Product(1L, "Áo thun ShopHub Basic", 200_000L, 10.0, 25, "Thời trang"),
                new Product(2L, "Bàn phím cơ Keychron K2", 1_800_000L, 15.0, 8, "Điện tử"),
                new Product(3L, "Tai nghe Bluetooth Sony", 2_500_000L, 0.0, 0, "Điện tử"),
                new Product(4L, "Bình giữ nhiệt Lock&Lock", 350_000L, 20.0, 14, "Gia dụng")
        };
    }

    public Product[] findAll() {
        return Arrays.copyOf(products, size);
    }

    public Product findById(Long id) {
        if (id == null) {
            return null;
        }
        for (int i = 0; i < size; i++) {
            if (id.equals(products[i].getId())) {
                return products[i];
            }
        }
        return null;
    }

    public Product[] findInStock() {
        int count = 0;
        for (int i = 0; i < size; i++) {
            if (products[i].isInStock()) {
                count++;
            }
        }
        Product[] inStock = new Product[count];
        int index = 0;
        for (int i = 0; i < size; i++) {
            if (products[i].isInStock()) {
                inStock[index++] = products[i];
            }
        }
        return inStock;
    }

    /**
     * Lưu mới hoặc cập nhật sản phẩm theo id.
     */
    public Product save(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Sản phẩm cần lưu không được null.");
        }
        if (product.getId() != null) {
            for (int i = 0; i < size; i++) {
                if (product.getId().equals(products[i].getId())) {
                    products[i] = product;
                    return product;
                }
            }
        }
        if (size == products.length) {
            products = Arrays.copyOf(products, products.length * 2 + 1);
        }
        products[size++] = product;
        return product;
    }
}
