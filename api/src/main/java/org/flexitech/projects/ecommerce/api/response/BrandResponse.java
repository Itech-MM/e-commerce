package org.flexitech.projects.ecommerce.api.response;

import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class BrandResponse {
	private Long id;
	private String name;

	@JsonProperty("name_mm")
	private String nameMM;

	@JsonProperty("logo_image")
	private String logoImage;

	private String description;

	@JsonProperty("logo_image_file")
	private MultipartFile logoImageFile;

	private Integer status;

	@JsonProperty("status_desc")
	private String statusDesc;
	
	public BrandResponse copyFormDTO(BrandDTO dto) {
		id = dto.getId();
		name=dto.getName();
		nameMM=dto.getNameMM();
		logoImage=dto.getLogoImage();
		description=dto.getDescription();
		logoImageFile=dto.getLogoImageFile();
		status = dto.getStatus();
		statusDesc = dto.getStatusDesc();
		return this;
	}
}
