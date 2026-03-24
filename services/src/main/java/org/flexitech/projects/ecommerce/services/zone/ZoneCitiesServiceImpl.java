package org.flexitech.projects.ecommerce.services.zone;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.zone.ZoneCitiesDTO;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.entities.zone.Zone;
import org.flexitech.projects.ecommerce.persistence.entities.zone.ZoneCities;
import org.flexitech.projects.ecommerce.persistence.repositories.city.CityRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.state.StateRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.zone.ZoneCitiesRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.zone.ZoneRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ZoneCitiesServiceImpl implements ZoneCitiesService {
	private final ZoneRepository zoneRepository;
	private final ZoneCitiesRepository zoneCitiesRepository;
	private final StateRepository stateRepository;
	private final CityRepository cityRepository;
	private final AuthenticationService authenticationService;

	public ZoneCitiesServiceImpl(ZoneRepository zoneRepository, ZoneCitiesRepository zoneCitiesRepository,
			StateRepository stateRepository, CityRepository cityRepository,
			AuthenticationService authenticationService) {
		this.zoneRepository = zoneRepository;
		this.zoneCitiesRepository = zoneCitiesRepository;
		this.stateRepository = stateRepository;
		this.cityRepository = cityRepository;
		this.authenticationService = authenticationService;
	}

	@Override
	public ZoneCitiesDTO manageZoneCities(ZoneCitiesDTO dto) {

		ZoneCities zonecities;
		User user = authenticationService.getLoggedInUser();
		Date current = new Date();

		if (CommonValidators.validLong(dto.getId())) {
			zonecities = zoneCitiesRepository.findById(dto.getId())
					.orElseThrow(() -> new EntityNotFoundException("Zone Cities not found"));
			zonecities.setUpdatedBy(user);
			zonecities.setUpdatedTime(current);
		} else {
			zonecities = new ZoneCities();
			zonecities.setCreatedBy(user);
			zonecities.setUpdatedBy(user);
			zonecities.setCreatedTime(current);
		}

		if (CommonValidators.validLong(dto.getZoneId())) {
			Zone zone = zoneRepository.findById(dto.getZoneId())
					.orElseThrow(() -> new EntityNotFoundException("Zone not found"));
			System.out.println("zone id " + zone.getId());
			zonecities.setZone(zone);
		} else {
			throw new IllegalArgumentException("Zone ID is required");
		}

		if (dto.getState() == null || !CommonValidators.validLong(dto.getState().getId())) {
			throw new IllegalArgumentException("State is required");
		}

		State state = stateRepository.findById(dto.getState().getId())
				.orElseThrow(() -> new EntityNotFoundException("State not found"));
		zonecities.setState(state);

		if (dto.getCity() == null || !CommonValidators.validLong(dto.getCity().getId())) {
			throw new IllegalArgumentException("City is required");
		}

		City city = cityRepository.findById(dto.getCity().getId())
				.orElseThrow(() -> new EntityNotFoundException("City not found"));
		zonecities.setCity(city); //

		zonecities.setName(dto.getName());
		zonecities.setSequence(dto.getSequence());
		zonecities.setStatus(dto.getStatus());

		ZoneCities saved = zoneCitiesRepository.save(zonecities);
		return new ZoneCitiesDTO(saved);
	}

	@Override
	public ZoneCitiesDTO getZoneCitiesById(Long id) throws Exception {
		ZoneCities zoneCities = zoneCitiesRepository.findById(id)
				.orElseThrow(() -> new Exception("Zone Cities not found with id: " + id));
		return new ZoneCitiesDTO(zoneCities);
	}

	@Override
	public List<ZoneCitiesDTO> getAllZonebyCitiesAndStatus(Long zoneCitiesId, Integer status) {
		return zoneCitiesRepository.findByZoneCitiesIdAndStatus(zoneCitiesId, status).stream().map(ZoneCitiesDTO::new)
				.toList();
	}

	@Override
	public void deleteZoneCity(Long id) throws Exception {
		ZoneCities zoneCities = zoneCitiesRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Size template item doesn't exist!"));
		zoneCitiesRepository.delete(zoneCities);

	}

	@Override
	public BigDecimal getDeliveryFeeByCityId(Long cityId) {
	    List<ZoneCities> dataList = this.zoneCitiesRepository.findByCityIdAndStatus(cityId, ActiveStatus.ACTIVE.getCode());
	    
	    if (!CommonValidators.validList(dataList)) {
	        return (BigDecimal.ZERO);
	    }
	    
	    if (dataList.size() > 1) {
	        log.warn("City {} has multiple active zones. Using first by sequence.", cityId);
	    }
	    Zone zone = dataList.get(0).getZone();
	    if (zone == null) {
	        return (BigDecimal.ZERO);
	    }
	    return (zone.getDeliveryFee());
	}

}
