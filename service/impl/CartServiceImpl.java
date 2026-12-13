package com.shopsphere.shopsphere.service.impl;

import com.shopsphere.shopsphere.cart.*;
import com.shopsphere.shopsphere.dto.*;
import com.shopsphere.shopsphere.model.Product;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;
import com.shopsphere.shopsphere.repository.ProductRepository;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    public CartResponseDTO addToCart(Integer userId, CartRequestDTO requestDTO) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Product product = productRepository.findById(requestDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (product.getStockQuantity() < requestDTO.getQuantity()) {
            throw new IllegalArgumentException("Insufficient product stock");
        }

        LocalDateTime now = LocalDateTime.now();

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    newCart.setCreatedAt(now);
                    newCart.setUpdatedAt(now);
                    return cartRepository.save(newCart);
                });

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(null);

        if (cartItem != null) {

            int newQuantity = cartItem.getQuantity() + requestDTO.getQuantity();

            if (newQuantity > product.getStockQuantity()) {
                throw new IllegalArgumentException("Insufficient product stock");
            }

            cartItem.setQuantity(newQuantity);

        } else {

            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(requestDTO.getQuantity());
            cartItem.setPrice(product.getPrice());
        }

        cartItemRepository.save(cartItem);

        cart.setUpdatedAt(now);
        cartRepository.save(cart);

        return mapToCartResponseDTO(cart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDTO getMyCart(Integer userId) {

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        return mapToCartResponseDTO(cart);
    }

    @Override
    public CartResponseDTO updateCartItem(
            Integer userId,
            Integer cartItemId,
            Integer quantity) {

        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new ResourceNotFoundException("Cart item not found");
        }

        if (quantity > cartItem.getProduct().getStockQuantity()) {
            throw new IllegalArgumentException("Insufficient product stock");
        }

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        return mapToCartResponseDTO(cart);
    }



    @Override
    public void removeItemFromCart(Integer userId, Integer cartItemId) {

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new ResourceNotFoundException("Cart item not found");
        }

        cartItemRepository.delete(cartItem);
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    @Override
    public void clearCart(Integer userId) {

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());

        cartItemRepository.deleteAll(items);

        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    private CartResponseDTO mapToCartResponseDTO(Cart cart) {

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        List<CartItemResponseDTO> itemDTOs = cartItems.stream()
                .map(item -> {

                    CartItemResponseDTO dto = new CartItemResponseDTO();

                    dto.setCartItemId(item.getId());
                    dto.setProductId(item.getProduct().getId());
                    dto.setProductName(item.getProduct().getName());
                    dto.setImageUrl(item.getProduct().getImageUrl());
                    dto.setPrice(item.getPrice());
                    dto.setQuantity(item.getQuantity());

                    BigDecimal subtotal = item.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));

                    dto.setSubTotal(subtotal);

                    return dto;
                })
                .toList();

        BigDecimal totalAmount = itemDTOs.stream()
                .map(CartItemResponseDTO::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CartResponseDTO responseDTO = new CartResponseDTO();

        responseDTO.setCartId(cart.getId());
        responseDTO.setItems(itemDTOs);
        responseDTO.setTotalAmounts(totalAmount);

        return responseDTO;
    }
}