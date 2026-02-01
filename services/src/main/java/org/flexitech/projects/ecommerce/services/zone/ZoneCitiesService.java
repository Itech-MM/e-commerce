package org.flexitech.projects.ecommerce.services.zone;

import java.util.List;
import org.flexitech.projects.ecommerce.dto.zone.ZoneCitiesDTO;

public interface ZoneCitiesService {
	ZoneCitiesDTO manageZoneCities(ZoneCitiesDTO dto);

	ZoneCitiesDTO getZoneCitiesById(Long id) throws Exception;

	List<ZoneCitiesDTO> getAllZonebyCitiesAndStatus(Long zoneCitiesId, Integer status);

	void deleteZoneCity(Long id) throws Exception;
}
