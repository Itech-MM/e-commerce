package org.flexitech.projects.ecommerce.admin.controllers.discount;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.CouponType;
import org.flexitech.projects.ecommerce.commons.enums.DiscountStatus;
import org.flexitech.projects.ecommerce.commons.enums.DiscountType;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.discount.CouponDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponSearchDTO;
import org.flexitech.projects.ecommerce.services.discount.CouponService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/coupons")
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    @PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PROMO_COUPONS+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PROMO_COUPONS+"')")
    public String couponPage(Model model, @RequestParam(required = false) Long id) {
        CouponDTO dto = new CouponDTO();
        if (CommonValidators.validLong(id)) {
            try {
                dto = couponService.getCouponById(id);
            } catch (Exception e) {
                log.error("Error on coupon page: {}", ExceptionUtils.getStackTrace(e));
                model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            }
        }
        commonModel(model, dto, new CouponSearchDTO());
        return "pages/coupon/index";
    }

    @PostMapping
    @PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_PROMO_COUPONS+"')")
    public String couponManage(@Valid @ModelAttribute CouponDTO couponDTO,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes attr) {
        if (bindingResult.hasErrors()) {
            commonModel(model, couponDTO, new CouponSearchDTO());
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please correct the errors in the form.");
            return "pages/coupon/index";
        }

        try {
            if (couponDTO.getId() != null) {
                couponService.updateCoupon(couponDTO.getId(), couponDTO);
                attr.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Coupon updated successfully.");
            } else {
                couponService.createCoupon(couponDTO);
                attr.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Coupon created successfully.");
            }
            return "redirect:/coupons";
        } catch (Exception e) {
            log.error("Error managing coupon: {}", ExceptionUtils.getStackTrace(e));
            commonModel(model, couponDTO, new CouponSearchDTO());
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            return "pages/coupon/index";
        }
    }

    @PostMapping("/delete")
    @PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_PROMO_COUPONS+"')")
    public String deleteCoupon(@RequestParam Long id, RedirectAttributes attr) {
        try {
            couponService.deleteCoupon(id);
            attr.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Coupon deleted successfully.");
        } catch (Exception e) {
            log.error("Error deleting coupon: {}", ExceptionUtils.getStackTrace(e));
            attr.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
        }
        return "redirect:/coupons";
    }

    @PostMapping("/regenerate-qr")
    @PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_PROMO_COUPONS+"')")
    public String regenerateQR(@RequestParam Long id, RedirectAttributes attr) {
        try {
            couponService.regenerateQRCode(id);
            attr.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "QR code regenerated successfully.");
        } catch (Exception e) {
            log.error("Error regenerating QR code: {}", ExceptionUtils.getStackTrace(e));
            attr.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
        }
        return "redirect:/coupons";
    }

    @PostMapping("/search")
    @PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PROMO_COUPONS+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PROMO_COUPONS+"')")
    @ResponseBody
    public BaseResponse<SearchResultDTO<CouponDTO>> searchCoupons(@RequestBody CouponSearchDTO searchDTO) {
        return BaseResponse.success(couponService.searchCoupon(searchDTO), "", HttpStatus.OK.value());
    }

    private void commonModel(Model model, CouponDTO dto, CouponSearchDTO searchDTO) {
        model.addAttribute("couponDTO", dto);
        model.addAttribute("searchDTO", searchDTO);
        model.addAttribute("statusList", DiscountStatus.getAll());
        model.addAttribute("discountTypeList", DiscountType.getAll());
        model.addAttribute("couponTypeList", CouponType.getAll());
    }
}