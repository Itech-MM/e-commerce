package org.flexitech.projects.ecommerce.admin.controllers.zone;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneSearchDTO;
import org.flexitech.projects.ecommerce.services.city.CityService;
import org.flexitech.projects.ecommerce.services.state.StateService;
import org.flexitech.projects.ecommerce.services.zone.ZoneService;
import org.springframework.dao.DataIntegrityViolationException;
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
public class ZoneController {
	private final ZoneService zoneService;
	private final StateService stateService;
	private final CityService cityService;

	public ZoneController(ZoneService zoneService, StateService stateService, CityService cityService) {
		super();
		this.zoneService = zoneService;
		this.stateService = stateService;
		this.cityService = cityService;
	}

	@GetMapping("/zone")
	public String zoneSetup(Model model, @RequestParam(required = false) Long id, HttpServletRequest request,
			@RequestParam(required = false) Boolean openItemsTab,
			@RequestParam(required = false) Boolean openItemForm) {
		ZoneDTO zone = new ZoneDTO();

		if (CommonValidators.validLong(id)) {
			try {
				zone = zoneService.getZoneById(id);
			} catch (Exception e) {
				log.error("Error on fetching zone: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}
		commonModel(model, zone, null, openItemsTab, openItemForm);
		Map<String, ?> inputFlashMap = RequestContextUtils.getInputFlashMap(request);
		if (inputFlashMap != null) {
			inputFlashMap.forEach(model::addAttribute);

			if (inputFlashMap.containsKey(BindingResult.MODEL_KEY_PREFIX + "itemDTO")) {
				model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "itemDTO",
						inputFlashMap.get(BindingResult.MODEL_KEY_PREFIX + "itemDTO"));
			}
		}

		return "pages/zone/setup";
	}

	@PostMapping("/zone")
	public String manageZone(@Valid @ModelAttribute ZoneDTO zoneDTO, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {

		this.zoneService.validateZoneDTO(zoneDTO, result);

		if (result.hasErrors()) {
			commonModel(model, zoneDTO, null, false, false);
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please check all fields!");
			return "pages/zone/setup";
		}

		try {
			zoneService.manageZone(zoneDTO);

			if (zoneDTO.getId() != null) {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"Zone updated successfully!");
				return "redirect:/zone?id=" + zoneDTO.getId();
			} else {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"Zone created successfully!");
				return "redirect:/zone"; //
			}
		} catch (Exception e) {
			log.error("Error saving product: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			commonModel(model, zoneDTO, null, false, false);
			return "pages/zone/setup";
		}
	}

	private void commonModel(Model model, ZoneDTO zoneDTO, Long itemId, Boolean openItemsTab, Boolean openItemForm) {
		model.addAttribute("zoneDTO", zoneDTO);
		model.addAttribute("statusList", ActiveStatus.getAll());

		try {
			List<StateDTO> stateList = stateService.getStateByStatus(ActiveStatus.ACTIVE.getCode());
			model.addAttribute("stateList", stateList);

			List<CityDTO> cityList = cityService.getCityByStatus(ActiveStatus.ACTIVE.getCode());
			model.addAttribute("cityList", cityList);

			model.addAttribute("openItemsTab", CommonUtils.getDefaultValue(openItemsTab, false));
			model.addAttribute("openItemForm", CommonUtils.getDefaultValue(openItemForm, false));

		} catch (Exception e) {
			log.error("Error loading dropdown data: {}", e.getMessage());
			model.addAttribute("stateList", new ArrayList<>());
			model.addAttribute("cityList", new ArrayList<>());
		}
	}

	@GetMapping("/zones")
	public String productList(Model model) throws Exception {
		model.addAttribute("zoneSearchDTO", new ZoneSearchDTO());
		model.addAttribute("stateList", stateService.getStateByStatus(ActiveStatus.ACTIVE.getCode()));
		model.addAttribute("cityList", cityService.getCityByStatus(ActiveStatus.ACTIVE.getCode()));
		return "pages/zone/list";
	}

	@PostMapping("/zones/search")
	@ResponseBody
	public SearchResultDTO<ZoneDTO> searchZonesAjax(@RequestBody ZoneSearchDTO searchDTO) {
		try {
			return zoneService.searchZone(searchDTO);
		} catch (Exception e) {
			log.error("Error searching products: {}", ExceptionUtils.getStackTrace(e));
			SearchResultDTO<ZoneDTO> errorResult = new SearchResultDTO<>();
			errorResult.setResults(new ArrayList<>());
			errorResult.setTotalRecords(0);
			errorResult.setPageNo(1);
			errorResult.setLimit(CommonConstants.ROW_PER_PAGE);
			return errorResult;
		}
	}
	
	@PostMapping("/zone/delete")
	public String deleteZone(@RequestParam Long id, RedirectAttributes redirectAttributes) {
		try {
			zoneService.deleteZone(id);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Product deleted successfully!");
		} catch (Exception e) {
			log.error("Error deleting zone: {}", ExceptionUtils.getStackTrace(e));
			String message = e.getMessage();
			if(e instanceof DataIntegrityViolationException d) {
				message = "Zone has been used! To delete zone the related data of zone should clear first!";
			}
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, message);
		}

		return "redirect:/zones";
	}
}
