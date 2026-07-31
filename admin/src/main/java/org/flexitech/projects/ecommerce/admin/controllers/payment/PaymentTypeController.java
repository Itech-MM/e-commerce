package org.flexitech.projects.ecommerce.admin.controllers.payment;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.PaymentOnlineStatus;
import org.flexitech.projects.ecommerce.commons.enums.PaymentTypeCode;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.payment.PaymentTypeDTO;
import org.flexitech.projects.ecommerce.dto.payment.PaymentTypeSearchDTO;
import org.flexitech.projects.ecommerce.services.payment.PaymentTypeService;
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
@RequestMapping("/payment-types")
public class PaymentTypeController {

    private final PaymentTypeService paymentTypeService;

    @GetMapping
    @PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_PAYMENT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_PAYMENT+"')")
    public String paymentTypePage(Model model, @RequestParam(required = false) Long id) {
        PaymentTypeDTO dto = new PaymentTypeDTO();
        if (CommonValidators.validLong(id)) {
            try {
                dto = paymentTypeService.getPaymentTypeById(id);
            } catch (Exception e) {
                log.error("Error on payment type page:: {}", ExceptionUtils.getStackTrace(e));
                model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            }
        }
        commonModel(model, dto, new PaymentTypeSearchDTO());
        return "pages/payment-type/index";
    }

    @PostMapping
    @PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_PAYMENT+"')")
    public String paymentTypeManage(@Valid @ModelAttribute PaymentTypeDTO paymentTypeDTO,
                                     BindingResult bindingResult,
                                     Model model,
                                     RedirectAttributes attr) {
        if (bindingResult.hasErrors()) {
            commonModel(model, paymentTypeDTO, new PaymentTypeSearchDTO());
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please correct the errors in the form.");
            return "pages/payment-type/index";
        }

        try {
            paymentTypeService.managePaymentType(paymentTypeDTO);
            attr.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
                    "Payment type " + (paymentTypeDTO.getId() != null ? "updated" : "created") + " successfully.");
            return "redirect:/payment-types";
        } catch (Exception e) {
            log.error("Error managing payment type: {}", ExceptionUtils.getStackTrace(e));
            commonModel(model, paymentTypeDTO, new PaymentTypeSearchDTO());
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            return "pages/payment-type/index";
        }
    }

    @PostMapping("/delete")
    @PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_MASTER_PAYMENT+"')")
    public String deletePaymentType(@RequestParam Long id, RedirectAttributes attr) {
        try {
            paymentTypeService.deletePaymentType(id);
            attr.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Payment type deleted successfully.");
        } catch (Exception e) {
            log.error("Error deleting payment type: {}", ExceptionUtils.getStackTrace(e));
            attr.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
        }
        return "redirect:/payment-types";
    }

    @PostMapping("/search")
    @PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_PAYMENT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_PAYMENT+"')")
    @ResponseBody
    public BaseResponse<SearchResultDTO<PaymentTypeDTO>> searchPaymentType(
            @RequestBody PaymentTypeSearchDTO searchDTO) {
        return BaseResponse.success(this.paymentTypeService.searchPaymentType(searchDTO), "", HttpStatus.OK.value());
    }

    private void commonModel(Model model, PaymentTypeDTO dto, PaymentTypeSearchDTO searchDTO) {
        model.addAttribute("paymentTypeDTO", dto);
        model.addAttribute("searchDTO", searchDTO);
        model.addAttribute("statusList", ActiveStatus.getAll());
        model.addAttribute("codeList", PaymentTypeCode.getAll());
        model.addAttribute("onlineStatusList", PaymentOnlineStatus.getAll());
    }
}