package org.flexitech.projects.ecommerce.admin.controllers.brand;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.flexitech.projects.ecommerce.services.brand.BrandService;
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
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping("/brands")
    @PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_BRANDS+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_BRANDS+"')")
    public String brandSetup(Model model, @RequestParam(required = false) Long id) {

        BrandDTO brand = new BrandDTO();

        if(CommonValidators.validLong(id)) {
            try {
                brand = this.brandService.getBrandById(id);
            } catch (Exception e) {
                log.error("Error on brand :: {}", ExceptionUtils.getStackTrace(e));
                model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            }
        }

        commonModel(model, brand);
        return "pages/brand/setup";
    }

    @PostMapping("/brands")
    @PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_BRANDS+"')")
    public String manageBrand(@Valid @ModelAttribute BrandDTO brandDTO,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            commonModel(model, brandDTO);
            return "pages/brand/setup";
        }

        try {
            brandService.manageBrand(brandDTO);

            if (brandDTO.getId() != null) {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Brand updated successfully!");
            } else {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Brand created successfully!");
            }

            return "redirect:/brands";

        } catch (Exception e) {
            log.error("Error saving brand: {}", ExceptionUtils.getStackTrace(e));
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            commonModel(model, brandDTO);
            return "pages/brand/setup";
        }
    }

    private void commonModel(Model model, BrandDTO brandDTO) {
        model.addAttribute("brandDTO", brandDTO);
        model.addAttribute("statusList", ActiveStatus.getAll());

        // Add brand list for the table
        try {
            List<BrandDTO> brandList = brandService.getBrandsByStatus(null);
            model.addAttribute("brandList", brandList);
        } catch (Exception e) {
            log.error("Error loading brand list: {}", e.getMessage());
            model.addAttribute("brandList", new ArrayList<BrandDTO>());
        }
    }
}
