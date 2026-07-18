package org.flexitech.projects.ecommerce.website.controllers;

import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.PlatformType;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerSearchDTO;
import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemSearchDTO;
import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.services.banner.BannerService;
import org.flexitech.projects.ecommerce.services.brand.BrandService;
import org.flexitech.projects.ecommerce.services.item.ItemService;
import org.flexitech.projects.ecommerce.services.product_category.ProductCategoryService;
import org.flexitech.projects.ecommerce.services.promotion.PromotionService;
import org.flexitech.projects.ecommerce.services.shop.ShopService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
public class HomeController {

	private final BannerService bannerService;
	private final BrandService brandService;
	private final ItemService itemService;
	private final ProductCategoryService productCategoryService;
	private final ShopService shopService;
	private final PromotionService promotionService;
	
	@GetMapping({"/", "/home"})
	public String home(Model model) {
		
		try {
			Pageable pageable = PageRequest.of(0, CommonConstants.ROW_PER_PAGE, Sort.by("sequence").ascending());
			BannerSearchDTO bannerSearchDTO = new BannerSearchDTO();
			bannerSearchDTO.setStatus(ActiveStatus.ACTIVE.getCode());
			bannerSearchDTO.setPlatformType(PlatformType.WEBSITE.getCode());
			SearchResultDTO<BannerDTO> bannerList = bannerService.searchBanner(bannerSearchDTO, pageable);
			
			
			List<BrandDTO> brands = this.brandService.getBrandsByStatus(ActiveStatus.ACTIVE.getCode());
			
			ItemSearchDTO itemSearchDTO = new ItemSearchDTO();
			itemSearchDTO.setNewArrivalStatus(ActiveStatus.ACTIVE.getCode());
			itemSearchDTO.setStatus(ActiveStatus.ACTIVE.getCode());
			itemSearchDTO.setPageNo(1);
			itemSearchDTO.setLimit(CommonConstants.ROW_PER_PAGE);
			SearchResultDTO<ItemDTO> newArrivalItemList = this.itemService.searchItems(itemSearchDTO, false);
			
			List<ProductCategoryDTO> popularCategoryList = this.productCategoryService.getPopularCategories();
			
			ItemSearchDTO bestSellerSearchDTO = new ItemSearchDTO();
			bestSellerSearchDTO.setPopularStatus(ActiveStatus.ACTIVE.getCode());
			bestSellerSearchDTO.setStatus(ActiveStatus.ACTIVE.getCode());
			bestSellerSearchDTO.setPageNo(1);
			bestSellerSearchDTO.setLimit(CommonConstants.ROW_PER_PAGE);
			SearchResultDTO<ItemDTO> bestSellerItemList = this.itemService.searchItems(bestSellerSearchDTO, false);
			
			List<ShopDTO> shopList = this.shopService.getAllShops();
			
			model.addAttribute("brandList", brands);
			model.addAttribute("bannerList", bannerList);
			model.addAttribute("newArrivalItemList", newArrivalItemList.getResults());
			model.addAttribute("popularCategoryList", popularCategoryList);
			model.addAttribute("bestSellerItemList", bestSellerItemList.getResults());
			model.addAttribute("shopList", shopList);
			
			model.addAttribute("promotions", promotionService.getActivePromotionsForHome());
		} catch (Exception e) {
			log.error("Error on home page :: {}", ExceptionUtils.getStackTrace(e));
		}
		
		return "pages/home/index";
	}
	
}
