package com.shopsphere.shopsphere.service;

import com.shopsphere.shopsphere.dto.ProductRequestDTO;
import com.shopsphere.shopsphere.dto.ProductResponseDTO;
import com.shopsphere.shopsphere.model.Product;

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
}
