package org.flexitech.projects.ecommerce.admin.controllers.product_type;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.product_type.ProductTypeDTO;
import org.flexitech.projects.ecommerce.services.product_type.ProductTypeService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class ProductTypeController {

    private final ProductTypeService productTypeService;

    public ProductTypeController(ProductTypeService productTypeService) {
        this.productTypeService = productTypeService;
    }

    @GetMapping("/product-types")
    @PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_PRODUCT_TYPES+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_PRODUCT_TYPES+"')")
    public String productTypeSetup(Model model, @RequestParam(required = false) Long id) {

        ProductTypeDTO productType = new ProductTypeDTO();

        if(CommonValidators.validLong(id)) {
            try {
                productType = this.productTypeService.getProductTypeById(id);
            } catch (Exception e) {
                log.error("Error on productType :: {}", ExceptionUtils.getStackTrace(e));
                model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            }
        }

        commonModel(model, productType);
        return "pages/product-type/setup";
    }

    @PostMapping("/product-types")
    @PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_PRODUCT_TYPES+"')")
    public String manageProductType(@Valid @ModelAttribute ProductTypeDTO productTypeDTO,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            commonModel(model, productTypeDTO);
            return "pages/product-type/setup";
        }

        try {
            productTypeService.manageProductType(productTypeDTO);

            if (productTypeDTO.getId() != null) {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "ProductType updated successfully!");
            } else {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "ProductType created successfully!");
            }

            return "redirect:/product-types";

        } catch (Exception e) {
            log.error("Error saving productType: {}", ExceptionUtils.getStackTrace(e));
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            commonModel(model, productTypeDTO);
            return "pages/product-type/setup";
        }
    }

    private void commonModel(Model model, ProductTypeDTO productTypeDTO) {
        model.addAttribute("productTypeDTO", productTypeDTO);
        model.addAttribute("statusList", ActiveStatus.getAll());

        // Add productType list for the table
        try {
            List<ProductTypeDTO> productTypeList = productTypeService.getProductTypesByStatus(null);
            model.addAttribute("productTypeList", productTypeList);
        } catch (Exception e) {
            log.error("Error loading productType list: {}", e.getMessage());
            model.addAttribute("productTypeList", new ArrayList<ProductTypeDTO>());
        }
    }
}