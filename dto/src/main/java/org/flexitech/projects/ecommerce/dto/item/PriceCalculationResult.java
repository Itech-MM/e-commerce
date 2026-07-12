package org.flexitech.projects.ecommerce.dto.item;

import java.math.BigDecimal;

public record PriceCalculationResult(
    Long itemId,
    Long shopId,
    BigDecimal originalPrice,
    BigDecimal baseSellPrice,
    BigDecimal finalSellPrice,
    BigDecimal totalDiscount,
    int discountPercent,
    boolean promotionApplied,
    Integer rewardType,
    String promoSummary,
    String freeGiftSku,
    Integer freeGiftQuantity
) {}