package org.flexitech.projects.ecommerce.services.zone;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneDTO;
import org.flexitech.projects.ecommerce.dto.zone.ZoneSearchDTO;
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;

public interface ZoneService {
	ZoneDTO manageZone(ZoneDTO dto) throws Exception;

	ZoneDTO getZoneById(Long id) throws Exception;

	void validateZoneDTO(@Valid ZoneDTO zoneDTO, BindingResult result);

	SearchResultDTO<ZoneDTO> searchZone(ZoneSearchDTO searchDTO);

	void deleteZone(Long id) throws Exception;
}
