package org.flexitech.projects.ecommerce.services.cart;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.SystemSettingConstants;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.exceptions.CartItemNotFoundException;
import org.flexitech.projects.ecommerce.commons.exceptions.CustomerNotFoundException;
import org.flexitech.projects.ecommerce.commons.exceptions.ItemNotAvailableException;
import org.flexitech.projects.ecommerce.commons.exceptions.ItemNotFoundException;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.cart.CartDTO;
import org.flexitech.projects.ecommerce.dto.cart.CartRequestDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.item.PriceCalculationResult;
import org.flexitech.projects.ecommerce.dto.system_setting.SystemSettingDTO;
import org.flexitech.projects.ecommerce.persistence.entities.cart.Cart;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.flexitech.projects.ecommerce.persistence.repositories.cart.CartRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.item.ItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.ShopRepository;
import org.flexitech.projects.ecommerce.services.item.ItemPriceLookupService;
import org.flexitech.projects.ecommerce.services.item.ItemService;
import org.flexitech.projects.ecommerce.services.system_setting.SystemSettingService;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {

	private final CartRepository cartRepository;
	private final ItemRepository itemRepository;
	private final CustomerRepository customerRepository;
	private final SystemSettingService systemSettingService;
	private final ImageUtils imageUtils;
	private final ShopRepository shopRepository;
	private final ItemService itemService;
	private final ItemPriceLookupService itemPriceLookupService;

	@Override
	public List<CartDTO> getActiveCustomerCart(Long customerId) {
		return cartRepository
				.findByCustomer_IdAndStatusAndExpirationAfter(customerId, ActiveStatus.ACTIVE.getCode(), new Date())
				.stream().map(c -> {
					CartDTO dto = new CartDTO(c);
					ItemDTO item = resolveItemImagePath(c.getItem());
					PriceCalculationResult priceResult = itemPriceLookupService.getPriceForItem(c.getItem(), null, 1);
					applyDynamicPricing(item, priceResult);
					dto.setItemDTO(item);
					return dto;
				}).toList();
	}

	@Override
	public List<CartDTO> getActiveCartByIds(List<Long> ids, Long customerId) {
		return cartRepository.findActiveCartsByCustomerIdAndCartIds(customerId, ids).stream().map(c -> {
			CartDTO dto = new CartDTO(c);
			ItemDTO item = resolveItemImagePath(c.getItem());
			PriceCalculationResult priceResult = itemPriceLookupService.getPriceForItem(c.getItem(), null, 1);
			applyDynamicPricing(item, priceResult);
			dto.setItemDTO(item);
			return dto;
		}).toList();
	}

	@Override
	@Transactional
	public CartDTO manageCart(CartRequestDTO request, Long customerId)
			throws ItemNotFoundException, CustomerNotFoundException {

		Item item = itemRepository.findById(request.getItemId())
				.orElseThrow(() -> new ItemNotFoundException("Item not found with id " + request.getItemId()));

		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found with id " + customerId));

		Shop shop = CommonValidators.validLong(request.getShopId())
				? shopRepository.findById(request.getShopId()).orElse(null)
				: shopRepository.findDefaultShop().orElse(null);

		Optional<Cart> existingCart = cartRepository.findByCustomer_IdAndItem_IdAndStatusAndExpirationAfter(customerId,
				item.getId(), ActiveStatus.ACTIVE.getCode(), new Date());

		Cart cart;
		if (existingCart.isEmpty()) {
			cart = new Cart();
			cart.setCustomer(customer);
			cart.setItem(item);
			cart.setCreatedTime(new Date());
		} else {
			cart = existingCart.get();
			cart.setUpdatedTime(new Date());
		}

		int existingQty = cart.getQuantity() != null ? cart.getQuantity() : 0;
		int totalQuantity = existingQty + request.getQuantity();
		
		if(!itemService.isItemQuantityAvailable(totalQuantity, item.getId(), shop.getId())) {
			throw new ItemNotAvailableException("Item not available.");
		}

		BigDecimal finalPrice = calculateEffectivePrice(item, shop != null ? shop.getId() : null, totalQuantity);

		long expirationDurationMs = getCartExpirationDuration();
		Date expiration = new Date(System.currentTimeMillis() + expirationDurationMs);

		cart.setQuantity(totalQuantity);
		cart.setTotalPrice(finalPrice);
		cart.setExpiration(expiration);
		cart.setStatus(ActiveStatus.ACTIVE.getCode());
		cart.setShop(shop);
		cart = cartRepository.save(cart);

		return new CartDTO(cart);
	}

	@Override
	@Transactional
	public CartDTO updateCartItem(Long customerId, Long itemId, Integer newQuantity)
			throws ItemNotFoundException, CartItemNotFoundException {

		Item item = itemRepository.findById(itemId)
				.orElseThrow(() -> new ItemNotFoundException("Item not found with id " + itemId));

		Cart cart = cartRepository
				.findByCustomer_IdAndItem_IdAndStatusAndExpirationAfter(customerId, itemId,
						ActiveStatus.ACTIVE.getCode(), new Date())
				.orElseThrow(() -> new CartItemNotFoundException(
						"Cart item not found for customer " + customerId + " and item " + itemId));

		BigDecimal finalPrice = calculateEffectivePrice(item, cart.getShop() != null ? cart.getShop().getId() : null, newQuantity);
		
		long expirationDurationMs = getCartExpirationDuration();
		Date expiration = new Date(System.currentTimeMillis() + expirationDurationMs);

		cart.setQuantity(newQuantity);
		cart.setTotalPrice(finalPrice);
		cart.setExpiration(expiration);
		cart.setUpdatedTime(new Date());

		cart = cartRepository.save(cart);

		CartDTO dto = new CartDTO(cart);
		dto.setItemDTO(resolveItemImagePath(item));
		return dto;
	}

	private BigDecimal calculateEffectivePrice(Item item, Long shopId, int quantity) {
		PriceCalculationResult result = itemPriceLookupService.getPriceForItem(item, shopId, quantity);
		return result.finalSellPrice().multiply(BigDecimal.valueOf(quantity));
	}

	private void applyDynamicPricing(ItemDTO dto, PriceCalculationResult priceResult) {
		if (priceResult == null) return;
		
		dto.setOriginalPrice(priceResult.baseSellPrice());
		dto.setOriginalPriceDesc(CommonUtils.formatNumber(priceResult.baseSellPrice()));
		dto.setSellPrice(priceResult.finalSellPrice()); 
		dto.setSellPriceDesc(CommonUtils.formatNumber(priceResult.finalSellPrice()));
		dto.setHasPromotion(priceResult.promotionApplied());
		dto.setPromotionLabel(priceResult.promoSummary());
		dto.setDiscountAmount(priceResult.totalDiscount());
		dto.setDiscountAmountDesc(CommonUtils.formatNumber(priceResult.totalDiscount()));
		dto.setDiscountPercent(priceResult.discountPercent());
		dto.setRewardType(priceResult.rewardType());
		dto.setFreeGiftSku(priceResult.freeGiftSku());
		dto.setFreeGiftQuantity(priceResult.freeGiftQuantity());
	}
	
	@Override
	@Transactional
	public void removeCartItem(Long customerId, Long itemId) throws CartItemNotFoundException {
		Cart cart = cartRepository
				.findByCustomer_IdAndItem_IdAndStatusAndExpirationAfter(customerId, itemId,
						ActiveStatus.ACTIVE.getCode(), new Date())
				.orElseThrow(() -> new CartItemNotFoundException(
						"Cart item not found for customer " + customerId + " and item " + itemId));

		cart.setStatus(ActiveStatus.INACTIVE.getCode());
		cart.setUpdatedTime(new Date());
		cartRepository.save(cart);
	}

	@Override
	public BigDecimal getCartTotal(Long customerId) {
		List<Cart> activeCarts = cartRepository.findByCustomer_IdAndStatusAndExpirationAfter(customerId,
				ActiveStatus.ACTIVE.getCode(), new Date());
		return activeCarts.stream().map(Cart::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@Override
	public Integer countCartByCustomer(Long customerId) {
		return this.cartRepository.countActiveCartsByCustomerId(customerId, new Date());
	}

	private long getCartExpirationDuration() {
		long defaultDurationMs = 30 * 60 * 1000;

		try {
			SystemSettingDTO setting = systemSettingService.getByCode(SystemSettingConstants.CART_EXPIRATION_MINUTE);
			String value = setting.getValue();
			if (value != null && !value.trim().isEmpty()) {
				int minutes = Integer.parseInt(value.trim());
				if (minutes > 0) {
					return minutes * 60 * 1000L;
				}
			}
		} catch (Exception e) {
			log.warn("Using default cart expiration.", e);
		}

		return defaultDurationMs;
	}

	private ItemDTO resolveItemImagePath(Item it) {
		ItemDTO i = new ItemDTO(it);
		i.setDefaultImage(imageUtils.getImageUrl(i.getDefaultImage()));
		i.setImage1(imageUtils.getImageUrl(i.getImage1()));
		i.setImage2(imageUtils.getImageUrl(i.getImage2()));
		i.setImage3(imageUtils.getImageUrl(i.getImage3()));
		i.setImage4(imageUtils.getImageUrl(i.getImage4()));
		return i;
	}

	@Override
	public boolean isCartContainMultipleStore(List<Long> ids, Long customerId) {
		if (ids == null || ids.isEmpty() || customerId == null) {
			return false;
		}

		List<Cart> activeCarts = cartRepository.findActiveCartsByCustomerIdAndCartIds(customerId, ids);

		if (activeCarts.isEmpty()) {
			return false;
		}

		long distinctShopCount = activeCarts.stream().map(cart -> cart.getShop().getId()).distinct().count();

		return distinctShopCount > 1;
	}
}
