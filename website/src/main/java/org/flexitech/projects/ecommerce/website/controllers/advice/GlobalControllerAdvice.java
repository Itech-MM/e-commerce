package org.flexitech.projects.ecommerce.website.controllers.advice;

import java.util.Collections;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.PlatformType;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerSearchDTO;
import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.services.brand.BrandService;
import org.flexitech.projects.ecommerce.services.product_category.ProductCategoryService;
import org.flexitech.projects.ecommerce.services.shop.ShopService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalControllerAdvice {
	private final ShopService shopService;
	private final ProductCategoryService productCategoryService;
	private final BrandService brandService;
	
	@ModelAttribute("shop")
    public ShopDTO getCurrentShop() {
        return shopService.getCurrentShop();
    }
	
	@ModelAttribute("categoryTree")
	public List<ProductCategoryDTO> getCategoryTree(){
		return productCategoryService.getCategoryTree(ActiveStatus.ACTIVE.getCode());
	}
	
	@ModelAttribute("brandList")
	public List<BrandDTO> getBrandsList(){
		try {
			return brandService.getBrandsByStatus(ActiveStatus.ACTIVE.getCode());
		} catch (Exception e) {
			log.error("Error on getting brands.");
		}
		return Collections.emptyList();
	}
	
}
