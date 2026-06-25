package org.flexitech.projects.ecommerce.dto.product;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.enums.OperationType;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;
import org.flexitech.projects.ecommerce.dto.product_type.ProductTypeDTO;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO extends CommonDTO {

	@NotBlank
    private String name;
	@NotBlank
    private String nameMm;
	@NotBlank
    private String code;
	@NotNull
    private BigDecimal price;
    private String priceDesc;
    private String productImage;
    @NotNull
    @Min(1)
    private Integer sequence;
    private Integer status;
    private String description;
    private String specification;

    private String branchCode;

    private BrandDTO brand;
    private ProductTypeDTO productType;
    private ProductCategoryDTO productCategory;
	/* private ColorTemplateDTO colorTemplate; */
	/* private SizeTemplateDTO sizeTemplate; */
    
    private MultipartFile productImageFile;
    
    private OperationType operationType;

    private Long sourceId;
    
    private boolean fav;
    
    private Long itemCount;
    
    public ProductDTO(Product p) {
        super(p);

        this.name = p.getName();
        this.nameMm = p.getNameMm();
        this.code = p.getCode();
        this.price = p.getPrice();
        this.priceDesc = CommonUtils.formatNumber(price);
        this.productImage = p.getProductImage();
        this.sequence = p.getSequence();
        this.status = p.getStatus();
        this.description = p.getDescription();
        this.specification = p.getSpecification();
        this.branchCode = p.getBranchCode();

        if (p.getBrand() != null) {
            this.brand = new BrandDTO(p.getBrand());
        }

        if (p.getProductType() != null) {
            this.productType = new ProductTypeDTO(p.getProductType());
        }

        if (p.getProductCategory() != null) {
            this.productCategory = new ProductCategoryDTO(p.getProductCategory());
        }

		/*
		 * if (p.getColorTemplate() != null) { this.colorTemplate = new
		 * ColorTemplateDTO(p.getColorTemplate()); }
		 */

		/*
		 * if (p.getSizeTemplate() != null) { this.sizeTemplate = new
		 * SizeTemplateDTO(p.getSizeTemplate()); }
		 */
    }
}
