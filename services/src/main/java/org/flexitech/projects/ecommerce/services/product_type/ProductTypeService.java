package org.flexitech.projects.ecommerce.services.product_type;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.product_type.ProductTypeDTO;


public interface ProductTypeService {
	ProductTypeDTO manageProductType(ProductTypeDTO dto) throws Exception;

	ProductTypeDTO getProductTypeById(Long id) throws Exception;

	List<ProductTypeDTO> getProductTypesByStatus(Integer status) throws Exception;

	boolean deleteProductType(Long id) throws Exception;
}
