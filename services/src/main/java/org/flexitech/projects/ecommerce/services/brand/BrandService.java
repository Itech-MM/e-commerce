package org.flexitech.projects.ecommerce.services.brand;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;

public interface BrandService {
	BrandDTO manageBrand(BrandDTO dto) throws Exception;

	BrandDTO getBrandById(Long id) throws Exception;

	List<BrandDTO> getBrandsByStatus(Integer status) throws Exception;

	boolean deleteBrand(Long id) throws Exception;
}
