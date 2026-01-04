package org.flexitech.projects.ecommerce.persistence.entities.city;


import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import org.flexitech.projects.ecommerce.persistence.entities.state.State;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.CITY_TBL)
public class City extends BasedEntity{
	private String name;
	@Column(name = "name_mm")
	private String nameMm;
	private String code;
	private Integer status;
	@ManyToOne
	@JoinColumn(name = "state_id")
	private  State state;
}
