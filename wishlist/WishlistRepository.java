
package com.shopsphere.shopsphere.wishlist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Integer> {

    List<Wishlist> findByUser_Id(Integer userId);

    Optional<Wishlist> findByUser_IdAndProduct_Id(
            Integer userId,
            Integer productId
    );

    Optional<Wishlist> findByIdAndUser_Id(
            Integer wishlistId,
            Integer userId
    );
}
