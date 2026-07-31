package org.flexitech.projects.ecommerce.admin.controllers.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.OperationType;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.flexitech.projects.ecommerce.dto.color.ColorTemplateDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductSearchDTO;
import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;
import org.flexitech.projects.ecommerce.dto.product_type.ProductTypeDTO;
import org.flexitech.projects.ecommerce.dto.size.SizeTemplateDTO;
import org.flexitech.projects.ecommerce.dto.size.SizeTemplateItemDTO;
import org.flexitech.projects.ecommerce.services.brand.BrandService;
import org.flexitech.projects.ecommerce.services.color.ColorTemplateService;
import org.flexitech.projects.ecommerce.services.item.ItemService;
import org.flexitech.projects.ecommerce.services.product.ProductService;
import org.flexitech.projects.ecommerce.services.product_category.ProductCategoryService;
import org.flexitech.projects.ecommerce.services.product_type.ProductTypeService;
import org.flexitech.projects.ecommerce.services.size.SizeTemplateItemService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class ProductController {

	private final ProductService productService;
	private final BrandService brandService;
	private final ProductTypeService productTypeService;
	private final ProductCategoryService productCategoryService;
	private final ColorTemplateService colorTemplateService;
	private final SizeTemplateItemService sizeTemplateItemService;
	private final ItemService itemService;

	public ProductController(ProductService productService, BrandService brandService,
			ProductTypeService productTypeService, ProductCategoryService productCategoryService,
			ColorTemplateService colorTemplateService, ItemService itemService,
			SizeTemplateItemService sizeTemplateItemService) {
		this.productService = productService;
		this.brandService = brandService;
		this.productTypeService = productTypeService;
		this.productCategoryService = productCategoryService;
		this.colorTemplateService = colorTemplateService;
		this.sizeTemplateItemService = sizeTemplateItemService;
		this.itemService = itemService;
	}

	@GetMapping("/product")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_SETUP+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_SETUP+"')")
	public String productSetup(Model model, @RequestParam(required = false) Long id,
			@RequestParam(required = false) OperationType type, HttpServletRequest request,
			@RequestParam(required = false) Boolean openItemsTab,
			@RequestParam(required = false) Boolean openItemForm) {
		ProductDTO product = new ProductDTO();

		if (CommonValidators.validLong(id)) {
			try {
				product = productService.getProductById(id);
				if (type != null && OperationType.copy == type) {
					product = copyProduct(product);
					product.setOperationType(type);
				}
			} catch (Exception e) {
				log.error("Error on fetching product: {}", ExceptionUtils.getStackTrace(e));
				model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			}
		}
		commonModel(model, product, null, openItemsTab, openItemForm);
		Map<String, ?> inputFlashMap = RequestContextUtils.getInputFlashMap(request);
		if (inputFlashMap != null) {
			inputFlashMap.forEach(model::addAttribute);

			if (inputFlashMap.containsKey(BindingResult.MODEL_KEY_PREFIX + "itemDTO")) {
				model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "itemDTO",
						inputFlashMap.get(BindingResult.MODEL_KEY_PREFIX + "itemDTO"));
			}
		}

		return "pages/product/setup";
	}

	@PostMapping("/product")
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_PRODUCT_SETUP+"')")
	public String manageProduct(@Valid @ModelAttribute ProductDTO productDTO, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {

		this.productService.validateProductDTO(productDTO, result);

		if (result.hasErrors()) {
			commonModel(model, productDTO, null, false, false);
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, "Please check all fields!");
			return "pages/product/setup";
		}

		try {
			boolean update = productDTO.getId() != null;
			productDTO = productService.manageProduct(productDTO);

			if (update) {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"Product updated successfully!");
			} else {
				redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE,
						"Product created successfully!");
			}

			return "redirect:/product?id=" + productDTO.getId();

		} catch (Exception e) {
			log.error("Error saving product: {}", ExceptionUtils.getStackTrace(e));
			model.addAttribute(CommonConstants.FORM_ERROR_MESSAGE, e.getMessage());
			commonModel(model, productDTO, null, false, false);
			return "pages/product/setup";
		}
	}

	@GetMapping("/products")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_SEARCH+"')")
	public String productList(Model model) {
		model.addAttribute("productSearchDTO", new ProductSearchDTO());
		return "pages/product/list";
	}

	@PostMapping("/products/search")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_SEARCH+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_SEARCH+"')")
	@ResponseBody
	public SearchResultDTO<ProductDTO> searchProductsAjax(@RequestBody ProductSearchDTO searchDTO) {
		try {
			return productService.searchProduct(searchDTO);
		} catch (Exception e) {
			log.error("Error searching products: {}", ExceptionUtils.getStackTrace(e));
			SearchResultDTO<ProductDTO> errorResult = new SearchResultDTO<>();
			errorResult.setResults(new ArrayList<>());
			errorResult.setTotalRecords(0);
			errorResult.setPageNo(1);
			errorResult.setLimit(CommonConstants.ROW_PER_PAGE);
			return errorResult;
		}
	}

	@PostMapping("/product/delete")
	@PreAuthorize("@menuSecurity.hasMenuDelete('"+MenuCodeConstants.MENU_PRODUCT_SETUP+"')")
	public String deleteProduct(@RequestParam Long id, RedirectAttributes redirectAttributes) {
		try {
			productService.deleteProduct(id);
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_SUCCESS_MESSAGE, "Product deleted successfully!");
		} catch (Exception e) {
			log.error("Error deleting product: {}", ExceptionUtils.getStackTrace(e));
			String message = e.getMessage();
			if (e instanceof DataIntegrityViolationException) {
				message = "Product has been used! To delete product the related data of product should clear first!";
			}
			redirectAttributes.addFlashAttribute(CommonConstants.FORM_ERROR_MESSAGE, message);
		}

		return "redirect:/products";
	}

	private void commonModel(Model model, ProductDTO productDTO, Long itemId, Boolean openItemsTab,
			Boolean openItemForm) {
		model.addAttribute("productDTO", productDTO);
		model.addAttribute("statusList", ActiveStatus.getAll());

		try {
			List<BrandDTO> brandList = brandService.getBrandsByStatus(ActiveStatus.ACTIVE.getCode());
			model.addAttribute("brandList", brandList);

			List<ProductTypeDTO> productTypeList = productTypeService
					.getProductTypesByStatus(ActiveStatus.ACTIVE.getCode());
			model.addAttribute("productTypeList", productTypeList);

			List<ProductCategoryDTO> productCategoryList = productCategoryService
					.getCategoryTree(ActiveStatus.ACTIVE.getCode());
			model.addAttribute("productCategoryList", productCategoryList);

			ItemDTO itemDTO = new ItemDTO();
			if (CommonValidators.validLong(productDTO.getId()) || CommonValidators.validLong(itemId)) {
				List<ColorTemplateDTO> colorTemplateList = colorTemplateService
						.getAllByStatus(ActiveStatus.ACTIVE.getCode());
				model.addAttribute("colorTemplateList", colorTemplateList);
				List<SizeTemplateItemDTO> sizeTemplateItemList = new ArrayList<SizeTemplateItemDTO>();

				if (CommonValidators.validLong(itemId)) {
					itemDTO = itemService.getItemById(itemId, null, true);
				}

				if (productDTO.getProductCategory() != null
						&& CommonValidators.validLong(productDTO.getProductCategory().getId())) {
					sizeTemplateItemList = this.sizeTemplateItemService.getAllSizeTemplateItemByTemplateAndStatus(
							productDTO.getProductCategory().getSizeTemplateId(), ActiveStatus.ACTIVE.getCode());
				}
				model.addAttribute("sizeTemplateItemList", sizeTemplateItemList);
				model.addAttribute("itemList", itemService.getAllProductItem(productDTO.getId(), true));
			}
			model.addAttribute("itemDTO", itemDTO);
			model.addAttribute("openItemsTab", CommonUtils.getDefaultValue(openItemsTab, false));
			model.addAttribute("openItemForm", CommonUtils.getDefaultValue(openItemForm, false));

		} catch (Exception e) {
			log.error("Error loading dropdown data: {}", e.getMessage());
			model.addAttribute("brandList", new ArrayList<BrandDTO>());
			model.addAttribute("productTypeList", new ArrayList<ProductTypeDTO>());
			model.addAttribute("productCategoryList", new ArrayList<ProductCategoryDTO>());
			model.addAttribute("colorTemplateList", new ArrayList<ColorTemplateDTO>());
			model.addAttribute("sizeTemplateList", new ArrayList<SizeTemplateDTO>());
		}
	}

	private ProductDTO copyProduct(ProductDTO dto) {
		dto.setSourceId(dto.getId());
		dto.setId(null);
		if (CommonValidators.validString(dto.getName()))
			dto.setName(dto.getName() + " (Copy)");
		if (CommonValidators.validString(dto.getNameMm()))
			dto.setNameMm(dto.getNameMm() + " (Copy)");
		dto.setSequence(CommonUtils.getDefaultValue(dto.getSequence(), 0) + 1);
		return dto;
	}
}