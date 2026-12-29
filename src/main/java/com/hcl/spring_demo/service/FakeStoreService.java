package com.hcl.spring_demo.service;

import com.hcl.spring_demo.dto.FakeStoreProductDto;
import com.hcl.spring_demo.exception.ExternalApiException;
import com.hcl.spring_demo.exception.ProductNotFoundException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collections;
import java.util.List;

@Service
public class FakeStoreService {

    private final RestClient fakeStoreRestClient;

    public FakeStoreService(RestClient fakeStoreRestClient) {
        this.fakeStoreRestClient = fakeStoreRestClient;
    }

    public List<FakeStoreProductDto> fetchAllProducts() {
        try {
            List<FakeStoreProductDto> products = fakeStoreRestClient.get()
                    .uri("/products")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return products != null ? products : Collections.emptyList();
        } catch (RestClientException ex) {
            throw new ExternalApiException("Failed to fetch products from FakeStore API", ex);
        }
    }

    public FakeStoreProductDto fetchProductById(Integer id) {
        try {
            FakeStoreProductDto product = fakeStoreRestClient.get()
                    .uri("/products/{id}", id)
                    .retrieve()
                    .body(FakeStoreProductDto.class);
            if (product == null || product.getId() == null) {
                throw new ProductNotFoundException("Product not found in FakeStore API with id " + id);
            }
            return product;
        } catch (ProductNotFoundException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new ExternalApiException("Failed to fetch product with id " + id + " from FakeStore API", ex);
        }
    }
}
