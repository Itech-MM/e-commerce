package org.flexitech.projects.ecommerce.admin.controllers.color;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.color.ColorTemplateDTO;
import org.flexitech.projects.ecommerce.services.color.ColorTemplateService;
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
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class ColorTemplateController {

	private final ColorTemplateService colorTemplateService;

	public ColorTemplateController(ColorTemplateService colorTemplateService) {
		this.colorTemplateService = colorTemplateService;
	}

	@GetMapping("/color-templates")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_COLOR_TEMP+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_COLOR_TEMP+"')")
	public String colorTemplateManagePage(Model model, @RequestParam(required = false) Long id) {
		ColorTemplateDTO dto = new ColorTemplateDTO();
		if(CommonValidators.validLong(id)) {
			try {
				dto = this.colorTemplateService.getColorTemplateById(id);
			} catch (Exception e) {
				log.error("Error on color template page:: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}
		commonModel(model, dto);
		return "pages/color/color-templates";
	}

	@PostMapping("/color-templates")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_COLOR_TEMP+"')")
	public String colorTemplateManagePost(@ModelAttribute@Valid ColorTemplateDTO colorTemplateDTO, BindingResult result, Model model, RedirectAttributes attr) {
		validateForm(colorTemplateDTO, result);

		if(result.hasErrors()) {
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please check all input!");
			commonModel(model, colorTemplateDTO);
			return "pages/color/color-templates";
		}

		try {

			boolean isUpate = CommonValidators.validLong(colorTemplateDTO.getId());

			ColorTemplateDTO dto = this.colorTemplateService.manageColorTemplate(colorTemplateDTO);

			if(dto == null) {
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please check all input!");
				commonModel(model, colorTemplateDTO);
				return "pages/color/color-templates";
			}

			attr.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, isUpate ? "Color update successfully!":"Color save successfully!");

		}catch (Exception e) {
			log.error("Error on color template page:: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			commonModel(model, colorTemplateDTO);
			return "pages/color/color-templates";
		}

		return "redirect:/color-templates";
	}

	private void commonModel(Model model, ColorTemplateDTO dto) {
		model.addAttribute("statusList", ActiveStatus.getAll());
		model.addAttribute("colorTemplateDTO", dto);
		model.addAttribute("colorTemplateList", colorTemplateService.getAllByStatus(null));
	}

	private void validateForm(ColorTemplateDTO dto, BindingResult result) {
		if(CommonValidators.validString(dto.getName()) && colorTemplateService.isNameAlreadyExist(dto.getName(), dto.getId())) {
			result.rejectValue("name", "colorTemplateDTO.name", "Name already used!");
		}
		if(CommonValidators.validString(dto.getCode()) && colorTemplateService.isCodeAlreadyExist(dto.getCode(), dto.getId())) {
			result.rejectValue("code", "colorTemplateDTO.code", "Code already used!");
		}
	}

}
