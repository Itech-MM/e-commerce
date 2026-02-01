package org.flexitech.projects.ecommerce.services.city;

import java.util.List;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.city.CitySearchDTO;
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;

public interface CityService {
	CityDTO getCityById(Long id) throws Exception;

	void validateCityDTO(CityDTO cityDTO, BindingResult bindingResult);

	CityDTO manageCity(@Valid CityDTO cityDTO) throws Exception;

	SearchResultDTO<CityDTO> searchCity(CitySearchDTO searchDTO) throws Exception;

	List<CityDTO> getCityByStatus(Integer status) throws Exception;

	void deleteCity(Long id) throws Exception;

	List<CityDTO> getCityByState(Long stateId, Integer code);

}
