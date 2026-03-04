package org.flexitech.projects.ecommerce.services.product;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.OperationType;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductDTO;
import org.flexitech.projects.ecommerce.dto.product.ProductSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.brand.Brand;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.entities.product_category.ProductCategory;
import org.flexitech.projects.ecommerce.persistence.entities.product_type.ProductType;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.brand.BrandRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product.ProductRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product_category.ProductCategoryRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product_type.ProductTypeRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.auth.CustomerAuthenticationService;
import org.flexitech.projects.ecommerce.services.fav.FavouriteService;
import org.flexitech.projects.ecommerce.services.specifications.product.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;
	private final AuthenticationService authenticationService;
	private final CustomerAuthenticationService customerAuthenticationService;
	private final ImageUtils imageUtils;
	private final BrandRepository brandRepository;
	private final ProductTypeRepository productTypeRepository;
	private final ProductCategoryRepository productCategoryRepository;
	private final FavouriteService favouriteService;

	public ProductServiceImpl(ProductRepository productRepository, ImageUtils imageUtils,
			AuthenticationService authenticationService,
			ProductTypeRepository productTypeRepository, ProductCategoryRepository productCategoryRepository,
			BrandRepository brandRepository, CustomerAuthenticationService customerAuthenticationService, FavouriteService favouriteService) {
		this.productRepository = productRepository;
		this.authenticationService = authenticationService;
		this.customerAuthenticationService = customerAuthenticationService;
		this.imageUtils = imageUtils;
		this.brandRepository = brandRepository;
		this.productTypeRepository = productTypeRepository;
		this.productCategoryRepository = productCategoryRepository;
		this.favouriteService = favouriteService;
	}

	@Override
	public ProductDTO manageProduct(ProductDTO dto) throws Exception {
	    Product product = null;
	    User user = authenticationService.getLoggedInUser();
	    Date current = new Date();
	    boolean isCopy = false;
	    Product sourceProduct = null;

	    if (CommonValidators.validLong(dto.getId())) {
	        product = productRepository.findById(dto.getId())
	                .orElseThrow(() -> new Exception("Product doesn't exist with id: " + dto.getId()));
	        product.setUpdatedBy(user);
	        product.setUpdatedTime(current);
	    } else {
	        product = new Product();
	        product.setCreatedBy(user);
	        product.setCreatedTime(current);
	        
	        isCopy = dto.getOperationType() != null && OperationType.copy == dto.getOperationType();
	        if (isCopy && dto.getSourceId() != null) {
	            sourceProduct = productRepository.findById(dto.getSourceId())
	                    .orElseThrow(() -> new Exception("Source product not found with id: " + dto.getSourceId()));
	        }
	    }

	    product.setName(dto.getName());
	    product.setNameMm(dto.getNameMm());
	    product.setCode(dto.getCode());
	    product.setSequence(dto.getSequence());
	    product.setStatus(dto.getStatus());
	    product.setDescription(dto.getDescription());
	    product.setSpecification(dto.getSpecification());
	    product.setBranchCode(dto.getBranchCode());
	    product.setPrice(dto.getPrice());

	    if (dto.getBrand() != null && CommonValidators.validLong(dto.getBrand().getId())) {
	        Brand brand = brandRepository.findById(dto.getBrand().getId())
	                .orElseThrow(() -> new Exception("Brand not found with id: " + dto.getBrand().getId()));
	        product.setBrand(brand);
	    } else {
	        product.setBrand(null);
	    }

	    if (dto.getProductType() != null && CommonValidators.validLong(dto.getProductType().getId())) {
	        ProductType productType = productTypeRepository.findById(dto.getProductType().getId()).orElseThrow(
	                () -> new Exception("Product Type not found with id: " + dto.getProductType().getId()));
	        product.setProductType(productType);
	    } else {
	        product.setProductType(null);
	    }

	    if (dto.getProductCategory() != null && CommonValidators.validLong(dto.getProductCategory().getId())) {
	        ProductCategory productCategory = productCategoryRepository.findById(dto.getProductCategory().getId())
	                .orElseThrow(() -> new Exception(
	                        "Product Category not found with id: " + dto.getProductCategory().getId()));
	        product.setProductCategory(productCategory);
	    } else {
	        product.setProductCategory(null);
	    }

	    Product savedProduct = productRepository.save(product);

	    // Handle image operations
	    if (CommonValidators.validateFile(dto.getProductImageFile())) {
	        if (CommonValidators.validString(savedProduct.getProductImage())) {
	            imageUtils.deleteImage(savedProduct.getProductImage());
	        }
	        String imagePath = imageUtils.uploadImage(dto.getProductImageFile(), "product", savedProduct.getId());
	        savedProduct.setProductImage(imagePath);
	        savedProduct = this.productRepository.save(savedProduct);
	    } else if (isCopy && sourceProduct != null && CommonValidators.validString(sourceProduct.getProductImage())) {
	        try {
	            String copiedImagePath = imageUtils.copyImage(
	                sourceProduct.getProductImage(), 
	                "product", 
	                savedProduct.getId()
	            );
	            savedProduct.setProductImage(copiedImagePath);
	            savedProduct = this.productRepository.save(savedProduct);
	        } catch (IOException e) {
	            System.err.println("Failed to copy product image: " + e.getMessage());
	        }
	    }

	    return resolvedImagePath(savedProduct);
	}

	@Override
	public ProductDTO getProductById(Long id) throws Exception {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new Exception("Product not found with id: " + id));
		return resolvedImagePath(product);
	}

	@Override
	public SearchResultDTO<ProductDTO> searchProduct(ProductSearchDTO searchDTO) throws Exception {

		Specification<Product> specification = ProductSpecification.searchProducts(searchDTO);

		int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;

		int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
				: CommonConstants.ROW_PER_PAGE;

		Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("sequence").ascending());

		Page<Product> pageResult = productRepository.findAll(specification, pageable);

		List<ProductDTO> dtoList = pageResult.getContent().stream().map(p -> resolvedImagePath(p))
				.collect(Collectors.toList());

		SearchResultDTO<ProductDTO> result = new SearchResultDTO<>();
		result.setPageNo(pageNo + 1);
		result.setLimit(limit);
		result.setTotalRecords((int) pageResult.getTotalElements());
		result.setTotalPage(pageResult.getTotalPages());
		result.setResults(dtoList);
		result.setPageCount(dtoList.size());
		result.setHasNextPage(pageResult.hasNext());

		return result;
	}

	@Override
	public void deleteProduct(Long id) throws Exception {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new Exception("Product not found with id: " + id));

		productRepository.delete(product);
	}

	@Override
	public void validateProductDTO(ProductDTO productDTO, BindingResult bindingResult) {
		if (CommonValidators.validString(productDTO.getName())
				&& productRepository.existsByNameIgnoringId(productDTO.getName(), productDTO.getId())) {
			bindingResult.rejectValue("name", "Unique.productDTO.name");
		}
		if (CommonValidators.validString(productDTO.getNameMm())
				&& productRepository.existsByNameMmIgnoringId(productDTO.getNameMm(), productDTO.getId())) {
			bindingResult.rejectValue("nameMm", "Unique.productDTO.nameMm");
		}
		if (CommonValidators.validString(productDTO.getCode())
				&& productRepository.existsByCodeIgnoringId(productDTO.getCode(), productDTO.getId())) {
			bindingResult.rejectValue("code", "Unique.productDTO.code");
		}
	}

	private ProductDTO resolvedImagePath(Product p) {

		ProductDTO pp = new ProductDTO(p);
		pp.setProductImage(imageUtils.getImageUrl(pp.getProductImage()));
		
		CustomerDTO customer = customerAuthenticationService.getLoggedCustomer();
		if(customer != null) {
			try {
				pp.setFav(favouriteService.isFav(customer.getId(), pp.getId()));
			} catch (Exception e) {
				log.error("Error on checking product fav:: {}", ExceptionUtils.getStackTrace(e));
			}
		}
		
		return pp;
	}
}