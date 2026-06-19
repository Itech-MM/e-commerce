package org.flexitech.projects.ecommerce.services.shop_item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.exceptions.EntityNotFoundException;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopItemDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopItemSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.flexitech.projects.ecommerce.persistence.entities.shop_item.ShopItem;
import org.flexitech.projects.ecommerce.persistence.repositories.item.ItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.ShopRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.shop_item.ShopItemRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.specifications.shop_item.ShopItemSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShopItemServiceImpl implements ShopItemService {

	private final ShopItemRepository repository;
	private final AuthenticationService authenticationService;
	private final ItemRepository itemRepository;
	private final ShopRepository shopRepository;
	private final ImageUtils imageUtils;

	@Override
	@Transactional
	public List<ShopItemDTO> bulkUpdateShopItems(List<ShopItemDTO> dataList, Long shopId) throws Exception {
		Shop shop = shopRepository.findById(shopId)
				.orElseThrow(() -> new EntityNotFoundException("Shop not found: " + shopId));

		List<ShopItem> savedItems = new ArrayList<>();

		for (ShopItemDTO dto : dataList) {
			ShopItem shopItem;
			Integer oldQuantity = 0;

			if (CommonValidators.validLong(dto.getId())) {
				shopItem = repository.findById(dto.getId())
						.orElseThrow(() -> new EntityNotFoundException("ShopItem not found: " + dto.getId()));
				oldQuantity = shopItem.getQuantity();
			} else {
				Long itemId = dto.getItem() != null ? dto.getItem().getId() : null;
				if (itemId == null) {
					throw new IllegalArgumentException("Item ID is required for new shop items");
				}

				shopItem = repository.findByItem_IdAndShop_Id(itemId, shopId).orElse(null);

				if (shopItem == null) {
					shopItem = new ShopItem();
					shopItem.setCreatedBy(authenticationService.getLoggedInUser());
					shopItem.setCreatedTime(new Date());
				} else {
					oldQuantity = shopItem.getQuantity();
				}
			}

			shopItem.setShop(shop);

			Item item = itemRepository.findById(dto.getItem().getId())
					.orElseThrow(() -> new EntityNotFoundException("Item not found: " + dto.getItem().getId()));
			shopItem.setItem(item);

			if (dto.getQuantity() == null) {
				throw new Exception("Shop item quantity cannot be null!");
			}
			Integer newQuantity = dto.getQuantity();

			int delta = newQuantity - oldQuantity;

			if (delta > 0) {
				if (item.getQuantity() < delta) {
					throw new Exception("Insufficient item quantity from inventory. Required: " + delta
							+ ", available: " + item.getQuantity());
				}
				item.setQuantity(item.getQuantity() - delta);
			} else if (delta < 0) {
				item.setQuantity(item.getQuantity() + (-delta));
			}

			itemRepository.save(item);

			shopItem.setQuantity(newQuantity);
			shopItem.setOriginalPrice(dto.getOriginalPrice());
			shopItem.setSellPrice(dto.getSellPrice());
			shopItem.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

			if (shopItem.getId() != null) {
				shopItem.setUpdatedBy(authenticationService.getLoggedInUser());
				shopItem.setUpdatedTime(new Date());
			}

			savedItems.add(repository.save(shopItem));
		}

		return savedItems.stream().map(ShopItemDTO::new).collect(Collectors.toList());
	}

	@Override
	public ShopItemDTO getShopItemById(Long id) throws Exception {
		ShopItem item = this.repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Shop item not found id: " + id));
		return new ShopItemDTO(item);
	}

	@Override
	public SearchResultDTO<ShopItemDTO> searchShopItems(ShopItemSearchDTO searchDTO) {

		int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;
		int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
				: CommonConstants.ROW_PER_PAGE;
		Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("sequence").ascending());

		Specification<ShopItem> spec = ShopItemSpecification.withSearchCriteria(searchDTO);

		Page<ShopItem> result = repository.findAll(spec, pageable);

		return convertToCommonSearchDTO(result);
	}

	@Override
	public void deleteShopItems(List<Long> ids) throws Exception {

		for (Long id : ids) {
			ShopItem item = this.repository.findById(id)
					.orElseThrow(() -> new EntityNotFoundException("Shop item not found id: " + id));
			Item it = itemRepository.findById(item.getItem().getId())
					.orElseThrow(() -> new EntityNotFoundException("Item not found id: " + item.getItem().getId()));
			log.debug("Item name: {}, id: {}, Quantity will be added because of shop item delete.", it.getName(),
					it.getId());
			it.setQuantity(it.getQuantity() + item.getQuantity());
			log.debug("Item name: {}, id: {}, quantity: {}", it.getName(), it.getId(), it.getQuantity());
			this.itemRepository.save(it);
		}

		repository.deleteAllByIdInBatch(ids);
	}

	private SearchResultDTO<ShopItemDTO> convertToCommonSearchDTO(Page<ShopItem> bannerPage) {
		SearchResultDTO<ShopItemDTO> result = new SearchResultDTO<>();

		result.setPageNo(bannerPage.getNumber());
		result.setLimit(bannerPage.getSize());
		result.setTotalPage(bannerPage.getTotalPages());
		result.setTotalRecords((int) bannerPage.getTotalElements());
		result.setPageCount(bannerPage.getNumberOfElements());
		result.setHasNextPage(bannerPage.hasNext());

		List<ShopItemDTO> userDTOs = bannerPage.getContent().stream().map(ShopItemDTO::new)
				.collect(Collectors.toList());

		result.setResults(userDTOs);
		return result;
	}

	@Override
	public void deleteShopItem(Long id) {
		ShopItem item = this.repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Shop item not found id: " + id));
		Item it = itemRepository.findById(item.getItem().getId())
				.orElseThrow(() -> new EntityNotFoundException("Item not found id: " + item.getItem().getId()));
		log.debug("Item name: {}, id: {}, Quantity will be added because of shop item delete.", it.getName(),
				it.getId());
		it.setQuantity(it.getQuantity() + item.getQuantity());
		log.debug("Item name: {}, id: {}, quantity: {}", it.getName(), it.getId(), it.getQuantity());
		this.itemRepository.save(it);
		this.repository.delete(item);
	}

	@Override
	@Transactional
	public ShopItemDTO saveShopItem(ShopItemDTO dto) throws Exception {
		if (dto.getShop() == null || dto.getShop().getId() == null) {
			throw new IllegalArgumentException("Shop ID is required");
		}
		if (dto.getItem() == null || dto.getItem().getId() == null) {
			throw new IllegalArgumentException("Item ID is required");
		}

		Shop shop = shopRepository.findById(dto.getShop().getId())
				.orElseThrow(() -> new EntityNotFoundException("Shop not found: " + dto.getShop().getId()));

		Item item = itemRepository.findById(dto.getItem().getId())
				.orElseThrow(() -> new EntityNotFoundException("Item not found: " + dto.getItem().getId()));

		ShopItem shopItem;

		if (CommonValidators.validLong(dto.getId())) {
			shopItem = repository.findById(dto.getId())
					.orElseThrow(() -> new EntityNotFoundException("ShopItem not found: " + dto.getId()));
		} else {
			shopItem = repository.findByItem_IdAndShop_Id(item.getId(), shop.getId()).orElse(null);
			if (shopItem == null) {
				shopItem = new ShopItem();
				shopItem.setCreatedBy(authenticationService.getLoggedInUser());
				shopItem.setCreatedTime(new Date());
			}
		}

		shopItem.setShop(shop);
		shopItem.setItem(item);
		shopItem.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 0);
		shopItem.setOriginalPrice(dto.getOriginalPrice());
		shopItem.setSellPrice(dto.getSellPrice());
		shopItem.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

		if (shopItem.getId() != null) {
			shopItem.setUpdatedBy(authenticationService.getLoggedInUser());
			shopItem.setUpdatedTime(new Date());
		}

		ShopItem saved = repository.save(shopItem);
		return new ShopItemDTO(saved);
	}

	@Override
	public List<ShopDTO> getAvailableShopByItems(Map<Long, Integer> itemQuantityMap) {
		if (itemQuantityMap == null || itemQuantityMap.isEmpty()) {
			return Collections.emptyList();
		}

		List<Specification<ShopItem>> specs = itemQuantityMap.entrySet().stream()
				.map(entry -> ShopItemSpecification.hasItemWithMinQuantity(entry.getKey(), entry.getValue()))
				.collect(Collectors.toList());

		Specification<ShopItem> spec = Specification.allOf(specs);

		List<ShopItem> shopItems = repository.findAll(spec);

		Set<Shop> shops = shopItems.stream().map(ShopItem::getShop).collect(Collectors.toSet());

		return shops.stream().map(this::resolvedShopImagePath).collect(Collectors.toList());
	}

	private ShopDTO resolvedShopImagePath(Shop b) {
		ShopDTO bb = new ShopDTO(b);
		bb.setLogo(imageUtils.getImageUrl(bb.getLogo()));
		return bb;
	}

}
