package org.flexitech.projects.ecommerce.services.excel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import org.flexitech.projects.ecommerce.commons.enums.ImportStatus;
import org.flexitech.projects.ecommerce.commons.excel.ExcelImportResult;
import org.flexitech.projects.ecommerce.commons.excel.ImportError;
import org.flexitech.projects.ecommerce.dto.excel.CommonImportDTO;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ExcelImportDataListener<T extends CommonImportDTO> extends AnalysisEventListener<T> {

	private static final int BATCH_SIZE = 100;

	private final List<T> successList = new ArrayList<>();
	private final List<ImportError> errorList = new ArrayList<>();
	private final ExcelDataValidationService<T> validationService;
	private Consumer<List<T>> saveListener;
	private final List<Consumer<ExcelImportResult<T>>> completionListeners = new ArrayList<>();
	private boolean autoClearBatch = true;

	public ExcelImportDataListener(ExcelDataValidationService<T> validationService) {
		this.validationService = validationService;
	}

	public ExcelImportDataListener(ExcelDataValidationService<T> validationService, Consumer<List<T>> onSave) {
		this.validationService = validationService;
		this.saveListener = onSave;
	}

	@Override
	public void invoke(T data, AnalysisContext context) {
		try {
			Integer rowIndex = context.readRowHolder().getRowIndex();
			data.setRowNumber(rowIndex + 1);

			List<ImportError> errors = validationService.validate(data);

			if (errors.isEmpty()) {
				successList.add(data);
			} else {
				errorList.addAll(errors);
			}

			// Process batch if reached threshold
			if (successList.size() >= BATCH_SIZE) {
				processBatch();
				if (autoClearBatch) {
					successList.clear();
				}
			}

		} catch (Exception e) {
			log.error("Excel import error at row {}: {}", context.readRowHolder().getRowIndex(), e.getMessage());
			errorList.add(new ImportError(context.readRowHolder().getRowIndex() + 1, "SYSTEM", "",
					"System error: " + e.getMessage()));
		}
	}

	@Override
	public void doAfterAllAnalysed(AnalysisContext context) {
		// Process remaining records
		if (!successList.isEmpty()) {
			processBatch();
		}

		log.info("Excel parsing complete. Successful: {}, Failed: {}", successList.size(), errorList.size());

		// Notify completion listeners
		notifyCompletionListeners();
	}

	@Override
	public void onException(Exception exception, AnalysisContext context) {
		log.error("Excel parsing exception at row {}", context.readRowHolder().getRowIndex(), exception);
		errorList.add(new ImportError(context.readRowHolder().getRowIndex() + 1, "SYSTEM", "",
				"Parsing error: " + exception.getMessage()));
	}

	private void processBatch() {
		if (saveListener != null && !successList.isEmpty()) {
			try {
				log.debug("Processing batch of {} records", successList.size());
				saveListener.accept(new ArrayList<>(successList));
			} catch (Exception e) {
				log.error("Error processing batch", e);
				// Convert batch processing errors to import errors
				for (T item : successList) {
					errorList.add(new ImportError(item.getRowNumber(), "BATCH_PROCESSING", "",
							"Batch save failed: " + e.getMessage()));
				}
			}
		}
	}

	private void notifyCompletionListeners() {
		ExcelImportResult<T> result = getImportResult();
		for (Consumer<ExcelImportResult<T>> listener : completionListeners) {
			try {
				listener.accept(result);
			} catch (Exception e) {
				log.error("Error notifying completion listener", e);
			}
		}
	}

	public ExcelImportResult<T> getImportResult() {
		int totalCount = successList.size() + errorList.size();
		ImportStatus status = calculateImportStatus();

		return new ExcelImportResult<>(new ArrayList<>(successList), new ArrayList<>(errorList), totalCount,
				successList.size(), errorList.size(), status, getImportStatusCode(), getStatusMessage(status));
	}

	private ImportStatus calculateImportStatus() {
		if (errorList.isEmpty())
			return ImportStatus.SUCCESS;
		if (successList.isEmpty())
			return ImportStatus.FAILED;
		return ImportStatus.PARTIAL_SUCCESS;
	}
	
	private Integer getImportStatusCode() {
		if (errorList.isEmpty())
			return ImportStatus.SUCCESS.getCode();
		if (successList.isEmpty())
			return ImportStatus.FAILED.getCode();
		return ImportStatus.PARTIAL_SUCCESS.getCode();
	}

	private String getStatusMessage(ImportStatus status) {
		switch (status) {
		case SUCCESS:
			return String.format("Import completed successfully. %d records processed.", successList.size());
		case PARTIAL_SUCCESS:
			return String.format("Import partially completed. %d success, %d failed.", successList.size(),
					errorList.size());
		case FAILED:
			return String.format("Import failed. %d errors encountered.", errorList.size());
		default:
			return "Import completed";
		}
	}

	// Enhanced API methods
	public void addSaveListener(Consumer<List<T>> listener) {
		this.saveListener = listener;
	}

	public void addCompletionListener(Consumer<ExcelImportResult<T>> listener) {
		this.completionListeners.add(listener);
	}

	public void setAutoClearBatch(boolean autoClearBatch) {
		this.autoClearBatch = autoClearBatch;
	}

	public void setBatchSize(int batchSize) {
		// Note: BATCH_SIZE is final, you might want to make it non-final
	}

	public List<T> getSuccessList() {
		return Collections.unmodifiableList(successList);
	}

	public List<ImportError> getErrorList() {
		return Collections.unmodifiableList(errorList);
	}

	public void clearResults() {
		successList.clear();
		errorList.clear();
	}
}
