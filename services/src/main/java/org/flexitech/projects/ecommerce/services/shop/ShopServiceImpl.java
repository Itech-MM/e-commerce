package org.flexitech.projects.ecommerce.services.shop;

import java.io.IOException;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.shop.ShopDTO;
import org.flexitech.projects.ecommerce.persistence.entities.currency.Currency;
import org.flexitech.projects.ecommerce.persistence.entities.shop.Shop;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.currency.CurrencyRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.shop.ShopRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShopServiceImpl implements ShopService {

	private final ShopRepository shopRepository;
	private final CurrencyRepository currencyRepository;
	private final AuthenticationService authenticationService;
	private final ImageUtils imageUtils;

	@Override
	public ShopDTO getCurrentShop() {
		return resolvedImagePath(shopRepository.findDefaultShop().orElse(new Shop()));
	}

	@Override
	public ShopDTO getShopById(Long id) {
		Shop shop = shopRepository.findById(id).orElse(new Shop());
		return resolvedImagePath(shop);
	}

	@CacheEvict(value = "shop", key = "'current'")
	@Transactional
	@Override
	public ShopDTO manageShop(ShopDTO dto) throws Exception {
		Shop s = null;
		Date date = new Date();
		User user = authenticationService.getLoggedInUser();

		if (CommonValidators.validLong(dto.getId())) {
			s = shopRepository.findById(dto.getId()).orElseThrow(() -> new Exception("Shop not found!"));
			s.setUpdatedBy(user);
			s.setUpdatedTime(date);
		} else {
			s = new Shop();
			s.setCreatedBy(user);
			s.setCreatedTime(date);
		}

		s.setName(dto.getName());
		s.setDisplayName(dto.getDisplayName());
		s.setAddress(dto.getAddress());
		s.setContactEmail(dto.getContactEmail());
		s.setContactPerson(dto.getContactPerson());
		s.setContactPhone(dto.getContactPhone());
		s.setMapUrl(dto.getMapUrl());
		
		s.setServiceChargePercent(dto.getServiceChargePercent());
		s.setTaxAmountPercent(dto.getTaxAmountPercent());

		if (dto.getDefaultShop()) {
			if (s.getId() == null) {
				shopRepository.updateAllToNonDefault();
			} else {
				shopRepository.updateAllExceptToNonDefault(s.getId());
			}
			s.setDefaultShopStatus(1);
		} else {
			s.setDefaultShopStatus(2);
		}

		s.setFacebookLink(dto.getFacebookLink());
		s.setInstagramLink(dto.getInstagramLink());
		s.setTiktokLink(dto.getTiktokLink());
		s.setViberPhoneNumber(dto.getViberPhoneNumber());

		if (CommonValidators.validLong(dto.getCurrencyId())) {
			Currency c = this.currencyRepository.findById(dto.getCurrencyId()).orElse(null);
			s.setCurrency(c);
		}

		s = shopRepository.save(s);

		processImage(dto.getLogoFile(), s.getLogo(), s.getId(), s::setLogo);
		processImage(dto.getDetailImage1File(), s.getDetailImage1(), s.getId(), s::setDetailImage1);
		processImage(dto.getDetailImage2File(), s.getDetailImage2(), s.getId(), s::setDetailImage2);
		processImage(dto.getDetailImage3File(), s.getDetailImage3(), s.getId(), s::setDetailImage3);
		
		Shop saved = this.shopRepository.save(s);
		return resolvedImagePath(saved);
	}
	
	private void processImage(MultipartFile file, String existingPath, Long id, Consumer<String> callback) throws IOException {
	    if (file == null || file.isEmpty()) {
	        return;
	    }

	    String newPath = imageUtils.uploadImage(file, "shop", id);

	    if (existingPath != null) {
	        try {
	            imageUtils.deleteImage(existingPath);
	        } catch (Exception e) {
	            log.warn("Failed to delete old image: {}", existingPath, e);
	        }
	    }

	    callback.accept(newPath);
	}

	private ShopDTO resolvedImagePath(Shop b) {
		ShopDTO bb = new ShopDTO(b);
		bb.setLogo(imageUtils.getImageUrl(bb.getLogo()));
		bb.setDetailImage1(imageUtils.getImageUrl(bb.getDetailImage1()));
		bb.setDetailImage2(imageUtils.getImageUrl(bb.getDetailImage2()));
		bb.setDetailImage3(imageUtils.getImageUrl(bb.getDetailImage3()));
		return bb;
	}

	@Override
	public List<ShopDTO> getAllShops() {
		return this.shopRepository.findAll().stream()
			    .sorted(Comparator.comparing(Shop::getDefaultShopStatus))
			    .map(this::resolvedImagePath)
			    .toList();
	}

}
