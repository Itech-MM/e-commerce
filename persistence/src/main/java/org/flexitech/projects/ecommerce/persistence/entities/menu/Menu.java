package org.flexitech.projects.ecommerce.persistence.entities.menu;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;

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
@Table(name = TableNames.MENU_TBL)
public class Menu extends BasedEntity{
	private String name;
	private String code;
	private String description;
	private String icon;
	private String url;
	private Integer status;
	private Integer sequence;
	
	@Column(name = "menu_group_code")
	private Integer menuGroupCode;
	
	@ManyToOne
	@JoinColumn(name = "parent_id")
	private Menu parentMenu;
}
