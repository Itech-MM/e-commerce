package org.flexitech.projects.ecommerce.persistence.entities.state;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableNames.STATE_TBL)
public class State extends BasedEntity{
	private String name;
	@Column(name = "name_mm")
	private String nameMM;
	private String code;
	@Column(name = "nrc_code")
	private String nrcCode;
	private Integer status;
}
