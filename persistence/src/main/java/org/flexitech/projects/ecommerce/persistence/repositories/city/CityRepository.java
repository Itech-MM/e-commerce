package org.flexitech.projects.ecommerce.persistence.repositories.city;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CityRepository extends JpaRepository<City, Long>, JpaSpecificationExecutor<City> {
	@Query("SELECT COUNT(c) > 0 FROM City c WHERE c.name = :name AND (:id IS NULL OR c.id != :id)")
    boolean existsByNameIgnoringId(@Param("name") String name, @Param("id") Long id);

	//@Query("SELECT COUNT(c) > 0 FROM City c WHERE c.nameMm = :nameMm AND (:id IS NULL OR c.id != :id)")
   // boolean existsByNameMmIgnoringId(@Param("nameMm") String nameMm, @Param("id") Long id);

	@Query("SELECT COUNT(c) > 0 FROM City c WHERE c.nameMm = :nameMm AND (:id IS NULL OR c.id != :id)")
    boolean existsByNameMmIgnoringId(@Param("nameMm") String nameMm, @Param("id") Long id);

	@Query("SELECT COUNT(c) > 0 FROM City c WHERE c.code = :code AND (:id IS NULL OR c.id != :id)")
    boolean existsByCodeIgnoringId(@Param("code") String code, @Param("id") Long id);

	@Query("SELECT c FROM City c WHERE c.status = :status OR :status IS NULL")
	List<City> findByStatusOrNull(@Param("status") Integer status);
	
	@Query("SELECT c FROM City c WHERE c.state.id = :id")
	List<City> findByState(@Param("id") int id);
	
	 @Query("""
	           SELECT c
	           FROM City c
	           WHERE c.state.id = :stateId
	           ORDER BY c.name
	           """)
	    List<City> findByStateAndStatus(
	            @Param("stateId") Long stateId,
	            @Param("status") Integer status
	    );

}
