package com.shophub;

import com.shophub.controller.ProductController;
import com.shophub.dto.ProductDto;
import com.shophub.entity.ProductReviewEntity;
import com.shophub.repository.ProductRepository;
import com.shophub.repository.ProductReviewRepository;
import com.shophub.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import com.shophub.model.ApiResponse;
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

        List<ProductDto> products = productController.getAllProducts("dien-thoai", null).getBody().getData();
        assertTrue(!products.isEmpty());
        assertTrue(products.stream().allMatch(product -> "dien-thoai".equals(product.category())));
    }

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductReviewRepository reviewRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @Transactional
    void savesAndReadsReviewThroughJpa() {
        var product = productRepository.findById(1L).orElseThrow();
        var user = userRepository.findById(2L).orElseThrow();
        assertNotNull(product.getCategory().getSlug());

        var review = new ProductReviewEntity();
        review.setProduct(product);
        review.setUser(user);
        review.setRating((short) 5);
        review.setComment("Đánh giá kiểm thử");
        Long id = reviewRepository.saveAndFlush(review).getId();
        entityManager.clear();

        var savedReview = reviewRepository.findByProduct_IdOrderByCreatedAtDesc(product.getId())
                .stream().filter(item -> id.equals(item.getId())).findFirst().orElseThrow();
        assertEquals("Đánh giá kiểm thử", savedReview.getComment());
        assertNotNull(savedReview.getCreatedAt());
    }

}
