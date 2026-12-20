package com.shopsphere.shopsphere.wishlist;

import com.shopsphere.shopsphere.dto.WishlistRequestDTO;
import com.shopsphere.shopsphere.dto.WishlistResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {
    private final WishlistService wishlistService;
    private final UserRepository userRepository;

    public WishlistController(WishlistService wishlistService,UserRepository userRepository){
        this.wishlistService=wishlistService;
        this.userRepository=userRepository;
    }

    private Integer isUserLoggedIn(Authentication authentication){
        String email=authentication.getName();
        User user=userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found"));

        return user.getId();

    }

    @PostMapping
    public WishlistResponseDTO addToWishList(@RequestBody WishlistRequestDTO wishlistRequestDTO, Authentication authentication){
        Integer userId=isUserLoggedIn(authentication);

        return wishlistService.addToWishlist(wishlistRequestDTO,userId);

    }

    @GetMapping
    public List<WishlistResponseDTO> getMyWishlist(Authentication authentication){
        Integer userId=isUserLoggedIn(authentication);
        return wishlistService.getMyWishList(userId);
    }

    @DeleteMapping("/{wishlistId}")
    public void deleteWishlist(Authentication authentication,@PathVariable Integer wishlistId){
        Integer userId=isUserLoggedIn(authentication);
        wishlistService.removeFromWishlist(wishlistId,userId);
    }


}
