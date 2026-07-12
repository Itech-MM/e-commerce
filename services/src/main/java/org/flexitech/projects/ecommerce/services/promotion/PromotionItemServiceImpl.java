package org.flexitech.projects.ecommerce.services.promotion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemDTO;
import org.flexitech.projects.ecommerce.dto.promotion.PromotionItemSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.Promotion;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.PromotionItem;
import org.flexitech.projects.ecommerce.persistence.repositories.item.ItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.promotion.PromotionItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.promotion.PromotionRepository;
import org.flexitech.projects.ecommerce.services.specifications.promotion.PromotionItemSpecification;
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
public class PromotionItemServiceImpl implements PromotionItemService {

	private final PromotionRepository promotionRepository;
	private final PromotionItemRepository promotionItemRepository;
	private final ItemRepository itemRepository;

	@Override
	@Transactional
	public List<PromotionItemDTO> bulkManagePromotionItems(List<PromotionItemDTO> dataList, Long promotionId) {
		if (dataList == null || dataList.isEmpty() || promotionId == null) {
			return Collections.emptyList();
		}

		Promotion promotion = promotionRepository.findById(promotionId)
				.orElseThrow(() -> new IllegalArgumentException("Promotion campaign not found ID: " + promotionId));

		List<PromotionItem> entitiesToSave = new ArrayList<>();

		for (PromotionItemDTO dto : dataList) {
			Item item = itemRepository.findById(dto.getItemId())
					.orElseThrow(() -> new IllegalArgumentException("Item asset not found ID: " + dto.getItemId()));

			PromotionItem promotionItem = promotionItemRepository
					.findByPromotionIdAndItemId(promotionId, dto.getItemId()).orElse(new PromotionItem());

			promotionItem.setPromotion(promotion);
			promotionItem.setItem(item);
			/* promotionItem.setShop(item.getShop()); */
			promotionItem.setRewardType(dto.getRewardType());
			promotionItem.setRewardConfig(dto.getRewardConfig());
			/* promotionItem.setStatus(dto.getStatus()); */
			promotionItem.setSequence(CommonUtils.getDefaultValue(dto.getSequence(), 1));

			entitiesToSave.add(promotionItem);
		}

		List<PromotionItem> savedEntities = promotionItemRepository.saveAll(entitiesToSave);

		return savedEntities.stream().map(PromotionItemDTO::new).collect(Collectors.toList());
	}

	@Override
	public SearchResultDTO<PromotionItemDTO> searchPromotionItems(PromotionItemSearchDTO searchDTO) {
		try {
			Specification<PromotionItem> spec = PromotionItemSpecification.withSearchCriteria(searchDTO);

			int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;
			int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
					: CommonConstants.ROW_PER_PAGE;

			Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("sequence").ascending());
			Page<PromotionItem> promotionPage = promotionItemRepository.findAll(spec, pageable);

			return convertToCommonSearchDTO(promotionPage);
		} catch (Exception e) {
			log.error("Error searching promotions: {}", ExceptionUtils.getStackTrace(e));
			throw new RuntimeException("Error searching promotions: " + e.getMessage(), e);
		}
	}

	private SearchResultDTO<PromotionItemDTO> convertToCommonSearchDTO(Page<PromotionItem> promotionPage) {
		SearchResultDTO<PromotionItemDTO> result = new SearchResultDTO<>();

		result.setPageNo(promotionPage.getNumber() + 1);
		result.setLimit(promotionPage.getSize());
		result.setTotalPage(promotionPage.getTotalPages());
		result.setTotalRecords((int) promotionPage.getTotalElements());
		result.setPageCount(promotionPage.getNumberOfElements());
		result.setHasNextPage(promotionPage.hasNext());

		List<PromotionItemDTO> promotionDTOs = promotionPage.getContent().stream().map(PromotionItemDTO::new)
				.collect(Collectors.toList());

		result.setResults(promotionDTOs);
		return result;
	}

	@Override
	public void removePromotionItem(Long id) {
		PromotionItem promotionItem = promotionItemRepository
				.findById(id).orElseThrow(() -> new RuntimeException("promotion item not found!"));
		this.promotionItemRepository.delete(promotionItem);

	}

}
