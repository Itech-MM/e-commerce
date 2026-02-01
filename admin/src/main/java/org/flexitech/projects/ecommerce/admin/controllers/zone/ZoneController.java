package org.flexitech.projects.ecommerce.admin.controllers.zone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneCitiesDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneSearchDTO;
import org.flexitech.projects.ecommerce.services.city.CityService;
import org.flexitech.projects.ecommerce.services.state.StateService;
import org.flexitech.projects.ecommerce.services.zone.ZoneCitiesService;
import org.flexitech.projects.ecommerce.services.zone.ZoneService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class ZoneController {
	private final ZoneService zoneService;
	private final StateService stateService;
	private final CityService cityService;
	private final ZoneCitiesService zoneCitiesService;

	public ZoneController(ZoneService zoneService, StateService stateService, CityService cityService,
			ZoneCitiesService zoneCitiesService) {
		super();
		this.zoneService = zoneService;
		this.stateService = stateService;
		this.cityService = cityService;
		this.zoneCitiesService = zoneCitiesService;
	}

	@GetMapping("/zone")
	public String zoneSetup(Model model, @RequestParam(required = false) Long id, HttpServletRequest request,
			@RequestParam(required = false) Long itemId, @RequestParam(required = false) String activeTab) {
		ZoneDTO zone = new ZoneDTO();
		ZoneCitiesDTO zoneCitiesDTO = new ZoneCitiesDTO();
	    List<ZoneCitiesDTO> zoneCities = Collections.emptyList();

		if (CommonValidators.validLong(id)) {
			try {
				zone = zoneService.getZoneById(id); // why

				if (CommonValidators.validLong(itemId)) {
					zoneCitiesDTO = this.zoneCitiesService.getZoneCitiesById(itemId);
				}
				zoneCities = zoneCitiesService.getAllZonebyCitiesAndStatus(id, null);
			} catch (Exception e) {
				log.error("Error on fetching zone: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}
		commonModel(model, zone, zoneCitiesDTO, zoneCities, activeTab);
		return "pages/zone/setup";
	}

	@PostMapping("/zone")
	public String manageZone(@Valid @ModelAttribute ZoneDTO zoneDTO, BindingResult result, Model model,
			RedirectAttributes redirectAttributes, @RequestParam(required = false) String activeTab) {

		this.zoneService.validateZoneDTO(zoneDTO, result);

		if (result.hasErrors()) {
			List<ZoneCitiesDTO> zoneCities = CommonValidators.validLong(zoneDTO.getId())
					? zoneCitiesService.getAllZonebyCitiesAndStatus(zoneDTO.getId(), null)
					: new ArrayList<>();

			commonModel(model, zoneDTO, new ZoneCitiesDTO(), zoneCities, activeTab);
			return "pages/zone/setup";
		}

		try {

			ZoneDTO savedZone = zoneService.manageZone(zoneDTO);

			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
					zoneDTO.getId() != null ? "Zone updated successfully!" : "Zone created successfully!");

			String redirectTab = (zoneDTO.getId() == null) ? "zone-cities"
					: ("zones".equals(activeTab) ? "zones" : "zone-cities");

			return "redirect:/zone?id=" + savedZone.getId() + "&activeTab=" + redirectTab;

		} catch (Exception e) {
			log.error("Error saving zone: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());

			List<ZoneCitiesDTO> zoneCities = CommonValidators.validLong(zoneDTO.getId())
					? zoneCitiesService.getAllZonebyCitiesAndStatus(zoneDTO.getId(), null)
					: new ArrayList<>();

			commonModel(model, zoneDTO, new ZoneCitiesDTO(), zoneCities, activeTab);
			return "pages/zone/setup";
		}
	}

	@GetMapping("/zones")
	public String productList(Model model) throws Exception {
		model.addAttribute("zoneSearchDTO", new ZoneSearchDTO());
		model.addAttribute("stateList", stateService.getStateByStatus(ActiveStatus.ACTIVE.getCode()));
		model.addAttribute("cityList", cityService.getCityByStatus(ActiveStatus.ACTIVE.getCode()));
		return "pages/zone/list";
	}

	@PostMapping("/zone-cities")
	public String manageZone(@Valid @ModelAttribute ZoneCitiesDTO zonecitiesDTO, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {

		Long zoneId = zonecitiesDTO.getZoneId();
		if (result.hasErrors()) {
			ZoneDTO zone;
			try {
				zone = zoneService.getZoneById(zoneId);
			} catch (Exception e) {
				log.error("Error fetching zone: {}", ExceptionUtils.getStackTrace(e));
				zone = new ZoneDTO();
				zone.setId(zoneId);
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Error loading zone: " + e.getMessage());
			}

			List<ZoneCitiesDTO> zoneCities = zoneCitiesService.getAllZonebyCitiesAndStatus(zoneId, null);
			//commonModel(model, zone, new ZoneCitiesDTO(), zoneCities, "zones");
			commonModel(model, zone, new ZoneCitiesDTO(), zoneCities, "zone-cities");
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please correct the errors in the zone cities form");
			return "pages/zone/setup";
		}

		try {
			zoneCitiesService.manageZoneCities(zonecitiesDTO);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
					zonecitiesDTO.getId() != null ? "Zone Cities updated successfully!"
							: "Zone Cities created successfully!");
		} catch (Exception e) {
			log.error("Error saving zone cities: {}", ExceptionUtils.getStackTrace(e));
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
		}
		return "redirect:/zone?id=" + zoneId + "&activeTab=zone-cities";
	}

	@GetMapping("/ajax/cities-by-state")
	@ResponseBody
	public List<CityDTO> getCitiesByState(@RequestParam Long stateId) {
		System.out.println("city java");
		return cityService.getCityByState(stateId, ActiveStatus.ACTIVE.getCode());
	}

	private void commonModel(Model model, ZoneDTO zoneDTO, ZoneCitiesDTO zoneCitiesDTO, List<ZoneCitiesDTO> zoneCities,
			String activeTab) {
		model.addAttribute("zoneDTO", zoneDTO);
		zoneCitiesDTO.setZoneId(zoneDTO.getId());
		model.addAttribute("zoneCitiesDTO", zoneCitiesDTO);
		model.addAttribute("zoneCities", zoneCities); //
		model.addAttribute("activeTab", activeTab); //

		model.addAttribute("statusList", ActiveStatus.getAll());

		try {
			List<StateDTO> stateList = stateService.getStateByStatus(ActiveStatus.ACTIVE.getCode());
			model.addAttribute("stateList", stateList);

			List<CityDTO> cityList = cityService.getCityByStatus(ActiveStatus.ACTIVE.getCode());
			model.addAttribute("cityList", cityList);

			List<ZoneDTO> zoneList = zoneService.getAllZoneByStatus(null);

			model.addAttribute("zoneList", zoneList);
		} catch (Exception e) {
			log.error("Error loading dropdown data: {}", e.getMessage());
			model.addAttribute("stateList", new ArrayList<>());
			model.addAttribute("cityList", new ArrayList<>());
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
			if (e instanceof DataIntegrityViolationException d) {
				message = "Zone has been used! To delete zone the related data of zone should clear first!";
			}
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, message);
		}

		return "redirect:/zones";
	}

	@GetMapping("/zone-cities/delete")
	public String deleteZoneCities(@RequestParam Long id, @RequestParam Long zoneId,
			RedirectAttributes redirectAttributes) {
		try {
			zoneCitiesService.deleteZoneCity(id);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Item deleted successfully!");
		} catch (Exception e) {
			log.error("Error deleting size template item: {}", ExceptionUtils.getStackTrace(e));
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
		}

		return "redirect:/size-template?id=" + zoneId + "&activeTab=zone-cities";
	}
}
