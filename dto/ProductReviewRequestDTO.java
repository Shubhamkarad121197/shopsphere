package com.shopsphere.shopsphere.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProductReviewRequestDTO {
    @NotNull(message="Rating is required")
    @Min(value=1,message="Rating must be atleast 1")
    @Max(value=5,message="Rating cannot exceed 5")
    private Integer rating;

    @Size(max=1000,message="comment cannot exceed 1000 characters")
    private String comment;

    @NotNull(message="Product Id is required")
    private Integer productId;

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }
}
