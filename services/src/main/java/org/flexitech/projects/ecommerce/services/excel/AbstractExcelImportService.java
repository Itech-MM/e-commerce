package org.flexitech.projects.ecommerce.services.excel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.enums.ImportStatus;
import org.flexitech.projects.ecommerce.commons.excel.ExcelImportResult;
import org.flexitech.projects.ecommerce.commons.excel.ImportError;
import org.flexitech.projects.ecommerce.dto.excel.CommonImportDTO;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.excel.EasyExcel;

import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("hiding")
@Slf4j
public abstract class AbstractExcelImportService<T extends CommonImportDTO> implements ExcelImportService<T> {

	protected final ExcelDataValidationService<T> validationService;
	protected final Class<T> dtoClass;

	protected AbstractExcelImportService(ExcelDataValidationService<T> validationService, Class<T> dtoClass) {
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

			EasyExcel.read(file.getInputStream(), dtoClass, listener).sheet().headRowNumber(1).doRead();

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
		return new ExcelImportResult<>(Collections.emptyList(), Collections.emptyList(), 0, 0, 0, ImportStatus.FAILED,
				ImportStatus.FAILED.getCode(), message);
	}

	@Override
	public Path exportErrorReport(List<ImportError> errors, String exportPath) {
		try {
	        Files.createDirectories(Paths.get(exportPath));

	        String fileName = "error_report_" + System.currentTimeMillis() + ".xlsx";
	        Path filePath = Paths.get(exportPath, fileName);

	        EasyExcel.write(filePath.toFile(), ImportError.class)
	                .sheet("Error Report")
	                .doWrite(errors);

	        return filePath;

	    } catch (Exception e) {
	        log.error("Error on export error report: {}", ExceptionUtils.getStackTrace(e));
	        throw new RuntimeException("Error exporting error report", e);
	    }
	}

}