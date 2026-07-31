package org.flexitech.projects.ecommerce.services.menu;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.menu.MenuDTO;

public interface MenuService {
	List<MenuDTO> getAllMenus(Integer status);
	
	List<MenuDTO> getMenuTreeForUser(Long userId);
}
