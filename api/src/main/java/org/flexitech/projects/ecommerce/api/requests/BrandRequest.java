package org.flexitech.projects.ecommerce.api.requests;

import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class BrandRequest {
	private String name;
	private String nameMM;
	private String logoImage;
	private String description;
	private MultipartFile logoImageFile;
	private Integer status;
	private String statusDesc;
	public BrandDTO convertToDTO() {
		BrandDTO dto = new BrandDTO();
		dto.setName(name);
		dto.setNameMM(nameMM);
		dto.setLogoImage(logoImage);
		dto.setDescription(description);
		dto.setLogoImageFile(logoImageFile);
		dto.setStatus(status);
		dto.setStatusDesc(statusDesc);
		return dto;
		
	}
}