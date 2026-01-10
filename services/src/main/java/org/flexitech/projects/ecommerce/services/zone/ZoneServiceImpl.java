package org.flexitech.projects.ecommerce.services.zone;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.product.Product;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.entities.zone.Zone;
import org.flexitech.projects.ecommerce.persistence.repositories.city.CityRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.state.StateRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.zone.ZoneRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.specifications.zone.ZoneSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;

@Service
@Transactional
public class ZoneServiceImpl implements ZoneService {
	private final ZoneRepository zoneRepository;
	private final StateRepository stateRepository;
	private final CityRepository cityRepository;
	private final AuthenticationService authenticationService;

	public ZoneServiceImpl(ZoneRepository zoneRepository, StateRepository stateRepository,
			CityRepository cityRepository, AuthenticationService authenticationService) {
		this.zoneRepository = zoneRepository;
		this.stateRepository = stateRepository;
		this.cityRepository = cityRepository;
		this.authenticationService = authenticationService;

	}

	@Override
	public ZoneDTO manageZone(ZoneDTO zoneDTO) throws Exception {
		Zone zone = null;
		User user = authenticationService.getLoggedInUser();
		Date current = new Date();

		if (CommonValidators.validLong(zoneDTO.getId())) {
			zone = zoneRepository.findById(zoneDTO.getId())
					.orElseThrow(() -> new Exception("Zone doesn't exist with id: " + zoneDTO.getId()));
			zone.setUpdatedBy(user);
			zone.setUpdatedTime(current);
		} else {
			zone = new Zone();
			zone.setCreatedBy(user);
			zone.setCreatedTime(current);
		}

		zone.setName(zoneDTO.getName());
		zone.setCode(zoneDTO.getCode());
		zone.setStatus(zoneDTO.getStatus());

		if (zoneDTO.getState() != null && CommonValidators.validLong(zoneDTO.getState().getId())) {

			State state = stateRepository.findById(zoneDTO.getState().getId())
					.orElseThrow(() -> new Exception("State not found with id: " + zoneDTO.getState().getId()));

			zone.setState(state);
		} else {
			zone.setState(null);
		}

		if (zoneDTO.getCity() != null && CommonValidators.validLong(zoneDTO.getCity().getId())) {

			City city = cityRepository.findById(zoneDTO.getCity().getId())
					.orElseThrow(() -> new Exception("City not found with id: " + zoneDTO.getCity().getId()));

			zone.setCity(city);
		} else {
			zone.setCity(null);
		}

		Zone savedZone = zoneRepository.save(zone);
		return mapToDTO(savedZone);
	}

	@Override
	public ZoneDTO getZoneById(Long id) throws Exception {
		Zone zone = zoneRepository.findById(id).orElseThrow(() -> new Exception("City not found with id: " + id));
		return mapToDTO(zone);
	}

	private ZoneDTO mapToDTO(Zone zone) {
		ZoneDTO dto = new ZoneDTO();
		dto.setId(zone.getId());
		dto.setName(zone.getName());

		dto.setCode(zone.getCode());
		dto.setStatus(zone.getStatus());
		if (zone.getState() != null) {
			StateDTO stateDTO = new StateDTO();
			stateDTO.setId(zone.getState().getId());
			stateDTO.setName(zone.getState().getName());
			stateDTO.setNameMM(zone.getState().getNameMM());
			stateDTO.setCode(zone.getState().getCode());
			stateDTO.setNrcCode(zone.getState().getNrcCode());
			stateDTO.setStatus(zone.getState().getStatus());
			dto.setState(stateDTO);
		}

		if (zone.getCity() != null) {
			CityDTO cityDTO = new CityDTO();
			cityDTO.setId(zone.getCity().getId());
			cityDTO.setName(zone.getCity().getName());
			cityDTO.setNameMm(zone.getCity().getNameMm());
			cityDTO.setCode(zone.getCity().getCode());
			cityDTO.setStatus(zone.getCity().getStatus());

			if (zone.getCity().getState() != null) {
				cityDTO.setState(new StateDTO(zone.getCity().getState()));
			} // to ask
			dto.setCity(cityDTO);
		}
		return dto;
	}

	@Override
	public void validateZoneDTO(@Valid ZoneDTO zoneDTO, BindingResult bindingResult) {
		if (CommonValidators.validString(zoneDTO.getName())
				&& zoneRepository.existsByNameIgnoringId(zoneDTO.getName(), zoneDTO.getId())) {
			bindingResult.rejectValue("name", "Unique.zoneDTO.name");
		}

		if (CommonValidators.validString(zoneDTO.getCode())
				&& zoneRepository.existsByCodeIgnoringId(zoneDTO.getCode(), zoneDTO.getId())) {
			bindingResult.rejectValue("code", "Unique.zoneDTO.code");
		}

	}

	// to ask
	@Override
	public SearchResultDTO<ZoneDTO> searchZone(ZoneSearchDTO searchDTO) {

		Specification<Zone> specification = ZoneSpecification.searchZone(searchDTO);

		int pageNo = (searchDTO.getPageNo() != null && searchDTO.getPageNo() > 0) ? searchDTO.getPageNo() - 1 : 0;

		int limit = (searchDTO.getLimit() != null && searchDTO.getLimit() > 0) ? searchDTO.getLimit()
				: CommonConstants.ROW_PER_PAGE;

		Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("createdTime").descending());

		Page<Zone> pageResult = zoneRepository.findAll(specification, pageable);

		List<ZoneDTO> dtoList = pageResult.getContent().stream().map(this::mapToDTO).collect(Collectors.toList());

		SearchResultDTO<ZoneDTO> result = new SearchResultDTO<>();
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
	public void deleteZone(Long id) throws Exception {
		Zone zone = zoneRepository.findById(id).orElseThrow(() -> new Exception("Zone not found with id: " + id));

		zoneRepository.delete(zone);

	}
}
