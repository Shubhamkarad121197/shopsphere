package com.shopsphere.shopsphere.dto;

import jakarta.validation.constraints.NotNull;

public class WishlistRequestDTO {
    @NotNull
    private Integer productId;

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }
}
