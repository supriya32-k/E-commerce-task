package com.hcl.spring_demo.service;

import com.hcl.spring_demo.dto.FakeStoreProductDto;
import com.hcl.spring_demo.exception.ProductNotFoundException;
import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.model.Rating;
import com.hcl.spring_demo.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ProductService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "title", "price", "category", "rating.rate", "rating.count"
    );

    private final ProductRepository productRepository;
    private final FakeStoreService fakeStoreService;

    public ProductService(ProductRepository productRepository, FakeStoreService fakeStoreService) {
        this.productRepository = productRepository;
        this.fakeStoreService = fakeStoreService;
    }

    public Product createProduct(Product product) {
        product.setId(null);
        product.setExternalId(null);
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));
    }

    public Product updateProduct(Integer id, Product updatedProduct) {
        Product existingProduct = getProductById(id);
        existingProduct.setTitle(updatedProduct.getTitle());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setImage(updatedProduct.getImage());
        if (updatedProduct.getRating() != null) {
            existingProduct.setRating(new Rating(
                    updatedProduct.getRating().getRate(),
                    updatedProduct.getRating().getCount()
            ));
        } else {
            existingProduct.setRating(null);
        }
        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Integer id) {
        Product existingProduct = getProductById(id);
        productRepository.delete(existingProduct);
    }

    public List<Product> searchByTitle(String title) {
        return productRepository.findByTitle(title);
    }

    public List<Product> searchByTitleContaining(String title) {
        return productRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<String> getAllCategories() {
        return productRepository.findAllCategories();
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }

    public Page<Product> getProductsPaginated(int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new IllegalArgumentException("Page index must be 0 or greater");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sortBy field '" + sortBy + "'. Allowed values: " + ALLOWED_SORT_FIELDS);
        }
        Sort.Direction sortDirection;
        if ("asc".equalsIgnoreCase(direction)) {
            sortDirection = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(direction)) {
            sortDirection = Sort.Direction.DESC;
        } else {
            throw new IllegalArgumentException("Invalid sort direction '" + direction + "'. Use 'asc' or 'desc'");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        return productRepository.findAll(pageable);
    }

    @Transactional
    public Map<String, Object> syncFromFakeStore() {
        List<FakeStoreProductDto> externalProducts = fakeStoreService.fetchAllProducts();
        List<Product> savedProducts = new ArrayList<>();
        int createdCount = 0;
        int updatedCount = 0;

        for (FakeStoreProductDto dto : externalProducts) {
            Product product = productRepository.findByExternalId(dto.getId())
                    .orElse(null);

            if (product == null) {
                product = new Product();
                product.setExternalId(dto.getId());
                createdCount++;
            } else {
                updatedCount++;
            }

            product.setTitle(dto.getTitle());
            product.setPrice(dto.getPrice());
            product.setDescription(dto.getDescription());
            product.setCategory(dto.getCategory());
            product.setImage(dto.getImage());
            if (dto.getRating() != null) {
                product.setRating(new Rating(dto.getRating().getRate(), dto.getRating().getCount()));
            } else {
                product.setRating(null);
            }

            savedProducts.add(productRepository.save(product));
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Synced products from FakeStore API");
        response.put("totalSynced", savedProducts.size());
        response.put("created", createdCount);
        response.put("updated", updatedCount);
        response.put("products", savedProducts);
        return response;
    }
}
