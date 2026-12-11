package com.shophub;

import com.shophub.controller.ProductController;
import com.shophub.exception.ApiExceptionHandler;
import com.shophub.model.Product;
import com.shophub.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductControllerTest {

    private MockMvc mockMvc;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
        productService.add(new Product(1L, "iPhone 15 Pro", 29_990_000L, 5.0, 10, "Điện thoại"));
        productService.add(new Product(2L, "MacBook Pro M3", 39_990_000L, 0.0, 5, "Laptop"));
        mockMvc = MockMvcBuilders.standaloneSetup(new ProductController(productService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/products -> 200 OK và lọc theo category/keyword")
    void testGetAllProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(0))
                .andExpect(jsonPath("$.data.length()").value(2));

        mockMvc.perform(get("/api/products").param("category", "Laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("MacBook Pro M3"));
    }

    @Test
    @DisplayName("GET /api/products/{id} -> 200 OK nếu có, 404 Not Found nếu không có")
    void testGetProductById() throws Exception {
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(0))
                .andExpect(jsonPath("$.data.id").value(1));

        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(1))
                .andExpect(jsonPath("$.message").value("error.PRODUCT.notFound"));
    }

    @Test
    @DisplayName("POST /api/products -> 201 Created, 400 Bad Request, 409 Conflict")
    void testCreateProduct() throws Exception {
        String newProductJson = """
                {
                    "id": 3,
                    "title": "Tai nghe Sony",
                    "description": "Tai nghe không dây",
                    "price": 7490000.50,
                    "discountPercentage": 10.0,
                    "stock": 20,
                    "category": "Laptop",
                    "brand": "Sony",
                    "thumbnail": "https://example.com/sony.jpg"
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newProductJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(0))
                .andExpect(jsonPath("$.data.id").value(3))
                .andExpect(jsonPath("$.data.category").value("Laptop"))
                .andExpect(jsonPath("$.data.price").value(7490000.5))
                .andExpect(jsonPath("$.data.images[0]").value("https://example.com/sony.jpg"));

        // Trùng ID -> 409 Conflict
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newProductJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(1))
                .andExpect(jsonPath("$.message").value("error.PRODUCT.alreadyExists"));

        // Thiếu title -> 400 Bad Request
        String invalidJson = """
                {
                    "id": 4,
                    "price": 100000
                }
                """;
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(1))
                .andExpect(jsonPath("$.message").value("error.VALIDATION.invalidInput"));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newProductJson.replace("\"stock\": 20", "\"stock\": 1.5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.description").value(org.hamcrest.Matchers.containsString("stock:")));
    }

    @Test
    @DisplayName("PUT /api/products/{id} -> 200 OK, 404 Not Found")
    void testUpdateProduct() throws Exception {
        String updateJson = """
                {
                    "title": "iPhone 15 Pro Max",
                    "description": "Điện thoại thông minh",
                    "price": 32990000,
                    "discountPercentage": 5.0,
                    "stock": 15,
                    "category": "Điện thoại",
                    "brand": "Apple",
                    "thumbnail": "https://example.com/iphone.jpg"
                }
                """;

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(0))
                .andExpect(jsonPath("$.data.title").value("iPhone 15 Pro Max"));

        mockMvc.perform(put("/api/products/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(1));
    }

    @Test
    @DisplayName("DELETE /api/products/{id} -> 200 OK, gọi lại lần 2 -> 404 Not Found")
    void testDeleteProduct() throws Exception {
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(0));

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(1));
    }
    @Test
    void malformedRequestsUseTheCommonErrorResponse() throws Exception {
        mockMvc.perform(get("/api/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(1))
                .andExpect(jsonPath("$.message").value("error.HTTP.400"));

        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(1))
                .andExpect(jsonPath("$.message").value("error.HTTP.400"));
    }

}
