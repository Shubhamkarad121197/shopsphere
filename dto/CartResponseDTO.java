package com.shopsphere.shopsphere.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartResponseDTO {
    private Integer cartId;
    private List<CartItemResponseDTO> items;
    private BigDecimal totalAmounts;

    public Integer getCartId() {
        return cartId;
    }

    public void setCartId(Integer cartId) {
        this.cartId = cartId;
    }

    public List<CartItemResponseDTO> getItems() {
        return items;
    }

    public void setItems(List<CartItemResponseDTO> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmounts() {
        return totalAmounts;
    }

    public void setTotalAmounts(BigDecimal totalAmounts) {
        this.totalAmounts = totalAmounts;
    }
}
