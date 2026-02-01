package org.flexitech.projects.ecommerce.dto.zone;

import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.city.CityDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.zone.Zone;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ZoneDTO extends CommonDTO {
	@NotBlank
	private String name;
	@NotBlank
	private String code;

//	private StateDTO state;
//	private CityDTO city;
	private Integer status;
	private String statusDesc;

	public ZoneDTO(Zone z) {
		super(z);
		this.name = z.getName();
		this.code = z.getCode();
		this.status = z.getStatus();
		this.statusDesc = ActiveStatus.getDescByCode(status);

		/*if (z.getState() != null) {
			this.state = new StateDTO(z.getState());
		}

		if (z.getCity() != null) {
			this.city = new CityDTO(z.getCity());
		}*/
	}

}
