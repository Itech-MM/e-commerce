package org.flexitech.projects.ecommerce.persistence.repositories.currency;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.currency.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CurrencyRepository extends JpaRepository<Currency, Long> {

	@Query("SELECT b FROM Currency b WHERE b.status = :status OR :status IS NULL")
	List<Currency> findByStatusOrNull(@Param("status") Integer status);

	@Query("SELECT b FROM Currency b WHERE b.defaultCurrencyStatus = :defaultCurrencyStatus AND (b.id != :id OR :id IS NULL)")
	List<Currency> findByDefaultCurrencyStatusAndId(@Param("defaultCurrencyStatus") Integer defaultCurrencyStatus,
			@Param("id") Long id);

}
