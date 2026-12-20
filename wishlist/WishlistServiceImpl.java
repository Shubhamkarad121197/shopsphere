package com.shopsphere.shopsphere.wishlist;

import com.shopsphere.shopsphere.dto.WishlistRequestDTO;
import com.shopsphere.shopsphere.dto.WishlistResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.model.Product;
import com.shopsphere.shopsphere.repository.ProductRepository;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WishlistServiceImpl implements WishlistService {
    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public WishlistServiceImpl(WishlistRepository wishlistRepository,ProductRepository productRepository,UserRepository userRepository){
        this.wishlistRepository=wishlistRepository;
        this.productRepository=productRepository;
        this.userRepository=userRepository;
    }


    @Override
    public WishlistResponseDTO addToWishlist(WishlistRequestDTO wishlistRequestDTO, Integer userId) {

        Integer productId = wishlistRequestDTO.getProductId();

        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Find product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        // Check whether product already exists in wishlist
        Optional<Wishlist> existingWishlistItem =
                wishlistRepository.findByUser_IdAndProduct_Id(userId, productId);

        if (existingWishlistItem.isPresent()) {
            throw new IllegalStateException("Product already exists in wishlist");
        }

        // Create wishlist
        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);
        wishlist.setProduct(product);

        // Save wishlist
        Wishlist savedWishlist = wishlistRepository.save(wishlist);

        // Prepare response DTO
        WishlistResponseDTO responseDTO = new WishlistResponseDTO();

        responseDTO.setWishListId(savedWishlist.getId());
        responseDTO.setProductId(savedWishlist.getProduct().getId());
        responseDTO.setProductName(savedWishlist.getProduct().getName());
        responseDTO.setPrice(savedWishlist.getProduct().getPrice());
        responseDTO.setImageUrl(savedWishlist.getProduct().getImageUrl());
        responseDTO.setCreatedAt(savedWishlist.getCreatedAt());

        return responseDTO;
    }

    @Override
    public List<WishlistResponseDTO> getMyWishList(Integer userId) {
        List<Wishlist> wishListItems=wishlistRepository.findByUser_Id(userId);
        return wishListItems.stream().map(wishlist-> {
            WishlistResponseDTO responseDTO = new WishlistResponseDTO();
            responseDTO.setProductName(wishlist.getProduct().getName());
            responseDTO.setProductId(wishlist.getProduct().getId());
            responseDTO.setWishListId(wishlist.getId());
            responseDTO.setPrice(wishlist.getProduct().getPrice());
            responseDTO.setImageUrl(wishlist.getProduct().getImageUrl());
            responseDTO.setCreatedAt(wishlist.getCreatedAt());

            return responseDTO;

        }).toList();
    }

    @Override
    public void removeFromWishlist(Integer wishlistId, Integer userId) {

        Wishlist wishlist = wishlistRepository
                .findByIdAndUser_Id(wishlistId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Wishlist item not found with ID: " + wishlistId
                ));

        wishlistRepository.delete(wishlist);
    }
}
