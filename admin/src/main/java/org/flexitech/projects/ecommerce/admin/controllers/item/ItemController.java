package org.flexitech.projects.ecommerce.admin.controllers.item;

import java.util.ArrayList;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemSearchDTO;
import org.flexitech.projects.ecommerce.services.item.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class ItemController {

	@Autowired
	private ItemService itemService;

	@PostMapping("/product/{id}/items")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_PRODUCT_SETUP+"')")
	public String manageProductItem(@Valid @ModelAttribute ItemDTO itemDTO, BindingResult result,
			@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {

		redirectAttributes.addFlashAttribute("itemDTO", itemDTO);
		itemService.validateItemDTO(itemDTO, result);
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute(BindingResult.MODEL_KEY_PREFIX + "itemDTO", result);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE,
					"Please check all fields in the item form!");
			return "redirect:/product?id=" + id + "&openItemsTab=true&openItemForm=true";
		}

		try {
			itemDTO.setProductId(id);
			itemService.manageItem(itemDTO);

			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
					itemDTO.getId() != null ? "Item updated successfully!" : "Item created successfully!");
			redirectAttributes.addFlashAttribute("openItemsTab", true);

		} catch (Exception e) {
			log.error("Exception on item setup: {}", ExceptionUtils.getStackTrace(e));
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE,
					"Error saving item: " + e.getMessage());
			redirectAttributes.addFlashAttribute("openItemsTab", true);
			redirectAttributes.addFlashAttribute("openItemForm", true);
		}

		return "redirect:/product?id=" + id+ "&openItemsTab=true&openItemForm=false";
	}

	@GetMapping("/product/{productId}/items/{itemId}/edit")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_SETUP+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_SETUP+"')")
	public String editItem(@PathVariable Long productId, @PathVariable Long itemId,
			RedirectAttributes redirectAttributes) {
		try {
			ItemDTO itemDTO = itemService.getItemById(itemId, null, true);
			redirectAttributes.addFlashAttribute("itemDTO", itemDTO);
			redirectAttributes.addFlashAttribute("openItemsTab", true);
			redirectAttributes.addFlashAttribute("openItemForm", true);
		} catch (Exception e) {
			log.error("Error fetching item for edit: {}", ExceptionUtils.getStackTrace(e));
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Error loading item for edit");
		}
		return "redirect:/product?id=" + productId + "&openItemsTab=true&openItemForm=true";
	}

	@GetMapping("/products/items")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_ITEM_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_ITEM_SEARCH+"')")
	public String productList(Model model) {
		model.addAttribute("itemSearchDTO", new ItemSearchDTO());
		return "pages/product/item-list";
	}

	@PostMapping("/products/items/search")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_ITEM_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_ITEM_SEARCH+"')")
	@ResponseBody
	public SearchResultDTO<ItemDTO> searchProductsAjax(@RequestBody ItemSearchDTO searchDTO) {
		try {
			return itemService.searchItems(searchDTO, true);
		} catch (Exception e) {
			log.error("Error searching items: {}", ExceptionUtils.getStackTrace(e));
			SearchResultDTO<ItemDTO> errorResult = new SearchResultDTO<>();
			errorResult.setResults(new ArrayList<>());
			errorResult.setTotalRecords(0);
			errorResult.setPageNo(1);
			errorResult.setLimit(CommonConstants.ROW_PER_PAGE);
			return errorResult;
		}
	}

	@PostMapping("/product/{productId}/items/{itemId}/delete")
	@PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_PRODUCT_SETUP+"')")
	public String deleteItem(@PathVariable Long productId, @PathVariable Long itemId,
			RedirectAttributes redirectAttributes) {
		try {
			itemService.deleteItem(itemId);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Item deleted successfully!");
			redirectAttributes.addFlashAttribute("openItemsTab", true);
		} catch (Exception e) {
			log.error("Error deleting item: {}", ExceptionUtils.getStackTrace(e));
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE,
					"Error deleting item: " + e.getMessage());
			redirectAttributes.addFlashAttribute("openItemsTab", true);
		}
		return "redirect:/product?id=" + productId + "&openItemsTab=true&openItemForm=false";
	}

}
