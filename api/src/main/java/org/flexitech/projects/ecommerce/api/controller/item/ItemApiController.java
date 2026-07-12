package org.flexitech.projects.ecommerce.api.controller.item;

import java.util.List;

import org.flexitech.projects.ecommerce.api.response.BaseResponse;
import org.flexitech.projects.ecommerce.api.response.item.ItemResponse;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemSearchDTO;
import org.flexitech.projects.ecommerce.services.item.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/item")
public class ItemApiController {
	@Autowired
	private ItemService itemService;
	
	@GetMapping("/item-list")
	public ResponseEntity<BaseResponse<SearchResultDTO<ItemResponse>>> getItemList(
	        @RequestParam(required = false) Integer pageNo,
	        @RequestParam(required = false) Integer limit
	) {

	    BaseResponse<SearchResultDTO<ItemResponse>> response = new BaseResponse<>();

	    try {

	        // Build search DTO
	        ItemSearchDTO searchDTO = new ItemSearchDTO();
	        searchDTO.setPageNo(pageNo);
	        searchDTO.setLimit(limit);

	        // Call existing search method
	        SearchResultDTO<ItemDTO> result = itemService.searchItems(searchDTO, false);

	        // Convert DTO → Response
	        List<ItemResponse> itemResponses = result.getResults()
	                .stream()
	                .map(dto -> new ItemResponse().copyFormDTO(dto))
	                .toList();

	        // Build final result
	        SearchResultDTO<ItemResponse> finalResult = new SearchResultDTO<>();
	        finalResult.setPageNo(result.getPageNo());
	        finalResult.setLimit(result.getLimit());
	        finalResult.setTotalRecords(result.getTotalRecords());
	        finalResult.setTotalPage(result.getTotalPage());
	        finalResult.setPageCount(result.getPageCount());
	        finalResult.setHasNextPage(result.getHasNextPage());
	        finalResult.setResults(itemResponses);

	        response.setSuccess(true);
	        response.setStatusCode(1);
	        response.setData(finalResult);

	        return ResponseEntity.ok(response);

	    } catch (Exception e) {

	        e.printStackTrace();

	        response.setSuccess(false);
	        response.setStatusCode(-1);
	        response.setMessage(e.getMessage());

	        return ResponseEntity.internalServerError().body(response);
	    }
	}
	
}
