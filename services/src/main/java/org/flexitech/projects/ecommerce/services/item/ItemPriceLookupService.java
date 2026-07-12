package org.flexitech.projects.ecommerce.services.item;

import java.util.Collection;
import java.util.Map;

import org.flexitech.projects.ecommerce.dto.item.PriceCalculationResult;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;

public interface ItemPriceLookupService {
	public Map<Long, PriceCalculationResult> getPricesForItems(Collection<Item> items, Long shopId, int quantity);
	public PriceCalculationResult getPriceForItem(Item item, Long shopId, int quantity);
	
}
