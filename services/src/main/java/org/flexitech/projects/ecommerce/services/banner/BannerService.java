package org.flexitech.projects.ecommerce.services.banner;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerDTO;
import org.flexitech.projects.ecommerce.dto.banner.BannerSearchDTO;
import org.springframework.data.domain.Pageable;

public interface BannerService {
	BannerDTO getBannerById(Long id) throws Exception;
	BannerDTO manageBanner(BannerDTO dto) throws Exception;
	SearchResultDTO<BannerDTO> searchBanner(BannerSearchDTO bannerSearchDTO, Pageable pageable) throws Exception;
	void deleteBanner(Long id) throws Exception;
}
