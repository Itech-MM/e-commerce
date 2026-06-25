package org.flexitech.projects.ecommerce.services.item;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.color.ColorTemplate;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.flexitech.projects.ecommerce.persistence.entities.shop_item.ShopItem;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplateItem;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.color.ColorTemplateRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.item.ItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product.ProductRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.ShopRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.shop_item.ShopItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.size.SizeTemplateItemRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.fav.FavouriteService;
import org.flexitech.projects.ecommerce.services.specifications.item.ItemSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

	private final AuthenticationService authService;
	private final ItemRepository itemRepository;
	private final ProductRepository productRepository;
	private final ImageUtils imageUtils;
	private final ColorTemplateRepository colorTemplateRepository;
	private final SizeTemplateItemRepository sizeTemplateItemRepository;
	private final CustomerAuthenticationService customerAuthenticationService;
	private final FavouriteService favouriteService;
	private final ShopRepository shopRepository;
	private final ShopItemRepository shopItemRepository;

	@Override
	public ItemDTO manageItem(ItemDTO dto) throws Exception {
		Item item;
		User user = authService.getLoggedInUser();
		Date current = new Date();

		if (CommonValidators.validLong(dto.getId())) {
			// Update existing item
			item = itemRepository.findById(dto.getId())
					.orElseThrow(() -> new Exception("Item not found with id: " + dto.getId()));
			item.setUpdatedBy(user);
			item.setUpdatedTime(current);
		} else {
			// Create new item
			item = new Item();
			item.setCreatedBy(user);
			item.setCreatedTime(current);
		}

		// Basic fields
		item.setName(dto.getName());
		item.setNameMm(dto.getNameMm());
		item.setCode(dto.getCode());
		item.setQuantity(dto.getQuantity());
		item.setStatus(dto.getStatus());
		item.setSequence(dto.getSequence());

		item.setOriginalPrice(dto.getOriginalPrice());
		item.setSellPrice(dto.getSellPrice());

		item.setNewArrivalStatus(dto.getNewArrivalStatus());
		item.setPopularStatus(dto.getPopularStatus());
		item.setPromotionStatus(dto.getPromotionStatus());

		// Product relation
		if (CommonValidators.validLong(dto.getProductId())) {
			Product product = productRepository.findById(dto.getProductId())
					.orElseThrow(() -> new Exception("Product not found with id: " + dto.getProductId()));
			item.setProduct(product);
		} else {
			item.setProduct(null);
		}

		if (CommonValidators.validLong(dto.getColorTemplateId())) {
			ColorTemplate color = colorTemplateRepository.findById(dto.getColorTemplateId())
					.orElseThrow(() -> new Exception("Color template not found with id: " + dto.getColorTemplateId()));
			item.setColor(color);
		} else {
			item.setColor(null);
		}

		if (CommonValidators.validLong(dto.getSizeTemplateItemId())) {
			SizeTemplateItem size = sizeTemplateItemRepository.findById(dto.getSizeTemplateItemId())
					.orElseThrow(() -> new Exception("Size not found with id: " + dto.getSizeTemplateItemId()));
			item.setSize(size);
		} else {
			item.setSize(null);
		}

		// Save item first to ensure it has an ID
		Item savedItem = itemRepository.save(item);

		// Handle images
		handleImageUpload(dto.getDefaultImageFile(), savedItem.getDefaultImage(), savedItem, "setDefaultImage");
		handleImageUpload(dto.getImage1File(), savedItem.getImage1(), savedItem, "setImage1");
		handleImageUpload(dto.getImage2File(), savedItem.getImage2(), savedItem, "setImage2");
		handleImageUpload(dto.getImage3File(), savedItem.getImage3(), savedItem, "setImage3");
		handleImageUpload(dto.getImage4File(), savedItem.getImage4(), savedItem, "setImage4");

		savedItem = itemRepository.save(savedItem);
		return resolveImagePath(savedItem);
	}

	private void handleImageUpload(MultipartFile file, String existingPath, Item item, String setterMethod)
			throws Exception {
		if (CommonValidators.validateFile(file)) {
			if (CommonValidators.validString(existingPath)) {
				imageUtils.deleteImage(existingPath);
			}
			String uploadedPath = imageUtils.uploadImage(file, "items", item.getId());
			Item.class.getMethod(setterMethod, String.class).invoke(item, uploadedPath);
		}
	}

	@Override
	public List<ItemDTO> getAllProductItem(Long productId) {
		List<Item> items = itemRepository.findByProduct_IdOrderBySequenceAsc(productId);

		Set<Long> productIds = items.stream().map(Item::getProduct).filter(Objects::nonNull).map(Product::getId)
				.collect(Collectors.toSet());

		Map<Long, Boolean> favMap = Collections.emptyMap();
		CustomerDTO customer = customerAuthenticationService.getLoggedCustomer();
		if (customer != null && !productIds.isEmpty()) {
			try {
				favMap = favouriteService.areFav(customer.getId(), productIds);
			} catch (Exception e) {
				log.error("Error fetching favourite status", e);
			}
		}

		final Map<Long, Boolean> copies = Map.copyOf(favMap);

		return items.stream().map(item -> enrichItemDTO(item, copies)).collect(Collectors.toList());
	}

	@Override
	public SearchResultDTO<ItemDTO> searchItems(ItemSearchDTO searchDTO) {
		Specification<Item> specification = ItemSpecification.searchItems(searchDTO);
		int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;
		int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
				: CommonConstants.ROW_PER_PAGE;
		Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("sequence").ascending());

		Page<Item> pageResult = itemRepository.findAll(specification, pageable);
		List<Item> items = pageResult.getContent();

		Set<Long> productIds = items.stream().map(Item::getProduct).filter(Objects::nonNull).map(Product::getId)
				.collect(Collectors.toSet());

		Map<Long, Boolean> favMap = Collections.emptyMap();
		CustomerDTO customer = customerAuthenticationService.getLoggedCustomer();
		if (customer != null && !productIds.isEmpty()) {
			try {
				favMap = favouriteService.areFav(customer.getId(), productIds);
			} catch (Exception e) {
				log.error("Error fetching favourite status in search", e);
			}
		}

		final Map<Long, Boolean> finalFavMap = Map.copyOf(favMap);

		List<ItemDTO> dtoList = items.stream().map(item -> enrichItemDTO(item, finalFavMap))
				.collect(Collectors.toList());

		SearchResultDTO<ItemDTO> result = new SearchResultDTO<>();
		result.setPageNo(pageNo + 1);
		result.setLimit(limit);
		result.setTotalRecords((int) pageResult.getTotalElements());
		result.setTotalPage(pageResult.getTotalPages());
		result.setResults(dtoList);
		result.setPageCount(dtoList.size());
		result.setHasNextPage(pageResult.hasNext());

		return result;
	}

	@Override
	public void deleteItem(Long id) throws Exception {
		Item item = itemRepository.findById(id).orElseThrow(() -> new Exception("Item not found with id: " + id));

		// Delete images
		imageUtils.deleteImage(item.getDefaultImage());
		imageUtils.deleteImage(item.getImage1());
		imageUtils.deleteImage(item.getImage2());
		imageUtils.deleteImage(item.getImage3());
		imageUtils.deleteImage(item.getImage4());

		itemRepository.delete(item);
	}

	@Override
	public ItemDTO getItemById(Long id, Long shopId) throws Exception {
		Item item = this.itemRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Item doesn't exist!"));
		return resolveImagePath(item);
	}

	private ItemDTO resolveImagePath(Item it) {
		ItemDTO i = new ItemDTO(it);
		i.setDefaultImage(imageUtils.getImageUrl(i.getDefaultImage()));
		i.setImage1(imageUtils.getImageUrl(i.getImage1()));
		i.setImage2(imageUtils.getImageUrl(i.getImage2()));
		i.setImage3(imageUtils.getImageUrl(i.getImage3()));
		i.setImage4(imageUtils.getImageUrl(i.getImage4()));

		return i;
	}

	private ItemDTO enrichItemDTO(Item item, Map<Long, Boolean> favMap) {
		ItemDTO dto = new ItemDTO(item);
		dto.setDefaultImage(imageUtils.getImageUrl(dto.getDefaultImage()));
		dto.setImage1(imageUtils.getImageUrl(dto.getImage1()));
		dto.setImage2(imageUtils.getImageUrl(dto.getImage2()));
		dto.setImage3(imageUtils.getImageUrl(dto.getImage3()));
		dto.setImage4(imageUtils.getImageUrl(dto.getImage4()));
		dto.setBrandLogo(imageUtils.getImageUrl(dto.getBrandLogo()));

		if (dto.getProductDTO() != null) {
			Boolean isFav = favMap.get(dto.getProductDTO().getId());
			dto.getProductDTO().setFav(isFav != null && isFav);
		}

		/* dto.setQuantity(getAvailableItemQuantityInShop(dto.getId(), null)); */

		return dto;
	}

	@Override
	public void validateItemDTO(ItemDTO itemDTO, BindingResult result) {
		if (CommonValidators.validString(itemDTO.getName())
				&& itemRepository.existsByNameIgnoringId(itemDTO.getName(), itemDTO.getId())) {
			result.rejectValue("name", "Unique.itemDTO.name");
		}
		if (CommonValidators.validString(itemDTO.getNameMm())
				&& itemRepository.existsByNameMmIgnoringId(itemDTO.getNameMm(), itemDTO.getId())) {
			result.rejectValue("nameMm", "Unique.itemDTO.nameMm");
		}
		if (CommonValidators.validString(itemDTO.getCode())
				&& itemRepository.existsByCodeIgnoringId(itemDTO.getCode(), itemDTO.getId())) {
			result.rejectValue("code", "Unique.itemDTO.code");
		}
	}

	@Override
	public void batchSave(List<Item> entities) {
		itemRepository.saveAll(entities);
	}

	@Override
	public Integer getAvailableItemQuantityInShop(Long itemId, Long shopId) {
		Optional<Shop> defaultShop = CommonValidators.validLong(shopId) ? this.shopRepository.findById(shopId)
				: this.shopRepository.findDefaultShop();

		if (defaultShop.isPresent()) {
			Optional<ShopItem> shopItem = this.shopItemRepository.findByItem_IdAndShop_Id(itemId,
					defaultShop.get().getId());
			if (shopItem.isPresent()) {
				return shopItem.get().getQuantity();
			}
		}
		return 0;
	}

	@Override
	public ItemDTO getItemDetail(Long id, Long shopId) throws Exception {
		Item item = this.itemRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Item doesn't exist!"));
		
		ItemDTO dto = resolveImagePath(item);
		
		dto.setQuantity(getAvailableItemQuantityInShop(id, shopId));
		
		return dto;
	}

	@Override
	public boolean isItemQuantityAvailable(Integer totalQuantity, Long itemId, Long shopId) {
		
		return getAvailableItemQuantityInShop(itemId, shopId) >= totalQuantity;
	}
}
