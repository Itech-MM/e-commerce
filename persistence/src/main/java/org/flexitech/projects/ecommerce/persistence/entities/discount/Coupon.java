package org.flexitech.projects.ecommerce.persistence.entities.discount;

import java.math.BigDecimal;
import java.util.Date;
import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.COUPON_TBL)
public class Coupon extends BasedEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "qr_image")
    private String qrImage;
    
    //enum: 1 = NORMAL, 2 = REFERRAL, 3 = NEW_CUSTOMER
    private Integer type;

    //enum: 1 = FIXED_AMOUNT, 2 = PERCENTAGE
    @Column(name = "discount_type", nullable = false)
    private Integer discountType;

    @Column(name = "discount_value", nullable = false)
    private BigDecimal discountValue;

    @Temporal(TemporalType.DATE)
    @Column(name = "start_date", nullable = false)
    private Date startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "end_date", nullable = false)
    private Date endDate;

    // enum: 1 = ACTIVE, 2 = INACTIVE, 3 = EXPIRED, etc.
    @Column(name = "status", nullable = false)
    private Integer status;

    @Column(name = "max_uses")
    private Integer maxUses;

    @Column(name = "used_count", nullable = false)
    private Integer usedCount = 0;

    @Column(name = "max_uses_by_customer")
    private Integer maxUsesByCustomer;

    @Column(name = "description", length = 500)
    private String description;
    
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer; // target audience

}