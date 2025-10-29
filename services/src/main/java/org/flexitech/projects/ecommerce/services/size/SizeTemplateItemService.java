package org.flexitech.projects.ecommerce.services.size;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.size.SizeTemplateItemDTO;

public interface SizeTemplateItemService {

	SizeTemplateItemDTO manageSizeTemplateItem(SizeTemplateItemDTO dto);

	SizeTemplateItemDTO getSizeTemplateItemById(Long id) throws Exception;

	List<SizeTemplateItemDTO> getAllSizeTemplateItemByTemplateAndStatus(Long templateId, Integer status);

	void deleteSizeTemplateItem(Long id) throws Exception;

}
