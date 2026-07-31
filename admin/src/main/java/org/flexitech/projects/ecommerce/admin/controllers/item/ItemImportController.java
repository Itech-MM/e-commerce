package org.flexitech.projects.ecommerce.admin.controllers.item;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.FileValidationResult;
import org.flexitech.projects.ecommerce.commons.ImportStatistics;
import org.flexitech.projects.ecommerce.commons.MenuCodeConstants;
import org.flexitech.projects.ecommerce.commons.enums.ImportStatus;
import org.flexitech.projects.ecommerce.commons.excel.ExcelImportResult;
import org.flexitech.projects.ecommerce.commons.excel.ImportError;
import org.flexitech.projects.ecommerce.dto.item.ItemImportDTO;
import org.flexitech.projects.ecommerce.services.excel.item.ItemImportService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.alibaba.excel.EasyExcel;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/products/item-import")
@Slf4j
public class ItemImportController {

	private final ItemImportService itemImportService;
	private final ResourceLoader resourceLoader;
	
	@Value("${file.export.path}")
	private String exportPath;

	public ItemImportController(ItemImportService itemImportService, ResourceLoader resourceLoader) {
		this.itemImportService = itemImportService;
		this.resourceLoader = resourceLoader;
	}

	/**
	 * Display the data import page
	 */
	@SuppressWarnings("unchecked")
	@GetMapping
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"')")
	public String showImportPage(Model model, HttpServletRequest request) {
		model.addAttribute("pageTitle", "Product Data Import");
		model.addAttribute("importTypes", List.of("ITEMS", "PRODUCTS", "CATEGORIES"));
		model.addAttribute("maxFileSize", "10MB");
		model.addAttribute("supportedFormats", List.of(".xlsx", ".xls", ".zip"));
		ExcelImportResult<ItemImportDTO> importResult = new ExcelImportResult<ItemImportDTO>();

		if (model.containsAttribute("importResult")) {
			importResult = (ExcelImportResult<ItemImportDTO>) model.getAttribute("importResult");
		}

		model.addAttribute("importResult", importResult);

		return "pages/product/item-import";
	}

	/**
	 * Handle item import with Excel and ZIP files
	 */
	@PostMapping
	@PreAuthorize("@menuSecurity.hasMenuEdit('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"')")
	public String importItems(@RequestParam("excelFile") MultipartFile excelFile,
			@RequestParam(value = "imageZipFile", required = false) MultipartFile imageZipFile, RedirectAttributes redirectAttributes) {

		try {
			// Validate file types
			if (!isExcelFile(excelFile)) {
				redirectAttributes.addFlashAttribute("errorMsg", "Please upload a valid Excel file (.xlsx or .xls)");
				return "redirect:/products/item-import";
			}

			if ((imageZipFile != null && !imageZipFile.isEmpty()) && !isZipFile(imageZipFile)) {
				redirectAttributes.addFlashAttribute("errorMsg", "Please upload a valid ZIP file containing images");
				return "redirect:/products/item-import";
			}

			// Validate file sizes
			if (excelFile.getSize() > 10 * 1024 * 1024) { // 10MB
				redirectAttributes.addFlashAttribute("errorMsg", "Excel file size must be less than 10MB");
				return "redirect:/products/item-import";
			}

			if ((imageZipFile != null && !imageZipFile.isEmpty()) && imageZipFile.getSize() > 50 * 1024 * 1024) { // 50MB
				redirectAttributes.addFlashAttribute("errorMsg", "ZIP file size must be less than 50MB");
				return "redirect:/products/item-import";
			}

			ExcelImportResult<ItemImportDTO> result = itemImportService.importItem(excelFile, imageZipFile);

			redirectAttributes.addFlashAttribute("importResult", result);

			if (result.getStatus() == ImportStatus.SUCCESS) {
				redirectAttributes.addFlashAttribute("successMsg",
						String.format("Successfully imported %d items", result.getSuccessCount()));
			} else if (result.getStatus() == ImportStatus.PARTIAL_SUCCESS) {
				redirectAttributes.addFlashAttribute("warningMsg", String.format(
						"Partially imported: %d success, %d errors", result.getSuccessCount(), result.getErrorCount()));
			} else {
				redirectAttributes.addFlashAttribute("errorMsg",
						String.format("Import failed: %s", result.getMessage()));
			}

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMsg", "Import failed: " + e.getMessage());
		}

		return "redirect:/products/item-import";
	}

	/**
	 * Download import template
	 */
	@GetMapping("/download-template")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"')")
	public void downloadTemplate(HttpServletResponse response) {
		try {
			itemImportService.downloadTemplate(response);
		} catch (Exception e) {
			throw new RuntimeException("Template download failed", e);
		}
	}

	/**
	 * Download error report
	 * @throws IOException 
	 */
	@PostMapping("/download-error-report")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"')")
	public void downloadErrorReport(@RequestBody List<ImportError> errors, HttpServletResponse response) {
	    ByteArrayOutputStream baos = new ByteArrayOutputStream();
	    try {
	        // Write Excel directly to ByteArrayOutputStream
	        EasyExcel.write(baos, ImportError.class)
	                .sheet("Error Report")
	                .doWrite(errors);

	        String fileName = "error_report_" + System.currentTimeMillis() + ".xlsx";

	        // ✅ CORRECT Content-Type for Excel
	        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
	        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
	        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
	        response.setHeader("Pragma", "no-cache");
	        response.setHeader("Expires", "0");
	        response.setContentLength(baos.size());

	        baos.writeTo(response.getOutputStream());
	        response.flushBuffer();

	    } catch (Exception e) {
	        log.error("Error on excel export error report: {}", ExceptionUtils.getStackTrace(e));
	        throw new RuntimeException("Error report download failed", e);
	    }
	}



	/**
	 * Get sample files for download
	 */
	@GetMapping("/download-sample/{type}")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"')")
	public ResponseEntity<Resource> downloadSampleFile(@PathVariable String type) {
		try {
			String fileName;
			String resourcePath;

			switch (type.toUpperCase()) {
			case "EXCEL":
				fileName = "item_import_sample.xlsx";
				resourcePath = "classpath:samples/item_import_sample.xlsx";
				break;
			case "ZIP":
				fileName = "image_samples.zip";
				resourcePath = "classpath:samples/image_samples.zip";
				break;
			case "GUIDE":
				fileName = "import_guide.pdf";
				resourcePath = "classpath:samples/import_guide.pdf";
				break;
			default:
				return ResponseEntity.notFound().build();
			}

			Resource resource = resourceLoader.getResource(resourcePath);

			if (!resource.exists()) {
				return ResponseEntity.notFound().build();
			}

			String contentType = determineContentType(fileName);

			return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType))
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
					.body(resource);

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	/**
	 * Get import statistics (for AJAX calls)
	 */
	@GetMapping("/statistics")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"')")
	@ResponseBody
	public ImportStatistics getImportStatistics() {
		// TODO: Implement actual statistics from database
		return new ImportStatistics(1500, 45, 98.5, "2024-01-01");
	}

	@PostMapping("/validate-files")
	@PreAuthorize("@menuSecurity.hasMenuAccess('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"') or @menuSecurity.hasMenuView('"+MenuCodeConstants.MENU_PRODUCT_ITEM_IMPORT+"')")
	@ResponseBody
	public FileValidationResult validateFiles(@RequestParam("excelFile") MultipartFile excelFile,
			@RequestParam(value = "imageZipFile", required = false) MultipartFile imageZipFile) {

		FileValidationResult result = new FileValidationResult();

		try {
			// Validate Excel file
			if (excelFile.isEmpty()) {
				result.getErrors().add("Excel file is required");
			} else if (!isExcelFile(excelFile)) {
				result.getErrors().add("Please upload a valid Excel file (.xlsx or .xls)");
			} else if (excelFile.getSize() > 10 * 1024 * 1024) {
				result.getErrors().add("Excel file size must be less than 10MB");
			}

			if (imageZipFile != null)
				// Validate ZIP file
				if (!imageZipFile.isEmpty() && !isZipFile(imageZipFile)) {
					result.getErrors().add("Please upload a valid ZIP file");
				} else if (!imageZipFile.isEmpty() && imageZipFile.getSize() > 50 * 1024 * 1024) {
					result.getErrors().add("ZIP file size must be less than 50MB");
				}

			result.setValid(result.getErrors().isEmpty());

		} catch (Exception e) {
			result.getErrors().add("Validation error: " + e.getMessage());
			result.setValid(false);
		}

		return result;
	}

	// Helper methods
	private boolean isExcelFile(MultipartFile file) {
		String fileName = file.getOriginalFilename();
		String contentType = file.getContentType();

		return (fileName != null
				&& (fileName.toLowerCase().endsWith(".xlsx") || fileName.toLowerCase().endsWith(".xls")))
				|| (contentType != null
						&& (contentType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
								|| contentType.equals("application/vnd.ms-excel")));
	}

	private boolean isZipFile(MultipartFile file) {
		String fileName = file.getOriginalFilename();
		String contentType = file.getContentType();

		return (fileName != null && fileName.toLowerCase().endsWith(".zip"))
				|| (contentType != null && contentType.equals("application/zip"));
	}

	private String determineContentType(String fileName) {
		try {
			return Files.probeContentType(java.nio.file.Paths.get(fileName));
		} catch (IOException e) {
			// Fallback content types
			if (fileName.endsWith(".xlsx")) {
				return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
			} else if (fileName.endsWith(".zip")) {
				return "application/zip";
			} else if (fileName.endsWith(".pdf")) {
				return "application/pdf";
			} else {
				return "application/octet-stream";
			}
		}
	}

}