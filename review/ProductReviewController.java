package com.shopsphere.shopsphere.review;


import com.shopsphere.shopsphere.dto.ProductReviewRequestDTO;
import com.shopsphere.shopsphere.dto.ProductReviewResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ProductReviewController {
    private final ProductReviewService productReviewService;

    public ProductReviewController(ProductReviewService productReviewService){
        this.productReviewService=productReviewService;
    }


    @PostMapping
    public ResponseEntity<ProductReviewResponseDTO> createReview(
            @Valid @RequestBody ProductReviewRequestDTO productReviewRequestDTO
            ){
        ProductReviewResponseDTO response=productReviewService.createReview(productReviewRequestDTO);

        return new ResponseEntity<>(response, HttpStatus.CREATED);

    }

    @GetMapping("/product/{productId}")
    public List<ProductReviewResponseDTO> getReview(@PathVariable Integer productId){
        return productReviewService.getReviewsByProductId(productId);
    }

    @GetMapping("/product/{productId}/average-rating")
    public Double getReviewAverageRating(@PathVariable Integer productId){
        return productReviewService.getReviewAverageRating(productId);
    }

    @GetMapping("/product/{productId}/total-reviews")
    public Long getTotalReviews(@PathVariable Integer productId){
        return productReviewService.getTotalReviews(productId);
    }

}
