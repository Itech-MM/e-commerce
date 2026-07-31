package org.flexitech.projects.ecommerce.admin.controllers.banner;

import java.util.ArrayList;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.BannerType;
import org.flexitech.projects.ecommerce.commons.enums.PlatformType;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerSearchDTO;
import org.flexitech.projects.ecommerce.services.banner.BannerService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
@RequiredArgsConstructor
public class BannerController {
	
	private final BannerService bannerService;
	
	@GetMapping("/banners")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_BANNERS+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_BANNERS+"')")
	public String bannerPage(Model model, @RequestParam(required = false) Long id) {
		try {
			BannerDTO dto = new BannerDTO();
			BannerSearchDTO searchDTO = new BannerSearchDTO();
			if(CommonValidators.validLong(id)) {
				dto = bannerService.getBannerById(id);
			}
			commonModel(model, dto, searchDTO);
		}catch(Exception e) {
			log.error("Error :: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
		}
		return "pages/banner/list";
	}
	
	@PostMapping("/banners")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_BANNERS+"')")
    public String manageBanner(@Valid @ModelAttribute BannerDTO bannerDTO,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            commonModel(model, bannerDTO, new BannerSearchDTO());
            return "pages/banner/list";
        }

        try {
            bannerService.manageBanner(bannerDTO);

            if (bannerDTO.getId() != null) {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Banner updated successfully!");
            } else {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Banner created successfully!");
            }

            return "redirect:/banners";

        } catch (Exception e) {
            log.error("Error saving banner: {}", ExceptionUtils.getStackTrace(e));
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            commonModel(model, bannerDTO, new BannerSearchDTO());
            return "pages/banner/list";
        }
    }
	
	@PostMapping("/banners/search")
	@PreAuthorize("@menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_BANNERS+"')")
	@ResponseBody
	public SearchResultDTO<BannerDTO> searchBannerAjax(@RequestBody BannerSearchDTO searchDTO,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by("sequence").ascending());
			return bannerService.searchBanner(searchDTO, pageable);
		} catch (Exception e) {
			log.error("Error searching banners: {}", e.getMessage());
			// Return empty result on error
			SearchResultDTO<BannerDTO> emptyResult = new SearchResultDTO<>();
			emptyResult.setResults(new ArrayList<>());
			emptyResult.setTotalRecords(0);
			emptyResult.setTotalPage(0);
			emptyResult.setPageNo(0);
			return emptyResult;
		}
	}
	
	private void commonModel(Model model, BannerDTO dto, BannerSearchDTO searchDTO) {
		model.addAttribute("searchDTO", searchDTO);
		model.addAttribute("dto", dto);
		model.addAttribute("statusList", ActiveStatus.getAll());
		model.addAttribute("typeList", BannerType.getAll());
		model.addAttribute("platformTypeList", PlatformType.getAll());
		Pageable pageable = PageRequest.of(0, searchDTO.getLimit(), Sort.by("sequence").ascending());
		try {
			model.addAttribute("bannerList", bannerService.searchBanner(searchDTO, pageable));
		} catch (Exception e) {
			log.error("Error searching banners: {}", e.getMessage());
			// Return empty result on error
			SearchResultDTO<BannerDTO> emptyResult = new SearchResultDTO<>();
			emptyResult.setResults(new ArrayList<>());
			emptyResult.setTotalRecords(0);
			emptyResult.setTotalPage(0);
			emptyResult.setPageNo(0);
			model.addAttribute("bannerList", emptyResult);
		}
	}
	
	@PostMapping("/banners/delete")
	@PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_MASTER_BANNERS+"')")
	public String deleteBanner(@RequestParam Long id, RedirectAttributes redirectAttributes) {
		try {
			bannerService.deleteBanner(id);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Banner deleted successfully!");
		} catch (Exception e) {
			log.error("Error deleting banner: {}", ExceptionUtils.getStackTrace(e));
			String message = e.getMessage();
			if (e instanceof DataIntegrityViolationException) {
				message = "Banner has been used! To delete banner the related data of banner should clear first!";
			}
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, message);
		}

		return "redirect:/banners";
	}

}
