package org.flexitech.projects.ecommerce.services.color;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.color.ColorTemplateDTO;

public interface ColorTemplateService {
	ColorTemplateDTO manageColorTemplate(ColorTemplateDTO dto) throws Exception;
	ColorTemplateDTO getColorTemplateById(Long id) throws Exception;
	List<ColorTemplateDTO> getAllByStatus(Integer status);
	boolean deleteColorTemplate(Long id) throws Exception;
	boolean isNameAlreadyExist(String name, Long ignoreId);
	boolean isCodeAlreadyExist(String code, Long ignoreId);
}
