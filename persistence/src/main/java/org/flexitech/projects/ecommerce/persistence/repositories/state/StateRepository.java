package org.flexitech.projects.ecommerce.persistence.repositories.state;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StateRepository extends JpaRepository<State, Long> {
	@Query("SELECT COUNT(s) > 0 FROM State s WHERE s.name = :name AND (:id IS NULL OR s.id != :id)")
    boolean existsByNameIgnoringId(@Param("name") String name, @Param("id") Long id);

	/*@Query("SELECT COUNT(s) > 0 FROM State s WHERE s.nameMm = :nameMm AND (:id IS NULL OR s.id != :id)")
    boolean existsByNameMmIgnoringId(@Param("nameMm") String nameMm, @Param("id") Long id);*/

	@Query("SELECT COUNT(s) > 0 FROM State s WHERE s.code = :code AND (:id IS NULL OR s.id != :id)")
    boolean existsByCodeIgnoringId(@Param("code") String code, @Param("id") Long id);

	Optional<State> findByCode(String code);

	List<State> findByCodeIn(Set<String> codes);
	
	@Query("SELECT s FROM State s WHERE s.status = :status OR :status IS NULL")
	List<State> findByStatusOrNull(@Param("status") Integer status);
	
	/*@Query("SELECT s FROM State s WHERE s.country.id = :id")
	List<State> findByCountry(@Param("id") int id);*/
}
