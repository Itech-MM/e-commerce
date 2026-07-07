package org.flexitech.projects.ecommerce.services.share;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.share.ContentShareDTO;

public interface ContentShareService {
	
	ContentShareDTO findByCode(String code);
	List<ContentShareDTO> findByItems(Long itemId);
	
	ContentShareDTO manage(ContentShareDTO dto);

}
