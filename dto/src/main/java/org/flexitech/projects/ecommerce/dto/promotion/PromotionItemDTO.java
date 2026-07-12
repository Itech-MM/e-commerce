package org.flexitech.projects.ecommerce.dto.promotion;

import org.flexitech.projects.ecommerce.commons.abstractions.RewardConfig;
import org.flexitech.projects.ecommerce.commons.enums.RewardType;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.PromotionItem;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PromotionItemDTO extends CommonDTO {

	private Long promotionId;

	private Long itemId;

	private String itemName;
	
	private String itemCode;

	private Long shopId;

	private String shopName;

	private Integer rewardType;

	private String rewardTypeDesc;

	private RewardConfig rewardConfig;
	
	private Integer sequence;

	public PromotionItemDTO(PromotionItem pi) {
		super(pi);
		if (pi == null) {
			return;
		}
		setFields(pi);
	}

	private void setFields(PromotionItem pi) {
		if (pi.getPromotion() != null) {
			this.promotionId = pi.getPromotion().getId();
		}

		if (pi.getItem() != null) {
			this.itemId = pi.getItem().getId();
			this.itemName = pi.getItem().getName();
			this.itemCode = pi.getItem().getCode();
		}

		if (pi.getShop() != null) {
			this.shopId = pi.getShop().getId();
			this.shopName = pi.getShop().getName();
		}

		this.rewardType = pi.getRewardType();
		this.rewardTypeDesc = RewardType.getDescByCode(this.rewardType);
		this.rewardConfig = pi.getRewardConfig();
		this.sequence = pi.getSequence();
	}
}