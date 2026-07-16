package org.flexitech.projects.ecommerce.website.controllers.product;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.PlatformType;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.banner.BannerDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerSearchDTO;
import org.flexitech.projects.ecommerce.dto.color.ColorTemplateDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemSearchDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductSearchDTO;
import org.flexitech.projects.ecommerce.dto.size.SizeTemplateItemDTO;
import org.flexitech.projects.ecommerce.services.banner.BannerService;
import org.flexitech.projects.ecommerce.services.item.ItemService;
import org.flexitech.projects.ecommerce.services.product.ProductService;
import org.flexitech.projects.ecommerce.services.shop.ShopService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
@RequiredArgsConstructor
@RequestMapping("product")
public class ProductController {

	private final ProductService productService;
	private final ItemService itemService;
	private final MessageSource messageSource;

	private final BannerService bannerService;
	private final ShopService shopService;

	@GetMapping
	public String products(@ModelAttribute ProductSearchDTO searchDTO, Model model) {

		searchDTO.setStatus(ActiveStatus.ACTIVE.getCode());
		searchDTO.setExcludeZeroItem(true);

		try {
			Pageable pageable = PageRequest.of(0, CommonConstants.ROW_PER_PAGE, Sort.by("sequence").ascending());
			BannerSearchDTO bannerSearchDTO = new BannerSearchDTO();
			bannerSearchDTO.setStatus(ActiveStatus.ACTIVE.getCode());
			bannerSearchDTO.setPlatformType(PlatformType.WEBSITE.getCode());
			SearchResultDTO<BannerDTO> bannerList = bannerService.searchBanner(bannerSearchDTO, pageable);

			model.addAttribute("bannerList", bannerList);
			model.addAttribute("searchDTO", searchDTO);
			model.addAttribute("productList", productService.searchProduct(searchDTO));

		} catch (Exception e) {
			log.error("error on product search page:: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Error on product search");
		}

		return "pages/product/index";
	}

	@GetMapping("detail")
	public String productDetail(Model model, @RequestParam(required = false) Long id,
			@RequestParam(required = false) Long itemId) {

		if (!CommonValidators.validLong(id)) {
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, messageSource.getMessage("error.product.detail",
					null, "An error occurred", LocaleContextHolder.getLocale()));
		} else {
			try {
				ProductDTO product = this.productService.getProductById(id);
				ItemDTO item = new ItemDTO();
				if (CommonValidators.validLong(itemId)) {
					item = this.itemService.getItemDetail(itemId, null, false);
				}

				List<ItemDTO> productItemList = this.itemService.getAllProductItem(id, false);

				ProductSearchDTO relatedProductSearch = new ProductSearchDTO();
				relatedProductSearch.setStatus(ActiveStatus.ACTIVE.getCode());
				relatedProductSearch.setExcludeId(id);
				relatedProductSearch.setExcludeZeroItem(true);

				if (product.getProductCategory() != null)
					relatedProductSearch.setProductCategoryId(product.getProductCategory().getId());

				SearchResultDTO<ProductDTO> relatedProducts = productService.searchProduct(relatedProductSearch);

				if (!CommonValidators.validLong(item.getId()) && CommonValidators.validList(productItemList)) {
					item = productItemList.get(0);
				}

				model.addAttribute("selectedItem", item);
				model.addAttribute("productItemList", productItemList);
				model.addAttribute("product", product);
				model.addAttribute("relatedProducts", relatedProducts.getResults());
				model.addAttribute("shopList", shopService.getAllShops());
				Set<ColorTemplateDTO> distinctColors = new LinkedHashSet<>();
				Set<SizeTemplateItemDTO> distinctSizes = new LinkedHashSet<>();
				for (ItemDTO i : productItemList) {
					ColorTemplateDTO col = i.getColorTemplateDTO();
					col.setItemId(i.getId());

					SizeTemplateItemDTO size = i.getSizeTemplateItemDTO();
					size.setItemId(i.getId());
					distinctColors.add(col);
					distinctSizes.add(size);
				}

				model.addAttribute("distinctColors", distinctColors);
				model.addAttribute("distinctSizes", distinctSizes);
			} catch (Exception e) {
				log.error("Error on product detail :: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, messageSource.getMessage("error.product.detail",
						null, "An error occurred", LocaleContextHolder.getLocale()));
			}
		}
		return "pages/product/detail";
	}

	@GetMapping("/new-arrivals")
	public String newArrivalPage(Model model) {
		ItemSearchDTO searchDTO = new ItemSearchDTO();
		searchDTO.setNewArrivalStatus(ActiveStatus.ACTIVE.getCode());
		searchDTO.setPageNo(1);
		
		SearchResultDTO<ItemDTO> items = this.itemService.searchItems(searchDTO, false);
		
		model.addAttribute("itemList", items);
		model.addAttribute("searchDTO", searchDTO);
		return "pages/product/new-arrivals";
	}
	
	@GetMapping("/get-item-detail")
	@ResponseBody
	public ResponseEntity<?> getItemDetail(@RequestParam Long itemId, @RequestParam(required = false) Long shopId) {

		try {
			ItemDTO item = this.itemService.getItemDetail(itemId, shopId, false);
			if (!CommonValidators.isValidObject(item)) {
				return ResponseEntity.internalServerError().body(messageSource.getMessage("error.item.get_detail_error",
						null, "An error occurred", LocaleContextHolder.getLocale()));
			}
			return ResponseEntity.ok(item);
		} catch (Exception e) {
			log.error("Error on getting item detail:: {}", ExceptionUtils.getStackTrace(e));
			return ResponseEntity.internalServerError().body(messageSource.getMessage("error.item.get_detail_error",
					null, "An error occurred", LocaleContextHolder.getLocale()));
		}
	}
	
	@GetMapping("/get-available-size")
	@ResponseBody
	public ResponseEntity<?> getAvailableColorBySizeAndItem(@RequestParam Long colorId, @RequestParam Long productId){
		try {
			ItemSearchDTO searchDTO = new ItemSearchDTO();
			searchDTO.setProductId(productId);
			searchDTO.setColorId(colorId);
			searchDTO.setLimit(100);
			SearchResultDTO<ItemDTO> searchResult = this.itemService.searchItems(searchDTO, false);
			
			return ResponseEntity.ok(searchResult.getResults());
		}catch (Exception e) {
			log.error("Error on getting item detail:: {}", ExceptionUtils.getStackTrace(e));
			return ResponseEntity.internalServerError().body(messageSource.getMessage("error.item.get_detail_error",
					null, "An error occurred", LocaleContextHolder.getLocale()));
		}
	}
	
	@GetMapping("/get-item-quantity")
	@ResponseBody
	public BaseResponse<Integer> getAvailableItemQuantityInShop(@RequestParam Long itemId, @RequestParam(required = false) Long shopId){
		return BaseResponse.success(itemService.getAvailableItemQuantityInShop(itemId, shopId), "", HttpStatus.OK.value());
	}

	@PostMapping("/search")
	@ResponseBody
	public BaseResponse<List<ProductDTO>> searchProduct(@RequestBody ProductSearchDTO searchDTO){
		try {
			return BaseResponse.success(productService.searchProduct(searchDTO).getResults(), "Search product success!", HttpStatus.OK.value());
		} catch (Exception e) {
			return BaseResponse.fail(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
		}
	}
	
}
