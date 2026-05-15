package com.example.seveneleventest.repository;

import com.example.seveneleventest.entity.Product;
import com.example.seveneleventest.entity.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductCode(String productCode);
    Page<Product> findByStatusAndStockQuantityGreaterThan(ProductStatus status, Long quantity, Pageable pageable);
}
