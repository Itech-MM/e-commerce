package org.flexitech.projects.ecommerce.admin.controllers.currency;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.currency.CurrencyDTO;
import org.flexitech.projects.ecommerce.services.currency.CurrencyService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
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
public class CurrencyController {

	private final CurrencyService currencyService;

	@GetMapping("/currency-setup")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_CURRENCY+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_CURRENCY+"')")
	public String currencySetupPage(Model model, @RequestParam(required = false) Long id) {

		try {
			CurrencyDTO dto = new CurrencyDTO();
			if(CommonValidators.validLong(id)) {
				dto = currencyService.getCurrencyById(id);
			}
			commonModel(model, dto);
		}catch (Exception e) {
			log.error("Error on currency setup :: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
		}

		return "pages/currency/setup";
	}

	@PostMapping("currency-setup")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_CURRENCY+"')")
	public String currencySetupPost(@Valid@ModelAttribute CurrencyDTO dto, BindingResult result, Model model, RedirectAttributes attr) {

		if(result.hasErrors()) {
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please check all fields!");
			commonModel(model, dto);
			return "pages/currency/setup";
		}

		if(dto.isDefaultCurrencyStatus() && currencyService.isDefaultCurrencyAlreadyAssigned(dto.getId())) {
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Only one curreny can be set as default currency!");
			commonModel(model, dto);
			return "pages/currency/setup";
		}

		try {

			boolean update = CommonValidators.validLong(dto.getId());

			CurrencyDTO saved = this.currencyService.manageCurrency(dto);

			if(saved!=null && CommonValidators.validLong(saved.getId())) {
				attr.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, update ? "Update currency success.":"Create currency success.");
			}else {
				attr.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, update ? "Update currency failed!":"Create currency failed!");
			}

		}catch (Exception e) {
			log.error("Error on currency setup :: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			commonModel(model, dto);
			return "pages/currency/setup";
		}

		return "redirect:/currency-setup";
	}

	@PostMapping("/currency/delete")
	@PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_MASTER_CURRENCY+"')")
	public String deleteCurrency(@RequestParam Long id, RedirectAttributes redirectAttributes) {
		try {
			currencyService.deleteCurrency(id);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Currency deleted successfully!");
		} catch (Exception e) {
			log.error("Error deleting currency: {}", ExceptionUtils.getStackTrace(e));
			String message = e.getMessage();
			if (e instanceof DataIntegrityViolationException) {
				message = "Currency has been used! To delete product the related data of product should clear first!";
			}
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, message);
		}

		return "redirect:/currency-setup";
	}

	private void commonModel(Model model, CurrencyDTO dto) {
		model.addAttribute("dto", dto);
		model.addAttribute("statusList", ActiveStatus.getAll());
		model.addAttribute("currencyList", currencyService.getAllCurrency(null));
	}

}
