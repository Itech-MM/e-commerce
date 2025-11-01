package org.flexitech.projects.ecommerce.services.brand;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.brand.BrandDTO;
import org.flexitech.projects.ecommerce.persistence.entities.brand.Brand;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.brand.BrandRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BrandServiceImpl implements BrandService {

	private final BrandRepository brandRepository;
	private final AuthenticationService authenticationService;
	private final ImageUtils imageUtils;

	public BrandServiceImpl(BrandRepository brandRepository, AuthenticationService authenticationService, ImageUtils imageUtils) {
		this.brandRepository = brandRepository;
		this.authenticationService = authenticationService;
		this.imageUtils = imageUtils;
	}

	@Override
	public BrandDTO manageBrand(BrandDTO dto) throws Exception {
        Brand brand = null;
        User loggedUser = authenticationService.getLoggedInUser();
        Date current = new Date();
        
        if (CommonValidators.validLong(dto.getId())) {
            brand = brandRepository.findById(dto.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Brand doesn't exist!"));
            brand.setUpdatedBy(loggedUser);
            brand.setUpdatedTime(current);
        } else {
            brand = new Brand();
            brand.setCreatedBy(loggedUser);
            brand.setCreatedTime(current);
        }
        
        brand.setName(dto.getName());
        brand.setNameMM(dto.getNameMM());
        brand.setStatus(dto.getStatus());
        brand.setDescription(dto.getDescription());
        
        brand = this.brandRepository.save(brand);
        if (CommonValidators.isValidObject(dto.getLogoImageFile()) && !dto.getLogoImageFile().isEmpty()) {
            if (brand.getLogoImage() != null) {
                imageUtils.deleteImage(brand.getLogoImage());
            }
            
            // Upload new image
            String imagePath = imageUtils.uploadImage(
                dto.getLogoImageFile(), 
                "brand", 
                brand.getId()
            );
            brand.setLogoImage(imagePath);
        }
        
        Brand savedBrand = brandRepository.save(brand);
        return resolvedImagePath(savedBrand);
    }

	@Override
	public BrandDTO getBrandById(Long id) throws Exception {
		Brand brand = this.brandRepository.findById(id)
				.orElseThrow(()-> new EntityNotFoundException("Brand doesn't exist!"));
		return resolvedImagePath(brand);
	}

	@Override
	public List<BrandDTO> getBrandsByStatus(Integer status) throws Exception {
		return this.brandRepository.findByStatusOrNull(status).stream().map(b-> resolvedImagePath(b)).collect(Collectors.toList());
	}

	@Override
	public boolean deleteBrand(Long id) throws Exception {
		Brand brand = this.brandRepository.findById(id)
				.orElseThrow(()-> new EntityNotFoundException("Brand doesn't exist!"));
		this.brandRepository.delete(brand);
		return false;
	}
	
	private BrandDTO resolvedImagePath(Brand b) {
		
		BrandDTO bb = new BrandDTO(b);
		bb.setLogoImage(imageUtils.getImageUrl(bb.getLogoImage()));
		return bb;
	}
}
