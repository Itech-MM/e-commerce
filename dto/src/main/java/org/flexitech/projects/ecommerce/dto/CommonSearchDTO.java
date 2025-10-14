package org.flexitech.projects.ecommerce.dto;

import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonConstants;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CommonSearchDTO<T> {
	private Integer pageNo;
	private Integer limit = CommonConstants.ROW_PER_PAGE;
	private Integer totalPage;
	private Integer totalRecords;
	private Integer pageCount;
	private Boolean hasNextPage;
	private List<T> results;
}
