package org.flexitech.projects.ecommerce.persistence.entities.promotion;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.commons.abstractions.RewardConfig;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = TableNames.PROMOTION_ITEMS)
public class PromotionItem extends BasedEntity{

	@ManyToOne
	@JoinColumn(name = "promotion_id")
	private Promotion promotion;

	@ManyToOne
	@JoinColumn(name = "item_id")
	private Item item;

	@ManyToOne
	@JoinColumn(name = "shop_id")
	private Shop shop;
	
	@Column(name = "reward_type")
	private Integer rewardType;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "reward_config", columnDefinition = "json")
	private RewardConfig rewardConfig;
	
	private Integer sequence;
	
}
