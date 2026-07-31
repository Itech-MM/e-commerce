package org.flexitech.projects.ecommerce.admin.controllers.shop;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.shop.ShopItemBulkUpdateDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopItemDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopItemSearchDTO;
import org.flexitech.projects.ecommerce.services.shop.ShopService;
import org.flexitech.projects.ecommerce.services.shop_item.ShopItemService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/shop/items")
@RequiredArgsConstructor
@Slf4j
public class ShopItemController {

	private final ShopItemService shopItemService;
	private final ShopService shopService;

	@GetMapping
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_SHOP_ITEMS+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_SHOP_ITEMS+"')")
	public String shopItemPage(Model model, @RequestParam(required = false) Long shopId) {
		ShopItemSearchDTO searchDTO = new ShopItemSearchDTO();
		if (CommonValidators.validLong(shopId)) {
			searchDTO.setShopId(shopId);
		}
		model.addAttribute("searchDTO", searchDTO);
		model.addAttribute("shopList", shopService.getAllShops());
		return "pages/shop/items/list";
	}

	@PostMapping("/search")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_SHOP_ITEMS+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_SHOP_ITEMS+"')")
	@ResponseBody
	public BaseResponse<SearchResultDTO<ShopItemDTO>> searchShopItem(@RequestBody ShopItemSearchDTO searchDTO) {
		BaseResponse<SearchResultDTO<ShopItemDTO>> response = new BaseResponse<>();
		try {
			if (!CommonValidators.validInteger(searchDTO.getPageNo())) {
				searchDTO.setPageNo(1);
			}
			if (!CommonValidators.validInteger(searchDTO.getLimit())) {
				searchDTO.setLimit(CommonConstants.ROW_PER_PAGE);
			}
			response.setData(shopItemService.searchShopItems(searchDTO));
		} catch (Exception e) {
			log.error("Error on shop item search :: {}", ExceptionUtils.getStackTrace(e));
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage(e.getMessage());
		}
		return response;
	}

	@GetMapping("/{id}")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_SHOP_ITEMS+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_SHOP_ITEMS+"')")
	@ResponseBody
	public BaseResponse<ShopItemDTO> getShopItem(@PathVariable Long id) {
		try {
			ShopItemDTO dto = shopItemService.getShopItemById(id);
			return BaseResponse.success(dto, "Shop item retrieved successfully", HttpStatus.OK.value());
		} catch (Exception e) {
			log.error("Error fetching shop item :: {}", ExceptionUtils.getStackTrace(e));
			return BaseResponse.fail(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
		}
	}

	@PostMapping("/save")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_SHOP_ITEMS+"')")
	@ResponseBody
	public BaseResponse<ShopItemDTO> saveShopItem(@Valid @RequestBody ShopItemDTO dto, BindingResult result) {
		if (result.hasErrors()) {
			return BaseResponse.fail("Validation failed", HttpStatus.BAD_REQUEST.value(), result.getAllErrors());
		}
		try {
			ShopItemDTO saved = shopItemService.saveShopItem(dto);
			return BaseResponse.success(saved, "Shop item saved successfully", HttpStatus.OK.value());
		} catch (Exception e) {
			log.error("Error saving shop item :: {}", ExceptionUtils.getStackTrace(e));
			return BaseResponse.fail(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
		}
	}

	@PostMapping("/delete")
	@PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_SHOP_ITEMS+"')")
	@ResponseBody
	public BaseResponse<Void> deleteShopItem(@RequestParam Long id) {
		BaseResponse<Void> response = new BaseResponse<>();
		try {
			shopItemService.deleteShopItem(id);
			response.setStatusCode(HttpStatus.OK.value());
			response.setMessage("Item deleted successfully.");
		} catch (Exception e) {
			log.error("Error deleting shop item :: {}", ExceptionUtils.getStackTrace(e));
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage(e.getMessage());
		}
		return response;
	}

	@PostMapping("/bulk-delete")
	@PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_SHOP_ITEMS+"')")
	@ResponseBody
	public BaseResponse<Void> bulkDeleteShopItems(@RequestParam("ids") String ids) {
		BaseResponse<Void> response = new BaseResponse<>();
		try {
			List<Long> idList = Arrays.stream(ids.split(",")).map(String::trim).map(Long::parseLong)
					.collect(Collectors.toList());
			shopItemService.deleteShopItems(idList);
			response.setStatusCode(HttpStatus.OK.value());
			response.setMessage("Selected items deleted successfully.");
		} catch (Exception e) {
			log.error("Error in bulk delete :: {}", ExceptionUtils.getStackTrace(e));
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage(e.getMessage());
		}
		return response;
	}

	@PostMapping("/bulk")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_SHOP_ITEMS+"')")
	@ResponseBody
	public BaseResponse<ShopItemBulkUpdateDTO> bulkUpdateShopItem(@Valid @RequestBody ShopItemBulkUpdateDTO dto,
			BindingResult result) {
		BaseResponse<ShopItemBulkUpdateDTO> response = new BaseResponse<>();
		if (result.hasErrors()) {
			response.setData(dto);
			response.setStatusCode(HttpStatus.BAD_REQUEST.value());
			response.setMessage("Validation failed for bulk update.");
			response.setErrors(result.getAllErrors());
			return response;
		}
		try {
			List<ShopItemDTO> updatedItems = shopItemService.bulkUpdateShopItems(dto.getItems(), dto.getShopId());
			dto.setItems(updatedItems);
			response.setData(dto);
			response.setStatusCode(HttpStatus.OK.value());
			response.setMessage("Bulk update successful.");
		} catch (Exception e) {
			log.error("Error in bulk update :: {}", ExceptionUtils.getStackTrace(e));
			response.setData(dto);
			response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			response.setMessage("Error during bulk update: " + e.getMessage());
		}
		return response;
	}
}