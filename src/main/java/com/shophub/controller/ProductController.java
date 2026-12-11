package com.shophub.controller;

import com.shophub.dto.ProductDto;
import com.shophub.dto.ProductWriteRequest;
import com.shophub.model.ApiResponse;
import com.shophub.model.Product;
import com.shophub.model.ProductCategory;
import com.shophub.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * Controller cung cấp REST API quản lý sản phẩm, áp dụng Spring MVC & Constructor Injection.
 */
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductDto>>> getAllProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        List<Product> result;
        if (category != null && !category.isBlank()) {
            result = productService.filterByCategory(category);
        } else if (keyword != null && !keyword.isBlank()) {
            result = productService.search(keyword);
        } else {
            result = productService.getAll();
        }
        return ResponseEntity.ok(ApiResponse.success(result.stream().map(ProductDto::from).toList(),
                "Lấy danh sách sản phẩm thành công"));
    }

    @GetMapping("/categories")
    public ApiResponse<List<ProductCategory>> getCategories() {
        return ApiResponse.success(productService.getCategories());
    }

    @GetMapping("/count")
    public ApiResponse<Integer> countProducts() {
        return ApiResponse.success(productService.count(), "Đếm số lượng sản phẩm thành công");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(ProductDto.from(productService.getById(id))));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductDto>> createProduct(@Valid @RequestBody ProductWriteRequest request) {
        ProductDto created = ProductDto.from(productService.createProduct(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Tạo mới sản phẩm thành công"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductWriteRequest request) {
        ProductDto updated = ProductDto.from(productService.updateProduct(id, request));
        return ResponseEntity.ok(ApiResponse.success(updated, "Cập nhật sản phẩm thành công"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Xóa sản phẩm thành công"));
    }
}
