package org.flexitech.projects.ecommerce.website.controllers.promotion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.RewardType;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemSearchDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionSearchDTO;
import org.flexitech.projects.ecommerce.services.item.ItemService;
import org.flexitech.projects.ecommerce.services.product_category.ProductCategoryService;
import org.flexitech.projects.ecommerce.services.promotion.PromotionItemService;
import org.flexitech.projects.ecommerce.services.promotion.PromotionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/promotion")
@RequiredArgsConstructor
public class PromotionController {

	private final PromotionService promotionService;
	private final PromotionItemService promotionItemService;
	private final ItemService itemService;
	private final ProductCategoryService productCategoryService;
	
	@GetMapping
	public String list(
			@RequestParam(defaultValue = "1") int pageNo,
			@RequestParam(defaultValue = "" + CommonConstants.ROW_PER_PAGE) int limit,
			Model model) {
		
		PromotionSearchDTO searchDTO = new PromotionSearchDTO();
		searchDTO.setPageNo(pageNo);
		searchDTO.setLimit(limit);
		searchDTO.setOnlyActivePromotionStatus(1); 

		SearchResultDTO<PromotionDTO> promotionResult = promotionService.searchPromotions(searchDTO);

		model.addAttribute("promotionResult", promotionResult);
		model.addAttribute("promotions", promotionResult.getResults());
		model.addAttribute("currentPage", pageNo);
		
		return "pages/promotion/list";
	}

	@GetMapping("/detail/{id}")
	public String detail(@PathVariable Long id, Model model) {

		PromotionDTO promotion = promotionService.getPromotionById(id);
		if (promotion == null) {
			return "redirect:/";
		}

		PromotionItemSearchDTO searchDTO = new PromotionItemSearchDTO();
		searchDTO.setPromotionId(id);
		searchDTO.setPageNo(1);
		searchDTO.setLimit(CommonConstants.ROW_PER_PAGE);

		SearchResultDTO<PromotionItemDTO> promotionItemResult = promotionItemService.searchPromotionItems(searchDTO);
		List<ItemDTO> itemList = resolveItems(promotionItemResult.getResults());

		model.addAttribute("promotion", promotion);
		model.addAttribute("itemList", itemList);
		model.addAttribute("categoryList", productCategoryService.getCategoryTree(ActiveStatus.ACTIVE.getCode()));
		model.addAttribute("rewardTypeList", RewardType.getAll());

		return "pages/promotion/index";
	}

	@GetMapping("/{promotionId}/items")
	@ResponseBody
	public Map<String, Object> items(@PathVariable("promotionId") Long promotionId,
			@RequestParam(value = "categoryId", required = false) Long categoryId,
			@RequestParam(value = "rewardType", required = false) Integer rewardType,
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "page", defaultValue = "0") int page,
			@RequestParam(value = "size", defaultValue = "" + CommonConstants.ROW_PER_PAGE) int size) {

		PromotionItemSearchDTO searchDTO = new PromotionItemSearchDTO();
		searchDTO.setPromotionId(promotionId);
		searchDTO.setCategoryId(categoryId);
		searchDTO.setName(name);
		searchDTO.setPageNo(page + 1);
		searchDTO.setLimit(size);

		SearchResultDTO<PromotionItemDTO> result = promotionItemService.searchPromotionItems(searchDTO);

		List<PromotionItemDTO> promotionItems = result.getResults();
		if (rewardType != null) {
			promotionItems = promotionItems.stream().filter(pi -> rewardType.equals(pi.getRewardType()))
					.collect(Collectors.toList());
		}

		List<ItemDTO> itemList = resolveItems(promotionItems);

		Map<String, Object> response = new HashMap<>();
		response.put("content", itemList);
		response.put("last", !Boolean.TRUE.equals(result.getHasNextPage()));
		return response;
	}
	private List<ItemDTO> resolveItems(List<PromotionItemDTO> promotionItems) {
		if (promotionItems == null || promotionItems.isEmpty()) {
			return Collections.emptyList();
		}

		List<Long> itemIds = new ArrayList<>();
		for (PromotionItemDTO pi : promotionItems) {
			itemIds.add(pi.getItemId());
		}

		return itemService.getItemsByIds(itemIds, null, false);
	}
}