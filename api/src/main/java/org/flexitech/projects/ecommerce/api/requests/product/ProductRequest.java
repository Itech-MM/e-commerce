package org.flexitech.projects.ecommerce.api.requests.product;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.enums.OperationType;
import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;
import org.flexitech.projects.ecommerce.dto.product_type.ProductTypeDTO;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductRequest {

	@NotBlank(message = "Name cannot be empty!")
	private String name;
	@JsonProperty("name_mm")
	@NotBlank(message = "NameMM cannot be empty!")
	private String nameMm;
	@NotBlank(message = "Code cannot be empty!")
	private String code;
	@NotNull(message = "Price cannot be empty!")
	private BigDecimal price;
	@JsonProperty("price_desc")
	private String priceDesc;
	@JsonProperty("product_image")
	private String productImage;
	@NotNull
	@Min(value = 1, message = "Minimum value is 1.")
	private Integer sequence;
	private Integer status;
	private String description;
	private String specification;
	
	@JsonProperty("branch_code")
	private String branchCode;

	private BrandDTO brand;
	@JsonProperty("product_type")
	private ProductTypeDTO productType;
	@JsonProperty("product_category")
	private ProductCategoryDTO productCategory;
	
	@JsonProperty("product_image_file")
	private MultipartFile productImageFile;

	@JsonProperty("operation_type")
	private OperationType operationType;
	
	@JsonProperty("source_id")
	private Long sourceId;
	
	public ProductDTO convertToDTO() {
		ProductDTO dto = new ProductDTO();
		dto.setName(name);
		dto.setNameMm(nameMm);
		dto.setCode(code);
		dto.setPrice(price);
		dto.setPriceDesc(priceDesc);
		dto.setProductImage(productImage);
		dto.setSequence(sequence);
		dto.setStatus(status);
		dto.setDescription(description);
		dto.setBranchCode(branchCode);
		dto.setProductType(productType);
		dto.setProductCategory(productCategory);
		dto.setProductImageFile(productImageFile);
		dto.setOperationType(operationType);
		dto.setSourceId(sourceId);
		return dto;
	}	
}
