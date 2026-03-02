package org.flexitech.projects.ecommerce.dto.product_category;

import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.product_category.ProductCategory;
import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductCategoryDTO extends CommonDTO{
	private String name;
	private String nameMm;
	private String description;
	private String iconImage;
	private Integer status;
	private String statusDesc;
	private Integer sequence;
	private Integer popularStatus;
	private Boolean isPopular;
	private Long parentId;
	private List<ProductCategoryDTO> subCategories = new ArrayList<ProductCategoryDTO>();
	
	private Long sizeTemplateId;
	
	private MultipartFile iconImageFile;
	
	public ProductCategoryDTO(ProductCategory pc) {
		super(pc);
		this.name = pc.getName();
		this.nameMm = pc.getNameMm();
		this.description = pc.getDescription();
		this.iconImage = pc.getIconImage();
		this.status = pc.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
		this.sequence = pc.getSequence();
		this.popularStatus = pc.getPopularStatus();
		this.isPopular = ActiveStatus.ACTIVE.getCode().equals(popularStatus);
		if(CommonValidators.isValidObject(pc.getParent())) {
			this.parentId = pc.getParent().getId();
		}
		if(CommonValidators.isValidObject(pc.getSizeTemplate())) {
			this.sizeTemplateId = pc.getSizeTemplate().getId();
		}
	}
}
