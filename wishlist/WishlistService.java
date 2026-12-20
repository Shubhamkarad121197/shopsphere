package com.shopsphere.shopsphere.wishlist;

import com.shopsphere.shopsphere.dto.WishlistRequestDTO;
import com.shopsphere.shopsphere.dto.WishlistResponseDTO;

import java.util.List;

public interface WishlistService {
    WishlistResponseDTO addToWishlist(WishlistRequestDTO wishlistRequestDTO, Integer userId);
    List<WishlistResponseDTO> getMyWishList(Integer userId);
    void removeFromWishlist(Integer wishlistId,Integer userId);

}
