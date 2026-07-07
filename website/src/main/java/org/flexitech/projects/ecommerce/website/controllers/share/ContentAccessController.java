package org.flexitech.projects.ecommerce.website.controllers.share;

import org.flexitech.projects.ecommerce.dto.share.ContentShareDTO;
import org.flexitech.projects.ecommerce.services.share.ContentShareService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/s")
@RequiredArgsConstructor
public class ContentAccessController {

	private final ContentShareService contentShareService;

	@GetMapping("/{code}")
	public String handleShareRedirect(@PathVariable String code,
			@RequestParam(required = false) String target,
			HttpServletRequest request) {

		ContentShareDTO shareDto = contentShareService.findByCode(code);
		if (shareDto == null) {
			return "redirect:/login?error=invalid_share_link";
		}

		String contextPath = request.getContextPath();
		String destinationUrl = contextPath + "/product/detail?id=" + shareDto.getItem().getProductId() + "&itemId=" + shareDto.getItemId();

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
			return "redirect:" + destinationUrl;
		}

		if ("facebook".equalsIgnoreCase(target)) {
			return "redirect:/oauth2/authorization/facebook?targetUrl=" + destinationUrl;
		} else if ("tiktok".equalsIgnoreCase(target)) {
			return "redirect:/oauth2/authorization/tiktok?targetUrl=" + destinationUrl;
		}

		return "redirect:/login";
	}
}