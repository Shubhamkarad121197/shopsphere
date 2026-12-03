package com.shopsphere.shopsphere.service;

import com.shopsphere.shopsphere.dto.ProductRequestDTO;
import com.shopsphere.shopsphere.dto.ProductResponseDTO;
import com.shopsphere.shopsphere.model.Product;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    List<ProductResponseDTO> getAllProducts();
    ProductResponseDTO createProduct(ProductRequestDTO productRequestDto);

    ProductResponseDTO getProductById(Integer id);

    ProductResponseDTO updateProduct(Integer id, ProductRequestDTO productRequestDTO);

    void deleteProduct(Integer id);

    Page<ProductResponseDTO> getAllProducts(Pageable pageable);

    Page<ProductResponseDTO>searchProducts(String keyword, Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice,Boolean inStock,Pageable pageable);
}
