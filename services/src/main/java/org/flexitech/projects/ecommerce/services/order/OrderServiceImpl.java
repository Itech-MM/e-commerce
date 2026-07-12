package org.flexitech.projects.ecommerce.services.order;

import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.OrderStatus;
import org.flexitech.projects.ecommerce.commons.enums.PaymentStatus;
import org.flexitech.projects.ecommerce.commons.exceptions.EntityNotFoundException;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.InvalidCouponException;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.commons.utils.QRCodeGenerator;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.item.PriceCalculationResult;
import org.flexitech.projects.ecommerce.dto.order.ConfirmOrderRequestDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;
import org.flexitech.projects.ecommerce.dto.order.OrderSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.cart.Cart;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.customer_address.CustomerAddress;
import org.flexitech.projects.ecommerce.persistence.entities.delivery_method.DeliveryMethod;
import org.flexitech.projects.ecommerce.persistence.entities.discount.Coupon;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.order.Order;
import org.flexitech.projects.ecommerce.persistence.entities.order.OrderItem;
import org.flexitech.projects.ecommerce.persistence.entities.payment.PaymentType;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.flexitech.projects.ecommerce.persistence.entities.shop_item.ShopItem;
import org.flexitech.projects.ecommerce.persistence.repositories.cart.CartRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.customer_address.CustomerAddressRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.delivery_method.DeliveryMethodRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.discount.CouponRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.order.OrderItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.order.OrderRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.payment.PaymentTypeRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.ShopRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.shop_item.ShopItemRepository;
import org.flexitech.projects.ecommerce.services.discount.CouponService;
import org.flexitech.projects.ecommerce.services.item.ItemPriceLookupService;
import org.flexitech.projects.ecommerce.services.realtime.RealtimeService;
import org.flexitech.projects.ecommerce.services.specifications.order.OrderSpecification;
import org.flexitech.projects.ecommerce.services.zone.ZoneCitiesService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

	private final OrderRepository orderRepository;
	private final CustomerRepository customerRepository;
	private final DeliveryMethodRepository deliveryMethodRepository;
	private final CustomerAddressRepository addressRepository;
	private final PaymentTypeRepository paymentTypeRepository;
	private final CouponRepository couponRepository;
	private final CartRepository cartRepository;
	private final ShopRepository shopRepository;
	private final ShopItemRepository shopItemRepository;
	/* private final ItemRepository itemRepository; */
	private final ImageUtils imageUtils;
	private final QRCodeGenerator qrCodeGenerator;
	private final OrderItemRepository orderItemRepository;
	private final ZoneCitiesService zoneCitiesService;
	private final CouponService couponService;
	private final RealtimeService realtimeService;
	private final ItemPriceLookupService itemPriceLookupService;

	@Value("${app.url}")
	private String appUrl;

	@Override
	public OrderDTO getOrderByCode(String code) throws Exception {
		Order order = this.orderRepository.findByOrderCodeNumber(code)
				.orElseThrow(() -> new EntityNotFoundException("Order not found!"));

		OrderDTO dto = resolveImagePath(order);
		return dto;
	}

	@Override
	public OrderDTO getOrderById(Long id) throws Exception {
		Order order = this.orderRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Order not found!"));

		OrderDTO dto = resolveImagePath(order);
		return dto;
	}

	@Override
	public OrderDTO confirmOrder(ConfirmOrderRequestDTO requestDTO, Long customerId) throws Exception {
		if (!CommonValidators.validList(requestDTO.getCartIds())) {
			throw new Exception("No items to order!");
		}

		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new EntityNotFoundException("Customer does not exist!"));

		DeliveryMethod deliveryMethod = deliveryMethodRepository.findById(requestDTO.getDeliveryMethodId())
				.orElseThrow(() -> new EntityNotFoundException("Delivery method does not exist!"));

		Shop shop = CommonValidators.validLong(requestDTO.getShopId())
				? shopRepository.findById(requestDTO.getShopId())
						.orElseThrow(() -> new EntityNotFoundException("Shop does not exist!"))
				: shopRepository.findDefaultShop()
						.orElseThrow(() -> new EntityNotFoundException("Default shop does not exist!"));

		PaymentType paymentType = paymentTypeRepository.findById(requestDTO.getPaymentTypeId())
				.orElseThrow(() -> new EntityNotFoundException("Payment does not exist!"));

		CustomerAddress address = addressRepository.findById(requestDTO.getAddressId())
				.orElseThrow(() -> new EntityNotFoundException("Address does not exist!"));

		List<Cart> carts = cartRepository.findActiveCartsByCustomerIdAndCartIds(customerId, requestDTO.getCartIds());
		if (carts.size() != requestDTO.getCartIds().size()) {
			throw new Exception("Some cart items do not belong to the customer or do not exist!");
		}

		BigDecimal subtotal = BigDecimal.ZERO;
		List<OrderItem> orderItems = new ArrayList<>();

		for (Cart cart : carts) {
			Item cartItem = cart.getItem();
			Long shopId = (cart.getShop() != null) ? cart.getShop().getId() : null;

			PriceCalculationResult pricing = itemPriceLookupService.getPriceForItem(cartItem, shopId, cart.getQuantity());
			BigDecimal effectiveUnitPrice = pricing.finalSellPrice();
			BigDecimal itemSubtotal = effectiveUnitPrice.multiply(BigDecimal.valueOf(cart.getQuantity()));
			
			subtotal = subtotal.add(itemSubtotal);

			OrderItem orderItem = new OrderItem();
			orderItem.setItem(cartItem);
			orderItem.setQuantity(cart.getQuantity());
			orderItem.setPrice(effectiveUnitPrice);
			orderItem.setSubtotal(itemSubtotal);
			orderItem.setSelectedShop(cart.getShop());
			orderItems.add(orderItem);

			if (cart.getShop() != null) {
				ShopItem shopItem = shopItemRepository.findByItem_IdAndShop_Id(cartItem.getId(), cart.getShop().getId())
						.orElseThrow(
								() -> new EntityNotFoundException("Shop item not found for item: " + cartItem.getId()));

				if (shopItem.getQuantity() < cart.getQuantity()) {
					throw new Exception("Insufficient stock for item: " + cartItem.getName());
				}

				shopItem.setQuantity(shopItem.getQuantity() - cart.getQuantity());
				shopItemRepository.save(shopItem);
			}
		}

		BigDecimal couponDiscount = BigDecimal.ZERO;
		String couponCode = requestDTO.getCouponCode();
		if (CommonValidators.validString(couponCode)) {
			Coupon coupon = couponRepository.findByCode(couponCode)
					.orElseThrow(() -> new InvalidCouponException("Invalid coupon code."));
			couponService.validateCoupon(couponCode, customerId);

			if (coupon.getDiscountType() == 1) {
				couponDiscount = coupon.getDiscountValue();
			} else if (coupon.getDiscountType() == 2) {
				couponDiscount = subtotal.multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100));
			}
			if (couponDiscount.compareTo(subtotal) > 0) {
				couponDiscount = subtotal;
			}

			coupon.setUsedCount(CommonUtils.getDefaultValue(coupon.getUsedCount(), 0) + 1);

			this.couponRepository.save(coupon);
		}

		BigDecimal netAmount = subtotal.subtract(couponDiscount);

		BigDecimal deliveryFee = address.getCity() != null && deliveryMethod.getOrderFeeStatus() != null
				&& ActiveStatus.ACTIVE.getCode().equals(deliveryMethod.getOrderFeeStatus())
						? zoneCitiesService.getDeliveryFeeByCityId(address.getCity().getId())
						: BigDecimal.ZERO;

		BigDecimal serviceCharge = shop.getServiceChargePercent() != null
				? netAmount.multiply(BigDecimal.valueOf(shop.getServiceChargePercent())).divide(BigDecimal.valueOf(100))
				: BigDecimal.ZERO;
		BigDecimal tax = shop.getTaxAmountPercent() != null
				? netAmount.multiply(BigDecimal.valueOf(shop.getTaxAmountPercent())).divide(BigDecimal.valueOf(100))
				: BigDecimal.ZERO;

		BigDecimal totalAmount = netAmount.add(serviceCharge).add(tax).add(deliveryFee);
		BigDecimal roundedTotal = CommonUtils.roundToNearest50(totalAmount);
		BigDecimal roundingAdjustment = roundedTotal.subtract(totalAmount);

		Order order = new Order();
		order.setOrderCodeNumber(generateUniqueOrderCode());
		order.setCustomer(customer);
		order.setShop(shop);
		order.setCurrency(shop.getCurrency());
		order.setDeliveryMethod(deliveryMethod);
		order.setPaymentType(paymentType);
		order.setState(address.getState());
		order.setCity(address.getCity());
		order.setDeliveryAddress(address.getAddressLine1());
		order.setOrderDate(new Date());
		order.setOrderStatus(OrderStatus.PENDING.getCode());
		order.setPaymentStatus(PaymentStatus.PENDING.getCode());
		order.setRemark(requestDTO.getRemark());
		order.setDiscountAmount(couponDiscount);
		order.setNetAmount(netAmount);
		order.setServiceChargerAmount(serviceCharge);
		order.setServiceChargePercent(shop.getServiceChargePercent());
		order.setTaxAmount(tax);
		order.setTaxPercent(shop.getTaxAmountPercent());
		order.setTotalAmount(roundedTotal);
		order.setTotalQuantity(orderItems.stream().mapToInt(OrderItem::getQuantity).sum());
		order.setDeliveryFee(deliveryFee);
		order.setRoundingAdjustment(roundingAdjustment);
		if (CommonValidators.validString(requestDTO.getCouponCode())) {
			order.setCouponCode(requestDTO.getCouponCode());
			order.setTotalCouponDiscount(couponDiscount);
		}

		Order savedOrder = orderRepository.save(order);
		generateAndSetQRImage(savedOrder);

		if (CommonValidators.validString(requestDTO.getPaymentScreenshot())) {
			String screenshotUrl = imageUtils.uploadImageFromBase64(requestDTO.getPaymentScreenshot(), "payment",
					savedOrder.getId());
			savedOrder.setPaymentScreenShotPath(screenshotUrl);
		}
		orderRepository.save(savedOrder);

		for (OrderItem orderItem : orderItems) {
			orderItem.setOrder(savedOrder);
		}
		orderItemRepository.saveAll(orderItems);

		cartRepository.deleteAll(carts);

		OrderDTO finalOrder = resolveImagePath(savedOrder);

		new Thread(() -> {
			realtimeService.sendOrderConfirmNoti(finalOrder);
		}).start();

		return finalOrder;
	}

	@Override
	public void validateOrderBeforeUpdate(OrderDTO dto, BindingResult result) {
		Order existingOrder = orderRepository.findById(dto.getId()).orElse(null);
		if (existingOrder == null) {
			result.reject("order.notfound", "Order not found");
			return;
		}

		final int PAYMENT_PAID = PaymentStatus.PAID.getCode();
		final int ORDER_PENDING = OrderStatus.PENDING.getCode();

		Integer currentPaymentStatus = existingOrder.getPaymentStatus();
		Integer newPaymentStatus = dto.getPaymentStatus();
		Integer newOrderStatus = dto.getOrderStatus();
		Integer currentOrderStatus = existingOrder.getOrderStatus();

		if (currentPaymentStatus != null && currentPaymentStatus != PAYMENT_PAID) {
			if (newOrderStatus != null && !newOrderStatus.equals(ORDER_PENDING)
					&& !newOrderStatus.equals(currentOrderStatus)) {
				result.rejectValue("orderStatus", "order.status.invalid.payment.not.paid",
						"Order status cannot be changed because payment is not yet paid.");
			}
		}

		if (newPaymentStatus != null && newPaymentStatus == PAYMENT_PAID && currentPaymentStatus != PAYMENT_PAID) {
			boolean hasScreenshot = CommonValidators.validString(existingOrder.getPaymentScreenShotPath())
					|| CommonValidators.validString(dto.getPaymentScreenShotPath())
					|| (dto.getPaymentScreenShootFile() != null && !dto.getPaymentScreenShootFile().isEmpty());
			if (!hasScreenshot) {
				result.rejectValue("paymentStatus", "order.payment.status.invalid.no.screenshot",
						"Payment screenshot is required when marking order as paid.");
			}
		}
	}

	@Override
	public OrderDTO updateOrder(OrderDTO orderDTO) throws Exception {
		Order order = orderRepository.findById(orderDTO.getId())
				.orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + orderDTO.getId()));
		Integer oldStatus = order.getOrderStatus();

		if (orderDTO.getOrderStatus() != null) {
			order.setOrderStatus(orderDTO.getOrderStatus());
		}
		if (orderDTO.getPaymentStatus() != null) {
			order.setPaymentStatus(orderDTO.getPaymentStatus());
		}
		if (CommonValidators.validString(orderDTO.getAdminRemark())) {
			order.setAdminRemark(orderDTO.getAdminRemark());
		}

		if (orderDTO.getShopId() != null) {
			Shop shop = shopRepository.findById(orderDTO.getShopId())
					.orElseThrow(() -> new EntityNotFoundException("Shop not found with id: " + orderDTO.getShopId()));
			order.setShop(shop);
		}

		MultipartFile screenshotFile = orderDTO.getPaymentScreenShootFile();
		if (screenshotFile != null && !screenshotFile.isEmpty()) {
			if (CommonValidators.validString(order.getPaymentScreenShotPath())) {
				imageUtils.deleteImage(order.getPaymentScreenShotPath());
			}
			String uploadedPath = imageUtils.uploadImage(screenshotFile, "payment", order.getId());
			order.setPaymentScreenShotPath(uploadedPath);
		}

		Order updatedOrder = orderRepository.save(order);

		OrderDTO finalOrder = resolveImagePath(updatedOrder);
		if (oldStatus != null && !oldStatus.equals(finalOrder.getOrderStatus()))
			new Thread(() -> {
				realtimeService.sendOrderStatusUpdateNoti(finalOrder);
			}).start();

		return finalOrder;
	}

	@Override
	public SearchResultDTO<OrderDTO> searchOrder(OrderSearchDTO searchDTO) {
		int pageNumber = searchDTO.getPageNo() - 1;
		if (pageNumber < 0)
			pageNumber = 0;

		Pageable pageable = PageRequest.of(pageNumber, searchDTO.getLimit(), Sort.by(Sort.Direction.DESC, "orderDate"));
		Specification<Order> spec = OrderSpecification.withSearchCriteria(searchDTO);

		Page<Order> userPage = orderRepository.findAll(spec, pageable);

		return convertToCommonSearchDTO(userPage);
	}

	@Override
	public List<OrderDTO> getRecentOrderByCustomer(Long customerId) {
		Pageable pageable = PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "orderDate"));
		List<Order> orders = orderRepository.findByCustomerId(customerId, pageable);
		return orders.stream().map(this::resolveImagePath).collect(Collectors.toList());
	}

	@Override
	public Integer countCustomerOrders(Long customerId) {
		return orderRepository.countByCustomerId(customerId);
	}

	private SearchResultDTO<OrderDTO> convertToCommonSearchDTO(Page<Order> typePage) {
		SearchResultDTO<OrderDTO> result = new SearchResultDTO<>();

		result.setPageNo(typePage.getNumber());
		result.setLimit(typePage.getSize());
		result.setTotalPage(typePage.getTotalPages());
		result.setTotalRecords((int) typePage.getTotalElements());
		result.setPageCount(typePage.getNumberOfElements());
		result.setHasNextPage(typePage.hasNext());

		List<OrderDTO> dtos = typePage.getContent().stream().map(this::resolveImagePath).collect(Collectors.toList());

		result.setResults(dtos);
		return result;
	}

	private String generateUniqueOrderCode() {
		int maxAttempts = 5;
		for (int i = 0; i < maxAttempts; i++) {
			String candidate = qrCodeGenerator.generateRandomOrderCode("ODR");
			if (!orderRepository.existsByOrderCodeNumber(candidate)) {
				return candidate;
			}
		}
		throw new RuntimeException("Failed to generate unique order code after " + maxAttempts + " attempts");
	}

	private void generateAndSetQRImage(Order order) {
		try {
			if (order.getOrderQRImagePath() != null && !order.getOrderQRImagePath().isEmpty()) {
				imageUtils.deleteImage(order.getOrderQRImagePath());
			}

			File qrFile = qrCodeGenerator
					.generateQRImage(appUrl + CommonConstants.CUSTOMER_ORDER_URL + order.getOrderQRImagePath());

			String imageUrl = imageUtils.uploadImage(qrFile, "order", order.getId());

			order.setOrderQRImagePath(imageUrl);

			qrFile.delete();
		} catch (Exception e) {
			throw new RuntimeException("Failed to generate QR code for order: " + e.getMessage(), e);
		}
	}

	private OrderDTO resolveImagePath(Order order) {
		OrderDTO dto = new OrderDTO(order);
		dto.setOrderQRImagePath(imageUtils.getImageUrl(dto.getOrderQRImagePath()));
		dto.setPaymentScreenShotPath(imageUtils.getImageUrl(dto.getPaymentScreenShotPath()));
		if (CommonValidators.validList(dto.getOrderItems())) {
			dto.getOrderItems().forEach(item -> {
				item.setItemImage(imageUtils.getImageUrl(item.getItemImage()));
			});
		}
		return dto;
	}
}