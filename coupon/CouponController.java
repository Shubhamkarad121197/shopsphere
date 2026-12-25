
package com.shopsphere.shopsphere.coupon;

import com.shopsphere.shopsphere.dto.CouponRequestDTO;
import com.shopsphere.shopsphere.dto.CouponResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    // Get coupon by code
    @GetMapping("/{couponCode}")
    public ResponseEntity<CouponResponseDTO> getCouponByCode(
            @PathVariable String couponCode) {

        return ResponseEntity.ok(
                couponService.getCouponByCode(couponCode)
        );
    }

    // Get all active coupons
    @GetMapping("/active")
    public ResponseEntity<List<CouponResponseDTO>> getAllActiveCoupons() {

        return ResponseEntity.ok(
                couponService.getAllActiveCoupons()
        );
    }

    // Create coupon
    @PostMapping
    public ResponseEntity<CouponResponseDTO> createCoupon(
            @Valid @RequestBody CouponRequestDTO request) {

        CouponResponseDTO response = couponService.createCoupon(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
