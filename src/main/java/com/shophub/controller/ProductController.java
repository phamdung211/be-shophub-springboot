package com.shophub.controller;

import com.shophub.model.ApiResponse;
import com.shophub.model.Product;
import com.shophub.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller cung cấp API quản lý sản phẩm, minh họa Constructor Injection trong Spring Boot.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ApiResponse<List<Product>> getAllProducts() {
        return ApiResponse.success(productService.getAll(), "Lấy danh sách sản phẩm thành công");
    }

    @GetMapping("/count")
    public ApiResponse<Integer> countProducts() {
        return ApiResponse.success(productService.count(), "Đếm số lượng sản phẩm thành công");
    }
}
