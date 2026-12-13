package com.shopsphere.shopsphere.cart;

import com.shopsphere.shopsphere.dto.CartRequestDTO;
import com.shopsphere.shopsphere.dto.CartResponseDTO;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    public CartController(
            CartService cartService,
            UserRepository userRepository) {
        this.cartService = cartService;
        this.userRepository = userRepository;
    }
    private Integer getLoggedInUserId(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return user.getId();
    }

    // Add product to cart
    @PostMapping("/items")
    public ResponseEntity<CartResponseDTO> addToCart(
            Authentication authentication,
            @Valid @RequestBody CartRequestDTO requestDTO) {

        Integer userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                cartService.addToCart(userId, requestDTO));
    }

    // Get logged-in user's cart
    @GetMapping
    public ResponseEntity<CartResponseDTO> getMyCart(
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                cartService.getMyCart(userId));
    }

    // Remove one item
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<Void> removeCartItem(
            Authentication authentication,
            @PathVariable Integer cartItemId) {

        Integer userId = getLoggedInUserId(authentication);

        cartService.removeItemFromCart(userId, cartItemId);

        return ResponseEntity.noContent().build();
    }

    // Clear entire cart
    @DeleteMapping
    public ResponseEntity<Void> clearCart(
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        cartService.clearCart(userId);

        return ResponseEntity.noContent().build();
    }

    // Update cart item quantity
    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponseDTO> updateCartItem(
            Authentication authentication,
            @PathVariable Integer cartItemId,
            @RequestParam Integer quantity) {

        Integer userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                cartService.updateCartItem(userId, cartItemId, quantity)
        );
    }

}
