package org.flexitech.projects.ecommerce.services.size;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.size.SizeTemplateDTO;

public interface SizeTemplateService {

	SizeTemplateDTO manageSizeTemplate(SizeTemplateDTO dto) throws Exception;
	
	SizeTemplateDTO getSizeTemplateById(Long id) throws Exception;
	
	List<SizeTemplateDTO> getAllSizeTemplateByStatus(Integer status);
	
	void deleteSizeTemplate(Long id) throws Exception;
	
}
