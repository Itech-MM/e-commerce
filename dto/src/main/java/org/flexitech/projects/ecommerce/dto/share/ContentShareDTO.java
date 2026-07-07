package org.flexitech.projects.ecommerce.dto.share;

import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.persistence.entities.share.ContentShare;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContentShareDTO extends CommonDTO{

	private String code;
	private ItemDTO item;
	private Long itemId;
	
	public ContentShareDTO(ContentShare c) {
		super(c);
		this.code = c.getCode();
		if(c.getItem() != null)
		{
			this.item = new ItemDTO(c.getItem());
			this.itemId = c.getItem().getId();
		}
	}
	
}
