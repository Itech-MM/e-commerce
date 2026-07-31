package org.flexitech.projects.ecommerce.admin.controllers.promotion;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.PromotionStatus;
import org.flexitech.projects.ecommerce.commons.enums.RewardType;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemSearchDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionSearchDTO;
import org.flexitech.projects.ecommerce.services.product_category.ProductCategoryService;
import org.flexitech.projects.ecommerce.services.promotion.PromotionItemService;
import org.flexitech.projects.ecommerce.services.promotion.PromotionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
@RequiredArgsConstructor
public class PromotionController {

	private final PromotionService promotionService;
	private final PromotionItemService promotionItemService;
	private final ProductCategoryService productCategoryService;
	
	@GetMapping("/promotion")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PROMO_CREATE+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PROMO_CREATE+"')")
	public String promotionSetup(Model model, @RequestParam(required = false) Long id, HttpServletRequest request) {
		PromotionDTO promotion = new PromotionDTO();

		if (CommonValidators.validLong(id)) {
			try {
				promotion = promotionService.getPromotionById(id);
				
				List<ProductCategoryDTO> productCategoryList = productCategoryService
						.getCategoryTree(ActiveStatus.ACTIVE.getCode());
				model.addAttribute("productCategoryList", productCategoryList);
				
			} catch (Exception e) {
				log.error("Error on fetching promotion: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}

		commonModel(model, promotion);

		Map<String, ?> inputFlashMap = RequestContextUtils.getInputFlashMap(request);
		if (inputFlashMap != null) {
			inputFlashMap.forEach(model::addAttribute);
		}

		return "pages/promotion/setup";
	}

	@PostMapping("/promotion/save")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_PROMO_CREATE+"')")
	public String managePromotion(@Valid @ModelAttribute PromotionDTO promotionDTO, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {

		if (result.hasErrors()) {
			commonModel(model, promotionDTO);
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please check all fields!");
			return "pages/promotion/setup";
		}

		try {
			boolean update = promotionDTO.getId() != null;
			promotionDTO = promotionService.managePromotion(promotionDTO);

			if (update) {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"Promotion updated successfully!");
			} else {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"Promotion created successfully!");
			}

			return "redirect:/promotion?id=" + promotionDTO.getId();

		} catch (Exception e) {
			log.error("Error saving promotion: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			commonModel(model, promotionDTO);
			return "pages/promotion/setup";
		}
	}

	@GetMapping("/promotions")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PROMO_LIST+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PROMO_LIST+"')")
	public String promotionList(Model model) {
		model.addAttribute("promotionSearchDTO", new PromotionSearchDTO());
		model.addAttribute("statusList", PromotionStatus.getAll());
		return "pages/promotion/index";
	}

	@PostMapping("/promotions/search")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PROMO_LIST+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PROMO_LIST+"')")
	@ResponseBody
	public SearchResultDTO<PromotionDTO> searchPromotionsAjax(@RequestBody PromotionSearchDTO searchDTO) {
		try {
			return promotionService.searchPromotions(searchDTO);
		} catch (Exception e) {
			log.error("Error searching promotions: {}", ExceptionUtils.getStackTrace(e));
			SearchResultDTO<PromotionDTO> errorResult = new SearchResultDTO<>();
			errorResult.setResults(new ArrayList<>());
			errorResult.setTotalRecords(0);
			errorResult.setPageNo(1);
			errorResult.setLimit(CommonConstants.ROW_PER_PAGE);
			return errorResult;
		}
	}

	@PostMapping("/promotions/items/bulk")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_PROMO_CREATE+"')")
	@ResponseBody
	public ResponseEntity<?> savePromotionItemsBulk(@RequestBody List<PromotionItemDTO> items) {
		try {
			if (items == null || items.isEmpty()) {
				return ResponseEntity.badRequest().body(Map.of("message", "No valid items selected for promotion assignment."));
			}

			Long promotionId = items.get(0).getPromotionId();
			
			if (promotionId == null) {
				return ResponseEntity.badRequest().body(Map.of("message", "Promotion identity context is missing."));
			}

			promotionItemService.bulkManagePromotionItems(items, promotionId);
			
			return ResponseEntity.ok(Map.of(
				"status", "success", 
				"message", "Promotion items configured successfully!"
			));

		} catch (Exception e) {
			log.error("Error executing bulk promotion item save: {}", ExceptionUtils.getStackTrace(e));
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
				"status", "error", 
				"message", e.getMessage() != null ? e.getMessage() : "Server encountered an error saving promotion items."
			));
		}
	}
	
	@PostMapping("/promotions/{promotionId}/items/search")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PROMO_CREATE+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PROMO_CREATE+"')")
	@ResponseBody
	public SearchResultDTO<PromotionItemDTO> searchPromotionItemsAjax(
	        @PathVariable Long promotionId, @RequestBody PromotionItemSearchDTO searchDTO) {
	    searchDTO.setPromotionId(promotionId);
	    try {
	        return promotionItemService.searchPromotionItems(searchDTO);
	    } catch (Exception e) {
	        log.error("Error searching promotion items: {}", ExceptionUtils.getStackTrace(e));
	        SearchResultDTO<PromotionItemDTO> errorResult = new SearchResultDTO<>();
	        errorResult.setResults(new ArrayList<>());
	        errorResult.setTotalRecords(0);
	        errorResult.setPageNo(1);
	        errorResult.setLimit(CommonConstants.ROW_PER_PAGE);
	        return errorResult;
	    }
	}

	@PostMapping("/promotions/items/remove")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_PROMO_CREATE+"')")
	@ResponseBody
	public ResponseEntity<?> removePromotionItem(@RequestParam Long id) {
	    try {
	        promotionItemService.removePromotionItem(id);
	        return ResponseEntity.ok(Map.of("status", "success", "message", "Item removed from promotion."));
	    } catch (Exception e) {
	        log.error("Error removing promotion item: {}", ExceptionUtils.getStackTrace(e));
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(Map.of("status", "error", "message", e.getMessage()));
	    }
	}

	private void commonModel(Model model, PromotionDTO promotionDTO) {
		model.addAttribute("promotionDTO", promotionDTO);
		model.addAttribute("statusList", PromotionStatus.getAll());
		model.addAttribute("rewardTypeList", RewardType.getAll());
	}
}