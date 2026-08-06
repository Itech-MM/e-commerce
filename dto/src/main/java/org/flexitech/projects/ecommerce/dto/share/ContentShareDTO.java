package org.flexitech.projects.ecommerce.dto.share;

import java.util.Set;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.dto.item.ItemDTO;
import org.flexitech.projects.ecommerce.persistence.entities.share.ContentShare;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContentShareDTO extends CommonDTO {

	private String code;
	private ItemDTO item;
	private Long itemId;
	private String target;

	private Set<ContentShareQRDTO> contentShareQRs;

	public ContentShareDTO(ContentShare c) {
		super(c);
		this.code = c.getCode();
		if (c.getItem() != null) {
			this.item = new ItemDTO(c.getItem());
			this.itemId = c.getItem().getId();
		}

		if (CommonValidators.validList(c.getContentShareQrs())) {
			this.contentShareQRs = c.getContentShareQrs().stream().map(ContentShareQRDTO::new)
					.collect(Collectors.toSet());
		}
	}

}
