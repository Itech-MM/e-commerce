package org.flexitech.projects.ecommerce.admin.controllers.delivery_method;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.delivery_method.DeliveryMethodDTO;
import org.flexitech.projects.ecommerce.services.delivery_method.DeliveryMethodService;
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
public class DeliveryMethodController {
	private final DeliveryMethodService deliveryMethodService;


	@GetMapping("/delivery-methods")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_DELIVERY+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_DELIVERY+"')")
	public String deliveryMethodPage(Model model, @RequestParam(required = false) Long id) {

		DeliveryMethodDTO dto = new DeliveryMethodDTO();
		if(CommonValidators.validLong(id)) {

			try {
				dto = this.deliveryMethodService.getDeliveryMethodById(id);
			}catch (Exception e) {
				log.error("Error on delivery method page :: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}

		commonModel(model, dto);
		return "pages/delivery_method/index";

	}

	@PostMapping("/delivery-methods")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_DELIVERY+"')")
    public String manageBrand(@Valid @ModelAttribute DeliveryMethodDTO dto,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            commonModel(model, dto);
            return "pages/delivery_method/index";
        }

        try {
            dto = deliveryMethodService.manageDeliveryMethod(dto);

            if (dto.getId() != null) {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Brand updated successfully!");
            } else {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Brand created successfully!");
            }

            return "redirect:/delivery-methods";

        } catch (Exception e) {
            log.error("Error saving delivery method: {}", ExceptionUtils.getStackTrace(e));
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            commonModel(model, dto);
            return "pages/delivery_method/index";
        }
    }

	@PostMapping("/delivery-methods/delete")
	@PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_MASTER_DELIVERY+"')")
	public String deleteProduct(@RequestParam Long id, RedirectAttributes redirectAttributes) {
		try {
			deliveryMethodService.deleteDeliveryMethod(id);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Delivery method deleted successfully!");
		} catch (Exception e) {
			log.error("Error deleting delivery methods: {}", ExceptionUtils.getStackTrace(e));
			String message = e.getMessage();
			if (e instanceof DataIntegrityViolationException) {
				message = "Delivery method has been used in order!";
			}
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, message);
		}

		return "redirect:/delivery-methods";
	}

	private void commonModel(Model model, DeliveryMethodDTO dto) {
		model.addAttribute("dto", dto);
		model.addAttribute("statusList", ActiveStatus.getAll());
		model.addAttribute("deliveryMethodList", deliveryMethodService.getAllDeliveryMethodsByStatus(null));
	}

}
