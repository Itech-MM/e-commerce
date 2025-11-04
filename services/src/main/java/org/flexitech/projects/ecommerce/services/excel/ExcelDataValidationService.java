package org.flexitech.projects.ecommerce.services.excel;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.flexitech.projects.ecommerce.commons.excel.ImportError;
import org.flexitech.projects.ecommerce.dto.excel.CommonImportDTO;
import org.springframework.stereotype.Service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ExcelDataValidationService<T extends CommonImportDTO> {
	private final Validator validator;

	public ExcelDataValidationService(Validator validator) {
		this.validator = validator;
	}

	public List<ImportError> validate(T data) {
		List<ImportError> errors = new ArrayList<>();

		Set<ConstraintViolation<T>> violations = validator.validate(data);
		for (ConstraintViolation<T> violation : violations) {
			errors.add(new ImportError(data.getRowNumber(), getFieldName(violation.getPropertyPath().toString()),
					getFieldValue(data, violation.getPropertyPath().toString()), violation.getMessage()));
		}
		return errors;
	}

	private String getFieldName(String propertyPath) {
		return propertyPath.contains(".") ? propertyPath.substring(propertyPath.lastIndexOf('.') + 1) : propertyPath;
	}

	private String getFieldValue(T data, String propertyPath) {
		try {
			String fieldName = getFieldName(propertyPath);
			Field field = data.getClass().getDeclaredField(fieldName);
			field.setAccessible(true);
			Object value = field.get(data);
			return value != null ? value.toString() : "";
		} catch (Exception e) {
			return "";
		}
	}
}
