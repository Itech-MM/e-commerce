package org.flexitech.projects.ecommerce.services.excel.item;

import org.flexitech.projects.ecommerce.commons.excel.ExcelImportResult;
import org.flexitech.projects.ecommerce.dto.item.ItemImportDTO;
import org.flexitech.projects.ecommerce.services.excel.ExcelImportService;
import org.springframework.web.multipart.MultipartFile;

public interface ItemImportService extends ExcelImportService<ItemImportDTO>{
	ExcelImportResult<ItemImportDTO> importItem(MultipartFile file, MultipartFile imageZipFile);
}
