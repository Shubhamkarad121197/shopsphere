
package com.shopsphere.shopsphere.dto;

import jakarta.validation.constraints.NotNull;

public class OrderRequestDTO {

    @NotNull(message = "Address ID is required")
    private Integer addressId;

    private String couponCode;

    public Integer getAddressId() {
        return addressId;
    }

    public void setAddressId(Integer addressId) {
        this.addressId = addressId;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }
}
