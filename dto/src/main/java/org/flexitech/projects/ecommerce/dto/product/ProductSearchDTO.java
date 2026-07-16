package org.flexitech.projects.ecommerce.dto.product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.flexitech.projects.ecommerce.dto.CommonSearchDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ProductSearchDTO extends CommonSearchDTO{
	private Long brandId;
	private Long productCategoryId;
	
	private String name;
    private String code;
    private Integer status;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private List<Long> brandIds = new ArrayList<>();
    private Long productTypeId;
    private List<Long> categoryIds = new ArrayList<>();
    private Long excludeId;
    
    private boolean excludeZeroItem;
}
