package org.flexitech.projects.ecommerce.persistence.repositories.zone;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.zone.ZoneCities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ZoneCitiesRepository extends JpaRepository<ZoneCities, Long> {
	@Query("""
		       SELECT zc
		       FROM ZoneCities zc
		       WHERE zc.zone.id = :zoneId
		       AND (:status IS NULL OR zc.status = :status)
		       ORDER BY zc.sequence ASC
		       """)
		List<ZoneCities> findByZoneCitiesIdAndStatus(
		        @Param("zoneId") Long zoneId,
		        @Param("status") Integer status
		);
	
	@Query("""
		       SELECT zc
		       FROM ZoneCities zc
		       WHERE zc.city.id = :cityId
		       AND (:status IS NULL OR zc.status = :status)
		       ORDER BY zc.sequence ASC
		       """)
		List<ZoneCities> findByCityIdAndStatus(@Param("cityId") Long cityId,
		                                       @Param("status") Integer status);
}
