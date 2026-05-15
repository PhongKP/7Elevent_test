package com.example.seveneleventest.services.IServices;

import com.example.seveneleventest.dtos.ProductCreate;
import com.example.seveneleventest.dtos.ProductResponse;
import com.example.seveneleventest.dtos.ProductUpdate;
import org.springframework.data.domain.Page;


public interface ProductService {
    // Order Screen Just ACTIVE Product and Stock Quantity > 0
    Page<ProductResponse> findAll(int page, int size);
    // Managed Product Screen All Status
    Page<ProductResponse> getAllManagedProducts(int page, int size);
    ProductResponse save(ProductCreate dto);
    ProductResponse findByProductCode(String productCode);
    ProductResponse updateByProductCode(String productCode, ProductUpdate dto);
    void deleteByProductCode(String productCode);
}
