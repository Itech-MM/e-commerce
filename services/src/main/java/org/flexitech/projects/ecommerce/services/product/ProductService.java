package org.flexitech.projects.ecommerce.services.product;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductSearchDTO;
import org.springframework.validation.BindingResult;

public interface ProductService {
	ProductDTO manageProduct(ProductDTO dto) throws Exception;

	ProductDTO getProductById(Long id) throws Exception;

	SearchResultDTO<ProductDTO> searchProduct(ProductSearchDTO searchDTO) throws Exception;

	void deleteProduct(Long id) throws Exception;
	
	void validateProductDTO(ProductDTO productDTO, BindingResult bindingResult);
}
