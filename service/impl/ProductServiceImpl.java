package com.shopsphere.shopsphere.service.impl;

import com.shopsphere.shopsphere.categories.Category;
import com.shopsphere.shopsphere.dto.ProductRequestDTO;
import com.shopsphere.shopsphere.dto.ProductResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.model.Product;
import com.shopsphere.shopsphere.repository.ProductRepository;
import com.shopsphere.shopsphere.service.ProductService;
import org.springframework.stereotype.Service;
import com.shopsphere.shopsphere.categories.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

   public ProductServiceImpl(ProductRepository productRepository,CategoryRepository categoryRepository){
        this.productRepository=productRepository;
        this.categoryRepository=categoryRepository;
    }

    @Override
    public List<ProductResponseDTO> getAllProducts() {

        List<Product> products = productRepository.findAll();

        return products.stream()
                .map(this::mapToResponseDTO)
                .toList();
    }


    @Override
    public ProductResponseDTO createProduct(ProductRequestDTO productRequestDTO) {

       Category category=categoryRepository.findById(productRequestDTO.getCategoryId())
               .orElseThrow(()->new ResourceNotFoundException(
                       "Category is not found with ID:" + productRequestDTO.getCategoryId()
               ));
        Product product = new Product();
        product.setName(productRequestDTO.getName());
        product.setDescription(productRequestDTO.getDescription());
        product.setPrice(productRequestDTO.getPrice());
        product.setStockQuantity(productRequestDTO.getStockQuantity());
        product.setImageUrl(productRequestDTO.getImageUrl());

        product.setCategory(category);

        Product savedProduct = productRepository.save(product);
        return mapToResponseDTO(savedProduct);

    }

    @Override
    public ProductResponseDTO getProductById(Integer id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id));

        return mapToResponseDTO(product);
    }

    @Override
    public ProductResponseDTO updateProduct(Integer id, ProductRequestDTO productRequestDTO) {
        Product product=productRepository.findById(id).orElseThrow(()->new ResourceNotFoundException(
                "Product Not Found With Id"+id
        ));

        Category category=categoryRepository.findById(productRequestDTO.getCategoryId())
                        .orElseThrow(()->new ResourceNotFoundException(
                                "Category Not Found with Id"+id
                        ));
        product.setName(productRequestDTO.getName());
        product.setDescription(productRequestDTO.getDescription());
        product.setStockQuantity(productRequestDTO.getStockQuantity());
        product.setPrice(productRequestDTO.getPrice());
        product.setImageUrl(productRequestDTO.getImageUrl());
        product.setCategory(category);
        Product savedProduct = productRepository.save(product);

        return mapToResponseDTO(savedProduct);
     }


     @Override
    public void deleteProduct(Integer id){
       Product product=productRepository.findById(id).orElseThrow(()->new ResourceNotFoundException(
               "Product is not found with given Id"+id
       ));

       productRepository.delete(product);
    }

    private ProductResponseDTO mapToResponseDTO(Product product) {

        ProductResponseDTO dto = new ProductResponseDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setImageUrl(product.getImageUrl());

        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }

        return dto;
    }

    @Override
    public Page<ProductResponseDTO> getAllProducts(Pageable pageable){
       Page<Product> productPage=productRepository.findAll(pageable);

        return productPage.map(this::mapToResponseDTO);
    }

}
