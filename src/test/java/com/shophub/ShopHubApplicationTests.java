package com.shophub;

import com.shophub.controller.ProductController;
import com.shophub.model.ApiResponse;
import com.shophub.model.Product;
import com.shophub.model.ProductCategory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ShopHubApplicationTests {

    @Autowired
    private ProductController productController;

    @Test
    void contextLoads() {
        assertNotNull(productController, "ProductController phải được Spring tạo Bean");
        ApiResponse<Integer> countResponse = productController.countProducts();
        assertEquals(ApiResponse.STATUS_SUCCESS, countResponse.getStatus());
        assertTrue(countResponse.getData() > 0, "Expected seeded products in SQL Server");

        ApiResponse<List<ProductCategory>> categories = productController.getCategories();
        assertEquals(ApiResponse.STATUS_SUCCESS, categories.getStatus());
        assertTrue(categories.getData().stream().anyMatch(category -> "dien-thoai".equals(category.slug())));

        List<Product> products = productController.getAllProducts("dien-thoai", null).getBody().getData();
        assertTrue(!products.isEmpty());
        assertTrue(products.stream().allMatch(product -> "dien-thoai".equals(product.getCategory())));
    }

}
