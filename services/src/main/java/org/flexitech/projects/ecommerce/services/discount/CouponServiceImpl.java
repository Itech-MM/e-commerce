package org.flexitech.projects.ecommerce.services.discount;

import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.CouponType;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.CouponExpiryException;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.CouponNotStartException;
import org.flexitech.projects.ecommerce.commons.exceptions.coupon.InvalidCouponException;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.commons.utils.QRCodeGenerator;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.discount.Coupon;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.discount.CouponRepository;
import org.flexitech.projects.ecommerce.services.specifications.discount.CouponSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class CouponServiceImpl implements CouponService {

	@Autowired
	private CouponRepository couponRepository;

	@Autowired
	private ImageUtils imageUtils;

	@Autowired
	private QRCodeGenerator qrCodeGenerator;

	@Autowired
	private CustomerRepository customerRepository;

	@Override
	public CouponDTO createCoupon(CouponDTO couponDTO) {
		String code = generateUniqueCouponCode();
		couponDTO.setCode(code);

		Coupon coupon = mapToEntity(couponDTO);
		coupon.setUsedCount(0);
		Coupon saved = couponRepository.save(coupon);

		generateAndSetQRImage(saved);
		Coupon updated = couponRepository.save(saved);

		return mapToDTO(updated);
	}

	private String generateUniqueCouponCode() {
		int maxAttempts = 5;
		for (int i = 0; i < maxAttempts; i++) {
			String candidate = qrCodeGenerator.generateRandomCouponCode();
			if (!couponRepository.existsByCode(candidate)) {
				return candidate;
			}
		}
		throw new RuntimeException("Failed to generate unique coupon code after " + maxAttempts + " attempts");
	}

	@Override
	public CouponDTO updateCoupon(Long id, CouponDTO couponDTO) {
		Coupon existing = couponRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Coupon not found with id: " + id));
		if (!existing.getCode().equals(couponDTO.getCode()) && couponRepository.existsByCode(couponDTO.getCode())) {
			throw new RuntimeException("Coupon code already exists: " + couponDTO.getCode());
		}
		existing.setName(couponDTO.getName());
		/* existing.setCode(couponDTO.getCode()); */
		existing.setQrImage(couponDTO.getQrImage());
		existing.setDiscountType(couponDTO.getDiscountType());
		existing.setDiscountValue(couponDTO.getDiscountValue());
		if (CommonValidators.validString(couponDTO.getStartDateDesc()))
			existing.setStartDate(
					DateUtils.stringToDate(couponDTO.getStartDateDesc(), CommonConstants.STANDARD_DB_DATE_FORMAT));
		if (CommonValidators.validString(couponDTO.getEndDateDesc()))
			existing.setEndDate(
					DateUtils.stringToDate(couponDTO.getEndDateDesc(), CommonConstants.STANDARD_DB_DATE_FORMAT));

		existing.setStatus(couponDTO.getStatus());
		existing.setMaxUses(couponDTO.getMaxUses());
		existing.setMaxUsesByCustomer(couponDTO.getMaxUsesByCustomer());
		existing.setDescription(couponDTO.getDescription());

		CouponType type = CouponType.getByCode(couponDTO.getType());
		switch (type) {
		case NORMAL: {
			existing.setType(couponDTO.getType());
			existing.setCustomer(null);
		}
			break;
		case WELCOME, REFERRAL: {
			existing.setType(couponDTO.getType());
			if (!CommonValidators.validLong(couponDTO.getCustomerId())) {
				throw new RuntimeException("Customer cannot be empty!");
			}
			Customer customer = customerRepository.findById(couponDTO.getCustomerId()).orElseThrow(
					() -> new RuntimeException("Customer not found with id : " + couponDTO.getCustomerId()));
			existing.setCustomer(customer);
		}
			break;
		default: {
			existing.setType(CouponType.NORMAL.getCode());
			existing.setCustomer(null);
		}
		}

		if (!existing.getCode().equals(couponDTO.getCode())) {
			generateAndSetQRImage(existing);
		}

		Coupon updated = couponRepository.save(existing);
		return mapToDTO(updated);
	}

	@Override
	public void deleteCoupon(Long id) {
		Coupon coupon = couponRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Coupon not found with id: " + id));
		try {
			if (coupon.getQrImage() != null && !coupon.getQrImage().isEmpty()) {
				imageUtils.deleteImage(coupon.getQrImage());
			}
		} catch (Exception e) {
			log.error("Error on delete qr image:: {}", ExceptionUtils.getStackTrace(e));
		}
		couponRepository.deleteById(id);
	}

	@Override
	public CouponDTO getCouponById(Long id) {
		Coupon coupon = couponRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Coupon not found with id: " + id));
		return mapToDTO(coupon);
	}

	@Override
	public CouponDTO getCouponByCode(String code) {
		Coupon coupon = couponRepository.findByCode(code)
				.orElseThrow(() -> new RuntimeException("Coupon not found with code: " + code));
		return mapToDTO(coupon);
	}

	@Override
	public List<CouponDTO> getAllCoupons() {
		return couponRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
	}

	@Override
	public boolean isCouponValid(String code, Date currentDate) {
		return couponRepository.isCouponValid(code, currentDate);
	}

	@Override
	@Transactional
	public void incrementUsage(Long couponId) {
		int updated = couponRepository.incrementUsedCount(couponId);
		if (updated == 0) {
			throw new RuntimeException("Failed to increment usage for coupon id: " + couponId);
		}
	}

	@Override
	public void regenerateQRCode(Long couponId) {
		Coupon coupon = couponRepository.findById(couponId)
				.orElseThrow(() -> new RuntimeException("Coupon not found with id: " + couponId));
		generateAndSetQRImage(coupon);
		couponRepository.save(coupon);
	}

	private void generateAndSetQRImage(Coupon coupon) {
		try {
			if (coupon.getQrImage() != null && !coupon.getQrImage().isEmpty()) {
				imageUtils.deleteImage(coupon.getQrImage());
			}

			File qrFile = qrCodeGenerator.generateQRImage(coupon.getCode());

			String imageUrl = imageUtils.uploadImage(qrFile, "coupon", coupon.getId());

			coupon.setQrImage(imageUrl);

			qrFile.delete();
		} catch (Exception e) {
			throw new RuntimeException("Failed to generate QR code for coupon: " + e.getMessage(), e);
		}
	}

	private Coupon mapToEntity(CouponDTO dto) {
		Coupon coupon = new Coupon();
		coupon.setName(dto.getName());
		coupon.setCode(dto.getCode());
		coupon.setQrImage(dto.getQrImage());
		coupon.setDiscountType(dto.getDiscountType());
		coupon.setDiscountValue(dto.getDiscountValue());
		if (CommonValidators.validString(dto.getStartDateDesc()))
			coupon.setStartDate(
					DateUtils.stringToDate(dto.getStartDateDesc(), CommonConstants.STANDARD_DB_DATE_FORMAT));
		if (CommonValidators.validString(dto.getEndDateDesc()))
			coupon.setEndDate(DateUtils.stringToDate(dto.getEndDateDesc(), CommonConstants.STANDARD_DB_DATE_FORMAT));

		coupon.setStatus(dto.getStatus());
		coupon.setMaxUses(dto.getMaxUses());
		coupon.setUsedCount(dto.getUsedCount() != null ? dto.getUsedCount() : 0);
		coupon.setMaxUsesByCustomer(dto.getMaxUsesByCustomer());
		coupon.setDescription(dto.getDescription());

		CouponType type = CouponType.getByCode(dto.getType());
		switch (type) {
		case NORMAL: {
			coupon.setType(dto.getType());
			coupon.setCustomer(null);
		}
			break;
		case WELCOME, REFERRAL: {
			coupon.setType(dto.getType());
			if (!CommonValidators.validLong(dto.getCustomerId())) {
				throw new RuntimeException("Customer cannot be empty!");
			}
			Customer customer = customerRepository.findById(dto.getCustomerId())
					.orElseThrow(() -> new RuntimeException("Customer not found with id : " + dto.getCustomerId()));
			coupon.setCustomer(customer);
		}
			break;
		default: {
			coupon.setType(CouponType.NORMAL.getCode());
			coupon.setCustomer(null);
		}
		}

		return coupon;
	}

	private CouponDTO mapToDTO(Coupon coupon) {
		CouponDTO dto = new CouponDTO(coupon);
		dto.setQrImage(imageUtils.getImageUrl(dto.getQrImage()));
		return dto;
	}

	@Override
	public SearchResultDTO<CouponDTO> searchCoupon(CouponSearchDTO searchDTO) {
		Pageable pageable = PageRequest.of(searchDTO.getPageNo(), searchDTO.getLimit());
		Specification<Coupon> spec = CouponSpecification.withSearchCriteria(searchDTO);

		Page<Coupon> userPage = couponRepository.findAll(spec, pageable);

		return convertToCommonSearchDTO(userPage);
	}

	private SearchResultDTO<CouponDTO> convertToCommonSearchDTO(Page<Coupon> typePage) {
		SearchResultDTO<CouponDTO> result = new SearchResultDTO<>();

		result.setPageNo(typePage.getNumber());
		result.setLimit(typePage.getSize());
		result.setTotalPage(typePage.getTotalPages());
		result.setTotalRecords((int) typePage.getTotalElements());
		result.setPageCount(typePage.getNumberOfElements());
		result.setHasNextPage(typePage.hasNext());

		List<CouponDTO> dtos = typePage.getContent().stream().map(this::mapToDTO).collect(Collectors.toList());

		result.setResults(dtos);
		return result;
	}

	@Override
	public void validateCoupon(String code, Long customerId) throws Exception {
		Coupon coupon = couponRepository.findByCode(code)
				.orElseThrow(() -> new InvalidCouponException("Invalid coupon code."));

//		Date now = new Date();

		if (!ActiveStatus.ACTIVE.getCode().equals(coupon.getStatus())) {
			throw new CouponExpiryException("Coupon is not active.");
		}
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		Date todayMidnight = cal.getTime();

		if (todayMidnight.before(coupon.getStartDate())) {
		    throw new CouponNotStartException("Coupon not started yet.");
		}
		if (todayMidnight.after(coupon.getEndDate())) {
		    throw new CouponExpiryException("Coupon has expired.");
		}

		Integer typeCode = coupon.getType();
		if (CouponType.WELCOME.getCode().equals(typeCode)) {
			if (coupon.getCustomer() == null) {
				throw new InvalidCouponException("Invalid coupon (missing customer assignment).");
			}
			if (!coupon.getCustomer().getId().equals(customerId)) {
				throw new InvalidCouponException("This welcome coupon is not for the current user.");
			}
		} else if (CouponType.REFERRAL.getCode().equals(typeCode)) {
			if (coupon.getCustomer() == null) {
				throw new InvalidCouponException("Invalid coupon (missing referrer assignment).");
			}
			if (coupon.getCustomer().getId().equals(customerId)) {
				throw new InvalidCouponException("Referral coupon cannot be used by the referrer.");
			}
		}
	}

	@Override
	public List<CouponDTO> getCouponsByCustomerId(Long customerId) {
		if (!CommonValidators.validLong(customerId)) {
			throw new RuntimeException("Invalid Customer ID provided.");
		}

		List<Coupon> coupons = couponRepository.findByCustomerId(customerId);

		return coupons.stream().map(this::mapToDTO).collect(Collectors.toList());
	}
}