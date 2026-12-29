package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.dto.FakeStoreProductDto;
import com.hcl.spring_demo.exception.ExternalApiException;
import com.hcl.spring_demo.exception.GlobalExceptionHandler;
import com.hcl.spring_demo.exception.ProductNotFoundException;
import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.model.Rating;
import com.hcl.spring_demo.service.FakeStoreService;
import com.hcl.spring_demo.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private FakeStoreService fakeStoreService;

    private Product sampleProduct() {
        Product product = new Product(
                1,
                "Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops",
                109.95,
                "Your perfect pack for everyday use and walks in the forest.",
                "men's clothing",
                "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_t.png",
                new Rating(3.9, 120)
        );
        product.setExternalId(1);
        return product;
    }

    @Test
    void createProduct_ValidPayload_ReturnsCreatedWithFakeStoreSchema() throws Exception {
        when(productService.createProduct(any(Product.class))).thenReturn(sampleProduct());

        String json = """
                {
                  "title": "Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops",
                  "price": 109.95,
                  "description": "Your perfect pack for everyday use and walks in the forest.",
                  "category": "men's clothing",
                  "image": "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_t.png",
                  "rating": { "rate": 3.9, "count": 120 }
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.externalId").doesNotExist())
                .andExpect(jsonPath("$.title").value("Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops"))
                .andExpect(jsonPath("$.price").value(109.95))
                .andExpect(jsonPath("$.category").value("men's clothing"))
                .andExpect(jsonPath("$.rating.rate").value(3.9))
                .andExpect(jsonPath("$.rating.count").value(120));
    }

    @Test
    void createProduct_InvalidPayload_ReturnsBadRequestWithValidationErrors() throws Exception {
        String invalidJson = """
                {
                  "title": "",
                  "price": -5,
                  "description": "",
                  "category": "",
                  "image": "invalid-url",
                  "rating": { "rate": 6.0, "count": -1 }
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.price").exists())
                .andExpect(jsonPath("$.validationErrors.description").exists())
                .andExpect(jsonPath("$.validationErrors.category").exists())
                .andExpect(jsonPath("$.validationErrors.image").exists())
                .andExpect(jsonPath("$.validationErrors['rating.rate']").exists())
                .andExpect(jsonPath("$.validationErrors['rating.count']").exists());
    }

    @Test
    void getAllProducts_ReturnsOk() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of(sampleProduct()));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].rating.rate").value(3.9));
    }

    @Test
    void getProductById_NotFound_Returns404() throws Exception {
        when(productService.getProductById(99)).thenThrow(new ProductNotFoundException("Product not found with id 99"));

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Product not found with id 99"));
    }

    @Test
    void getProductById_InvalidType_Returns400() throws Exception {
        mockMvc.perform(get("/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void updateProduct_ValidPayload_ReturnsOk() throws Exception {
        when(productService.updateProduct(eq(1), any(Product.class))).thenReturn(sampleProduct());

        String json = """
                {
                  "title": "Updated Backpack",
                  "price": 119.95,
                  "description": "Updated description",
                  "category": "men's clothing",
                  "image": "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_t.png",
                  "rating": { "rate": 4.2, "count": 130 }
                }
                """;

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deleteProduct_ExistingId_ReturnsOk() throws Exception {
        doNothing().when(productService).deleteProduct(1);

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Product deleted successfully"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deleteProduct_MissingId_Returns404() throws Exception {
        doThrow(new ProductNotFoundException("Product not found with id 99"))
                .when(productService).deleteProduct(99);

        mockMvc.perform(delete("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getProductsPaginated_ReturnsPage() throws Exception {
        Page<Product> page = new PageImpl<>(List.of(sampleProduct()), PageRequest.of(0, 5), 1);
        when(productService.getProductsPaginated(0, 5, "id", "asc")).thenReturn(page);

        mockMvc.perform(get("/products/pagination?page=0&size=5&sortBy=id&direction=asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    void getProductsPaginated_InvalidParams_Returns400() throws Exception {
        when(productService.getProductsPaginated(-1, 0, "id", "asc"))
                .thenThrow(new IllegalArgumentException("Page index must be 0 or greater"));

        mockMvc.perform(get("/products/pagination?page=-1&size=0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void syncFromFakeStore_ReturnsOk() throws Exception {
        when(productService.syncFromFakeStore()).thenReturn(Map.of(
                "message", "Synced products from FakeStore API",
                "totalSynced", 1,
                "created", 1,
                "updated", 0,
                "products", List.of(sampleProduct())
        ));

        mockMvc.perform(post("/products/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSynced").value(1));
    }

    @Test
    void getLiveFakeStoreProducts_ExternalFailure_Returns502() throws Exception {
        when(fakeStoreService.fetchAllProducts())
                .thenThrow(new ExternalApiException("Failed to fetch products from FakeStore API"));

        mockMvc.perform(get("/products/fakestore"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502));
    }

    @Test
    void getLiveFakeStoreProductById_ReturnsOk() throws Exception {
        FakeStoreProductDto dto = new FakeStoreProductDto(
                1, "Test Product", 19.99, "Desc", "electronics",
                "https://fakestoreapi.com/img/test.png", new Rating(4.5, 50)
        );
        when(fakeStoreService.fetchProductById(1)).thenReturn(dto);

        mockMvc.perform(get("/products/fakestore/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rating.rate").value(4.5));
    }
}
