package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.dto.FakeStoreProductDto;
import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.service.FakeStoreService;
import com.hcl.spring_demo.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final FakeStoreService fakeStoreService;

    public ProductController(ProductService productService, FakeStoreService fakeStoreService) {
        this.productService = productService;
        this.fakeStoreService = fakeStoreService;
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        Product savedProduct = productService.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Integer id,
                                                 @Valid @RequestBody Product product) {
        return ResponseEntity.ok(productService.updateProduct(id, product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteProductById(@PathVariable Integer id) {
        productService.deleteProduct(id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Product deleted successfully");
        response.put("id", id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProductByTitle(@RequestParam String title) {
        return ResponseEntity.ok(productService.searchByTitle(title));
    }

    @GetMapping("/search/contains")
    public ResponseEntity<List<Product>> searchProductByTitleContaining(@RequestParam String title) {
        return ResponseEntity.ok(productService.searchByTitleContaining(title));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(productService.getAllCategories());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.getProductsByCategory(category));
    }

    @GetMapping("/pagination")
    public ResponseEntity<Page<Product>> getProductsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(productService.getProductsPaginated(page, size, sortBy, direction));
    }

    @GetMapping("/fakestore")
    public ResponseEntity<List<FakeStoreProductDto>> getLiveFakeStoreProducts() {
        return ResponseEntity.ok(fakeStoreService.fetchAllProducts());
    }

    @GetMapping("/fakestore/{id}")
    public ResponseEntity<FakeStoreProductDto> getLiveFakeStoreProductById(@PathVariable Integer id) {
        return ResponseEntity.ok(fakeStoreService.fetchProductById(id));
    }

    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> syncProductsFromFakeStore() {
        return ResponseEntity.ok(productService.syncFromFakeStore());
    }
}
