package org.flexitech.projects.ecommerce.api.controller.product;

import java.util.List;

import org.flexitech.projects.ecommerce.api.response.BaseResponse;
import org.flexitech.projects.ecommerce.api.response.product.ProductResponse;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductSearchDTO;
import org.flexitech.projects.ecommerce.services.product.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/product")
public class ProductApiController {

	@Autowired
	private ProductService productService;
	
	@GetMapping("/list")
	public ResponseEntity<BaseResponse<?>> getProductList(
	        @RequestParam(required = false) Integer pageNo,
	        @RequestParam(required = false) Integer limit
	) {

	    BaseResponse<SearchResultDTO<ProductResponse>> response = new BaseResponse<>();

	    try {
	        ProductSearchDTO searchDTO = new ProductSearchDTO();
	        searchDTO.setPageNo(pageNo);
	        searchDTO.setLimit(limit);

	        SearchResultDTO<ProductDTO> result =
	                productService.searchProduct(searchDTO);

	        List<ProductResponse> productResponses =
	                result.getResults()
	                        .stream()
	                        .map(t -> new ProductResponse().copyFormDTO(t))
	                        .toList();

	        SearchResultDTO<ProductResponse> finalResult = new SearchResultDTO<>();
	        finalResult.setResults(productResponses);
	        finalResult.setPageNo(result.getPageNo());
	        finalResult.setLimit(result.getLimit());
	        finalResult.setTotalRecords(result.getTotalRecords());
	        finalResult.setTotalPage(result.getTotalPage());
	        finalResult.setPageCount(result.getPageCount());
	        finalResult.setHasNextPage(result.getHasNextPage());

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
