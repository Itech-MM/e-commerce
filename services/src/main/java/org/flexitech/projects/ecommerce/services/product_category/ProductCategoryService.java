package org.flexitech.projects.ecommerce.services.product_category;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.product_category.ProductCategoryDTO;

public interface ProductCategoryService {
	ProductCategoryDTO manageProductCategory(ProductCategoryDTO dto) throws Exception;
	List<ProductCategoryDTO> getAllParentCategories(Integer status) throws Exception;
	ProductCategoryDTO getProductCategoryById(Long id) throws Exception;
	List<ProductCategoryDTO> getSubCategoriesByParentId(Long parentId) throws Exception;
	
	boolean deteleteProductCategory(Long id) throws Exception;
	
	public List<ProductCategoryDTO> getCategoryTree(Integer status);
	public void updateCategoryStatus(Long id, Integer status);
	
	public List<ProductCategoryDTO> getPopularCategories();
	
}
