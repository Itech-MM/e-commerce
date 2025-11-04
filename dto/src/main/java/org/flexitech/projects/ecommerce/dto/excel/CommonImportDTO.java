package org.flexitech.projects.ecommerce.dto.excel;

import java.util.Map;

import com.alibaba.excel.annotation.ExcelIgnore;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommonImportDTO {
	@ExcelIgnore
    private Integer rowNumber;
	@ExcelIgnore
    private Map<String, String> originalData;
}
