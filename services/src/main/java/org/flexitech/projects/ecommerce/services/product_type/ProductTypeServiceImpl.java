package org.flexitech.projects.ecommerce.services.product_type;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.product_type.ProductTypeDTO;
import org.flexitech.projects.ecommerce.persistence.entities.product_type.ProductType;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.product_type.ProductTypeRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProductTypeServiceImpl implements ProductTypeService {

	private final ProductTypeRepository productTypeRepository;
	private final AuthenticationService authenticationService;
	private final ImageUtils imageUtils;

	public ProductTypeServiceImpl(ProductTypeRepository productTypeRepository, AuthenticationService authenticationService, ImageUtils imageUtils) {
		this.productTypeRepository = productTypeRepository;
		this.authenticationService = authenticationService;
		this.imageUtils = imageUtils;
	}

	@Override
	public ProductTypeDTO manageProductType(ProductTypeDTO dto) throws Exception {
        ProductType brand = null;
        User loggedUser = authenticationService.getLoggedInUser();
        Date current = new Date();
        
        if (CommonValidators.validLong(dto.getId())) {
            brand = productTypeRepository.findById(dto.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Product Type doesn't exist!"));
            brand.setUpdatedBy(loggedUser);
            brand.setUpdatedTime(current);
        } else {
            brand = new ProductType();
            brand.setCreatedBy(loggedUser);
            brand.setCreatedTime(current);
        }
        
        brand.setName(dto.getName());
        brand.setNameMM(dto.getNameMM());
        brand.setStatus(dto.getStatus());
        brand.setDescription(dto.getDescription());
        
        brand = this.productTypeRepository.save(brand);
        if (CommonValidators.isValidObject(dto.getIconImageFile()) && !dto.getIconImageFile().isEmpty()) {
            if (brand.getIconImage() != null) {
                imageUtils.deleteImage(brand.getIconImage());
            }
            
            // Upload new image
            String imagePath = imageUtils.uploadImage(
                dto.getIconImageFile(), 
                "product-types", 
                brand.getId()
            );
            brand.setIconImage(imagePath);
        }
        
        ProductType savedProductType = productTypeRepository.save(brand);
        return resolvedImagePath(savedProductType);
    }

	@Override
	public ProductTypeDTO getProductTypeById(Long id) throws Exception {
		ProductType brand = this.productTypeRepository.findById(id)
				.orElseThrow(()-> new EntityNotFoundException("ProductType doesn't exist!"));
		return resolvedImagePath(brand);
	}

	@Override
	public List<ProductTypeDTO> getProductTypesByStatus(Integer status) throws Exception {
		return this.productTypeRepository.findByStatusOrNull(status).stream().map(p-> resolvedImagePath(p)).collect(Collectors.toList());
	}

	@Override
	public boolean deleteProductType(Long id) throws Exception {
		ProductType brand = this.productTypeRepository.findById(id)
				.orElseThrow(()-> new EntityNotFoundException("ProductType doesn't exist!"));
		this.productTypeRepository.delete(brand);
		return false;
	}
	
	private ProductTypeDTO resolvedImagePath(ProductType pt) {
		ProductTypeDTO p = new ProductTypeDTO(pt);
		p.setIconImage(imageUtils.getImageUrl(p.getIconImage()));
		return p;
	}
}
