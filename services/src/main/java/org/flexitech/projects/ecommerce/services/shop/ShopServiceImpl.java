package org.flexitech.projects.ecommerce.services.shop;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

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

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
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

		if (CommonValidators.isValidObject(dto.getLogoFile()) && !dto.getLogoFile().isEmpty()) {
			if (s.getLogo() != null) {
				imageUtils.deleteImage(s.getLogo());
			}
			String imagePath = imageUtils.uploadImage(dto.getLogoFile(), "shop", s.getId());
			s.setLogo(imagePath);
		}

		Shop saved = this.shopRepository.save(s);
		return resolvedImagePath(saved);
	}

	private ShopDTO resolvedImagePath(Shop b) {
		ShopDTO bb = new ShopDTO(b);
		bb.setLogo(imageUtils.getImageUrl(bb.getLogo()));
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
