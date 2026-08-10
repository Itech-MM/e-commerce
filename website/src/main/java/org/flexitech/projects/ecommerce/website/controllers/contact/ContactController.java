package org.flexitech.projects.ecommerce.website.controllers.contact;

import java.util.HashMap;
import java.util.Map;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.SystemSettingConstants;
import org.flexitech.projects.ecommerce.dto.system_setting.SystemSettingDTO;
import org.flexitech.projects.ecommerce.services.email.EmailService;
import org.flexitech.projects.ecommerce.services.system_setting.SystemSettingService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ContactController {

	private final SystemSettingService systemSettingService;
	
	private final EmailService emailService;

	@GetMapping("/contact")
	public String contactPage(@Valid Model model, @RequestParam(required = false) Long id) {
		System.out.println("HELLO CONTACT1");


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
		
		SystemSettingDTO instagramLink = systemSettingService.getByCode(SystemSettingConstants.INSTAGRAM_LINK);
		SystemSettingDTO messengerLink = systemSettingService.getByCode(SystemSettingConstants.MESSENGER_LINK);

		if (instagramLink.getValue() != null && !instagramLink.getValue().trim().isEmpty()) {
		    model.addAttribute("instagramLink", instagramLink.getValue());
		}

		if (messengerLink.getValue() != null && !messengerLink.getValue().trim().isEmpty()) {
		    model.addAttribute("messengerLink", messengerLink.getValue());
		}
		
		return "pages/contact/contact-page";
	}
	
	@PostMapping("/contact/submit")
	@ResponseBody
	public ResponseEntity<Map<String, Object>> submitContact(
			@RequestParam String name,
			@RequestParam String email,
			@RequestParam String message) {

		Map<String, Object> response = new HashMap<>();

		if (!CommonValidators.validString(name) || name.trim().length() < 2) {
			response.put("success", false);
			response.put("message", "Please enter a valid name.");
			return ResponseEntity.badRequest().body(response);
		}

		if (!CommonValidators.validString(email) || !email.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
			response.put("success", false);
			response.put("message", "Please enter a valid email address.");
			return ResponseEntity.badRequest().body(response);
		}

		if (!CommonValidators.validString(message) || message.trim().length() < 5) {
			response.put("success", false);
			response.put("message", "Please enter a message.");
			return ResponseEntity.badRequest().body(response);
		}

		try {
			emailService.contactUs(name.trim(), email.trim(), message.trim());
			response.put("success", true);
			response.put("message", "Your message has been sent successfully.");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			log.error("Failed to send contact email", e);
			response.put("success", false);
			response.put("message", "Something went wrong. Please try again later.");
			return ResponseEntity.internalServerError().body(response);
		}
	}
	
}
