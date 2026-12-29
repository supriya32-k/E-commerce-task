package com.hcl.spring_demo;

import com.hcl.spring_demo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void fullCrudPaginationSearchAndCategoryFlow() throws Exception {
        String createPayload = """
                {
                  "title": "Fjallraven - Foldsack No. 1 Backpack",
                  "price": 109.95,
                  "description": "Your perfect pack for everyday use and walks in the forest.",
                  "category": "men's clothing",
                  "image": "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_t.png",
                  "rating": { "rate": 3.9, "count": 120 }
                }
                """;

        String createdBody = mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.externalId").doesNotExist())
                .andExpect(jsonPath("$.rating.rate").value(3.9))
                .andExpect(jsonPath("$.rating.count").value(120))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode created = objectMapper.readTree(createdBody);
        int id = created.get("id").asInt();

        // Create second product for pagination & categories
        String secondPayload = """
                {
                  "title": "WD 2TB Elements Portable External Hard Drive",
                  "price": 64.0,
                  "description": "USB 3.0 and USB 2.0 Compatibility Fast data transfers.",
                  "category": "electronics",
                  "image": "https://fakestoreapi.com/img/61IBBVJvSDL._AC_SY879_t.png",
                  "rating": { "rate": 3.3, "count": 203 }
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondPayload))
                .andExpect(status().isCreated());

        // Get All
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // Get By ID
        mockMvc.perform(get("/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fjallraven - Foldsack No. 1 Backpack"));

        // Pagination sorted by price desc
        mockMvc.perform(get("/products/pagination?page=0&size=1&sortBy=price&direction=desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].price").value(109.95))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        // Categories & filter
        mockMvc.perform(get("/products/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("electronics"))
                .andExpect(jsonPath("$[1]").value("men's clothing"));

        mockMvc.perform(get("/products/category/electronics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Search contains
        mockMvc.perform(get("/products/search/contains?title=backpack"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Update
        String updatePayload = """
                {
                  "title": "Fjallraven Backpack Updated",
                  "price": 129.95,
                  "description": "Updated waterproof description.",
                  "category": "men's clothing",
                  "image": "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_t.png",
                  "rating": { "rate": 4.5, "count": 150 }
                }
                """;

        mockMvc.perform(put("/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fjallraven Backpack Updated"))
                .andExpect(jsonPath("$.price").value(129.95))
                .andExpect(jsonPath("$.rating.rate").value(4.5));

        // Delete
        mockMvc.perform(delete("/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Product deleted successfully"));

        // Confirm deleted -> 404
        mockMvc.perform(get("/products/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
