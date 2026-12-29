package com.hcl.spring_demo.repository;

import com.hcl.spring_demo.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    Optional<Product> findByExternalId(Integer externalId);

    List<Product> findByTitle(String title);

    List<Product> findByTitleContainingIgnoreCase(String title);

    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByPrice(Double price);

    @Query("SELECT DISTINCT p.category FROM Product p ORDER BY p.category ASC")
    List<String> findAllCategories();
}
