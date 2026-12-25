
package com.shopsphere.shopsphere.coupon;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Integer> {

    Optional<Coupon> findByCode(String code);

    List<Coupon> findByActiveTrue();

    Optional<Coupon> findByCodeAndActiveTrue(String code);

    boolean existsByCode(String code);
}
