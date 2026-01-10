package org.flexitech.projects.ecommerce.persistence.repositories.zone;

import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.zone.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ZoneRepository extends JpaRepository<Zone, Long>, JpaSpecificationExecutor<Zone> {
	@Query("SELECT COUNT(z) > 0 FROM Zone z WHERE z.name = :name AND (:id IS NULL OR z.id != :id)")
    boolean existsByNameIgnoringId(@Param("name") String name, @Param("id") Long id);

	@Query("SELECT COUNT(z) > 0 FROM Zone z WHERE z.code = :code AND (:id IS NULL OR z.id != :id)")
    boolean existsByCodeIgnoringId(@Param("code") String code, @Param("id") Long id);
}
