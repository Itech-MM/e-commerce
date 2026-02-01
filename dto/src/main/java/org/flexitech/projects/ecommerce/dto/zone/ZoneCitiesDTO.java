package org.flexitech.projects.ecommerce.dto.zone;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.zone.ZoneCities;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ZoneCitiesDTO extends CommonDTO {
	private String name;
	private Integer status;
	private String statusDesc;
	private Integer sequence;
	private CityDTO city;
	private StateDTO state;

	private Long zoneId;

	public ZoneCitiesDTO(ZoneCities z) {
		super(z);
		this.name = z.getName();
		this.status = z.getStatus();
		this.sequence = z.getSequence();
		this.statusDesc = ActiveStatus.getDescByCode(status);

		if (z.getCity() != null) {
			this.city = new CityDTO(z.getCity());
		}

		if (z.getState() != null) {
			this.state = new StateDTO(z.getState());
		}

		if (CommonValidators.isValidObject(z.getZone())) {
			this.zoneId = z.getZone().getId();
		}
	}
}
