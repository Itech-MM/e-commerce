package org.flexitech.projects.ecommerce.services.fav;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.fav.Favourite;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.favourite.FavouriteRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product.ProductRepository;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class FavouriteServiceImpl implements FavouriteService {

	private final FavouriteRepository favouriteRepository;
	private final CustomerRepository customerRepository;
	private final ProductRepository productRepository;
	private final ImageUtils imageUtils;
	private final CustomerAuthenticationService customerAuthenticationService;
	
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

	@Override
	public SearchResultDTO<ProductDTO> getFavProductsByCustomer(Long customerId, int pageNo) {
	    Pageable pageable = PageRequest.of(pageNo - 1, CommonConstants.ROW_PER_PAGE);
	    
	    Page<Product> productPage = favouriteRepository.findProductsByCustomerId(customerId, pageable);
	    
	    List<ProductDTO> productDTOs = productPage.getContent().stream()
	            .map(this::resolvedImagePath)
	            .collect(Collectors.toList());
	    
	    SearchResultDTO<ProductDTO> result = new SearchResultDTO<>();
	    result.setPageNo(pageNo);
	    result.setLimit(CommonConstants.ROW_PER_PAGE);
	    result.setTotalRecords((int) productPage.getTotalElements());
	    result.setTotalPage(productPage.getTotalPages());
	    result.setHasNextPage(productPage.hasNext());
	    result.setResults(productDTOs);
	    
	    return result;
	}
	
	private ProductDTO resolvedImagePath(Product p) {

		ProductDTO pp = new ProductDTO(p);
		pp.setProductImage(imageUtils.getImageUrl(pp.getProductImage()));
		
		CustomerDTO customer = customerAuthenticationService.getLoggedCustomer();
		if(customer != null) {
			try {
				pp.setFav(this.isFav(customer.getId(), pp.getId()));
			} catch (Exception e) {
				log.error("Error on checking product fav:: {}", ExceptionUtils.getStackTrace(e));
			}
		}
		
		return pp;
	}
}
