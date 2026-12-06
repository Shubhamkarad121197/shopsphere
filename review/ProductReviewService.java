package com.shopsphere.shopsphere.review;

import com.shopsphere.shopsphere.dto.ProductReviewRequestDTO;
import com.shopsphere.shopsphere.dto.ProductReviewResponseDTO;

import java.util.List;

public interface ProductReviewService {
    ProductReviewResponseDTO createReview(ProductReviewRequestDTO requestDTO);
    List<ProductReviewResponseDTO> getReviewsByProductId(
            Integer id
    );
    Double getReviewAverageRating(Integer productId);
    Long getTotalReviews(Integer productId);
}
