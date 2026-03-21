package org.flexitech.projects.ecommerce.dto.customer_address;

import java.math.BigDecimal;

import org.flexitech.projects.ecommerce.commons.enums.AddressType;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.customer.CustomerDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.customer_address.CustomerAddress;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class CustomerAddressDTO extends CommonDTO{
	
	private String name;
    private String address;
    private Integer type;
    private String typeDesc;

    private CustomerDTO customer;
    private Long customerId;

    private StateDTO state;
    private Long stateId;

    private CityDTO city;
    private Long cityId;

    private String addressLine1;

    private String addressLine2;

    private String postalCode;

    private String placeId;

    private String formattedAddress;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String mapUrl;

    private String country;

    private Integer isDefault;
	
	public CustomerAddressDTO(CustomerAddress address) {
		super(address);
		this.name = address.getName();
		this.address = address.getAddress();
		this.type = address.getType();
		this.typeDesc = this.type != null ? AddressType.getDescByCode(this.type) : "";
		
		if (address.getCustomer() != null) {
			this.customer = new CustomerDTO(address.getCustomer());
			this.customerId = address.getCustomer().getId();
		}
		
		if (address.getState() != null) {
			this.state = new StateDTO(address.getState());
			this.stateId = address.getState().getId();
		}
		
		if (address.getCity() != null) {
			this.city = new CityDTO(address.getCity());
			this.cityId = address.getCity().getId();
		}
		
		this.addressLine1 = address.getAddressLine1();
		this.addressLine2 = address.getAddressLine2();
		this.postalCode = address.getPostalCode();
		this.placeId = address.getPlaceId();
		this.formattedAddress = address.getFormattedAddress();
		this.latitude = address.getLatitude();
		this.longitude = address.getLongitude();
		this.mapUrl = address.getMapUrl();
		this.country = address.getCountry();
		this.isDefault = address.getIsDefault();
	}
}