package org.flexitech.projects.ecommerce.admin.controllers.state;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.services.state.StateService;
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
public class StateController {
	private final StateService stateService;

	public StateController(StateService stateService) {
		this.stateService = stateService;
	}

	@GetMapping("/states")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_LOCATION_STATE+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_LOCATION_STATE+"')")
	public String stateSetup(Model model, @RequestParam(required = false) Long id) {

		StateDTO state = new StateDTO();

		if (CommonValidators.validLong(id)) {
			try {
				state = this.stateService.getStateById(id);

			} catch (Exception e) {
				log.error("Error on state :: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}

		commonModel(model, state);
		return "pages/state/setup";
	}

	@PostMapping("/states")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_LOCATION_STATE+"')")
	public String manageStates(@Valid @ModelAttribute StateDTO stateDTO, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {

		if (result.hasErrors()) {
			commonModel(model, stateDTO);
			return "pages/state/setup";
		}

		try {
			stateService.manageState(stateDTO);

			if (stateDTO.getId() != null) {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"State updated successfully!");
			} else {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"State created successfully!");
			}

			return "redirect:/states";

		} catch (Exception e) {
			log.error("Error saving state: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			commonModel(model, stateDTO);
			return "pages/state/setup";
		}
	}

	private void commonModel(Model model, StateDTO stateDTO) {
		model.addAttribute("stateDTO", stateDTO);
		model.addAttribute("statusList", ActiveStatus.getAll());
		try {
			List<StateDTO> stateList = stateService.getStateByStatus(null);
			model.addAttribute("stateList", stateList);
		} catch (Exception e) {
			log.error("Error loading state list: {}", e.getMessage());
			model.addAttribute("stateList", new ArrayList<>());
		}
	}

}
