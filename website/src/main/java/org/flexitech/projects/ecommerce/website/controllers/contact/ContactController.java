package org.flexitech.projects.ecommerce.website.controllers.contact;

import org.flexitech.projects.ecommerce.commons.SystemSettingConstants;
import org.flexitech.projects.ecommerce.dto.system_setting.SystemSettingDTO;
import org.flexitech.projects.ecommerce.services.system_setting.SystemSettingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ContactController {

	@SuppressWarnings("unused")
	private final SystemSettingService systemSettingService;

	@GetMapping("/contact")
	public String contactPage(Model model, @RequestParam(required = false) Long id) {

		SystemSettingDTO contactPerson = systemSettingService.getByCode(SystemSettingConstants.CONTACT_PERSON);

		SystemSettingDTO contactPhone = systemSettingService.getByCode(SystemSettingConstants.CONTACT_PHONE);

		SystemSettingDTO contactEmail = systemSettingService.getByCode(SystemSettingConstants.CONTACT_EMAIL);

		SystemSettingDTO facebookLink = systemSettingService.getByCode(SystemSettingConstants.FACEBOOK_LINK);

		SystemSettingDTO tiktokLink = systemSettingService.getByCode(SystemSettingConstants.TIKTOK_LINK);

		SystemSettingDTO loc = systemSettingService.getByCode(SystemSettingConstants.LOCATION);

		SystemSettingDTO vibPhone = systemSettingService.getByCode(SystemSettingConstants.VIBER_PHONE);

		model.addAttribute("contactPerson", contactPerson.getValue());

		model.addAttribute("contactPerson", contactPerson.getValue());
		model.addAttribute("contactPhone", contactPhone.getValue());
		model.addAttribute("contactEmail", contactEmail.getValue());
		model.addAttribute("facebookLink", facebookLink.getValue());
		model.addAttribute("tiktokLink", tiktokLink.getValue());
		model.addAttribute("loc", loc.getValue());
		model.addAttribute("viberPhone", vibPhone.getValue());
		return "pages/contact/contact-page";

	}

	@PostMapping("/contact")
	public String contactPage(@Valid Model model, BindingResult bindingResult) {
		System.out.println("HELLO CONTACT1");
		if (bindingResult.hasErrors()) {
			return "redirect:/contact";
		}

		SystemSettingDTO contactPerson = systemSettingService.getByCode(SystemSettingConstants.CONTACT_PERSON);

		SystemSettingDTO contactPhone = systemSettingService.getByCode(SystemSettingConstants.CONTACT_PHONE);

		SystemSettingDTO contactEmail = systemSettingService.getByCode(SystemSettingConstants.CONTACT_EMAIL);

		SystemSettingDTO facebookLink = systemSettingService.getByCode(SystemSettingConstants.FACEBOOK_LINK);

		SystemSettingDTO tiktokLink = systemSettingService.getByCode(SystemSettingConstants.TIKTOK_LINK);

		SystemSettingDTO loc = systemSettingService.getByCode(SystemSettingConstants.LOCATION);

		SystemSettingDTO vibPhone = systemSettingService.getByCode(SystemSettingConstants.VIBER_PHONE);

		if (contactPerson.getValue() != null && !contactPerson.getValue().trim().isEmpty()) {

			model.addAttribute("contactPerson", contactPerson.getValue());
		}

		if (contactPhone.getValue() != null && !contactPhone.getValue().trim().isEmpty()) {
			model.addAttribute("contactPhone", contactPhone.getValue());
		}

		if (contactEmail.getValue() != null && !contactEmail.getValue().trim().isEmpty()) {
			model.addAttribute("contactEmail", contactEmail.getValue());
		}

		if (facebookLink.getValue() != null && !facebookLink.getValue().trim().isEmpty()) {
			model.addAttribute("facebookLink", facebookLink.getValue());
		}

		if (tiktokLink.getValue() != null && !tiktokLink.getValue().trim().isEmpty()) {
			model.addAttribute("tiktokLink", tiktokLink.getValue());
		}

		if (loc.getValue() != null && !loc.getValue().trim().isEmpty()) {
			model.addAttribute("loc", loc.getValue());
		}

		if (vibPhone.getValue() != null && !vibPhone.getValue().trim().isEmpty()) {
			model.addAttribute("viberPhone", vibPhone.getValue());
		}
		return "pages/contact/contact-page";
	}
}
