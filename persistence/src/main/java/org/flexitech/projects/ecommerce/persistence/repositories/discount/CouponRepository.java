package org.flexitech.projects.ecommerce.persistence.repositories.discount;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.discount.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface CouponRepository extends JpaRepository<Coupon, Long>, JpaSpecificationExecutor<Coupon> {

	Optional<Coupon> findByCode(String code);

	boolean existsByCode(String code);

	@Query("SELECT c FROM Coupon c WHERE c.code = :code " + "AND c.status = 1 " + "AND c.startDate <= :currentDate "
			+ "AND c.endDate >= :currentDate")
	Optional<Coupon> findActiveCouponByCode(@Param("code") String code, @Param("currentDate") Date currentDate);

	@Modifying
	@Transactional
	@Query("UPDATE Coupon c SET c.usedCount = c.usedCount + 1 WHERE c.id = :id")
	int incrementUsedCount(@Param("id") Long id);

	@Query("SELECT COUNT(c) > 0 FROM Coupon c WHERE c.code = :code " + "AND c.status = 1 "
			+ "AND c.startDate <= :currentDate " + "AND c.endDate >= :currentDate "
			+ "AND (c.maxUses IS NULL OR c.usedCount < c.maxUses)")
	boolean isCouponValid(@Param("code") String code, @Param("currentDate") Date currentDate);
	
	List<Coupon> findByCustomerId(Long customerId);
}