package org.flexitech.projects.ecommerce.services.fav;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.fav.Favourite;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.repositories.FavouriteRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product.ProductRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FavouriteServiceImpl implements FavouriteService {

	private final FavouriteRepository favouriteRepository;
	private final CustomerRepository customerRepository;
	private final ProductRepository productRepository;

	@Transactional
	@Override
	public void addOrRemoveFav(Long customerId, Long productId) throws Exception {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new Exception("Customer not found!"));
		Product product = productRepository.findById(productId).orElseThrow(() -> new Exception("Product not found!"));

		Optional<Favourite> favOpt = favouriteRepository.findByCustomerIdAndProductId(customerId, productId);
		if (favOpt.isPresent()) {
			favouriteRepository.delete(favOpt.get());
		} else {
			Favourite fav = new Favourite();
			fav.setCustomer(customer);
			fav.setProduct(product);
			favouriteRepository.save(fav);
		}
	}

	@Override
	public boolean isFav(Long customerId, Long productId) throws Exception {
		return favouriteRepository.existsByCustomerIdAndProductId(customerId, productId);
	}

	@Override
	public Map<Long, Boolean> areFav(Long customerId, Set<Long> productIds) {
		if (productIds == null || productIds.isEmpty()) {
			return Collections.emptyMap();
		}

		List<Favourite> favourites = favouriteRepository.findByCustomerIdAndProductIdIn(customerId, productIds);

		Set<Long> favProductIds = favourites.stream().map(fav -> fav.getProduct().getId()).collect(Collectors.toSet());

		Map<Long, Boolean> result = new HashMap<>();
		productIds.forEach(id -> result.put(id, false));
		favProductIds.forEach(id -> result.put(id, true));

		return result;
	}

	@Override
	public Integer countByCustomerId(Long customerId) {
		return this.favouriteRepository.countByCustomerId(customerId);
	}
}
