package org.flexitech.projects.ecommerce.services.currency;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.currency.CurrencyDTO;

public interface CurrencyService {
	CurrencyDTO manageCurrency(CurrencyDTO dto) throws Exception;
	CurrencyDTO getCurrencyById(Long id) throws Exception;
	List<CurrencyDTO> getAllCurrency(Integer status);
	void deleteCurrency(Long id) throws Exception;
	
	boolean isDefaultCurrencyAlreadyAssigned(Long id);
}
