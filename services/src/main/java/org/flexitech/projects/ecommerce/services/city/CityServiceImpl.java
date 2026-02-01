package org.flexitech.projects.ecommerce.services.city;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.city.CitySearchDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.city.CityRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.state.StateRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.specifications.city.CitySpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
@Service
public class CityServiceImpl implements CityService {
	private final CityRepository cityRepository;
	private final StateRepository stateRepository;
	private final AuthenticationService authenticationService;

	public CityServiceImpl(CityRepository cityRepository,AuthenticationService authenticationService, StateRepository stateRepository) {
		this.cityRepository = cityRepository;
		this.stateRepository = stateRepository;
		this.authenticationService = authenticationService;
	}

	@Override
	public CityDTO getCityById(Long id) throws Exception {
	    City city = cityRepository.findById(id)
	            .orElseThrow(() -> new Exception("City not found with id: " + id));
	    return mapToDTO(city);
	}
	
	@Override
	public void validateCityDTO(CityDTO cityDTO, BindingResult bindingResult) {
		if (CommonValidators.validString(cityDTO.getName())
				&& cityRepository.existsByNameIgnoringId(cityDTO.getName(), cityDTO.getId())) {
			bindingResult.rejectValue("name", "Unique.cityDTO.name");
		}
		if (CommonValidators.validString(cityDTO.getNameMm())
				&& cityRepository.existsByNameMmIgnoringId(cityDTO.getNameMm(), cityDTO.getId())) {
			bindingResult.rejectValue("nameMm", "Unique.cityDTO.nameMm");
		}
		if (CommonValidators.validString(cityDTO.getCode())
				&& cityRepository.existsByCodeIgnoringId(cityDTO.getCode(), cityDTO.getId())) {
			bindingResult.rejectValue("code", "Unique.cityDTO.code");
		}
		
	}

	@Override
	public CityDTO manageCity(CityDTO cityDTO) throws Exception {

	    City city= null;
	    User user = authenticationService.getLoggedInUser();
	    Date current = new Date();

	    if (CommonValidators.validLong(cityDTO.getId())) {
	        city = cityRepository.findById(cityDTO.getId())
	                .orElseThrow(() ->
	                        new Exception("City doesn't exist with id: " + cityDTO.getId()));
	        city.setUpdatedBy(user);
	        city.setUpdatedTime(current);
	    } else {
	        city = new City();
	        city.setCreatedBy(user);
	        city.setCreatedTime(current);
	    }

	    city.setName(cityDTO.getName());
	    city.setNameMm(cityDTO.getNameMm());
	    city.setCode(cityDTO.getCode());
	    city.setStatus(cityDTO.getStatus());	
	    if (cityDTO.getState() != null
	            && CommonValidators.validLong(cityDTO.getState().getId())) {

	        State state = stateRepository.findById(cityDTO.getState().getId())
	                .orElseThrow(() ->
	                        new Exception("State not found with id: " + cityDTO.getState().getId()));

	        city.setState(state);
	    } else {
	        city.setState(null);
	    }
	    
	    City savedCity = cityRepository.save(city);
	    return mapToDTO(savedCity);
	}

	private CityDTO mapToDTO(City city) {

	    CityDTO dto = new CityDTO();
	    dto.setId(city.getId());
	    dto.setName(city.getName());
	    dto.setNameMm(city.getNameMm());
	    dto.setCode(city.getCode());
	    dto.setStatus(city.getStatus());

	    if (city.getState() != null) {
	        StateDTO stateDTO = new StateDTO();
	        stateDTO.setId(city.getState().getId());
	        stateDTO.setName(city.getState().getName());
	        stateDTO.setNameMM(city.getState().getNameMM());
	        stateDTO.setCode(city.getState().getCode());
	        stateDTO.setNrcCode(city.getState().getNrcCode());
	        stateDTO.setStatus(city.getState().getStatus());
	        dto.setState(stateDTO);
	    }
	    return dto;
	}

	@Override
	public SearchResultDTO<CityDTO> searchCity(CitySearchDTO searchDTO) throws Exception {
		Specification<City> specification = CitySpecification.searchCity(searchDTO);

		int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;

		int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
				: CommonConstants.ROW_PER_PAGE;

		Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("createdTime").descending());

		Page<City> pageResult = cityRepository.findAll(specification, pageable);

		List<CityDTO> dtoList = pageResult.getContent()
		        .stream()
		        .map(this::mapToDTO)
		        .collect(Collectors.toList());
		
		SearchResultDTO<CityDTO> result = new SearchResultDTO<>();
		result.setPageNo(pageNo + 1);
		result.setLimit(limit);
		result.setTotalRecords((int) pageResult.getTotalElements());
		result.setTotalPage(pageResult.getTotalPages());
		result.setResults(dtoList);
		result.setPageCount(dtoList.size());
		result.setHasNextPage(pageResult.hasNext());

		return result;
	}

	@Override
	public List<CityDTO> getCityByStatus(Integer status) throws Exception {
		 return cityRepository	 
				 .findByStatusOrNull(status)
		            .stream()
		            .map(this::mapToDTO)
		            .collect(Collectors.toList());
	}

	@Override
	public void deleteCity(Long id) throws Exception {
		City city = cityRepository.findById(id)
				.orElseThrow(() -> new Exception("City not found with id: " + id));

		cityRepository.delete(city);
		
	}

	@Override
	public List<CityDTO> getCityByState(Long stateId, Integer code) {
		 return cityRepository
		            .findByStateAndStatus(stateId, ActiveStatus.ACTIVE.getCode())
		            .stream()
		            .map(CityDTO::new)
		            .toList();
	}

}
