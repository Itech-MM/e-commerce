package org.flexitech.projects.ecommerce.api.controller.brand;

import java.util.List;

import org.flexitech.projects.ecommerce.api.requests.BrandRequest;
import org.flexitech.projects.ecommerce.api.response.BaseResponse;
import org.flexitech.projects.ecommerce.api.response.BrandResponse;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.flexitech.projects.ecommerce.services.brand.BrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/brand")
public class BrandApiController {
	@Autowired
	private BrandService brandService;

	@GetMapping("/brand-list")
	public ResponseEntity<BaseResponse<?>> getBrandList() {
		BaseResponse<List<BrandResponse>> response = new BaseResponse<>();

		try {
			response.setSuccess(true);
			response.setStatusCode(1);
			response.setData(brandService.getBrandsByStatus(ActiveStatus.ACTIVE.getCode()).stream()
					.map(t -> new BrandResponse().copyFormDTO(t)).toList());

			return ResponseEntity.ok().body(response);
		} catch (Exception e) {
			response.setSuccess(false);
			response.setStatusCode(-1);
			return ResponseEntity.internalServerError().body(response);
		}
	}

	@PostMapping("/create")
	public ResponseEntity<BaseResponse<?>> createBrand(@RequestBody BrandRequest request) {
		BaseResponse<BrandResponse> response = new BaseResponse<BrandResponse>();
		try {
			BrandDTO saved = brandService.manageBrand(request.convertToDTO());

			response.setData(new BrandResponse().copyFormDTO(saved));
			response.setStatusCode(1);
			response.setSuccess(true);
			response.setMessage("Create brand success!");
		} catch (Exception e) {
			response.setStatusCode(-1);
			response.setSuccess(false);
			response.setMessage(e.getMessage());
			return ResponseEntity.internalServerError().body(response);
		}

		return ResponseEntity.ok(response);
	}

	@PutMapping("/brand/{id}")
	public ResponseEntity<BaseResponse<?>> updateBrand(@PathVariable("id") Long id, @RequestBody BrandRequest request) {

		BaseResponse<BrandResponse> response = new BaseResponse<>();

		try {
			// 1. Fetch existing brand by ID
			BrandDTO existingBrand = brandService.getBrandById(id);
			if (existingBrand == null) {
				response.setStatusCode(-1);
				response.setSuccess(false);
				response.setMessage("Brand not found with ID: " + id);
				return ResponseEntity.internalServerError().body(response);
			}

			// 2. Update entity fields from request
			existingBrand.setName(request.getName());
			existingBrand.setNameMM(request.getNameMM());
			existingBrand.setLogoImage(request.getLogoImage());
			existingBrand.setDescription(request.getDescription());
			existingBrand.setLogoImageFile(request.getLogoImageFile());
			existingBrand.setStatus(request.getStatus());

			existingBrand.setStatusDesc(request.getStatusDesc());

			// 3. Save updated brand via service
			BrandDTO updatedBrand = brandService.manageBrand(existingBrand);

			// 4. Convert to response DTO
			response.setData(new BrandResponse().copyFormDTO(updatedBrand));
			response.setStatusCode(1);
			response.setSuccess(true);
			response.setMessage("Brand updated successfully!");

			return ResponseEntity.ok(response);

		} catch (Exception e) {
			response.setStatusCode(-1);
			response.setSuccess(false);
			response.setMessage("Error updating brand: " + e.getMessage());
			return ResponseEntity.internalServerError().body(response);
		}
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<BaseResponse<?>> deleteBrand(@PathVariable("id") Long id) {
		BaseResponse<Long> response = new BaseResponse<Long>();
		try {
			this.brandService.deleteBrand(id);
			response.setStatusCode(1);
			response.setSuccess(true);
			response.setMessage("Delete product success!");
			response.setData(id);
		} catch (Exception e) {
			response.setStatusCode(-1);
			response.setSuccess(false);
			response.setMessage(e.getMessage());
			return ResponseEntity.internalServerError().body(response);
		}
		return ResponseEntity.ok(response);
	}

}
