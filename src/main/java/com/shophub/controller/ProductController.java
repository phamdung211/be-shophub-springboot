package com.shophub.controller;

import com.shophub.exception.ApiRequestException;
import com.shophub.exception.ProductNotFoundException;
import com.shophub.model.ApiResponse;
import com.shophub.model.Product;
import com.shophub.model.ProductCategory;
import com.shophub.service.ProductService;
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
    public ResponseEntity<ApiResponse<List<Product>>> getAllProducts(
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
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy danh sách sản phẩm thành công"));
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
    public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable Long id) {
        Product product = productService.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        return ResponseEntity.ok(ApiResponse.success(product));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(@RequestBody(required = false) Product product) {
        if (product == null || product.getId() == null
                || product.getTitle() == null || product.getTitle().isBlank()
                || product.getPrice() < 0) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST, "error.PRODUCT.invalidInput",
                            "Dữ liệu sản phẩm không hợp lệ (id, title không được rỗng và price >= 0)");
        }

        if (productService.findById(product.getId()).isPresent()) {
            throw new ApiRequestException(HttpStatus.CONFLICT, "error.PRODUCT.alreadyExists",
                            "Sản phẩm với ID " + product.getId() + " đã tồn tại");
        }

        Product created = productService.add(product);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Tạo mới sản phẩm thành công"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable Long id,
            @RequestBody(required = false) Product product) {
        if (productService.findById(id).isEmpty()) {
            throw new ProductNotFoundException(id);
        }

        if (product == null || product.getTitle() == null || product.getTitle().isBlank()
                || product.getPrice() < 0) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST, "error.PRODUCT.invalidInput",
                            "Dữ liệu cập nhật không hợp lệ (title không được rỗng và price >= 0)");
        }

        product.setId(id);
        productService.update(product);
        return ResponseEntity.ok(ApiResponse.success(product, "Cập nhật sản phẩm thành công"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        if (productService.findById(id).isEmpty()) {
            throw new ProductNotFoundException(id);
        }

        productService.removeById(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Xóa sản phẩm thành công"));
    }
}
