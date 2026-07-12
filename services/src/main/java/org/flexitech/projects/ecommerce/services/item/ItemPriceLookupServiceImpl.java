package org.flexitech.projects.ecommerce.services.item;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.enums.RewardType;
import org.flexitech.projects.ecommerce.dto.item.PriceCalculationResult;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.PromotionItem;
import org.flexitech.projects.ecommerce.persistence.entities.shop_item.ShopItem;
import org.flexitech.projects.ecommerce.persistence.repositories.promotion.PromotionItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.shop_item.ShopItemRepository;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemPriceLookupServiceImpl implements ItemPriceLookupService {

	private final ShopItemRepository shopItemRepository;
	private final PromotionItemRepository promotionItemRepository;
	private final ObjectMapper objectMapper;

	@Override
	public Map<Long, PriceCalculationResult> getPricesForItems(Collection<Item> items, Long shopId, int quantity) {
		if (items == null || items.isEmpty()) {
			return Collections.emptyMap();
		}

		List<Long> itemIds = items.stream().map(Item::getId).collect(Collectors.toList());

		Map<Long, ShopItem> shopItemMap = Collections.emptyMap();
		if (shopId != null) {
			shopItemMap = shopItemRepository.findByShopIdAndItemIdIn(shopId, itemIds).stream()
					.collect(Collectors.toMap(si -> si.getItem().getId(), si -> si));
		}

		Map<Long, PromotionItem> promotionMap = promotionItemRepository.findActivePromotionsForItems(itemIds, new Date()).stream()
				.collect(Collectors.toMap(promo -> promo.getItem().getId(), promo -> promo,
						(existing, replacement) -> existing));

		Map<Long, PriceCalculationResult> resultMap = new HashMap<>();
		for (Item item : items) {
			ShopItem shopOverride = shopItemMap.get(item.getId());
			PromotionItem activePromo = promotionMap.get(item.getId());

			PriceCalculationResult calculatedPrice = evaluateItemPrice(item, shopOverride, activePromo, quantity,
					shopId);
			resultMap.put(item.getId(), calculatedPrice);
		}

		return resultMap;
	}

	@Override
	public PriceCalculationResult getPriceForItem(Item item, Long shopId, int quantity) {
		Map<Long, PriceCalculationResult> dynamicMap = getPricesForItems(Collections.singletonList(item), shopId,
				quantity);
		return dynamicMap.get(item.getId());
	}

	private PriceCalculationResult evaluateItemPrice(Item baseItem, ShopItem shopOverride, PromotionItem promo, int qty,
			Long shopId) {
		BigDecimal originalPrice = baseItem.getOriginalPrice();
		BigDecimal baseSellPrice = baseItem.getSellPrice();

		if (shopOverride != null) {
			originalPrice = shopOverride.getOriginalPrice();
			baseSellPrice = shopOverride.getSellPrice();
		}

		if (promo == null) {
			return new PriceCalculationResult(baseItem.getId(), shopId, originalPrice, baseSellPrice, baseSellPrice,
					BigDecimal.ZERO, 0, false, null, "Standard Price", null, null);
		}

		BigDecimal finalSellPrice = baseSellPrice;
		BigDecimal discountAmount = BigDecimal.ZERO;
		String summary = "Promotion Applied";
		String giftSku = null;
		Integer giftQty = null;

		try {
			JsonNode config = objectMapper.valueToTree(promo.getRewardConfig());
			Integer typeCode = promo.getRewardType();

			RewardType rewardType = null;
			for (RewardType rt : RewardType.values()) {
				if (rt.getCode().equals(typeCode)) {
					rewardType = rt;
					break;
				}
			}

			if (rewardType != null) {
				switch (rewardType) {
				case DISCOUNT:
					if (config.has("cashValue") && !config.get("cashValue").isNull()) {
						discountAmount = BigDecimal.valueOf(config.get("cashValue").asDouble());
						finalSellPrice = baseSellPrice.subtract(discountAmount).max(BigDecimal.ZERO);
						summary = "Discount";
					}
					break;

				case CASHBACK:
					if (config.has("discountValue")) {
						double val = config.get("discountValue").asDouble();
						if ("PERCENTAGE".equals(config.path("discountMethod").asText())) {
							discountAmount = baseSellPrice.multiply(BigDecimal.valueOf(val / 100.0));
							if (config.has("maxDiscountLimit") && !config.get("maxDiscountLimit").isNull()) {
								BigDecimal maxCap = BigDecimal.valueOf(config.get("maxDiscountLimit").asDouble());
								discountAmount = discountAmount.min(maxCap);
							}
						} else {
							discountAmount = BigDecimal.valueOf(val);
						}
						finalSellPrice = baseSellPrice.subtract(discountAmount).max(BigDecimal.ZERO);
						summary = "Cashback";
					}
					break;

				case FREE_GIFT:
					giftSku = config.path("giftItemSku").asText(null);
					giftQty = config.path("quantity").asInt(0);
					summary = "Free Gift: " + giftSku;
					break;

				case TIRED:
					if (config.has("tiers")) {
						int highestMatchingPercent = 0;
						for (JsonNode tier : config.get("tiers")) {
							int minQty = tier.path("minQty").asInt(0);
							if (qty >= minQty) {
								highestMatchingPercent = Math.max(highestMatchingPercent,
										tier.path("discountPercent").asInt(0));
							}
						}
						if (highestMatchingPercent > 0) {
							discountAmount = baseSellPrice.multiply(BigDecimal.valueOf(highestMatchingPercent / 100.0));
							finalSellPrice = baseSellPrice.subtract(discountAmount).max(BigDecimal.ZERO);
							summary = "Bulk Tiered Discount (" + highestMatchingPercent + "%) Applied";
						}
					}
					break;
				}
			}
		} catch (Exception e) {
			log.error("Failed parsing JSON reward configuration metrics for Item: " + baseItem.getId(), e);
		}

		int displayPercent = 0;
		if (originalPrice.compareTo(BigDecimal.ZERO) > 0 && finalSellPrice.compareTo(originalPrice) < 0) {
			BigDecimal rawPercent = originalPrice.subtract(finalSellPrice)
					.divide(originalPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
			displayPercent = rawPercent.intValue();
		}

		return new PriceCalculationResult(baseItem.getId(), shopId, originalPrice, baseSellPrice, finalSellPrice,
				discountAmount, displayPercent, true, promo.getRewardType(), summary, giftSku, giftQty);
	}
}