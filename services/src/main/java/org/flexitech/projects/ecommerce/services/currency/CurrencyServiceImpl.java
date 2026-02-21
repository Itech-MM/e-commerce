package org.flexitech.projects.ecommerce.services.currency;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.currency.CurrencyDTO;
import org.flexitech.projects.ecommerce.persistence.entities.currency.Currency;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.currency.CurrencyRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CurrencyServiceImpl implements CurrencyService {

	private final CurrencyRepository currencyRepository;
	private final AuthenticationService authenticationService;

	@Override
	public CurrencyDTO manageCurrency(CurrencyDTO dto) throws Exception {
		Currency c = null;
		Date date = new Date();
		User user = authenticationService.getLoggedInUser();

		if (CommonValidators.validLong(dto.getId())) {
			c = currencyRepository.findById(dto.getId()).orElseThrow(() -> new Exception("Currency not found!"));
			c.setUpdatedBy(user);
			c.setUpdatedTime(date);
		} else {
			c = new Currency();
			c.setCreatedBy(user);
			c.setCreatedTime(date);
		}

		c.setName(dto.getName());
		c.setCode(dto.getCode());
		c.setSuffix(dto.getSuffix());
		c.setRate(dto.getRate());
		c.setStatus(dto.getStatus());
		c.setDefaultCurrencyStatus(
				dto.isDefaultCurrencyStatus() ? ActiveStatus.ACTIVE.getCode() : ActiveStatus.INACTIVE.getCode());

		Currency saved = currencyRepository.save(c);

		return new CurrencyDTO(saved);
	}

	@Override
	public CurrencyDTO getCurrencyById(Long id) throws Exception {
		Currency c = currencyRepository.findById(id).orElseThrow(() -> new Exception("Currency not found!"));
		return new CurrencyDTO(c);
	}

	@Override
	public List<CurrencyDTO> getAllCurrency(Integer status) {
		return currencyRepository.findByStatusOrNull(status).stream().map(CurrencyDTO::new)
				.collect(Collectors.toList());
	}

	@Override
	public void deleteCurrency(Long id) throws Exception {
		Currency c = currencyRepository.findById(id).orElseThrow(() -> new Exception("Currency not found!"));
		currencyRepository.delete(c);
	}

	@Override
	public boolean isDefaultCurrencyAlreadyAssigned(Long id) {
		return CommonValidators
				.validList(currencyRepository.findByDefaultCurrencyStatusAndId(ActiveStatus.ACTIVE.getCode(), id));
	}

}
