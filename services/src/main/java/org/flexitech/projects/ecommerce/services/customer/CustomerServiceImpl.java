package org.flexitech.projects.ecommerce.services.customer;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.SystemSettingConstants;
import org.flexitech.projects.ecommerce.commons.enums.AccountSource;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.enums.CouponType;
import org.flexitech.projects.ecommerce.commons.enums.DiscountType;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.commons.utils.DateUtils;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerSearchDTO;
import org.flexitech.projects.ecommerce.dto.discount.CouponDTO;
import org.flexitech.projects.ecommerce.dto.system_setting.SystemSettingDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.discount.CouponService;
import org.flexitech.projects.ecommerce.services.specifications.customer.CustomerSpecification;
import org.flexitech.projects.ecommerce.services.system_setting.SystemSettingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CustomerServiceImpl implements CustomerService {
	private final CustomerRepository customerRepository;
	private final AuthenticationService authenticationService;
	private final ImageUtils imageUtils;
	private final PasswordEncoder passwordEncoder;
	private final SystemSettingService systemSettingService;
	private final CouponService couponService;

	@Override
	public CustomerDTO getCustomerById(Long id) throws Exception {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new Exception("Customer not found with id: " + id));

		return resolvedImagePath(customer);
	}

	@Override
	public SearchResultDTO<CustomerDTO> searchCustomer(CustomerSearchDTO searchDTO) throws Exception {
		Specification<Customer> specification = CustomerSpecification.searchCustomer(searchDTO);

		int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;

		int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
				: CommonConstants.ROW_PER_PAGE;

		Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("createdTime").descending());
		Page<Customer> pageResult = customerRepository.findAll(specification, pageable);
		List<CustomerDTO> dtoList = pageResult.getContent().stream().map(p -> resolvedImagePath(p))
				.collect(Collectors.toList());

		SearchResultDTO<CustomerDTO> result = new SearchResultDTO<>();
		result.setPageNo(pageNo + 1);
		result.setLimit(limit);
		result.setTotalRecords((int) pageResult.getTotalElements());
		result.setTotalPage(pageResult.getTotalPages());
		result.setResults(dtoList);
		result.setPageCount(dtoList.size());
		result.setHasNextPage(pageResult.hasNext());

		return result;
	}

	private CustomerDTO resolvedImagePath(Customer c) {

		CustomerDTO cust = new CustomerDTO(c);
		cust.setProfileImage(imageUtils.getImageUrl(cust.getProfileImage()));
		return cust;
	}

	@Override
	public void validateCustomerDTO(CustomerDTO customerDTO, BindingResult bindingResult) {
		/*
		 * if (CommonValidators.validString(customerDTO.getName()) &&
		 * customerRepository.existsByNameIgnoringId(customerDTO.getName(),
		 * customerDTO.getId())) { bindingResult.rejectValue("name",
		 * "Unique.customerDTO.name"); }
		 */
		if (CommonValidators.validString(customerDTO.getPhoneNo())
				&& customerRepository.existsByPhoneNoIgnoringId(customerDTO.getPhoneNo(), customerDTO.getId())) {
			bindingResult.rejectValue("phoneNo", "Unique.customerDTO.phoneNo");
		}
		if (CommonValidators.validString(customerDTO.getEmail())
				&& customerRepository.existsByEmailIgnoringId(customerDTO.getEmail(), customerDTO.getId())) {
			bindingResult.rejectValue("email", "Unique.customerDTO.email");
		}
	}

	@Override
	public CustomerDTO manageCustomer(CustomerDTO dto) throws Exception {
		Customer customer = null;
		User user = authenticationService.getLoggedInUser();
		Date current = new Date();

		if (CommonValidators.validLong(dto.getId())) {
			customer = customerRepository.findById(dto.getId())
					.orElseThrow(() -> new Exception("Customer doesn't exist with id: " + dto.getId()));
			customer.setUpdatedBy(user);
			customer.setUpdatedTime(current);
		} else {
			customer = new Customer();
			customer.setCreatedBy(user);
			customer.setCreatedTime(current);
		}

		customer.setName(dto.getName());
		customer.setPhoneNo(dto.getPhoneNo());
		customer.setEmail(dto.getEmail());
		if (CommonValidators.validString(dto.getPassword()))
			customer.setPassword(passwordEncoder.encode(dto.getPassword()));
		customer.setDob(dto.getDob());
		customer.setStatus(CommonUtils.getDefaultValue(dto.getStatus(), ActiveStatus.ACTIVE.getCode()));
		
		customer.setAccountSourceType(CommonUtils.getDefaultValue(dto.getAccountSourceType(), AccountSource.NORMAL.getCode()));

		Customer savedCustomer = customerRepository.save(customer);
		if (CommonValidators.validateFile(dto.getCustomerImageFile())) {
			if (CommonValidators.validString(savedCustomer.getProfileImage())) {
				imageUtils.deleteImage(savedCustomer.getProfileImage());
			}

			String imagePath = imageUtils.uploadImage(dto.getCustomerImageFile(), "customer", savedCustomer.getId());
			savedCustomer.setProfileImage(imagePath);
			savedCustomer = this.customerRepository.save(savedCustomer);
		}

		if (dto.isAllowanceApply())
			newCustomerAllwance(savedCustomer);
		
		return resolvedImagePath(savedCustomer);
	}

	@Override
	public CustomerDTO registerCustomer(CustomerDTO dto) throws Exception {
		Customer customer = new Customer();
		customer.setCreatedTime(new Date());
		customer.setName(dto.getName());
		customer.setPhoneNo(dto.getPhoneNo());
		customer.setEmail(dto.getEmail());
		if (CommonValidators.validString(dto.getPassword())) {
			customer.setPassword(passwordEncoder.encode(dto.getPassword()));
		}
		customer.setDob(dto.getDob());
		customer.setStatus(ActiveStatus.ACTIVE.getCode());
		
		customer.setExternalAuthId(dto.getExternalAuthId());
		customer.setExternalAuthProvider(dto.getExternalAuthProvider());
		
		customer.setAccountSourceType(CommonUtils.getDefaultValue(dto.getAccountSourceType(), AccountSource.NORMAL.getCode()));

		Customer savedCustomer = customerRepository.save(customer);

		if (CommonValidators.validateFile(dto.getCustomerImageFile())) {
			String imagePath = imageUtils.uploadImage(dto.getCustomerImageFile(), "customer", savedCustomer.getId());
			savedCustomer.setProfileImage(imagePath);
			savedCustomer = customerRepository.save(savedCustomer);
		} else if (dto.getOauthProfileImageUrl() != null && !dto.getOauthProfileImageUrl().isEmpty()) {
			try {
				String imagePath = imageUtils.uploadImageFromUrl(dto.getOauthProfileImageUrl(), "customer",
						savedCustomer.getId());
				savedCustomer.setProfileImage(imagePath);
				savedCustomer = customerRepository.save(savedCustomer);
			} catch (Exception e) {
				log.warn("Failed to upload OAuth image", e);
			}
		}

		if (dto.isAllowanceApply())
			newCustomerAllwance(savedCustomer);
		return resolvedImagePath(savedCustomer);
	}

	private void newCustomerAllwance(Customer customer) {

		SystemSettingDTO welcomeCouponSetting = systemSettingService
				.getByCode(SystemSettingConstants.USE_WELCOME_COUPON);

		if (welcomeCouponSetting != null) {
			Integer use = Integer.parseInt(CommonUtils.getDefaultValue(welcomeCouponSetting.getValue(), "0"));
			if (use.equals(1)) {

				SystemSettingDTO limitSetting = systemSettingService
						.getByCode(SystemSettingConstants.WELCOME_COUPON_USE_LIMIT);
				SystemSettingDTO expSetting = systemSettingService
						.getByCode(SystemSettingConstants.WELCOME_COUPON_EXPIRATION_IN_DAY);

				SystemSettingDTO discountTypeSetting = systemSettingService.getByCode("WELCOME_COUPON_DISCOUNT_TYPE");
				SystemSettingDTO discountValueSetting = systemSettingService.getByCode("WELCOME_COUPON_DISCOUNT_VALUE");

				int maxUses = Integer.parseInt(
						CommonUtils.getDefaultValue(limitSetting != null ? limitSetting.getValue() : null, "1"));
				int expDays = Integer
						.parseInt(CommonUtils.getDefaultValue(expSetting != null ? expSetting.getValue() : null, "30"));

				int discountType = Integer.parseInt(
						CommonUtils.getDefaultValue(discountTypeSetting != null ? discountTypeSetting.getValue() : null,
								String.valueOf(DiscountType.FIXED_AMOUNT.getCode())));
				BigDecimal discountValue = new BigDecimal(CommonUtils.getDefaultValue(
						discountValueSetting != null ? discountValueSetting.getValue() : null, "10.00"));

				Date startDate = new Date();
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(startDate);
				calendar.add(Calendar.DAY_OF_MONTH, expDays);
				Date endDate = calendar.getTime();

				CouponDTO couponDTO = new CouponDTO();
				couponDTO.setName("Welcome Coupon - " + customer.getName());
				couponDTO.setDescription("Exclusive welcome gift for new registration.");
				couponDTO.setType(CouponType.WELCOME.getCode());
				couponDTO.setCustomerId(customer.getId());

				couponDTO.setStartDateDesc(DateUtils.dateToString(startDate, CommonConstants.STANDARD_DB_DATE_FORMAT));
				couponDTO.setEndDateDesc(DateUtils.dateToString(endDate, CommonConstants.STANDARD_DB_DATE_FORMAT));

				couponDTO.setStatus(ActiveStatus.ACTIVE.getCode());
				couponDTO.setMaxUses(maxUses);
				couponDTO.setMaxUsesByCustomer(maxUses);
				couponDTO.setUsedCount(0);

				couponDTO.setDiscountType(discountType);
				couponDTO.setDiscountValue(discountValue);

				try {
					couponService.createCoupon(couponDTO);
					log.info("Successfully generated welcome coupon for Customer ID: {}", customer.getId());
				} catch (Exception e) {
					log.error("Failed to create welcome coupon for customer {}: {}", customer.getId(), e.getMessage());
					throw new RuntimeException("Could not assign welcome coupon", e);
				}
			}
		}
	}

	@Override
	public Optional<CustomerDTO> findByEmail(String email) {
	    Customer customer = customerRepository.findByEmail(email).orElse(null);
	    return Optional.ofNullable(customer).map(CustomerDTO::new);
	}

	@Override
	public Optional<CustomerDTO> findByExternalAuthIdAndExternalAuthProvider(String externalId, String provider) {
		 Customer customer = customerRepository.findByExternalAuthIdAndExternalAuthProvider(externalId, provider).orElse(null);
		    return Optional.ofNullable(customer).map(CustomerDTO::new);
	}

}