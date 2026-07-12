package org.flexitech.projects.ecommerce.dto.promotion;

import java.util.Date;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.PromotionStatus;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.promotion.Promotion;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PromotionDTO extends CommonDTO {

	private String name;
	
	private String nameMm;
	
	private String shortDescription;
	
	private String shortDescriptionMm;
	
	private String longDescription;
	
	private String longDescriptionMm;
	
	private Integer promotionStatus;
	
	private String promotionStatusDesc;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;
	
	private String startTimeDesc;

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;

	private String endTimeDesc;
	
	private String promotionImage;
	
	private String promotionBannerImage;
	
	private MultipartFile promotionImageFile;
	
	private MultipartFile promotionBannerImageFile;
	
	private Integer sequence;
	
	private Boolean isDisplayAtHome;
	
	private Long promotionEndTimeMillisecond;
	
	public PromotionDTO(Promotion p) {
		super(p);
		if (p == null) {
			return;
		}
		setFields(p);
	}
	
	private void setFields(Promotion p) {
		this.name = p.getName();
		this.nameMm = p.getNameMm();
		this.shortDescription = p.getShortDescription();
		this.shortDescriptionMm = p.getShortDescriptionMm();
		this.longDescription = p.getLongDescription();
		this.longDescriptionMm = p.getLongDescriptionMm();
		
		this.promotionImage = p.getPromotionImage();
		this.promotionBannerImage = p.getPromotionBannerImage();
		
		this.promotionStatus = p.getPromotionStatus();
		this.promotionStatusDesc = PromotionStatus.getDescByCode(this.promotionStatus);
		
		this.sequence = p.getSequence();
		
		this.isDisplayAtHome = CommonValidators.validInteger(p.getDisplayAtHome())
				 && ActiveStatus.ACTIVE.getCode().equals(p.getDisplayAtHome());
		
		if (p.getStartTime() != null) {
			this.startTime = p.getStartTime();
			this.startTimeDesc = DateUtils.dateToString(p.getStartTime(), CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
		}
		
		if (p.getEndTime() != null) {
			this.endTime = p.getEndTime();
			this.endTimeDesc = DateUtils.dateToString(p.getEndTime(), CommonConstants.STANDARD_12_HOUR_DATE_MINUTE_FORMAT);
			this.promotionEndTimeMillisecond = p.getEndTime().getTime();
		}
	}
}