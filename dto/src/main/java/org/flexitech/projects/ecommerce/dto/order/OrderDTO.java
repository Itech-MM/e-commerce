package org.flexitech.projects.ecommerce.dto.order;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.OrderStatus;
import org.flexitech.projects.ecommerce.commons.enums.PaymentStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.currency.CurrencyDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.delivery_method.DeliveryMethodDTO;
import org.flexitech.projects.ecommerce.dto.payment.PaymentTypeDTO;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.order.Order;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderDTO extends CommonDTO {

	private String orderCodeNumber;
	private String orderQRImagePath;
	private BigDecimal serviceChangerAmount;
	private Integer serviceChargePercent;
	private BigDecimal taxAmount;
	private Integer taxPercent;
	private BigDecimal discountAmount;
	private Integer discountType;
	private Integer discountValue;
	private BigDecimal netAmount;
	private BigDecimal totalAmount;
	private Integer totalQuantity;
	private String deliveryAddress;
	private Integer orderStatus;
	private Integer paymentStatus;
	private String paymentScreenShotPath;
	private String remark;
	private String adminRemark;
	private Date orderDate;
	private Date paidAt;
	private Date refundAt;
	private String invoiceNumber;
	private BigDecimal cashBackAmount;
	private BigDecimal deliveryFee;
	private String couponCode;
	private BigDecimal totalCouponDiscount;

	private String serviceChangerAmountDesc;
	private String taxAmountDesc;
	private String discountAmountDesc;
	private String netAmountDesc;
	private String totalAmountDesc;
	private String cashBackAmountDesc;
	private String deliveryFeeDesc;
	private String totalCouponDiscountDesc;

	private String discountTypeDesc;
	private String orderStatusDesc;
	private String paymentStatusDesc;

	private String orderDateDesc;
	private String paidAtDesc;
	private String refundAtDesc;

	private Long customerId;
	@NotNull
	private Long shopId;
	private Long currencyId;
	private Long stateId;
	private Long cityId;
	private Long deliveryMethodId;
	private Long paymentTypeId;

	private CustomerDTO customer;
	private ShopDTO shop;
	private CurrencyDTO currency;
	private StateDTO state;
	private CityDTO city;
	private DeliveryMethodDTO deliveryMethod;
	private PaymentTypeDTO paymentType;

	private List<OrderItemDTO> orderItems;

	private String[] stepKeys = { "order.step.place_order", "order.step.confirm", "order.step.delivery",
			"order.step.ship", "order.step.finished" };
	private String[] stepIcons = { "fas fa-shopping-bag", "fas fa-check-circle", "fas fa-truck", "fas fa-shipping-fast",
			"fas fa-flag-checkered" };
	
	private String orderStatusPlaceHolder;
	private String orderStatusClass;
	private String orderStatusIconClass;
	
	private MultipartFile paymentScreenShootFile;

	public OrderDTO(Order order) {
		super(order);

		this.orderCodeNumber = order.getOrderCodeNumber();
		this.orderQRImagePath = order.getOrderQRImagePath();
		this.serviceChangerAmount = order.getServiceChargerAmount();
		this.serviceChargePercent = order.getServiceChargePercent();
		this.taxAmount = order.getTaxAmount();
		this.taxPercent = order.getTaxPercent();
		this.discountAmount = order.getDiscountAmount();
		this.discountType = order.getDiscountType();
		this.discountValue = order.getDiscountValue();
		this.netAmount = order.getNetAmount();
		this.totalAmount = order.getTotalAmount();
		this.totalQuantity = order.getTotalQuantity();
		this.deliveryAddress = order.getDeliveryAddress();
		this.orderStatus = order.getOrderStatus();
		this.paymentStatus = order.getPaymentStatus();
		this.paymentScreenShotPath = order.getPaymentScreenShotPath();
		this.remark = order.getRemark();
		this.adminRemark = order.getAdminRemark();
		this.orderDate = order.getOrderDate();
		this.paidAt = order.getPaidAt();
		this.refundAt = order.getRefundAt();
		this.invoiceNumber = order.getInvoiceNumber();
		this.cashBackAmount = order.getCashBackAmount();
		this.deliveryFee = order.getDeliveryFee();
		this.couponCode = order.getCouponCode();
		this.totalCouponDiscount = order.getTotalCouponDiscount();

		this.serviceChangerAmountDesc = CommonUtils.formatNumber(order.getServiceChargerAmount());
		this.taxAmountDesc = CommonUtils.formatNumber(order.getTaxAmount());
		this.discountAmountDesc = CommonUtils.formatNumber(order.getDiscountAmount());
		this.netAmountDesc = CommonUtils.formatNumber(order.getNetAmount());
		this.totalAmountDesc = CommonUtils.formatNumber(order.getTotalAmount());
		this.cashBackAmountDesc = CommonUtils.formatNumber(order.getCashBackAmount());
		this.deliveryFeeDesc = CommonUtils.formatNumber(order.getDeliveryFee());
		this.totalCouponDiscountDesc = CommonUtils.formatNumber(order.getTotalCouponDiscount());

		if (order.getDiscountType() != null) {
			this.discountTypeDesc = order.getDiscountType() == 1 ? "Fixed Amount" : "Percentage";
		}

		this.orderStatusDesc = OrderStatus.getDescByCode(order.getOrderStatus());
		this.paymentStatusDesc = PaymentStatus.getDescByCode(order.getPaymentStatus());

		this.orderDateDesc = DateUtils.dateToString(order.getOrderDate(),
				CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
		this.paidAtDesc = DateUtils.dateToString(order.getPaidAt(),
				CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
		this.refundAtDesc = DateUtils.dateToString(order.getRefundAt(),
				CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);

		if (order.getCustomer() != null) {
			this.customerId = order.getCustomer().getId();
			this.customer = new CustomerDTO(order.getCustomer());
		}
		if (order.getShop() != null) {
			this.shopId = order.getShop().getId();
			this.shop = new ShopDTO(order.getShop());
		}
		if (order.getCurrency() != null) {
			this.currencyId = order.getCurrency().getId();
			this.currency = new CurrencyDTO(order.getCurrency());
		}
		if (order.getState() != null) {
			this.stateId = order.getState().getId();
			this.state = new StateDTO(order.getState());
		}
		if (order.getCity() != null) {
			this.cityId = order.getCity().getId();
			this.city = new CityDTO(order.getCity());
		}
		if (order.getDeliveryMethod() != null) {
			this.deliveryMethodId = order.getDeliveryMethod().getId();
			this.deliveryMethod = new DeliveryMethodDTO(order.getDeliveryMethod());
		}
		if (order.getPaymentType() != null) {
			this.paymentTypeId = order.getPaymentType().getId();
			this.paymentType = new PaymentTypeDTO(order.getPaymentType());
		}
		if (order.getOrderItems() != null) {
			this.orderItems = order.getOrderItems().stream().map(OrderItemDTO::new).collect(Collectors.toList());
		}
		
		if (order.getOrderStatus() != null) {
		    switch (order.getOrderStatus()) {
		        case 2: // Pending
		            this.orderStatusPlaceHolder = stepKeys[0];
		            this.orderStatusIconClass = stepIcons[0];
		            this.orderStatusClass = "bg-warning";
		            break;
		        case 3: // Confirm
		            this.orderStatusPlaceHolder = stepKeys[1];
		            this.orderStatusIconClass = stepIcons[1];
		            this.orderStatusClass = "bg-info";
		            break;
		        case 4: // Delivery
		            this.orderStatusPlaceHolder = stepKeys[2];
		            this.orderStatusIconClass = stepIcons[2];
		            this.orderStatusClass = "bg-secondary";
		            break;
		        case 5: // Ship
		            this.orderStatusPlaceHolder = stepKeys[3];
		            this.orderStatusIconClass = stepIcons[3];
		            this.orderStatusClass = "bg-secondary";
		            break;
		        case 1: // Finished
		            this.orderStatusPlaceHolder = stepKeys[4];
		            this.orderStatusIconClass = stepIcons[4];
		            this.orderStatusClass = "bg-success";
		            break;
		        case 6: // Cancel
		            this.orderStatusPlaceHolder = "order.step.cancelled";
		            this.orderStatusIconClass = "fas fa-ban";
		            this.orderStatusClass = "bg-danger";
		            break;
		        default:
		            this.orderStatusPlaceHolder = "";
		            this.orderStatusIconClass = "";
		            this.orderStatusClass = "bg-secondary";
		    }
		}
	}
}