package org.flexitech.projects.ecommerce.dto.share;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.dto.CommonDTO;
import org.flexitech.projects.ecommerce.persistence.entities.share.ContentShareQR;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContentShareQRDTO extends CommonDTO{

	private Long contentShareId;
	private String target;
	private String filePath;
	
	public ContentShareQRDTO(ContentShareQR qr) {
		super(qr);
		setFields(qr);
	}
	
	private void setFields(ContentShareQR qr) {
		this.contentShareId = CommonValidators.isValidObject(qr.getContentShare()) &&
				CommonValidators.isValidObject(qr.getContentShare())? qr.getContentShare().getId(): 0L;
		this.target = qr.getTarget();
		this.filePath = qr.getFilePath();
	}
	
}
