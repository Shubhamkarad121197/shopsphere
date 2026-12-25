package com.shopsphere.shopsphere.coupon;


import com.shopsphere.shopsphere.dto.ApplyCouponRequestDTO;
import com.shopsphere.shopsphere.dto.ApplyCouponResponseDTO;
import com.shopsphere.shopsphere.dto.CouponRequestDTO;
import com.shopsphere.shopsphere.dto.CouponResponseDTO;


import java.util.List;


public interface CouponService {


    CouponResponseDTO getCouponByCode(String code);

    List<CouponResponseDTO> getAllActiveCoupons();

    CouponResponseDTO createCoupon(CouponRequestDTO coupon);

    ApplyCouponResponseDTO applyCoupon(ApplyCouponRequestDTO requestDTO);

    void redeemCoupon(String couponCode);
}
