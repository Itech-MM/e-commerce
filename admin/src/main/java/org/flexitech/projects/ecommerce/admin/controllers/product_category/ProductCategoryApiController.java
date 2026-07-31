package org.flexitech.projects.ecommerce.admin.controllers.product_category;

import java.util.List;

import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;
import org.flexitech.projects.ecommerce.services.product_category.ProductCategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
public class ProductCategoryApiController {

    private final ProductCategoryService categoryService;

    public ProductCategoryApiController(ProductCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/tree")
    @PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_PRODUCT_CAT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_PRODUCT_CAT+"')")
    public ResponseEntity<List<ProductCategoryDTO>> getCategoryTree() {
        try {
            List<ProductCategoryDTO> categoryTree = categoryService.getCategoryTree(null);
            return ResponseEntity.ok(categoryTree);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    @PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_PRODUCT_CAT+"')")
    public ResponseEntity<?> saveCategory(@ModelAttribute ProductCategoryDTO categoryDTO) {
        try {
            ProductCategoryDTO savedCategory = categoryService.manageProductCategory(categoryDTO);
            return ResponseEntity.ok(savedCategory);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_MASTER_PRODUCT_CAT+"')")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deteleteProductCategory(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_PRODUCT_CAT+"')")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            categoryService.updateCategoryStatus(id, status);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}