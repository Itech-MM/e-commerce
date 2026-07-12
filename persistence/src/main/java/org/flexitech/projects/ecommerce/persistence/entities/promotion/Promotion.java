package org.flexitech.projects.ecommerce.persistence.entities.promotion;

import java.util.Date;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = TableNames.PROMOTIONS)
public class Promotion extends BasedEntity{

	private String name;
	
	@Column(name = "name_mm")
	private String nameMm;
	
	@Column(name = "short_description")
	private String shortDescription;
	
	@Column(name = "short_description_mm")
	private String shortDescriptionMm;
	
	@Column(name = "long_description", columnDefinition = "TEXT")
	private String longDescription;
	
	@Column(name = "long_description_mm", columnDefinition = "TEXT")
	private String longDescriptionMm;
	
	@Column(name = "promotion_status")
	private Integer promotionStatus;
	
	@Column(name = "start_time")
	private Date startTime;

	@Column(name = "end_time")
	private Date endTime;
	
	@Column(name = "promotion_image")
	private String promotionImage;
	
	@Column(name = "promotion_banner_image")
	private String promotionBannerImage;
	
	private Integer sequence;
	
	@Column(name = "display_at_home")
	private Integer displayAtHome;
	
}
