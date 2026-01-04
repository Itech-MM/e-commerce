package org.flexitech.projects.ecommerce.dto.city;

import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.state.StateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CityDTO extends CommonDTO {
	@NotBlank
	private String name;
	@NotBlank
    private String nameMm;
	@NotBlank
	private String code;
	
    private StateDTO state; 
	private Integer status;

	public CityDTO(City c) {
		super(c);

		this.name = c.getName();
		this.nameMm= c.getNameMm();
		this.code = c.getCode();
		 this.status = c.getStatus();
		this.state = new StateDTO(); 
		if (c.getState() != null) {
	        this.state = new StateDTO(c.getState());
	    }
	}

}