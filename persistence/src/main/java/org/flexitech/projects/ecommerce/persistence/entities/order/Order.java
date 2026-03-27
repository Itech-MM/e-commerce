
package org.flexitech.projects.ecommerce.persistence.entities.order;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.currency.Currency;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.delivery_method.DeliveryMethod;
import org.flexitech.projects.ecommerce.persistence.entities.payment.PaymentType;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data

@EqualsAndHashCode(callSuper = true)

@Entity

@Table(name = TableNames.ORDER_TBL)
public class Order extends BasedEntity {

	@Column(name = "order_code_number")
	private String orderCodeNumber;

	@Column(name = "order_qr_image")
	private String orderQRImagePath;

	@Column(name = "service_charger_amount")
	private BigDecimal serviceChargerAmount;

	@Column(name = "service_charge_percent")
	private Integer serviceChargePercent;

	@Column(name = "tax_amount")
	private BigDecimal taxAmount;

	@Column(name = "tax_percent")
	private Integer taxPercent;

	@Column(name = "discount_amount")
	private BigDecimal discountAmount;

	@Column(name = "discount_type")
	private Integer discountType; // 1 = fixed amount,2=percentage

	@Column(name = "discount_value")
	private Integer discountValue;

	@Column(name = "net_amount")
	private BigDecimal netAmount;

	@Column(name = "total_amount")
	private BigDecimal totalAmount;

	@Column(name = "total_quantity")
	private Integer totalQuantity;

	@Column(name = "delivery_address")
	private String deliveryAddress;

	@Column(name = "order_status")
	private Integer orderStatus; // 1=finished,2=Pending,3=Delivery,4=Ship,5=Cancel

	@Column(name = "payment_status")
	private Integer paymentStatus; // 1=paid,2=unpaid

	@Column(name = "payment_screenshot_path")
	private String paymentScreenShotPath;

	@Column(name = "remark")
	private String remark;

	@Column(name = "admin_remark")
	private String adminRemark;

	@Column(name = "order_date")
	private Date orderDate;

	@Column(name = "paid_at")
	private Date paidAt;

	@Column(name = "refund_at")
	private Date refundAt;

	@Column(name = "invoice_number")
	private String invoiceNumber;

	@Column(name = "cash_back_amount")
	private BigDecimal cashBackAmount;

	@Column(name = "delivery_fee")
	private BigDecimal deliveryFee;

	@Column(name = "coupon_code")
	private String couponCode;

	@Column(name = "total_coupon_discount")
	private BigDecimal totalCouponDiscount;
	
	@Column(name = "rounded_adjustment")
	private BigDecimal roundingAdjustment;

	@ManyToOne

	@JoinColumn(name = "customer_id")
	private Customer customer;

	@ManyToOne

	@JoinColumn(name = "state_id")
	private State state;

	@ManyToOne

	@JoinColumn(name = "city_id")
	private City city;

	@ManyToOne

	@JoinColumn(name = "delivery_method_id")
	private DeliveryMethod deliveryMethod;

	@ManyToOne

	@JoinColumn(name = "payment_type_id")
	private PaymentType paymentType;

	@ManyToOne

	@JoinColumn(name = "shop_id")
	private Shop shop;

	@ManyToOne

	@JoinColumn(name = "currency_id")
	private Currency currency;
	
	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<OrderItem> orderItems;
}
