package org.flexitech.projects.ecommerce.admin.controllers.shop;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.services.currency.CurrencyService;
import org.flexitech.projects.ecommerce.services.shop.ShopService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ShopController {
	
	private final ShopService shopService;
	private final CurrencyService currencyService;
	
	@GetMapping("/shop")
	public String shop(Model model, @RequestParam(required = false) Long id) {
		ShopDTO dto = shopService.getShopById(CommonValidators.validLong(id) ? id: 1L);
		model.addAttribute("dto", dto);
		model.addAttribute("currencyList", currencyService.getAllCurrency(ActiveStatus.ACTIVE.getCode()));
		return "pages/shop/index";
	}
	
	@PostMapping("/shop")
	public String manageShop(@Valid@ModelAttribute ShopDTO dto, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			model.addAttribute("dto", dto);
			model.addAttribute("currencyList", currencyService.getAllCurrency(ActiveStatus.ACTIVE.getCode()));
            return "pages/shop/index";
        }

        try {
            shopService.manageShop(dto);

            if (dto.getId() != null) {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Shop updated successfully!");
            } else {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Shop created successfully!");
            }

            return "redirect:/shop";

        } catch (Exception e) {
            log.error("Error saving shop: {}", ExceptionUtils.getStackTrace(e));
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            model.addAttribute("dto", dto);
            model.addAttribute("currencyList", currencyService.getAllCurrency(ActiveStatus.ACTIVE.getCode()));
            return "pages/shop/index";
        }
	}
	
}
