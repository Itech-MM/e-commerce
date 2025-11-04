package org.flexitech.projects.ecommerce.commons.excel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportError {
	private Integer rowNumber;
    private String field;
    private String value;
    private String errorMessage;
}
