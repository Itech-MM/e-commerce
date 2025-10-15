package org.flexitech.projects.ecommerce.dto.brand;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.brand.Brand;
import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BrandDTO extends CommonDTO {
	private String name;
	private String nameMM;
	private String logoImage;
	private String description;
	private MultipartFile logoImageFile;
	private Integer status;
	private String statusDesc;
	
	public BrandDTO(Brand b) {
		this.name = b.getName();
		this.nameMM = b.getNameMM();
		this.logoImage = b.getLogoImage();
		this.description = b.getDescription();
		this.status = b.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);
		
		setFields(b);
	}
}
