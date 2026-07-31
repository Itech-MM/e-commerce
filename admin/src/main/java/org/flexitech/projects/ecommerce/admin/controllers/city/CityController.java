package org.flexitech.projects.ecommerce.admin.controllers.city;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.city.CitySearchDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.services.city.CityService;
import org.flexitech.projects.ecommerce.services.state.StateService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class CityController {
	private final CityService cityService;
	private final StateService stateService;

	public CityController(CityService cityService, StateService stateService) {
		this.cityService = cityService;
		this.stateService = stateService;
	}

	@GetMapping("/city")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_CITY_SETUP+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_CITY_SETUP+"')")
	public String CitySetup(Model model, @RequestParam(required = false) Long id, HttpServletRequest request,
			@RequestParam(required = false) Boolean openItemsTab,
			@RequestParam(required = false) Boolean openItemForm) {
		CityDTO cityDTO = new CityDTO();

		if (CommonValidators.validLong(id)) {
			try {
				cityDTO = cityService.getCityById(id);
			} catch (Exception e) {
				log.error("Error on fetching city", e);
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}

		commonModel(model, cityDTO, openItemsTab, openItemForm);// why
		Map<String, ?> inputFlashMap = RequestContextUtils.getInputFlashMap(request);
		if (inputFlashMap != null) {
			inputFlashMap.forEach(model::addAttribute);
		}

		return "pages/city/setup";
	}

	@PostMapping("/city")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_CITY_SETUP+"')")
	public String manageCity(@Valid @ModelAttribute CityDTO cityDTO, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {

		this.cityService.validateCityDTO(cityDTO, result);

		if (result.hasErrors()) {
			commonModel(model, cityDTO, false, false);
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please check all fields!");
			return "pages/city/setup";
		}

		try {
			cityService.manageCity(cityDTO);

			if (cityDTO.getId() != null) {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"City updated successfully!");
				return "redirect:/city?id=" + cityDTO.getId();
			} else {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"City created successfully!");
				return "redirect:/city"; //
			}

		} catch (Exception e) {
			log.error("Error saving city: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			commonModel(model, cityDTO, false, false);
			return "pages/city/setup";
		}
	}

	private void commonModel(Model model, CityDTO cityDTO, Boolean openItemsTab, Boolean openItemForm) {

		model.addAttribute("cityDTO", cityDTO);
		model.addAttribute("cityList", ActiveStatus.getAll());

		try {
			List<StateDTO> stateList = stateService.getStateByStatus(ActiveStatus.ACTIVE.getCode());

			model.addAttribute("stateList", stateList);
			model.addAttribute("openItemsTab", CommonUtils.getDefaultValue(openItemsTab, false));
			model.addAttribute("openItemForm", CommonUtils.getDefaultValue(openItemForm, false));

		} catch (Exception e) {
			log.error("Error loading dropdown data: {}", e.getMessage());
			model.addAttribute("stateList", new ArrayList<>());
		}
	}

	@GetMapping("/cities")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_CITY_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_CITY_SEARCH+"')")
	public String cityList(Model model) throws Exception {
		model.addAttribute("citySearchDTO", new CitySearchDTO());
		model.addAttribute("stateList", stateService.getStateByStatus(ActiveStatus.ACTIVE.getCode()));
		return "pages/city/city-list";
	}

	@PostMapping("/cities/search")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_CITY_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_CITY_SEARCH+"')")
	@ResponseBody
	public SearchResultDTO<CityDTO> searchCityAjax(@RequestBody CitySearchDTO searchDTO) {
		try {

			return cityService.searchCity(searchDTO);
		} catch (Exception e) {
			log.error("Error searching cities: {}", ExceptionUtils.getStackTrace(e));
			SearchResultDTO<CityDTO> errorResult = new SearchResultDTO<>();
			errorResult.setResults(new ArrayList<>());
			errorResult.setTotalRecords(0);
			errorResult.setPageNo(1);
			errorResult.setLimit(CommonConstants.ROW_PER_PAGE);
			return errorResult;
		}
	}

	@PostMapping("/city/delete")
	@PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_CITY_SEARCH+"')")
	public String deleteCity(@RequestParam Long id, RedirectAttributes redirectAttributes) {
		try {
			cityService.deleteCity(id);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "City deleted successfully!");
		} catch (Exception e) {
			log.error("Error deleting city: {}", ExceptionUtils.getStackTrace(e));
			String message = e.getMessage();
			if (e instanceof DataIntegrityViolationException) {
				message = "City has been used! To delete city the related data of city should clear first!";
			}
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, message);
		}

		return "redirect:/cities";
	}

}