/*
 * package org.flexitech.projects.ecommerce.persistence.entities.order;
 * 
 * import java.math.BigDecimal; import java.util.Date;
 * 
 * import org.flexitech.projects.ecommerce.commons.TableNames; import
 * org.flexitech.projects.ecommerce.persistence.BasedEntity; import
 * org.flexitech.projects.ecommerce.persistence.entities.city.City; import
 * org.flexitech.projects.ecommerce.persistence.entities.currency.Currency;
 * import
 * org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
 * import org.flexitech.projects.ecommerce.persistence.entities.delivery_method.
 * DeliveryMethod; import
 * org.flexitech.projects.ecommerce.persistence.entities.payment.PaymentType;
 * import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
 * import org.flexitech.projects.ecommerce.persistence.entities.state.State;
 * 
 * import jakarta.persistence.Entity; import jakarta.persistence.JoinColumn;
 * import jakarta.persistence.ManyToOne; import jakarta.persistence.Table;
 * import lombok.Data; import lombok.EqualsAndHashCode;
 * 
 * @Data
 * 
 * @EqualsAndHashCode(callSuper = true)
 * 
 * @Entity
 * 
 * @Table(name = TableNames.ORDER_TBL) public class Order extends BasedEntity {
 * 
 * 
 * private String orderCodeNumber;
 * 
 * private String orderQRImagePath;
 * 
 * private BigDecimal serviceChangerAmount;
 * 
 * private Integer serviceChargePercent;
 * 
 * private BigDecimal taxAmount;
 * 
 * private Integer taxPercent;
 * 
 * private BigDecimal discountAmount;
 * 
 * private Integer discountType; // 1 = fixed amount, 2 = percentage
 * 
 * private Integer discountValue;
 * 
 * private BigDecimal netAmount;
 * 
 * private BigDecimal totalAmount;
 * 
 * private Integer totalQuantity;
 * 
 * private String deliveryAddress;
 * 
 * private Integer orderStatus; // 1=finished, 2=Pending, 3=Delivery, 4=Ship,
 * 5=Cancel
 * 
 * private Integer paymentStatus; // 1=paid, 2=unpaid
 * 
 * private String remark;
 * 
 * private String adminRemark;
 * 
 * private Date orderDate;
 * 
 * private Date paidAt;
 * 
 * private Date refundAt;
 * 
 * private String invoiceNumber;
 * 
 * private BigDecimal cashBackAmount;
 * 
 * private BigDecimal deliveryFee;
 * 
 * @ManyToOne
 * 
 * @JoinColumn(name = "customer_id") private Customer customer;
 * 
 * @ManyToOne
 * 
 * @JoinColumn(name = "state_id") private State state;
 * 
 * @ManyToOne
 * 
 * @JoinColumn(name = "city_id") private City city;
 * 
 * @ManyToOne
 * 
 * @JoinColumn(name = "delivery_method_id") private DeliveryMethod
 * deliveryMethod;
 * 
 * @ManyToOne
 * 
 * @JoinColumn(name = "payment_type_id") private PaymentType paymentType;
 * 
 * @ManyToOne
 * 
 * @JoinColumn(name = "shop_id") private Shop shop;
 * 
 * @ManyToOne
 * 
 * @JoinColumn(name = "currency_id") private Currency currency;
 * 
 * }
 */