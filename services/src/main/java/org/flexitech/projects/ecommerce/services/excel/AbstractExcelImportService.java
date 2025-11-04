package org.flexitech.projects.ecommerce.services.excel;

import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import org.apache.poi.ss.formula.functions.T;
import org.flexitech.projects.ecommerce.commons.enums.ImportStatus;
import org.flexitech.projects.ecommerce.commons.excel.ExcelImportResult;
import org.flexitech.projects.ecommerce.commons.excel.ImportError;
import org.flexitech.projects.ecommerce.dto.excel.CommonImportDTO;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.excel.EasyExcel;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("hiding")
@Slf4j
public abstract class AbstractExcelImportService<T extends CommonImportDTO> 
        implements ExcelImportService<T> {
    
    protected final ExcelDataValidationService<T> validationService;
    protected final Class<T> dtoClass;
    
    protected AbstractExcelImportService(ExcelDataValidationService<T> validationService, 
                                       Class<T> dtoClass) {
        this.validationService = validationService;
        this.dtoClass = dtoClass;
    }
    
    @Override
    public ExcelImportResult<T> importData(MultipartFile file) {
        return importData(file, null);
    }
    
    @Override
    public ExcelImportResult<T> importData(MultipartFile file, Consumer<List<T>> saveListener) {
        try {
            ExcelImportDataListener<T> listener = new ExcelImportDataListener<>(validationService);
            
            if (saveListener != null) {
                listener.addSaveListener(saveListener);
            }
            
            // Add completion listener for post-processing
            listener.addCompletionListener(this::onImportComplete);
            
            EasyExcel.read(file.getInputStream(), dtoClass, listener)
                    .sheet()
                    .headRowNumber(1)
                    .doRead();
            
            return listener.getImportResult();
            
        } catch (IOException e) {
            log.error("Error reading Excel file: {}", e.getMessage());
            return createErrorResult("Error reading file: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during import: {}", e.getMessage());
            return createErrorResult("Import failed: " + e.getMessage());
        }
    }
    
    protected void onImportComplete(ExcelImportResult<T> result) {
        log.info("Import completed with status: {}", result.getStatus());
    }
    
    protected ExcelImportResult<T> createErrorResult(String message) {
        return new ExcelImportResult<>(
            Collections.emptyList(),
            Collections.emptyList(),
            0, 0, 0,
            ImportStatus.FAILED,
            ImportStatus.FAILED.getCode(),
            message
        );
    }
    
    @Override
    public void exportErrorReport(List<ImportError> errors, HttpServletResponse response) {
        try {
            String fileName = String.format("error_report_%s.xlsx", 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));
            
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", 
                "attachment; filename=" + URLEncoder.encode(fileName, "UTF-8"));
            
            EasyExcel.write(response.getOutputStream(), ImportError.class)
                    .sheet("Error Report")
                    .doWrite(errors);
                    
        } catch (Exception e) {
            throw new RuntimeException("Failed to export error report", e);
        }
    }
}