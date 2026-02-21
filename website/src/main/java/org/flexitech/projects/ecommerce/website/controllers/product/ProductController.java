package org.flexitech.projects.ecommerce.website.controllers.product;

import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.PlatformType;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerSearchDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductSearchDTO;
import org.flexitech.projects.ecommerce.services.banner.BannerService;
import org.flexitech.projects.ecommerce.services.brand.BrandService;
import org.flexitech.projects.ecommerce.services.item.ItemService;
import org.flexitech.projects.ecommerce.services.product.ProductService;
import org.flexitech.projects.ecommerce.services.product_category.ProductCategoryService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

	private final BrandService brandService;
	private final ProductCategoryService categoryService;
	private final BannerService bannerService;

	@GetMapping
	public String products(@ModelAttribute ProductSearchDTO searchDTO, Model model) {

		searchDTO.setStatus(ActiveStatus.ACTIVE.getCode());
		
		try {
			Pageable pageable = PageRequest.of(0, CommonConstants.ROW_PER_PAGE, Sort.by("sequence").ascending());
			BannerSearchDTO bannerSearchDTO = new BannerSearchDTO();
			bannerSearchDTO.setStatus(ActiveStatus.ACTIVE.getCode());
			bannerSearchDTO.setPlatformType(PlatformType.WEBSITE.getCode());
			SearchResultDTO<BannerDTO> bannerList = bannerService.searchBanner(bannerSearchDTO, pageable);

			model.addAttribute("bannerList", bannerList);
			model.addAttribute("searchDTO", searchDTO);
			model.addAttribute("brandList", brandService.getBrandsByStatus(ActiveStatus.ACTIVE.getCode()));
			model.addAttribute("productCategoryList",
					categoryService.getAllParentCategories(ActiveStatus.ACTIVE.getCode()));
			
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
					item = this.itemService.getItemById(itemId);
				}

				List<ItemDTO> productItemList = this.itemService.getAllProductItem(id);

				ProductSearchDTO relatedProductSearch = new ProductSearchDTO();
				relatedProductSearch.setStatus(ActiveStatus.ACTIVE.getCode());
				relatedProductSearch.setExcludeId(id);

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
			} catch (Exception e) {
				log.error("Error on product detail :: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, messageSource.getMessage("error.product.detail",
						null, "An error occurred", LocaleContextHolder.getLocale()));
			}
		}
		return "pages/product/detail";
	}

}
