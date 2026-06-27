package org.flexitech.projects.ecommerce.persistence.repositories.customer;

import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository  extends JpaRepository<Customer, Long>, JpaSpecificationExecutor<Customer>{

	@Query("SELECT COUNT(c) > 0 FROM Customer c WHERE c.name = :name AND (:id IS NULL OR c.id != :id)")
    boolean existsByNameIgnoringId(@Param("name") String name, @Param("id") Long id);

	@Query("SELECT COUNT(c) > 0 FROM Customer c WHERE c.phoneNo = :phoneNo AND (:id IS NULL OR c.id != :id)")
    boolean existsByPhoneNoIgnoringId(@Param("phoneNo") String phoneNo, @Param("id") Long id);

	@Query("SELECT COUNT(c) > 0 FROM Customer c WHERE c.email = :email AND (:id IS NULL OR c.id != :id)")
    boolean existsByEmailIgnoringId(@Param("email") String email, @Param("id") Long id);

	
	Optional<Customer> findByPhoneNo(String phoneNo);
	Optional<Customer> findByEmail(String email);

	Optional<Customer> findByExternalAuthIdAndExternalAuthProvider(String externalId, String provider);

}
