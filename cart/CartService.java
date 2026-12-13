package com.shopsphere.shopsphere.cart;

import com.shopsphere.shopsphere.dto.CartRequestDTO;
import com.shopsphere.shopsphere.dto.CartResponseDTO;

public interface CartService {
    CartResponseDTO addToCart(Integer userId, CartRequestDTO requestDTO);
    CartResponseDTO getMyCart(Integer userId);

    CartResponseDTO updateCartItem(
            Integer userId,
            Integer cartItemId,
            Integer quantity
    );

    void removeItemFromCart(Integer userId,Integer cartItemId);
    void clearCart(Integer userId);
}
