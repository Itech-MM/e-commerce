package org.flexitech.projects.ecommerce.admin.controllers.product_category;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductCategoryController {
	
	@GetMapping("/manage-product-cateogry")
	public String manageProductCategory(Model model) {
		
		return "pages/product-category/manage-product-category";
	}
	
}
