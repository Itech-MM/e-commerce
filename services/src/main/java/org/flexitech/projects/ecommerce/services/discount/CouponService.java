package org.flexitech.projects.ecommerce.services.discount;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponSearchDTO;

import java.util.Date;
import java.util.List;

public interface CouponService {
    CouponDTO createCoupon(CouponDTO couponDTO);
    CouponDTO updateCoupon(Long id, CouponDTO couponDTO);
    void deleteCoupon(Long id);
    CouponDTO getCouponById(Long id);
    CouponDTO getCouponByCode(String code);
    List<CouponDTO> getAllCoupons();
    boolean isCouponValid(String code, Date currentDate);
    void incrementUsage(Long couponId);
    void regenerateQRCode(Long couponId);
    void validateCoupon(String code, Long customerId) throws Exception;
    
    SearchResultDTO<CouponDTO> searchCoupon(CouponSearchDTO searchDTO);
    
    List<CouponDTO> getCouponsByCustomerId(Long customerId);
}