package org.flexitech.projects.ecommerce.persistence.entities.zone;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.city.City;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
@Entity
@Table(name = TableNames.ZONE_TBL)
@Getter
@Setter
public class Zone extends BasedEntity{
	private String name;
	private String code;
	private Integer status;
	
	@ManyToOne
	@JoinColumn(name = "state_id ")
	private State State;

	@ManyToOne
	@JoinColumn(name = "city_id")
	private City city;

}
