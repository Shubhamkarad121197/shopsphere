
package com.shopsphere.shopsphere.coupon;

import com.shopsphere.shopsphere.dto.ApplyCouponRequestDTO;
import com.shopsphere.shopsphere.dto.ApplyCouponResponseDTO;
import com.shopsphere.shopsphere.dto.CouponRequestDTO;
import com.shopsphere.shopsphere.dto.CouponResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;

    public CouponServiceImpl(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    // Get coupon by code
    @Override
    public CouponResponseDTO getCouponByCode(String code) {

        Coupon coupon = couponRepository.findByCodeAndActiveTrue(code)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active Coupon not found: " + code
                        ));

        return mapToResponseDTO(coupon);
    }

    // Get all active coupons
    @Override
    public List<CouponResponseDTO> getAllActiveCoupons() {

        List<Coupon> coupons = couponRepository.findByActiveTrue();

        return coupons.stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    // Create coupon
    @Override
    public CouponResponseDTO createCoupon(CouponRequestDTO request) {

        // Step 1: Validate request
        validateCouponRequest(request);

        // Step 2: Check duplicate coupon code
        boolean existCode = couponRepository.existsByCode(request.getCode());

        if (existCode) {
            throw new IllegalStateException("Coupon code already exists");
        }

        // Step 3: Convert Request DTO into Entity
        Coupon coupon = new Coupon();

        coupon.setCode(request.getCode());
        coupon.setDescription(request.getDescription());
        coupon.setDiscountType(request.getDiscountType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinimumOrderAmount(request.getMinimumOrderAmount());
        coupon.setMaximumDiscountAmount(request.getMaximumDiscountAmount());
        coupon.setExpiryDate(request.getExpiryDate());
        coupon.setUsageLimit(request.getUsageLimit());

        // Step 4: Save entity
        Coupon savedCoupon = couponRepository.save(coupon);

        // Step 5: Convert Entity into Response DTO
        return mapToResponseDTO(savedCoupon);
    }



    @Override
    public ApplyCouponResponseDTO applyCoupon(ApplyCouponRequestDTO requestDTO) {

        // Step 1: Validate request
        if (requestDTO == null ||
                requestDTO.getCouponCode() == null ||
                requestDTO.getCouponCode().isBlank()) {
            throw new IllegalArgumentException("Coupon code is required");
        }

        if (requestDTO.getOrderAmount() == null ||
                requestDTO.getOrderAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Order amount must be greater than zero"
            );
        }

        // Step 2: Find active coupon
        Coupon coupon = couponRepository
                .findByCodeAndActiveTrue(requestDTO.getCouponCode())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active coupon not found: " + requestDTO.getCouponCode()
                        ));

        // Step 3: Validate expiry date
        if (coupon.getExpiryDate() == null ||
                !coupon.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Coupon has expired");
        }

        // Step 4: Validate usage limit
        int usedCount = coupon.getUsedCount() == null
                ? 0 : coupon.getUsedCount();

        if (coupon.getUsageLimit() == null ||
                usedCount >= coupon.getUsageLimit()) {
            throw new IllegalArgumentException(
                    "Coupon usage limit has been exhausted"
            );
        }

        // Step 5: Validate minimum order amount
        BigDecimal orderAmount = requestDTO.getOrderAmount();

        if (coupon.getMinimumOrderAmount() == null ||
                orderAmount.compareTo(coupon.getMinimumOrderAmount()) < 0) {
            throw new IllegalArgumentException(
                    "Order amount does not meet minimum order requirement"
            );
        }

        // Step 6: Validate stored discount configuration
        if (coupon.getDiscountValue() == null ||
                coupon.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0 ||
                coupon.getMaximumDiscountAmount() == null ||
                coupon.getMaximumDiscountAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid coupon discount configuration");
        }

        // Step 7: Calculate discount
        BigDecimal calculatedDiscount;

        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {

            if (coupon.getDiscountValue().compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new IllegalArgumentException(
                        "Percentage discount cannot exceed 100%"
                );
            }

            calculatedDiscount = orderAmount
                    .multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        } else if (coupon.getDiscountType() == DiscountType.FIXED) {

            calculatedDiscount = coupon.getDiscountValue();

        } else {
            throw new IllegalArgumentException("Invalid discount type");
        }

        // Step 8: Apply maximum discount cap
        BigDecimal actualDiscount = calculatedDiscount
                .min(coupon.getMaximumDiscountAmount())
                .min(orderAmount);

        // Step 9: Calculate final amount
        BigDecimal finalAmount = orderAmount.subtract(actualDiscount);

        // Step 10: Prepare response
        ApplyCouponResponseDTO response = new ApplyCouponResponseDTO();

        response.setCouponCode(coupon.getCode());
        response.setOrderAmount(orderAmount);
        response.setDiscountAmount(actualDiscount);
        response.setFinalAmount(finalAmount);
        response.setMessage("Coupon applied successfully");

        return response;
    }

    // Coupon business validation
    private void validateCouponRequest(CouponRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException("Coupon request cannot be null");
        }

        // Validate coupon code
        if (request.getCode() == null || request.getCode().isBlank()) {
            throw new IllegalArgumentException("Coupon code cannot be blank");
        }

        // Validate discount type
        if (request.getDiscountType() == null) {
            throw new IllegalArgumentException("Discount type is required");
        }

        // Validate discount value
        if (request.getDiscountValue() == null ||
                request.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Discount value must be greater than zero"
            );
        }

        // Validate percentage discount
        if (request.getDiscountType() == DiscountType.PERCENTAGE &&
                request.getDiscountValue().compareTo(BigDecimal.valueOf(100)) > 0) {

            throw new IllegalArgumentException(
                    "Percentage discount cannot exceed 100%"
            );
        }

        // Validate expiry date
        if (request.getExpiryDate() == null ||
                !request.getExpiryDate().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Coupon expiry date must be in the future"
            );
        }

        // Validate usage limit
        if (request.getUsageLimit() == null ||
                request.getUsageLimit() <= 0) {

            throw new IllegalArgumentException(
                    "Usage limit must be greater than zero"
            );
        }

        // Validate minimum order amount
        if (request.getMinimumOrderAmount() == null ||
                request.getMinimumOrderAmount().compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Minimum order amount cannot be negative"
            );
        }

        // Validate maximum discount amount
        if (request.getMaximumDiscountAmount() == null ||
                request.getMaximumDiscountAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Maximum discount amount must be greater than zero"
            );
        }
    }


    @Override
    @Transactional
    public void redeemCoupon(String couponCode) {
        if (couponCode == null || couponCode.isBlank()) {
            throw new IllegalArgumentException("Coupon code is required");
        }

        // Step 1: Find active coupon
        Coupon coupon = couponRepository
                .findByCodeAndActiveTrue(couponCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active coupon not found: " + couponCode
                        ));

        // Step 2: Validate expiry
        if (coupon.getExpiryDate() == null ||
                !coupon.getExpiryDate().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException("Coupon has expired");
        }

        // Step 3: Validate usage limit
        int usedCount = coupon.getUsedCount() == null
                ? 0 : coupon.getUsedCount();

        if (coupon.getUsageLimit() == null ||
                usedCount >= coupon.getUsageLimit()) {

            throw new IllegalArgumentException(
                    "Coupon usage limit has been exhausted"
            );
        }

        // Step 4: Increment usage count
        coupon.incrementUsedCount();
    }

    // Entity to Response DTO mapping
    private CouponResponseDTO mapToResponseDTO(Coupon coupon) {

        CouponResponseDTO dto = new CouponResponseDTO();

        dto.setId(coupon.getId());
        dto.setCode(coupon.getCode());
        dto.setActive(coupon.getActive());
        dto.setDiscountType(coupon.getDiscountType());
        dto.setDiscountValue(coupon.getDiscountValue());
        dto.setDescription(coupon.getDescription());
        dto.setMaximumDiscountAmount(coupon.getMaximumDiscountAmount());
        dto.setMinimumOrderAmount(coupon.getMinimumOrderAmount());
        dto.setCreatedAt(coupon.getCreatedAt());
        dto.setExpiryDate(coupon.getExpiryDate());

        return dto;
    }
}
