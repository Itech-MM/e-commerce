package org.flexitech.projects.ecommerce.services.customer_address;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.AddressType;
import org.flexitech.projects.ecommerce.commons.exceptions.EntityNotFoundException;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.customer_address.CustomerAddressDTO;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.flexitech.projects.ecommerce.persistence.entities.customer_address.CustomerAddress;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.flexitech.projects.ecommerce.persistence.repositories.city.CityRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.customer.CustomerRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.customer_address.CustomerAddressRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.state.StateRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerAddressServiceImpl implements CustomerAddressService {

	private final CustomerAddressRepository repository;
	private final CityRepository cityRepository;
	private final StateRepository stateRepository;
	private final CustomerRepository customerRepository;

	@Override
	public CustomerAddressDTO manageAddress(CustomerAddressDTO dto, Long customerId) throws Exception {
		Date date = new Date();
		CustomerAddress address = null;
		
		if (CommonValidators.validLong(dto.getId())) {
			address = repository.findById(dto.getId())
					.orElseThrow(() -> new EntityNotFoundException("Address not found"));
			address.setUpdatedTime(date);
		} else {
			address = new CustomerAddress();
			address.setCreatedTime(date);
			
			Customer customer = customerRepository.findById(customerId)
					.orElseThrow(() -> new EntityNotFoundException("Customer not found"));
			address.setCustomer(customer);
		}
		
		address.setName(dto.getName());
		address.setAddress(dto.getAddress());
		address.setAddressLine1(dto.getAddressLine1());
		address.setAddressLine2(dto.getAddressLine2());
		address.setPostalCode(dto.getPostalCode());
		address.setPlaceId(dto.getPlaceId());
		address.setFormattedAddress(dto.getFormattedAddress());
		address.setLatitude(dto.getLatitude());
		address.setLongitude(dto.getLongitude());
		address.setMapUrl(dto.getMapUrl());
		address.setCountry(dto.getCountry());
		
		Integer type = CommonUtils.getDefaultValue(dto.getType(), AddressType.BOTH.getCode());
		address.setType(type);
		
		if (CommonValidators.validLong(dto.getCityId())) {
			City city = cityRepository.findById(dto.getCityId())
					.orElseThrow(() -> new EntityNotFoundException("City not found"));
			address.setCity(city);
		} else {
			address.setCity(null);
		}
		
		if (CommonValidators.validLong(dto.getStateId())) {
			State state = stateRepository.findById(dto.getStateId())
					.orElseThrow(() -> new EntityNotFoundException("State not found"));
			address.setState(state);
		} else {
			address.setState(null);
		}
		
		Integer isDefault = dto.getIsDefault();
		if (isDefault != null && isDefault == 1) {
			resetDefaultForCustomer(customerId);
			address.setIsDefault(1);
		} else {
			address.setIsDefault(0);
		}
		
		CustomerAddress saved = repository.save(address);
		return new CustomerAddressDTO(saved);
	}

	@Override
	public void deleteAddress(Long id) throws Exception {
		CustomerAddress address = repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Address not found"));
		repository.delete(address);
	}

	@Override
	public CustomerAddressDTO getAddressById(Long id) throws Exception {
		CustomerAddress address = repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Address not found"));
		return new CustomerAddressDTO(address);
	}

	@Override
	public List<CustomerAddressDTO> getAddressesByCustomer(Long customerId) {
		return repository.findByCustomerId(customerId).stream()
				.map(CustomerAddressDTO::new)
				.collect(Collectors.toList());
	}

	@Override
	public CustomerAddressDTO setDefaultAddress(Long id, Long customerId) {
		CustomerAddress address = repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Address not found"));
		
		if (!address.getCustomer().getId().equals(customerId)) {
			throw new IllegalArgumentException("Address does not belong to this customer");
		}
		
		resetDefaultForCustomer(customerId);
		address.setIsDefault(1);
		CustomerAddress updated = repository.save(address);
		return new CustomerAddressDTO(updated);
	}

	@Override
	public CustomerAddressDTO getDefaultAddressByCustomer(Long customerId) throws Exception {
		List<CustomerAddress> addresses = repository.findByCustomerIdAndIsDefault(customerId, 1);
		if (addresses.isEmpty()) {
			return null;
		}
		return new CustomerAddressDTO(addresses.get(0));
	}
	
	private void resetDefaultForCustomer(Long customerId) {
		List<CustomerAddress> defaultAddresses = repository.findByCustomerIdAndIsDefault(customerId, 1);
		defaultAddresses.forEach(addr -> addr.setIsDefault(0));
		repository.saveAll(defaultAddresses);
	}

	@Override
	public Long countCustomerAddressByCustomer(Long customerId) {
		return this.repository.countByCustomerId(customerId);
	}
}