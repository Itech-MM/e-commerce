package org.flexitech.projects.ecommerce.services.discount;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.commons.utils.QRCodeGenerator;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.discount.Coupon;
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
		existing.setStartDate(couponDTO.getStartDate());
		existing.setEndDate(couponDTO.getEndDate());
		existing.setStatus(couponDTO.getStatus());
		existing.setMaxUses(couponDTO.getMaxUses());
		existing.setMaxUsesByCustomer(couponDTO.getMaxUsesByCustomer());
		existing.setDescription(couponDTO.getDescription());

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
		if(CommonValidators.validString(dto.getStartDateDesc()))
			coupon.setStartDate(DateUtils.stringToDate(dto.getStartDateDesc(), CommonConstants.STANDARD_DB_DATE_FORMAT));
		if(CommonValidators.validString(dto.getEndDateDesc()))
			coupon.setEndDate(DateUtils.stringToDate(dto.getEndDateDesc(), CommonConstants.STANDARD_DB_DATE_FORMAT));
		
		coupon.setStatus(dto.getStatus());
		coupon.setMaxUses(dto.getMaxUses());
		coupon.setUsedCount(dto.getUsedCount() != null ? dto.getUsedCount() : 0);
		coupon.setMaxUsesByCustomer(dto.getMaxUsesByCustomer());
		coupon.setDescription(dto.getDescription());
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

        List<CouponDTO> dtos = typePage.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        result.setResults(dtos);
        return result;
    }
}