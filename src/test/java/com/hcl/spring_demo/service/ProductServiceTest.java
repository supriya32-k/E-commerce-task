package com.hcl.spring_demo.service;

import com.hcl.spring_demo.dto.FakeStoreProductDto;
import com.hcl.spring_demo.exception.ProductNotFoundException;
import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.model.Rating;
import com.hcl.spring_demo.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private FakeStoreService fakeStoreService;

    @InjectMocks
    private ProductService productService;

    @Test
    void getProductById_Missing_ThrowsProductNotFoundException() {
        when(productRepository.findById(42)).thenReturn(Optional.empty());
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(42));
    }

    @Test
    void getProductsPaginated_InvalidSortField_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.getProductsPaginated(0, 5, "unknownField", "asc"));
    }

    @Test
    void getProductsPaginated_InvalidDirection_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.getProductsPaginated(0, 5, "id", "sideways"));
    }

    @Test
    void syncFromFakeStore_CreatesNewAndUpdatesExisting() {
        FakeStoreProductDto first = new FakeStoreProductDto(
                1, "Product 1", 10.0, "Desc 1", "electronics",
                "https://fakestoreapi.com/img/1.png", new Rating(4.0, 10)
        );
        FakeStoreProductDto second = new FakeStoreProductDto(
                2, "Product 2", 20.0, "Desc 2", "jewelery",
                "https://fakestoreapi.com/img/2.png", new Rating(4.8, 50)
        );

        Product existing = new Product(10, "Old Product 1", 5.0, "Old", "electronics",
                "https://fakestoreapi.com/img/old.png", new Rating(3.0, 5));
        existing.setExternalId(1);

        when(fakeStoreService.fetchAllProducts()).thenReturn(List.of(first, second));
        when(productRepository.findByExternalId(1)).thenReturn(Optional.of(existing));
        when(productRepository.findByExternalId(2)).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<String, Object> result = productService.syncFromFakeStore();

        assertEquals(2, result.get("totalSynced"));
        assertEquals(1, result.get("created"));
        assertEquals(1, result.get("updated"));
    }
}
