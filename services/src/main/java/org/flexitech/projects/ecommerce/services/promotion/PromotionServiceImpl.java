package org.flexitech.projects.ecommerce.services.promotion;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.Promotion;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.PromotionItem;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.item.ItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.promotion.PromotionItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.promotion.PromotionRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.ShopRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.specifications.promotion.PromotionSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PromotionServiceImpl implements PromotionService {

	private final PromotionRepository promotionRepository;
	private final PromotionItemRepository promotionItemRepository;
	private final ShopRepository shopRepository;
	private final ItemRepository itemRepository;
	private final AuthenticationService authenticationService;
	private final ImageUtils imageUtils;

	@Override
	@Transactional
	public PromotionDTO managePromotion(PromotionDTO dto) {
		log.info("Starting managePromotion for Promotion ID: {}", dto.getId() != null ? dto.getId() : "NEW");
		Promotion promotion;

		User user = authenticationService.getLoggedInUser();
		Date now = new Date();

		if (dto.getId() != null) {
			promotion = promotionRepository.findById(dto.getId()).orElseThrow(() -> {
				log.error("Failed to update: Promotion not found with ID: {}", dto.getId());
				return new RuntimeException("Promotion not found with ID: " + dto.getId());
			});
			log.debug("Found existing promotion: {}", promotion.getName());
			promotion.setUpdatedBy(user);
			promotion.setUpdatedTime(now);
		} else {
			promotion = new Promotion();
			log.debug("Initialized new Promotion entity");
			promotion.setCreatedBy(user);
			promotion.setCreatedTime(now);
		}

		mapDtoToEntity(dto, promotion);
		promotion = promotionRepository.save(promotion);
		log.info("Successfully saved base Promotion with ID: {}", promotion.getId());

		processImage(promotion, dto);

		return convertToDtoWithResolvedImages(promotion);
	}

	private void processImage(Promotion promotion, PromotionDTO dto) {
		log.debug("Checking for new image attachments for Promotion ID: {}", promotion.getId());

		if (CommonValidators.validateFile(dto.getPromotionImageFile())) {
			try {
				if (CommonValidators.validString(promotion.getPromotionImage())) {
					imageUtils.deleteImage(promotion.getPromotionImage());
					log.debug("Deleted old promotion image path: {}", promotion.getPromotionImage());
				}
				String imagePath = imageUtils.uploadImage(dto.getPromotionImageFile(), "product", promotion.getId());
				promotion.setPromotionImage(imagePath);
				log.info("Successfully uploaded new promotion image: {}", imagePath);
			} catch (IOException e) {
				log.error("IOException occurred while processing promotion image for Promotion ID: {}",
						promotion.getId(), e);
			}
		}

		if (CommonValidators.validateFile(dto.getPromotionBannerImageFile())) {
			try {
				if (CommonValidators.validString(promotion.getPromotionBannerImage())) {
					imageUtils.deleteImage(promotion.getPromotionBannerImage());
					log.debug("Deleted old promotion banner image path: {}", promotion.getPromotionBannerImage());
				}
				String imagePath = imageUtils.uploadImage(dto.getPromotionBannerImageFile(), "product",
						promotion.getId());
				promotion.setPromotionBannerImage(imagePath);
				log.info("Successfully uploaded new promotion banner image: {}", imagePath);
			} catch (IOException e) {
				log.error("IOException occurred while processing promotion banner image for Promotion ID: {}",
						promotion.getId(), e);
			}
		}
	}

	@Override
	@Transactional(readOnly = true)
	public PromotionDTO getPromotionById(Long id) {
		log.debug("Fetching Promotion by ID: {}", id);
		Promotion promotion = promotionRepository.findById(id).orElseThrow(() -> {
			log.error("Fetch failed: Promotion not found with ID: {}", id);
			return new RuntimeException("Promotion not found with ID: " + id);
		});

		log.debug("Successfully fetched Promotion: {}", promotion.getName());
		return convertToDtoWithResolvedImages(promotion);
	}

	@Override
	@Transactional
	public void savePromotionItems(Long promotionId, List<PromotionItemDTO> dtos) {
		log.info("Saving {} promotion items for Promotion ID: {}", dtos != null ? dtos.size() : 0, promotionId);

		Promotion promotion = promotionRepository.findById(promotionId).orElseThrow(() -> {
			log.error("Cannot save items: Promotion not found with ID: {}", promotionId);
			return new RuntimeException("Promotion not found");
		});

		promotionItemRepository.deleteByPromotionId(promotionId);
		log.debug("Deleted existing promotion items for Promotion ID: {}", promotionId);

		List<PromotionItem> itemsToSave = new ArrayList<>();

		for (PromotionItemDTO dto : dtos) {
			PromotionItem item = new PromotionItem();
			item.setPromotion(promotion);
			item.setRewardType(dto.getRewardType());
			item.setRewardConfig(dto.getRewardConfig());

			if (dto.getShopId() != null) {
				Shop shop = shopRepository.findById(dto.getShopId()).orElseThrow(() -> {
					log.error("Shop not found with ID: {}", dto.getShopId());
					return new RuntimeException("Shop not found");
				});
				item.setShop(shop);
			}

			if (dto.getItemId() != null) {
				Item productItem = itemRepository.findById(dto.getItemId()).orElseThrow(() -> {
					log.error("Item not found with ID: {}", dto.getItemId());
					return new RuntimeException("Item not found");
				});
				item.setItem(productItem);
			}

			itemsToSave.add(item);
		}

		promotionItemRepository.saveAll(itemsToSave);
		log.info("Successfully saved {} promotion items for Promotion ID: {}", itemsToSave.size(), promotionId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<PromotionItemDTO> getActivePromotionsForItem(Long shopId, Long itemId) {
		log.debug("Resolving active promotions for Shop ID: {} and Item ID: {}", shopId, itemId);
		Date now = new Date();

		List<PromotionItem> activeItems = promotionItemRepository.findActivePromotions(shopId, itemId, now);
		log.info("Found {} active promotions for Shop ID: {} and Item ID: {}", activeItems.size(), shopId, itemId);

		return activeItems.stream().map(PromotionItemDTO::new).collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public SearchResultDTO<PromotionDTO> searchPromotions(PromotionSearchDTO searchDTO) {
		try {
			Specification<Promotion> spec = PromotionSpecification.withSearchCriteria(searchDTO);

			int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;
			int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
					: CommonConstants.ROW_PER_PAGE;

			Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("sequence").ascending());
			Page<Promotion> promotionPage = promotionRepository.findAll(spec, pageable);

			return convertToCommonSearchDTO(promotionPage);
		} catch (Exception e) {
			log.error("Error searching promotions: {}", ExceptionUtils.getStackTrace(e));
			throw new RuntimeException("Error searching promotions: " + e.getMessage(), e);
		}
	}

	private SearchResultDTO<PromotionDTO> convertToCommonSearchDTO(Page<Promotion> promotionPage) {
		SearchResultDTO<PromotionDTO> result = new SearchResultDTO<>();

		result.setPageNo(promotionPage.getNumber() + 1); // Maintain 1-based page index system consistency
		result.setLimit(promotionPage.getSize());
		result.setTotalPage(promotionPage.getTotalPages());
		result.setTotalRecords((int) promotionPage.getTotalElements());
		result.setPageCount(promotionPage.getNumberOfElements());
		result.setHasNextPage(promotionPage.hasNext());

		List<PromotionDTO> promotionDTOs = promotionPage.getContent().stream().map(this::convertToDtoWithResolvedImages)
				.collect(Collectors.toList());

		result.setResults(promotionDTOs);
		return result;
	}

	private PromotionDTO convertToDtoWithResolvedImages(Promotion p) {
		PromotionDTO dto = new PromotionDTO(p);
		if (CommonValidators.validString(dto.getPromotionImage())) {
			dto.setPromotionImage(imageUtils.getImageUrl(dto.getPromotionImage()));
		}
		if (CommonValidators.validString(dto.getPromotionBannerImage())) {
			dto.setPromotionBannerImage(imageUtils.getImageUrl(dto.getPromotionBannerImage()));
		}
		return dto;
	}

	private void mapDtoToEntity(PromotionDTO dto, Promotion entity) {
		entity.setName(dto.getName());
		entity.setNameMm(dto.getNameMm());
		entity.setShortDescription(dto.getShortDescription());
		entity.setShortDescriptionMm(dto.getShortDescriptionMm());
		entity.setLongDescription(dto.getLongDescription());
		entity.setLongDescriptionMm(dto.getLongDescriptionMm());
		/*
		 * entity.setPromotionImage(dto.getPromotionImage());
		 * entity.setPromotionBannerImage(dto.getPromotionBannerImage());
		 */
		entity.setPromotionStatus(dto.getPromotionStatus() != null ? dto.getPromotionStatus() : 1);
		entity.setStartTime(dto.getStartTime());
		entity.setEndTime(dto.getEndTime());
		entity.setSequence(dto.getSequence());
		entity.setDisplayAtHome(dto.getIsDisplayAtHome() ? 1 : 0);
	}

	@Override
	public List<PromotionDTO> getActivePromotionsForHome() {
	    int limit = CommonConstants.HOME_PROMOTION_DISPLAY_LIMIT;
	    
	    Pageable pageable = PageRequest.of(0, limit); 
	    
	    List<Promotion> activePromos = promotionRepository.findActiveHomePromotions(new Date(), pageable);
	    
	    if(!CommonValidators.validList(activePromos)) {
	        return null;
	    }
	    
	    return activePromos.stream()
	            .map(this::convertToDtoWithResolvedImages)
	            .collect(Collectors.toList());
	}
}