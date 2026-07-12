package org.flexitech.projects.ecommerce.services.banner;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.BannerType;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.banner.Banner;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.banner.BannerRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.product.ProductRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.specifications.banner.BannerSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

	private final BannerRepository bannerRepository;
	private final AuthenticationService authenticationService;
	private final ProductRepository productRepository;
	private final ImageUtils imageUtils;

	@Override
	public BannerDTO getBannerById(Long id) throws Exception {
		Banner b = this.bannerRepository.findById(id).orElseThrow(()-> new Exception("Banner not found!"));
		return resolvedImagePath(b);
	}

	@Override
	public BannerDTO manageBanner(BannerDTO dto) throws Exception {
		Banner b = null;
		Date date = new Date();
		User loggedUser = authenticationService.getLoggedInUser();

		if (CommonValidators.validLong(dto.getId())) {
			b = this.bannerRepository.findById(dto.getId()).orElseThrow(() -> new Exception("Banner not found!"));
			b.setUpdatedBy(loggedUser);
			b.setUpdatedTime(date);
		} else {
			b = new Banner();
			b.setCreatedBy(loggedUser);
			b.setCreatedTime(date);
		}

		b.setName(dto.getName());
		b.setType(dto.getType());
		b.setPlatformType(dto.getPlatformType());
		b.setLink(dto.getLink());
		b.setSequence(dto.getSequence());
		if (BannerType.PRODUCT.getCode().equals(dto.getType()) && CommonValidators.validLong(dto.getProductId())) {
			Product product = this.productRepository.findById(dto.getProductId())
					.orElseThrow(() -> new Exception("Product not found!"));
			b.setProduct(product);
		} else {
			b.setProduct(null);
		}

		b = this.bannerRepository.save(b);

		if (CommonValidators.isValidObject(dto.getImage()) && !dto.getImage().isEmpty()) {
			if (b.getImageUrl() != null) {
				imageUtils.deleteImage(b.getImageUrl());
			}

			String imagePath = imageUtils.uploadImage(dto.getImage(), "banner", b.getId());
			b.setImageUrl(imagePath);
		}
		
		if (CommonValidators.isValidObject(dto.getMobileViewImage()) && !dto.getMobileViewImage().isEmpty()) {
			if (b.getMobileViewImageUrl() != null) {
				imageUtils.deleteImage(b.getMobileViewImageUrl());
			}

			String imagePath = imageUtils.uploadImage(dto.getMobileViewImage(), "banner", b.getId());
			b.setMobileViewImageUrl(imagePath);
		}

		Banner saved = this.bannerRepository.save(b);

		return resolvedImagePath(saved);
	}

	@Override
	public SearchResultDTO<BannerDTO> searchBanner(BannerSearchDTO bannerSearchDTO, Pageable pageable) throws Exception {
		try {
			Specification<Banner> spec = BannerSpecification.withSearchCriteria(bannerSearchDTO);

			Page<Banner> userPage = bannerRepository.findAll(spec, pageable);

			return convertToCommonSearchDTO(userPage);
		} catch (Exception e) {
			throw new Exception("Error searching users: " + e.getMessage(), e);
		}
	}

	@Override
	public void deleteBanner(Long id) throws Exception {
		Banner b = this.bannerRepository.findById(id).orElseThrow(()-> new Exception("Banner not found!"));
		this.bannerRepository.delete(b);
	}

	private SearchResultDTO<BannerDTO> convertToCommonSearchDTO(Page<Banner> bannerPage) {
		SearchResultDTO<BannerDTO> result = new SearchResultDTO<>();

		result.setPageNo(bannerPage.getNumber());
		result.setLimit(bannerPage.getSize());
		result.setTotalPage(bannerPage.getTotalPages());
		result.setTotalRecords((int) bannerPage.getTotalElements());
		result.setPageCount(bannerPage.getNumberOfElements());
		result.setHasNextPage(bannerPage.hasNext());

		List<BannerDTO> userDTOs = bannerPage.getContent().stream().map(this::resolvedImagePath).collect(Collectors.toList());

		result.setResults(userDTOs);
		return result;
	}
	
	private BannerDTO resolvedImagePath(Banner b) {
		BannerDTO bb = new BannerDTO(b);
		bb.setImageUrl(imageUtils.getImageUrl(bb.getImageUrl()));
		bb.setMobileViewImageUrl(imageUtils.getImageUrl(bb.getMobileViewImageUrl()));
		return bb;
	}
}
