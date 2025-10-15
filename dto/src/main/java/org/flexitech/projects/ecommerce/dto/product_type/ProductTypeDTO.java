package org.flexitech.projects.ecommerce.dto.product_type;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.product_type.ProductType;
import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductTypeDTO extends CommonDTO {
	private String name;
	private String nameMM;
	private String iconImage;
	private String description;
	private MultipartFile iconImageFile;
	private Integer status;
	private String statusDesc;
	
	public ProductTypeDTO(ProductType b) {
		this.name = b.getName();
		this.nameMM = b.getNameMM();
		this.iconImage = b.getIconImage();
		this.description = b.getDescription();
		this.status = b.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
		
		setFields(b);
	}
}
