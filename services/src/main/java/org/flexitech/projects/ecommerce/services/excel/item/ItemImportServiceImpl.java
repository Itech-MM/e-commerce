package org.flexitech.projects.ecommerce.services.excel.item;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ImportStatus;
import org.flexitech.projects.ecommerce.commons.excel.ExcelImportResult;
import org.flexitech.projects.ecommerce.commons.excel.ImportError;
import org.flexitech.projects.ecommerce.commons.image.ZipExtractionResult;
import org.flexitech.projects.ecommerce.dto.item.ItemImportDTO;
import org.flexitech.projects.ecommerce.persistence.entities.brand.Brand;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.entities.product_category.ProductCategory;
import org.flexitech.projects.ecommerce.persistence.entities.product_type.ProductType;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplate;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplateItem;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.brand.BrandRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.color.ColorTemplateRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.item.ItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product.ProductRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product_category.ProductCategoryRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product_type.ProductTypeRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.size.SizeTemplateItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.size.SizeTemplateRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.commons.ZipFileProcessingService;
import org.flexitech.projects.ecommerce.services.excel.AbstractExcelImportService;
import org.flexitech.projects.ecommerce.services.excel.ExcelDataValidationService;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.excel.EasyExcel;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ItemImportServiceImpl extends AbstractExcelImportService<ItemImportDTO> implements ItemImportService {

	private final ProductRepository productRepository;
	private final BrandRepository brandRepository;
	private final ProductCategoryRepository productCategoryRepository;
	private final ProductTypeRepository productTypeRepository;
	private final ItemRepository itemRepository;
	private final ColorTemplateRepository colorTemplateRepository;
	private final SizeTemplateRepository sizeTemplateRepository;
	private final SizeTemplateItemRepository sizeTemplateItemRepository;
	private final ImageUtils imageUtils;
	private final ZipFileProcessingService zipFileProcessingService;
	private final AuthenticationService authenticationService;

	public ItemImportServiceImpl(ExcelDataValidationService<ItemImportDTO> validationService,
			ProductTypeRepository productTypeRepository, ProductRepository productRepository,
			ProductCategoryRepository productCategoryRepository, ItemRepository itemRepository, ImageUtils imageUtils,
			BrandRepository brandRepository, ZipFileProcessingService zipFileProcessingService,
			SizeTemplateItemRepository sizeTemplateItemRepository, ColorTemplateRepository colorTemplateRepository,
			SizeTemplateRepository sizeTemplateRepository, AuthenticationService authenticationService) {
		super(validationService, ItemImportDTO.class);
		this.productRepository = productRepository;
		this.brandRepository = brandRepository;
		this.productCategoryRepository = productCategoryRepository;
		this.productTypeRepository = productTypeRepository;
		this.itemRepository = itemRepository;
		this.colorTemplateRepository = colorTemplateRepository;
		this.sizeTemplateRepository = sizeTemplateRepository;
		this.sizeTemplateItemRepository = sizeTemplateItemRepository;
		this.imageUtils = imageUtils;
		this.zipFileProcessingService = zipFileProcessingService;
		this.authenticationService = authenticationService;
	}

	@Override
	public ExcelImportResult<ItemImportDTO> importItem(MultipartFile file, MultipartFile imageZipFile) {
		ZipExtractionResult zipExtractionResult = null;
		ImportSession session = new ImportSession();

		try {
			zipExtractionResult = zipFileProcessingService.extractZipFile(imageZipFile);
			User loggedUser = authenticationService.getLoggedInUser();

			session.setZipExtractionResult(zipExtractionResult);
			session.setLoggedUser(loggedUser);

			return importData(file, (items) -> saveItemsBatch(items, session));

		} catch (Exception e) {
			log.error("Error importing items with images: {}", ExceptionUtils.getStackTrace(e));
			return createErrorResult("Import failed: " + e.getMessage());
		} finally {
			cleanupResources(zipExtractionResult);
		}
	}

	/**
	 * Batch save items with optimized database operations
	 */
	@Transactional
	private void saveItemsBatch(List<ItemImportDTO> items, ImportSession session) {
		try {
			log.info("Processing batch of {} items", items.size());

			Map<String, Brand> processedBrands = processBrandsBatch(items, session);
			Map<String, ProductCategory> processedCategories = processCategoriesBatch(items, session);
			Map<String, ProductType> processedTypes = processProductTypesBatch(items, session);

			Map<String, Product> processedProducts = processProductsBatch(items, processedBrands, processedCategories,
					processedTypes, session);

			List<Item> itemsToSave = processItemsBatch(items, processedProducts, processedCategories, session);

			if (!itemsToSave.isEmpty()) {
				List<Item> savedItems = itemRepository.saveAll(itemsToSave);
				log.info("Successfully saved {} items in batch", savedItems.size());

				processItemImagesBatch(savedItems, items, session);
			}

		} catch (Exception e) {
			log.error("Failed to save items batch", e);
			throw new RuntimeException("Batch save failed: " + e.getMessage(), e);
		}
	}

	/**
	 * Batch process brands
	 */
	private Map<String, Brand> processBrandsBatch(List<ItemImportDTO> items, ImportSession session) {
		Map<String, Brand> brandMap = new HashMap<>();
		List<Brand> brandsToSave = new ArrayList<>();

		Set<String> brandNames = items.stream().map(ItemImportDTO::getBrandName).filter(CommonValidators::validString)
				.collect(Collectors.toSet());

		List<Brand> existingBrands = brandRepository.findByNameIn(brandNames);
		existingBrands.forEach(brand -> brandMap.put(brand.getName(), brand));

		for (String brandName : brandNames) {
			if (!brandMap.containsKey(brandName)) {
				Brand brand = new Brand();
				brand.setName(brandName);
				brand.setUploadBy(session.getLoggedUser());
				brandsToSave.add(brand);
				brandMap.put(brandName, brand);
			}
		}

		if (!brandsToSave.isEmpty()) {
			List<Brand> savedBrands = brandRepository.saveAll(brandsToSave);
			savedBrands.forEach(brand -> brandMap.put(brand.getName(), brand));
			log.info("Processed {} brands ({} new)", brandMap.size(), brandsToSave.size());
		}

		processBrandLogos(brandMap, items, session);

		return brandMap;
	}

	private void processBrandLogos(Map<String, Brand> brandMap, List<ItemImportDTO> items, ImportSession session) {
		List<Brand> brandsToUpdate = new ArrayList<>();

		for (ItemImportDTO item : items) {
			if (CommonValidators.validString(item.getBrandName())
					&& CommonValidators.validString(item.getBrandLogo())) {

				Brand brand = brandMap.get(item.getBrandName());
				if (brand != null) {
					processBrandLogo(brand, item.getBrandLogo(), session);
					if (!brandsToUpdate.contains(brand)) {
						brandsToUpdate.add(brand);
					}
				}
			}
		}

		if (!brandsToUpdate.isEmpty()) {
			brandRepository.saveAll(brandsToUpdate);
			log.info("Updated {} brands with logos", brandsToUpdate.size());
		}
	}

	private void processBrandLogo(Brand brand, String logoFileName, ImportSession session) {
		File logoFile = session.getZipExtractionResult().getImageFiles().get(logoFileName);
		if (logoFile == null) {
			log.warn("Logo file not found for brand {}: {}", brand.getName(), logoFileName);
			return;
		}

		try {
			String logoUrl = imageUtils.uploadImage(logoFile, "brand", brand.getId());
			brand.setLogoImage(logoUrl);
			log.debug("Uploaded logo for brand {}: {}", brand.getName(), logoFileName);
		} catch (IOException e) {
			log.error("Failed to upload logo for brand {}: {}", brand.getName(), logoFileName, e);
		}
	}

	private Map<String, ProductCategory> processCategoriesBatch(List<ItemImportDTO> items, ImportSession session) {
		Map<String, ProductCategory> categoryMap = new HashMap<>();
		List<ProductCategory> categoriesToSave = new ArrayList<>();

		// Collect unique categories
		Set<String> categoryNames = items.stream().map(ItemImportDTO::getProductCategoryName)
				.filter(CommonValidators::validString).collect(Collectors.toSet());

		// Find existing categories
		List<ProductCategory> existingCategories = productCategoryRepository.findByNameIn(categoryNames);
		existingCategories.forEach(category -> categoryMap.put(category.getName(), category));

		// Create new categories with size templates
		for (String categoryName : categoryNames) {
			if (!categoryMap.containsKey(categoryName)) {
				ProductCategory category = createNewCategory(categoryName, session);
				categoriesToSave.add(category);
				categoryMap.put(categoryName, category);
			}
		}

		// Batch save new categories
		if (!categoriesToSave.isEmpty()) {
			List<ProductCategory> savedCategories = productCategoryRepository.saveAll(categoriesToSave);
			savedCategories.forEach(category -> categoryMap.put(category.getName(), category));
			log.info("Processed {} categories ({} new)", categoryMap.size(), categoriesToSave.size());
		}

		// Process category images
		processCategoryImages(categoryMap, items, session);

		return categoryMap;
	}

	/**
	 * Create new product category with size template
	 */
	private ProductCategory createNewCategory(String categoryName, ImportSession session) {
		ProductCategory category = new ProductCategory();
		category.setName(categoryName);
		category.setUploadBy(session.getLoggedUser());

		// Create size template for new category
		SizeTemplate sizeTemplate = new SizeTemplate();
		sizeTemplate.setName(categoryName + " Size Template");
		sizeTemplate.setUploadBy(session.getLoggedUser());
		sizeTemplate = sizeTemplateRepository.save(sizeTemplate);

		category.setSizeTemplate(sizeTemplate);
		return category;
	}

	private void processCategoryImages(Map<String, ProductCategory> categoryMap, List<ItemImportDTO> items,
			ImportSession session) {
		List<ProductCategory> categoriesToUpdate = new ArrayList<>();

		for (ItemImportDTO item : items) {
			if (CommonValidators.validString(item.getProductCategoryName())
					&& CommonValidators.validString(item.getProductCategoryImage())) {

				ProductCategory category = categoryMap.get(item.getProductCategoryName());
				if (category != null) {
					processCategoryImage(category, item.getProductCategoryImage(), session);
					if (!categoriesToUpdate.contains(category)) {
						categoriesToUpdate.add(category);
					}
				}
			}
		}

		// Batch update categories with images
		if (!categoriesToUpdate.isEmpty()) {
			productCategoryRepository.saveAll(categoriesToUpdate);
			log.info("Updated {} categories with images", categoriesToUpdate.size());
		}
	}

	/**
	 * Process individual category image
	 */
	private void processCategoryImage(ProductCategory category, String imageFileName, ImportSession session) {
		File imageFile = session.getZipExtractionResult().getImageFiles().get(imageFileName);
		if (imageFile == null) {
			log.warn("Image file not found for category {}: {}", category.getName(), imageFileName);
			return;
		}

		try {
			String imageUrl = imageUtils.uploadImage(imageFile, "product-category", category.getId());
			category.setIconImage(imageUrl);
			log.debug("Uploaded image for category {}: {}", category.getName(), imageFileName);
		} catch (IOException e) {
			log.error("Failed to upload image for category {}: {}", category.getName(), imageFileName, e);
		}
	}

	private Map<String, ProductType> processProductTypesBatch(List<ItemImportDTO> items, ImportSession session) {
		Map<String, ProductType> typeMap = new HashMap<>();
		List<ProductType> typesToSave = new ArrayList<>();

		// Collect unique types
		Set<String> typeNames = items.stream().map(ItemImportDTO::getProductTypeName)
				.filter(CommonValidators::validString).collect(Collectors.toSet());

		// Find existing types
		List<ProductType> existingTypes = productTypeRepository.findByNameIn(typeNames);
		existingTypes.forEach(type -> typeMap.put(type.getName(), type));

		// Create new types
		for (String typeName : typeNames) {
			if (!typeMap.containsKey(typeName)) {
				ProductType type = new ProductType();
				type.setName(typeName);
				type.setUploadBy(session.getLoggedUser());
				typesToSave.add(type);
				typeMap.put(typeName, type);
			}
		}

		// Batch save new types
		if (!typesToSave.isEmpty()) {
			List<ProductType> savedTypes = productTypeRepository.saveAll(typesToSave);
			savedTypes.forEach(type -> typeMap.put(type.getName(), type));
			log.info("Processed {} product types ({} new)", typeMap.size(), typesToSave.size());
		}

		// Process type icons
		processTypeIcons(typeMap, items, session);

		return typeMap;
	}

	private void processTypeIcons(Map<String, ProductType> typeMap, List<ItemImportDTO> items, ImportSession session) {
		List<ProductType> typesToUpdate = new ArrayList<>();

		for (ItemImportDTO item : items) {
			if (CommonValidators.validString(item.getProductTypeName())
					&& CommonValidators.validString(item.getProductTypeIconImage())) {

				ProductType type = typeMap.get(item.getProductTypeName());
				if (type != null) {
					processTypeIcon(type, item.getProductTypeIconImage(), session);
					if (!typesToUpdate.contains(type)) {
						typesToUpdate.add(type);
					}
				}
			}
		}

		if (!typesToUpdate.isEmpty()) {
			productTypeRepository.saveAll(typesToUpdate);
			log.info("Updated {} product types with icons", typesToUpdate.size());
		}
	}

	private void processTypeIcon(ProductType type, String iconFileName, ImportSession session) {
		File iconFile = session.getZipExtractionResult().getImageFiles().get(iconFileName);
		if (iconFile == null) {
			log.warn("Icon file not found for product type {}: {}", type.getName(), iconFileName);
			return;
		}

		try {
			String iconUrl = imageUtils.uploadImage(iconFile, "product-type", type.getId());
			type.setIconImage(iconUrl);
			log.debug("Uploaded icon for product type {}: {}", type.getName(), iconFileName);
		} catch (IOException e) {
			log.error("Failed to upload icon for product type {}: {}", type.getName(), iconFileName, e);
		}
	}

	private Map<String, Product> processProductsBatch(List<ItemImportDTO> items, Map<String, Brand> brandMap,
			Map<String, ProductCategory> categoryMap, Map<String, ProductType> typeMap, ImportSession session) {

		Map<String, Product> productMap = new HashMap<>();
		List<Product> productsToSave = new ArrayList<>();

		// Find existing products
		Set<String> productCodes = items.stream().map(ItemImportDTO::getProductCode)
				.filter(CommonValidators::validString).collect(Collectors.toSet());

		List<Product> existingProducts = productRepository.findByCodeIn(productCodes);
		existingProducts.forEach(product -> productMap.put(product.getCode(), product));

		// Create or update products
		for (ItemImportDTO item : items) {
			if (!CommonValidators.validString(item.getProductCode()) || productMap.containsKey(item.getProductCode())) {
				continue;
			}

			Product product = createProductEntity(item, brandMap, categoryMap, typeMap, session);
			productsToSave.add(product);
			productMap.put(item.getProductCode(), product);
		}

		// Batch save products
		if (!productsToSave.isEmpty()) {
			productRepository.saveAll(productsToSave);
			log.info("Processed {} products ({} new)", productMap.size(), productsToSave.size());
		}

		// Process product images
		processProductImages(productMap, items, session);

		return productMap;
	}

	private Product createProductEntity(ItemImportDTO item, Map<String, Brand> brandMap,
			Map<String, ProductCategory> categoryMap, Map<String, ProductType> typeMap, ImportSession session) {

		Product product = new Product();
		product.setCode(item.getProductCode());
		product.setName(item.getProductName());
		product.setNameMm(item.getProductNameMm());
		product.setPrice(item.getPrice());
		product.setUploadBy(session.getLoggedUser());

		// Set references
		if (CommonValidators.validString(item.getBrandName())) {
			product.setBrand(brandMap.get(item.getBrandName()));
		}
		if (CommonValidators.validString(item.getProductCategoryName())) {
			product.setProductCategory(categoryMap.get(item.getProductCategoryName()));
		}
		if (CommonValidators.validString(item.getProductTypeName())) {
			product.setProductType(typeMap.get(item.getProductTypeName()));
		}

		return product;
	}

	private void processProductImages(Map<String, Product> productMap, List<ItemImportDTO> items,
			ImportSession session) {
		List<Product> productsToUpdate = new ArrayList<>();

		for (ItemImportDTO item : items) {
			if (CommonValidators.validString(item.getProductCode())
					&& CommonValidators.validString(item.getProductImage())) {

				Product product = productMap.get(item.getProductCode());
				if (product != null) {
					processProductImage(product, item.getProductImage(), session);
					if (!productsToUpdate.contains(product)) {
						productsToUpdate.add(product);
					}
				}
			}
		}

		if (!productsToUpdate.isEmpty()) {
			productRepository.saveAll(productsToUpdate);
			log.info("Updated {} products with images", productsToUpdate.size());
		}
	}

	private void processProductImage(Product product, String imageFileName, ImportSession session) {
		File imageFile = session.getZipExtractionResult().getImageFiles().get(imageFileName);
		if (imageFile == null) {
			log.warn("Image file not found for product {}: {}", product.getCode(), imageFileName);
			return;
		}

		try {
			// Delete existing image if present
			if (CommonValidators.validString(product.getProductImage())) {
				imageUtils.deleteImage(product.getProductImage());
			}

			String imageUrl = imageUtils.uploadImage(imageFile, "product", product.getId());
			product.setProductImage(imageUrl);
			log.debug("Uploaded image for product {}: {}", product.getCode(), imageFileName);
		} catch (IOException e) {
			log.error("Failed to upload image for product {}: {}", product.getCode(), imageFileName, e);
		}
	}

	private List<Item> processItemsBatch(List<ItemImportDTO> items, Map<String, Product> productMap,
			Map<String, ProductCategory> categoryMap, ImportSession session) {

		List<Item> itemsToSave = new ArrayList<>();

		for (ItemImportDTO itemDTO : items) {
			if (!CommonValidators.validString(itemDTO.getItemCode())) {
				log.warn("Skipping item without code: {}", itemDTO.getItemName());
				continue;
			}

			Product product = productMap.get(itemDTO.getProductCode());
			if (product == null) {
				log.warn("Skipping item {} - product not found: {}", itemDTO.getItemCode(), itemDTO.getProductCode());
				continue;
			}

			Item item = createItemEntity(itemDTO, product, categoryMap, session);
			if (item != null) {
				itemsToSave.add(item);
			}
		}

		return itemsToSave;
	}

	private Item createItemEntity(ItemImportDTO itemDTO, Product product, Map<String, ProductCategory> categoryMap,
			ImportSession session) {

		Optional<Item> existingItem = itemRepository.findByCode(itemDTO.getItemCode());
		Item item = existingItem.orElse(new Item());

		item.setCode(itemDTO.getItemCode());
		item.setName(itemDTO.getItemName());
		item.setNameMm(itemDTO.getItemNameMm());
		item.setQuantity(itemDTO.getItemQuantity());
		item.setOriginalPrice(itemDTO.getItemOriginalPrice());
		item.setSellPrice(itemDTO.getItemSellPrice());
		item.setSequence(itemDTO.getItemSequence());
		item.setNewArrivalStatus(itemDTO.getItemNewArrivalStatus());
		item.setPopularStatus(itemDTO.getItemPopularStatus());
		item.setPromotionStatus(itemDTO.getItemPromotionStatus());
		item.setProduct(product);
		item.setUploadBy(session.getLoggedUser());

		// Set color if exists
		if (CommonValidators.validString(itemDTO.getItemColorCode())) {
			item.setColor(colorTemplateRepository.findByCodeAndIgnoreId(itemDTO.getItemColorCode(), null).orElse(null));
		}

		// Set size if exists
		if (CommonValidators.validString(itemDTO.getItemSizeName()) && product.getProductCategory() != null) {

			ProductCategory category = product.getProductCategory();
			Optional<SizeTemplateItem> sizeItem = sizeTemplateItemRepository
					.findBySizeTemplateIdAndSizeName(category.getSizeTemplate().getId(), itemDTO.getItemSizeName());

			if (sizeItem.isEmpty()) {
				// Create new size template item
				SizeTemplateItem newSizeItem = new SizeTemplateItem();
				newSizeItem.setName(itemDTO.getItemSizeName());
				newSizeItem.setSizeTemplate(category.getSizeTemplate());
				newSizeItem.setUploadBy(session.getLoggedUser());
				SizeTemplateItem savedSizeItem = sizeTemplateItemRepository.save(newSizeItem);
				item.setSize(savedSizeItem);
			} else {
				item.setSize(sizeItem.get());
			}
		}

		return item;
	}

	private void processItemImagesBatch(List<Item> savedItems, List<ItemImportDTO> itemDTOs, ImportSession session) {
		Map<String, Item> itemMap = savedItems.stream().collect(Collectors.toMap(Item::getCode, item -> item));

		List<Item> itemsToUpdate = new ArrayList<>();

		for (ItemImportDTO itemDTO : itemDTOs) {
			Item item = itemMap.get(itemDTO.getItemCode());
			if (item == null)
				continue;

			boolean hasImageUpdates = processItemImage(item, itemDTO.getItemDefaultImage(), item::setDefaultImage,
					session) || processItemImage(item, itemDTO.getItemImage1(), item::setImage1, session)
					|| processItemImage(item, itemDTO.getItemImage2(), item::setImage2, session)
					|| processItemImage(item, itemDTO.getItemImage3(), item::setImage3, session)
					|| processItemImage(item, itemDTO.getItemImage4(), item::setImage4, session);

			if (hasImageUpdates && !itemsToUpdate.contains(item)) {
				itemsToUpdate.add(item);
			}
		}

		if (!itemsToUpdate.isEmpty()) {
			itemRepository.saveAll(itemsToUpdate);
			log.info("Updated {} items with images", itemsToUpdate.size());
		}
	}

	/**
	 * Process individual item image
	 */
	private boolean processItemImage(Item item, String fileName, Consumer<String> imageSetter, ImportSession session) {
		if (!CommonValidators.validString(fileName)) {
			return false;
		}

		File imageFile = session.getZipExtractionResult().getImageFiles().get(fileName);
		if (imageFile == null) {
			log.warn("Image file not found for item {}: {}", item.getCode(), fileName);
			return false;
		}

		try {
			String imageUrl = imageUtils.uploadImage(imageFile, "item", item.getId());
			imageSetter.accept(imageUrl);
			log.debug("Uploaded image for item {}: {}", item.getCode(), fileName);
			return true;
		} catch (IOException e) {
			log.error("Failed to upload image for item {}: {}", item.getCode(), fileName, e);
			return false;
		}
	}

	/**
	 * Cleanup temporary resources
	 */
	private void cleanupResources(ZipExtractionResult zipExtractionResult) {
		if (zipExtractionResult != null) {
			try {
				zipFileProcessingService.cleanupTempFiles(zipExtractionResult.getExtractionPath());
				log.info("Cleaned up temporary files");
			} catch (Exception e) {
				log.warn("Failed to cleanup temporary files: {}", e.getMessage());
			}
		}
	}

	protected ExcelImportResult<ItemImportDTO> createErrorResult(String message) {
		return new ExcelImportResult<>(Collections.emptyList(),
				Collections.singletonList(new ImportError(0, "SYSTEM", "", message)), 0, 0, 1, ImportStatus.FAILED,
				ImportStatus.FAILED.getCode(),
				message);
	}

	@Override
	public void downloadTemplate(HttpServletResponse response) {
		try {
			String fileName = "item_import_template.xlsx";

			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("UTF-8");
			response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileName, "UTF-8"));

			List<ItemImportDTO> templateData = createTemplateData();
			EasyExcel.write(response.getOutputStream(), ItemImportDTO.class).sheet("Item Import Template")
					.doWrite(templateData);

		} catch (Exception e) {
			log.error("Failed to download template", e);
			throw new RuntimeException("Template download failed", e);
		}
	}

	private List<ItemImportDTO> createTemplateData() {
		List<ItemImportDTO> template = new ArrayList<>();

		// Sample record 1 - Complete example
		ItemImportDTO sample1 = new ItemImportDTO();
		sample1.setProductCode("PROD_001");
		sample1.setProductName("Sample Product");
		sample1.setProductNameMm("Sample Product MM");
		sample1.setProductTypeName("Electronics");
		sample1.setProductTypeNameMm("Electronics MM");
		sample1.setProductTypeIconImage("type_icon.png");
		sample1.setProductCategoryName("Mobile Phones");
		sample1.setProductCategoryDescription("Smartphones and accessories");
		sample1.setProductCategoryImage("category_image.jpg");
		sample1.setBrandName("Sample Brand");
		sample1.setBrandNameMm("Sample Brand MM");
		sample1.setBrandLogo("brand_logo.png");
		sample1.setProductImage("product_image.jpg");
		sample1.setItemCode("ITEM_001");
		sample1.setItemName("Sample Item");
		sample1.setItemNameMm("Sample Item MM");
		sample1.setItemQuantity(100);
		sample1.setItemOriginalPrice(new BigDecimal("99.99"));
		sample1.setItemSellPrice(new BigDecimal("79.99"));
		sample1.setItemSequence(1);
		sample1.setItemNewArrivalStatus(1);
		sample1.setItemPopularStatus(1);
		sample1.setItemPromotionStatus(1);
		sample1.setItemColorCode("RED");
		sample1.setItemSizeName("M");
		sample1.setItemDefaultImage("item_default.jpg");
		sample1.setItemImage1("item_image1.jpg");
		sample1.setItemImage2("item_image2.jpg");
		sample1.setItemImage3("item_image3.jpg");
		sample1.setItemImage4("item_image4.jpg");
		template.add(sample1);

		// Sample record 2 - Minimal example
		ItemImportDTO sample2 = new ItemImportDTO();
		sample2.setProductCode("PROD_002");
		sample2.setProductName("Basic Product");
		sample2.setItemCode("ITEM_002");
		sample2.setItemName("Basic Item");
		sample2.setItemQuantity(50);
		sample2.setItemSellPrice(new BigDecimal("29.99"));
		template.add(sample2);

		return template;
	}

	@Override
	protected void onImportComplete(ExcelImportResult<ItemImportDTO> result) {
		super.onImportComplete(result);

		if (result.getStatus() == ImportStatus.SUCCESS) {
			log.info("Successfully imported {} items", result.getSuccessCount());
		} else if (result.getStatus() == ImportStatus.PARTIAL_SUCCESS) {
			log.warn("Partially imported items: {} success, {} errors", result.getSuccessCount(),
					result.getErrorCount());
		} else {
			log.error("Import failed with {} errors", result.getErrorCount());
		}
	}

	/**
	 * Import session data holder
	 */
	private static class ImportSession {
		private ZipExtractionResult zipExtractionResult;
		private User loggedUser;

		public ZipExtractionResult getZipExtractionResult() {
			return zipExtractionResult;
		}

		public void setZipExtractionResult(ZipExtractionResult zipExtractionResult) {
			this.zipExtractionResult = zipExtractionResult;
		}

		public User getLoggedUser() {
			return loggedUser;
		}

		public void setLoggedUser(User loggedUser) {
			this.loggedUser = loggedUser;
		}
	}
}