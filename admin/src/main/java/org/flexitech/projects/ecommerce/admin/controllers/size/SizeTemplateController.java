package org.flexitech.projects.ecommerce.admin.controllers.size;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.size.SizeTemplateDTO;
import org.flexitech.projects.ecommerce.dto.size.SizeTemplateItemDTO;
import org.flexitech.projects.ecommerce.services.size.SizeTemplateItemService;
import org.flexitech.projects.ecommerce.services.size.SizeTemplateService;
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
public class SizeTemplateController {

    private final SizeTemplateService sizeTemplateService;
    private final SizeTemplateItemService sizeTemplateItemService;

    public SizeTemplateController(SizeTemplateService sizeTemplateService, 
                                 SizeTemplateItemService sizeTemplateItemService) {
        this.sizeTemplateService = sizeTemplateService;
        this.sizeTemplateItemService = sizeTemplateItemService;
    }

    @GetMapping("/size-template")
    @PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_MASTER_SIZE_TEMP+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_MASTER_SIZE_TEMP+"')")
    public String sizeTemplateSetup(Model model, 
                                   @RequestParam(required = false) Long id,
                                   @RequestParam(required = false) Long itemId,
                                   @RequestParam(required = false) String activeTab) {

        SizeTemplateDTO sizeTemplate = new SizeTemplateDTO();
        List<SizeTemplateItemDTO> sizeTemplateItems = new ArrayList<>();
        SizeTemplateItemDTO sizeTemplateItemDTO = new SizeTemplateItemDTO();
        if (CommonValidators.validLong(id)) {
            try {
                sizeTemplate = sizeTemplateService.getSizeTemplateById(id);
                if(CommonValidators.validLong(itemId)) {
                	sizeTemplateItemDTO = this.sizeTemplateItemService.getSizeTemplateItemById(itemId);
                }
                sizeTemplateItems = sizeTemplateItemService.getAllSizeTemplateItemByTemplateAndStatus(id, null);
            } catch (Exception e) {
                log.error("Error on fetching size template: {}", ExceptionUtils.getStackTrace(e));
                model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            }
        }

        commonModel(model, sizeTemplate, sizeTemplateItemDTO, sizeTemplateItems, activeTab);
        return "pages/size-template/setup";
    }

    @PostMapping("/size-template")
    @PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_SIZE_TEMP+"')")
    public String manageSizeTemplate(@Valid @ModelAttribute SizeTemplateDTO sizeTemplateDTO,
                                     BindingResult result,
                                     Model model,
                                     RedirectAttributes redirectAttributes,
                                     @RequestParam(required = false) String activeTab) {

        if (result.hasErrors()) {
            List<SizeTemplateItemDTO> sizeTemplateItems = CommonValidators.validLong(sizeTemplateDTO.getId()) 
                ? sizeTemplateItemService.getAllSizeTemplateItemByTemplateAndStatus(sizeTemplateDTO.getId(), null)
                : new ArrayList<>();
            commonModel(model, sizeTemplateDTO, new SizeTemplateItemDTO(), sizeTemplateItems, activeTab);
            return "pages/size-template/setup";
        }

        try {
        	sizeTemplateDTO = sizeTemplateService.manageSizeTemplate(sizeTemplateDTO);

            if (sizeTemplateDTO.getId() != null) {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Size template updated successfully!");
                // Stay in the same tab after update
                if ("items".equals(activeTab)) {
                    return "redirect:/size-template?id=" + sizeTemplateDTO.getId() + "&activeTab=items";
                } else {
                    return "redirect:/size-template?id=" + sizeTemplateDTO.getId() + "&activeTab=templates";
                }
            } else {
                redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Size template created successfully!");
                // For new template, redirect to edit mode with templates tab
                return "redirect:/size-template?id=" + sizeTemplateDTO.getId() + "&activeTab=templates";
            }

        } catch (Exception e) {
            log.error("Error saving size template: {}", ExceptionUtils.getStackTrace(e));
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
            List<SizeTemplateItemDTO> sizeTemplateItems = CommonValidators.validLong(sizeTemplateDTO.getId()) 
                ? sizeTemplateItemService.getAllSizeTemplateItemByTemplateAndStatus(sizeTemplateDTO.getId(), null)
                : new ArrayList<>();
            commonModel(model, sizeTemplateDTO, new SizeTemplateItemDTO(), sizeTemplateItems, activeTab);
            return "pages/size-template/setup";
        }
    }

    @PostMapping("/size-template/item")
    @PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_MASTER_SIZE_TEMP+"')")
    public String manageSizeTemplateItem(@Valid @ModelAttribute SizeTemplateItemDTO sizeTemplateItemDTO,
                                        BindingResult result,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
    	Long templateId = sizeTemplateItemDTO.getTemplateId();
        if (result.hasErrors()) {
            SizeTemplateDTO sizeTemplate;
            try {
                sizeTemplate = sizeTemplateService.getSizeTemplateById(templateId);
            } catch (Exception e) {
                log.error("Error fetching template: {}", ExceptionUtils.getStackTrace(e));
                sizeTemplate = new SizeTemplateDTO();
                sizeTemplate.setId(templateId);
                model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Error loading template: " + e.getMessage());
            }
            
            List<SizeTemplateItemDTO> sizeTemplateItems = sizeTemplateItemService.getAllSizeTemplateItemByTemplateAndStatus(templateId, null);
            commonModel(model, sizeTemplate,  new SizeTemplateItemDTO(), sizeTemplateItems, "items");
            model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please correct the errors in the item form");
            return "pages/size-template/setup";
        }

        try {
            sizeTemplateItemService.manageSizeTemplateItem(sizeTemplateItemDTO);
            redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, 
                sizeTemplateItemDTO.getId() != null ? "Item updated successfully!" : "Item created successfully!");
        } catch (Exception e) {
            log.error("Error saving size template item: {}", ExceptionUtils.getStackTrace(e));
            redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
        }

        return "redirect:/size-template?id=" + templateId + "&activeTab=items";
    }

    @GetMapping("/size-template/item/delete")
    @PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_MASTER_SIZE_TEMP+"')")
    public String deleteSizeTemplateItem(@RequestParam Long id, 
                                        @RequestParam Long templateId,
                                        RedirectAttributes redirectAttributes) {
        try {
            sizeTemplateItemService.deleteSizeTemplateItem(id);
            redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Item deleted successfully!");
        } catch (Exception e) {
            log.error("Error deleting size template item: {}", ExceptionUtils.getStackTrace(e));
            redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
        }

        return "redirect:/size-template?id=" + templateId + "&activeTab=items";
    }

    private void commonModel(Model model, SizeTemplateDTO sizeTemplateDTO, 
                           SizeTemplateItemDTO sizeTemplateItemDTO, List<SizeTemplateItemDTO> sizeTemplateItems, String activeTab) {
        model.addAttribute("sizeTemplateDTO", sizeTemplateDTO);
        sizeTemplateItemDTO.setTemplateId(sizeTemplateDTO.getId());
        model.addAttribute("sizeTemplateItemDTO", sizeTemplateItemDTO);
        model.addAttribute("sizeTemplateItems", sizeTemplateItems);
        model.addAttribute("statusList", ActiveStatus.getAll());
        
        if (activeTab == null) {
            if (sizeTemplateDTO.getId() != null) {
                model.addAttribute("activeTab", "templates");
            } else {
                model.addAttribute("activeTab", "templates");
            }
        } else {
            model.addAttribute("activeTab", activeTab);
        }

        try {
            List<SizeTemplateDTO> sizeTemplateList = sizeTemplateService.getAllSizeTemplateByStatus(null);
            model.addAttribute("sizeTemplateList", sizeTemplateList);
        } catch (Exception e) {
            log.error("Error loading size template list: {}", e.getMessage());
            model.addAttribute("sizeTemplateList", new ArrayList<SizeTemplateDTO>());
        }
    }
}