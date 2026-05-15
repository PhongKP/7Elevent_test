package com.example.seveneleventest.services;

import com.example.seveneleventest.dtos.ProductCreate;
import com.example.seveneleventest.dtos.ProductResponse;
import com.example.seveneleventest.dtos.ProductUpdate;
import com.example.seveneleventest.entity.Product;
import com.example.seveneleventest.entity.enums.ProductStatus;
import com.example.seveneleventest.repository.ProductRepository;
import com.example.seveneleventest.services.IServices.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public Page<ProductResponse> findAll(int page, int size) {
        try {
            if (page <= 0) page = 1;
            if (size <= 0) return null;
            Pageable pageable = PageRequest.of(page-1, size, Sort.by("createdAt").descending());
            Page<Product> products = productRepository.findByStatusAndStockQuantityGreaterThan(ProductStatus.ACTIVE,
                    0L,
                    pageable
            );
            return products.map(this::mapToResponse);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new RuntimeException("Cannot find products", ex);
        }
    }

    @Override
    public Page<ProductResponse> getAllManagedProducts(int page, int size) {
        try {
            if (page <= 0) page = 1;
            if (size <= 0) return null;
            Pageable pageable = PageRequest.of(page-1, size, Sort.by("createdAt").descending());
            Page<Product> products = productRepository.findAll(pageable);
            return products.map(this::mapToResponse);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new RuntimeException("Cannot find products", ex);
        }
    }

    @Override
    public ProductResponse save(ProductCreate dto) {
        try {
            Product entity = new Product();
            entity.setProductCode(CreateProductCode());
            entity.setProductName(dto.getName());
            entity.setDescription(dto.getDescription());
            entity.setPrice(dto.getPrice());
            entity.setStockQuantity(dto.getStockQuantity());
            entity.setImageUrl(dto.getImageUrl());
            entity.setStatus(ProductStatus.ACTIVE);

            Product savedProduct = productRepository.save(entity);
            return mapToResponse(savedProduct);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new RuntimeException("Cannot save product", ex);
        }
    }

    @Override
    public ProductResponse findByProductCode(String productCode) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return mapToResponse(product);
    }

    @Override
    public ProductResponse updateByProductCode(String productCode, ProductUpdate dto) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found with code: " + productCode));
        try {
            product.setProductName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setPrice(dto.getPrice());
            product.setStockQuantity(dto.getStockQuantity());
            product.setImageUrl(dto.getImageUrl());
            product.setUpdatedAt(LocalDateTime.now());
            Product updated = productRepository.save(product);
            return mapToResponse(updated);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new RuntimeException("Cannot update product", ex);
        }
    }

    @Override
    public void deleteByProductCode(String productCode) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found with code: " + productCode));
        try {
            product.setStatus(ProductStatus.INACTIVE);
            productRepository.save(product);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new RuntimeException("Cannot delete product", ex);
        }
    }

    private String CreateProductCode() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "SP-" + uniquePart;
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .ProductCode(product.getProductCode())
                .name(product.getProductName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .imageUrl(product.getImageUrl())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .Status(String.valueOf(product.getStatus()))
                .build();
    }
}
