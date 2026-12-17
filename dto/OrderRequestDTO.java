package com.shopsphere.shopsphere.dto;


import jakarta.validation.constraints.NotNull;

public class OrderRequestDTO {
    @NotNull(message="Address Id not Found")
    private Integer addressId;




    public Integer getAddressId() {
        return addressId;
    }

    public void setAddressId(Integer addressId) {
        this.addressId = addressId;
    }


}
