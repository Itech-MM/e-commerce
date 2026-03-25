package org.flexitech.projects.ecommerce.dto.discount;

import java.math.BigDecimal;
import java.util.Date;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.enums.CouponType;
import org.flexitech.projects.ecommerce.commons.enums.DiscountStatus;
import org.flexitech.projects.ecommerce.commons.enums.DiscountType;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.persistence.entities.discount.Coupon;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CouponDTO extends CommonDTO {
	private String name;
	private String code;
	private String qrImage;
	private Integer discountType;
	private String discountTypeDesc;
	private BigDecimal discountValue;
	private String discountValueDesc;
	private Date startDate;
	private String startDateDesc;
	private Date endDate;
	private String endDateDesc;
	private Integer status;
	private String statusDesc;
	private Integer maxUses;
	private Integer usedCount;
	private Integer maxUsesByCustomer;
	private String description;
	
	private Integer type;
	private String typeDesc;
	
	private CustomerDTO customer;
	private Long customerId;

	public CouponDTO(Coupon c) {
		super(c);

		this.name = c.getName();
		this.code = c.getCode();
		this.qrImage = c.getQrImage();

		this.discountType = c.getDiscountType();
		this.discountTypeDesc = DiscountType.getDescByCode(discountType);

		this.discountValue = c.getDiscountValue();
		this.discountValueDesc = CommonUtils.formatNumber(discountValue);

		this.startDate = c.getStartDate();
		this.startDateDesc = DateUtils.dateToString(startDate, CommonConstants.STANDARD_DB_DATE_FORMAT);

		this.endDate = c.getEndDate();
		this.endDateDesc = DateUtils.dateToString(endDate, CommonConstants.STANDARD_DB_DATE_FORMAT);

		this.status = c.getStatus();
		this.statusDesc = DiscountStatus.getDescByCode(status);

		this.maxUses = c.getMaxUses();
		this.usedCount = c.getUsedCount();
		this.maxUsesByCustomer = c.getMaxUsesByCustomer();
		this.description = c.getDescription();
		
		this.type = c.getType();
		this.typeDesc = CouponType.getDescByCode(type);
		
		if(c.getCustomer() != null) {
			this.customer = new CustomerDTO(c.getCustomer());
			this.customerId = c.getCustomer().getId();
		}
	}
}