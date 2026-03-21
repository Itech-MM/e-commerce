package org.flexitech.projects.ecommerce.persistence.repositories.customer_address;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.customer_address.CustomerAddress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long>{
    List<CustomerAddress> findByCustomerId(Long customerId);

    List<CustomerAddress> findByCustomerIdAndIsDefault(Long customerId, Integer isDefault);

    List<CustomerAddress> findByCustomerIdAndType(Long customerId, Integer type);

    List<CustomerAddress> findByPlaceId(String placeId);
    
    Long countByCustomerId(Long customerId);
}
