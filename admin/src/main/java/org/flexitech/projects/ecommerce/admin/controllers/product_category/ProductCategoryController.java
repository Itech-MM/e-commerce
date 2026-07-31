package org.flexitech.projects.ecommerce.admin.controllers.product_category;

import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.services.size.SizeTemplateService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductCategoryController {

	private final SizeTemplateService sizeTemplateService;

	public ProductCategoryController(SizeTemplateService sizeTemplateService) {
		this.sizeTemplateService = sizeTemplateService;

	}

	@GetMapping("/manage-product-category")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_PRODUCT_CAT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_PRODUCT_CAT+"')")
	public String manageProductCategory(Model model) {
		model.addAttribute("sizeTemplateList", sizeTemplateService.getAllSizeTemplateByStatus(ActiveStatus.ACTIVE.getCode()));
		model.addAttribute("statusList", ActiveStatus.getAll());
		return "pages/product-category/manage-product-category";
	}

}
