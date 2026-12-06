package com.shopsphere.shopsphere.service.impl;


import com.shopsphere.shopsphere.dto.ProductReviewRequestDTO;
import com.shopsphere.shopsphere.dto.ProductReviewResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.model.Product;
import com.shopsphere.shopsphere.repository.ProductRepository;
import com.shopsphere.shopsphere.review.ProductReview;
import com.shopsphere.shopsphere.review.ProductReviewRepository;
import com.shopsphere.shopsphere.review.ProductReviewService;


import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductReviewServiceImpl implements ProductReviewService {
    private final ProductReviewRepository productReviewRepository;
    private final ProductRepository productRepository;

    public ProductReviewServiceImpl(ProductReviewRepository productReviewRepository,ProductRepository productRepository){
        this.productReviewRepository=productReviewRepository;
        this.productRepository=productRepository;
    }

    private ProductReviewResponseDTO mapToResponseDTO(ProductReview savedReview) {
        ProductReviewResponseDTO dto=new ProductReviewResponseDTO();
        dto.setId(savedReview.getId());
        dto.setRating(savedReview.getRating());
        dto.setComment(savedReview.getComment());
        dto.setCreatedAt(savedReview.getCreatedAt());
        dto.setProductId(savedReview.getProduct().getId());

        return dto;
    }
    @Override
    public ProductReviewResponseDTO createReview(ProductReviewRequestDTO requestDTO) {
        Product product=productRepository.findById(requestDTO.getProductId()).orElseThrow(()->
                new ResourceNotFoundException("Product Not Found"));

        ProductReview review=new ProductReview();
        review.setRating(requestDTO.getRating());
        review.setComment(requestDTO.getComment());
        review.setCreatedAt(LocalDateTime.now());
        review.setProduct(product);

        ProductReview savedReview=productReviewRepository.save(review);


        return mapToResponseDTO(savedReview);
    }



    @Override
    public List<ProductReviewResponseDTO> getReviewsByProductId(Integer productId) {
        productRepository.findById(productId).orElseThrow(()->
                new ResourceNotFoundException("Product Not Found"));
        return productReviewRepository.findByProductId(productId).stream().map(this::mapToResponseDTO).toList();
    }

    @Override
    public Double getReviewAverageRating(Integer productId){
        productRepository.findById(productId).orElseThrow(()->
                new ResourceNotFoundException("Product is not found for this id"));

        return productReviewRepository.findAverageRatingByProductId(productId);
    }

    @Override
    public Long getTotalReviews(Integer productId){
        productRepository.findById(productId).orElseThrow(()->
                new ResourceNotFoundException("Product is not found"));

        return productReviewRepository.countByProductId(productId);
    }

}
