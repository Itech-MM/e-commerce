package org.flexitech.projects.ecommerce.services.fav;

import java.util.Map;
import java.util.Set;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;

public interface FavouriteService {
	void addOrRemoveFav(Long customerId, Long productId) throws Exception;
	boolean isFav(Long customerId, Long productId) throws Exception;
	Map<Long, Boolean> areFav(Long id, Set<Long> productIds);
	Integer countByCustomerId(Long customerId);
	public SearchResultDTO<ProductDTO> getFavProductsByCustomer(Long customerId, int pageNo);
}
