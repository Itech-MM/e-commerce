package org.flexitech.projects.ecommerce.services.excel;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import org.apache.poi.ss.formula.functions.T;
import org.flexitech.projects.ecommerce.commons.excel.ExcelImportResult;
import org.flexitech.projects.ecommerce.commons.excel.ImportError;
import org.flexitech.projects.ecommerce.dto.excel.CommonImportDTO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;

public interface ExcelImportService<T extends CommonImportDTO> {
    
    ExcelImportResult<T> importData(MultipartFile file);
    
    ExcelImportResult<T> importData(MultipartFile file, Consumer<List<T>> saveListener);
    
    Path exportErrorReport(List<ImportError> errors, String path);
    
    void downloadTemplate(HttpServletResponse response);
}